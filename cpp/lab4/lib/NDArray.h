#ifndef NDARRAY_H
#define NDARRAY_H

#include "NDArrayBase.h"
#include "NDArrayConstView.h"
#include "NDArrayView.h"

#include <array>
#include <cstddef>
#include <utility>

namespace array_init
{
	template< typename T, size_t Depth >
	struct InitializerList
	{
		using ListType = std::initializer_list< typename InitializerList< T, Depth - 1 >::ListType >;

		static void get_sizes(const ListType& init, std::array< size_t, Depth >& sizes, size_t level = 0)
		{
			if (init.size() == 0)
			{
				sizes.fill(0);
				return;
			}

			sizes[level] = init.size();
			if constexpr (Depth > 1)
			{
				auto first = *init.begin();
				std::array< size_t, Depth - 1 > sub_sizes{};
				InitializerList< T, Depth - 1 >::get_sizes(first, sub_sizes, 0);

				for (size_t i = 0; i < Depth - 1; ++i)
					sizes[level + 1 + i] = sub_sizes[i];

				for (auto it = init.begin() + 1; it != init.end(); ++it)
				{
					std::array< size_t, Depth - 1 > temp_sizes{};
					InitializerList< T, Depth - 1 >::get_sizes(*it, temp_sizes, 0);
					if (temp_sizes != sub_sizes)
						throw std::invalid_argument("Incorrect sizes in initializer list");
				}
			}
		}

		static void fill_data(const ListType& init, T* data, size_t& index)
		{
			for (const auto& sublist : init)
				InitializerList< T, Depth - 1 >::fill_data(sublist, data, index);
		}
	};

	template< typename T >
	struct InitializerList< T, 1 >
	{
		using ListType = std::initializer_list< T >;

		static void get_sizes(const ListType& init, std::array< size_t, 1 >& sizes, size_t = 0)
		{
			sizes[0] = init.size();
		}

		static void fill_data(const ListType& init, T* data, size_t& index)
		{
			for (const auto& elem : init)
				new (data + index++) T(elem);
		}
	};

	template< typename T >
	struct InitializerList< T, 0 >
	{
		using ListType = T;

		static void get_sizes(const ListType&, std::array< size_t, 0 >&, size_t) {}

		static void fill_data(const ListType& value, T* data, size_t& index) { new (data + index++) T(value); }
	};
}	 // namespace array_init

template< typename T, size_t N >
class NDArray : public NDArrayBase< T, N >
{
  public:
	NDArray() noexcept
	{
		this->m_total = 0;
		this->m_sizes = {};
		this->m_data = nullptr;
	}

	explicit NDArray(const std::array< size_t, N >& sizes) { initialize_default(sizes); }

	NDArray(const std::array< size_t, N >& sizes, const T& value) { initialize_with_value(sizes, value); }

	NDArray(const std::array< size_t, N >& sizes, const T* source)
	{
		if (!source && sizes[0] > 0)
			throw std::invalid_argument("Source pointer is null");
		initialize_from_source(sizes, source);
	}

	NDArray(const NDArray& other) { initialize_from_source(other.m_sizes, other.m_data); }

	NDArray(NDArray&& other) noexcept
	{
		this->m_data = std::exchange(other.m_data, nullptr);
		this->m_total = std::exchange(other.m_total, 0);
		this->m_sizes = std::exchange(other.m_sizes, {});
	}

	NDArray(const NDArrayView< T, N >& view) { initialize_from_source(view.sizes(), view.data()); }

	NDArray(const NDArrayConstView< const T, N >& view) { initialize_from_source(view.sizes(), view.data()); }

	template< typename Iterator >
	NDArray(Iterator begin, Iterator end, const std::array< size_t, N >& sizes)
	{
		this->set_sizes(sizes.data());
		void* raw_memory = operator new(sizeof(T) * (this->m_total ? this->m_total : 1));
		T* temp_data = static_cast< T* >(raw_memory);
		size_t constructed = 0;

		try
		{
			for (auto it = begin; it != end && constructed < this->m_total; ++it, ++constructed)
				new (temp_data + constructed) T(*it);

			if (constructed != this->m_total)
				throw std::invalid_argument("Iterator range does not match array size");

			this->m_data = temp_data;
		} catch (...)
		{
			destroy_elements(temp_data, constructed);
			operator delete(raw_memory);
			throw;
		}
	}

	template< typename U = T >
	NDArray(const typename array_init::InitializerList< T, N >::ListType& init)
	{
		std::array< size_t, N > sizes{};
		array_init::InitializerList< T, N >::get_sizes(init, sizes, 0);
		this->set_sizes(sizes.data());
		void* raw_memory = operator new(sizeof(T) * (this->m_total ? this->m_total : 1));
		T* temp_data = static_cast< T* >(raw_memory);
		size_t constructed = 0;

		try
		{
			array_init::InitializerList< T, N >::fill_data(init, temp_data, constructed);
			this->m_data = temp_data;
		} catch (...)
		{
			destroy_elements(temp_data, constructed);
			operator delete(raw_memory);
			throw;
		}
	}

	NDArray& operator=(const NDArray& other)
	{
		if (this != &other)
		{
			NDArray temp(other);
			swap(*this, temp);
		}
		return *this;
	}

	NDArray& operator=(NDArray&& other) noexcept
	{
		if (this != &other)
		{
			destroy();
			this->m_data = std::exchange(other.m_data, nullptr);
			this->m_total = std::exchange(other.m_total, 0);
			this->m_sizes = std::exchange(other.m_sizes, {});
		}
		return *this;
	}

	~NDArray() { destroy(); }

	void swap(NDArray& other) noexcept
	{
		std::swap(this->m_data, other.m_data);
		std::swap(this->m_total, other.m_total);
		std::swap(this->m_sizes, other.m_sizes);
	}

	friend void swap(NDArray& a, NDArray& b) noexcept { a.swap(b); }

  private:
	void initialize_default(const std::array< size_t, N >& sizes)
	{
		this->set_sizes(sizes.data());
		void* raw_memory = operator new(sizeof(T) * (this->m_total ? this->m_total : 1));
		T* temp_data = static_cast< T* >(raw_memory);
		size_t constructed = 0;

		try
		{
			for (size_t i = 0; i < this->m_total; ++i)
				new (temp_data + i) T();
			this->m_data = temp_data;
		} catch (...)
		{
			destroy_elements(temp_data, constructed);
			operator delete(raw_memory);
			throw;
		}
	}

	void initialize_with_value(const std::array< size_t, N >& sizes, const T& value)
	{
		this->set_sizes(sizes.data());
		void* raw_memory = operator new(sizeof(T) * (this->m_total ? this->m_total : 1));
		T* temp_data = static_cast< T* >(raw_memory);
		size_t constructed = 0;

		try
		{
			for (size_t i = 0; i < this->m_total; ++i)
				new (temp_data + i) T(value);
			this->m_data = temp_data;
		} catch (...)
		{
			destroy_elements(temp_data, constructed);
			operator delete(raw_memory);
			throw;
		}
	}

	void initialize_from_source(const std::array< size_t, N >& sizes, const T* source)
	{
		this->set_sizes(sizes.data());
		void* raw_memory = operator new(sizeof(T) * (this->m_total ? this->m_total : 1));
		T* temp_data = static_cast< T* >(raw_memory);
		size_t constructed = 0;

		try
		{
			for (size_t i = 0; i < this->m_total; ++i)
				new (temp_data + i) T(source[i]);
			this->m_data = temp_data;
		} catch (...)
		{
			destroy_elements(temp_data, constructed);
			operator delete(raw_memory);
			throw;
		}
	}

	void destroy_elements(T* data, size_t count) noexcept
	{
		while (count > 0)
			(data + --count)->~T();
	}

	void destroy() noexcept
	{
		if (!this->m_data)
			return;

		destroy_elements(this->m_data, this->m_total);
		operator delete(this->m_data);
		this->m_data = nullptr;
		this->m_total = 0;
		this->m_sizes.fill(0);
	}
};

template< typename T >
class NDArray< T, 0 > : public NDArrayBase< T, 0 >
{
  public:
	NDArray() noexcept : Base()
	{
		this->m_total = 0;
		this->m_data = nullptr;
	}

	NDArray(const T& value) { create_single(value); }

	NDArray(const NDArray& other)
	{
		if (other.m_total > 0)
			create_single(*other.m_data, other.m_total);
		else
		{
			this->m_total = 0;
			this->m_data = nullptr;
		}
	}

	NDArray(NDArray&& other) noexcept
	{
		this->m_data = std::exchange(other.m_data, nullptr);
		this->m_total = std::exchange(other.m_total, 0);
	}

	NDArray& operator=(const NDArray& other)
	{
		if (this != &other)
		{
			NDArray temp(other);
			swap(*this, temp);
		}
		return *this;
	}

	NDArray& operator=(NDArray&& other) noexcept
	{
		if (this != &other)
		{
			clear();
			this->m_data = std::exchange(other.m_data, nullptr);
			this->m_total = std::exchange(other.m_total, 0);
		}
		return *this;
	}

	~NDArray() { clear(); }

	void swap(NDArray& other) noexcept
	{
		std::swap(this->m_data, other.m_data);
		std::swap(this->m_total, other.m_total);
	}

	friend void swap(NDArray& a, NDArray& b) noexcept { a.swap(b); }

  private:
	using Base = NDArrayBase< T, 0 >;

	void create_single(const T& value, size_t total = 1)
	{
		this->m_total = total;
		if (total == 0)
		{
			this->m_data = nullptr;
			return;
		}
		void* raw_memory = operator new(sizeof(T));
		T* temp_data = static_cast< T* >(raw_memory);
		try
		{
			new (temp_data) T(value);
			this->m_data = temp_data;
		} catch (...)
		{
			operator delete(raw_memory);
			throw;
		}
	}

	void clear() noexcept
	{
		if (this->m_data)
		{
			this->m_data->~T();
			operator delete(this->m_data);
			this->m_data = nullptr;
		}
		this->m_total = 0;
	}
};

#endif

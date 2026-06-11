#ifndef NDARRAYVIEWBASE_H
#define NDARRAYVIEWBASE_H

#include "NDArrayBase.h"

#include <utility>

template< typename T, size_t N >
class NDArrayViewBase : public NDArrayBase< T, N >
{
  public:
	using Base = NDArrayBase< T, N >;
	using size_type = typename Base::size_type;
	using pointer = typename Base::pointer;
	using reference = typename Base::reference;
	using view = typename Base::view;

	NDArrayViewBase() noexcept
	{
		this->m_data = nullptr;
		this->m_total = 0;
		this->m_sizes.fill(0);
	}

	NDArrayViewBase(pointer data, const std::array< size_t, N >& sizes) noexcept
	{
		this->m_data = data;
		this->set_sizes(sizes.data());
	}

	NDArrayViewBase(const NDArray< T, N >& array) noexcept
	{
		this->m_data = array.data();
		this->m_total = array.total_count();
		this->m_sizes = array.sizes();
	}

	template< typename Iterator >
	NDArrayViewBase(Iterator begin, Iterator end, const std::array< size_t, N >& sizes)
	{
		this->m_data = &*begin;
		this->set_sizes(sizes.data());
		size_t distance = std::distance(begin, end);
		if (distance != this->m_total)
			throw std::invalid_argument("Iterator range does not match view size");
	}

	NDArrayViewBase(const NDArrayViewBase& other) noexcept
	{
		this->m_data = other.m_data;
		this->m_total = other.m_total;
		this->m_sizes = other.m_sizes;
	}

	NDArrayViewBase(NDArrayViewBase&& other) noexcept
	{
		this->m_data = std::exchange(other.m_data, nullptr);
		this->m_total = std::exchange(other.m_total, 0);
		this->m_sizes = std::exchange(other.m_sizes, {});
	}

	NDArrayViewBase& operator=(const NDArrayViewBase& other) noexcept
	{
		if (this != &other)
		{
			this->m_data = other.m_data;
			this->m_total = other.m_total;
			this->m_sizes = other.m_sizes;
		}
		return *this;
	}

	NDArrayViewBase& operator=(NDArrayViewBase&& other) noexcept
	{
		if (this != &other)
		{
			this->m_data = std::exchange(other.m_data, nullptr);
			this->m_total = std::exchange(other.m_total, 0);
			this->m_sizes = std::exchange(other.m_sizes, {});
		}
		return *this;
	}

	NDArrayViewBase& operator++() noexcept
	{
		this->m_data += this->m_total / this->m_sizes[0];
		return *this;
	}

	NDArrayViewBase operator++(int) noexcept
	{
		NDArrayViewBase temp = *this;
		++(*this);
		return temp;
	}

	NDArrayViewBase& operator--() noexcept
	{
		this->m_data -= this->m_total / this->m_sizes[0];
		return *this;
	}

	NDArrayViewBase operator--(int) noexcept
	{
		NDArrayViewBase temp = *this;
		--(*this);
		return temp;
	}

	NDArrayViewBase& operator+=(size_type n) noexcept
	{
		this->m_data += n * (this->m_total / this->m_sizes[0]);
		return *this;
	}

	NDArrayViewBase& operator-=(size_type n) noexcept
	{
		this->m_data -= n * (this->m_total / this->m_sizes[0]);
		return *this;
	}

	NDArrayViewBase operator+(size_t n) const noexcept
	{
		NDArrayViewBase temp = *this;
		temp += n;
		return temp;
	}

	NDArrayViewBase operator-(size_t n) const noexcept
	{
		NDArrayViewBase temp = *this;
		temp -= n;
		return temp;
	}

	auto operator<=>(const NDArrayViewBase& other) const noexcept { return this->m_data <=> other.m_data; }

	reference operator*() const noexcept { return this->template create_view< typename Base::view >(0); }

	pointer operator->() const noexcept { return this->m_data; }
};

template< typename T >
class NDArrayViewBase< T, 1 > : public NDArrayBase< T, 1 >
{
  public:
	using Base = NDArrayBase< T, 1 >;
	using size_type = typename Base::size_type;
	using pointer = typename Base::pointer;
	using reference = typename Base::reference;
	using view = typename Base::view;

	NDArrayViewBase() noexcept
	{
		this->m_data = nullptr;
		this->m_total = 0;
		this->m_sizes.fill(0);
	}

	NDArrayViewBase(pointer data, const std::array< size_t, 1 >& sizes) noexcept
	{
		this->m_data = data;
		this->set_sizes(sizes.data());
	}

	NDArrayViewBase(const NDArray< T, 1 >& array) noexcept
	{
		this->m_data = array.data();
		this->m_total = array.total_count();
		this->m_sizes = array.sizes();
	}

	template< typename Iterator >
	NDArrayViewBase(Iterator begin, Iterator end, const std::array< size_t, 1 >& sizes)
	{
		this->m_data = &*begin;
		this->set_sizes(sizes.data());
		size_t distance = std::distance(begin, end);
		if (distance != this->m_total)
			throw std::invalid_argument("Iterator range does not match view size");
	}

	NDArrayViewBase(const NDArrayViewBase& other) noexcept
	{
		this->m_data = other.m_data;
		this->m_total = other.m_total;
		this->m_sizes = other.m_sizes;
	}

	NDArrayViewBase(NDArrayViewBase&& other) noexcept
	{
		this->m_data = std::exchange(other.m_data, nullptr);
		this->m_total = std::exchange(other.m_total, 0);
		this->m_sizes = std::exchange(other.m_sizes, {});
	}

	NDArrayViewBase& operator=(const NDArrayViewBase& other) noexcept
	{
		if (this != &other)
		{
			this->m_data = other.m_data;
			this->m_total = other.m_total;
			this->m_sizes = other.m_sizes;
		}
		return *this;
	}

	NDArrayViewBase& operator=(NDArrayViewBase&& other) noexcept
	{
		if (this != &other)
		{
			this->m_data = std::exchange(other.m_data, nullptr);
			this->m_total = std::exchange(other.m_total, 0);
			this->m_sizes = std::exchange(other.m_sizes, {});
		}
		return *this;
	}

	NDArrayViewBase& operator++() noexcept
	{
		this->m_data += this->m_total / this->m_sizes[0];
		return *this;
	}

	NDArrayViewBase operator++(int) noexcept
	{
		NDArrayViewBase temp = *this;
		++(*this);
		return temp;
	}

	NDArrayViewBase& operator--() noexcept
	{
		this->m_data -= this->m_total / this->m_sizes[0];
		return *this;
	}

	NDArrayViewBase operator--(int) noexcept
	{
		NDArrayViewBase temp = *this;
		--(*this);
		return temp;
	}

	NDArrayViewBase& operator+=(size_type n) noexcept
	{
		this->m_data += n * (this->m_total / this->m_sizes[0]);
		return *this;
	}

	NDArrayViewBase& operator-=(size_type n) noexcept
	{
		this->m_data -= n * (this->m_total / this->m_sizes[0]);
		return *this;
	}

	NDArrayViewBase operator+(size_t n) const noexcept
	{
		NDArrayViewBase temp = *this;
		temp += n;
		return temp;
	}

	NDArrayViewBase operator-(size_t n) const noexcept
	{
		NDArrayViewBase temp = *this;
		temp -= n;
		return temp;
	}

	auto operator<=>(const NDArrayViewBase& other) const noexcept { return this->m_data <=> other.m_data; }

	reference operator*() const
	{
		if (!this->m_data)
			throw std::out_of_range("Null data in operator*");
		return *this->m_data;
	}

	pointer operator->() const noexcept { return this->m_data; }
};

template< typename T >
class NDArrayViewBase< T, 0 > : public NDArrayBase< T, 0 >
{
  public:
	using Base = NDArrayBase< T, 0 >;
	using size_type = typename Base::size_type;
	using pointer = typename Base::pointer;

	NDArrayViewBase() noexcept
	{
		this->m_data = nullptr;
		this->m_total = 0;
	}

	NDArrayViewBase(pointer data, const std::array< size_t, 0 >&) noexcept
	{
		this->m_data = data;
		this->m_total = data ? 1 : 0;
	}

	NDArrayViewBase(const NDArray< T, 0 >& array) noexcept
	{
		this->m_data = array.data();
		this->m_total = array.total_count();
	}

	NDArrayViewBase(const NDArrayViewBase& other) noexcept
	{
		this->m_data = other.m_data;
		this->m_total = other.m_total;
	}

	NDArrayViewBase(NDArrayViewBase&& other) noexcept
	{
		this->m_data = std::exchange(other.m_data, nullptr);
		this->m_total = std::exchange(other.m_total, 0);
	}

	NDArrayViewBase& operator=(const NDArrayViewBase& other) noexcept
	{
		if (this != &other)
		{
			this->m_data = other.m_data;
			this->m_total = other.m_total;
		}
		return *this;
	}

	NDArrayViewBase& operator=(NDArrayViewBase&& other) noexcept
	{
		if (this != &other)
		{
			this->m_data = std::exchange(other.m_data, nullptr);
			this->m_total = std::exchange(other.m_total, 0);
		}
		return *this;
	}

	pointer operator->() const noexcept { return this->m_data; }
};

#endif

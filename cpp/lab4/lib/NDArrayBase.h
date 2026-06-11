#ifndef NDARRAYBASE_H
#define NDARRAYBASE_H

#include "NDArray_types.h"
#include "NDArray_utils.h"
#include <initializer_list>

#include <array>
#include <stdexcept>

template< typename T, size_t N >
class NDArrayBase
{
  public:
	using Types = NDArrayTypes< T, N >;
	using size_type = size_t;
	using value_type = typename Types::value_type;
	using reference = typename Types::reference;
	using const_reference = typename Types::const_reference;
	using pointer = typename Types::pointer;
	using const_pointer = typename Types::const_pointer;
	using iterator = typename Types::iterator;
	using const_iterator = typename Types::const_iterator;
	using view = typename Types::view;
	using const_view = typename Types::const_view;

	size_type count() const noexcept { return m_sizes[0]; }
	size_type total_count() const noexcept { return m_total; }
	constexpr size_type dim() const noexcept { return N; }
	pointer data() noexcept { return m_data; }
	const_pointer data() const noexcept { return m_data; }
	const size_t* sizes() const noexcept { return m_sizes.data(); }

	view operator[](size_type i) { return create_view< view >(compute_index(i)); }

	const_view operator[](size_type i) const { return create_view< const_view >(compute_index(i)); }

	view at(std::initializer_list< size_type > indexes) { return create_view< view >(compute_index(indexes)); }

	const_view at(std::initializer_list< size_type > indexes) const
	{
		return create_view< const_view >(compute_index(indexes));
	}

	iterator begin()
	{
		if (m_total == 0)
			return end();
		return create_iterator< iterator >(0);
	}

	iterator end() { return create_iterator< iterator >(m_total / m_sizes[0]); }

	const_iterator begin() const
	{
		if (m_total == 0)
			return end();
		return create_iterator< const_iterator >(0);
	}

	const_iterator end() const { return create_iterator< const_iterator >(m_total / m_sizes[0]); }

	const_iterator cbegin() const noexcept { return begin(); }
	const_iterator cend() const noexcept { return end(); }

	bool is_equal(const NDArrayBase& other) const
	{
		if (!m_data || !other.m_data)
			throw std::invalid_argument("Null data pointer");
		if (m_total != other.m_total || !std::equal(m_sizes.begin(), m_sizes.end(), other.m_sizes.begin()))
			return false;
		return std::equal(m_data, m_data + m_total, other.m_data);
	}

	template< typename SizeList >
	view reshape(const SizeList& sizes)
	{
		size_t new_total = 1;
		for (size_t i = 0; i < sizes.size(); ++i)
			new_total *= sizes[i];
		if (new_total != m_total)
			throw std::invalid_argument("Invalid total count");
		return view(m_data, sizes);
	}

  protected:
	pointer m_data = nullptr;
	std::array< size_type, N > m_sizes{};
	size_type m_total = 0;

	NDArrayBase() noexcept : m_sizes{} {}

	void set_sizes(const size_t* sizes)
	{
		if (!sizes)
			throw std::invalid_argument("Null sizes pointer");
		array_utils::copy(sizes, sizes + N, m_sizes.data());
		m_total = ndarray_total_size(m_sizes.data());
	}

  private:
	size_type compute_index(std::initializer_list< size_type > indexes) const
	{
		if (indexes.size() != N)
			throw std::invalid_argument("Incorrect number of indexes");
		size_t index = 0;
		size_t step = m_total;
		auto it = indexes.begin();
		for (size_t i = 0; i < N; ++i, ++it)
		{
			if (*it >= m_sizes[i])
				throw std::out_of_range("Index out of range");
			step /= m_sizes[i];
			index += *it * step;
		}
		return index;
	}

	size_type compute_index(size_type i) const
	{
		if (m_sizes[0] == 0 || i >= m_sizes[0])
			throw std::out_of_range("Index out of range");
		return i;
	}

	template< typename ViewType >
	ViewType create_view(size_t offset) const
	{
		std::array< size_t, N - 1 > sub_sizes;
		array_utils::copy(m_sizes.data() + 1, m_sizes.data() + N, sub_sizes.data());
		return ViewType(m_data + offset * (m_total / m_sizes[0]), sub_sizes);
	}

	template< typename IteratorType >
	IteratorType create_iterator(size_t offset) const
	{
		std::array< size_t, N - 1 > sub_sizes;
		array_utils::copy(m_sizes.data() + 1, m_sizes.data() + N, sub_sizes.data());
		return IteratorType(m_data + offset * (m_total / m_sizes[0]), sub_sizes);
	}

	size_type ndarray_total_size(const size_t* sizes) const
	{
		if (!sizes || N == 0)
			return 0;
		size_t result = 1;
		for (size_t i = 0; i < N; ++i)
		{
			if (sizes[i] == 0)
				return 0;
			result *= sizes[i];
		}
		return result;
	}
};

template< typename T >
class NDArrayBase< T, 1 >
{
  public:
	using Types = NDArrayTypes< T, 1 >;
	using size_type = size_t;
	using value_type = typename Types::value_type;
	using reference = typename Types::reference;
	using const_reference = typename Types::const_reference;
	using pointer = typename Types::pointer;
	using const_pointer = typename Types::const_pointer;
	using iterator = typename Types::iterator;
	using const_iterator = typename Types::const_iterator;
	using view = typename Types::view;
	using const_view = typename Types::const_view;

	size_type count() const noexcept { return m_sizes[0]; }
	size_type total_count() const noexcept { return m_total; }
	constexpr size_type dim() const noexcept { return 1; }
	pointer data() noexcept { return m_data; }
	const_pointer data() const noexcept { return m_data; }
	const size_t* sizes() const noexcept { return m_sizes.data(); }

	view operator[](size_type i) { return create_view< view >(i); }

	const_view operator[](size_type i) const { return create_view< const_view >(i); }

	view at(std::initializer_list< size_type > indexes) { return create_view< view >(compute_index(indexes)); }

	const_view at(std::initializer_list< size_type > indexes) const
	{
		return create_view< const_view >(compute_index(indexes));
	}

	iterator begin()
	{
		if (m_total == 0)
			return end();
		return m_data;
	}

	iterator end() { return m_data + m_total; }

	const_iterator begin() const
	{
		if (m_total == 0)
			return end();
		return m_data;
	}

	const_iterator end() const { return m_data + m_total; }

	const_iterator cbegin() const noexcept { return begin(); }
	const_iterator cend() const noexcept { return end(); }

	bool is_equal(const NDArrayBase& other) const
	{
		if (!m_data || !other.m_data)
			throw std::invalid_argument("Null data pointer");
		if (m_total != other.m_total || m_sizes[0] != other.m_sizes[0])
			return false;
		return std::equal(m_data, m_data + m_total, other.m_data);
	}

	template< typename SizeList >
	view reshape(const SizeList& sizes)
	{
		size_t new_total = 1;
		for (size_t i = 0; i < sizes.size(); ++i)
			new_total *= sizes[i];
		if (new_total != m_total)
			throw std::invalid_argument("Invalid total count");
		return view(m_data, sizes);
	}

  protected:
	pointer m_data = nullptr;
	std::array< size_type, 1 > m_sizes{};
	size_type m_total = 0;

	NDArrayBase() noexcept : m_sizes{} {}

	void set_sizes(const size_t* sizes)
	{
		if (!sizes)
			throw std::invalid_argument("Null sizes pointer");
		m_sizes[0] = sizes[0];
		m_total = m_sizes[0];
	}

  private:
	size_type compute_index(std::initializer_list< size_type > indexes) const
	{
		if (indexes.size() != 1)
			throw std::invalid_argument("Incorrect number of indexes");
		size_type i = *indexes.begin();
		if (i >= m_sizes[0])
			throw std::out_of_range("Index out of range");
		return i;
	}

	size_type compute_index(size_type i) const
	{
		if (m_sizes[0] == 0 || i >= m_sizes[0])
			throw std::out_of_range("Index out of range");
		return i;
	}

	template< typename ViewType >
	ViewType create_view(size_t offset) const
	{
		return m_data[offset];
	}

	size_type ndarray_total_size(const size_t* sizes) const
	{
		if (!sizes)
			return 0;
		return sizes[0];
	}
};

template< typename T >
class NDArrayBase< T, 0 >
{
  public:
	using Types = NDArrayTypes< T, 0 >;
	using size_type = size_t;
	using value_type = typename Types::value_type;
	using pointer = typename Types::pointer;
	using const_pointer = typename Types::const_pointer;
	using reference = typename Types::reference;
	using const_reference = typename Types::const_reference;
	using iterator = typename Types::iterator;
	using const_iterator = typename Types::const_iterator;
	using view = typename Types::view;
	using const_view = typename Types::const_view;

	NDArrayBase() noexcept : m_data(nullptr), m_total(0) {}

	size_type count() const noexcept { return m_total; }
	size_type total_count() const noexcept { return m_total; }
	constexpr size_type dim() const noexcept { return 0; }
	pointer data() noexcept { return m_data; }
	const_pointer data() const noexcept { return m_data; }
	const size_type* sizes() const noexcept { return nullptr; }

	reference operator*() { return *m_data; }

	const_reference operator*() const { return *m_data; }

	iterator begin() noexcept { return m_total ? m_data : nullptr; }
	iterator end() noexcept { return m_total ? m_data + m_total : nullptr; }
	const_iterator begin() const noexcept { return m_total ? m_data : nullptr; }
	const_iterator end() const noexcept { return m_total ? m_data + m_total : nullptr; }
	const_iterator cbegin() const noexcept { return begin(); }
	const_iterator cend() const noexcept { return end(); }

	bool is_equal(const NDArrayBase& other) const
	{
		if (m_total != other.m_total)
			return false;
		if (m_total == 0)
			return true;
		return *m_data == *other.m_data;
	}

  protected:
	pointer m_data = nullptr;
	size_type m_total = 0;
};

#endif

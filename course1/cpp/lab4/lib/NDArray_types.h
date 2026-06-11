#ifndef NDARRAY_TYPES_H
#define NDARRAY_TYPES_H

#include <type_traits>

#include <cstddef>

template< typename T, size_t N >
class NDArray;

template< typename T, size_t N >
class NDArrayView;

template< typename T, size_t N >
class NDArrayConstView;

template< typename T, size_t N >
struct NDArrayTypes
{
	using value_type = T;
	using reference = std::conditional_t< std::is_const_v< T >, const T &, T & >;
	using const_reference = const T &;
	using pointer = std::conditional_t< std::is_const_v< T >, const T *, T * >;
	using const_pointer = const T *;
	using iterator =
		std::conditional_t< N == 1,
							std::conditional_t< std::is_const_v< T >, const T *, T * >,
							std::conditional_t< std::is_const_v< T >, NDArrayConstView< T, N - 1 >, NDArrayView< T, N - 1 > > >;
	using const_iterator = std::conditional_t< N == 1, const T *, NDArrayConstView< T, N - 1 > >;
	using view =
		std::conditional_t< N == 1,
							std::conditional_t< std::is_const_v< T >, const T &, T & >,
							std::conditional_t< std::is_const_v< T >, NDArrayConstView< T, N - 1 >, NDArrayView< T, N - 1 > > >;
	using const_view = std::conditional_t< N == 1, const T &, NDArrayConstView< T, N - 1 > >;
};

#endif

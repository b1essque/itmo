#ifndef NDARRAY_UTILS_H
#define NDARRAY_UTILS_H

#include <algorithm>

namespace array_utils
{
	template< typename T >
	void fill(T* begin, T* end, const T& value)
	{
		if (!begin || !end || begin >= end)
			return;
		std::fill(begin, end, value);
	}

	template< typename T >
	void copy(const T* src_begin, const T* src_end, T* dest_begin)
	{
		if (!src_begin || !src_end || !dest_begin || src_begin >= src_end)
			return;
		std::copy(src_begin, src_end, dest_begin);
	}
}	 // namespace array_utils

#endif

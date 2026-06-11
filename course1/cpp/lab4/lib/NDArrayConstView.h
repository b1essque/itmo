#ifndef NDARRAYCONSTVIEW_H
#define NDARRAYCONSTVIEW_H

#include "NDArrayView.h"

template< typename T, size_t N >
class NDArrayConstView : public NDArrayViewBase< const T, N >
{
  public:
	using NDArrayViewBase< const T, N >::NDArrayViewBase;

	NDArrayConstView(const NDArrayView< T, N >& view) noexcept
	{
		this->m_data = view.data();
		this->m_total = view.total_count();
		std::copy(view.sizes(), view.sizes() + N, this->m_sizes.begin());
	}
};

template< typename T >
class NDArrayConstView< T, 0 > : public NDArrayViewBase< const T, 0 >
{
  public:
	using NDArrayViewBase< const T, 0 >::NDArrayViewBase;

	NDArrayConstView(const NDArrayView< T, 0 >& view) noexcept
	{
		this->m_data = view.data();
		this->m_total = view.total_count();
	}
};

#endif

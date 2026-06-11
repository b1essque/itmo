#ifndef NDARRAYVIEW_H
#define NDARRAYVIEW_H

#include "NDArrayViewBase.h"

template< typename T, size_t N >
class NDArrayView : public NDArrayViewBase< T, N >
{
  public:
	using NDArrayViewBase< T, N >::NDArrayViewBase;
};

template< typename T >
class NDArrayView< T, 0 > : public NDArrayViewBase< T, 0 >
{
  public:
	using NDArrayViewBase< T, 0 >::NDArrayViewBase;
};

#endif

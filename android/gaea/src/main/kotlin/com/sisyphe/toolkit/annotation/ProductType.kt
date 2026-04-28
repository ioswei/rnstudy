package com.sisyphe.toolkit.annotation

import androidx.annotation.IntDef
import com.sisyphe.toolkit.CommonConstant

@IntDef(CommonConstant.ProductType.BOOK, CommonConstant.ProductType.COFFEE, CommonConstant.ProductType.STATIONERY)
@Retention(AnnotationRetention.SOURCE)
annotation class ProductType
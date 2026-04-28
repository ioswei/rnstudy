package com.sisyphe.order.dialog

import com.sisyphe.framework.dialog.IDiscountDetailDialog
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@InstallIn(SingletonComponent::class)
@Module
abstract class DialogConnector {

    @Binds
    abstract fun discountDetailDialogConvert(inject: DiscountDetailDialog): IDiscountDetailDialog

}
package com.sisyphe.framework.inject

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@InstallIn(SingletonComponent::class)
@Module
abstract class InjectConnector {

    @Binds
    abstract fun externalConvert(inject: ExternalInjectImpl): IExternalInject

    @Binds
    abstract fun notificationConvert(inject: NotificationInjectImpl): INotificationInject

}
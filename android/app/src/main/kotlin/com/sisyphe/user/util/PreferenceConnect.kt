package com.sisyphe.user.util

import com.sisyphe.framework.IPreferenceInterface
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@InstallIn(SingletonComponent::class)
@Module
abstract class PreferenceConnect {

    @Binds
    @Singleton
    abstract fun connect(preferenceInterfaceImpl: PreferenceInterfaceImpl): IPreferenceInterface

}
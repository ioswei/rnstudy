package com.sisyphe.gaea.exec

import com.sisyphe.gaea.exec.impl.*
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent


@InstallIn(SingletonComponent::class)
@Module
@Deprecated("")
abstract class Connector {

    @Binds
    abstract fun connectBusinessErrorHandler(businessErrorHandlerImpl: BusinessErrorHandlerImpl): IBusinessErrorHandler

    @Binds
    abstract fun connectCacheHandler(cacheHandlerImpl: CacheHandlerImpl): ICacheHandler

    @Binds
    abstract fun connectConvert(converterImpl: ConverterImpl): IConverter

    @Binds
    abstract fun connectHttpExceptionHandler(httpExceptionHandlerImpl: HttpExceptionHandlerImpl): IHttpExceptionHandler

    @Binds
    abstract fun connectExecutor(executorImpl: ExecutorImpl): IExecutor

    @Binds
    abstract fun connectHttpErrorHandler(httpErrorHandlerImpl: HttpErrorHandlerImpl): IHttpErrorHandler

    @Binds
    abstract fun connectRemoteRepository(remoteRepositoryImpl: RemoteRepositoryImpl): IRemoteRepository

//    @Binds
//    abstract fun connectCacheRepository(cacheRepositoryImpl: CacheRepositoryImpl): ICacheRepository

    @Binds
    abstract fun connectResponseHandler(responseHandlerImpl: ResponseHandlerImpl): IResponseHandler
}
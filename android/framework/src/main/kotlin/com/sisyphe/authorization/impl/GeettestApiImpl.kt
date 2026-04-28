package com.sisyphe.authorization.impl

import com.sisyphe.authorization.api.IGeettestApi
import com.sisyphe.authorization.core.HttpClientInterface
import com.sisyphe.authorization.request.GeettestParamsRequest
import com.sisyphe.authorization.response.GeettestParamsResponse

class GeettestApiImpl : IGeettestApi {

    override fun geettestParams(
        app: String,
        clientType: String,
        scene: String,
        success: (GeettestParamsResponse) -> Unit,
        failure: (String, String) -> Unit
    ) {
        HttpClientInterface.geettestParams(GeettestParamsRequest(app, clientType, scene), success, failure)
    }
}
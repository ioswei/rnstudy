package com.sisyphe.gaea.pojo.response

import com.sisyphe.gaea.entity.AuthorBean
import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

@Serializable
data class AutherResponse(

    var data:ArrayList<AuthorBean> = arrayListOf()

):SuperResponse()
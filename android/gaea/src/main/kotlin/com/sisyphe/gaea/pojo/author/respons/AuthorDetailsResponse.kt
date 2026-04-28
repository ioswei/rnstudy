package com.sisyphe.gaea.pojo.author.respons

import com.sisyphe.gaea.entity.AuthorBean
import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

@Serializable
class AuthorDetailsResponse(var data: AuthorBean = AuthorBean()) : SuperResponse()
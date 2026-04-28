package com.sisyphe.market.pojo

import com.sisyphe.gaea.entity.AuthorBean

data class AutherAllEntity(
    var type:Int = 1,
    var authers:ArrayList<AuthorBean>
)
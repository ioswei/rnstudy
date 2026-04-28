package com.sisyphe.user.util

class PersonalInfoEditorUtils {

//    /**
//     * 用户数据获取
//     */
//    fun requestUserInfo(context: Context, block: (userInfo: UserInfoResponse) -> Unit) {
//        getUserInfo(success = {
//            block.invoke(it)
//        }, failure = { code, msg ->
//            if (code == "401" || code == "403") {//强制退出
//                LoginInvalidInterceptor.invalidLoginInterceptorDeal(code)
//                Poseidon.putString(CommonConstant.SpKey.ORDER_SEARCH_HISTORY, "")
//                EventBus.getDefault().post(ClearSearchHistoryEvent())
//                Poseidon.putString(CommonConstant.SpKey.AUTHORIZATION, "")
//                Cache.userInfo = null
//            } else {
//                Toast.makeText(context.applicationContext, msg, Toast.LENGTH_SHORT).show()
//            }
//        })
//    }

//    /**
//     * 修改用户昵称
//     */
//    fun requestNick(context: Context, nickName: String, block: (name: String) -> Unit) {
//        modifyUserInfo(avatar = "", nickname = nickName,
//            success = {
//                block.invoke(nickName)
//            },
//            failure = { code, msg ->
//                if (code == "401" || code == "403") {
//                    LoginInvalidInterceptor.invalidLoginInterceptorDeal(code)
//                } else {
//                    Toast.makeText(context.applicationContext, msg, Toast.LENGTH_SHORT)
//                        .show()
//                }
//            })
//    }

//    /**
//     * 修改用户性别
//     */
//    fun requestSex(context: Context, sexCode: GenderCode, block: (sexCode: GenderCode) -> Unit) {
//        modifyUserInfo(birthDate = "", gender = sexCode, name = "", success = {
//            block.invoke(sexCode)
//        }, failure = { code, msg ->
//            if (code == "401" || code == "403") {
//                LoginInvalidInterceptor.invalidLoginInterceptorDeal(code)
//            } else {
//                Toast.makeText(context.applicationContext, msg, Toast.LENGTH_SHORT).show()
//            }
//        })
//    }

//    /**
//     * 修改用户生日
//     */
//    fun requestBirthday(context: Context, birthDay: String, block: (birthDay: String) -> Unit) {
//        modifyUserInfo(birthDate = birthDay, null, "", success = {
//            block.invoke(birthDay)
//        }, failure = { code, msg ->
//            if (code == "401" || code == "403") {
//                LoginInvalidInterceptor.invalidLoginInterceptorDeal(code)
//            } else {
//                Toast.makeText(context.applicationContext, msg, Toast.LENGTH_SHORT).show()
//            }
//        })
//    }

//    /**
//     * 修改用户城市
//     */
//    fun requestCity(
//        context: Context,
//        cityCode: String,
//        cityName: String,
//        block: (cityCode: String, cityName: String) -> Unit
//    ) {
//        modifyUserInfo(
//            birthDate = "",
//            gender = null,
//            name = "",
//            cityCode = cityCode,
//            cityName = cityName,
//            success = {
//                block.invoke(cityCode, cityName)
//            },
//            failure = { code, msg ->
//                if (code == "401" || code == "403") {
//                    LoginInvalidInterceptor.invalidLoginInterceptorDeal(code)
//                } else {
//                    Toast.makeText(context.applicationContext, msg, Toast.LENGTH_SHORT).show()
//                }
//            })
//    }

//    /**
//     * 根据CityCode查询省份
//     */
//    fun queryProvince2CityCode(
//        cityCode: String,
//        cityName: String,
//        provinces: MutableList<AddressResponseX.DataBean>
//    ): Map<String, String>? {
//        var retMap: HashMap<String, String>? = null
//        for (i in provinces.indices) {
//            val province = provinces[i]
//            val provinceName = province.name
//            val provinceId = province.id
//
//            val citys: MutableList<AddressResponseX.DataBean.ChildBeanX> =
//                province.child ?: mutableListOf()
//            var isQuery = false
//
//            if ((
//                        cityName.contains("北京") ||
//                                cityName.contains("天津") ||
//                                cityName.contains("上海") ||
//                                cityName.contains("重庆") ||
//                                cityName.contains("香港") ||
//                                cityName.contains("澳门") ||
//                                cityName.contains("台湾")) &&
//                cityCode == provinceId
//            ) {
//                isQuery = true
//            } else {
//                for (indx in citys.indices) {
//                    val city = citys[indx]
//                    val mCityCode = city.id
//                    val mCityName = city.name
//
//                    if (cityName != "" && mCityCode == cityCode && mCityName == cityName) {
//                        isQuery = true
//                        break
//                    } else if (mCityCode == cityCode) {
//                        isQuery = true
//                        break
//                    }
//                }
//            }
//            if (isQuery) {
//                retMap = HashMap()
//                retMap[provinceId ?: ""] = provinceName ?: ""
//                break
//            }
//        }
//        return retMap
//    }
}
package com.sisyphe.config

/**
 * 域名映射
 */
class DomainMapping internal constructor() {


    private val domainMapper = hashMapOf<String, String>()

    init {
        val domainMap = mapOf(
            Domain.HOME to "https://mobile.api.sisyphe.cn",
            Domain.CDN to "https://oss-app.sisyphe.cn",
        )
        val homeDomain = domainMap[Domain.HOME]
        if (true == homeDomain?.isNotEmpty()) {
            domainMapper["app-application-mall-api-v2"] = homeDomain.replace("https://", "")
            domainMapper["app-application-content-api-v2"] = homeDomain.replace("https://", "")
            domainMapper["app-application-common-api-v2"] = homeDomain.replace("https://", "")
            domainMapper["app-application-cultural-activity-api-v2"] = homeDomain.replace("https://", "")
            domainMapper["app-application-cart-api"] = homeDomain.replace("https://", "")
            domainMapper["app-application-lottery-api"] = homeDomain.replace("https://", "")
            domainMapper["user-center-web"] = homeDomain.replace("https://", "")
        }

        val cdnDomain = domainMap[Domain.CDN]
        if (true == cdnDomain?.isNotEmpty()) {
            domainMapper["app"] = cdnDomain.replace("https://", "")
        }
    }

    internal fun getDomain(firstPath: String): String {
        return domainMapper[firstPath] ?: SisypheConfig.API_URL.replace("https://", "")
    }

    fun addDomain(firstPath: String, domain: String) {
        if (firstPath == "" || domain == "") {
            throw IllegalArgumentException("firstPath and domain cannot be empty!")
        }
        if (!domainMapper.contains(firstPath)) {
            domainMapper[firstPath] = domain
        }
    }

    fun modifyDomain(firstPath: String, domain: String) {
        if (firstPath == "" || domain == "") {
            throw IllegalArgumentException("firstPath and domain cannot be empty!")
        }
        if (domainMapper.contains(firstPath)) {
            domainMapper[firstPath] = domain
        }
    }

}
package com.shield

import java.security.MessageDigest
import java.util.UUID

object Shield {

    @OptIn(ExperimentalStdlibApi::class)
    fun salt(
        timestamp: String,
        params: String = "",
        environment: Environment,
        bodyType: BodyType,
        uppercase: Boolean = false
    ): Salt {
        val salt = Salt(
            appId = "sisyphe-app",
            appSecret = if (Environment.RELEASE == environment) "9236577dc628e9a7acfc31885face5cf" else "sisyphe-app",
            timestamp = timestamp,
            nonce = generateUUID(),
            params = params,
            salt = "",
        )

        val clearTextBuilder = StringBuilder()
        clearTextBuilder.append(salt.appId)
        clearTextBuilder.append(salt.timestamp)
        clearTextBuilder.append(salt.nonce)
        clearTextBuilder.append(salt.params)
        clearTextBuilder.append(salt.appSecret)

        salt.params = clearTextBuilder.toString()

        try {
            val md = MessageDigest.getInstance("SHA-256")
            md.update(clearTextBuilder.toString().toByteArray())
            val digest = md.digest()
            salt.salt = digest.toHexString(if (uppercase) HexFormat.UpperCase else HexFormat.Default)
        } catch (e: CloneNotSupportedException) {
            e.printStackTrace()
        }

        return salt
    }

    /**
     * 获取Java层的UUID
     */
    private fun generateUUID(): String {
        return UUID.randomUUID().toString()
    }

    enum class Environment {
        RELEASE, DEBUG
    }

    enum class BodyType {
        REQUEST_BODY, URL_QUERY
    }
}
package com.sisyphe.gaea.exec.impl

import com.sisyphe.gaea.exec.IConverter
import com.sisyphe.gaea.exec.entity.ErrorType
import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

@Deprecated("")
class ConverterImpl @Inject constructor() : IConverter {

    override suspend fun <T : SuperResponse> run(response: T?): Int {
        return withContext(Dispatchers.Default) {
            if (null != response) {
                when (response.code) {
                    "000", "200" -> ErrorType.OK.code
                    "401", "403", "200001" -> ErrorType.LOGIN_EXPIRE.code
                    "117" -> ErrorType.ORDER_WARN.code
                    "200019" -> ErrorType.NO_PERMISSION.code
                    "200005" -> ErrorType.BE_IN_BLACKLIST.code
                    "200020" -> ErrorType.IN_BLACKLIST.code
                    "200026" -> ErrorType.ACTIVITY_INVALID.code
                    "200012" -> ErrorType.CULTURAL_LOST.code
                    "400101" -> ErrorType.CULTURAL_OVER.code
                    "400102" -> ErrorType.CULTURAL_VERIFY.code
                    "400103" -> ErrorType.CULTURAL_CANCEL_RELEASE.code
                    else -> {
                        if ("OK" == response.status) {
                            ErrorType.OK.code
                        } else {
                            if (response.code.isNotEmpty()) {
                                response.code.toInt()
                            } else {
                                ErrorType.OTHER.code
                            }
                        }
                    }
                }
            } else {
                ErrorType.NULL_RESPONSE.code
            }
        }
    }

}
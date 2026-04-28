package com.sisyphe.gaea.impl

import com.sisyphe.gaea.IConverter
import com.sisyphe.gaea.exec.entity.ErrorType
import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ConverterImpl : IConverter {

    override suspend fun <T : SuperResponse> run(response: T?): Int {
        return withContext(Dispatchers.Default) {
            if (null != response) {
                when (response.code) {
                    "000", "200" -> ErrorType.OK.code
                    "401", "403", "200001" -> ErrorType.LOGIN_EXPIRE.code
                    "117" -> ErrorType.ORDER_WARN.code
                    "200019" -> ErrorType.NO_PERMISSION.code
                    "200003" -> ErrorType.PRODUCT_GROUP_INVALID.code
                    "200005" -> ErrorType.BE_IN_BLACKLIST.code
                    "200020" -> ErrorType.IN_BLACKLIST.code
                    "200026" -> ErrorType.ACTIVITY_INVALID.code
                    "200012" -> ErrorType.CULTURAL_LOST.code
                    "400101" -> ErrorType.CULTURAL_OVER.code
                    "400102" -> ErrorType.CULTURAL_VERIFY.code
                    "400103" -> ErrorType.CULTURAL_CANCEL_RELEASE.code
                    "200102" -> ErrorType.PRESALE_FINISH.code
                    "200103" -> ErrorType.PRESALE_OUT_STOCK.code
                    "200104" -> ErrorType.PRESALE_OUT_LIMIT.code
                    "200105" -> ErrorType.PRESALE_REMIND_ERROR.code
                    "200106" -> ErrorType.PRESALE_BUY_ERROR.code
                    "600001" -> ErrorType.VALUE_PASSWORD_ERROR.code
                    "200031" -> ErrorType.UN_DELIVER_APPLY_REFUND.code
                    "70003" -> ErrorType.EXCHANGE_CODE_ERROR.code
                    "10004" -> ErrorType.INTEGRAL_LUCKY_DRAW.code
                    "100016" -> ErrorType.BOOK_COMMENT_EXTRACT_BOOK_DELETE.code
                    "100018" -> ErrorType.BOOK_COMMENT_EXTRACT_DELETE.code
                    "100019" -> ErrorType.BOOK_COMMENT_EXTRACT_SHIELD.code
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
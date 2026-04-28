package com.sisyphe.framework

import com.gaea.viewModel.MarketViewModel
import com.poseidon.Poseidon
import com.sisyphe.gaea.pojo.response.GetApiInvokeDegradationTimeResponse
import com.sisyphe.toolkit.CommonConstant
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.security.MessageDigest
import kotlin.random.Random

/**
 * 获取限流信息
 */
fun getNetworkDelay(marketViewModel: MarketViewModel) {
    // 获取限流信息
    marketViewModel.getApiInvokeDegradationTime().observeForever {
        CoroutineScope(Dispatchers.IO).launch {
            it.response?.data?.let { data ->
                val currentTime = System.currentTimeMillis() + Poseidon.getLong(CommonConstant.SpKey.SYSTEM_TIME_DURING_LOCAL_TIME, 0L)
                if (data.startTimeMillis() < currentTime && data.endTimeMillis() > currentTime) {
                    generateDelay(Cache.userInfo?.userCode, (data.minDelay).toDouble(), (data.maxDelay).toDouble())
                    withContext(Dispatchers.Main) {
                        waitActivityStart(data, marketViewModel)
                    }
                } else {
                    Poseidon.putLong(CommonConstant.SpKey.NETWORK_DELAY_TIME, 0)
                }
            } ?: run {
                Poseidon.putLong(CommonConstant.SpKey.NETWORK_DELAY_TIME, 0)
            }
        }
    }
}

/**
 * 生成延迟时间(毫秒)
 */
private fun generateDelay(userCode: String?, minDelay: Double = 100.0, maxDelay: Double = 2000.0) {
    if (userCode.isNullOrEmpty()) {
        Poseidon.putLong(CommonConstant.SpKey.NETWORK_DELAY_TIME, maxDelay.toLong())
    } else {
        // Create a SHA-256 hash of the userCode
        val digest = MessageDigest.getInstance("SHA-256")
        val hash = digest.digest(userCode.toByteArray())
        val hashInt = hash.fold(0L) { acc, byte -> acc * 256 + (byte.toLong() and 0xff) }

        // Use the hash to seed the random number generator
        val random = Random(hashInt)
        Poseidon.putLong(CommonConstant.SpKey.NETWORK_DELAY_TIME, random.nextDouble(minDelay, maxDelay).toLong())
    }
}

/**
 * 等待活动开始/结束
 */
private fun waitActivityStart(data: GetApiInvokeDegradationTimeResponse.DataBean?, marketViewModel: MarketViewModel) {
    CoroutineScope(Dispatchers.IO).launch {
        data?.let {
            val currentTime = System.currentTimeMillis() + Poseidon.getLong(CommonConstant.SpKey.SYSTEM_TIME_DURING_LOCAL_TIME, 0L)
            Poseidon.putBoolean(
                CommonConstant.SpKey.NETWORK_DELAY_ACTIVITY_IS_START,
                currentTime > data.startTimeMillis() && currentTime < data.endTimeMillis()
            )
            if (currentTime < data.startTimeMillis()) {
                /* 如果活动还没开始就倒计时等待活动开始 */
                delay(data.startTimeMillis() - currentTime)
                withContext(Dispatchers.Main) {
                    startWhileRequestDelay(marketViewModel)
                }
            } else if (currentTime < data.endTimeMillis()) {
                withContext(Dispatchers.Main) {
                    startWhileRequestDelay(marketViewModel)
                }
            }
        }
    }
}

/**
 * 开启循环请求网络延迟信息
 */
private fun startWhileRequestDelay(marketViewModel: MarketViewModel) {
    CoroutineScope(Dispatchers.IO).launch {
        if (Poseidon.getBoolean(CommonConstant.SpKey.NETWORK_DELAY_ACTIVITY_IS_START, false)) {
            /* 活动开启 */
            // 限流接口每60s请求一次，但是因为有网络延迟，所以需要把延迟的时间减掉
            delay((60 * 1000) - (Poseidon.getLong(CommonConstant.SpKey.NETWORK_DELAY_TIME, 0)))
            if (Poseidon.getBoolean(CommonConstant.SpKey.APP_IS_FOREGROUND, true)) {
                /* App在前台 */
                withContext(Dispatchers.Main) {
                    getNetworkDelay(marketViewModel)
                }
            }
        }
    }
}
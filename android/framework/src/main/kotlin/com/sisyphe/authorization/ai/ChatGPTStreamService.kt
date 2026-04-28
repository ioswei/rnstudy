/*
 * Designed and developed by 2024 skydoves (Jaewoong Eum)
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.sisyphe.authorization.ai

import com.sisyphe.gaea.pojo.request.AiNewRequest
import com.sisyphe.gaea.pojo.request.AiRequest
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Streaming

interface ChatGPTStreamService {

    @Streaming
    @POST("ai/call")
    fun sendMessage(@Body request: AiRequest): Call<ResponseBody>

    @Streaming
    @POST("chat/stream")
    fun sendNewMessage(@Body request: AiNewRequest): Call<ResponseBody>

}

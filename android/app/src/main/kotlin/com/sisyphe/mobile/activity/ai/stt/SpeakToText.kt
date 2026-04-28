package com.sisyphe.mobile.activity.ai.stt

import android.Manifest
import android.app.Application
import android.content.pm.PackageManager
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import androidx.activity.result.ActivityResultLauncher
import androidx.annotation.FloatRange
import androidx.core.app.ActivityCompat
import com.alibaba.idst.nui.AsrResult
import com.alibaba.idst.nui.CommonUtils
import com.alibaba.idst.nui.Constants
import com.alibaba.idst.nui.INativeNuiCallback
import com.alibaba.idst.nui.KwsResult
import com.alibaba.idst.nui.NativeNui
import com.poseidon.Poseidon
import com.sisyphe.config.SisypheConfig
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.jsonInit
import com.troy.Trojan
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonObject
import java.io.File
import kotlin.math.abs

/**
 * 语音转文本
 */
internal object SpeakToText : INativeNuiCallback, CoroutineScope by MainScope() {

    private val nativeNui by lazy { NativeNui.GetInstance() }

    private val trojan by lazy { Trojan.getFactory(this::class.java) }

    private lateinit var application: Application

    private var mAudioRecord: AudioRecord? = null

    private const val SAMPLE_RATE = 16000

    private const val WAVE_FRAME_SIZE = 20 * 2 * 1 * 16000 / 1000

    private var mInit = false

    private var permissionGranted = false

    private var activityResultLauncher: ActivityResultLauncher<String>? = null

    private var onSpeakListener: OnSpeakListener? = null

    fun setOnSpeakListener(onSpeakListener: OnSpeakListener) {
        this.onSpeakListener = onSpeakListener
    }

    fun getInstance(
        application: Application,
        activityResultLauncher: ActivityResultLauncher<String>,
        onInitFailure: () -> Unit = {}
    ) {
        val token = Poseidon.getString(CommonConstant.SpKey.STT_TOKEN, "")
        val expireTime = Poseidon.getLong(CommonConstant.SpKey.STT_EXPIRED_TIME, 0L)
        if (expireTime < System.currentTimeMillis() || token.isEmpty()) {
            onInitFailure()
        }

        this.application = application
        this.activityResultLauncher = activityResultLauncher

        if (CommonUtils.copyAssetsData(application)) {
            trojan.debug("复制模型文件成功")
        }

        val initResult = nativeNui.initialize(this, getParams(token), if (SisypheConfig.DEBUG) Constants.LogLevel.LOG_LEVEL_VERBOSE else Constants.LogLevel.LOG_LEVEL_ERROR, true)
        mInit = Constants.NuiResultCode.SUCCESS == initResult
        trojan.debug("SDK 初始化结果: $initResult\n是否成功: $mInit")
        nativeNui.setParams(getNuiParams())

        initAudioRecorder()
    }

    private fun initAudioRecorder() {
        if (ActivityCompat.checkSelfPermission(application, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
            permissionGranted = true
            mAudioRecord = AudioRecord(
                MediaRecorder.AudioSource.DEFAULT,
                SAMPLE_RATE,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
                WAVE_FRAME_SIZE * 4
            )
        } else {
            permissionGranted = false
        }
    }

    fun grantPermission() {
        initAudioRecorder()
    }

    fun start() {
        if (!permissionGranted) {
            activityResultLauncher?.launch(Manifest.permission.RECORD_AUDIO)
            return
        }

        if (mInit) {
            trojan.warn("SDK 启动")
            val result = nativeNui.startDialog(Constants.VadMode.TYPE_P2T, getDialogParams())
            trojan.warn("SDK 启动结果: $result")
        }
    }

    fun stop() {
        nativeNui.stopDialog()
    }

    fun release() {
        nativeNui.release()
        cancel()
    }

    private fun getDialogParams(): String {
        return jsonInit(format = true)
            .encodeToString(
                buildJsonObject {}
            ).apply {
                trojan.debug("SpeakToText Dialog params: \n$this")
            }
    }

    private fun getNuiParams(): String {
        return jsonInit(format = true)
            .encodeToString(
                buildJsonObject {
                    putJsonObject("nls_config") {
                        put("enable_intermediate_result", true)
                    }
                    put("service_type", 4)
                }
            ).apply {
                trojan.debug("SpeakToText Nui params: \n$this")
            }
    }

    private fun getParams(token: String): String {
        val recordSavePath = createRecordSaveWorkspace()
        return jsonInit(format = true)
            .encodeToString(
                buildJsonObject {
                    put("app_key", "CdK3uhyCjIxMJDmq")
                    put("token", token)
                    put("device_id", Poseidon.getString(CommonConstant.ANDROID_ID, ""))
                    put("url", "wss://nls-gateway.cn-shanghai.aliyuncs.com:443/ws/v1")
                    put("workspace", CommonUtils.getModelPath(application))
                    put("debug_path", recordSavePath)
                    put("service_mode", Constants.ModeFullCloud)
                }
            ).apply {
                trojan.debug("SpeakToText SDK init params: \n$this")
            }
    }

    private fun createRecordSaveWorkspace(): String {
        val workspace = File("${CommonUtils.getModelPath(application)}/record_save")
        if (!workspace.exists()) {
            workspace.mkdirs()
        }

        return workspace.absolutePath
    }

    override fun onNuiEventCallback(p0: Constants.NuiEvent?, p1: Int, p2: Int, p3: KwsResult?, p4: AsrResult?) {
        when (p0) {
            Constants.NuiEvent.EVENT_TRANSCRIBER_COMPLETE -> {
                trojan.debug("识别结束")
            }

            Constants.NuiEvent.EVENT_SENTENCE_END -> {
                val result = p4?.asrResult
                if (true == result?.isNotEmpty()) {
                    if (SisypheConfig.DEBUG) {
                        val resultStr = jsonInit(format = true).encodeToString(
                            jsonInit().parseToJsonElement(result)
                        )

                        trojan.debug("完整结果: $resultStr")
                    }

                    val recognitionEntity = jsonInit().decodeFromString<RecognitionEntity>(result)

                    onSpeakListener?.onRecognition(recognitionEntity.payload.result)
                }
            }

            Constants.NuiEvent.EVENT_ASR_ERROR -> {
                trojan.error("识别出错: errorCode -> $p1")
                onSpeakListener?.onError(-1, "识别出错")
            }

            Constants.NuiEvent.EVENT_MIC_ERROR -> {
                trojan.warn("未检测到声音")
                onSpeakListener?.onError(-2, "未检测到声音，请检查录音机是否初始化")
            }

            else -> {}
        }
    }

    override fun onNuiNeedAudioData(buffer: ByteArray?, length: Int): Int {
        return if (AudioRecord.STATE_INITIALIZED != mAudioRecord?.state) {
            -1
        } else {
            if (null != buffer) {
                mAudioRecord?.read(buffer, 0, length) ?: -1
            } else {
                -1
            }
        }
    }

    override fun onNuiAudioStateChanged(p0: Constants.AudioState?) {
        trojan.warn("AudioState: ${p0?.name}")
        when (p0) {
            Constants.AudioState.STATE_OPEN -> {
                mAudioRecord?.startRecording()
            }

            Constants.AudioState.STATE_CLOSE -> {
                mAudioRecord?.release()
            }

            Constants.AudioState.STATE_PAUSE -> {
                mAudioRecord?.stop()
            }

            else -> {}
        }
    }

    override fun onNuiAudioRMSChanged(p0: Float) {
        val energy = 160f - abs(p0)
        trojan.debug("波形能量: $energy")
        onSpeakListener?.onEnergy(energy)
    }

    override fun onNuiVprEventCallback(p0: Constants.NuiVprEvent?) {

    }
}

interface OnSpeakListener {
    fun onRecognition(recognitionResult: String)
    fun onEnergy(@FloatRange(from = 0.0, to = 160.0) energy: Float) {}
    fun onError(errorCode: Int, errorMsg: String) {}
}

@Serializable
private data class RecognitionEntity(
    val payload: RecognitionPayload = RecognitionPayload()
) {

    @Serializable
    data class RecognitionPayload(
        val index: Int = 0,
        val time: Long = 0L,
        val result: String = "",
        val confidence: Float = 0f,
    )
}
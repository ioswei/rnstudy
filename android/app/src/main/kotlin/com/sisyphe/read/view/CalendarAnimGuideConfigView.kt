package com.sisyphe.read.view

import android.animation.Animator
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.util.AttributeSet

import android.view.LayoutInflater
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import com.gaea.mixin.ViewModelAccessor
import com.gaea.mixin.ViewModelInjector
import com.sisyphe.framework.image.loadSrcSupportGif
import com.sisyphe.framework.utils.LottieUtils
import com.sisyphe.framework.utils.ZipUtils
import com.sisyphe.framework.workmanager.viewModel.FileOperatorViewModel
import com.sisyphe.mobile.databinding.LibReadViewCalendarAnimGuideConfigViewBinding
import com.sisyphe.read.utils.CalendarAnimConfigUtils
import com.sisyphe.read.utils.CalendarUtils
import com.sisyphe.toolkit.CommonConstant
import com.poseidon.Poseidon
import com.troy.Trojan
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.MainScope
import java.io.File
import javax.inject.Inject


/**
 * 阅历引导页动画
 * 通过动态设置margin或者padding动态设置自己位置
 */
@AndroidEntryPoint
class CalendarAnimGuideConfigView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs), CoroutineScope by MainScope(), ViewModelAccessor by ViewModelInjector(context) {

    private val trojan by lazy { Trojan.getFactory(this::class.java) }

    private var mBinding: LibReadViewCalendarAnimGuideConfigViewBinding

    @Inject
    lateinit var mFileOperatorViewModel: FileOperatorViewModel

    private var mLottiePlayingListener: LottiePlayingListener? = null

    private var mIsStartPlay = false

    init {
        mBinding = LibReadViewCalendarAnimGuideConfigViewBinding.inflate(LayoutInflater.from(context), this, true)
    }

    /**
     * 绘制ui
     * 设置view的大小和margin
     */
    fun setResetUi(width: Int, height: Int, nowChoosePosition: Int) {
        resetAnim()
        CalendarAnimConfigUtils.getCalendarAnimEntity()?.let {
            it.guideConfig?.let { guideConfig ->
                val viewWidth = guideConfig.guideSizeWide * width
                val viewHeight = guideConfig.guideSizeHeight * height

                //动态设置宽高
                mBinding.libReadViewCalendarAnimGuideConfigViewParent.apply {
                    val mLayoutParams: LayoutParams = layoutParams as LayoutParams
                    mLayoutParams.width = viewWidth.toInt()
                    mLayoutParams.height = viewHeight.toInt()
                    layoutParams = mLayoutParams
                }
            }
        }
        downloadJson(nowChoosePosition)
    }


    /**
     * 下载json并且显示
     */
    private fun downloadJson(nowChoosePosition: Int) {
        CalendarAnimConfigUtils.getCalendarAnimEntity()?.let {
            it.guideConfig?.let { guideConfig ->

//                val downloadUrl =
//                    "https://s1.aigei.com/src/img/gif/d6/d6599c67ed6e49c4ba46f69c3f173065.gif?imageMogr2/auto-orient/thumbnail/!282x282r/gravity/Center/crop/282x282/quality/85/%7CimageView2/2/w/282&e=1735488000&token=P7S2Xpzfz11vAkASLTkfHN7Fw-oOZBecqeJaxypL:DPK40FdYD-jvLeUZDaOpvUMizOM="
//                showFileType(true)
//                showGif(downloadUrl, nowChoosePosition)

                val downloadUrl = guideConfig.effectFileUrl
                if (guideConfig.effectFileType == 1) {
                    showFileType(true)
                    showGif(downloadUrl, nowChoosePosition)
                } else {
                    showFileType(false)
                    downLoadAnim(downloadUrl, guideConfig.effectFileName, nowChoosePosition)
                }
            }
        }
    }


    /**
     * 显示gif逻辑
     */
    private fun showGif(url: String, nowChoosePosition: Int) {
        //1 动画播放延迟  2 当天出现多少次  3 循环次数
        CalendarAnimConfigUtils.getCalendarAnimEntity()?.guideConfig?.let {
            //延迟
            val delay = it.guideEffectDelay
            var count = it.guideEffectLoopTimes
            if (count == 0) {
                count = 1
            }
            Handler(Looper.getMainLooper()).postDelayed(
                {
                    mBinding.libReadViewCalendarAnimGuideConfigViewGif.loadSrcSupportGif(url, count) { b, _ ->
                        if (b) {
                            mLottiePlayingListener?.isDone(nowChoosePosition)
                        }
                    }
                },
                (1000 * delay).toLong()
            )
        }
    }


    /**
     * 文件显示类型
     */
    private fun showFileType(isGif: Boolean) {
        if (isGif) {
            mBinding.libReadViewCalendarAnimGuideConfigViewGif.visibility = View.VISIBLE
            mBinding.libReadViewCalendarAnimGuideConfigViewLottie.visibility = View.GONE
        } else {
            mBinding.libReadViewCalendarAnimGuideConfigViewGif.visibility = View.GONE
            mBinding.libReadViewCalendarAnimGuideConfigViewLottie.visibility = View.VISIBLE
        }
    }


    /**
     * 下载json
     */
    private fun downLoadAnim(url: String, jsonName: String, nowChoosePosition: Int) {

        if (url.isEmpty()) {
            return
        }

        if (jsonName.isEmpty()) {
            return
        }

        //1.下载zip
        mFileOperatorViewModel.downloadFile(url, "zip").observe(activity) { targetFile ->
            targetFile.parentFile?.let {
                val directory = it.path + "/cache"
                trojan.debug("directory=$directory")
                val directoryF = File(directory)
                if (!directoryF.exists()) {
                    directoryF.mkdirs()
                }
                val fileName = "${directoryF.absolutePath}/$jsonName"
                val outFile = File(fileName)
                if (!outFile.exists()) {
                    outFile.mkdirs()
                }
                // 2 解压成文件
                ZipUtils.unzip(targetFile, outFile) { succeed, path ->
                    if (succeed) {
                        showLottie(outFile.path, jsonName, nowChoosePosition)
                        trojan.debug("path=$path")
                        it.delete()
                    } else {
                        trojan.debug("message=$path")
                    }
                }
            }
        }
    }


    /**
     * 显示lottie动画
     */
    private fun showLottie(path: String, jsonName: String, nowChoosePosition: Int) {
        jsonName.let {
            // 3：找到对应的lottie 能识别的json
//            val json = "$path/$jsonName.json"
            val name = jsonName.replace("-", "")
            val json = "$path/$name.json"
            trojan.debug("json=$json")

            val image = "$path/$name"
            val imageFile = File(image)
            trojan.debug("imageFile=$imageFile")

            //1 动画播放延迟  2 当天出现多少次  3 循环次数
            CalendarAnimConfigUtils.getCalendarAnimEntity()?.guideConfig?.let {
                //延迟
                val delay = it.guideEffectDelay

                //循环次数
                val guideEffectLoopTimes = if (it.guideEffectLoopTimes != 0) {
                    it.guideEffectLoopTimes - 1
                } else {
                    0
                }

                //当天出现规则 1 当天出现一次 2用户未领取时每次都出现
                val guideEffectShowRule = it.guideEffectShowRule

                //当天仅出现一次,在同一天领过了则不在触发宝箱动画
                if (guideEffectShowRule == 1) {
                    val time = Poseidon.getLong(CommonConstant.SpKey.CALENDAR_OPEN_GUIDE_TIME, 0)
                    if (CalendarUtils.isSameDay(time, System.currentTimeMillis())) {
                        trojan.debug("isSameDay")
                        return
                    }
                }

                Handler(Looper.getMainLooper()).postDelayed(
                    {
                        playAnim(json, imageFile.path, guideEffectLoopTimes, nowChoosePosition)
                    },
                    (1000 * delay).toLong()
                )
            }
        }
    }


    /**
     * 播放动画
     */
    private fun playAnim(json: String, path: String, guideEffectLoopTimes: Int, nowChoosePosition: Int) {
        val file = File(json)
        mBinding.libReadViewCalendarAnimGuideConfigViewLottie.cancelAnimation()
        Poseidon.putLong(CommonConstant.SpKey.CALENDAR_OPEN_GUIDE_TIME, System.currentTimeMillis())
        if (guideEffectLoopTimes != 0) {
            //设置播放次数
            mBinding.libReadViewCalendarAnimGuideConfigViewLottie.repeatCount = guideEffectLoopTimes
        }
        LottieUtils.loadLottie(mBinding.libReadViewCalendarAnimGuideConfigViewLottie, path, file.path)
        mBinding.libReadViewCalendarAnimGuideConfigViewLottie.addAnimatorListener(object : Animator.AnimatorListener {
            override fun onAnimationStart(animation: Animator) {
                mIsStartPlay = true
            }

            override fun onAnimationEnd(animation: Animator) {
                if (mIsStartPlay) {
                    mLottiePlayingListener?.isDone(nowChoosePosition)
                }
                mIsStartPlay = false
            }

            override fun onAnimationCancel(animation: Animator) {
            }

            override fun onAnimationRepeat(animation: Animator) {
            }
        })
    }


    fun setPlayingListener(lottiePlayingListener: LottiePlayingListener) {
        mLottiePlayingListener = lottiePlayingListener
    }

    interface LottiePlayingListener {
        fun isDone(position: Int)
    }


    fun resetAnim() {
        mBinding.libReadViewCalendarAnimGuideConfigViewLottie.frame = 0
        mBinding.libReadViewCalendarAnimGuideConfigViewLottie.progress = 0f
        mBinding.libReadViewCalendarAnimGuideConfigViewLottie.cancelAnimation()
        mBinding.libReadViewCalendarAnimGuideConfigViewGif.setImageDrawable(null)

    }


}


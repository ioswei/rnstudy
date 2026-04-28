package com.sisyphe.read.view

import android.animation.Animator
import android.content.Context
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
import com.sisyphe.gaea.pojo.response.CalendarListResponse
import com.sisyphe.mobile.databinding.LibReadViewCalendarAnimSpecificDataViewBinding
import com.sisyphe.read.utils.CalendarAnimConfigUtils
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.MainScope
import java.io.File
import java.text.SimpleDateFormat
import java.util.Locale
import javax.inject.Inject


/**
 * 特殊日期特效
 * 某些特殊日子进来要播放动画
 * 动画为配置的动画，主要去下载然后再配置
 * 当显示动画的时候，不能点击，不能翻页，直到动画完成
 */
@AndroidEntryPoint
class CalendarAnimSpecificDateView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs), CoroutineScope by MainScope(), ViewModelAccessor by ViewModelInjector(context) {

    private var mIsStartAnim = false

    @Inject
    lateinit var mFileOperatorViewModel: FileOperatorViewModel

    private var mLottiePlayingListener: LottiePlayingListener? = null

    private var mBinding: LibReadViewCalendarAnimSpecificDataViewBinding =
        LibReadViewCalendarAnimSpecificDataViewBinding.inflate(LayoutInflater.from(context), this, true)

    /**
     * gif或者是lottie
     */
    private var mIsGif = false


    fun resetAnim() {

        if (mIsGif) {
            return
        }
        mBinding.libReadViewCalendarAnimSpecificDataViewLottie.frame = 0
        mBinding.libReadViewCalendarAnimSpecificDataViewLottie.progress = 0f
        mBinding.libReadViewCalendarAnimSpecificDataViewLottie.cancelAnimation()
        mBinding.libReadViewCalendarAnimSpecificDataViewGif.setImageDrawable(null)
    }


    /**
     * 传递进入当天选择的数据
     * 如果当天有特殊动画
     * 就播放动画，播放完后就隐藏
     */
    fun setChooseDayData(data: CalendarListResponse.CalendarEntity, lottiePlayingListener: LottiePlayingListener?) {
        CalendarAnimConfigUtils.setSpecificViewAnimState(true)
        val dataName = String.format("%s", SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH).format(data.calendarDate))
        mLottiePlayingListener = lottiePlayingListener
        mBinding.libReadViewCalendarAnimSpecificDataViewParent.visibility = View.VISIBLE
        val url = data.effectFileUrl
//        val url =
//            "https://s1.aigei.com/src/img/gif/d6/d6599c67ed6e49c4ba46f69c3f173065.gif?imageMogr2/auto-orient/thumbnail/!282x282r/gravity/Center/crop/282x282/quality/85/%7CimageView2/2/w/282&e=1735488000&token=P7S2Xpzfz11vAkASLTkfHN7Fw-oOZBecqeJaxypL:DPK40FdYD-jvLeUZDaOpvUMizOM="
        url?.let {
            if (CalendarAnimConfigUtils.isGif(url)) {
                showFileType(true)
                showGif(url)
            } else {
                showFileType(false)
                downLoadAnim(url, dataName)
            }
        }
    }

    /**
     * 显示gif逻辑
     */
    private fun showGif(url: String) {
        mBinding.libReadViewCalendarAnimSpecificDataViewGif.loadSrcSupportGif(url, 1) { b, _ ->
            if (b) {
                mLottiePlayingListener?.isDone()
            }
        }
    }


    /**
     * 文件显示类型
     */
    private fun showFileType(isGif: Boolean) {
        if (isGif) {
            mBinding.libReadViewCalendarAnimSpecificDataViewGif.visibility = View.VISIBLE
            mBinding.libReadViewCalendarAnimSpecificDataViewLottie.visibility = View.GONE
        } else {
            mBinding.libReadViewCalendarAnimSpecificDataViewGif.visibility = View.GONE
            mBinding.libReadViewCalendarAnimSpecificDataViewLottie.visibility = View.VISIBLE
        }
    }


    /**
     * 下载json
     */
    private fun downLoadAnim(url: String, jsonName: String?) {
        //1.下载zip
        mFileOperatorViewModel.downloadFile(url, "zip").observe(activity) { targetFile ->
            targetFile.parentFile?.let {
                val directory = it.path + "/cache"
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
                ZipUtils.unzip(targetFile, outFile) { succeed, _ ->
                    if (succeed) {
                        showLottie(outFile.path, jsonName)
                        it.delete()
                    }
                }
            }
        }
    }


    /**
     * 显示lottie动画
     */
    private fun showLottie(path: String, jsonName: String?) {
        jsonName?.let {
            val name = jsonName.replace("-", "")
            // 3：找到对应的lottie 能识别的json
            val json = "$path/$name.json"
            val file = File(json)
            val image = "$path/$name"
            val imageFile = File(image)
            LottieUtils.loadLottie(mBinding.libReadViewCalendarAnimSpecificDataViewLottie, imageFile.path, file.path)
        }

        mBinding.libReadViewCalendarAnimSpecificDataViewLottie.addAnimatorListener(object : Animator.AnimatorListener {
            override fun onAnimationStart(animation: Animator) {
                mIsStartAnim = true
            }

            override fun onAnimationEnd(animation: Animator) {
                if (mIsStartAnim) {
                    mLottiePlayingListener?.isDone()
                }
                mIsStartAnim = false
            }

            override fun onAnimationCancel(animation: Animator) {
            }

            override fun onAnimationRepeat(animation: Animator) {
            }
        })
    }


    interface LottiePlayingListener {
        fun isDone()
    }


}
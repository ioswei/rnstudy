package com.sisyphe.framework.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Matrix
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.TextPaint
import android.text.style.ClickableSpan
import android.text.style.ForegroundColorSpan
import android.view.LayoutInflater
import android.view.View
import androidx.core.content.res.ResourcesCompat
import androidx.core.graphics.drawable.toBitmap
import com.bumptech.glide.Glide
import com.bumptech.glide.load.DataSource
import com.bumptech.glide.load.engine.GlideException
import com.bumptech.glide.request.RequestListener
import com.bumptech.glide.request.target.Target
import com.sisyphe.comments.adapter.AllCommentAdapterX
import com.sisyphe.framework.BitmapUtil
import com.sisyphe.framework.R
import com.sisyphe.framework.databinding.LibFrameworkIncludeUserCancelLabelBinding
import com.sisyphe.framework.widget.CenterAlignImageSpan
import com.sisyphe.gaea.entity.CommentEntity
import com.sisyphe.toolkit.roundPx
import java.io.File

object IncludeCommentNameUtils {

    /*说明 textview 可以使用append方法拼接字符串，最后调用setMovementMethod(LinkMovementMethod.getInstance())这个方法，点击事件才会生效。
    需要消费长按事件setOnLongClickListener { true }，否则部分小米手机长按会报错*/

    //用于存储官方账号认证图标
    private val officialIconMap: MutableMap<String, String> = mutableMapOf()

    /**
     * 获取样式为---【XXX-图标/(用户已注销)】---的SpannableString类型的名称。返回内容如果要拼接字符串，
     * 可使用append方法拼接，最后调用setMovementMethod(LinkMovementMethod.getInstance())这个方法，点击事件才会生效。
     * 需要消费长按事件setOnLongClickListener { true }，否则部分小米手机长按会报错
     *
     * @param mContext
     * @param entity 评论主题
     * @param themeType 主题颜色 0：白色主题 1：黑色主题
     * @param blackThemeColor 黑色主题名字颜色
     * @param writeThemeColor 白色主题名字颜色
     * @param isEnableAttestation 是否启用认证标签的显示判断
     * @param textSize 控件字体大小
     * @param endSeparator 末尾是否添加分割符号
     * @param officialIcon 官方认证标识
     * @param clickBlock 点击回调
     *
     * @return
     */
    fun getShowStyleOneStr(
        mContext: Context,
        entity: CommentEntity,
        themeType: AllCommentAdapterX.ShowTheme = AllCommentAdapterX.ShowTheme.THEME_WHITE,
        blackThemeColor: Int? = Color.parseColor("#B3FFEDDC"),
        writeThemeColor: Int? = Color.parseColor("#FF999999"),
        isEnableAttestation: Boolean? = true,
        textSize: Int = 14,
        endSeparator: String? = "",
        officialIcon: Bitmap? = null,
        clickBlock: ((CommentEntity?) -> Unit)? = null
    ): SpannableStringBuilder {
        val colorOne = if (themeType == AllCommentAdapterX.ShowTheme.THEME_BLACK) {
            /*黑色主题*/
            blackThemeColor
        } else {
            /*白色主题*/
            writeThemeColor
        }
        val userName = if (entity.status == "WRITE_OFF") {
            entity.userCode + endSeparator
        } else {
            // 第一个文字到图标是距离展位（可多可少），最后一个空格是认证图标占位符
            entity.name + (if (entity.isAttestation == true) " ${if (isEnableAttestation == true) " " else ""}" else "") + endSeparator
        }
        val msp = SpannableStringBuilder("$userName ")
        setContent(
            mContext = mContext,
            entity = entity,
            msp = msp,
            statePosition = 0,
            endPosition = userName.length,
            colorOne = colorOne,
            isEnableAttestation = isEnableAttestation,
            textSize = textSize,
            endSeparator = endSeparator,
            themeType = themeType,
            officialIcon = officialIcon,
            clickBlock = clickBlock
        )
        return msp
    }

    /**
     * 获取样式为---【XXX-图标/(用户已注销)】回复【XXX-图标/(用户已注销)】---的SpannableString类型的名称。返回内容如果要拼接字符串，
     * 可使用append方法拼接，最后调用setMovementMethod(LinkMovementMethod.getInstance())这个方法，点击事件才会生效。
     * 需要消费长按事件setOnLongClickListener { true }，否则部分小米手机长按会报错
     *
     * @param mContext
     * @param entity 评论主题
     * @param themeType 主题颜色 0：白色主题 1：黑色主题
     * @param blackThemeColor 黑色主题名字颜色
     * @param writeThemeColor 白色主题名字颜色
     * @param isEnableAttestation 是否启用认证标签的显示判断
     * @param textSize 控件字体大小
     * @param endSeparator 末尾是否添加分割符号
     * @param officialIcon 官方认证标识
     * @param clickBlock 点击回调
     *
     * @return
     */
    fun getShowStyleTwoStr(
        mContext: Context,
        entity: CommentEntity,
        themeType: AllCommentAdapterX.ShowTheme = AllCommentAdapterX.ShowTheme.THEME_WHITE,
        blackThemeColor: Int? = Color.parseColor("#B3FFEDDC"),
        writeThemeColor: Int? = Color.parseColor("#048726"),
        isEnableAttestation: Boolean? = true,
        textSize: Int = 14,
        endSeparator: String? = "",
        officialIcon: Bitmap? = null,
        clickBlock: ((CommentEntity?) -> Unit)? = null
    ): SpannableStringBuilder {
        val colorOne = if (themeType == AllCommentAdapterX.ShowTheme.THEME_BLACK) {
            /*黑色主题*/
            blackThemeColor
        } else {
            /*白色主题*/
            writeThemeColor
        }
        val userName = if (entity.status == "WRITE_OFF") {
            entity.userCode
        } else {
            // 第一个文字到图标是距离展位（可多可少），第二个空格是认证图标占位符
            entity.name + if (entity.isAttestation == true) " ${if (isEnableAttestation == true) " " else ""}" else ""
        }
        val replayUserName = if (entity.parentDTO?.status == "WRITE_OFF") {
            entity.parentDTO?.userCode + endSeparator
        } else {
            // 第一个文字到图标是距离展位（可多可少），最后一个空格是认证图标占位符
            entity.parentDTO?.name + (if (entity.parentDTO?.isAttestation == true) " ${if (isEnableAttestation == true) " " else ""}" else "") + endSeparator
        }
        val replayStr = "  回复  "
        val msp = SpannableStringBuilder("${userName}$replayStr${replayUserName}")
        setContent(
            mContext = mContext,
            entity = entity,
            msp = msp,
            statePosition = 0,
            endPosition = userName?.length ?: 0,
            colorOne = colorOne,
            isEnableAttestation = isEnableAttestation,
            textSize = textSize,
            endSeparator = endSeparator,
            themeType = themeType,
            officialIcon = officialIcon,
            clickBlock = clickBlock
        )
        entity.parentDTO?.let {
            setContent(
                mContext = mContext,
                entity = it,
                msp = msp,
                statePosition = (userName?.length ?: 0) + replayStr.length,
                endPosition = (userName?.length
                    ?: 0) + replayStr.length + (replayUserName.length),
                colorOne = colorOne,
                isEnableAttestation = isEnableAttestation,
                textSize = textSize,
                endSeparator = endSeparator,
                themeType = themeType,
                officialIcon = officialIcon,
                clickBlock = clickBlock
            )
        }
        return msp
    }

    /**
     * 获取样式为---回复【XXX-图标/(用户已注销)】---的SpannableString类型的名称。返回内容如果要拼接字符串，
     * 可使用append方法拼接，最后调用setMovementMethod(LinkMovementMethod.getInstance())这个方法，点击事件才会生效。
     * 需要消费长按事件setOnLongClickListener { true }，否则部分小米手机长按会报错
     *
     * @param mContext
     * @param entity 评论主题
     * @param themeType 主题颜色 0：白色主题 1：黑色主题
     * @param blackThemeColor 黑色主题名字颜色
     * @param writeThemeColor 白色主题名字颜色
     * @param isEnableAttestation 是否启用认证标签的显示判断
     * @param textSize 控件字体大小
     * @param endSeparator 末尾是否添加分割符号
     * @param officialIcon 官方认证标识
     * @param clickBlock 点击回调
     *
     * @return
     */
    fun getShowStyleThreeStr(
        mContext: Context,
        entity: CommentEntity,
        themeType: AllCommentAdapterX.ShowTheme = AllCommentAdapterX.ShowTheme.THEME_WHITE,
        blackThemeColor: Int? = Color.parseColor("#B3FFEDDC"),
        writeThemeColor: Int? = Color.parseColor("#048726"),
        isEnableAttestation: Boolean? = true,
        textSize: Int = 14,
        endSeparator: String? = "",
        officialIcon: Bitmap? = null,
        clickBlock: ((CommentEntity?) -> Unit)? = null
    ): SpannableStringBuilder {
        val colorOne = if (themeType == AllCommentAdapterX.ShowTheme.THEME_BLACK) {
            /*黑色主题*/
            blackThemeColor
        } else {
            /*白色主题*/
            writeThemeColor
        }
        val userName = if (entity.status == "WRITE_OFF") {
            entity.userCode + endSeparator
        } else {
            // 第一个文字到图标是距离展位（可多可少），最后一个空格是认证图标占位符
            entity.name + (if (entity.isAttestation == true) " ${if (isEnableAttestation == true) " " else ""}" else "") + endSeparator
        }
        val replayStr = "回复  "
        val msp = SpannableStringBuilder("$replayStr${userName}")
        setContent(
            mContext = mContext,
            entity = entity,
            msp = msp,
            statePosition = replayStr.length,
            endPosition = (userName.length) + replayStr.length,
            colorOne = colorOne,
            isEnableAttestation = isEnableAttestation,
            textSize = textSize,
            endSeparator = endSeparator,
            themeType = themeType,
            officialIcon = officialIcon,
            clickBlock = clickBlock
        )
        return msp
    }

    /**
     * 处理SpannableString内容
     */
    private fun setContent(
        mContext: Context,
        entity: CommentEntity,
        msp: SpannableStringBuilder,
        statePosition: Int,
        endPosition: Int,
        colorOne: Int? = null,
        isEnableAttestation: Boolean? = true,
        textSize: Int = 14,
        endSeparator: String? = "",
        themeType: AllCommentAdapterX.ShowTheme = AllCommentAdapterX.ShowTheme.THEME_WHITE,
        officialIcon: Bitmap? = null,
        clickBlock: ((CommentEntity?) -> Unit)? = null
    ): SpannableStringBuilder {
        val binding = LibFrameworkIncludeUserCancelLabelBinding.inflate(LayoutInflater.from(mContext), null, false)
        binding.root.setBackgroundResource(
            if (themeType == AllCommentAdapterX.ShowTheme.THEME_BLACK) {
                R.drawable.lib_framework_shape_gray_line_radius_2_two
            } else {
                R.drawable.lib_framework_shape_gray_line_radius_2
            }
        )
        if (entity.status == "WRITE_OFF") {
            val bitmap = BitmapUtil.view2ClusterBitmap(binding.root)
            msp.setSpan(
                CenterAlignImageSpan(mContext, bitmap), statePosition, (endPosition - (endSeparator?.length
                    ?: 0)), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            )
        } else {
            if (entity.isAttestation == true && isEnableAttestation == true) {
                val drawable = ResourcesCompat.getDrawable(
                    mContext.resources,
                    when {
                        textSize <= 12 -> {
                            R.drawable.lib_framework_ic_attestation_12
                        }

                        textSize <= 14 -> {
                            R.drawable.lib_framework_ic_attestation_14
                        }

                        textSize <= 16 -> {
                            R.drawable.lib_framework_ic_attestation_16
                        }

                        else -> {
                            R.drawable.lib_framework_ic_attestation_18
                        }
                    }, null
                )
                drawable?.setBounds(0, 0, drawable.intrinsicWidth, drawable.intrinsicHeight)
                val bitmap = officialIcon?.let { icon ->
                    when {
                        textSize <= 12 -> {
                            imageScale(icon, 12f.roundPx(), 12f.roundPx())
                        }

                        textSize <= 14 -> {
                            imageScale(icon, 14f.roundPx(), 14f.roundPx())
                        }

                        textSize <= 16 -> {
                            imageScale(icon, 16f.roundPx(), 16f.roundPx())
                        }

                        else -> {
                            imageScale(icon, 18f.roundPx(), 18f.roundPx())
                        }
                    }
                } ?: drawable?.toBitmap()
                msp.setSpan(
                    bitmap?.let { CenterAlignImageSpan(mContext, it) },
                    (endPosition - (endSeparator?.length ?: 0)) - 1,
                    (endPosition - (endSeparator?.length ?: 0)),
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                )
            }
            colorOne?.let {
                msp.setSpan(ForegroundColorSpan(it), statePosition, endPosition, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            }
        }
        clickBlock?.let {
            msp.setSpan(object : ClickableSpan() {

                override fun updateDrawState(ds: TextPaint) {
                    super.updateDrawState(ds)
                    // 设置文本的颜色
                    ds.color = colorOne ?: Color.parseColor("#FF000000")
                    // 超链接形式的下划线，false 表示不显示下划线，true表示显示下划线
                    ds.isUnderlineText = false
                    // 文字加粗
//                    ds.isFakeBoldText = true
                }

                override fun onClick(widget: View) {
                    it.invoke(entity)
                }
            }, statePosition, endPosition, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        }
        return msp
    }

    /**
     * 下载官方账号认证图标
     */
    fun getOfficialIconBitmap(context: Context, url: String?, backBlock: (Bitmap?) -> Unit) {
        try {
            if (url.isNullOrEmpty()) {
                backBlock.invoke(null)
            } else {
                val path = officialIconMap[url]
                var officialBitmap: Bitmap? = null
                if (!path.isNullOrEmpty()) {
                    officialBitmap = BitmapFactory.decodeFile(path)
                }
                if (officialBitmap != null) {
                    backBlock.invoke(officialBitmap)
                } else {
                    backBlock.invoke(null)
                    Glide.with(context)
                        .downloadOnly()
                        .load(url)
                        .listener(object : RequestListener<File> {
                            override fun onLoadFailed(e: GlideException?, model: Any?, target: Target<File>, isFirstResource: Boolean): Boolean {
                                /* 下载失败 */
                                return false
                            }

                            override fun onResourceReady(resource: File, model: Any, target: Target<File>?, dataSource: DataSource, isFirstResource: Boolean): Boolean {
                                /* 下载成功 */
                                officialIconMap[url] = resource.absolutePath
                                val backBitmap = BitmapFactory.decodeFile(resource.absolutePath)
                                if (backBitmap != null) {
                                    backBlock.invoke(backBitmap)
                                }
                                return false
                            }
                        })
                        .preload()
                }
            }
        } catch (e: java.lang.Exception) {
            e.printStackTrace()
        }
    }

    /**
     * 调整图片大小
     *
     * @param bitmap 源
     * @param dst_w  输出宽度
     * @param dst_h  输出高度
     * @return
     */
    private fun imageScale(bitmap: Bitmap, dst_w: Int, dst_h: Int): Bitmap? {
        val srcW = bitmap.width
        val srcH = bitmap.height
        val scaleW = dst_w.toFloat() / srcW
        val scaleH = dst_h.toFloat() / srcH
        val matrix = Matrix()
        matrix.postScale(scaleW, scaleH)
        val mBitmap = Bitmap.createBitmap(bitmap, 0, 0, srcW, srcH, matrix, true)
        return mBitmap
    }
}
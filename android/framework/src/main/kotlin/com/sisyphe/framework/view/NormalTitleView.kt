package com.sisyphe.framework.view

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.Drawable
import android.util.AttributeSet
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.res.ResourcesCompat
import com.pocket.doraemon.statusBarHeight
import com.sisyphe.framework.R
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.databinding.LibFrameworkLayoutTitleNormalBinding
import com.sisyphe.framework.widget.ShoppingCartView
import dagger.hilt.android.AndroidEntryPoint

/**
 * 正常标题
 */
@Deprecated(
    message = "该类已废弃，请使用 LegoActionBar 代替",
    replaceWith = ReplaceWith(
        expression = "LegoActionBar", imports = ["com.lego"]
    ),
    level = DeprecationLevel.WARNING
)
@AndroidEntryPoint
class NormalTitleView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    var onClickListener: OnClickListener? = null

    private var clickBlock: ((Int) -> Unit)? = null

    private var binding = LibFrameworkLayoutTitleNormalBinding.inflate(LayoutInflater.from(context), this, true)

    init {
        binding.libFrameworkTitleNormalLeft.setRepeatClickListener {
            onClickListener?.onClick(CLICK_LEFT)
            clickBlock?.invoke(CLICK_LEFT)
        }
        binding.libFrameworkTitleNormalTvLeft.setRepeatClickListener {
            onClickListener?.onClick(CLICK_LEFT)
            clickBlock?.invoke(CLICK_LEFT)
        }
        binding.libFrameworkTitleNormalRight.setRepeatClickListener {
            onClickListener?.onClick(CLICK_RIGHT)
            clickBlock?.invoke(CLICK_RIGHT)
        }
        binding.libFrameworkTitleNormalRightImg.setRepeatClickListener {
            onClickListener?.onClick(CLICK_RIGHT)
            clickBlock?.invoke(CLICK_RIGHT)
        }
        binding.libFrameworkTitleNormalTvRight.setRepeatClickListener {
            onClickListener?.onClick(CLICK_RIGHT)
            clickBlock?.invoke(CLICK_RIGHT)
        }
        binding.libFrameworkTitleShare.setRepeatClickListener {
            onClickListener?.onClick(CLICK_RIGHT)
            clickBlock?.invoke(CLICK_RIGHT)
        }
        binding.libFrameworkTitleShoppingCart.setRepeatClickListener {
            onClickListener?.onClick(CLICK_RIGHT)
            clickBlock?.invoke(CLICK_RIGHT)
        }
        binding.libFrameworkTitleNormalStatusBar.apply {
            layoutParams.height = statusBarHeight()
        }
    }

    /**
     *  购物车按钮
     */
    fun titleShoppingCartView(isShow: Boolean): ShoppingCartView {
        if (isShow) {
            binding.libFrameworkTitleShoppingCart.visibility = View.VISIBLE
        } else {
            binding.libFrameworkTitleShoppingCart.visibility = View.GONE
        }
        return binding.libFrameworkTitleShoppingCart
    }

    /**
     * 分享按钮按钮
     */
    fun titleShareView(
        isShow: Boolean,
        iconColorType: ShareImageView.ParamsType? = ShareImageView.ParamsType.COLOR_BLACK,
        iconColor: Int? = null
    ): ShareImageView {
        if (isShow) {
            binding.libFrameworkTitleShare.apply {
                visibility = View.VISIBLE
                iconColorType?.let {
                    if (ShareImageView.ParamsType.CUSTOM == it) {
                        if (iconColor != null) {
                            setColorFilter(iconColor)
                        }
                    } else {
                        setColor(it)
                    }
                }
            }
        } else {
            binding.libFrameworkTitleShare.visibility = View.GONE
        }
        return binding.libFrameworkTitleShare
    }

    /**
     * 设置标题内容
     * @param contentStr 内容
     */
    fun setTitleContent(contentStr: String, contentColor: Int? = null, fontSize: Float? = null) {
        binding.libFrameworkTitleNormalContent.apply {
            text = contentStr
            if (contentColor != null) {
                when (contentColor) {
                    0 -> setTextColor(Color.parseColor("#000000"))
                    1 -> setTextColor(Color.parseColor("#ffffff"))
                    else -> setTextColor(contentColor)
                }
            }
            if (fontSize != null && fontSize > 0) {
                setTextSize(TypedValue.COMPLEX_UNIT_DIP, fontSize)
            }
        }
    }

    /**
     * 设置标题问题透明度
     * @param alpha 透明度
     */
    fun setTitleContentAlpha(alpha: Float) {
        binding.libFrameworkTitleNormalContent.alpha = alpha
    }

    /**
     * 设置左边按钮图标
     *
     * @param iconResources icon资源文件id(特例 0:黑色 1:白色)
     * @param backgroundResources con资源文件id背景
     */
    fun setTitleLeft(iconResources: Int? = null, backgroundResources: Int? = null) {
        binding.libFrameworkTitleNormalLeft.apply {
            setImageDrawable(
                ResourcesCompat.getDrawable(resources, iconResources?.let {
                    when (it) {
                        0 -> R.drawable.lib_framework_ic_back_dark
                        1 -> R.drawable.lib_framework_ic_back_light
                        else -> it
                    }
                } ?: R.drawable.lib_framework_ic_back_dark, null)
            )
            backgroundResources?.let { setBackgroundResource(it) }
        }
    }

    /**
     * 设置左边按钮是否显示
     */
    fun setLeftIconShow(visible: Int) {
        binding.libFrameworkTitleNormalLeft.visibility = visible
    }

    /**
     * 设置右边按钮图标（ttf图标样式）
     *
     * @param content 图标（ttf图标）
     * @param textColor 图标颜色
     * @param textSize 字体大小
     */
    fun setTitleRight(content: String? = null, textColor: Int? = null, textSize: Float? = null) {
        binding.libFrameworkTitleNormalRight.apply {
            if (content.isNullOrEmpty()) {
                visibility = View.GONE
            } else {
                visibility = View.VISIBLE
                text = content
                textColor?.let { setTextColor(it) }
            }
            if (textSize != null && textSize > 0) {
                setTextSize(TypedValue.COMPLEX_UNIT_DIP, textSize)
            }
        }
    }

    fun setTitleRightVisibility(visibility: Int) {
        binding.libFrameworkTitleNormalRight.visibility = visibility
    }

    /**
     * 设置右边按钮图标（ImageView图标样式）
     *
     * @param content 图标
     */
    fun setTitleRightImg(content: Drawable? = null) {
        binding.libFrameworkTitleNormalRightImg.apply {
            visibility = if (content == null) {
                View.GONE
            } else {
                View.VISIBLE
            }
            content?.let { setImageDrawable(it) }
        }
    }

    /**
     * 设置右边按钮文字（普通TextView样式）
     * @param content 文字内容
     * @param textColor 文字颜色
     */
    fun setTitleRightStr(
        content: String? = null,
        textColor: Int? = null,
        fontSize: Float? = null,
        isEnable: Boolean? = null
    ) {
        binding.libFrameworkTitleNormalTvRight.apply {
            if (content.isNullOrEmpty()) {
                visibility = View.GONE
            } else {
                visibility = View.VISIBLE
                text = content
                textColor?.let { setTextColor(it) }
            }
            if (fontSize != null && fontSize > 0) {
                setTextSize(TypedValue.COMPLEX_UNIT_DIP, fontSize)
            }
            isEnable?.let {
                binding.libFrameworkTitleNormalTvRight.isEnabled = it == true
            }
        }
    }

    /**
     * 设置是否显示标题栏中状态栏高度
     * @param visible
     */
    fun setStateBarVisible(visible: Int) {
        binding.libFrameworkTitleNormalStatusBar.visibility = visible
    }

    /**
     * 设置标题栏背景透明度
     *
     * @param alpha 透明值（0-1）
     */
    fun setBgTransparency(alpha: Float) {
        binding.libFrameworkTitleNormalBg.alpha = alpha
    }

    /**
     * 设置标题栏背景颜色
     *
     * @param bgColor 颜色
     */
    fun setBgColor(bgColor: Int = -1) {
        binding.libFrameworkTitleNormalBg.setBackgroundColor(bgColor)
    }

    /**
     * 返回监听
     */
    interface OnClickListener {
        fun onClick(type: Int)
    }

    fun setClickBlock(clickBlock: ((Int) -> Unit)) {
        this.clickBlock = clickBlock
    }

    companion object {
        /**
         * 点击左侧图标/文字
         */
        const val CLICK_LEFT = 0

        /**
         * 点击右侧图标/文字
         */
        const val CLICK_RIGHT = 1
    }

}
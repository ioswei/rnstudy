package com.sisyphe.framework.view

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.util.AttributeSet
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import androidx.annotation.ColorInt
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.res.ResourcesCompat
import com.sisyphe.framework.Cache
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.framework.R
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.databinding.LibFrameworkViewUserFollowItemBinding
import com.sisyphe.framework.utils.jumpPersonal
import com.sisyphe.gaea.entity.UserEntity

class UserFollowItemView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val binding = LibFrameworkViewUserFollowItemBinding.inflate(LayoutInflater.from(context), this, true)

    private var userEntity: UserEntity? = null
    private var clickBlock: ((Int, UserEntity) -> Unit)? = null

    /**
     * 描述显示内容 0：个性签名；1：认证说明；2：自定义内容
     */
    private var describeShowType = 0
    private var describeContent: String = ""

    init {
        binding.libFrameworkViewUserItemState.setRepeatClickListener {
            if (!(("WRITE_OFF" == userEntity?.status) && (userEntity?.focusStatus == 1))) {
                /* 非注销状态 */
                if (LoginJumpUtils.isLoginJump(context, true)) {
                    userEntity?.let { clickBlock?.invoke(0, it) }
                }
            }
        }
        binding.root.setRepeatClickListener {
            userEntity?.userCode?.let { jumpPersonal(it, context) }
        }
    }

    fun bindData(userEntity: UserEntity, clickBlock: ((Int, UserEntity) -> Unit)? = null) {
        this.userEntity = userEntity
        this.clickBlock = clickBlock
        setData(userEntity)
    }

    fun refreshData() {
        userEntity?.let { setData(it) }
    }

    private fun setData(userEntity: UserEntity) {
        val itemUserCode = userEntity.userCode
        val loginUserCode = Cache.userInfo?.userCode

        binding.libFrameworkViewUserItemName.setTextColor(Color.parseColor("#FF1D1D12"))
        binding.libFrameworkViewUserItemDescribe.visibility = View.VISIBLE
        binding.libFrameworkViewUserItemCancelLabel.root.visibility = View.GONE
        binding.libFrameworkViewUserItemHead.apply {
            bindData(userEntity)
        }
        var mName = userEntity.name
        if ("WRITE_OFF" == userEntity.status) {
            /*用户注销*/
            binding.libFrameworkViewUserItemName.setTextColor(Color.parseColor("#FF7A7A7A"))
            binding.libFrameworkViewUserItemDescribe.visibility = View.INVISIBLE
            binding.libFrameworkViewUserItemCancelLabel.root.visibility = View.VISIBLE
            mName = ""
            binding.libFrameworkViewUserItemState.setBackgroundResource(R.drawable.lib_framework_shape_corners_gray_30)
            binding.libFrameworkViewUserItemStateContent.setTextColor(Color.parseColor("#C1C1C1"))
        } else {
            binding.libFrameworkViewUserItemState.setBackgroundResource(R.drawable.lib_framework_selector_gray_green)
            context?.resources?.let {
                binding.libFrameworkViewUserItemStateContent.setTextColor(
                    ResourcesCompat.getColorStateList(it, R.color.lib_framework_select_white_gray_2, null)
                )
            }
        }
        binding.libFrameworkViewUserItemName.apply {
            text = mName
        }
        binding.libFrameworkViewUserItemIcon.apply {
            bindData(userEntity)
        }

        val personalDesc = if (describeShowType == 0) {
            if (userEntity.displayMessage != "" && "null" != userEntity.displayMessage) {
                userEntity.displayMessage
            } else {
                "这个人很懒，什么都没有介绍。"
            }
        } else if (describeShowType == 1) {
            userEntity.authDesc
        } else {
            describeContent
        }

        binding.libFrameworkViewUserItemDescribe.text = personalDesc
        var drawableLeftResources = R.drawable.lib_framework_ic_fallow_add_white
        var fallowStateText = "关注"
        binding.libFrameworkViewUserItemState.isSelected = true
        binding.libFrameworkViewUserItemStateContent.isSelected = true
        when (userEntity.focusStatus) {
            null -> {
                /*+关注*/
                drawableLeftResources = if ("WRITE_OFF" == userEntity.status) {
                    R.drawable.lib_framework_ic_fallow_add_gray
                } else {
                    R.drawable.lib_framework_ic_fallow_add_white
                }
                fallowStateText = "关注"
                binding.libFrameworkViewUserItemState.isSelected = true
                binding.libFrameworkViewUserItemStateContent.isSelected = true
            }
            1 -> {
                /*+关注*/
                drawableLeftResources = if ("WRITE_OFF" == userEntity.status) {
                    R.drawable.lib_framework_ic_fallow_add_gray
                } else {
                    R.drawable.lib_framework_ic_fallow_add_white
                }
                fallowStateText = "关注"
                binding.libFrameworkViewUserItemState.isSelected = true
                binding.libFrameworkViewUserItemStateContent.isSelected = true
            }
            2 -> {
                /*已关注*/
                drawableLeftResources = //if ("WRITE_OFF" == userEntity.status) {
//                        R.drawable.lib_framework_ic_fallow_already_gray
//                    } else {
                    R.drawable.lib_framework_ic_fallow_already
//                    }
                fallowStateText = "已关注"
                binding.libFrameworkViewUserItemState.isSelected = false
                binding.libFrameworkViewUserItemStateContent.isSelected = false
            }
            3 -> {
                /*互相关注*/
                drawableLeftResources = if ("WRITE_OFF" == userEntity.status) {
                    R.drawable.lib_framework_ic_fallow_all_gray
                } else {
                    R.drawable.lib_framework_ic_fallow_all
                }
                fallowStateText = "互相关注"
                binding.libFrameworkViewUserItemState.isSelected = false
                binding.libFrameworkViewUserItemStateContent.isSelected = false
            }
        }
        // 如果用户为当前用户，则隐藏加关注等状态按钮
        if (itemUserCode == loginUserCode || ("WRITE_OFF" == userEntity.status)) {
            binding.libFrameworkViewUserItemState.visibility = View.INVISIBLE
        } else {
            binding.libFrameworkViewUserItemState.visibility = View.VISIBLE
        }
        val drawableLeft = context?.resources?.let { ResourcesCompat.getDrawable(it, drawableLeftResources, null) }
        drawableLeft?.setBounds(0, 0, drawableLeft.minimumWidth, drawableLeft.minimumHeight)
        binding.libFrameworkViewUserItemStateContent.apply {
            setCompoundDrawables(drawableLeft, null, null, null)
            text = fallowStateText
        }
    }

    /**
     *
     */
    fun setTitleParams(
        nameTextSize: Float? = null,
        @ColorInt nameTextColor: Int? = null,
        nameTypeface: Int? = null
    ) {
        binding.libFrameworkViewUserItemName.apply {
            nameTextSize?.let {
                setTextSize(TypedValue.COMPLEX_UNIT_DIP, nameTextSize)
            }
            nameTextColor?.let {
                setTextColor(nameTextColor)
            }
            nameTypeface?.let {
                typeface = Typeface.defaultFromStyle(nameTypeface)
            }
        }
    }

    /**
     * @param describeShowType 描述显示内容 0：个性签名；1：认证说明
     */
    fun setDescribeParams(
        describeTextSize: Float? = null,
        @ColorInt describeTextColor: Int? = null,
        describeShowType: Int? = null,
        describeContent: String? = null
    ) {
        binding.libFrameworkViewUserItemDescribe.apply {
            describeTextSize?.let {
                setTextSize(TypedValue.COMPLEX_UNIT_DIP, describeTextSize)
            }
            describeTextColor?.let {
                setTextColor(describeTextColor)
            }
        }
        this.describeShowType = describeShowType ?: 0
        this.describeContent = describeContent ?: ""
    }

}
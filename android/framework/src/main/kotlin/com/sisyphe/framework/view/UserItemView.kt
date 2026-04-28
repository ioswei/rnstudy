package com.sisyphe.framework.view

import android.content.Context
import android.graphics.Color
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.res.ResourcesCompat
import com.sisyphe.framework.R
import com.sisyphe.framework.databinding.LibFrameworkViewUserItemBinding
import com.sisyphe.framework.utils.setDrawable
import com.sisyphe.gaea.entity.UserEntity

class UserItemView @JvmOverloads constructor(
        context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val binding = LibFrameworkViewUserItemBinding.inflate(LayoutInflater.from(context), this, true)

    private var userEntity: UserEntity? = null
    private var clickBlock: ((Int, UserEntity) -> Unit)? = null
    private var mDescribe: String = ""
    private var onlyShow: Boolean = true

    fun bindData(userEntity: UserEntity, clickBlock: ((Int, UserEntity) -> Unit)? = null) {
        this.userEntity = userEntity
        this.clickBlock = clickBlock
        setData()
    }

    private fun setData() {
        binding.libFrameworkViewUserItemHead.apply {
            bindData(userEntity)
        }
        binding.libFrameworkViewUserItemName.apply {
            text = if ("WRITE_OFF" == userEntity?.status) {
                ""
            } else {
                userEntity?.name
            }
            setTextColor(
                    if ("WRITE_OFF" == userEntity?.status) {
                        Color.parseColor("#FF7A7A7A")
                    } else {
                        Color.parseColor("#FF1D1D12")
                    }
            )
        }
        binding.libFrameworkViewUserItemIcon.apply {
            bindData(userEntity)
        }
        binding.libFrameworkViewUserItemCancelLabel.apply {
            visibility = if ("WRITE_OFF" == userEntity?.status) {
                View.VISIBLE
            } else {
                View.GONE
            }
        }
        binding.libFrameworkViewUserItemDescribe.apply {
            val personalDesc = if (onlyShow) {
                mDescribe
            } else {
                if (userEntity?.displayMessage != "" && "null" != userEntity?.displayMessage) {
                    userEntity?.displayMessage
                } else {
                    mDescribe
                }
            }
            text = personalDesc
        }
    }

    /**
     * 设置描述字段内容
     * @param describe 描述内容
     * @param onlyShow 是否只显示传入的描述内容
     */
    fun setDescribe(describe: String, onlyShow: Boolean) {
        mDescribe = describe
        this.onlyShow = onlyShow
    }

}
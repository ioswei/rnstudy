package com.sisyphe.user.activity.adapter

import android.view.View
import android.widget.ImageView
import android.widget.TextView
import com.alibaba.android.arouter.launcher.ARouter
import com.chad.library.adapter.base.BaseQuickAdapter
import com.chad.library.adapter.base.BaseViewHolder
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.gaea.pojo.response.UserPrivacyResponse
import com.sisyphe.toolkit.Router
import com.sisyphe.mobile.R

class PrivacySettingAdapter(
    datas: MutableList<UserPrivacyResponse.Checkbox>?,
    var onBlock: ((position: Int, privacyItems: MutableList<UserPrivacyResponse.Checkbox>) -> Unit)? = null
) : BaseQuickAdapter<UserPrivacyResponse.Checkbox, BaseViewHolder>(R.layout.lib_user_activity_personal_privacy_item, datas) {

    private var lastType = -1

    override fun convert(helper: BaseViewHolder, checkbox: UserPrivacyResponse.Checkbox) {
        val line: View = helper.getView(R.id.lib_user_activity_personal_privacy_item_line)
        val name: TextView = helper.getView(R.id.lib_user_activity_personal_privacy_item_name)
        val checkBoxView: ImageView = helper.getView(R.id.lib_user_activity_personal_privacy_item_cb)
        val tag: TextView = helper.getView(R.id.lib_user_activity_personal_privacy_tag)
        val backBtn: ImageView = helper.getView(R.id.lib_user_activity_personal_privacy_item_black_btn)
        val describeView: TextView = helper.getView(R.id.lib_user_activity_personal_privacy_item_describe)
        if (helper.layoutPosition >= mData.size) {
            return
        }

        val tagText = when (checkbox.type) {
            1 -> {
                "个人主页"
            }

            2 -> {
                "消息设置"
            }

            3 -> {
                "黑名单"
            }

            4 -> {
                "推荐管理"
            }

            else -> {
                ""
            }
        }

        if (helper.layoutPosition == 0) {
            line.visibility = View.GONE
            tag.apply {
                text = tagText
                visibility = View.VISIBLE
            }
            lastType = checkbox.type ?: -1
        } else {
            if (lastType != -1 && lastType != checkbox.type) {
                //和上一个tag不一样，才显示tag
                tag.apply {
                    visibility = View.VISIBLE
                    text = tagText
                }
                line.visibility = View.GONE

                checkBoxView.visibility = View.GONE
                backBtn.visibility = View.GONE
                when (checkbox.optionType) {
                    "1" -> checkBoxView.visibility = View.VISIBLE
                    "2" -> backBtn.visibility = View.VISIBLE
                }
                helper.itemView.setRepeatClickListener {
                    if (5 == checkbox.type) {
                        ARouter.getInstance()
                            .build(Router.ActivityScope.personalInfoCheck)
                            .navigation()
                    }
                }
                describeView.apply {
                    text = checkbox.description
                    visibility = if (!checkbox.description.isNullOrEmpty()) {
                        View.VISIBLE
                    } else {

                        View.GONE
                    }
                }

            } else {
                tag.visibility = View.GONE
                line.visibility = View.VISIBLE
            }
        }
        name.text = checkbox.name
        if (checkbox.able) {
            checkBoxView.setImageResource(R.drawable.lib_user_ic_checkbox_white_green_open)
        } else {
            checkBoxView.setImageResource(R.drawable.lib_user_ic_checkbox_white_gray_close)
        }

        checkBoxView.setRepeatClickListener {
            onBlock?.invoke(helper.layoutPosition, mData)
        }
    }

    fun updateData(privacyResponse: UserPrivacyResponse?) {
        if (privacyResponse == null || privacyResponse.data.isNullOrEmpty()) {
            return
        }
        val privacyBeans = privacyResponse.data
        if (privacyBeans != null) {
            for (i in 0 until privacyBeans.size) {
                val privacyBean = privacyBeans[i]
                for (j in 0 until mData.size) {
                    val mPrivacyItem = mData[j]
                    if (privacyBean.privacyId == mPrivacyItem.privacyId) {
                        mPrivacyItem.able = privacyBean.able
                    }
                }
            }
            notifyDataSetChanged()
        }
    }
}
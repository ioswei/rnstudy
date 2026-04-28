package com.sisyphe.user.fragment

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.FragmentManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.pocket.doraemon.screenHeight
import com.pocket.doraemon.screenWidth
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.toolkit.roundPx
import com.sisyphe.mobile.R
import com.sisyphe.user.activity.adapter.LogoutAccount2DialogAdapter
import com.sisyphe.mobile.databinding.LibUserFragmentDialogLogoutAccountBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel

class LogoutAccountDialogFragment : DialogFragment() {
    private var onDialogListener: OnDialogListener? = null
    private var mainBinding: LibUserFragmentDialogLogoutAccountBinding? = null
    private val mAdapter by lazy { LogoutAccount2DialogAdapter() }
    private val mLayoutManager = LinearLayoutManager(context, RecyclerView.VERTICAL, false)

    //是否同意删除
    private var isAgreement = false

    companion object {
        fun instance(): LogoutAccountDialogFragment {
            return LogoutAccountDialogFragment()
        }
    }

    fun isAgreementSet(agreement: Boolean) {
        this.isAgreement = agreement
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NO_TITLE, R.style.Theme_AppCompat_Dialog)
        isCancelable = true
    }

    override fun onStart() {
        val dialog = dialog
        if (null != dialog) {
            val window = dialog.window
            if (null != window) {
                window.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
                val layoutParams = window.attributes
                layoutParams.width = screenWidth - 104f.roundPx()
                layoutParams.height = (screenHeight * 0.580f).toInt()
                layoutParams.gravity = Gravity.CENTER
                window.setWindowAnimations(R.style.lib_user_dialog_scale_anim)
                window.attributes = layoutParams
            }
        }
        super.onStart()
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        mainBinding = LibUserFragmentDialogLogoutAccountBinding.inflate(inflater, container, false)
        return mainBinding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        mainBinding?.libUserFragmentDialogLogoutAccountContentRecyclerView.apply {
            this?.layoutManager = mLayoutManager
            this?.adapter = mAdapter
        }

        mockBean()

        mainBinding?.libUserFragmentDialogLogoutAccountCheckbox?.isChecked = isAgreement
        setEnableCommitButton(isAgreement)

        mainBinding?.libUserFragmentDialogLogoutAccountCheckbox?.setOnCheckedChangeListener { _, b ->
            setEnableCommitButton(b)
        }
        mainBinding?.libUserFragmentDialogLogoutAccountConfirm?.setRepeatClickListener {
            onDialogListener?.onSure()
            dismissAllowingStateLoss()
        }
    }

    private fun setEnableCommitButton(isAgreement: Boolean) {
        mainBinding?.libUserFragmentDialogLogoutAccountConfirm?.isEnabled = isAgreement
    }

    override fun onDestroy() {
        super.onDestroy()
        mainBinding = null
    }

    private fun mockBean() {
        val dialogBeans = mutableListOf<LogoutAccount2DialogAdapter.DialogBean>()
        val dialogBean1 = LogoutAccount2DialogAdapter.DialogBean(title = "资产类", desc = "该账号在西西弗的账号信息、身份信息、会员权益（线上+线下，该项将直接影响您的线下门店权益）")
        val dialogBean2 = LogoutAccount2DialogAdapter.DialogBean(title = "", desc = "如已实名认证，将删除该账号的实名信息")
        val dialogBean3 = LogoutAccount2DialogAdapter.DialogBean(title = "", desc = "该账号下在西西弗的虚拟财产（积分、优惠劵等）、交易记录")
        val dialogBean4 = LogoutAccount2DialogAdapter.DialogBean(title = "内容类", desc = "该账号在西西弗发布的所有内容")
        val dialogBean5 = LogoutAccount2DialogAdapter.DialogBean(title = "", desc = "该账号在西西弗点赞、收藏的内容、参与的文化活动信息")
        val dialogBean6 = LogoutAccount2DialogAdapter.DialogBean(title = "", desc = "该账号在西西弗所有的关注关系以及所有好友对话私信内容")

        dialogBeans.add(dialogBean1)
        dialogBeans.add(dialogBean2)
        dialogBeans.add(dialogBean3)
        dialogBeans.add(dialogBean4)
        dialogBeans.add(dialogBean5)
        dialogBeans.add(dialogBean6)

        mAdapter.addAllData(dialogBeans)
    }

    fun show(fragmentManager: FragmentManager, onDialogListener: OnDialogListener?) {
        this.onDialogListener = onDialogListener
        fragmentManager.beginTransaction().add(this, tag).commitAllowingStateLoss()
    }

    interface OnDialogListener {
        fun onCancel()
        fun onSure()
    }
}
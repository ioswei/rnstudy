package com.sisyphe.login.widget


import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.sisyphe.framework.R
import com.sisyphe.framework.databinding.LibLoginDialogAreaCodeBinding
import com.sisyphe.login.adapter.LoginAreaCodeAdapter


/**
 * 由于是使用Dialog实现，所以不可以添加其他的fragment
 */
class AreaCodeSlidDialogFragment(private val selectedAreaCode: String?, val onClickListener: OnClickListener) : BottomSheetDialogFragment() {

    private var binding: LibLoginDialogAreaCodeBinding? = null

    private val mAreaCodes = arrayListOf<LoginAreaCodeAdapter.AreaCode>()

    private var adapter: LoginAreaCodeAdapter? = null

    private var dialog: MyDialog? = null

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        return MyDialog(requireContext(), theme).also { dialog = it }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = LibLoginDialogAreaCodeBinding.inflate(inflater, container, false)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        initAreaCodeData(selectedAreaCode)
        view.findViewById<View>(R.id.iv_close).setOnClickListener {
            dialog?.cancel()
        }
        adapter = LoginAreaCodeAdapter(mAreaCodes)
        val layoutManager = LinearLayoutManager(view.context)
        binding?.recyclerView?.layoutManager = layoutManager
        layoutManager.orientation = RecyclerView.VERTICAL
        binding?.recyclerView?.adapter = adapter
        adapter?.setOnItemClickListener(object : LoginAreaCodeAdapter.OnItemClickListener {
            override fun onItemClick(view: View?, datas: List<LoginAreaCodeAdapter.AreaCode>, position: Int) {
                val areaCode: LoginAreaCodeAdapter.AreaCode = datas[position]
                areaCode.setSelect(true)
                onClickListener.onConfirm(areaCode)
                dismiss()
            }

            override fun onItemLongClick(view: View?, datas: List<LoginAreaCodeAdapter.AreaCode>, position: Int) {
            }
        })

        //去掉父布局的背景
        val parent = view.parent as View
        parent.setBackgroundColor(Color.TRANSPARENT)
    }

    override fun onDestroy() {
        binding = null
        super.onDestroy()
    }

    private inner class MyDialog(context: Context, theme: Int) : BottomSheetDialog(context, theme) {

        override fun cancel() {
            val behavior: BottomSheetBehavior<*> = behavior
            if (BottomSheetBehavior.STATE_HIDDEN == behavior.state) {
                super.cancel()
            } else {
                behavior.setState(BottomSheetBehavior.STATE_HIDDEN)
            }
        }

        override fun onStart() {
            setup()
            super.onStart()
            val behavior: BottomSheetBehavior<*> = behavior
            view?.postDelayed(
                { behavior.setState(BottomSheetBehavior.STATE_EXPANDED) }, 300
            )
        }

        private fun setup() {
            val behavior: BottomSheetBehavior<*> = behavior
            behavior.skipCollapsed = true
            behavior.peekHeight = 0
        }
    }

    private fun initAreaCodeData(selectedAreaCode: String?): List<LoginAreaCodeAdapter.AreaCode?> {
        if (mAreaCodes.size > 0) {
            dealInitAreaCode(selectedAreaCode)
            return mAreaCodes
        }
        val cn = LoginAreaCodeAdapter.AreaCode()
        cn.setDesc("中国大陆 +86 ")
        cn.setAreaVal("+86")
        cn.setSelect(true)
        val hk = LoginAreaCodeAdapter.AreaCode()
        hk.setDesc("中国香港 +852")
        hk.setAreaVal("+852")
        hk.setSelect(false)
        val macao = LoginAreaCodeAdapter.AreaCode()
        macao.setDesc("中国澳门 +853")
        macao.setAreaVal("+853")
        macao.setSelect(false)
        val tw = LoginAreaCodeAdapter.AreaCode()
        tw.setDesc("中国台湾 +886")
        tw.setAreaVal("+886")
        tw.setSelect(false)
        mAreaCodes.add(cn)
        mAreaCodes.add(hk)
        mAreaCodes.add(macao)
        mAreaCodes.add(tw)
        dealInitAreaCode(selectedAreaCode)
        return mAreaCodes
    }

    private fun dealInitAreaCode(selectedAreaCode: String?) {
        for (areaCode in mAreaCodes) {
            val areaVal: String? = areaCode.getAreaVal()
            if (selectedAreaCode == null && areaVal == null) {
                return
            }
            if (selectedAreaCode!!.trim { it <= ' ' } == areaVal) {
                areaCode.setSelect(true)
            } else {
                areaCode.setSelect(false)
            }
        }
    }

    interface OnClickListener {
        fun onConfirm(areaCode: LoginAreaCodeAdapter.AreaCode?)
        fun onCancel()
    }
}

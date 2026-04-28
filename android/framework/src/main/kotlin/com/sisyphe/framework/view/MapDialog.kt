package com.sisyphe.framework.view

import android.app.Dialog
import android.content.Context
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import com.sisyphe.framework.R
import com.sisyphe.framework.databinding.LibImDialogMapLayoutBinding
import com.sisyphe.framework.view.adapter.MapAdapter
import com.sisyphe.gaea.entity.MapBean

/**
 *Created by chm
 *on 2020/11/10
 */
class MapDialog(context: Context) : Dialog(context), View.OnClickListener {

    lateinit var binding: LibImDialogMapLayoutBinding

    private val mapAdapter by lazy { MapAdapter(context) }

    var mDialogCallBack: DialogCallBack? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = LibImDialogMapLayoutBinding.inflate(LayoutInflater.from(context))
        setContentView(binding.root)
        val window = window
        if (window != null) {
            val layoutParams = window.attributes
            layoutParams.width = ViewGroup.LayoutParams.MATCH_PARENT
            layoutParams.height = ViewGroup.LayoutParams.WRAP_CONTENT
            layoutParams.gravity = Gravity.BOTTOM
            window.setBackgroundDrawableResource(android.R.color.transparent)
            window.attributes = layoutParams
            window.setWindowAnimations(R.style.lib_framework_theme_dialog_up_animation)
        }
        initView()
        initListener()
    }

    fun initData(newMaps: MutableList<MapBean>) {
        mapAdapter.loadData(newMaps)
    }

    private fun initListener() {
        binding.libFrameworkMapCancelBtn.setOnClickListener(this)
    }

    private fun initView() {
        with(binding.libFrameworkMapRecyclerview) {
            layoutManager = LinearLayoutManager(context)
            adapter = mapAdapter
        }
        with(mapAdapter) {
            this.listener = object : MapAdapter.OnMapClickListener {
                override fun onClick(map: MapBean) {
                    mDialogCallBack?.onCallBack(map)
                }

            }
        }
    }

    override fun onClick(v: View?) {
        if (v?.id == R.id.lib_framework_map_cancel_btn) {
            this.dismiss()
        }
    }

    interface DialogCallBack {
        fun onCallBack(data: MapBean)
    }

}
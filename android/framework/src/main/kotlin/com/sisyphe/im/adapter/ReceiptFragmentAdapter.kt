package com.sisyphe.im.adapter

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentPagerAdapter

/**
 *Created by chm
 *on 2020/12/18
 */

class ReceiptFragmentAdapter(fm: FragmentManager) : FragmentPagerAdapter(fm) {
    var list: MutableList<Fragment> = mutableListOf()
    override fun getCount(): Int {
        return list.size
    }

    override fun getItem(position: Int): Fragment {
        return list[position]
    }

    fun initData(datas: MutableList<Fragment>) {
        if (datas != null) {
            list = datas
        }
        notifyDataSetChanged()
    }

}
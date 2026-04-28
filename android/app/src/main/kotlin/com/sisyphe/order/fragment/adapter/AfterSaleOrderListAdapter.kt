package com.sisyphe.order.fragment.adapter

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentPagerAdapter

class AfterSaleOrderListAdapter(fm: FragmentManager, private val titleList: ArrayList<String>) : FragmentPagerAdapter(fm) {

    private var list = mutableListOf<Fragment>()

    override fun getCount(): Int {
        return list.size
    }

    override fun getItem(position: Int): Fragment {
        return list[position]
    }

    override fun getPageTitle(position: Int): CharSequence {
        return titleList[position]
    }

    fun initData(arrayList: ArrayList<Fragment>) {
        list.addAll(arrayList)
        notifyDataSetChanged()
    }

}
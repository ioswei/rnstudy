package com.sisyphe.market.activity.adapter

import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentPagerAdapter
import androidx.fragment.app.FragmentTransaction


class ProductDetailBannerAdapter(val fm: FragmentManager, private val mFragments: MutableList<Fragment>) : FragmentPagerAdapter(fm) {

    private var mCurTransaction: FragmentTransaction? = null

    override fun getItem(position: Int): Fragment {
        return mFragments[position]
    }

    override fun getCount(): Int {
        return mFragments.size
    }

    /**
     * 清除缓存fragment,解决刷新导致无法加载问题
     * @param container ViewPager
     */
    fun clear(container: ViewGroup) {
        if (this.mCurTransaction == null) {
            this.mCurTransaction = fm.beginTransaction()
        }
        for (i in 0 until mFragments.size) {
            val fragment: Fragment? = fm.findFragmentByTag("android:switcher:${container.id}:${getItemId(i)}")
            if (fragment != null) {
                mCurTransaction?.remove(fragment)
            }
        }
        mCurTransaction?.commitNowAllowingStateLoss()
    }
}
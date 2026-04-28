package com.sisyphe.mirror.view

import android.content.Context
import android.graphics.Color
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import com.google.android.material.tabs.TabLayout
import com.sisyphe.framework.utils.MirrorEnum
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMirrorActivityTabNaviBinding
import com.sisyphe.mobile.databinding.LibMirrorActivityTabNaviItemCustomBinding
import dagger.hilt.android.AndroidEntryPoint

/**
 * 镜像店与问闻书店通用Tab_Navi导航栏
 * 注意：适用于4tab位镜像店与问闻书店
 */
@AndroidEntryPoint
class MirrorTabNaviView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : ConstraintLayout(context, attrs, defStyleAttr) {
    private var mainBinding: LibMirrorActivityTabNaviBinding? = null
    private var itemTabBinding: LibMirrorActivityTabNaviItemCustomBinding? = null
    private var tabBar: TabLayout? = null
    private var storeType: MirrorEnum.StoreTypeEnum = MirrorEnum.StoreTypeEnum.MIRROR
    private var tabListener: TabNaviListener? = null


    init {
        mainBinding = LibMirrorActivityTabNaviBinding.inflate(LayoutInflater.from(context), this, true)
        initView()
    }

    private fun initView() {
        tabBar = mainBinding?.libMirrorActivityTabNaviBar
        tabBar?.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) {
                val position = tab.position
                tabListener?.onTabNaviSelected(position)
                setSelectStatus(position)
            }

            override fun onTabUnselected(tab: TabLayout.Tab?) {
            }

            override fun onTabReselected(tab: TabLayout.Tab?) {
            }

        })
    }

    /**
     * 初始化TAB导航栏
     */
    fun setTabBar(type: MirrorEnum.StoreTypeEnum, listener: TabNaviListener) {
        storeType = type
        tabListener = listener
        when (storeType) {
            MirrorEnum.StoreTypeEnum.WINWILL -> {
                tabBar?.setBackgroundColor(Color.parseColor("#050B1B"))
                addTab2InitWinWill()
            }

            MirrorEnum.StoreTypeEnum.MIRROR -> {
                tabBar?.setBackgroundColor(Color.parseColor("#146B6B6B"))
                addTab2InitMirror()
            }

            MirrorEnum.StoreTypeEnum.TRAVEL -> {
                tabBar?.setBackgroundColor(Color.parseColor("#146B6B6B"))
                addTab2InitTravel()
            }
        }

    }

    private fun setSelectStatus(position: Int) {
        val tabCount = tabBar?.tabCount ?: 0
        for (i in 0 until tabCount) {
            if (i == position) {
                onItemTabSelected(i)
            } else {
                onItemTabUnSelect(i)
            }
        }
    }

    /**
     * 初始化添加镜像店itemTab到View中
     */
    private fun addTab2InitMirror() {
        tabBar?.newTab()?.setCustomView(
            getTabCustomView(
                MirrorEnum.Tab2MirrorEnum.MIRROR_STORE.tabName,
                MirrorEnum.Tab2MirrorEnum.MIRROR_STORE.normalIco
            )
        )?.let { tab -> tabBar?.addTab(tab) }
        tabBar?.newTab()?.setCustomView(
            getTabCustomView(
                MirrorEnum.Tab2MirrorEnum.MIRROR_PRODUCT.tabName,
                MirrorEnum.Tab2MirrorEnum.MIRROR_PRODUCT.normalIco
            )
        )?.let { tab -> tabBar?.addTab(tab) }
        tabBar?.newTab()?.setCustomView(
            getTabCustomView(
                MirrorEnum.Tab2MirrorEnum.MIRROR_CATEGORY.tabName,
                MirrorEnum.Tab2MirrorEnum.MIRROR_CATEGORY.normalIco
            )
        )?.let { tab -> tabBar?.addTab(tab) }
        tabBar?.newTab()?.setCustomView(
            getTabCustomView(
                MirrorEnum.Tab2MirrorEnum.MIRROR_DYNAMIC.tabName,
                MirrorEnum.Tab2MirrorEnum.MIRROR_DYNAMIC.normalIco
            )
        )?.let { tab -> tabBar?.addTab(tab) }
        val tabCount = tabBar?.tabCount ?: 0
        for (i in 1 until tabCount) {
            onItemTabUnSelect(i)
        }
        //默认选中
        tabBar?.getTabAt(MirrorEnum.Tab2MirrorEnum.MIRROR_STORE.index)?.select()
    }

    /**
     * 初始化添加概念店（问闻书店）itemTab到View中
     */
    private fun addTab2InitWinWill() {
        tabBar?.newTab()?.setCustomView(
            getTabCustomView(
                MirrorEnum.Tab2WinEnum.WIN_STORE.tabName,
                MirrorEnum.Tab2WinEnum.WIN_STORE.normalIco
            )
        )?.let { tab -> tabBar?.addTab(tab) }
        tabBar?.newTab()?.setCustomView(
            getTabCustomView(
                MirrorEnum.Tab2WinEnum.WIN_PRODUCT.tabName,
                MirrorEnum.Tab2WinEnum.WIN_PRODUCT.normalIco
            )
        )?.let { tab -> tabBar?.addTab(tab) }
        tabBar?.newTab()?.setCustomView(
            getTabCustomView(
                MirrorEnum.Tab2WinEnum.WIN_CATEGORY.tabName,
                MirrorEnum.Tab2WinEnum.WIN_CATEGORY.normalIco
            )
        )?.let { tab -> tabBar?.addTab(tab) }
        tabBar?.newTab()?.setCustomView(
            getTabCustomView(
                MirrorEnum.Tab2WinEnum.WIN_DYNAMIC.tabName,
                MirrorEnum.Tab2WinEnum.WIN_DYNAMIC.normalIco
            )
        )?.let { tab -> tabBar?.addTab(tab) }
        val tabCount = tabBar?.tabCount ?: 0
        for (i in 1 until tabCount) {
            onItemTabUnSelect(i)
        }
        //默认选中
        tabBar?.getTabAt(MirrorEnum.Tab2WinEnum.WIN_STORE.index)?.select()
    }

    /**
     * 初始化添加概念店（上海世茂店）itemTab到View中
     */
    private fun addTab2InitTravel() {
        tabBar?.newTab()?.setCustomView(
            getTabCustomView(
                MirrorEnum.Tab2TravelEnum.TRAVEL_STORE.tabName,
                MirrorEnum.Tab2TravelEnum.TRAVEL_STORE.normalIco
            )
        )?.let { tab -> tabBar?.addTab(tab) }
        tabBar?.newTab()?.setCustomView(
            getTabCustomView(
                MirrorEnum.Tab2TravelEnum.TRAVEL_PRODUCT.tabName,
                MirrorEnum.Tab2TravelEnum.TRAVEL_PRODUCT.normalIco
            )
        )?.let { tab -> tabBar?.addTab(tab) }
        tabBar?.newTab()?.setCustomView(
            getTabCustomView(
                MirrorEnum.Tab2TravelEnum.TRAVEL_CATEGORY.tabName,
                MirrorEnum.Tab2TravelEnum.TRAVEL_CATEGORY.normalIco
            )
        )?.let { tab -> tabBar?.addTab(tab) }
        tabBar?.newTab()?.setCustomView(
            getTabCustomView(
                MirrorEnum.Tab2TravelEnum.TRAVEL_DYNAMIC.tabName,
                MirrorEnum.Tab2TravelEnum.TRAVEL_DYNAMIC.normalIco
            )
        )?.let { tab -> tabBar?.addTab(tab) }
        val tabCount = tabBar?.tabCount ?: 0
        for (i in 1 until tabCount) {
            onItemTabUnSelect(i)
        }
        //默认选中
        tabBar?.getTabAt(MirrorEnum.Tab2TravelEnum.TRAVEL_STORE.index)?.select()
    }

    /**
     * 设置选中
     */
    private fun onItemTabSelected(position: Int) {
        //镜像店
        when (storeType) {
            MirrorEnum.StoreTypeEnum.MIRROR -> {
                //标准店
                tabBar?.getTabAt(position)?.customView?.findViewById<ImageView>(R.id.lib_mirror_store_home_tab_ico)
                    ?.setImageResource(getItemTab2Mirror(position)?.selectedIco ?: 0)
                tabBar?.getTabAt(position)?.customView?.findViewById<TextView>(R.id.lib_mirror_store_home_tab_name)
                    ?.setTextColor(
                        Color.parseColor("#046626")
                    )
            }

            MirrorEnum.StoreTypeEnum.WINWILL -> {
                //问闻书店
                tabBar?.getTabAt(position)?.customView?.findViewById<ImageView>(R.id.lib_mirror_store_home_tab_ico)
                    ?.setImageResource(getItemTab2Win(position)?.selectedIco ?: 0)
                tabBar?.getTabAt(position)?.customView?.findViewById<TextView>(R.id.lib_mirror_store_home_tab_name)
                    ?.setTextColor(
                        Color.parseColor("#DFA450")
                    )
            }

            MirrorEnum.StoreTypeEnum.TRAVEL -> {
                //旅行主题书店（上海世茂店）
                tabBar?.getTabAt(position)?.customView?.findViewById<ImageView>(R.id.lib_mirror_store_home_tab_ico)
                    ?.setImageResource(getItemTab2Travel(position)?.selectedIco ?: 0)
                tabBar?.getTabAt(position)?.customView?.findViewById<TextView>(R.id.lib_mirror_store_home_tab_name)
                    ?.setTextColor(
                        Color.parseColor("#D6333A")
                    )
            }
        }
    }

    /**
     * 设置未选中
     */
    private fun onItemTabUnSelect(index: Int) {
        //镜像店
        when (storeType) {
            MirrorEnum.StoreTypeEnum.MIRROR -> {
                //标准店
                tabBar?.getTabAt(index)?.customView?.findViewById<ImageView>(R.id.lib_mirror_store_home_tab_ico)
                    ?.setImageResource(getItemTab2Mirror(index)?.normalIco ?: 0)
                tabBar?.getTabAt(index)?.customView?.findViewById<TextView>(R.id.lib_mirror_store_home_tab_name)
                    ?.setTextColor(
                        Color.parseColor("#010000")
                    )
            }

            MirrorEnum.StoreTypeEnum.WINWILL -> {
                //问闻书店
                tabBar?.getTabAt(index)?.customView?.findViewById<ImageView>(R.id.lib_mirror_store_home_tab_ico)
                    ?.setImageResource(getItemTab2Win(index)?.normalIco ?: 0)
                tabBar?.getTabAt(index)?.customView?.findViewById<TextView>(R.id.lib_mirror_store_home_tab_name)
                    ?.setTextColor(
                        Color.parseColor("#FFFFFF")
                    )
            }

            MirrorEnum.StoreTypeEnum.TRAVEL -> {
                //旅行主题书店（上海世茂店）
                tabBar?.getTabAt(index)?.customView?.findViewById<ImageView>(R.id.lib_mirror_store_home_tab_ico)
                    ?.setImageResource(getItemTab2Travel(index)?.normalIco ?: 0)
                tabBar?.getTabAt(index)?.customView?.findViewById<TextView>(R.id.lib_mirror_store_home_tab_name)
                    ?.setTextColor(
                        Color.parseColor("#010000")
                    )
            }
        }
    }

    /**
     * 获取自定义Tab控件
     */
    private fun getTabCustomView(title: String, icoRid: Int): View? {
        itemTabBinding =
            LibMirrorActivityTabNaviItemCustomBinding.inflate(LayoutInflater.from(context))
        itemTabBinding?.libMirrorStoreHomeTabIco?.setImageResource(icoRid)
        itemTabBinding?.libMirrorStoreHomeTabName?.text = title
        return itemTabBinding?.root
    }

    /**
     * 获取TAB导航栏枚举实体(Mirror)
     */
    private fun getItemTab2Mirror(position: Int): MirrorEnum.Tab2MirrorEnum? {

        return when (position) {
            MirrorEnum.Tab2MirrorEnum.MIRROR_STORE.index -> {
                MirrorEnum.Tab2MirrorEnum.MIRROR_STORE
            }

            MirrorEnum.Tab2MirrorEnum.MIRROR_PRODUCT.index -> {
                MirrorEnum.Tab2MirrorEnum.MIRROR_PRODUCT
            }

            MirrorEnum.Tab2MirrorEnum.MIRROR_CATEGORY.index -> {
                MirrorEnum.Tab2MirrorEnum.MIRROR_CATEGORY
            }

            MirrorEnum.Tab2MirrorEnum.MIRROR_DYNAMIC.index -> {
                MirrorEnum.Tab2MirrorEnum.MIRROR_DYNAMIC
            }

            else -> null
        }
    }

    /**
     * 获取TAB导航栏枚举实体(WinWill)
     */
    private fun getItemTab2Win(position: Int): MirrorEnum.Tab2WinEnum? {

        return when (position) {
            MirrorEnum.Tab2WinEnum.WIN_STORE.index -> {
                MirrorEnum.Tab2WinEnum.WIN_STORE
            }

            MirrorEnum.Tab2WinEnum.WIN_PRODUCT.index -> {
                MirrorEnum.Tab2WinEnum.WIN_PRODUCT
            }

            MirrorEnum.Tab2WinEnum.WIN_CATEGORY.index -> {
                MirrorEnum.Tab2WinEnum.WIN_CATEGORY
            }

            MirrorEnum.Tab2WinEnum.WIN_DYNAMIC.index -> {
                MirrorEnum.Tab2WinEnum.WIN_DYNAMIC
            }

            else -> null
        }
    }

    /**
     * 获取TAB导航栏枚举实体(TRAVEL)
     */
    private fun getItemTab2Travel(position: Int): MirrorEnum.Tab2TravelEnum? {

        return when (position) {
            MirrorEnum.Tab2TravelEnum.TRAVEL_STORE.index -> {
                MirrorEnum.Tab2TravelEnum.TRAVEL_STORE
            }

            MirrorEnum.Tab2TravelEnum.TRAVEL_PRODUCT.index -> {
                MirrorEnum.Tab2TravelEnum.TRAVEL_PRODUCT
            }

            MirrorEnum.Tab2TravelEnum.TRAVEL_CATEGORY.index -> {
                MirrorEnum.Tab2TravelEnum.TRAVEL_CATEGORY
            }

            MirrorEnum.Tab2TravelEnum.TRAVEL_DYNAMIC.index -> {
                MirrorEnum.Tab2TravelEnum.TRAVEL_DYNAMIC
            }

            else -> null
        }
    }

    interface TabNaviListener {
        fun onTabNaviSelected(position: Int)
    }
}
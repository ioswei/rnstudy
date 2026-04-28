package com.sisyphe.market.activity

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.KeyEvent
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.NotificationManagerCompat
import androidx.fragment.app.Fragment
import androidx.viewpager.widget.ViewPager
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.TopicViewModel
import com.pocket.doraemon.SystemBarIconAppearance
import com.pocket.doraemon.systemBarAppearance
import com.poseidon.Poseidon
import com.sisyphe.framework.BasePagerAdapter
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.framework.view.BookFlippingFooterView
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.gaea.exec.entity.ErrorType
import com.sisyphe.gaea.pojo.request.ThemeSearchBookSubscribe
import com.sisyphe.gaea.pojo.request.ThemeSearchBookUnSubscribe
import com.sisyphe.gaea.pojo.topic.TopicAnimEntity
import com.sisyphe.gaea.pojo.topic.TopicDetailListRequest
import com.sisyphe.gaea.pojo.topic.TopicDetailRequest
import com.sisyphe.login.event.LoginResultEvent
import com.sisyphe.mobile.databinding.LibMarketActivityThemeBookSearchThemeListBinding
import com.sisyphe.market.dialog.ThemeBookSubscriptionAlertDialog
import com.sisyphe.market.dialog.ThemeBookSubscriptionSucceedAlertDialog
import com.sisyphe.market.dialog.ThemeBookSubscriptionUnSubscriptionAlertDialog
import com.sisyphe.market.event.ThemeBookSearchThemeListEvent
import com.sisyphe.market.view.MarketNextThemeFooterView
import com.sisyphe.market.view.ThemeSearchBookFilterBarView
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import dagger.hilt.android.AndroidEntryPoint
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode


@Route(path = Router.ActivityScope.ThemeSearchBookThemeListActivity, name = "新版主题找书-主题列表页")
@AndroidEntryPoint
class ThemeSearchBookThemeListActivity : AppCompatActivity() {

    /***
     * 当前选中的分类code
     */
    @Autowired(name = CommonConstant.BundleKey.CATEGORY_CODE)
    lateinit var mCategoryCode: String

    /**
     * 当前选中的分类同一级别item数据集合
     */
    @Autowired(name = CommonConstant.BundleKey.THEME_BOOK_ONE_ROUND_DATA)
    @JvmField
    var mTopicAnimEntity: TopicAnimEntity? = null

    private val mFragmentList = mutableListOf<Fragment>()
    private lateinit var mBinding: LibMarketActivityThemeBookSearchThemeListBinding
    private var mNowChooseSortType = 0
    private val mTopicViewModel: TopicViewModel by viewModels()
    private var mIsSubscription = false
    private var mPageIndex = 1
    private var mAllData: MutableList<GoodsEntity> = mutableListOf()
    private var mType = 0

    //是否没有了上拉加载新主题的数据，一般来自只有一个主题入口
    private var mIsNotData = false
    private var nextBean: TopicAnimEntity? = null

    //是否还有数据
    private var mHasData = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mBinding = LibMarketActivityThemeBookSearchThemeListBinding.inflate(layoutInflater)
        setContentView(mBinding.root)
        systemBarAppearance {
            systemWindowFits(false)
            statusBarIconAppearance(SystemBarIconAppearance.BLACK)
        }
        ARouter.getInstance().inject(this)
        EventBus.getDefault().register(this)
        initView()
        initViewPager()
        initHeaderRequest()
        requestProductList()
    }


    private fun initView() {

        //主题订阅
        mBinding.libMarketActivityThemeBookSearchThemeListSubscribeView.setChangeListenerEvent {
            if (mIsSubscription) {
                //取消订阅
                ThemeBookSubscriptionUnSubscriptionAlertDialog().open(
                    supportFragmentManager,
                    object : ThemeBookSubscriptionUnSubscriptionAlertDialog.ThemeBookSubscriptionClick {
                        override fun clickUnSubscription() {
                            if (LoginJumpUtils.isLoginJump(this@ThemeSearchBookThemeListActivity, true)) {
                                requestUnSubscription()
                            }
                        }
                    }
                )
            } else {
                requestSubscription()
            }
        }

        //滑动按钮
        mBinding.libMarketActivityThemeBookSearchThemeListSwitchView.setChangeListenerEvent {
            if (it) {
                mBinding.libMarketActivityThemeBookSearchThemeViewPager.currentItem = 0
            } else {
                mBinding.libMarketActivityThemeBookSearchThemeViewPager.currentItem = 1
            }
        }

        //退出按钮
        mBinding.libMarketActivityThemeBookSearchThemeListBack.setOnClickListener {
            exitActivity()
        }

        //排序按钮
        mBinding.libMarketActivityThemeBookSearchThemeListFilterView.initBar(this, object : ThemeSearchBookFilterBarView.OnItemClickListener {
            override fun position(position: Int) {
                mNowChooseSortType = position
                chooseSortType(position)
            }
        })

        mBinding.libMarketActivityThemeBookSearchThemeListRefreshView.apply {
            setOnRefreshListener {
                mPageIndex = 1
                mAllData.clear()
                restoreFooterView()
                requestProductList()
                setUserAutoUse()
            }
            setOnLoadMoreListener {
                if (mIsNotData) {
                    mHasData = true
                    mCategoryCode = nextBean?.categoryCode!!
                    mPageIndex = 1
                    mAllData.clear()
                    initHeaderRequest()
                    restoreFooterView()
                }
                setUserAutoUse()
                requestProductList()
            }
        }
    }

    /**
     * 用户主动操作标志位
     */
    private fun setUserAutoUse() {
        if (!Poseidon.getBoolean(CommonConstant.BundleKey.IS_FIRST_USE_SUBSCRIPTION_THEME_BOOK, false)) {
            Poseidon.putBoolean(CommonConstant.BundleKey.IS_FIRST_USE_SUBSCRIPTION_THEME_BOOK, true)
        }
    }


    /**
     * 如果用户没有开启消息提醒，
     * 主题订阅成功后，拉起消息提醒获取权限，
     * 引导用户打开消息提醒权限。
     * 消息提醒的获取引导，只出现一次。
     */
    private fun checkPushSwitchStatus() {
        if (!Poseidon.getBoolean(CommonConstant.BundleKey.IS_FIRST_ALERT_PERMISSION_THEME_BOOK, true)) {
            return
        }
        Poseidon.putBoolean(CommonConstant.BundleKey.IS_FIRST_ALERT_PERMISSION_THEME_BOOK, false)
        val notificationManager: NotificationManagerCompat = NotificationManagerCompat.from(this)
        if (!notificationManager.areNotificationsEnabled()) {
            Toast.makeText(this, "未开启通知权限", Toast.LENGTH_SHORT).show()
            toSettingForAuthorityNotify()
        }
    }


    /**
     * 跳转设置页面，提示用户开启权限
     */
    private fun toSettingForAuthorityNotify() {
        val intent = Intent()
        try {
            intent.action = Settings.ACTION_APP_NOTIFICATION_SETTINGS
            //8.0及以后版本使用这两个extra>=API 26
            intent.putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
            intent.putExtra(Settings.EXTRA_CHANNEL_ID, applicationInfo.uid)

            intent.putExtra("app_package", packageName)
            intent.putExtra("app_uid", applicationInfo.uid)
            startActivity(intent)
        } catch (e: Exception) {
            e.printStackTrace()
            //其他低版本或者异常情况，走该节点。进入APP设置界面
            intent.action = Settings.ACTION_APPLICATION_DETAILS_SETTINGS
            intent.putExtra("package", packageName)
            startActivity(intent)
        }
    }


    /**
     * 排序选择
     */
    private fun chooseSortType(type: Int) {
        mType = type
        mPageIndex = 1
        mAllData.clear()
        restoreFooterView()
        requestProductList()
    }


    private fun initViewPager() {
        mBinding.libMarketActivityThemeBookSearchThemeViewPager.addOnPageChangeListener(object : ViewPager.OnPageChangeListener {
            override fun onPageScrolled(position: Int, positionOffset: Float, positionOffsetPixels: Int) {
            }

            override fun onPageSelected(position: Int) {
                mBinding.libMarketActivityThemeBookSearchThemeListSwitchView.chooseIndex(position)
            }

            override fun onPageScrollStateChanged(state: Int) {
            }
        })


        //主题列表页
        mFragmentList.add(
            ARouter.getInstance().build(Router.FragmentScope.ThemeBookSearchAnimThemeFragment)
                .withString(CommonConstant.BundleKey.CATEGORY_CODE, mCategoryCode)
                .navigation() as Fragment
        )

        //主题商品页
        mFragmentList.add(
            ARouter.getInstance().build(Router.FragmentScope.ThemeBookSearchAnimThemeGoodsFragment)
                .withString(CommonConstant.BundleKey.CATEGORY_CODE, mCategoryCode)
                .navigation() as Fragment
        )

        mBinding.libMarketActivityThemeBookSearchThemeViewPager.adapter = BasePagerAdapter(supportFragmentManager, mFragmentList)
    }


    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(event: Any?) {
        when (event) {
            //登录后更新订阅状态
            is LoginResultEvent -> {
                // 是否登录成功，登录成功者取用户信息保存，并通知更新用户信息
                val resultCode: Int = event.resultCode
                if (resultCode == 0) {
                    // 登录成功,是否登录成功,0:成功，1：取消，-1：失败
                    initHeaderRequest()
                }
            }
        }
    }


    /**
     * 主题订阅
     */
    private fun requestSubscription() {

        if (!Poseidon.getBoolean(CommonConstant.BundleKey.IS_USED_SUBSCRIPTION_THEME_BOOK, false)) {
            Poseidon.putBoolean(CommonConstant.BundleKey.IS_USED_SUBSCRIPTION_THEME_BOOK, true)
        }

        mTopicViewModel.subscribeUsingPOST(
            ThemeSearchBookSubscribe(mCategoryCode, null)
        ).observe(this) {
            val response = it.response
            if (null != response) {
                initHeaderRequest()
                showSubscriptionSuccess()
                //判断是否有通知权限
                checkPushSwitchStatus()
            }
        }
    }


    /***
     * 订阅成功弹框提示
     */
    private fun showSubscriptionSuccess() {
        //订阅成功
        ThemeBookSubscriptionSucceedAlertDialog().open(supportFragmentManager)
    }

    /**
     * 取消主题订阅
     */
    private fun requestUnSubscription() {
        mTopicViewModel.unSubscribe(
            ThemeSearchBookUnSubscribe(mCategoryCode)
        ).observe(this) {
            it.response?.let {
                //取消订阅成功
                initHeaderRequest()
            } ?: it.errorResponse?.let { errorResponse ->
                //登录失效 跳转到登录
                if (errorResponse.errorType == ErrorType.AUTHORIZATION_INVALID.code) {
                    LoginJumpUtils.oneKeyLogin(this)
                }
                Toast.makeText(this, it.errorResponse?.errorMessage, Toast.LENGTH_SHORT).show()
            }
        }
    }


    /**
     * 查询订阅信息
     * 订阅信息状态改变
     */
    private fun initHeaderRequest() {
        mTopicViewModel.getTopicDetail(TopicDetailRequest(tagCode = mCategoryCode)).observe(this) {
            val response = it.response
            if (null != response) {
                val bookAmount = response.data.amount
                if (bookAmount.isNotEmpty()) {
                    mBinding.libMarketActivityThemeBookSearchThemeListCount.text = String.format("%s 本", bookAmount)
                }
                mBinding.libMarketActivityThemeBookSearchThemeListTitle.text = response.data.tagName
                mIsSubscription = response.data.subscribe
                //订阅状态
                mBinding.libMarketActivityThemeBookSearchThemeListSubscribeView.setIsSubscribe(response.data.subscribe, this)
                mBinding.libMarketActivityThemeBookSearchThemeListSubscribeView.visibility = View.VISIBLE
            }
        }
    }

    /**
     * 数据请求
     */
    private fun requestProductList() {
        val needScrollToTop = mPageIndex == 1
        mTopicViewModel.getNewTopicDetailList(TopicDetailListRequest(type = mType, tagCode = mCategoryCode, pageNum = mPageIndex, pageSize = 30))
            .observe(this) {
                hideLoading()
                val response = it.response
                if (response != null) {

                    if (response.data.pageData.hasNextPage) {
                        mHasData = true
                        mPageIndex++
                        mIsNotData = false
                        mBinding.libMarketActivityThemeBookSearchThemeListRefreshView.setEnableLoadMore(true)
                    } else {

                        mTopicAnimEntity?.apply {
                            //当前分类只有本身一个的情况 不会加载更多换分页
                            if (this.children.size == 1) {
                                mBinding.libMarketActivityThemeBookSearchThemeListRefreshView.setEnableAutoLoadMore(false)
                                mBinding.libMarketActivityThemeBookSearchThemeListRefreshView.setEnableLoadMore(false)
                            } else {
                                mIsNotData = true
                                nextBean = getNextCategoryCode()
                                replaceFooterView(nextBean?.categoryName!!)
                            }
                        }

                        if (mTopicAnimEntity == null) {
                            mBinding.libMarketActivityThemeBookSearchThemeListRefreshView.setEnableLoadMore(false)
                            mBinding.libMarketActivityThemeBookSearchThemeListRefreshView.setEnableAutoLoadMore(false)
                        }
                        mHasData = false
                    }

                    val arrayList = response.data.pageData.records
                    mAllData.addAll(arrayList)

                    //如果有新增数据，目前废弃，后台不会返回，暂时保留
                    if (response.data.newUpdateData.size > 0) {
                        val newData = response.data.newUpdateData
                        newData.add(GoodsEntity(itemType = GoodsEntity.ThemeBookSearchThemeType.ITEM_UPDATE_DONE))
                        mAllData.addAll(0, newData)
                    }

                    //新页面需要滑动到顶部
                    EventBus.getDefault().post(ThemeBookSearchThemeListEvent(needScrollToTop, mAllData, mCategoryCode, 2, mType, hasData = mHasData))
                }
                finishRefreshView()
            }
    }

    private fun hideLoading() {
        if (mBinding.libMarketActivityThemeBookSearchThemeListLoadDialog.visibility == View.VISIBLE) {
            mBinding.libMarketActivityThemeBookSearchThemeListLoadDialog.cancelAnimation()
            mBinding.libMarketActivityThemeBookSearchThemeListLoadDialog.visibility = View.GONE
        }
    }


    /**
     * 没有数据的时候，动态替换footer
     * 显示继续加载更多就走切换主题功能
     * 数据来了后再切换回默认的footer
     */
    private fun replaceFooterView(title: String) {
        mBinding.libMarketActivityThemeBookSearchThemeListRefreshView.setEnableAutoLoadMore(false)
        mBinding.libMarketActivityThemeBookSearchThemeListRefreshView.setRefreshFooter(MarketNextThemeFooterView(context = this, title = title))
    }

    /**
     * 回到footer默认配置
     */
    private fun restoreFooterView() {
        mBinding.libMarketActivityThemeBookSearchThemeListRefreshView.setEnableAutoLoadMore(true)
        mBinding.libMarketActivityThemeBookSearchThemeListRefreshView.setRefreshFooter(BookFlippingFooterView(this))
    }

    private fun finishRefreshView() {
        mBinding.libMarketActivityThemeBookSearchThemeListRefreshView.finishRefresh()
        mBinding.libMarketActivityThemeBookSearchThemeListRefreshView.finishLoadMore()
    }

    /**
     * 通过便利数据，
     * 得到下一个加载更多的数据
     * 当前组内进行循环
     */
    private fun getNextCategoryCode(): TopicAnimEntity {
        var nowChooseIndex = 0
        if (mTopicAnimEntity!!.children.size > 0) {
            val childrenList = mTopicAnimEntity!!.children
            childrenList.forEachIndexed { index, it ->
                if (it.categoryCode == mCategoryCode
                ) {
                    nowChooseIndex = index
                }
            }
        }
        if (nowChooseIndex != mTopicAnimEntity!!.children.size - 1) {
            nowChooseIndex += 1
            if (nowChooseIndex > mTopicAnimEntity!!.children.size - 1) {
                nowChooseIndex = 0
            }
        } else {
            nowChooseIndex = 0
        }
        return mTopicAnimEntity!!.children[nowChooseIndex]
    }


    /**
     * 退出当前页面
     * IS_FIRST_USE_SUBSCRIPTION_THEME_BOOK为ture的情况，在当前页面为订阅的情况且
     * 1 点击过查看图书详情；
     * 2 切换过浏览模式；
     * 3 列表除首次加载外，用户主动加载过一次
     */
    private fun exitActivity() {

        if (mIsSubscription) {
            finish()
            return
        }

        if (Poseidon.getBoolean(CommonConstant.BundleKey.IS_FIRST_USE_SUBSCRIPTION_THEME_BOOK, false)
            && !Poseidon.getBoolean(CommonConstant.BundleKey.IS_USED_SUBSCRIPTION_THEME_BOOK, false)
        ) {
            //出现一次就不出现了
            Poseidon.putBoolean(CommonConstant.BundleKey.IS_USED_SUBSCRIPTION_THEME_BOOK, true)
            ThemeBookSubscriptionAlertDialog().open(
                supportFragmentManager,
                mBinding.libMarketActivityThemeBookSearchThemeListTitle.text.toString(),
                object : ThemeBookSubscriptionAlertDialog.ThemeBookSubscriptionClick {
                    override fun clickExit() {
                        finish()
                    }

                    override fun clickSubscription() {
                        if (LoginJumpUtils.isLoginJump(this@ThemeSearchBookThemeListActivity, true)) {
                            requestSubscription()
                        }
                    }
                }

            )
        } else {
            finish()
        }
    }


    override fun onDestroy() {
        super.onDestroy()
        EventBus.getDefault().unregister(this)
    }


    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            exitActivity()
        }
        return false
    }

}
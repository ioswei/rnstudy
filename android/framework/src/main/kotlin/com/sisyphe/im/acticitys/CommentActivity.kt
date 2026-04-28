package com.sisyphe.im.acticitys

import android.content.Context
import android.os.Bundle
import android.util.TypedValue
import android.view.View
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import androidx.fragment.app.Fragment
import androidx.viewpager.widget.ViewPager
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.MessageViewModel
import com.pocket.doraemon.screenWidth
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.framework.R

import com.sisyphe.framework.databinding.LibMessageActivityCommentLayoutBinding
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarLightMode
import com.sisyphe.framework.view.BadgeTextView
import com.sisyphe.framework.view.NormalTitleView
import com.sisyphe.gaea.pojo.request.AllMessageCountRequest
import com.sisyphe.im.adapter.CommentFragmentAdapter
import com.sisyphe.im.fragment.CommentFragment
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.roundPx
import dagger.hilt.android.AndroidEntryPoint
import net.lucode.hackware.magicindicator.buildins.UIUtil
import net.lucode.hackware.magicindicator.buildins.commonnavigator.CommonNavigator
import net.lucode.hackware.magicindicator.buildins.commonnavigator.abs.CommonNavigatorAdapter
import net.lucode.hackware.magicindicator.buildins.commonnavigator.abs.IPagerIndicator
import net.lucode.hackware.magicindicator.buildins.commonnavigator.abs.IPagerTitleView
import net.lucode.hackware.magicindicator.buildins.commonnavigator.indicators.LinePagerIndicator
import net.lucode.hackware.magicindicator.buildins.commonnavigator.titles.CommonPagerTitleView
import net.lucode.hackware.magicindicator.buildins.commonnavigator.titles.CommonPagerTitleView.OnPagerTitleChangeListener

/**
 *Created by chm
 *on 2020/12/30
 */
@Route(path = Router.ActivityScope.commentAndPraiseActivity, name = "评论与赞")
@AndroidEntryPoint
class CommentActivity : AppCompatActivity() {

    private lateinit var commentBinding: LibMessageActivityCommentLayoutBinding

    private var tabs = mutableListOf<String>()

    private lateinit var commentFragment: CommentFragment

    private lateinit var praiseFragment: CommentFragment

    private var fragmentList = mutableListOf<Fragment>()

    /**
     * 临时存放红点数字
     */
    private var numberViews = mutableListOf<BadgeTextView>()

    private val fragmentAdapter by lazy { CommentFragmentAdapter(supportFragmentManager) }

    private var index = 0

    /**
     * 评论总数
     */
    private var commentTotal = 0

    /**
     * 点赞总数
     */
    var praiseTotal = 0

    /**
     * 标记点赞页面数据是否初始化了
     */
    var praiseTabIsInit = false

    private val messageModel: MessageViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        commentBinding = LibMessageActivityCommentLayoutBinding.inflate(layoutInflater)
        setContentView(commentBinding.root)

        setStatusBarColor(android.R.color.white)
        statusBarLightMode()
        ARouter.getInstance().inject(this)
        tabs = resources.getStringArray(R.array.lib_message_comment_tag).toMutableList()
        bindView()
        initFragments()
        initIndicator()
        initViewPager()
    }

    override fun onResume() {
        super.onResume()
        initData()
    }

    private fun initData() {
        if (LoginJumpUtils.isLoginJump(this, false)) {
            messageModel.getAllMessageCount(AllMessageCountRequest(arrayListOf(8, 9))).observe(this) {
                if (it.response != null) {
                    val list = it.response?.data?.tagCounts
                    if (list != null && list.size > 0) {
                        for (index in 0 until list.size) {
                            if (list[index].tag == 8) {
                                commentTotal = list[index].num ?: 0
                            }
                            if (list[index].tag == 9) {
                                praiseTotal = list[index].num ?: 0
                            }
                        }

                        if (commentTotal != 0) {
                            numberViews[0].apply {
                                setBadgeText(commentTotal)
                            }
                        } else {
                            numberViews[0].visibility = View.GONE
                        }
                        if (praiseTotal != 0) {
                            numberViews[1].apply {
                                setBadgeText(praiseTotal)
                            }
                        } else {
                            numberViews[1].visibility = View.GONE
                        }

                    }
                }
            }
        }
    }

    private fun bindView() {
        commentBinding.libMessageActivityCommentLayoutTitle.apply {
            setTitleContent(contentStr = "评论与赞", fontSize = 18f)
            setTitleRightVisibility(View.GONE)
//            setTitleRightStr("标为已读", Color.parseColor("#FF333333"))
            setClickBlock { clickPosition ->
                when (clickPosition) {
                    NormalTitleView.CLICK_LEFT -> {
                        onBackPressed()
                    }
                }
            }
        }
    }

    private fun initFragments() {
        commentFragment = ARouter.getInstance().build(Router.FragmentScope.commentFragment)
            .withInt(CommonConstant.BundleKey.STYLE, CommentFragment.COMMENT)
            .navigation() as CommentFragment
        praiseFragment = ARouter.getInstance().build(Router.FragmentScope.commentFragment)
            .withInt(CommonConstant.BundleKey.STYLE, CommentFragment.PRAISE)
            .navigation() as CommentFragment

        fragmentList.add(commentFragment)
        fragmentList.add(praiseFragment)
    }

    private fun initIndicator() {
        val tabWidth = (screenWidth - 40F.roundPx())
        val commonNavigator = CommonNavigator(this)
        commonNavigator.isAdjustMode = true

        commonNavigator.adapter = object : CommonNavigatorAdapter() {
            override fun getCount(): Int {
                return fragmentList.size
            }

            override fun getTitleView(context: Context?, index: Int): IPagerTitleView {
                val commonPagerTitleView = CommonPagerTitleView(this@CommentActivity)
                commonPagerTitleView.apply {
                    setContentView(R.layout.lib_message_pager_title_layout)
                    val titleView: TextView = commonPagerTitleView.findViewById(R.id.lib_message_pager_title_tv)
                    val numView: BadgeTextView = commonPagerTitleView.findViewById(R.id.lib_message_pager_number_tv)
                    numberViews.add(numView)
                    titleView.apply {
                        text = tabs[index]
                        setTextSize(TypedValue.COMPLEX_UNIT_DIP, 16f)
                    }
                    onPagerTitleChangeListener = object : OnPagerTitleChangeListener {
                        override fun onSelected(index: Int, totalCount: Int) {
                            titleView.paint.isFakeBoldText = true
                            titleView.setTextColor(ContextCompat.getColor(this@CommentActivity, R.color.picture_color_black))
                        }

                        override fun onDeselected(index: Int, totalCount: Int) {
                            titleView.paint.isFakeBoldText = false
                            titleView.setTextColor(ContextCompat.getColor(this@CommentActivity, R.color.lib_framework_gray))
                        }

                        override fun onLeave(index: Int, totalCount: Int, leavePercent: Float, leftToRight: Boolean) {}

                        override fun onEnter(index: Int, totalCount: Int, enterPercent: Float, leftToRight: Boolean) {}

                    }

                    setOnClickListener {
                        commentBinding.libMessageCommentViewPager.currentItem = index
                    }
                }
                return commonPagerTitleView
            }

            override fun getIndicator(context: Context?): IPagerIndicator {
                val indicator = LinePagerIndicator(context)
                indicator.apply {
                    mode = 2
                    lineWidth = tabWidth / fragmentList.size - UIUtil.dip2px(context, 23.0).toFloat()
                    lineHeight = UIUtil.dip2px(context, 2.0).toFloat()
                    roundRadius = UIUtil.dip2px(context, 2.0).toFloat()
                    context?.let {
                        setColors(ResourcesCompat.getColor(resources, R.color.lib_framework_indicator_color, null))
                    }
                }
                return indicator
            }

        }
        commentBinding.libMessageCommentMagicIndicator.navigator = commonNavigator
    }

    private fun initViewPager() {
        with(commentBinding.libMessageCommentViewPager) {
            fragmentAdapter.initData(fragmentList)
            adapter = fragmentAdapter
            addOnPageChangeListener(object : ViewPager.OnPageChangeListener {
                override fun onPageScrolled(position: Int, positionOffset: Float, positionOffsetPixels: Int) {
                    commentBinding.libMessageCommentMagicIndicator.onPageScrolled(position, positionOffset, positionOffsetPixels)
                }

                override fun onPageSelected(position: Int) {
                    commentBinding.libMessageCommentMagicIndicator.onPageSelected(position)
                    index = position
                    if (index == 1) {
                        praiseTabIsInit = true
                    }
                }

                override fun onPageScrollStateChanged(state: Int) {
                    commentBinding.libMessageCommentMagicIndicator.onPageScrollStateChanged(state)
                }

            })

        }
    }

    override fun onBackPressed() {
        messageModel.getAllReadMessage(AllMessageCountRequest(arrayListOf(8, 9))).observe(this) {
            super.onBackPressed()
        }
    }

    /**
     * 回调，一种是单个删除，点赞特殊处理，只要不在点赞页面，标记全部已读
     */
    fun changeTitleNumber(isAllDelete: Boolean, type: Int) {
        when (type) {
            CommentFragment.COMMENT -> {
                if (commentTotal > 0) {
                    commentTotal--
                    numberViews[0].setBadgeText(commentTotal)
                }
            }

            CommentFragment.PRAISE -> {
                if (praiseTotal > 0) {
                    if (isAllDelete) {
                        praiseTotal = 0
                        numberViews[1].visibility = View.GONE
                    } else {
                        praiseTotal--
                        numberViews[1].setBadgeText(praiseTotal)
                    }
                }
            }
        }
    }
}
package com.sisyphe.market.activity

import android.os.Bundle
import android.view.KeyEvent
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.TopicViewModel
import com.pocket.doraemon.SystemBarIconAppearance
import com.pocket.doraemon.systemBarAppearance
import com.poseidon.Poseidon
import com.sisyphe.framework.click.click
import com.sisyphe.gaea.pojo.topic.TopicAnimEntity
import com.sisyphe.mobile.databinding.LibMarketActivityThemeBookSearchAnimBinding
import com.sisyphe.market.dialog.ThemeBookAlertDialog
import com.sisyphe.market.dialog.ThemeSearchBookExitAlertDialog
import com.sisyphe.market.fragment.ThemeSearchBookAnimMyThemeDialogFragment
import com.sisyphe.market.fragment.ThemeSearchBookAnimSearchDialogFragment
import com.sisyphe.market.view.themebook.BookAnimView
import com.sisyphe.market.view.themebook.BookHeadView
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.troy.Trojan
import dagger.hilt.android.AndroidEntryPoint


@Route(path = Router.ActivityScope.themeBookSearchAnimActivity, name = "新版主题找书")
@AndroidEntryPoint
class ThemeSearchBookAnimActivity : AppCompatActivity() {

    private val trojan by lazy { Trojan.getFactory(this::class.java) }

    private lateinit var mBinding: LibMarketActivityThemeBookSearchAnimBinding

    private val mTopicViewModel: TopicViewModel by viewModels()

    /***
     * 目标来源页面，目前仅为了区分是否来自私信-订阅信息页面
     * 0表示默认页面
     * 1表示私信-订阅信息过来
     */
    @Autowired(name = CommonConstant.BundleKey.THEME_BOOK_ORIGIN)
    @JvmField
    var mOrigin: Int = 0


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mBinding = LibMarketActivityThemeBookSearchAnimBinding.inflate(layoutInflater)
        setContentView(mBinding.root)
        ARouter.getInstance().inject(this)
        systemBarAppearance {
            systemWindowFits(true)
            statusBarIconAppearance(SystemBarIconAppearance.BLACK)
        }
        initUi()
        initAction()


    }


    private fun initUi() {
        //首次弹框
        if (!Poseidon.getBoolean(CommonConstant.BundleKey.IS_FIRST_SHOW_NEW_THEME_BOOK)) {
            Poseidon.putBoolean(CommonConstant.BundleKey.IS_FIRST_SHOW_NEW_THEME_BOOK, true)
            ThemeBookAlertDialog().open(supportFragmentManager, object : ThemeBookAlertDialog.ClickBtnListener {
                override fun click() {
                    requestData()
                }
            })
        } else {
            requestData()
        }

        //随便看看
        mBinding.libMarketActivityThemeBookSearchAnimLookAround.click {
            mBinding.libMarketActivityThemeBookSearchAnimBookAnimView.simulateClick()
        }

        //随便看看回调初始化
        mBinding.libMarketActivityThemeBookSearchAnimBookAnimView.setSimulateClickListener(object : BookHeadView.RandomStateListener {
            //随机动画开始
            override fun randomStart() {
                mBinding.libMarketActivityThemeBookSearchAnimZoomLayout.setRandomAnimStatus(true)
                mBinding.libMarketActivityThemeBookSearchAnimLookAroundTitle.text = "推荐中..."
            }

            //随机动画结束
            override fun randomDone() {
                mBinding.libMarketActivityThemeBookSearchAnimZoomLayout.setRandomAnimStatus(false)
                mBinding.libMarketActivityThemeBookSearchAnimLookAroundTitle.text = "随便看看"
            }

            //点击事件动画开始
            override fun clickAnimStart() {
                trojan.debug("clickAnimStart")
                mBinding.libMarketActivityThemeBookSearchAnimZoomLayout.setClickAnimStatus(true)
            }

            //点击事件动画结束绘制
            override fun clickAnimEnd() {
                trojan.debug("clickAnimEnd")
                mBinding.libMarketActivityThemeBookSearchAnimZoomLayout.setClickAnimStatus(false)
            }
        })

        //我的主题
        mBinding.libMarketActivityThemeBookSearchAnimMyTheme.click {
            val dialog = ThemeSearchBookAnimMyThemeDialogFragment()
            dialog.show(supportFragmentManager, "我的主题")
        }

        //搜索
        mBinding.libMarketActivityThemeBookSearchAnimSearch.click {
            val dialog = ThemeSearchBookAnimSearchDialogFragment()
            dialog.show(supportFragmentManager, "我的搜索")
        }

        mBinding.libMarketActivityThemeBookSearchAnimBack.setOnClickListener {
            showExitAlertDialog()
        }

    }

    private fun initAction() {
        //从私信过来，默认进入到我的主题页面
        if (mOrigin == 1) {
            mBinding.libMarketActivityThemeBookSearchAnimMyTheme.performClick()
        }
    }


    /**
     * 第一次请求数据，后续优先缓存
     * 数据请求到后用缓存更新数据
     */
    private fun requestData() {
        mBinding.libMarketActivityThemeBookSearchAnimLoadDialog.visibility = View.VISIBLE
        mTopicViewModel.getThemeBookTree().observe(this) { response ->
            response.cacheResponse?.let {
                hideLoading()
                if (it.data.isNotEmpty() && Poseidon.getBoolean(CommonConstant.BundleKey.IS_FIRST_SHOW_NEW_THEME_BOOK)) {
                    showThemeUi(it.data)
                }
            }
        }
    }

    private fun hideLoading() {
        if (mBinding.libMarketActivityThemeBookSearchAnimLoadDialog.visibility == View.VISIBLE) {
            mBinding.libMarketActivityThemeBookSearchAnimLoadDialog.cancelAnimation()
            mBinding.libMarketActivityThemeBookSearchAnimLoadDialog.visibility = View.GONE
        }
    }


    /***
     * 初始化动画相关操作
     */
    private fun showThemeUi(data: MutableList<TopicAnimEntity>) {
        mBinding.libMarketActivityThemeBookSearchAnimBookAnimView.post {
            val viewW = mBinding.libMarketActivityThemeBookSearchAnimBookAnimView.measuredWidth
            val viewH = mBinding.libMarketActivityThemeBookSearchAnimBookAnimView.measuredHeight
            val mViewCenterW = viewW / 2
            val mViewCenterH = viewH / 2
            val metrics = resources.displayMetrics
            val screenWidth = metrics.widthPixels
            val screenHeight = metrics.heightPixels
            mBinding.libMarketActivityThemeBookSearchAnimBookAnimView.setViewSize(viewW, viewH)
            val tranBaseX = -(mViewCenterW - screenWidth / 2f).toInt()
            val tranBaseY = -(mViewCenterH - screenHeight / 2f).toInt()
            mBinding.libMarketActivityThemeBookSearchAnimBookAnimView.setTranBase(tranBaseX, tranBaseY)
            mBinding.libMarketActivityThemeBookSearchAnimBookAnimView.translationX = tranBaseX.toFloat()
            mBinding.libMarketActivityThemeBookSearchAnimBookAnimView.translationY = tranBaseY.toFloat()
            mBinding.libMarketActivityThemeBookSearchAnimBookAnimView.setSourceList(data, object : BookAnimView.ViewStateChange {

                override fun scrollPosition(nextX: Int, nextY: Int, startX: Int, startY: Int) {
                    scrollViewToPosition(nextX, nextY, screenWidth, screenHeight)
                }

                override fun backgroundColorChange(color: Int) {
                }

            })
            val centerX: Int = mViewCenterW - screenWidth / 2
            val centerY: Int = mViewCenterH - screenHeight / 2
            mBinding.libMarketActivityThemeBookSearchAnimZoomLayout.setViewToCenter(centerX, centerY)
        }
    }


    /**
     * 设置页面跟随动画滑动方法
     * nextX 滑动到的位置
     * nextY 滑动到的位置
     * x 点击位置
     * y 点击位置
     * startX startY 开始滑动的位置，但是开始滑动的时候，屏幕会移动到当前的位置，位置坐标应为左上角
     */
    fun scrollViewToPosition(nextX: Int, nextY: Int, screenWidth: Int, screenHeight: Int) {
        val scale = mBinding.libMarketActivityThemeBookSearchAnimZoomLayout.scale
        val startX = mBinding.libMarketActivityThemeBookSearchAnimZoomLayout.scrollX / scale
        val startY = mBinding.libMarketActivityThemeBookSearchAnimZoomLayout.scrollY / scale
        val scaleScreenWidth = screenWidth / scale
        val scaleScreenHeight = screenHeight / scale
        val endX: Float = nextX - scaleScreenWidth / 2
        val endY: Float = nextY - scaleScreenHeight / 2
        val differenceValueX = endX - startX
        val differenceValueY = endY - startY
        mBinding.libMarketActivityThemeBookSearchAnimZoomLayout.setViewToPositionAnim(
            startX,
            startY, differenceValueX, differenceValueY
        )
    }


    /**
     * 老板要求每次退出主题找书
     * 都需要退出提示弹框
     */
    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            showExitAlertDialog()
        }
        return false
    }


    private fun showExitAlertDialog() {
        if (Poseidon.getBoolean(CommonConstant.SpKey.THEMESEARCHBOOKEXITALERT, false)) {
            this@ThemeSearchBookAnimActivity.finish()
            return
        }
        Poseidon.putBoolean(CommonConstant.SpKey.THEMESEARCHBOOKEXITALERT, true)
        ThemeSearchBookExitAlertDialog().open(supportFragmentManager, object : ThemeSearchBookExitAlertDialog.ThemeBookExitClick {
            override fun clickExit() {
                finish()
            }
        })
    }

}
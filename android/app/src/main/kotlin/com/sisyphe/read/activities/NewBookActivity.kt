package com.sisyphe.read.activities

import android.graphics.Color
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.res.ResourcesCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentPagerAdapter
import androidx.viewpager.widget.ViewPager
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.pocket.doraemon.SystemBarIconAppearance
import com.pocket.doraemon.statusBarHeight
import com.pocket.doraemon.systemBarAppearance
import com.sisyphe.framework.BitmapUtil
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibReadActivityFocusNewBookBinding
import com.sisyphe.read.view.NewBookTabView.NewBookTab
import com.sisyphe.share.ShareNaviBarDialog
import com.sisyphe.share.bean.ShareEnum
import com.sisyphe.share.bean.ShareObject
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.getNewBookProtocol
import dagger.hilt.android.AndroidEntryPoint

/**
 * 新书（新品速递）
 */
@Route(path = Router.ActivityScope.newBookActivity, name = "新书（新品速递）")
@AndroidEntryPoint
class NewBookActivity : AppCompatActivity() {

    @Deprecated("无地方调用传递")
    @Autowired(name = CommonConstant.BundleKey.ANCHOR_POINT_POSITION)
    @JvmField
    var anchorPointPosition = 1

    lateinit var binding: LibReadActivityFocusNewBookBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = LibReadActivityFocusNewBookBinding.inflate(layoutInflater)
        setContentView(binding.root)

        systemBarAppearance {
            systemWindowFits(true)
            statusBarColor(Color.TRANSPARENT)
            navigationBarColor(Color.TRANSPARENT)
            statusBarIconAppearance(SystemBarIconAppearance.BLACK)
        }
        //让出状态栏高度
        binding.libReadActivityFocusNewBookTitleBar.apply {
            layoutParams = (this.layoutParams as ConstraintLayout.LayoutParams).apply {
                setMargins(0, statusBarHeight(), 0, 0)
            }
        }

        ARouter.getInstance().inject(this)

        initTitleView()
        initTabView()
        dealVpFragment()


    }

    private fun initTitleView() {
        binding.libReadActivityFocusNewBookTitleBarBack.setRepeatClickListener {
            finish()
        }
        binding.libReadActivityFocusNewBookTitleBarShare.setRepeatClickListener {
            // 分享
            showShareDialog()
        }
    }

    /**
     * 分享
     */
    private fun showShareDialog() {
        ShareNaviBarDialog(
            shareDataConverter(),
            isCanceledOnTouchOutside = true,
            activity = this
        ).apply {
            isPosterShow = false
            open()
        }
    }

    /**
     * 处理分享数据
     */
    private fun shareDataConverter(): ShareObject {
        // 数据转换
        val normalObject = ShareObject.NormalObject(
            title = "西西弗新品速递",
            desc = "西西弗新品速递，及时了解最新好书",
        )

        val linkObject = ShareObject.LinkObject(
            wechatTitle = "西西弗新品速递",
            momentsTitle = "西西弗新品速递",
            weiboTitle = "西西弗新品速递",
            desc = "西西弗新品速递，及时了解最新好书",
            linkUrl = getNewBookProtocol(),
            coverBt = BitmapUtil.drawable2Bitmap(
                ResourcesCompat.getDrawable(
                    resources,
                    R.mipmap.lib_read_ic_new_book_share_square,
                    null
                )
            )
        )

        val newBookObject = ShareObject.NewBookObject(
            title = "西西弗新品速递",
            desc = "西西弗新品速递，及时了解最新好书",
        )

        val personalLetterObject =
            ShareObject.PersonalLetterObject(
                type = ShareObject.MessageType.NewBook,
                newBookObject = newBookObject
            )

        return ShareObject(
            stype = ShareEnum.SourceType.NEW_BOOK,
            linkUrl = getNewBookProtocol(),
            normalObject = normalObject,
            linkObject = linkObject,
            personalLetterObject = personalLetterObject
        )
    }

    private fun initTabView() {
        binding.libReadActivityFocusNewBookTable.setTabSwitchListener { position, tab ->
            binding.libReadActivityFocusNewBookTableViewPager.setCurrentItem(position, false)
        }
    }

    override fun onResume() {
        super.onResume()
        binding.libReadActivityFocusNewBookTitleBarCart.refreshData()
    }

    /**
     * 处理ViewPager和Fragment
     */
    private fun dealVpFragment() {
        val mVpAdapter = PagerAdapter(
            supportFragmentManager,
            binding.libReadActivityFocusNewBookTable.getIndicatorTitles()
        )

        binding.libReadActivityFocusNewBookTableViewPager.apply {
            this.isAllowSlide(false)
            this.adapter = mVpAdapter
            this.addOnPageChangeListener(object : ViewPager.OnPageChangeListener {
                override fun onPageScrolled(
                    position: Int,
                    positionOffset: Float,
                    positionOffsetPixels: Int
                ) {
                }

                override fun onPageSelected(position: Int) {
                }

                override fun onPageScrollStateChanged(state: Int) {
                }
            })
            this.offscreenPageLimit = 1
        }

        binding.libReadActivityFocusNewBookTable.setSwitchTab(
            when (anchorPointPosition) {
                NewBookTab.NEWBOOK_BOOK.position -> {
                    NewBookTab.NEWBOOK_BOOK
                }

                NewBookTab.NEWBOOK_CULTURAL.position -> {
                    NewBookTab.NEWBOOK_CULTURAL
                }

                NewBookTab.NEWBOOK_CHILD.position -> {
                    NewBookTab.NEWBOOK_CHILD
                }

                else -> {
                    NewBookTab.NEWBOOK_BOOK
                }
            }
        )
        binding.libReadActivityFocusNewBookTableViewPager.adapter?.notifyDataSetChanged()

    }


    /**
     * 首页ViewPager适配器
     */
    class PagerAdapter(fm: FragmentManager, val datas: MutableList<NewBookTab>) : FragmentPagerAdapter(fm, BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT) {

        override fun getCount(): Int {
            return datas.size
        }

        override fun getItem(position: Int): Fragment {
            //1:图书 2:文创 3:少儿
            val tab = if (position + 1 == NewBookTab.NEWBOOK_BOOK.position) {
                NewBookTab.NEWBOOK_BOOK
            } else if (position + 1 == NewBookTab.NEWBOOK_CULTURAL.position) {
                NewBookTab.NEWBOOK_CULTURAL
            } else if (position + 1 == NewBookTab.NEWBOOK_CHILD.position) {
                NewBookTab.NEWBOOK_CHILD
            } else {
                NewBookTab.NEWBOOK_BOOK
            }
            return ARouter.getInstance()
                .build(Router.FragmentScope.newBookContainerFragment)
                .withSerializable(CommonConstant.BundleKey.NEW_BOOK_POSITION, tab)
                .navigation() as Fragment
        }
    }

}
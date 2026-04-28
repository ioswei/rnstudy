package com.sisyphe.im.acticitys

import android.os.Bundle
import android.view.Window
import android.view.WindowManager
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.viewpager.widget.ViewPager
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.framework.bean.PreviewEntity
import com.sisyphe.framework.databinding.LibMessageActivityPreviewLayoutBinding
import com.sisyphe.framework.event.PermissionsResultEvent
import com.sisyphe.im.adapter.CommentFragmentAdapter
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import org.greenrobot.eventbus.EventBus

/**
 *Created by chm
 *on 2021/2/4
 */
@Route(path = Router.ActivityScope.previewActivity, name = "浏览大图")
class PreViewImageActivity : AppCompatActivity() {

    @Autowired(name = CommonConstant.BundleKey.IMG_LIST)
    lateinit var imageList: ArrayList<PreviewEntity>

    @Autowired(name = CommonConstant.BundleKey.MEDIA_URL)
    @JvmField
    var currentUrl: String? = null

    private val fragmentList = mutableListOf<Fragment>()

    private var currentPosition = 0

    private lateinit var previewBinding: LibMessageActivityPreviewLayoutBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestWindowFeature(Window.FEATURE_NO_TITLE)
        window.addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN)
        previewBinding = LibMessageActivityPreviewLayoutBinding.inflate(layoutInflater)
        setContentView(previewBinding.root)
        ARouter.getInstance().inject(this)
        initData()
        initView()
    }

    private fun initData() {
        if (imageList.size > 0) {
            for (previewEntity: PreviewEntity in imageList) {
                fragmentList.add(
                    ARouter.getInstance().build(Router.FragmentScope.preViewFragment)
                        .withParcelable(CommonConstant.BundleKey.MEDIA_URL, previewEntity)
                        .navigation() as Fragment
                )

                if (previewEntity.tag == currentUrl) {
                    currentPosition = imageList.indexOfFirst { it.tag == currentUrl }
                }
            }
        }

    }

    private fun initView() {
        with(previewBinding.libMessagePreviewViewPager) {
            adapter = CommentFragmentAdapter(supportFragmentManager).apply {
                initData(fragmentList)
            }

            addOnPageChangeListener(object : ViewPager.OnPageChangeListener {
                override fun onPageScrolled(position: Int, positionOffset: Float, positionOffsetPixels: Int) {

                }

                override fun onPageSelected(position: Int) {

                }

                override fun onPageScrollStateChanged(state: Int) {

                }

            })
        }
        previewBinding.libMessagePreviewViewPager.currentItem = currentPosition
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<String>, grantResults: IntArray) {
        EventBus.getDefault().post(PermissionsResultEvent(requestCode, permissions, grantResults))
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
    }
}
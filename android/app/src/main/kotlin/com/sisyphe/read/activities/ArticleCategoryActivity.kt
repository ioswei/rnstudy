package com.sisyphe.read.activities

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter

import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarLightMode
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibReadActivityArticleCategoryBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import dagger.hilt.android.AndroidEntryPoint


/**
 * 文章分类（选择你感兴趣的文章）
 */
@Route(path = Router.ActivityScope.categoryToArticleAct, name = "所有分类")
@AndroidEntryPoint
class ArticleCategoryActivity : AppCompatActivity() {

    private lateinit var mainBinding: LibReadActivityArticleCategoryBinding

    /**
     * 当前选中的分类ID
     */
    @Autowired(name = CommonConstant.BundleKey.CATEGORY_CURRENT_CODE)
    @JvmField
    var categoryCurrentCode: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mainBinding = LibReadActivityArticleCategoryBinding.inflate(layoutInflater)
        setContentView(mainBinding.root)

        setStatusBarColor(android.R.color.white)
        statusBarLightMode()
        ARouter.getInstance().inject(this)

        mainBinding.libReadActivityCategoryArticleTitleBack.setRepeatClickListener {
            onBackPressed()
        }

        if (null == savedInstanceState) {
            val fragment = ARouter.getInstance().build(Router.FragmentScope.categoryToArticleFragment)
                .withString(CommonConstant.BundleKey.CATEGORY_CURRENT_CODE, categoryCurrentCode)
                .navigation() as Fragment
            supportFragmentManager.beginTransaction()
                .add(R.id.lib_read_activity_article_category_frame_layout, fragment)
                .commitNow()
        }
    }

}
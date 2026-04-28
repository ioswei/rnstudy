package com.sisyphe.mobile.activity

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.ActivityStoreIndexBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import dagger.hilt.android.AndroidEntryPoint

@Route(path = Router.ActivityScope.STORE_INDEX_ACTIVITY, name = "门店首页")
@AndroidEntryPoint
class StoreIndexActivity : AppCompatActivity() {

    private lateinit var binding: ActivityStoreIndexBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        ARouter.getInstance().inject(this)
        enableEdgeToEdge()

        binding = ActivityStoreIndexBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initFragment(savedInstanceState)
    }

    private fun initFragment(savedInstanceState: Bundle?) {
        if (null == savedInstanceState) {
            supportFragmentManager.beginTransaction()
                .add(
                    R.id.activity_store_index_container,
                    ARouter.getInstance()
                        .build(Router.FragmentScope.STORE_INDEX_FRAGMENT)
                        .withBoolean(CommonConstant.FragmentKey.IS_IN_ACTIVITY, true)
                        .navigation() as Fragment
                )
                .commit()
        }
    }
}
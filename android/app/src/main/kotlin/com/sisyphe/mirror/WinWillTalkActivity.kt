package com.sisyphe.mirror

import android.annotation.SuppressLint
import android.graphics.Color
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.widget.NestedScrollView
import com.alibaba.android.arouter.facade.annotation.Route

import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMirrorActivityWinWillTalkBinding
import com.sisyphe.toolkit.BigDecimalUtils
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.px
import dagger.hilt.android.AndroidEntryPoint
import net.lucode.hackware.magicindicator.buildins.ArgbEvaluatorHolder
import java.math.BigDecimal

@Route(path = Router.ActivityScope.winWillTalk, name = "问闻书店-设计者说")
@AndroidEntryPoint
class WinWillTalkActivity : AppCompatActivity() {
    private lateinit var binding: LibMirrorActivityWinWillTalkBinding

    @SuppressLint("ResourceType")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = LibMirrorActivityWinWillTalkBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setStatusBarColor(R.color.lib_framework_black)
        binding.libMirrorActivityTalkNaviBarBack.setRepeatClickListener {
            finish()
        }

        val mSelectedColor = ContextCompat.getColor(this, R.color.lib_framework_white)
        val mNormalColor = ContextCompat.getColor(this, R.color.lib_framework_black)
        binding.libMirrorActivityTalkScroll.setOnScrollChangeListener(NestedScrollView.OnScrollChangeListener { v, scrollX, scrollY, oldScrollX, oldScrollY ->
            if (scrollY >= 100f.px()) {
                binding.libMirrorActivityTalkTopBar.alpha = 1f
                binding.libMirrorActivityTalkNaviBarBack.setTextColor(Color.WHITE)
            } else {
                val offset = BigDecimalUtils.div(scrollY.toString(), 100f.px().toString(), BigDecimal.ROUND_HALF_DOWN).toDouble()
                binding.libMirrorActivityTalkTopBar.alpha = offset.toFloat()

                val color: Int = ArgbEvaluatorHolder.eval(offset.toFloat(), mNormalColor, mSelectedColor)
                binding.libMirrorActivityTalkNaviBarBack.setTextColor(color)
            }
        })
    }
}
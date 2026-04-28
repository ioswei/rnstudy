package com.sisyphe.mirror.view

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.gaea.entity.StoreShowLayoutModelEntity
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMirrorWinWillThemeViewBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router

class WinWillThemView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0,
) : ConstraintLayout(context, attrs, defStyleAttr), View.OnClickListener {
    var binding: LibMirrorWinWillThemeViewBinding? = null
    var mStationCode: String? = null
    var mCategoryItems: MutableList<StoreShowLayoutModelEntity> = mutableListOf()

    init {
        binding = LibMirrorWinWillThemeViewBinding.inflate(LayoutInflater.from(context), this, true)
        setClickListener()
        binding?.libMirrorWinWillTheme1?.loadSrcImage("https://fts.sisyphe.cn/resources/winwill/winwill-theme-0.png")
        binding?.libMirrorWinWillTheme10?.loadSrcImage("https://fts.sisyphe.cn/resources/winwill/winwill-theme-9.png")
    }

    private fun setClickListener() {
        binding?.libMirrorWinWillTheme1?.setRepeatClickListener(this)
        binding?.libMirrorWinWillTheme2?.setRepeatClickListener(this)
        binding?.libMirrorWinWillTheme3?.setRepeatClickListener(this)
        binding?.libMirrorWinWillTheme4?.setRepeatClickListener(this)
        binding?.libMirrorWinWillTheme5?.setRepeatClickListener(this)
        binding?.libMirrorWinWillTheme6?.setRepeatClickListener(this)
        binding?.libMirrorWinWillTheme7?.setRepeatClickListener(this)
        binding?.libMirrorWinWillTheme8?.setRepeatClickListener(this)
        binding?.libMirrorWinWillTheme9?.setRepeatClickListener(this)
        binding?.libMirrorWinWillTheme10?.setRepeatClickListener(this)
    }

    fun setData(categoryItems: MutableList<StoreShowLayoutModelEntity>?, stationCode: String) {
        mStationCode = stationCode
        categoryItems?.let { mCategoryItems.addAll(it) }
        // 请求数据
        categoryItems?.apply {
            repeat(this.size) {
                var textView: TextView? = null
                when (it) {
                    0 -> {
                        textView = binding?.libMirrorWinWillThemeText1
                    }

                    1 -> {
                        textView = binding?.libMirrorWinWillThemeText2
                    }

                    2 -> {
                        textView = binding?.libMirrorWinWillThemeText3
                    }

                    3 -> {
                        textView = binding?.libMirrorWinWillThemeText4
                    }

                    4 -> {
                        textView = binding?.libMirrorWinWillThemeText5
                    }

                    5 -> {
                        textView = binding?.libMirrorWinWillThemeText6
                    }

                    6 -> {
                        textView = binding?.libMirrorWinWillThemeText7
                    }

                    7 -> {
                        textView = binding?.libMirrorWinWillThemeText8
                    }

                    8 -> {
                        textView = binding?.libMirrorWinWillThemeText9
                    }

                    9 -> {
                        textView = binding?.libMirrorWinWillThemeText10
                    }
                }
                textView?.text = this[it].title
            }
        }
    }

    override fun onClick(v: View) {
        var index = 0
        when (v.id) {
            R.id.lib_mirror_win_will_theme1 -> {
                index = 0
            }

            R.id.lib_mirror_win_will_theme2 -> {
                index = 1
            }

            R.id.lib_mirror_win_will_theme3 -> {
                index = 2
            }

            R.id.lib_mirror_win_will_theme4 -> {
                index = 3
            }

            R.id.lib_mirror_win_will_theme5 -> {
                index = 4
            }

            R.id.lib_mirror_win_will_theme6 -> {
                index = 5
            }

            R.id.lib_mirror_win_will_theme7 -> {
                index = 6
            }

            R.id.lib_mirror_win_will_theme8 -> {
                index = 7
            }

            R.id.lib_mirror_win_will_theme9 -> {
                index = 8
            }

            R.id.lib_mirror_win_will_theme10 -> {
                index = 9
            }
        }

        if (index >= mCategoryItems.size) {
            return
        }
        val categoryCode = mCategoryItems[index].refCode

        ARouter.getInstance().build(Router.ActivityScope.winWillTenTheme)
            .withString(CommonConstant.BundleKey.STATION_CODE, mStationCode)
            .withString(CommonConstant.BundleKey.CATEGORY_CODE, categoryCode)
            .withString(CommonConstant.BundleKey.CATEGORY_NAME, mCategoryItems[index].title)
            .withInt(CommonConstant.BundleKey.INDEX, index)
            .navigation()
    }
}
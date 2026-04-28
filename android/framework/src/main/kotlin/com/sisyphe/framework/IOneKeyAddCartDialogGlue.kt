package com.sisyphe.framework

import androidx.fragment.app.FragmentManager
import com.alibaba.android.arouter.facade.template.IProvider

/**
 * 一键加购
 */
interface IOneKeyAddCartDialogGlue : IProvider {

    fun open(fm: FragmentManager, productSpuCodeList: ArrayList<String>, comeFromType: ComeFromType)

    enum class ComeFromType(val describe: String) {
        CUSTOM_PAGE("自定义页面"),
        ARTICLE_PAGE("文章详情页面"),
        VIDEO_PAGE("视频详情页面"),
        CULTURE("文化活动详情页面"),
    }

}
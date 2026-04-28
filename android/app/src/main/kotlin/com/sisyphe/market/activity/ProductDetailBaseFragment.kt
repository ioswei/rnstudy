package com.sisyphe.market.activity

import androidx.fragment.app.Fragment
//import com.dueeeke.videoplayer.player.AbstractPlayer
import xyz.doikki.videoplayer.player.VideoView

open class ProductDetailBaseFragment : Fragment() {

    val mVideoView by lazy { context?.let { VideoView(it) } }  // 视频播放控件

    /**
     * 设置显示图片的ViewPager是否可以左右滑动
     */
    open fun setShowPicViewPageNoScroll(isScroll: Boolean) {}

    open fun onBackPressed() {}

    override fun onDestroy() {
        super.onDestroy()
        mVideoView?.release()
    }
}
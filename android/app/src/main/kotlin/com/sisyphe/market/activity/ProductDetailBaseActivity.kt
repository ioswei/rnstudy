package com.sisyphe.market.activity

import androidx.appcompat.app.AppCompatActivity
//import com.dueeeke.videoplayer.player.AbstractPlayer
//import xyz.doikki.videoplayer.player.AbstractPlayer
import xyz.doikki.videoplayer.player.VideoView

open class ProductDetailBaseActivity : AppCompatActivity() {

    val mVideoView by lazy { VideoView(this) }  // 视频播放控件

    /**
     * 设置显示图片的ViewPager是否可以左右滑动
     */
    open fun setShowPicViewPageNoScroll(isScroll: Boolean) {}

}
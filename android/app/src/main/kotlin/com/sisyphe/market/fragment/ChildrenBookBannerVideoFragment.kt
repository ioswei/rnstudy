package com.sisyphe.market.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.framework.view.player.PlayerView
import com.sisyphe.gaea.entity.BannerMediaEntity
import com.sisyphe.mobile.databinding.LibMarketFragmentChildrenBookBannerVideoBinding
import com.sisyphe.market.event.PauseVideoEvent
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode

/**
 * 少儿馆图书详情Banner视频播放页面
 */
@Route(path = Router.FragmentScope.childrenBookBannerVideoFragment, name = "少儿馆图书详情Banner视频播放页面")
class ChildrenBookBannerVideoFragment : Fragment() {

    private var binding: LibMarketFragmentChildrenBookBannerVideoBinding? = null

    @Autowired(name = CommonConstant.BundleKey.MEDIA_URL)
    lateinit var bannerMediaEntity: BannerMediaEntity

    @Autowired(name = CommonConstant.BundleKey.KEY_FRAME)
    @JvmField
    var coverImageUrl: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ARouter.getInstance().inject(this)
        EventBus.getDefault().register(this)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = LibMarketFragmentChildrenBookBannerVideoBinding.inflate(inflater, container, false)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val mediaEntity = PlayerView.MediaEntity(bannerMediaEntity.mediaUrl, 1, coverImageUrl = coverImageUrl ?: "")
        binding?.libMarketFragmentChildrenBookBannerVideoPlayer?.apply {
            setVideoView(
                entity = mediaEntity,
                isTopMargin = false,
                customController = null,
                isAutoPlay = false
            )
            playStateBlock = {
                //播放状态回调 0未开始 1播放 2暂停 3播放完成
                if (it == 3) {
                    binding?.libMarketFragmentChildrenBookBannerVideoPlayer?.setVideoCover(mediaEntity.coverImageUrl)
                }
            }
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(any: Any) {
        if (any is PauseVideoEvent) {
            binding?.libMarketFragmentChildrenBookBannerVideoPlayer?.pause()
        }
    }

    override fun onPause() {
        super.onPause()
        binding?.libMarketFragmentChildrenBookBannerVideoPlayer?.pause()
    }

    override fun onDestroy() {
        EventBus.getDefault().unregister(this)
        binding?.libMarketFragmentChildrenBookBannerVideoPlayer?.release()
        binding = null
        super.onDestroy()
    }
}
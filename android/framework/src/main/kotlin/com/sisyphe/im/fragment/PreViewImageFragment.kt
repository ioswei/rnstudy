package com.sisyphe.im.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.framework.R
import com.sisyphe.framework.bean.PreviewEntity
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.databinding.LibShareFragmentPrevViewLayoutBinding
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.im.widget.SaveIMPhotoDialog
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router

/**
 *Created by chm
 *on 2021/3/16
 */
@Route(path = Router.FragmentScope.preViewFragment, name = "查看大图Fragment")
class PreViewImageFragment : Fragment() {

    private var preViewViewBinding: LibShareFragmentPrevViewLayoutBinding? = null

    @Autowired(name = CommonConstant.BundleKey.MEDIA_URL)
    @JvmField
    var pictureUrl: PreviewEntity? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        preViewViewBinding = LibShareFragmentPrevViewLayoutBinding.inflate(layoutInflater, container, false)
        return preViewViewBinding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        ARouter.getInstance().inject(this)
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        preViewViewBinding?.libMessagePreviewImage?.apply {
            this.loadSrcImage(
                url = pictureUrl?.url ?: "",
                placeResource = R.mipmap.lib_message_ic_im_failure_default,
                errorResource = R.mipmap.lib_message_ic_im_failure_default,
            )

            setScale(1.0f, true)

            setRepeatClickListener {
                activity?.onBackPressed()
            }

            // 文创封面长按保存
            setOnLongClickListener {
                pictureUrl?.url?.let { it1 -> SaveIMPhotoDialog(it1).open(childFragmentManager) }
                true
            }
        }
    }

    override fun onDestroy() {
        preViewViewBinding = null
        super.onDestroy()
    }

}
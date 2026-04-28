package com.sisyphe.share

import android.view.LayoutInflater
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.res.ResourcesCompat
import com.sisyphe.framework.R
import com.sisyphe.framework.databinding.LibShareDialogFocusCalendarBinding
import com.sisyphe.share.bean.ShareEnum
import com.sisyphe.share.bean.ShareObject
import com.sisyphe.share.listener.ClickShareListener

/**
 * 阅历分享
 * */
class ShareFocusCalendarDialog(
    private val data: ShareObject?,
    shareListener: ClickShareListener?,
    activity: AppCompatActivity,
    block: ((ShareEnum.DestType) -> Unit)? = null
) : ShareFrameworkDialog(null, shareListener, activity, block) {

    private var childBinding: LibShareDialogFocusCalendarBinding? = null

    override fun getCustomView(): View? {
        childBinding = LibShareDialogFocusCalendarBinding.inflate(LayoutInflater.from(context))
        return childBinding?.root
    }

    override fun bandDataView() {
        childBinding?.libShareIvCloseTwo?.setOnClickListener { dismiss() }

        //设置分享封面
        setCustomBackground(local = ResourcesCompat.getDrawable(resources, R.mipmap.lib_framework_calendar_bg, null))
        val bitmaps = data?.normalObject?.bitmaps
        if (data != null && data.stype == ShareEnum.SourceType.CALENDER) {
            if (bitmaps != null && bitmaps.size > 0) {
                childBinding?.libShareIvSharePic?.setImageBitmap(bitmaps[0])
                setShareImage(bitmaps[0])
            }
        }
    }

    override fun onDestroy() {
        childBinding = null
        super.onDestroy()
    }
}
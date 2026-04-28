package com.sisyphe.framework.view.blur.realtimeimpl

import android.content.Context
import android.content.pm.ApplicationInfo
import android.graphics.Bitmap
import android.renderscript.Allocation
import android.renderscript.Element
import android.renderscript.RSInvalidStateException
import android.renderscript.RSRuntimeException
import android.renderscript.RenderScript
import android.renderscript.ScriptIntrinsicBlur

/**
 * 默认高斯模糊实现函数
 * */
class BlurNormalImpl : BlurIf {
    private var mRenderScript: RenderScript? = null
    private var mBlurScript: ScriptIntrinsicBlur? = null
    private var mBlurInput: Allocation? = null
    private var mBlurOutput: Allocation? = null

    override fun prepare(context: Context?, buffer: Bitmap?, radius: Float): Boolean {
        try {
            if (mRenderScript == null) {
                try {
                    mRenderScript = RenderScript.create(context)
                    mBlurScript = ScriptIntrinsicBlur.create(mRenderScript, Element.U8_4(mRenderScript))
                } catch (e: RSRuntimeException) {
                    return if (isDebug(context)) {
                        throw e
                    } else {
                        // In release mode, just ignore
                        release()
                        false
                    }
                }
            }
            mBlurScript?.setRadius(radius)
            mBlurInput = Allocation.createFromBitmap(
                mRenderScript, buffer,
                Allocation.MipmapControl.MIPMAP_NONE, Allocation.USAGE_SCRIPT
            )
            mBlurOutput = Allocation.createTyped(mRenderScript, mBlurInput?.type)
        } catch (e: Exception) {
        }
        return true
    }

    override fun release() {
        try {
            if (mBlurInput != null) {
                mBlurInput?.destroy()
                mBlurInput = null
            }
            if (mBlurOutput != null) {
                mBlurOutput?.destroy()
                mBlurOutput = null
            }
            if (mBlurScript != null) {
                mBlurScript?.destroy()
                mBlurScript = null
            }
            if (mRenderScript != null) {
                mRenderScript?.destroy()
                mRenderScript = null
            }

        } catch (_: Exception) {
        }
    }

    override fun blur(input: Bitmap?, output: Bitmap?) {
        try {
            mBlurInput?.copyFrom(input)
            mBlurScript?.setInput(mBlurInput)
            mBlurScript?.forEach(mBlurOutput)
            mBlurOutput?.copyTo(output)
        } catch (e: RSInvalidStateException) {
            // In release mode, just ignore
            e.printStackTrace()
            release()
        }
    }

    companion object {
        // android:debuggable="true" in AndroidManifest.xml (auto set by build tool)
        var DEBUG: Boolean? = null
        fun isDebug(ctx: Context?): Boolean {
            if (DEBUG == null && ctx != null) {
                DEBUG = ctx.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0
            }
            return DEBUG === java.lang.Boolean.TRUE
        }
    }
}
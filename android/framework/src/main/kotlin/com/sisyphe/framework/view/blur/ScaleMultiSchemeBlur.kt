package com.sisyphe.framework.view.blur

import android.content.Context
import android.graphics.Bitmap
import android.renderscript.Allocation
import android.renderscript.Element
import android.renderscript.RenderScript
import android.renderscript.ScriptIntrinsicBlur
import com.troy.Trojan
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * 图片高斯模糊（支持RS与FAST）
 * */
class ScaleMultiSchemeBlur(context: Context?) {

    private val trojan by lazy { Trojan.getFactory(this::class.java) }

    private val SCALE = 1 / 8.0f //default scale

    private var mBitmap: Bitmap? = null
    private var mRadius = 0
    private var mScale = SCALE
    private var mContext: Context? = null
    private var mPolicy = BlurPolicy.RS_BLUR //默认使用rs 模糊图片

    enum class BlurPolicy {
        RS_BLUR, FAST_BLUR
    }

    init {
        mContext = context?.applicationContext
    }

    companion object {
        @Volatile
        private var singleton: ScaleMultiSchemeBlur? = null

        /**
         * 单例
         * @param context
         * @return
         */
        fun with(context: Context?): ScaleMultiSchemeBlur? {
            if (singleton == null) {
                synchronized(ScaleMultiSchemeBlur::class.java) {
                    if (singleton == null) {
                        singleton = ScaleMultiSchemeBlur(context)
                    }
                }
            }
            return singleton
        }
    }


    fun blur(): Bitmap? {
        if (mBitmap == null) {
            throw RuntimeException("Bitmap can not be null")
        }
        if (mRadius == 0) {
            throw RuntimeException("radius must > 0")
        }
        // support library running on 2.3(API 9)  and higher 算法
        return mBitmap?.let {
            if (mPolicy == BlurPolicy.FAST_BLUR) {
                trojan.debug("blur fast algorithm")
                fastBlur(it, mScale, mRadius)
            } else {
                trojan.debug("blur render script  algorithm")
                rsBlur(mContext, it, mRadius, mScale)
            }
        }
    }

    /**
     * 模糊的算法策略
     * @param policy
     * @return
     */
    fun policy(policy: BlurPolicy): ScaleMultiSchemeBlur {
        mPolicy = policy
        return this
    }

    /**
     * 模糊的Bitmap
     * @param bitmap
     * @return
     */
    fun bitmap(bitmap: Bitmap?): ScaleMultiSchemeBlur {
        mBitmap = bitmap
        return this
    }

    /**
     * 缩放的系数
     * @param scale
     * @return
     */
    fun scale(scale: Int): ScaleMultiSchemeBlur {
        mScale = 1.0f / scale
        return this
    }

    /**
     * 模糊的半径，0-25
     * @param radius
     * @return
     */
    fun radius(radius: Int): ScaleMultiSchemeBlur {
        mRadius = radius
        return this
    }

    /**
     * 使用RenderScript 模糊图片
     * @param context
     * @param source
     * @return
     */
    private fun rsBlur(context: Context?, source: Bitmap, radius: Int, scale: Float): Bitmap? {
        trojan.debug("origin size:" + source.width + "*" + source.height)
        val width = (source.width * scale).roundToInt()
        val height = (source.height * scale).roundToInt()
        val inputBmp = Bitmap.createScaledBitmap(source, width, height, false)
        val renderScript = RenderScript.create(context)
        trojan.debug("scale size:" + inputBmp.width + "*" + inputBmp.height)

        // Allocate memory for Renderscript to work with
        val input = Allocation.createFromBitmap(renderScript, inputBmp)
        val output = Allocation.createTyped(renderScript, input.type)

        // Load up an instance of the specific script that we want to use.
        val scriptIntrinsicBlur = ScriptIntrinsicBlur.create(renderScript, Element.U8_4(renderScript))
        scriptIntrinsicBlur.setInput(input)

        // Set the blur radius
        scriptIntrinsicBlur.setRadius(radius.toFloat())

        // Start the ScriptIntrinisicBlur
        scriptIntrinsicBlur.forEach(output)

        // Copy the output to the blurred bitmap
        output.copyTo(inputBmp)
        renderScript.destroy()
        return inputBmp
    }

    /**
     * Stack Blur v1.0 from
     * http://www.quasimondo.com/StackBlurForCanvas/StackBlurDemo.html
     * Java Author: Mario Klingemann <mario at quasimondo.com>
     * http://incubator.quasimondo.com
     *
     * created Feburary 29, 2004
     * Android port : Yahel Bouaziz <yahel at kayenko.com>
     * http://www.kayenko.com
     * ported april 5th, 2012
     *
     * This is a compromise between Gaussian Blur and Box blur
     * It creates much better looking blurs than Box Blur, but is
     * 7x faster than my Gaussian Blur implementation.
     *
     * I called it Stack Blur because this describes best how this
     * filter works internally: it creates a kind of moving stack
     * of colors whilst scanning through the image. Thereby it
     * just has to add one new block of color to the right side
     * of the stack and remove the leftmost color. The remaining
     * colors on the topmost layer of the stack are either added on
     * or reduced by one, depending on if they are on the right or
     * on the left side of the stack.
     *
     * If you are using this algorithm in your code please add
     * the following line:
     * Stack Blur Algorithm by Mario Klingemann <mario></mario>@quasimondo.com>
    </yahel></mario> */
    private fun fastBlur(sourceBitmap: Bitmap, scale: Float, radius: Int): Bitmap? {
        var sentBitmap = sourceBitmap
        val width = (sentBitmap.width * scale).roundToInt()
        val height = (sentBitmap.height * scale).roundToInt()
        sentBitmap = Bitmap.createScaledBitmap(sentBitmap, width, height, false)
        val bitmap = sentBitmap.copy(sentBitmap.config!!, true)
        if (radius < 1) {
            return null
        }
        val w = bitmap.width
        val h = bitmap.height
        val pix = IntArray(w * h)
        trojan.debug(w.toString() + " " + h + " " + pix.size)
        bitmap.getPixels(pix, 0, w, 0, 0, w, h)
        val wm = w - 1
        val hm = h - 1
        val wh = w * h
        val div = radius + radius + 1
        val r = IntArray(wh)
        val g = IntArray(wh)
        val b = IntArray(wh)
        var rsum: Int
        var gsum: Int
        var bsum: Int
        var x: Int
        var y: Int
        var i: Int
        var p: Int
        var yp: Int
        var yi: Int
        var yw: Int
        val vmin = IntArray(max(w, h))
        var divsum = div + 1 shr 1
        divsum *= divsum
        val dv = IntArray(256 * divsum)
        i = 0
        while (i < 256 * divsum) {
            dv[i] = i / divsum
            i++
        }
        yi = 0
        yw = yi
        val stack = Array(div) { IntArray(3) }
        var stackpointer: Int
        var stackstart: Int
        var sir: IntArray
        var rbs: Int
        val r1 = radius + 1
        var routsum: Int
        var goutsum: Int
        var boutsum: Int
        var rinsum: Int
        var ginsum: Int
        var binsum: Int
        y = 0
        while (y < h) {
            bsum = 0
            gsum = bsum
            rsum = gsum
            boutsum = rsum
            goutsum = boutsum
            routsum = goutsum
            binsum = routsum
            ginsum = binsum
            rinsum = ginsum
            i = -radius
            while (i <= radius) {
                p = pix[yi + min(wm, max(i, 0))]
                sir = stack[i + radius]
                sir[0] = p and 0xff0000 shr 16
                sir[1] = p and 0x00ff00 shr 8
                sir[2] = p and 0x0000ff
                rbs = r1 - abs(i)
                rsum += sir[0] * rbs
                gsum += sir[1] * rbs
                bsum += sir[2] * rbs
                if (i > 0) {
                    rinsum += sir[0]
                    ginsum += sir[1]
                    binsum += sir[2]
                } else {
                    routsum += sir[0]
                    goutsum += sir[1]
                    boutsum += sir[2]
                }
                i++
            }
            stackpointer = radius
            x = 0
            while (x < w) {
                r[yi] = dv[rsum]
                g[yi] = dv[gsum]
                b[yi] = dv[bsum]
                rsum -= routsum
                gsum -= goutsum
                bsum -= boutsum
                stackstart = stackpointer - radius + div
                sir = stack[stackstart % div]
                routsum -= sir[0]
                goutsum -= sir[1]
                boutsum -= sir[2]
                if (y == 0) {
                    vmin[x] = min(x + radius + 1, wm)
                }
                p = pix[yw + vmin[x]]
                sir[0] = p and 0xff0000 shr 16
                sir[1] = p and 0x00ff00 shr 8
                sir[2] = p and 0x0000ff
                rinsum += sir[0]
                ginsum += sir[1]
                binsum += sir[2]
                rsum += rinsum
                gsum += ginsum
                bsum += binsum
                stackpointer = (stackpointer + 1) % div
                sir = stack[stackpointer % div]
                routsum += sir[0]
                goutsum += sir[1]
                boutsum += sir[2]
                rinsum -= sir[0]
                ginsum -= sir[1]
                binsum -= sir[2]
                yi++
                x++
            }
            yw += w
            y++
        }
        x = 0
        while (x < w) {
            bsum = 0
            gsum = bsum
            rsum = gsum
            boutsum = rsum
            goutsum = boutsum
            routsum = goutsum
            binsum = routsum
            ginsum = binsum
            rinsum = ginsum
            yp = -radius * w
            i = -radius
            while (i <= radius) {
                yi = max(0, yp) + x
                sir = stack[i + radius]
                sir[0] = r[yi]
                sir[1] = g[yi]
                sir[2] = b[yi]
                rbs = r1 - abs(i)
                rsum += r[yi] * rbs
                gsum += g[yi] * rbs
                bsum += b[yi] * rbs
                if (i > 0) {
                    rinsum += sir[0]
                    ginsum += sir[1]
                    binsum += sir[2]
                } else {
                    routsum += sir[0]
                    goutsum += sir[1]
                    boutsum += sir[2]
                }
                if (i < hm) {
                    yp += w
                }
                i++
            }
            yi = x
            stackpointer = radius
            y = 0
            while (y < h) {

                // Preserve alpha channel: ( 0xff000000 & pix[yi] )
                pix[yi] = -0x1000000 and pix[yi] or (dv[rsum] shl 16) or (dv[gsum] shl 8) or dv[bsum]
                rsum -= routsum
                gsum -= goutsum
                bsum -= boutsum
                stackstart = stackpointer - radius + div
                sir = stack[stackstart % div]
                routsum -= sir[0]
                goutsum -= sir[1]
                boutsum -= sir[2]
                if (x == 0) {
                    vmin[y] = min(y + r1, hm) * w
                }
                p = x + vmin[y]
                sir[0] = r[p]
                sir[1] = g[p]
                sir[2] = b[p]
                rinsum += sir[0]
                ginsum += sir[1]
                binsum += sir[2]
                rsum += rinsum
                gsum += ginsum
                bsum += binsum
                stackpointer = (stackpointer + 1) % div
                sir = stack[stackpointer]
                routsum += sir[0]
                goutsum += sir[1]
                boutsum += sir[2]
                rinsum -= sir[0]
                ginsum -= sir[1]
                binsum -= sir[2]
                yi += w
                y++
            }
            x++
        }
        trojan.debug(w.toString() + " " + h + " " + pix.size)
        bitmap.setPixels(pix, 0, w, 0, 0, w, h)

        return bitmap
    }
}
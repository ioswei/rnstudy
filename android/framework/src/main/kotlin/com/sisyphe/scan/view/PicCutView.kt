package com.sisyphe.scan.view

import android.animation.ValueAnimator
import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.PointF
import android.graphics.Rect
import android.util.AttributeSet
import android.util.DisplayMetrics
import android.view.MotionEvent
import android.view.View
import com.sisyphe.toolkit.px
import com.troy.Trojan
import java.util.Queue
import java.util.concurrent.LinkedBlockingQueue


/**
 * 定制产物，需要请单独创建并修改
 */
class PicCutView : View {

    private val trojan by lazy { Trojan.getFactory(this::class.java) }

    private var mPrevCurrentCenter: PointF? = null
    private var mPrevDistance = Float.MIN_VALUE
    private var mTotalScale = 1f

    /**
     * resetView初始化图片时的大小，不变
     */
    private var mInitScale = 1f

    /**
     * resetView初始化图片时的边距
     */
    private var initPicScalePX = 0f

    /**
     * 触摸点点距队列
     */
    private val mTouchDistanceQueue: Queue<Float> = LinkedBlockingQueue()
    private var mBmp: Bitmap? = null
    private var mMatrix: Matrix? = null
    private var mAvergeX = 0f
    private var mAvergeY = 0f
    private var mPrevPointCount = 0

    /**
     * setPic的方式
     */
    private var mSetPicWay: RectType = RectType.TYPE_3_4

    /**
     * setPicWay = 1时依靠居中选择框
     */
    private var mCutW = 0
    private var mCutH = 0
    private var mdX = 0f
    private var mdY = 0f
    private var mWidth = 0
    private var mHeight = 0
    private var mCutRect: Rect? = null
    private var mCutRectInitedClone: Rect? = null

    /**
     * 图片超出整个屏幕后，裁剪框可拖动范围
     */
    private var cutFrameRect: Rect? = null

    /**
     * 默认缩放最小比例为初始化时的100%，如果低于1，则会出现留白
     */
    private var mScaleMin = 1f

    /**
     * 默认缩放最大比例为初始化时的2倍
     */
    private var mScaleMax = 2.0f

    /**
     * 横向移动不得小于x轴长度的百分比
     */
    private var mBorderXMin = 0.2f

    /**
     * 横向移动不得大于x轴长度的百分比
     */
    private var mBorderXMax = 0.8f

    /**
     * 横向移动不得小于y轴长度的百分比
     */
    private var mBorderYMin = 0.2f

    /**
     * 横向移动不得大于y轴长度的百分比
     */
    private var mBorderYMax = 0.8f
    private val mDebug = false

    /**
     * 是否可以修改缩放框
     */
    private val mCanChangeRect = true

    /**
     * 是否可以移动缩放
     */
    private var mCanMoveAndScale = true

    /**
     * 裁剪框修改后抬起动画
     */
    private val mTransFinishAnim: ValueAnimator? = null

    /**
     * 是否显示提示
     */
    private val mIsShowTip: Boolean = false

    /**
     * 当前正在拖拽哪个裁剪框角
     */
    private var mCutRectLeftTopIsDragging = false
    private var mCutRectLeftBottomIsDragging = false
    private var mCutRectRightTopIsDragging = false
    private var mCutRectRightBottomIsDragging = false
    private fun init() {
        if (mMatrix == null) {
            mMatrix = Matrix()
        }
    }

    constructor(context: Context?) : super(context) {
        init()
    }

    constructor(context: Context?, attrs: AttributeSet?) : super(context, attrs) {
        init()
    }

    constructor(context: Context?, attrs: AttributeSet?, defStyleAttr: Int) : super(context, attrs, defStyleAttr) {
        init()
    }

    fun setPic(bmp: Bitmap?, rectType: RectType) { //使用默认3：4裁剪框
        mBmp = bmp
        mSetPicWay = rectType
        countRect()
        resetView()
    }

    fun setPic(bmp: Bitmap?, rect: Rect) { //定制选择框大小和位置
        mBmp = bmp
        setCutPicRect(rect)
        mSetPicWay = RectType.TYPE_INPUT_RECT
        resetView()
    }

    fun setPic(bmp: Bitmap?, cutW: Int, cutH: Int) { //定制选择框的宽和高但剧中
        mBmp = bmp
        mCutW = cutW
        mCutH = cutH
        if (mWidth > 0 && mHeight > 0) {
            mCutRect = Rect((mWidth - mCutW) / 2, (mHeight - mCutH) / 2, (mWidth - mCutW) / 2 + mCutW, (mHeight - mCutH) / 2 + mCutH)
            if (mCanChangeRect) {
                mCutRectInitedClone = Rect(mCutRect)
            }
        }
        //等onMeasuer时设置Rect
        mSetPicWay = RectType.TYPE_INPUT_WH
        resetView()
    }

    /**
     * 设置最小能缩放到初始化比例的多少比例
     *
     * @param scaleMin 最小能缩放到初始化比例的多少
     */
    fun setScaleMin(scaleMin: Float) {
        mScaleMin = scaleMin
    }

    /**
     * 设置最大能缩放到初始化比例的多少比例
     *
     * @param scaleMax 最大能缩放到初始化比例的多少
     */
    fun setScaleMax(scaleMax: Float) {
        mScaleMax = scaleMax
    }

    /**
     * 设置横向移动不得小于x轴长度的百分比
     *
     * @param borderXMin 横向移动不得小于x轴长度的百分比
     */
    fun setBorderXMin(borderXMin: Float) {
        mBorderXMin = borderXMin
    }

    /**
     * 设置横向移动不得大于x轴长度的百分比
     *
     * @param borderXMax 横向移动不得大于x轴长度的百分比
     */
    fun setBorderXMax(borderXMax: Float) {
        mBorderXMax = borderXMax
    }

    /**
     * 设置横向移动不得小于y轴长度的百分比
     *
     * @param borderYMin 横向移动不得小于y轴长度的百分比
     */
    fun setBorderYMin(borderYMin: Float) {
        mBorderYMin = borderYMin
    }

    /**
     * 设置横向移动不得大于y轴长度的百分比
     *
     * @param borderYMax 横向移动不得大于y轴长度的百分比
     */
    fun setBorderYMax(borderYMax: Float) {
        mBorderYMax = borderYMax
    }

    /**
     * 每加载一张图片都要重初始化缩放等所有参数，因为每张图片的长宽参数都不一样
     */
    private fun resetView() {
        if (mBmp != null && mBmp?.isRecycled != true && mWidth > 0 && mHeight > 0 && mCutRect != null) {
            val bmpH = mBmp?.height ?: 0
            val bmpW = mBmp?.width ?: 0
            //复原参数
            mMatrix = Matrix()
            mTotalScale = 1f
            mdY = 0f
            mdX = mdY
            //图片中间部分放在控件上
            val scale: Float
            /*//图片缩放到view的宽高可以容纳的程度
            if (bmpW >= bmpH) { //bmpH是短边时
                scale = mCutRect!!.height().toFloat() / bmpH
                mdX -= (bmpW * scale - mWidth) / 2 //移动到view的中间位置
                mdY = mCutRect!!.top.toFloat() //移动到Rect上边界
            } else { //bmpW是短边时
                scale = mCutRect!!.width().toFloat() / bmpW
                mdX = mCutRect!!.left.toFloat() //移动到Rect左边界
                mdY -= (bmpH * scale - mHeight) / 2
            }*/
            //图片缩放到view的宽高可以容纳的程度
            scale = (mWidth.toFloat() - initPicScalePX) / bmpW
            mdY -= ((bmpH * scale - mHeight) / 2) //移动到view的中间位置
            mdX = initPicScalePX / 2 //移动到Rect上边界
//            if (bmpW >= bmpH) { //bmpH是短边时
//
//            } else { //bmpW是短边时
//                scale = mHeight.toFloat() / bmpH
//                mdY = 0f //移动到Rect左边界
//                mdX -= ((bmpH * scale - mHeight) / 2)
//            }
            //先以左上角0，0点缩放到目标比例
            mMatrix!!.postScale(scale, scale, 0f, 0f)
            //再放到中线位置
            mMatrix!!.postTranslate(mdX, mdY) //等效于mMatrix.postScale(scale, scale, mHeight / 2, mWidth / 2)（以中线为缩放中心缩放）
            mTotalScale = scale
            mInitScale = scale
            invalidate()
        }
    }

    /**
     * 缩放函数
     *
     * @param scale 本次缩放量
     * @param px    缩放中心x坐标
     * @param py    缩放中心y坐标
     */
    fun scale(scale: Float, px: Float, py: Float) {
        if (mCutRect == null) {
            return
        }
        val relatedTotalScale = mTotalScale / mInitScale //因为resetView时为了让图片刚好可以被屏幕包裹，本身就做过缩放，所以mTotalScale不为1，但为了方便接下来缩放比例换算，把初始化后的比例看作1。
        if (scale < 1f && relatedTotalScale * scale < mScaleMin) { //如果正在试图缩小，但计算出缩小后的比例值会小于最小限制比例，则取消缩放
            return
        }
        if (scale >= 1f && (relatedTotalScale * scale) > mScaleMax && !mCanChangeRect) {
            return
        }
        if (mMatrix != null && mBmp != null && !mBmp!!.isRecycled) {
            mMatrix!!.postScale(scale, scale, px, py)
            mTotalScale *= scale
            val bmpW = mBmp!!.width
            val bmpH = mBmp!!.height
            //不允许缩放时出框
            val matrix = FloatArray(9)
            mMatrix!!.getValues(matrix)
            if (matrix[2] < mCutRect!!.left && matrix[2] + bmpW * mTotalScale < mCutRect!!.right) {
                matrix[2] += mCutRect!!.right - (matrix[2] + bmpW * mTotalScale)
            }
            if (matrix[2] > mCutRect!!.left && matrix[2] + bmpW * mTotalScale > mCutRect!!.right) {
                matrix[2] = mCutRect!!.left.toFloat()
            }
            if (matrix[5] < mCutRect!!.top && matrix[5] + bmpH * mTotalScale < mCutRect!!.bottom) {
                matrix[5] += mCutRect!!.bottom - (matrix[5] + bmpH * mTotalScale)
            }
            if (matrix[5] > mCutRect!!.top && matrix[5] + bmpH * mTotalScale > mCutRect!!.bottom) {
                matrix[5] = mCutRect!!.top.toFloat()
            }
            mMatrix!!.setValues(matrix)
            invalidate()
        }
        trojan.debug(String.format("百分比：%f", mTotalScale))
    }

    /**
     * 图片超出整个屏幕后，裁剪框可拖动范围
     */
    fun setCutFrameRect(left: Int, top: Int, right: Int, bottom: Int) {
        cutFrameRect = Rect(left, top, right, bottom)
    }

    /**
     * 设置图片初始屏幕边距
     */
    fun setInitPicScalePX(initPicScalePX: Float) {
        this.initPicScalePX = initPicScalePX
    }

    /**
     * 设置图片是否可缩放
     */
    fun setCanMoveAndScale(mCanMoveAndScale: Boolean) {
        this.mCanMoveAndScale = mCanMoveAndScale
    }

    /**
     * 移动函数
     *
     * @param inputDistanceX 本次移动距离x分量
     * @param inputDistanceY 本次移动距离y分量
     */
    private fun translate(inputDistanceX: Float, inputDistanceY: Float) {
        var distanceX = inputDistanceX
        var distanceY = inputDistanceY
        if (mMatrix != null && mBmp?.isRecycled != true && mCutRect != null) {
            //不允许用户把图片完全推出框框外:
            val matrix = FloatArray(9)
            val bmpW = mBmp!!.width
            val bmpH = mBmp!!.height
            mMatrix!!.getValues(matrix)
            val currentX = matrix[2]
            val currentY = matrix[5]
            //如果本次的distance值会让图片超出指定范围，则去除传入值的数学意义，即归0
            if (currentX + bmpW * mTotalScale + distanceX < mCutRect!!.left + mCutRect!!.width() || currentX + distanceX > mCutRect!!.left) {
                distanceX = 0f
            }
            if (currentY + bmpH * mTotalScale + distanceY < mCutRect!!.top + mCutRect!!.height() || currentY + distanceY > mCutRect!!.top) {
                distanceY = 0f
            }
            mdX += distanceX
            mdY += distanceY
            mMatrix!!.postTranslate(distanceX, distanceY)
            invalidate()
        }
        trojan.debug(String.format("x位移：%f， y位移：%f", distanceX, distanceY))
    }

    /**
     * 裁剪图片
     */
    fun cutPic(): Bitmap? {
        if (mBmp != null && mBmp?.isRecycled != true && mCutRect != null) {
            val width = mCutRect!!.width()
            val height = mCutRect!!.height()
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            val tempMatrix = Matrix(mMatrix)
            tempMatrix.postTranslate(-mCutRect!!.left.toFloat(), -mCutRect!!.top.toFloat()) //例如我要截取图片可见部分的右半部分，等同于我选择框不动，图片向左移动相应距离。所以left这个对左边的距离等同于图片要左移的距离
            val canvas = Canvas(bitmap)
            val paint = Paint()
            paint.isAntiAlias = true
            canvas.drawBitmap(mBmp!!, tempMatrix, paint)
            val scaledBmp = Bitmap.createScaledBitmap(bitmap, (width / mTotalScale).toInt(), (height / mTotalScale).toInt(), true)
            bitmap.recycle()
            return scaledBmp
        }
        return null
    }

    /**
     * 设置图片裁剪范围
     */
    private fun setCutPicRect(rect: Rect) {
        mCutRect = Rect(rect)
        if (mCanChangeRect) {
            mCutRectInitedClone = Rect(mCutRect)
        }
    }

    /* 获取测量大小*/
    private fun getMySize(measureSpec: Int): Int {
        val result: Int
        val specMode = MeasureSpec.getMode(measureSpec)
        val specSize = MeasureSpec.getSize(measureSpec)
        result = specSize //确切大小,所以将得到的尺寸给view
        return result
    }

    private fun convertDpToPixel(dp: Float, context: Context): Float {
        val resources = context.resources
        val metrics = resources.displayMetrics
        return dp * (metrics.densityDpi.toFloat() / DisplayMetrics.DENSITY_DEFAULT)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (mBmp == null || mBmp!!.isRecycled) {
            return true
        }
        val offset = convertDpToPixel(50f, context).toInt() //边框4角4个点在多大的范围内可以接受触摸事件实现拖动缩放
        val smallestEdgeSize = convertDpToPixel(20f, context).toInt() //裁剪框最小能有多小
        val leftTop = Rect(mCutRect!!.left - offset, mCutRect!!.top - offset, mCutRect!!.left + offset, mCutRect!!.top + offset)
        val rightTop = Rect(mCutRect!!.right - offset, mCutRect!!.top - offset, mCutRect!!.right + offset, mCutRect!!.top + offset)
        val leftBottom = Rect(mCutRect!!.left - offset, mCutRect!!.bottom - offset, mCutRect!!.left + offset, mCutRect!!.bottom + offset)
        val rightBottom = Rect(mCutRect!!.right - offset, mCutRect!!.bottom - offset, mCutRect!!.right + offset, mCutRect!!.bottom + offset)
        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                mCutRectLeftTopIsDragging = false
                mCutRectLeftBottomIsDragging = false
                mCutRectRightTopIsDragging = false
                mCutRectRightBottomIsDragging = false
                mPrevDistance = 0f
                mPrevPointCount = event.pointerCount
                //算出移动中心坐标、点间距离
                var i = 0
                while (i < event.pointerCount) {
                    mAvergeX += event.getX(i)
                    mAvergeY += event.getY(i)
                    if (i + 1 < event.pointerCount) {
                        mPrevDistance += Math.sqrt(Math.pow((event.getX(i + 1) - event.getX(i)).toDouble(), 2.0) + Math.pow((event.getY(i + 1) - event.getY(i)).toDouble(), 2.0)).toFloat()
                    }
                    i++
                }
                mAvergeX /= event.pointerCount.toFloat()
                mAvergeY /= event.pointerCount.toFloat()
                if (mPrevCurrentCenter == null) {
                    mPrevCurrentCenter = PointF(mAvergeX, mAvergeY)
                } else {
                    mPrevCurrentCenter!![mAvergeX] = mAvergeY
                }
                if (mCanChangeRect && event.pointerCount == 1) { //如果允许拖动裁剪框而且手指数只有1
                    //判断是否是选择rect的4个角度附近
                    if (leftTop.contains(event.x.toInt(), event.y.toInt())) {
                        mCanMoveAndScale = false
                        mCutRectLeftTopIsDragging = true
                    } else if (rightTop.contains(event.x.toInt(), event.y.toInt())) {
                        mCanMoveAndScale = false
                        mCutRectRightTopIsDragging = true
                    } else if (leftBottom.contains(event.x.toInt(), event.y.toInt())) {
                        mCanMoveAndScale = false
                        mCutRectLeftBottomIsDragging = true
                    } else if (rightBottom.contains(event.x.toInt(), event.y.toInt())) {
                        mCanMoveAndScale = false
                        mCutRectRightBottomIsDragging = true
                    }
                }
            }

            MotionEvent.ACTION_MOVE -> {
                mAvergeX = 0f
                mAvergeY = 0f
                var nowDistance = 0f
                //算出移动中心坐标、点间距离
                var i = 0
                while (i < event.pointerCount) {
                    mAvergeX += event.getX(i)
                    mAvergeY += event.getY(i)
                    if (i + 1 < event.pointerCount) {
                        nowDistance += Math.sqrt(Math.pow((event.getX(i + 1) - event.getX(i)).toDouble(), 2.0) + Math.pow((event.getY(i + 1) - event.getY(i)).toDouble(), 2.0)).toFloat()
                    }
                    i++
                }
                //现在的点间距离 除以 上次点间距离 这次得到缩放比例
                mAvergeX /= event.pointerCount.toFloat()
                mAvergeY /= event.pointerCount.toFloat()
                if (mPrevPointCount != event.pointerCount || (event.pointerCount <= 1) || mPrevPointCount <= 1) { //触摸点数突然改变 或者 触摸点不超过2，不允许缩放
                    nowDistance = 0f
                    mPrevDistance = nowDistance
                }
                //检测上次手指之间的距离mPrevDistance和这次的nowDistance之间的长度差，以这次/上次所谓缩放比例。如果缩放数据有效，则进行平均平滑化并且进行缩放
                if (mPrevDistance > 0 && nowDistance > 0) {
                    mTouchDistanceQueue.add(nowDistance / mPrevDistance)
                    if (mTouchDistanceQueue.size >= 6) {
                        val point = arrayOfNulls<Float>(mTouchDistanceQueue.size)
                        mTouchDistanceQueue.forEachIndexed { index, fl ->
                            point[index] = fl
                        }
                        var avergDistance = 0f
                        var i = 0
                        while (i < point.size) {
                            avergDistance += point[i]!!
                            i++
                        }
                        avergDistance /= point.size.toFloat()
                        if (mCanMoveAndScale) {
                            scale(Math.sqrt(avergDistance.toDouble()).toFloat(), mAvergeX, mAvergeY)
                        }
                        while (mTouchDistanceQueue.size > 6) {
                            mTouchDistanceQueue.poll()
                        }
                    }
                }
                mPrevPointCount = event.pointerCount
                mPrevDistance = nowDistance
                //当前坐标 - 上次坐标 = 偏移值，然后进行位置偏移
                if (mPrevCurrentCenter == null) {
                    mPrevCurrentCenter = PointF(mAvergeX, mAvergeY)
                    //至少要保证真正地有一个点按着移动
                } else if (event.pointerCount > 0) {
                    //如果允许拖动裁剪框而且手指数只有1
                    if (mCanChangeRect && event.pointerCount == 1 && !mCanMoveAndScale) {
                        val mCutRectBeforeChange = Rect(mCutRect)
                        //判断是否是选择rect的4个角度附近，是就跟随手指移动修改
                        val wTohRatioBeforeChange = mCutRectInitedClone!!.width().toFloat() / mCutRectInitedClone!!.height()
                        val hTowRatioBeforeChange = 1 / wTohRatioBeforeChange
                        if (leftTop.contains(event.x.toInt(), event.y.toInt()) || mCutRectLeftTopIsDragging) {
                            mCutRect!!.left += (event.getX(0) - mPrevCurrentCenter!!.x).toInt()
                            mCutRect!!.top += (event.getY(0) - mPrevCurrentCenter!!.y).toInt()
                            // 如果非自由高度
                            if (mSetPicWay != RectType.TYPE_CUSTOM) {
                                //通过重新设定符合初始化时裁剪框的比例的高，来保持比例
                                mCutRect!!.bottom = (mCutRect!!.top + mCutRect!!.width() * hTowRatioBeforeChange).toInt()
                            }
                        } else if (rightTop.contains(event.x.toInt(), event.y.toInt()) || mCutRectRightTopIsDragging) {
                            mCutRect!!.right += (event.getX(0) - mPrevCurrentCenter!!.x).toInt()
                            mCutRect!!.top += (event.getY(0) - mPrevCurrentCenter!!.y).toInt()
                            // 如果非自由高度
                            if (mSetPicWay != RectType.TYPE_CUSTOM) {
                                //通过重新设定符合初始化时裁剪框的比例的高，来保持比例
                                mCutRect!!.bottom = (mCutRect!!.top + mCutRect!!.width() * hTowRatioBeforeChange).toInt()
                            }
                        } else if (leftBottom.contains(event.x.toInt(), event.y.toInt()) || mCutRectLeftBottomIsDragging) {
                            mCutRect!!.left += (event.getX(0) - mPrevCurrentCenter!!.x).toInt()
                            mCutRect!!.bottom += (event.getY(0) - mPrevCurrentCenter!!.y).toInt()
                            // 如果非自由高度
                            if (mSetPicWay != RectType.TYPE_CUSTOM) {
                                //通过重新设定符合初始化时裁剪框的比例的高，来保持比例
                                mCutRect!!.top = (mCutRect!!.bottom - mCutRect!!.width() * hTowRatioBeforeChange).toInt()
                            }
                        } else if (rightBottom.contains(event.x.toInt(), event.y.toInt()) || mCutRectRightBottomIsDragging) {
                            mCutRect!!.right += (event.getX(0) - mPrevCurrentCenter!!.x).toInt()
                            mCutRect!!.bottom += (event.getY(0) - mPrevCurrentCenter!!.y).toInt()
                            // 如果非自由高度
                            if (mSetPicWay != RectType.TYPE_CUSTOM) {
                                //通过重新设定符合初始化时裁剪框的比例的高，来保持比例
                                mCutRect!!.top = (mCutRect!!.bottom - mCutRect!!.width() * hTowRatioBeforeChange).toInt()
                            }
                        } else {
                            mCutRect!!.left += (event.getX(0) - mPrevCurrentCenter!!.x).toInt()
                            mCutRect!!.top += (event.getY(0) - mPrevCurrentCenter!!.y).toInt()
                            mCutRect!!.right += (event.getX(0) - mPrevCurrentCenter!!.x).toInt()
                            mCutRect!!.bottom += (event.getY(0) - mPrevCurrentCenter!!.y).toInt()
                        }
                        // 如果非自由高度
//                        if (mSetPicWay != RectType.TYPE_CUSTOM) {
                        //如果宽或者高已经到最小面积或最大面积，将修改无效化
                        mCutRect?.let { mCutRectN ->
                            mCutRectInitedClone?.let { mCutRectInitedCloneN ->
                                if ((mCutRectN.width() > mCutRectInitedCloneN.width() && mCutRectN.width() > mCutRectBeforeChange.width())
                                    || (mCutRectN.width() < smallestEdgeSize && mCutRectN.width() < mCutRectBeforeChange.width())
                                    || (mCutRectN.height() > mCutRectInitedCloneN.height() && mCutRectN.height() > mCutRectBeforeChange.height())
                                    || (mCutRectN.height() < smallestEdgeSize && mCutRectN.height() < mCutRectBeforeChange.height())
                                ) {
                                    mCutRect = Rect(mCutRectBeforeChange)
                                }
                            }
                        }
//                        }
                        //不允许把框推出画面之外:
                        if (mMatrix != null && mBmp != null && !mBmp!!.isRecycled) {
                            val bmpW = mBmp!!.width
                            val bmpH = mBmp!!.height
                            val matrix = FloatArray(9)
                            mMatrix!!.getValues(matrix)
                            val currentX = matrix[2].toInt()
                            val currentY = matrix[5].toInt()
                            val scale = matrix[0]
                            mCutRect?.let { mCutRectN ->
                                if (mCutRectN.left < currentX
                                    || mCutRectN.top < currentY
                                    || mCutRectN.right > currentX + bmpW * scale
                                    || mCutRectN.bottom > currentY + bmpH * scale
                                ) {
                                    mCutRect = mCutRectBeforeChange
                                }
                            }
                        }
                        //不允许把框推出屏幕之外:
                        mCutRect?.let { mCutRectN ->
                            cutFrameRect?.let { cutFrameRectN ->
                                if (mCutRectN.left < cutFrameRectN.left
                                    || mCutRectN.top < cutFrameRectN.top
                                    || mCutRectN.right > cutFrameRectN.right
                                    || mCutRectN.bottom > cutFrameRectN.bottom
                                ) {
                                    mCutRect = mCutRectBeforeChange
                                }
                            }
                        }
                        invalidate()
                    }
                    //如果没有选中控件4个角度则直接拖动图片
                    if (mCanMoveAndScale) {
                        translate(event.getX(0) - mPrevCurrentCenter!!.x, event.getY(0) - mPrevCurrentCenter!!.y)
                    }
                    mPrevCurrentCenter!![event.getX(0)] = event.getY(0)
                }
            }

            MotionEvent.ACTION_UP -> {
                //抬起，清理干净数据
                mAvergeX = 0f
                mAvergeY = 0f
                mTouchDistanceQueue.clear()
                // 抬手之后按照缩放rect缩放大小
                if (mCanChangeRect) {
                    /* 如果非自由高度 */
                    if (mSetPicWay != RectType.TYPE_CUSTOM) {
                        val scalePx = mCutRect!!.centerX()
                        val scalePy = mCutRect!!.centerY()
                        val scale = mCutRectInitedClone!!.width().toFloat() / mCutRect!!.width()
                        scale(scale, scalePx.toFloat(), scalePy.toFloat())
                        translate((scalePx - mCutRect!!.centerX()) * scale, (scalePy - mCutRect!!.centerY()) * scale)
                        mCutRect = Rect(mCutRectInitedClone)
                    }
                    invalidate()
                }
            }
        }
        return true
    }

    @SuppressLint("DrawAllocation")
    override fun onDraw(canvas: Canvas) {
        if (mCutRect != null) {
            if (mBmp != null && !mBmp!!.isRecycled) {
                val p = Paint()
                p.alpha = 128
                canvas.drawBitmap(mBmp!!, mMatrix!!, p)
                p.alpha = 255
                canvas.save()
                canvas.clipRect(mCutRect!!) //只选择框内进行不透明渲染
                canvas.drawBitmap(mBmp!!, mMatrix!!, p)
                canvas.restore() //还原绘制区域
            }
            val p = Paint()
            p.style = Paint.Style.STROKE
            p.strokeWidth = 3f
            p.color = Color.WHITE
            canvas.drawRect(mCutRect!!, p)
            p.strokeWidth = 18f
            p.strokeCap = Paint.Cap.SQUARE
            val cornerLength = if (mCutRect!!.width() > mCutRect!!.height()) mCutRect!!.width() * 0.05f else mCutRect!!.height() * 0.05f
            //左上角
            canvas.drawLine(mCutRect!!.left.toFloat(), mCutRect!!.top.toFloat(), mCutRect!!.left + cornerLength, mCutRect!!.top.toFloat(), p)
            canvas.drawLine(mCutRect!!.left.toFloat(), mCutRect!!.top.toFloat(), mCutRect!!.left.toFloat(), mCutRect!!.top + cornerLength, p)
            //左下角
            canvas.drawLine(mCutRect!!.left.toFloat(), mCutRect!!.bottom.toFloat(), mCutRect!!.left + cornerLength, mCutRect!!.bottom.toFloat(), p)
            canvas.drawLine(mCutRect!!.left.toFloat(), mCutRect!!.bottom.toFloat(), mCutRect!!.left.toFloat(), mCutRect!!.bottom - cornerLength, p)
            //右上角
            canvas.drawLine(mCutRect!!.right.toFloat(), mCutRect!!.top.toFloat(), mCutRect!!.right - cornerLength, mCutRect!!.top.toFloat(), p)
            canvas.drawLine(mCutRect!!.right.toFloat(), mCutRect!!.top.toFloat(), mCutRect!!.right.toFloat(), mCutRect!!.top + cornerLength, p)
            //右下角
            canvas.drawLine(mCutRect!!.right.toFloat(), mCutRect!!.bottom.toFloat(), mCutRect!!.right - cornerLength, mCutRect!!.bottom.toFloat(), p)
            canvas.drawLine(mCutRect!!.right.toFloat(), mCutRect!!.bottom.toFloat(), mCutRect!!.right.toFloat(), mCutRect!!.bottom - cornerLength, p)
            //如果正在拉伸移动裁剪框，则显示九宫格：
            if (!mCanMoveAndScale) {
                val nineRectPaint = Paint(p)
                nineRectPaint.alpha = 204
                nineRectPaint.strokeWidth = 3f
                canvas.drawLine(
                    mCutRect!!.left.toFloat(),
                    mCutRect!!.top.toFloat() + mCutRect!!.height() * 1 / 3,
                    mCutRect!!.left.toFloat() + mCutRect!!.width(),
                    mCutRect!!.top.toFloat() + mCutRect!!.height() * 1 / 3,
                    nineRectPaint
                )
                canvas.drawLine(
                    mCutRect!!.left.toFloat(),
                    mCutRect!!.top.toFloat() + mCutRect!!.height() * 2 / 3,
                    mCutRect!!.left.toFloat() + mCutRect!!.width(),
                    mCutRect!!.top.toFloat() + mCutRect!!.height() * 2 / 3,
                    nineRectPaint
                )
                canvas.drawLine(
                    mCutRect!!.left.toFloat() + mCutRect!!.width() * 1 / 3,
                    mCutRect!!.top.toFloat(),
                    mCutRect!!.left.toFloat() + mCutRect!!.width() * 1 / 3,
                    mCutRect!!.top.toFloat() + mCutRect!!.height(),
                    nineRectPaint
                )
                canvas.drawLine(
                    mCutRect!!.left.toFloat() + mCutRect!!.width() * 2 / 3,
                    mCutRect!!.top.toFloat(),
                    mCutRect!!.left.toFloat() + mCutRect!!.width() * 2 / 3,
                    mCutRect!!.top.toFloat() + mCutRect!!.height(),
                    nineRectPaint
                )
            }

            if (mIsShowTip) {
                //绘制提示语:
                val tipsStr = String.format("已截取分辨率:%d * %d", (mCutRect!!.width() / mTotalScale).toInt(), (mCutRect!!.height() / mTotalScale).toInt())
                var tipsStr2 = "建议尺寸≥600*800"
                if (mCutRect!!.width() == mCutRect!!.height()) {
                    tipsStr2 = "建议尺寸≥600*600"
                }
                val tipsPaint = Paint()
                tipsPaint.textSize = convertDpToPixel(12f, context)
                tipsPaint.color = Color.WHITE
                tipsPaint.style = Paint.Style.FILL_AND_STROKE
                tipsPaint.strokeWidth = 1f
                var textLen = tipsPaint.measureText(tipsStr)
                canvas.drawText(tipsStr, (mWidth - textLen) / 2, mCutRect!!.bottom + tipsPaint.measureText("1") * 2, tipsPaint)
                tipsPaint.color = -0x333334
                textLen = tipsPaint.measureText(tipsStr2)
                canvas.drawText(tipsStr2, (mWidth - textLen) / 2, mCutRect!!.bottom + tipsPaint.measureText("1") * 6, tipsPaint)
                if (mDebug) {
                    p.color = Color.RED
                    val matrix = FloatArray(9)
                    mMatrix!!.getValues(matrix)
                    canvas.drawRect(Rect(matrix[2].toInt(), matrix[5].toInt(), (matrix[2] + mBmp!!.width * mTotalScale).toInt(), (matrix[5] + mBmp!!.height * mTotalScale).toInt()), p)
                }
            }
        }
    }

    @SuppressLint("DrawAllocation")
    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec)
        val w = getMySize(widthMeasureSpec)
        val h = getMySize(heightMeasureSpec)
        if (w != mWidth || h != mHeight) { //已经onMeasuer过一次，除非界面大小改动否则不重新初始化view
            mWidth = getMySize(widthMeasureSpec)
            mHeight = getMySize(heightMeasureSpec)
            countRect()
            resetView()
            if (cutFrameRect == null) {
                cutFrameRect = Rect(0, 0, mWidth, mHeight)
            }
        }
    }

    private fun countRect() {
        when (mSetPicWay) {
            RectType.TYPE_3_4 -> {
                //根据图片选择裁剪框大小
                val wRatio = 0.9f
                var cutW = (mWidth * wRatio).toInt()
                var cutH = (mWidth * wRatio * 4 / 3).toInt() //默认H:W = 4:3
                if (mBmp != null && !mBmp!!.isRecycled) {
//                        float bmpRatio = mBmp.getWidth() >= mBmp.getHeight() ? (float) mBmp.getWidth() / mBmp.getHeight() : (float) mBmp.getHeight() / mBmp.getWidth();
                    val bmpRatio = mBmp!!.width.toFloat() / mBmp!!.height
                    if (bmpRatio > 1.3f) { //如果图片比较长，使用正方形选择框
                        if (cutW >= cutH) {
                            cutW = cutH
                        } else {
                            cutH = cutW
                        }
                    } //否则用长条形选择框
                }
                mCutRect = Rect((mWidth - cutW) / 2, (mHeight - cutH) / 2, (mWidth - cutW) / 2 + cutW, (mHeight - cutH) / 2 + cutH)
                if (mCanChangeRect) {
                    mCutRectInitedClone = Rect(mCutRect)
                }
            }

            RectType.TYPE_INPUT_WH -> {
                mCutRect = Rect((mWidth - mCutW) / 2, (mHeight - mCutH) / 2, (mWidth - mCutW) / 2 + mCutW, (mHeight - mCutH) / 2 + mCutH)
                if (mCanChangeRect) {
                    mCutRectInitedClone = Rect(mCutRect)
                }
            }

            RectType.TYPE_1_1 -> {
                val wRatio = 0.9f
                val cutW = (mWidth * wRatio).toInt()
                val cutH: Int = cutW
                mCutRect = Rect((mWidth - cutW) / 2, (mHeight - cutH) / 2, (mWidth - cutW) / 2 + cutW, (mHeight - cutH) / 2 + cutH)
                if (mCanChangeRect) {
                    mCutRectInitedClone = Rect(mCutRect)
                }
            }

            RectType.TYPE_INPUT_RECT -> {

            }

            RectType.TYPE_CUSTOM -> {
                val wRatio = (mWidth.toFloat() - initPicScalePX - 8.px()) / mWidth.toFloat()
                val cutW = (mWidth * wRatio).toInt()
                val cutH = if ((mBmp?.width ?: 0) > (mBmp?.height ?: 0)) {
                    val scale = (mBmp?.width ?: 1).toFloat() / (mBmp?.height ?: 1).toFloat()
                    ((1f - (scale - 1f)) * cutW).toInt()
                } else {
                    (mHeight * wRatio).toInt()
                }
                mCutRect = Rect((mWidth - cutW) / 2, (mHeight - cutH) / 2, (mWidth - cutW) / 2 + cutW, (mHeight - cutH) / 2 + cutH)
                val cutCloneW = (mWidth * wRatio).toInt()
                val cutCloneH = (mHeight * wRatio).toInt()
                mCutRectInitedClone = Rect((mWidth - cutCloneW) / 2, (mHeight - cutCloneH) / 2, (mWidth - cutCloneW) / 2 + cutCloneW, (mHeight - cutCloneH) / 2 + cutCloneH)
            }
        }
    }

    enum class RectType(val type: Int, val describe: String) {
        TYPE_3_4(0, "宽高-3：4"),
        TYPE_INPUT_WH(1, "宽高-外部传入宽高"),
        TYPE_INPUT_RECT(2, "宽高-外部传入rect"),
        TYPE_1_1(3, "宽高-1：1"),
        TYPE_CUSTOM(4, "宽高-随意拖动"),
    }
}
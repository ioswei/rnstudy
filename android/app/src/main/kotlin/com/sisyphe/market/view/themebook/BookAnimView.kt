package com.sisyphe.market.view.themebook

import android.content.Context
import android.util.AttributeSet

import android.view.LayoutInflater
import android.view.View
import android.view.animation.Animation
import android.widget.FrameLayout
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.gaea.pojo.topic.TopicAnimEntity
import com.sisyphe.mobile.databinding.LibMarketActivityThemeBookSearchAnimBookAnimViewBinding
import com.sisyphe.market.view.themebook.anim.AnimConfig
import com.sisyphe.market.view.themebook.anim.AnimatorUtil
import com.sisyphe.market.view.themebook.anim.ShowCloseAnim
import com.sisyphe.market.view.themebook.anim.ThemeBookAnim
import com.sisyphe.market.view.themebook.enity.PointLeo
import com.sisyphe.market.view.themebook.utils.ClickUtil
import com.sisyphe.market.view.themebook.utils.DataUtil
import com.sisyphe.market.view.themebook.utils.HeadViewSize
import com.sisyphe.market.view.themebook.utils.PositionUtil
import com.sisyphe.market.view.themebook.utils.ViewOverlappingUtil
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.roundPx
import com.troy.Trojan


/**
 * 主题找书核心类
 */
class BookAnimView @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null) : FrameLayout(context, attrs) {

    private val trojan by lazy { Trojan.getFactory(this::class.java) }

    /**
     * 数据集合
     */
    private var mSourceList: List<TopicAnimEntity> = ArrayList()

    /**
     * 绘制item集合
     */
    private var mBookHeadView: BookHeadView

    /**
     * 所有线对象
     * 绘制线的逻辑就是 父类的位置+当前的位置
     * id的标识也是传入的父类id 因为线的开始位置是父类连接到子类
     * 反向回收动画绘制线的时候也是相同的逻辑，父类到子类，只是动画是由开始位置
     * 变为结束位置
     */
    private val mLinePoints: ArrayList<PointLeo> = ArrayList()

    /**
     * 单个item的重叠判断
     */
    private val mOverlapRectList: ArrayList<TopicAnimEntity.RectPoint> = ArrayList()

    /**
     * 单个组合重叠判断
     */
    private val mOverlapGroupRectList: ArrayList<TopicAnimEntity.RectPoint> = ArrayList()

    /**
     * 圆圈最大支持的item数量
     */
    private val mMaxCircleItemSize = 8

    /***
     * 默认展开的距离
     */
    private val mDiameter = 550.roundPx()

    private lateinit var mViewStateChange: ViewStateChange
    private var mViewWidth = 0
    private var mViewHeight = 0
    private var mCenterX = 0
    private var mCenterY = 0
    private var mLastCenterX = 0
    private var mLastCenterY = 0
    private var mBaseTranX = 0
    private var mBaseTranY = 0
    private var binding: LibMarketActivityThemeBookSearchAnimBookAnimViewBinding
    private lateinit var mRandomCallback: BookHeadView.RandomStateListener

    /**
     * 6个主题动画初始角度
     * 顺时针 270 和 90 表示正上方和正下方
     */
    private val mViewAngleList: Array<Int> = arrayOf(310, 270, 230, 130, 90, 50)

    init {
        binding = LibMarketActivityThemeBookSearchAnimBookAnimViewBinding.inflate(
            LayoutInflater.from(context), this, true
        )

        mBookHeadView = BookHeadView(
            context,
            binding.layoutPoints,
            object : BookHeadView.BookHeadViewClickCallback {
                override fun onClick(bean: TopicAnimEntity, view: View?) {
                    onViewClick(bean, view)
                }
            })
    }

    fun setSourceList(sourceList: MutableList<TopicAnimEntity>, callback: ViewStateChange) {
        this.mSourceList = sourceList
        this.mViewStateChange = callback
        DataUtil.getInstance().setOpenState(mSourceList)
        setCenterView()
    }

    fun setTranBase(baseTranX: Int, baseTranY: Int) {
        mBaseTranX = baseTranX
        mBaseTranY = baseTranY
    }

    fun setViewSize(width: Int, height: Int) {
        mViewWidth = width
        mViewHeight = height
        mCenterX = (mViewWidth / 2f).toInt()
        mCenterY = (mViewHeight / 2f).toInt()
        mLastCenterX = mCenterX
        mLastCenterY = mCenterY
        ClickUtil.getInstance().mHasShowRandom = false
    }


    private fun setCenterView() {
        mLinePoints.clear()
        mOverlapRectList.clear()
        ViewOverlappingUtil.getInstance().mGroupRectList.clear()
        binding.layoutPoints.removeAllViews()
        drawCenterView()
    }


    /**
     * 所有view的点击事件
     */
    private fun onViewClick(bean: TopicAnimEntity, view: View?) {
        ClickUtil.getInstance().disabledClickRandom()
        //最后一级 跳转到主题找书页面
        if (bean.children.size <= 0) {
            ARouter.getInstance().build(Router.ActivityScope.ThemeSearchBookThemeListActivity)
                .withString(CommonConstant.BundleKey.CATEGORY_CODE, bean.categoryCode)
                .withParcelable(CommonConstant.BundleKey.THEME_BOOK_ONE_ROUND_DATA, DataUtil.getInstance().allData[bean.parentId])
                .navigation()
            return
        }
        mRandomCallback.clickAnimStart()

        //开启背景变化点击效果
        clickBgSpreadAnim(bean)

        //回收动画
        if (bean.isOpen) {
            showCloseAnim(bean, view)
            return
        }

        //显示点击动画效果
        val clickAnim = ThemeBookAnim.getClickAnimationBackAnim(object : ThemeBookAnim.CloseAnimListener {
            override fun callback(isEnd: Boolean) {
                //计算下一点位置
                prepareDrawNextCenterView(bean)
            }
        })
        view?.startAnimation(clickAnim)
    }


    /**
     * 回收动画相关逻辑
     */
    private fun showCloseAnim(bean: TopicAnimEntity, view: View?) {
        view?.bringToFront()
        //复制出来的item需要提示父类也要关闭状态
        if (bean.categoryCode.contains("_copy")) {
            DataUtil.getInstance().modifyStateValue(bean.parentId)
        }
        bean.isOpen = false
        closeTreeMap(bean)
    }


    /***
     * 点击的扩散效果
     * 仅一级或者一级复制出来的的item由点击效果
     */
    private fun clickBgSpreadAnim(bean: TopicAnimEntity) {
        if (bean.realLeve != 1 && bean.realLeve != 2) {
            return
        }

        binding.bgColorAnim.startDrawAnimBg(
            bean, object : BgColorAnim.DrawAnimBgCallback {
                override fun done() {
                    //背景替换完成，需要遍历所有的打开后的按钮，设置对应背景色
//                    mBookHeadView.changeAllOpenBg()
                }

                override fun start(color: Int) {
                    mViewStateChange.backgroundColorChange(color)
                }
            }
        )
    }


    /**
     * 绘制整个中心点
     */
    private fun drawCenterView() {
        val headCenterViewSize: Int = HeadViewSize.getInstance().getCenterViewSize()
        drawCenterItemView()
        mBookHeadView.showCenterView(
            mCenterX - headCenterViewSize / 2,
            mCenterY - headCenterViewSize / 2,
            null
        )
    }

    /**
     * 绘制中心点的子view
     * 首页子中心
     */
    private fun drawCenterItemView() {
        //距离直径
        val diameter = (HeadViewSize.getInstance().getBigViewSize() * 1.7f).toInt()
        val itemSizeList = mSourceList.size

        //外层数量
        for (i in 0 until itemSizeList) {
            val itemBean = mSourceList[i]
            itemBean.realLeve = 1
            itemBean.parentId = "parent"
            val viewSize = HeadViewSize.getInstance().getCenterBigViewSize()

            //适配ios方向，方向变为左上角开始
            val currentAngle = mViewAngleList[i]
            val needDiameter = diameter + 15.roundPx()
            //绘制得出X ,Y 的位置
            val positionUtil = PositionUtil()
            val itemPosition: PositionUtil.ItemPosition =
                positionUtil.getPositionSize(mLastCenterX, mLastCenterY, needDiameter, currentAngle)
            val centerX: Int = itemPosition.x
            val centerY: Int = itemPosition.y

            //当前点的所在区域则是
            val startX: Int = centerX - viewSize / 2
            val startY: Int = centerY - viewSize / 2
            val leoPoint = TopicAnimEntity.RectPoint(startX, startY, startX + viewSize, startY + viewSize, itemBean.categoryCode)
            mLinePoints.add(PointLeo(mLastCenterX, mLastCenterY, centerX, centerY, itemBean.parentId, itemBean.categoryCode))
            binding.lineImageView.setLines(mLinePoints)

            // 把当前的中心点坐标，当前点的所在区域存储起来。以便放置不覆盖判断
            itemBean.x_center = centerX
            itemBean.y_center = centerY
            itemBean.last_x_center = mLastCenterX
            itemBean.last_y_center = mLastCenterY
            itemBean.rectPoint = leoPoint
            mBookHeadView.showFirstCenterItemView(
                startX,
                startY,
                itemBean,
                object : BookHeadView.DrawViewStateCallback {
                    override fun done(view: View?) {
                        drawAnim(view!!, itemBean, null, true)
                    }
                })
            mOverlapRectList.add(leoPoint)
            if (i == itemSizeList - 1) {
                trojan.debug("计算第一圈整体位置")
                ViewOverlappingUtil.getInstance().plantGroupRectSize(mOverlapRectList, mSourceList[i].parentId)
            }
        }
    }


    /**
     * 这里是展开下一个位置点，中心点
     * 通过当前的位置点
     * 计算出应该展示的位置
     * 距离初始位置是写死的
     */
    private fun prepareDrawNextCenterView(bean: TopicAnimEntity) {
        trojan.debug("prepareDrawNextCenterView")
        ViewOverlappingUtil.getInstance().setNextViewCenterCallback(object : ViewOverlappingUtil.NextViewCenterCallback {
            override fun nextItemPositionCallback(x: Int, y: Int) {
                bean.isOpen = true
                drawNextCenterView(x, y, bean)
            }
        }, bean, context, mDiameter, 0)
    }


    /**
     * 绘制复制出来的子中心
     */

    private fun drawNextCenterView(nextItemX: Int, nextItemY: Int, bean: TopicAnimEntity) {
        //复制出来的item
        val nextBean = TopicAnimEntity()
        val centerX = bean.x_center
        val centerY = bean.y_center
        nextBean.last_x_center = centerX
        nextBean.last_y_center = centerY
        nextBean.x_center = nextItemX
        nextBean.realLeve = bean.realLeve + 1
        //只有第一层外圈的copy item会为空，及从5个item 开始，有firstParentCategoryCode字段,通过这个字段能够得到当前的簇
        nextBean.firstParentCategoryCode = if (bean.firstParentCategoryCode == "") {
            bean.categoryCode
        } else {
            bean.firstParentCategoryCode
        }
        nextBean.bgColorIndex = bean.bgColorIndex
        nextBean.y_center = nextItemY
        nextBean.isCopyItem = true
        nextBean.isCenterView = true
        nextBean.bgColorIndex = bean.bgColorIndex
        nextBean.parentCategoryCode = bean.parentCategoryCode
        nextBean.categoryName = bean.categoryName
        nextBean.children = bean.children
        nextBean.amount = bean.amount
        nextBean.nowChooseBg = bean.nowChooseBg
        nextBean.topicType = bean.topicType

        //这个id 和 复制的原id 相同，所以加上_copy 加以区分
        nextBean.categoryCode = bean.categoryCode + "_copy"
        nextBean.parentId = bean.categoryCode
        nextBean.isOpen = true
        mLinePoints.add(
            PointLeo(
                centerX,
                centerY,
                nextItemX,
                nextItemY,
                nextBean.parentId,
                nextBean.categoryCode
            )
        )

        bean.hasCopyItem = true
        bean.copy_x_center = nextItemX
        bean.copy_y_center = nextItemY
        bean.copy_last_x_center = centerX
        bean.copy_last_y_center = centerY
        DataUtil.getInstance().addDataToAllData(nextBean)
        binding.lineImageView.setLines(mLinePoints)
        val headCenterViewSize = HeadViewSize.getInstance().getCenterBigViewSize()
        val animTransferX = nextItemX - headCenterViewSize / 2
        val animTransferY = nextItemY - headCenterViewSize / 2

        //当前点的所在区域则是
        val leoPoint: TopicAnimEntity.RectPoint?
        val startX: Int = nextItemX - headCenterViewSize / 2 //减去自身控件的长度
        val startY: Int = nextItemY - headCenterViewSize / 2 //减去自身控件的长度
        leoPoint = TopicAnimEntity.RectPoint(startX, startY, startX + headCenterViewSize, startY + headCenterViewSize, nextBean.categoryCode)
        mOverlapRectList.add(leoPoint)

        //显示常规ui
        mBookHeadView.showCopyCenterView(
            animTransferX,
            animTransferY,
            nextBean,
            object : BookHeadView.DrawViewStateCallback {
                override fun done(view: View?) {
                    view?.setLayerType(View.LAYER_TYPE_HARDWARE, null)
                    scrollScreenToPosition(nextBean.x_center, nextBean.y_center, bean.x_center, bean.y_center)
                    drawAnim(view!!, nextBean, object : AnimationListenerCallback {
                        override fun animDone() {
                            view.setLayerType(View.LAYER_TYPE_NONE, null)
                            drawNextCenterItemView(nextBean, bean.children)
                        }
                    })
                }
            })
    }


    /**
     * 屏幕跟随滑动
     */
    private fun scrollScreenToPosition(nextX: Int, nextY: Int, startX: Int, startY: Int) {
        mViewStateChange.scrollPosition(nextX, nextY, startX, startY)
    }


    /**
     * 绘制子中心点的扩展item
     */
    private fun drawNextCenterItemView(
        lastAtmanRelation: TopicAnimEntity,
        itemSizeList: MutableList<TopicAnimEntity>
    ) {
        mOverlapGroupRectList.clear()
        //距离直径
        val diameter = (HeadViewSize.getInstance().getBigViewSize() * 1.5f).toInt()
        val itemSize = itemSizeList.size


        //外层数量
        for (i in 0 until itemSize) {
            val itemBean = itemSizeList[i]
            val viewSize = HeadViewSize.getInstance().getBigViewSize()
            itemBean.last_x_center = lastAtmanRelation.x_center
            itemBean.firstParentCategoryCode = lastAtmanRelation.firstParentCategoryCode
            itemBean.last_y_center = lastAtmanRelation.y_center
            itemBean.parentId = lastAtmanRelation.categoryCode
            itemBean.bgColorIndex = lastAtmanRelation.bgColorIndex
            itemBean.realLeve = lastAtmanRelation.realLeve + 1
            val averageAngle: Double = if (itemSize > mMaxCircleItemSize) {
                360 / mMaxCircleItemSize.toDouble()
            } else {
                360 / itemSize.toDouble()
            }
            //相隔的角度就是
            var currentAngle = averageAngle * (i + 1)
            currentAngle += (0..5).random()

            //绘制得出X ,Y 的位置
            val positionUtil = PositionUtil()
            val itemPosition: PositionUtil.ItemPosition = positionUtil.getPositionSize(
                lastAtmanRelation.x_center,
                lastAtmanRelation.y_center,
                diameter,
                currentAngle.toInt()
            )

            var itemPositionX: Int = itemPosition.x
            var itemPositionY: Int = itemPosition.y
            itemPositionX += (0..5).random()
            itemPositionY += (0..5).random()

            //当前点的所在区域则是
            var leoPoint: TopicAnimEntity.RectPoint?
            val startX: Int = itemPositionX - viewSize / 2 //减去自身控件的长度
            val startY: Int = itemPositionY - viewSize / 2 //减去自身控件的长度
            leoPoint = TopicAnimEntity.RectPoint(startX, startY, startX + viewSize, startY + viewSize, itemBean.categoryCode)
            if (ViewOverlappingUtil.getInstance().checkIsOverlapping(leoPoint, mOverlapRectList)) {
                //检查是否有重叠，true为有重叠。要增加半径的长度
                repetitionAdd(
                    lastAtmanRelation.x_center,
                    lastAtmanRelation.y_center,
                    diameter,
                    currentAngle,
                    itemBean
                )
            } else {
                addView(
                    lastAtmanRelation.x_center,
                    lastAtmanRelation.y_center,
                    itemPositionX,
                    itemPositionY,
                    startX,
                    startY,
                    itemBean
                )
                mOverlapGroupRectList.add(leoPoint)
                mOverlapRectList.add(leoPoint)
            }

            if (i == itemSize - 1) {
                mRandomCallback.clickAnimEnd()
                ViewOverlappingUtil.getInstance().plantGroupRectSize(mOverlapGroupRectList, itemSizeList[0].parentId)
            }
        }
    }


    /**
     * 增加位置后重复计算
     * 长度每次增加14dp
     * 角度只增加5度
     * 缺少预计大小
     */
    private fun repetitionAdd(x_center: Int, y_center: Int, diameter: Int, angle: Double, itemBean: TopicAnimEntity) {
        val circleAdd: Int = diameter + 14.roundPx()
        val currentAngle = angle + (0..10).random()
        val positionUtil = PositionUtil()
        val itemPosition: PositionUtil.ItemPosition = positionUtil.getPositionSize(x_center, y_center, diameter, currentAngle.toInt())
        val itemPositionX: Int = itemPosition.x
        val itemPositionY: Int = itemPosition.y

        //当前点的所在区域则是
        val viewSize = HeadViewSize.getInstance().getBigViewSize()
        val startX = itemPositionX - viewSize / 2
        val startY = itemPositionY - viewSize / 2
        val leoPoint =
            TopicAnimEntity.RectPoint(startX, startY, startX + viewSize, startY + viewSize, itemBean.categoryCode)
        if (ViewOverlappingUtil.getInstance().checkIsOverlapping(leoPoint, mOverlapRectList)) {
            //检查是否有重叠，true为有重叠。要增加半径的长度
            repetitionAdd(x_center, y_center, circleAdd, currentAngle, itemBean)
        } else {
            //false 没有重叠，则直接添加
            addView(x_center, y_center, itemPositionX, itemPositionY, startX, startY, itemBean)
            mOverlapRectList.add(leoPoint)
            mOverlapGroupRectList.add(leoPoint)
            mLinePoints.add(
                PointLeo(
                    x_center,
                    y_center,
                    itemPositionX,
                    itemPositionY,
                    itemBean.parentId
                )
            )
        }
    }


    /**
     * 正式开始绘制的view
     * 通过方法 showCenterItemView 添加到屏幕上
     * 绘制完成后立即开启动画
     * 主要绘制非主中心外的item 数据
     */
    private fun addView(
        x_center: Int,
        y_center: Int,
        X: Int,
        Y: Int,
        startX: Int,
        startY: Int,
        itemBean: TopicAnimEntity
    ) {
        mLinePoints.add(PointLeo(x_center, y_center, X, Y, itemBean.parentId))
        // 把当前的中心点坐标  和当前点的所在区域存储起来。以便放置不覆盖判断
        itemBean.x_center = (X)
        itemBean.y_center = (Y)
        val rectPoint = TopicAnimEntity.RectPoint(
            startX - 16.roundPx(), startY - 16.roundPx(),
            startX + 16.roundPx(), startY + 16.roundPx(), itemBean.categoryCode
        )
        itemBean.rectPoint = rectPoint


        //最后一层显示书籍信息
        if (itemBean.children.size == 0) {
            mBookHeadView.showLastItemView(
                startX,
                startY,
                itemBean,
                object : BookHeadView.DrawViewStateCallback {
                    override fun done(view: View?) {
                        drawAnim(view!!, itemBean, null)
                    }
                })
            return
        }

        mBookHeadView.showBesidesFirstCenterItemView(
            startX,
            startY,
            itemBean,
            object : BookHeadView.DrawViewStateCallback {
                override fun done(view: View?) {
                    drawAnim(view!!, itemBean, null)
                }
            })
    }


    /**
     * 动画绘制
     * isCenter 是否是中心点动画，
     * 如果是的话屏幕需要跟随屏幕进行滑动
     */
    private fun drawAnim(
        view: View,
        itemBean: TopicAnimEntity,
        callback: AnimationListenerCallback?,
        fromCenter: Boolean = false,
    ) {

        //view 动画
        val animation = if (fromCenter) {
            //默认中心展开的动画
            ThemeBookAnim.getCenterAnimation(itemBean)
        } else {
            if (itemBean.isCopyItem) {
                //复制按钮移动打开动画
                ThemeBookAnim.getCopyTranslateAnimationOpenAnim(itemBean, AnimConfig.COPY_ITEM_SPEED)
            } else {
                //整个动画铺开动画
                ThemeBookAnim.getSpreadTranslateAnimationAnim(itemBean, AnimConfig.SPREAD_VIEW_SPEED)
            }
        }

        animation.setAnimationListener(object : Animation.AnimationListener {
            override fun onAnimationStart(animation: Animation) {}
            override fun onAnimationEnd(animation: Animation) {
                callback?.animDone()
            }

            override fun onAnimationRepeat(animation: Animation) {}
        })

        view.startAnimation(animation)

        //线动画
        val duration: Long = if (fromCenter) {
            AnimConfig.CENTER_SPREAD_VIEW_SPEED
        } else {
            if (itemBean.isCopyItem) {
                AnimConfig.COPY_ITEM_SPEED
            } else {
                AnimConfig.SPREAD_VIEW_SPEED
            }
        }

        //复制线view动画
        val valueAnimator = AnimatorUtil()
        if (itemBean.isCopyItem) {
            valueAnimator.startCopyLineViewValueAnimator(object : AnimatorUtil.AnimCallback {
                override fun animValue(value: Float, parentId: String) {
                    binding.lineImageView.setAnimValue(value, itemBean.parentId)
                }
            }, itemBean.parentId, duration)
            return
        }

        //中心view动画
        if (fromCenter) {
            valueAnimator.startValueAnimator(object : AnimatorUtil.AnimCallback {
                override fun animValue(value: Float, parentId: String) {
                    binding.lineImageView.setAnimValue(value, itemBean.parentId)
                }
            }, itemBean.parentId, duration)
            return
        }

        //普通的线展开动画
        valueAnimator.startSpreadLineViewValueAnimator(object : AnimatorUtil.AnimCallback {
            override fun animValue(value: Float, parentId: String) {
                binding.lineImageView.setAnimValue(value, itemBean.parentId)
            }
        }, itemBean.parentId, duration)

    }


    /***
     * 关闭树状图
     */
    private fun closeTreeMap(bean: TopicAnimEntity) {
        //1 计算便利当前已经展开的全部item
        if (bean.children.size <= 0) {
            mRandomCallback.clickAnimEnd()
            return
        }
        mBookHeadView.closeItemView(
            bean,
            binding.lineImageView,
            mOverlapRectList,
            ViewOverlappingUtil.getInstance().mGroupRectList,
            mViewStateChange,
            object :
                ShowCloseAnim.CloseAnimListener {
                override fun isDone() {
                    mRandomCallback.clickAnimEnd()
                }
            })
    }


    /**
     * 模拟用户点击
     * 需要走到最后一层
     */
    fun simulateClick() {
        mBookHeadView.simulateClick()
    }

    /**
     * 随便看看状态回调
     */
    fun setSimulateClickListener(randomCallback: BookHeadView.RandomStateListener) {
        mRandomCallback = randomCallback
        mBookHeadView.setSimulateClickListener(randomCallback)
    }

    interface ViewStateChange {

        fun scrollPosition(nextX: Int, nextY: Int, startX: Int, startY: Int)

        fun backgroundColorChange(color: Int)
    }

    interface AnimationListenerCallback {
        fun animDone()
    }


}
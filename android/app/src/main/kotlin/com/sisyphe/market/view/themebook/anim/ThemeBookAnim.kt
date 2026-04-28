package com.sisyphe.market.view.themebook.anim

import android.graphics.Point
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.animation.AccelerateInterpolator
import android.view.animation.Animation
import android.view.animation.AnimationSet
import android.view.animation.ScaleAnimation
import android.view.animation.TranslateAnimation
import com.sisyphe.gaea.pojo.topic.TopicAnimEntity


/**
 * 主题找书动画效果类
 */
object ThemeBookAnim {

    /**
     * 复制view动画打开动画
     * 平移和缩放
     * 对应 getCopyTranslateAnimationCloseAnim方法
     */
    fun getCopyTranslateAnimationOpenAnim(atmanRelation: TopicAnimEntity, animDuration: Long = 1000): AnimationSet {
        //移动动画
        val lastX: Int = atmanRelation.last_x_center
        val lastY: Int = atmanRelation.last_y_center
        val x: Int = atmanRelation.x_center
        val y: Int = atmanRelation.y_center
        val transferX: Float = if (lastX > x) {
            ((x - lastX) * -1).toFloat()
        } else {
            (lastX - x).toFloat()
        }
        val transferY: Float = if (lastY > y) {
            ((y - lastY) * -1).toFloat()
        } else {
            (lastY - y).toFloat()
        }
        val translateAnimation = TranslateAnimation(transferX, 0f, transferY, 0f)
        translateAnimation.duration = animDuration
        translateAnimation.interpolator = AccelerateInterpolator()
        //是否停留在最后一帧
        translateAnimation.fillAfter = true

//        //需求平移动画需要有渐变的效果
        val animatorSet = AnimationSet(false)
        if (atmanRelation.level != "1" && atmanRelation.level != "2" && atmanRelation.topicType != "3") {
            val fromScaleX = when (atmanRelation.topicType) {
                "2" -> {
                    0.91f
                }

                "1" -> {
                    0.75f
                }

                else -> {
                    1f
                }
            }

            //缩放动画
            val scaleAnimation = ScaleAnimation(fromScaleX, 1f, fromScaleX, 1f, Animation.RELATIVE_TO_SELF, 0.5f, Animation.RELATIVE_TO_SELF, 0.5f)
            scaleAnimation.duration = animDuration
            scaleAnimation.fillAfter = false
            animatorSet.addAnimation(scaleAnimation)
        }
        animatorSet.addAnimation(translateAnimation)
        return animatorSet
    }

    /**
     *  复制view动画回收动画
     *  平移和缩放
     *  对应getCopyTranslateAnimationOpenAnim方法
     */
    fun getCopyTranslateAnimationCloseAnim(startPoint: Point, endPoint: Point, topicAnimEntity: TopicAnimEntity, callback: CloseAnimListener, animDuration: Long = 1000): AnimationSet {
        val lastX: Int = endPoint.x
        val lastY: Int = endPoint.y
        val x: Int = startPoint.x
        val y: Int = startPoint.y
        val transferX: Float = if (lastX > x) {
            ((x - lastX) * -1).toFloat()
        } else {
            (lastX - x).toFloat()
        }
        val transferY: Float = if (lastY > y) {
            ((y - lastY) * -1).toFloat()
        } else {
            (lastY - y).toFloat()
        }
        val translateAnimation = TranslateAnimation(0f, transferX, 0f, transferY)
        translateAnimation.duration = animDuration
        translateAnimation.interpolator = AccelerateInterpolator()
        translateAnimation.fillAfter = true
        translateAnimation.setAnimationListener(object : Animation.AnimationListener {
            override fun onAnimationStart(animation: Animation?) {
            }

            override fun onAnimationEnd(animation: Animation?) {
                callback.callback(true)
            }

            override fun onAnimationRepeat(animation: Animation?) {
            }

        })
//        //需求平移动画需要有渐变的效果
        val animatorSet = AnimationSet(false)
        if (topicAnimEntity.level != "1" && topicAnimEntity.level != "2" && topicAnimEntity.topicType != "3") {
            val fromScaleX = when (topicAnimEntity.topicType) {
                "2" -> {
                    0.91f
                }

                "1" -> {
                    0.75f
                }

                else -> {
                    1f
                }
            }

            //缩放动画
            val scaleAnimation = ScaleAnimation(1f, fromScaleX, 1f, fromScaleX, Animation.RELATIVE_TO_SELF, 0.5f, Animation.RELATIVE_TO_SELF, 0.5f)
            scaleAnimation.duration = animDuration
            scaleAnimation.fillAfter = false
            animatorSet.addAnimation(scaleAnimation)
        }
        animatorSet.addAnimation(translateAnimation)
        return animatorSet

    }


    /**
     * 展开出来的动画
     * 去掉缩放动画
     *
     */
    fun getSpreadTranslateAnimationAnim(atmanRelation: TopicAnimEntity, animDuration: Long = 1000): TranslateAnimation {
        //移动动画
        val lastX: Int = atmanRelation.last_x_center
        val lastY: Int = atmanRelation.last_y_center
        val x: Int = atmanRelation.x_center
        val y: Int = atmanRelation.y_center
        val transferX: Float = if (lastX > x) {
            ((x - lastX) * -1).toFloat()
        } else {
            (lastX - x).toFloat()
        }
        val transferY: Float = if (lastY > y) {
            ((y - lastY) * -1).toFloat()
        } else {
            (lastY - y).toFloat()
        }

        val translateAnimation = TranslateAnimation(transferX, 0f, transferY, 0f)
        translateAnimation.duration = animDuration
        //是否停留在最后一帧
        translateAnimation.fillAfter = true
        return translateAnimation
    }


    /**
     * 第一圈动画
     * 缩小展开的动画
     */
    fun getCenterAnimation(atmanRelation: TopicAnimEntity, duration: Long = 1000): AnimationSet {
        //移动动画
        val lastX: Int = atmanRelation.last_x_center
        val lastY: Int = atmanRelation.last_y_center
        val x: Int = atmanRelation.x_center
        val y: Int = atmanRelation.y_center
        val transferX: Float = if (lastX > x) {
            ((x - lastX) * -1).toFloat()
        } else {
            (lastX - x).toFloat()
        }
        val transferY: Float = if (lastY > y) {
            ((y - lastY) * -1).toFloat()
        } else {
            (lastY - y).toFloat()
        }
        val translateAnimation = TranslateAnimation(transferX, 0f, transferY, 0f)
        translateAnimation.duration = duration
        translateAnimation.interpolator = AccelerateDecelerateInterpolator()
        translateAnimation.fillAfter = true

        //缩放动画
        val scaleAnimation = ScaleAnimation(0.2f, 1f, 0.2f, 1f, Animation.RELATIVE_TO_SELF, 0.5f, Animation.RELATIVE_TO_SELF, 0.5f)
        scaleAnimation.duration = duration
        scaleAnimation.fillAfter = true
        val animatorSet = AnimationSet(false)
        animatorSet.addAnimation(scaleAnimation)
        animatorSet.addAnimation(translateAnimation)
        return animatorSet
    }


    /**
     *普通线回收动画
     */
    fun getTranslateAnimationBackAnim(startPoint: Point, endPoint: Point, callback: CloseAnimListener, duration: Long = 1000): TranslateAnimation {
        val lastX: Int = endPoint.x
        val lastY: Int = endPoint.y
        val x: Int = startPoint.x
        val y: Int = startPoint.y
        val transferX: Float = if (lastX > x) {
            ((x - lastX) * -1).toFloat()
        } else {
            (lastX - x).toFloat()
        }
        val transferY: Float = if (lastY > y) {
            ((y - lastY) * -1).toFloat()
        } else {
            (lastY - y).toFloat()
        }
        val translateAnimation = TranslateAnimation(0f, transferX, 0f, transferY)
        translateAnimation.duration = duration
        translateAnimation.interpolator = AccelerateInterpolator()
        //保留结束时状态
        translateAnimation.fillAfter = true
        translateAnimation.setAnimationListener(object : Animation.AnimationListener {
            override fun onAnimationStart(animation: Animation?) {
            }

            override fun onAnimationEnd(animation: Animation?) {
                callback.callback(true)
            }

            override fun onAnimationRepeat(animation: Animation?) {
            }

        })
        return translateAnimation
    }


    /**
     * 按钮点击效果
     */
    fun getClickAnimationBackAnim(callback: CloseAnimListener): ScaleAnimation {
        val scaleAnimation = ScaleAnimation(1f, 0.8f, 1f, 0.8f, Animation.RELATIVE_TO_SELF, 0.5f, Animation.RELATIVE_TO_SELF, 0.5f)
        scaleAnimation.duration = AnimConfig.CLICK_VIEW_ANIM_SPEED
        scaleAnimation.fillAfter = false
        scaleAnimation.setAnimationListener(object : Animation.AnimationListener {
            override fun onAnimationStart(animation: Animation?) {
            }

            override fun onAnimationEnd(animation: Animation?) {
                callback.callback(true)
            }

            override fun onAnimationRepeat(animation: Animation?) {
            }

        })
        return scaleAnimation
    }


    interface CloseAnimListener {
        fun callback(isEnd: Boolean)
    }


}
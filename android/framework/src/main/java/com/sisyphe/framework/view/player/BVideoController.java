package com.sisyphe.framework.view.player;

import android.content.Context;
import android.content.pm.ActivityInfo;
import android.util.AttributeSet;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;

import androidx.annotation.AttrRes;
import androidx.annotation.CallSuper;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

//import com.dueeeke.videoplayer.controller.BaseVideoController;
//import com.dueeeke.videoplayer.controller.IControlComponent;
//import com.dueeeke.videoplayer.controller.MediaPlayerControl;
//import xyz.doikki.videoplayer.player.VideoView;
//import com.dueeeke.videoplayer.util.CutoutUtil;

import java.util.Map;

import xyz.doikki.videoplayer.controller.BaseVideoController;
import xyz.doikki.videoplayer.controller.IControlComponent;
import xyz.doikki.videoplayer.controller.MediaPlayerControl;
import xyz.doikki.videoplayer.player.VideoView;
import xyz.doikki.videoplayer.util.CutoutUtil;

/**
 * 控制器基类
 */
public abstract class BVideoController extends BaseVideoController {

    //播放器包装类，集合了MediaPlayerControl的api和IVideoController的api
    protected CustomControlWrapper mControlWrapper;
    private Animation mShowAnim;

    public BVideoController(@NonNull Context context) {
        this(context, null);
    }

    public BVideoController(@NonNull Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public BVideoController(@NonNull Context context, @Nullable AttributeSet attrs, @AttrRes int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    /**
     * 设置控制器布局文件，子类必须实现
     */
    protected abstract int getLayoutId();

    /**
     * 重要：此方法用于将{@link VideoView} 和控制器绑定
     */
    @CallSuper
    @Override
    public void setMediaPlayer(MediaPlayerControl mediaPlayer) {
        super.setMediaPlayer(mediaPlayer);
        mControlWrapper = new CustomControlWrapper(mediaPlayer, this);
        //绑定ControlComponent和Controller
        for (Map.Entry<IControlComponent, Boolean> next : mControlComponents.entrySet()) {
            IControlComponent component = next.getKey();
            component.attach(mControlWrapper);
        }
        //开始监听设备方向
        mOrientationHelper.setOnOrientationChangeListener(this);
    }

    /**
     * 常显-播放视图
     */
    public void alwaysShow() {
        if (!mShowing) {
            handleVisibilityChanged(true);
            mShowing = true;
        }
    }

    /**
     * 常隐-播放视图
     */
    public void alwaysHide() {
        if (mShowing) {
            handleVisibilityChanged(false);
            mShowing = false;
        }
    }

    /**
     * 子类中请使用此方法来进入全屏
     *
     * @return 是否成功进入全屏
     */
    protected boolean startPortraitFullScreen() {
        if (mActivity == null || mActivity.isFinishing()) return false;
        mActivity.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        mControlWrapper.startFullScreen();
        return true;
    }


    /**
     * 子类重写此方法并在其中更新控制器在不同播放器状态下的ui
     */
    @CallSuper
    @Override
    protected void onPlayerStateChanged(int playerState) {
        if (playerState == VideoView.PLAYER_FULL_SCREEN) {
            //在全屏时强制监听设备方向
            mOrientationHelper.enable();
            if (hasCutout()) {
                CutoutUtil.adaptCutoutAboveAndroidP(getContext(), true);
            }
            return;
        }
        super.onPlayerStateChanged(playerState);
    }

    private void handleVisibilityChanged(boolean isVisible) {
        if (mShowAnim == null) {
            mShowAnim = new AlphaAnimation(0f, 1f);
            mShowAnim.setDuration(300);
        }
        if (!mIsLocked) { //没锁住时才向ControlComponent下发此事件
            for (Map.Entry<IControlComponent, Boolean> next
                    : mControlComponents.entrySet()) {
                IControlComponent component = next.getKey();
                component.onVisibilityChanged(isVisible, mShowAnim);
            }
        }
        onVisibilityChanged(isVisible, mShowAnim);
    }

}

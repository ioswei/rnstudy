package com.sisyphe.mobile;

import static com.sisyphe.framework.view.NormalTitleView.CLICK_LEFT;
import static com.sisyphe.framework.view.NormalTitleView.CLICK_RIGHT;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.widget.LinearLayout;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.res.ResourcesCompat;

import com.alibaba.android.arouter.facade.annotation.Autowired;
import com.alibaba.android.arouter.facade.annotation.Route;
import com.alibaba.android.arouter.launcher.ARouter;
import com.bumptech.glide.Glide;
import com.bumptech.glide.request.target.SimpleTarget;
import com.bumptech.glide.request.transition.Transition;
import com.sisyphe.framework.SystemBarUtil;
import com.sisyphe.framework.view.NormalTitleView;
import com.sisyphe.mobile.widget.DragImageView;
import com.sisyphe.toolkit.CommonConstant;
import com.sisyphe.toolkit.Router;

import org.jetbrains.annotations.NotNull;

import dagger.hilt.android.AndroidEntryPoint;

;

@Route(path = Router.ActivityScope.avatarPreAct, name = "头像预览")
@AndroidEntryPoint
public class ShowImageActivity extends AppCompatActivity {

    private LinearLayout llContentView;

    private DragImageView mView;

    @Autowired(name = CommonConstant.BundleKey.IS_ONLY_SHOW)
    public boolean isOnlyShow = false;

    private final SimpleTarget<Drawable> simpleTarget = new SimpleTarget<>() {
        @Override
        public void onResourceReady(@NotNull Drawable resource, Transition<? super Drawable> transition) {
            mView.setmDrawable(resource);
            llContentView.addView(mView);
        }
    };

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_show_image);

        SystemBarUtil.setStatusBarColor(this, android.R.color.black);
        SystemBarUtil.statusBarDarkModeFullScreen(this);

        ARouter.getInstance().inject(this);

        initView();
    }

    private void initView() {
        llContentView = findViewById(R.id.ll_content_view);
        NormalTitleView titleView = findViewById(R.id.app_ntv_title);

        titleView.setTitleLeft(1, null);
        if (isOnlyShow) {
            titleView.setTitleRightStr(null, -1, null, null);
        } else {
            titleView.setTitleRightStr("更换", Color.parseColor("#ffffff"), null, null);
        }

        titleView.setBgColor(Color.parseColor("#000000"));
        titleView.setTitleContent("头像", Color.parseColor("#ffffff"), null);

        titleView.setOnClickListener((NormalTitleView.OnClickListener) type -> {
            switch (type) {
                case CLICK_LEFT: {
                    finish();
                }
                break;
                case CLICK_RIGHT: {
                    Intent intent = new Intent();
                    setResult(RESULT_OK, intent);
                    finish();
                }
                break;
            }
        });
        mView = new DragImageView(ShowImageActivity.this);
        getBundle();
    }

    public void getBundle() {
        Bundle bundle = getIntent().getExtras();
        if (bundle != null) {
            String imgPath = bundle.getString(CommonConstant.BundleKey.TURN_URL);
            int imgLocalId = bundle.getInt(CommonConstant.BundleKey.LOCAL_IMAGE_ID);
            if (imgPath == null || imgPath.isEmpty() || "null".equalsIgnoreCase(imgPath)) {
                Glide.with(ShowImageActivity.this)
                        .load(ResourcesCompat.getDrawable(getResources(), imgLocalId, null))
                        .into(simpleTarget);
            } else {
                Glide.with(ShowImageActivity.this)
                        .load(imgPath)
                        .into(simpleTarget);
            }
        }
    }

}

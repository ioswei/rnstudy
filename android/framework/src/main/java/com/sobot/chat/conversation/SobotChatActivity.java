package com.sobot.chat.conversation;

import android.content.Intent;
import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.sobot.chat.activity.base.SobotBaseActivity;
import com.sobot.chat.api.model.Information;
import com.sobot.chat.utils.ZhiChiConstant;

import java.io.Serializable;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class SobotChatActivity extends SobotBaseActivity {

    public static SobotChatActivity activity;
    public SobotChatFragment chatFragment;
    Bundle informationBundle;
    SobotChatFSFragment chatFSFragment;

    public static SobotChatActivity getInstance() {
        return new SobotChatActivity();
    }

    public static void addFragmentToActivity(FragmentManager fragmentManager, Fragment fragment, int frameId) {
        FragmentTransaction transaction = fragmentManager.beginTransaction();
        transaction.replace(frameId, fragment);
        transaction.commit();
    }

    @Override
    protected int getContentViewResId() {
        activity = this;
        return getResLayoutId("sobot_chat_act");
    }

    @Override
    protected void initBundleData(Bundle savedInstanceState) {
        if (savedInstanceState == null) {
            informationBundle = getIntent().getBundleExtra(ZhiChiConstant.SOBOT_BUNDLE_INFORMATION);
            Serializable sobot_info = informationBundle.getSerializable(ZhiChiConstant.SOBOT_BUNDLE_INFO);
            if (sobot_info instanceof Information) {
                Information info = (Information) sobot_info;
            }
        } else {
            informationBundle = savedInstanceState.getBundle(ZhiChiConstant.SOBOT_BUNDLE_INFORMATION);
            Serializable sobot_info = informationBundle.getSerializable(ZhiChiConstant.SOBOT_BUNDLE_INFO);
            if (sobot_info instanceof Information) {
                Information info = (Information) sobot_info;
            }
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        //销毁前缓存数据
        outState.putBundle(ZhiChiConstant.SOBOT_BUNDLE_INFORMATION, informationBundle);
        super.onSaveInstanceState(outState);
    }

    @Override
    protected void initView() {
        if (isFullScreen()) {
            chatFSFragment = (SobotChatFSFragment) getSupportFragmentManager().findFragmentById(getResId("sobot_contentFrame"));
            if (chatFSFragment == null) {
                chatFSFragment = SobotChatFSFragment.newInstance(informationBundle);
                addFragmentToActivity(getSupportFragmentManager(), chatFSFragment, getResId("sobot_contentFrame"));
            }
            return;
        }
        chatFragment = (SobotChatFragment) getSupportFragmentManager().findFragmentById(getResId("sobot_contentFrame"));
        if (chatFragment == null) {
            chatFragment = SobotChatFragment.newInstance(informationBundle);
            addFragmentToActivity(getSupportFragmentManager(), chatFragment, getResId("sobot_contentFrame"));
        }
    }

    @Override
    protected void initData() {

    }

    @Override
    public void onBackPressed() {
        if (isFullScreen()) {
            if (chatFSFragment != null) {
                chatFSFragment.onBackPress();
            } else {
                super.onBackPressed();
            }
            return;
        }
        if (chatFragment != null) {
            chatFragment.onLeftMenuClick();
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        chatFragment.NewIntent();
    }
}
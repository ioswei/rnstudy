package com.sobot.chat.fragment;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.hardware.Camera;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.Settings;
import android.text.TextUtils;
import android.view.View;
import android.view.WindowManager;
import android.webkit.WebView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.sisyphe.framework.dialog.PermissionDescriptionDialog;
import com.sisyphe.framework.dialog.PermissionDescriptionDialogHelper;
import com.sobot.chat.MarkConfig;
import com.sobot.chat.SobotApi;
import com.sobot.chat.SobotUIConfig;
import com.sobot.chat.ZCSobotConstant;
import com.sobot.chat.activity.SobotCameraActivity;
import com.sobot.chat.api.ZhiChiApi;
import com.sobot.chat.core.channel.SobotMsgManager;
import com.sobot.chat.core.http.OkHttpUtils;
import com.sobot.chat.listener.PermissionListener;
import com.sobot.chat.listener.PermissionListenerImpl;
import com.sobot.chat.notchlib.INotchScreen;
import com.sobot.chat.notchlib.NotchScreenManager;
import com.sobot.chat.utils.ChatUtils;
import com.sobot.chat.utils.CommonUtils;
import com.sobot.chat.utils.ResourceUtils;
import com.sobot.chat.utils.ScreenUtils;
import com.sobot.chat.utils.SobotBitmapUtil;
import com.sobot.chat.utils.ToastUtil;
import com.sobot.chat.utils.ZhiChiConstant;
import com.sobot.chat.widget.image.SobotRCImageView;

import java.io.File;

/**
 * @author Created by jinxl on 2018/2/1.
 */
public abstract class SobotBaseFragment extends Fragment {
    public static final int REQUEST_CODE_CAMERA = 108;

    public ZhiChiApi zhiChiApi;

    //权限回调
    public PermissionListener permissionListener;

    protected File cameraFile;

    private Activity activity;

    public SobotBaseFragment() {
    }

    public static boolean isCameraCanUse() {
        boolean canUse = false;
        Camera mCamera = null;
        try {
            mCamera = Camera.open(0);
            Camera.Parameters mParameters = mCamera.getParameters();
            mCamera.setParameters(mParameters);
        } catch (Exception e) {
            canUse = false;
        }

        if (mCamera != null) {
            mCamera.release();
            canUse = true;
        }

        return canUse;
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (activity == null) {
            activity = (Activity) context;
        }
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        zhiChiApi = SobotMsgManager.getInstance(getContext().getApplicationContext()).getZhiChiApi();
        if (SobotApi.getSwitchMarkStatus(MarkConfig.DISPLAY_INNOTCH) && SobotApi.getSwitchMarkStatus(MarkConfig.LANDSCAPE_SCREEN)) {
            // 支持显示到刘海区域
            NotchScreenManager.getInstance().setDisplayInNotch(getActivity());
            // 设置Activity全屏
            getActivity().getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
        }
    }

    public void displayInNotch(final View view) {
        if (SobotApi.getSwitchMarkStatus(MarkConfig.LANDSCAPE_SCREEN) && SobotApi.getSwitchMarkStatus(MarkConfig.DISPLAY_INNOTCH) && view != null) {
            // 获取刘海屏信息
            NotchScreenManager.getInstance().getNotchInfo(getActivity(), new INotchScreen.NotchScreenCallback() {
                @Override
                public void onResult(INotchScreen.NotchScreenInfo notchScreenInfo) {
                    if (notchScreenInfo.hasNotch) {
                        for (Rect rect : notchScreenInfo.notchRects) {
                            if (view instanceof WebView && view.getParent() instanceof LinearLayout) {
                                LinearLayout.LayoutParams layoutParams = (LinearLayout.LayoutParams) view.getLayoutParams();
                                layoutParams.leftMargin = rect.right + 14;
                                view.setLayoutParams(layoutParams);
                            } else if (view instanceof WebView && view.getParent() instanceof RelativeLayout) {
                                RelativeLayout.LayoutParams layoutParams = (RelativeLayout.LayoutParams) view.getLayoutParams();
                                layoutParams.leftMargin = rect.right + 14;
                                view.setLayoutParams(layoutParams);
                            } else {
                                view.setPadding(rect.right, view.getPaddingTop(), view.getPaddingRight(), view.getPaddingBottom());
                            }
                        }
                    }
                }
            });

        }
    }

    @Override
    public void onDestroyView() {
        OkHttpUtils.getInstance().cancelTag(SobotBaseFragment.this);
        OkHttpUtils.getInstance().cancelTag(ZhiChiConstant.SOBOT_GLOBAL_REQUEST_CANCEL_TAG);
        super.onDestroyView();
    }

    //返回布局id
    /*protected abstract int getContentViewResId();

    protected void initBundleData(Bundle savedInstanceState) {
    }

    protected abstract void initView();

    protected abstract void initData();*/

    public SobotBaseFragment getSobotBaseFragment() {
        return this;
    }

    public int getResId(String name) {
        return ResourceUtils.getIdByName(getSobotActivity(), "id", name);
    }

    public int getResDrawableId(String name) {
        return ResourceUtils.getIdByName(getSobotActivity(), "drawable", name);
    }

    public int getResLayoutId(String name) {
        return ResourceUtils.getIdByName(getSobotActivity(), "layout", name);
    }

    public int getResStringId(String name) {
        return ResourceUtils.getIdByName(getSobotActivity(), "string", name);
    }

    public int getResDimenId(String name) {
        return ResourceUtils.getIdByName(getSobotActivity(), "dimen", name);
    }

    public String getResString(String name) {
        return ResourceUtils.getResString(getSobotActivity(), name);
    }

    public float getDimens(String name) {
        return getResources().getDimension(getResDimenId(name));
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == ZhiChiConstant.SOBOT_PERMISSIONS_REQUEST_CODE) {
            try {
                String permissionTitle = null;
                for (int i = 0; i < grantResults.length; i++) {
                    //判断权限的结果，如果有被拒绝，就return
                    if (grantResults[i] != PackageManager.PERMISSION_GRANTED) {
                        if (permissions[i] != null && permissions[i].equals(Manifest.permission.CAMERA)) {
                            permissionTitle = "sobot_no_camera_permission";
                        } else if (permissions[i] != null && permissions[i].equals(Manifest.permission.WRITE_EXTERNAL_STORAGE)) {
                            permissionTitle = "sobot_no_write_external_storage_permission";
                        } else if (permissions[i] != null && permissions[i].equals(Manifest.permission.READ_EXTERNAL_STORAGE)) {
                            permissionTitle = "sobot_no_write_external_storage_permission";
                        }
                    }
                }
                //调用权限失败
                if (permissionListener != null && permissionTitle != null) {
                    permissionListener.onPermissionErrorListener(getSobotActivity(), getResString(permissionTitle));
                } else if (permissionListener != null) {
                    permissionListener.onPermissionSuccessListener();
                }
            } catch (Exception ignore) {
            }
        }
    }

    /**
     * @param resourceId
     * @param textId
     */
    protected void showRightMenu(View tmpMenu, int resourceId, String textId) {
        if (tmpMenu == null || !(tmpMenu instanceof TextView)) {
            return;
        }
        TextView rightMenu = (TextView) tmpMenu;
        if (!TextUtils.isEmpty(textId)) {
            rightMenu.setText(textId);
        } else {
            rightMenu.setText("");
        }

        if (resourceId != 0) {
            Drawable img = getResources().getDrawable(resourceId);
            img.setBounds(0, 0, img.getMinimumWidth(), img.getMinimumHeight());
            rightMenu.setCompoundDrawables(null, null, img, null);
        } else {
            rightMenu.setCompoundDrawables(null, null, null, null);
        }

        rightMenu.setVisibility(View.VISIBLE);
    }

    /**
     * 显示头像
     *
     * @param avatarIV
     * @param avatarUrl
     * @param isShow
     */
    protected void showAvatar(SobotRCImageView avatarIV, String avatarUrl, boolean isShow) {
        if (!TextUtils.isEmpty(avatarUrl)) {
            SobotBitmapUtil.display(getContext(), avatarUrl, avatarIV);
        }
        if (isShow) {
            avatarIV.setVisibility(View.VISIBLE);
        } else {
            avatarIV.setVisibility(View.GONE);
        }
    }

    /**
     * @param resourceId
     * @param textId
     */
    protected void showLeftMenu(View tmpMenu, int resourceId, String textId) {
        if (tmpMenu == null || !(tmpMenu instanceof TextView)) {
            return;
        }
        TextView leftMenu = (TextView) tmpMenu;
        if (!TextUtils.isEmpty(textId)) {
            leftMenu.setText(textId);
        } else {
            leftMenu.setText("");
        }

        if (resourceId != 0) {
            Drawable img = getResources().getDrawable(resourceId);
            if (SobotUIConfig.DEFAULT != SobotUIConfig.sobot_titleTextColor) {
                img = ScreenUtils.tintDrawable(getContext(), img, SobotUIConfig.sobot_titleTextColor);
            }
            img.setBounds(0, 0, img.getMinimumWidth(), img.getMinimumHeight());
            leftMenu.setCompoundDrawables(img, null, null, null);
        } else {
            leftMenu.setCompoundDrawables(null, null, null, null);
        }

        applyTitleTextColor(leftMenu);
    }

    /**
     * 检查存储权限
     *
     * @return true, 已经获取权限;false,没有权限,尝试获取
     */
    protected boolean checkStoragePermission() {
        if (Build.VERSION_CODES.TIRAMISU <= Build.VERSION.SDK_INT) {
            if (PackageManager.PERMISSION_GRANTED != ContextCompat.checkSelfPermission(getSobotActivity(), Manifest.permission.READ_MEDIA_IMAGES)) {
                int permissionType = PermissionDescriptionDialog.CUSTOM_TYPE;
                String permissionTitle = "“西西弗”想访问您的图片存储权限";
                String permissionContent = "上传图片需要访问图片存储权限";
                PermissionDescriptionDialogHelper.INSTANCE.showPermissionDescription(getChildFragmentManager(), permissionType, permissionTitle, permissionContent, type -> {
                    if (type == 1) {
                        this.requestPermissions(new String[]{Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO, Manifest.permission.READ_MEDIA_IMAGES}, ZhiChiConstant.SOBOT_PERMISSIONS_REQUEST_CODE);
                    }
                    return null;
                });
                return false;
            }
            return true;
        } else {
//            if (PackageManager.PERMISSION_GRANTED != ContextCompat.checkSelfPermission(getSobotActivity(), Manifest.permission.READ_EXTERNAL_STORAGE)) {
//                PermissionDescriptionDialogHelper.INSTANCE.showPermissionDescription(
//                        getChildFragmentManager(),
//                        PermissionDescriptionDialog.PHOTO_TYPE,
//                        "",
//                        "",
//                        type -> {
//                            if (type == 1) {
//                                //申请WRITE_EXTERNAL_STORAGE权限
//                                this.requestPermissions(new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE, Manifest.permission.READ_EXTERNAL_STORAGE}, ZhiChiConstant.SOBOT_PERMISSIONS_REQUEST_CODE);
//                            }
//                            return null;
//                        });
//                return false;
//            }
            if (PackageManager.PERMISSION_GRANTED != ContextCompat.checkSelfPermission(getSobotActivity(), Manifest.permission.READ_EXTERNAL_STORAGE)) {
                PermissionDescriptionDialogHelper.INSTANCE.showPermissionDescription(getChildFragmentManager(), PermissionDescriptionDialog.PHOTO_TYPE, "", "", type -> {
                    if (type == 1) {
                        requestPermissions(new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, ZhiChiConstant.SOBOT_PERMISSIONS_REQUEST_CODE);
                    }
                    return null;
                });
                return false;
            }
        }
        return true;
    }

    /**
     * 检查录音权限
     *
     * @return true, 已经获取权限;false,没有权限,尝试获取
     */
    @Deprecated
    protected boolean checkStorageAndAudioPermission() {
        if (Build.VERSION_CODES.TIRAMISU <= Build.VERSION.SDK_INT) {
            if (PackageManager.PERMISSION_GRANTED != ContextCompat.checkSelfPermission(getSobotActivity(), Manifest.permission.RECORD_AUDIO)) {
                int permissionType = PermissionDescriptionDialog.CUSTOM_TYPE;
                String permissionTitle = "“西西弗”想访问您的麦克风权限";
                String permissionContent = "拍摄视频需要麦克风来录音";
                PermissionDescriptionDialogHelper.INSTANCE.showPermissionDescription(getChildFragmentManager(), permissionType, permissionTitle, permissionContent, type -> {
                    if (type == 1) {
                        this.requestPermissions(new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE, Manifest.permission.RECORD_AUDIO}, ZhiChiConstant.SOBOT_PERMISSIONS_REQUEST_CODE);
                    }
                    return null;
                });
                return false;
            }
            return true;
        } else {
            if (PackageManager.PERMISSION_GRANTED != ContextCompat.checkSelfPermission(getSobotActivity(), Manifest.permission.WRITE_EXTERNAL_STORAGE)
                    || PackageManager.PERMISSION_GRANTED != ContextCompat.checkSelfPermission(getSobotActivity(), Manifest.permission.RECORD_AUDIO)) {
                int permissionType = PermissionDescriptionDialog.CUSTOM_TYPE;
                String permissionTitle = "“西西弗”想访问您的系统存储权限、麦克风";
                String permissionContent = "上传图片需要访问系统存储权限；拍摄视频需要麦克风来录音";

                if (PackageManager.PERMISSION_GRANTED == ContextCompat.checkSelfPermission(getSobotActivity(), Manifest.permission.RECORD_AUDIO)
                        && PackageManager.PERMISSION_GRANTED != ContextCompat.checkSelfPermission(getSobotActivity(), Manifest.permission.WRITE_EXTERNAL_STORAGE)) {
                    permissionTitle = "“西西弗”想访问您的系统存储权限、麦克风";
                    permissionContent = "上传图片需要访问系统存储权限；拍摄视频需要麦克风来录音";
                } else if (PackageManager.PERMISSION_GRANTED != ContextCompat.checkSelfPermission(getSobotActivity(), Manifest.permission.RECORD_AUDIO)
                        && PackageManager.PERMISSION_GRANTED == ContextCompat.checkSelfPermission(getSobotActivity(), Manifest.permission.WRITE_EXTERNAL_STORAGE)) {
                    permissionType = PermissionDescriptionDialog.MIKE_TYPE;
                }
                PermissionDescriptionDialogHelper.INSTANCE.showPermissionDescription(getChildFragmentManager(), permissionType, permissionTitle, permissionContent, type -> {
                    if (type == 1) {
                        this.requestPermissions(new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE, Manifest.permission.RECORD_AUDIO}, ZhiChiConstant.SOBOT_PERMISSIONS_REQUEST_CODE);
                    }
                    return null;
                });
                return false;
            }
        }
        return true;
    }

    /**
     * 检查拍摄权限
     *
     * @return true, 已经获取权限;false,没有权限,尝试获取
     */
    protected boolean checkStorageAudioAndCameraPermission() {
        if (Build.VERSION_CODES.TIRAMISU <= Build.VERSION.SDK_INT) {
            if (PackageManager.PERMISSION_GRANTED != ContextCompat.checkSelfPermission(getSobotActivity(), Manifest.permission.RECORD_AUDIO)
                    || PackageManager.PERMISSION_GRANTED != ContextCompat.checkSelfPermission(getSobotActivity(), Manifest.permission.CAMERA)) {

                int permissionType = PermissionDescriptionDialog.CUSTOM_TYPE;
                String permissionTitle = "“西西弗”想访问您的麦克风权限、相机权限";
                String permissionContent = "拍照需要访问相机；拍摄视频需要麦克风来录音";
                PermissionDescriptionDialogHelper.INSTANCE.showPermissionDescription(getChildFragmentManager(), permissionType, permissionTitle, permissionContent, type -> {
                    if (type == 1) {
                        requestPermissions(new String[]{Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO}, ZhiChiConstant.SOBOT_PERMISSIONS_REQUEST_CODE);
                    }
                    return null;
                });
                return false;
            }
            return true;
        } else if (Build.VERSION_CODES.R <= Build.VERSION.SDK_INT) {
            if (PackageManager.PERMISSION_GRANTED != ContextCompat.checkSelfPermission(getSobotActivity(), Manifest.permission.CAMERA)
                    || PackageManager.PERMISSION_GRANTED != ContextCompat.checkSelfPermission(getSobotActivity(), Manifest.permission.RECORD_AUDIO)
            ) {
                int permissionType = PermissionDescriptionDialog.CUSTOM_TYPE;
                String permissionTitle = "“西西弗”想访问您的相机、系统存储权限、麦克风";
                String permissionContent = "拍照需要访问相机；上传图片需要访问系统存储权限；拍摄视频需要麦克风来录音";
                if (ContextCompat.checkSelfPermission(getSobotActivity(), Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
                        && ContextCompat.checkSelfPermission(getSobotActivity(), Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
                    permissionType = PermissionDescriptionDialog.CUSTOM_TYPE;
                    permissionTitle = "“西西弗”想访问您的系统存储权限、麦克风";
                    permissionContent = "上传图片需要访问系统存储权限；拍摄视频需要麦克风来录音";
                } else if (ContextCompat.checkSelfPermission(getSobotActivity(), Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED
                        && ContextCompat.checkSelfPermission(getSobotActivity(), Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                    permissionType = PermissionDescriptionDialog.CUSTOM_TYPE;
                    permissionTitle = "“西西弗”想访问您的相机、系统存储权限";
                    permissionContent = "拍照需要访问相机；上传图片需要访问系统存储权限";
                } else if (ContextCompat.checkSelfPermission(getSobotActivity(), Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED
                        && ContextCompat.checkSelfPermission(getSobotActivity(), Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
                    permissionType = PermissionDescriptionDialog.CUSTOM_TYPE;
                    permissionTitle = "“西西弗”想访问您的相机、麦克风";
                    permissionContent = "拍照需要访问相机；拍摄视频需要麦克风来录音";
                } else if (ContextCompat.checkSelfPermission(getSobotActivity(), Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
                        && ContextCompat.checkSelfPermission(getSobotActivity(), Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                    permissionType = PermissionDescriptionDialog.PHOTO_TYPE;
                } else if (ContextCompat.checkSelfPermission(getSobotActivity(), Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
                        && ContextCompat.checkSelfPermission(getSobotActivity(), Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
                    permissionType = PermissionDescriptionDialog.MIKE_TYPE;
                } else if (ContextCompat.checkSelfPermission(getSobotActivity(), Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED
                        && ContextCompat.checkSelfPermission(getSobotActivity(), Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                    permissionType = PermissionDescriptionDialog.CAMERA_TYPE;
                }
                PermissionDescriptionDialogHelper.INSTANCE.showPermissionDescription(getChildFragmentManager(), permissionType, permissionTitle, permissionContent, type -> {
                    if (type == 1) {
                        ActivityCompat.requestPermissions(requireActivity(), new String[]{Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO}, ZhiChiConstant.SOBOT_PERMISSIONS_REQUEST_CODE);
                    }
                    return null;
                });
                return false;
            }
        } else {
            if (PackageManager.PERMISSION_GRANTED != ContextCompat.checkSelfPermission(getSobotActivity(), Manifest.permission.CAMERA)
                    || PackageManager.PERMISSION_GRANTED != ContextCompat.checkSelfPermission(getSobotActivity(), Manifest.permission.RECORD_AUDIO)
                    || PackageManager.PERMISSION_GRANTED != ContextCompat.checkSelfPermission(getSobotActivity(), Manifest.permission.WRITE_EXTERNAL_STORAGE)
            ) {
                int permissionType = PermissionDescriptionDialog.CUSTOM_TYPE;
                String permissionTitle = "“西西弗”想访问您的相机、系统存储权限、麦克风";
                String permissionContent = "拍照需要访问相机；上传图片需要访问系统存储权限；拍摄视频需要麦克风来录音";
                if (ContextCompat.checkSelfPermission(getSobotActivity(), Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
                        && ContextCompat.checkSelfPermission(getSobotActivity(), Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED
                        && ContextCompat.checkSelfPermission(getSobotActivity(), Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                    permissionType = PermissionDescriptionDialog.CUSTOM_TYPE;
                    permissionTitle = "“西西弗”想访问您的系统存储权限、麦克风";
                    permissionContent = "上传图片需要访问系统存储权限；拍摄视频需要麦克风来录音";
                } else if (ContextCompat.checkSelfPermission(getSobotActivity(), Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED
                        && ContextCompat.checkSelfPermission(getSobotActivity(), Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
                        && ContextCompat.checkSelfPermission(getSobotActivity(), Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                    permissionType = PermissionDescriptionDialog.CUSTOM_TYPE;
                    permissionTitle = "“西西弗”想访问您的相机、系统存储权限";
                    permissionContent = "拍照需要访问相机；上传图片需要访问系统存储权限";
                } else if (ContextCompat.checkSelfPermission(getSobotActivity(), Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED
                        && ContextCompat.checkSelfPermission(getSobotActivity(), Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED
                        && ContextCompat.checkSelfPermission(getSobotActivity(), Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED) {
                    permissionType = PermissionDescriptionDialog.CUSTOM_TYPE;
                    permissionTitle = "“西西弗”想访问您的相机、麦克风";
                    permissionContent = "拍照需要访问相机；拍摄视频需要麦克风来录音";
                } else if (ContextCompat.checkSelfPermission(getSobotActivity(), Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
                        && ContextCompat.checkSelfPermission(getSobotActivity(), Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
                        && ContextCompat.checkSelfPermission(getSobotActivity(), Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                    permissionType = PermissionDescriptionDialog.PHOTO_TYPE;
                } else if (ContextCompat.checkSelfPermission(getSobotActivity(), Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
                        && ContextCompat.checkSelfPermission(getSobotActivity(), Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED
                        && ContextCompat.checkSelfPermission(getSobotActivity(), Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED) {
                    permissionType = PermissionDescriptionDialog.MIKE_TYPE;
                } else if (ContextCompat.checkSelfPermission(getSobotActivity(), Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED
                        && ContextCompat.checkSelfPermission(getSobotActivity(), Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
                        && ContextCompat.checkSelfPermission(getSobotActivity(), Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED) {
                    permissionType = PermissionDescriptionDialog.CAMERA_TYPE;
                }
                PermissionDescriptionDialogHelper.INSTANCE.showPermissionDescription(getChildFragmentManager(), permissionType, permissionTitle, permissionContent, type -> {
                    if (type == 1) {
                        ActivityCompat.requestPermissions(requireActivity(), new String[]{Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO, Manifest.permission.WRITE_EXTERNAL_STORAGE}, ZhiChiConstant.SOBOT_PERMISSIONS_REQUEST_CODE);
                    }
                    return null;
                });
                return false;
            }
        }
        return true;
    }

    @RequiresApi(api = Build.VERSION_CODES.R)
    protected void dealStoragePermission() {
        String permissionTitle = "“西西弗”想访问您的系统存储权限";
        String permissionContent = "上传图片需要访问系统存储权限";
        int permissionType = PermissionDescriptionDialog.CUSTOM_TYPE;

        PermissionDescriptionDialogHelper.INSTANCE.showPermissionDescription(
                getChildFragmentManager(),
                permissionType,
                permissionTitle, permissionContent,
                type -> {
                    if (type == 1) {
                        Intent intent = new Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION);
                        intent.setData(Uri.parse("package:" + getSobotActivity().getPackageName()));
                        startActivityForResult(intent, ZCSobotConstant.MANAGE_ACCESS_PERMISSION_REQUEST_CODE);
                    }
                    return null;
                });
    }

    /**
     * 检查拍照权限
     *
     * @return true, 已经获取权限;false,没有权限,尝试获取
     */
    @Deprecated
    protected boolean checkStorageAndCameraPermission() {
        if (Build.VERSION_CODES.TIRAMISU <= Build.VERSION.SDK_INT) {
            return true;
        } else {
            if (ContextCompat.checkSelfPermission(getSobotActivity(), Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED
                    || ContextCompat.checkSelfPermission(getSobotActivity(), Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                int permissionType = PermissionDescriptionDialog.CUSTOM_TYPE;
                String permissionTitle = "“西西弗”想访问您的相机、系统存储权限";
                String permissionContent = "拍照需要访问相机；上传图片需要访问系统存储权限";
                if (ContextCompat.checkSelfPermission(getSobotActivity(), Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED
                        && ContextCompat.checkSelfPermission(getSobotActivity(), Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                    permissionType = PermissionDescriptionDialog.CUSTOM_TYPE;
                    permissionTitle = "“西西弗”想访问您的相机、系统存储权限";
                    permissionContent = "拍照需要访问相机；上传图片需要访问系统存储权限";
                } else if (ContextCompat.checkSelfPermission(getSobotActivity(), Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
                        && ContextCompat.checkSelfPermission(getSobotActivity(), Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                    permissionType = PermissionDescriptionDialog.PHOTO_TYPE;
                } else if (ContextCompat.checkSelfPermission(getSobotActivity(), Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED
                        && ContextCompat.checkSelfPermission(getSobotActivity(), Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED) {
                    permissionType = PermissionDescriptionDialog.CAMERA_TYPE;
                }
                PermissionDescriptionDialogHelper.INSTANCE.showPermissionDescription(
                        getChildFragmentManager(),
                        permissionType,
                        permissionTitle, permissionContent,
                        type -> {
                            if (type == 1) {
                                this.requestPermissions(new String[]{Manifest.permission.CAMERA, Manifest.permission.WRITE_EXTERNAL_STORAGE}, ZhiChiConstant.SOBOT_PERMISSIONS_REQUEST_CODE);
                            }
                            return null;
                        });
                return false;
            }
        }
        return true;
    }

    /**
     * 通过照相上传图片
     */
    public void selectPicFromCamera() {
        if (!CommonUtils.isExitsSdcard()) {
            ToastUtil.showCustomToast(getSobotActivity().getApplicationContext(), getResString("sobot_sdcard_does_not_exist"), Toast.LENGTH_SHORT);
            return;
        }

        permissionListener = new PermissionListenerImpl() {
            @Override
            public void onPermissionSuccessListener() {
                //如果有拍照所需的权限，跳转到拍照界面
                startActivityForResult(SobotCameraActivity.newIntent(getSobotBaseFragment().getContext()), REQUEST_CODE_CAMERA);
            }
        };

        if (!checkStorageAudioAndCameraPermission()) {
            return;
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && !Environment.isExternalStorageManager()) {
            dealStoragePermission();
            return;
        }

        // 打开拍摄页面
        startActivityForResult(SobotCameraActivity.newIntent(getContext()), REQUEST_CODE_CAMERA);
    }

    /**
     * 调用系统相机拍照
     */
    public void selectPicFromCameraBySys() {
        if (!CommonUtils.isExitsSdcard()) {
            ToastUtil.showCustomToast(getSobotActivity(), getResString("sobot_sdcard_does_not_exist"), Toast.LENGTH_SHORT);
            return;
        }
        permissionListener = new PermissionListenerImpl() {
            @Override
            public void onPermissionSuccessListener() {
                if (isCameraCanUse()) {
                    cameraFile = ChatUtils.openCamera(getSobotActivity(), getSobotBaseFragment());
                }
                Toast.makeText(getSobotActivity(),"sdfsfs",Toast.LENGTH_SHORT).show();
            }
        };
        if (!checkStorageAndCameraPermission()) {
            return;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && !Environment.isExternalStorageManager()) {
            dealStoragePermission();
            return;
        }
        cameraFile = ChatUtils.openCamera(getSobotActivity(), this);
    }

    /**
     * 从图库获取图片
     */
    public void selectPicFromLocal() {
        permissionListener = new PermissionListenerImpl() {
            @Override
            public void onPermissionSuccessListener() {
                ChatUtils.openSelectPic(getSobotActivity(), getSobotBaseFragment());
            }

            @Override
            public void onPermissionErrorListener(Activity activity, String title) {
                super.onPermissionErrorListener(activity, title);
            }
        };
        if (!checkStoragePermission()) {
            return;
        }
        ChatUtils.openSelectPic(getSobotActivity(), SobotBaseFragment.this);
    }

    /**
     * 从图库获取视频
     */
    public void selectVideoFromLocal() {
        permissionListener = new PermissionListenerImpl() {
            @Override
            public void onPermissionSuccessListener() {
                ChatUtils.openSelectVedio(getSobotActivity(), getSobotBaseFragment());
            }
        };
        if (!checkStoragePermission()) {
            return;
        }
        ChatUtils.openSelectVedio(getSobotActivity(), SobotBaseFragment.this);
    }

    protected void applyTitleTextColor(TextView view) {
        if (view == null) {
            return;
        }

        if (SobotUIConfig.DEFAULT != SobotUIConfig.sobot_titleTextColor) {
            view.setTextColor(getResources().getColor(SobotUIConfig.sobot_titleTextColor));
        }
    }

    /**
     * 返回activity
     *
     * @return
     */
    public Activity getSobotActivity() {
        Activity activity = getActivity();
        if (activity == null) {
            return this.activity;
        }
        return activity;

    }

}
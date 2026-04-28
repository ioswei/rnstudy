package com.sisyphe.mobile.wxapi;

import androidx.annotation.Nullable;

import com.sisyphe.framework.Event;
import com.sisyphe.framework.event.ShareCountEvent;
import com.sisyphe.mobile.MainApplication;
import com.sisyphe.toolkit.CommonConstant;
import com.tencent.mm.opensdk.modelbase.BaseReq;
import com.tencent.mm.opensdk.modelbase.BaseResp;
import com.tencent.mm.opensdk.modelmsg.SendAuth;

import org.greenrobot.eventbus.EventBus;


/**
 * @author Administrator
 */
public class WXCallbackEntryActivity extends WXEntryActivity {

    private static final int RETURN_MSG_TYPE_LOGIN = 1;
    private static final int RETURN_MSG_TYPE_SHARE = 2;

    @Override
    public void onReq(@Nullable BaseReq p0) {
        super.onReq(p0);
        finish();
    }

    @Override
    public void onResp(BaseResp resp) {
        super.onResp(resp);
        switch (resp.errCode) {
            case BaseResp.ErrCode.ERR_OK:
                if (resp.getType() == RETURN_MSG_TYPE_LOGIN) {
                    String code = ((SendAuth.Resp) resp).code;
                    String language = ((SendAuth.Resp) resp).lang;
                    if (MainApplication.weixinLogin == 1) {
                        EventBus.getDefault().post(new Event(CommonConstant.MessageFlag.SEND_URL_TO_WX_LOGIN, code, language));
                    } else if (MainApplication.weixinLogin == 2) {
                        EventBus.getDefault().post(new Event(CommonConstant.MessageFlag.SEND_URL_TO_WX_RSGISTER, code, language));
                    } else if (MainApplication.weixinLogin == 3) {
                        EventBus.getDefault().post(new Event(CommonConstant.MessageFlag.SEND_URL_TO_WX_BIND, code, language));
                    }
                } else if (resp.getType() == RETURN_MSG_TYPE_SHARE) {
                    EventBus.getDefault().post(new Event(CommonConstant.MessageFlag.SEND_URL_TO_WX_SUCCESS, "", ""));
                    EventBus.getDefault().post(new ShareCountEvent(true, "分享成功"));
                }
                break;
            case BaseResp.ErrCode.ERR_USER_CANCEL:
                EventBus.getDefault().post(new ShareCountEvent(false, "分享取消"));
                break;
            case BaseResp.ErrCode.ERR_AUTH_DENIED:
                EventBus.getDefault().post(new ShareCountEvent(false, "分享被拒"));
                break;
            case BaseResp.ErrCode.ERR_UNSUPPORT:
                EventBus.getDefault().post(new ShareCountEvent(false, "分享不被支持"));
                break;
            default:
                break;
        }

        finish();
    }

}
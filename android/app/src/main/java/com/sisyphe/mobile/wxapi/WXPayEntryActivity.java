package com.sisyphe.mobile.wxapi;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;

import com.chinaums.pppay.unify.UnifyPayPlugin;
import com.sisyphe.order.widget.pay.event.WXPayEvent;
import com.sisyphe.toolkit.CommonConstant;
import com.tencent.mm.opensdk.constants.ConstantsAPI;
import com.tencent.mm.opensdk.modelbase.BaseReq;
import com.tencent.mm.opensdk.modelbase.BaseResp;
import com.tencent.mm.opensdk.openapi.IWXAPI;
import com.tencent.mm.opensdk.openapi.IWXAPIEventHandler;
import com.tencent.mm.opensdk.openapi.WXAPIFactory;

import org.greenrobot.eventbus.EventBus;

/**
 * Created by Snow
 * on 2019/3/25  5:08 PM
 *
 * @author user
 */
public class WXPayEntryActivity extends Activity implements IWXAPIEventHandler {

    private IWXAPI api;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        api = WXAPIFactory.createWXAPI(WXPayEntryActivity.this, CommonConstant.WX_APP_ID);
        api.handleIntent(getIntent(), WXPayEntryActivity.this);
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        api.handleIntent(intent, WXPayEntryActivity.this);
    }

    @Override
    public void onReq(BaseReq req) {

    }


    @Override
    public void onResp(BaseResp resp) {
        if (resp.getType() == ConstantsAPI.COMMAND_PAY_BY_WX) {
            //0:成功，-1：错误，-2：用户取消
            if (resp.errCode == 0) {//支付成功
                WXPayEvent wxPayEvent = new WXPayEvent("1");
                EventBus.getDefault().post(wxPayEvent);
                finish();
            } else if (resp.errCode == -2) {//用户取消
                WXPayEvent wxPayEvent = new WXPayEvent("2");
                EventBus.getDefault().post(wxPayEvent);
                finish();
            } else {//错误
                WXPayEvent wxPayEvent = new WXPayEvent("3");
                EventBus.getDefault().post(wxPayEvent);
                finish();
            }
        } else {
            finish();
        }
    }
}


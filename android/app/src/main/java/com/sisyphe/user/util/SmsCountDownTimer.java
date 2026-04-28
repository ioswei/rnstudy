package com.sisyphe.user.util;

import android.os.CountDownTimer;


/**
 * 通用短信验证码（60秒）计时器
 */
public class SmsCountDownTimer {
    private CountDownTimer countDownTimer;
    private boolean isFinish = true;

    public void initCountDownTimer(CountDownTimerCallback callback) {
        if (!isFinish) {
            return;
        }
        countDownTimer = new CountDownTimer(60000, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                callback.onTick(millisUntilFinished / 1000);
            }

            @Override
            public void onFinish() {
                callback.onFinish();
                isFinish = true;
            }
        };
    }

    public void startCountDownTimer() {
        countDownTimer.start();
        isFinish = false;
    }

    public void endCountDownTimer() {
        countDownTimer.cancel();
        countDownTimer = null;
    }

    public void fastStartCountDownTimer(CountDownTimerCallback callback) {
        initCountDownTimer(callback);
        startCountDownTimer();
    }

    public interface CountDownTimerCallback {
        void onTick(long second);

        void onFinish();
    }

}

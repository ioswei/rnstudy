package com.sisyphe.order.widget.pay.event;

/**
 * com.sisyphe.mobile.event
 *
 * @author : Snow
 * @date : 2019-12-23 10:51
 */
public class WXPayEvent {

    private String type;

    public WXPayEvent(String type) {
        this.type = type;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }
}

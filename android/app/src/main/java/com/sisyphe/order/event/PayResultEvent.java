package com.sisyphe.order.event;

import com.sisyphe.gaea.entity.shoppingcart.ProductBean;

import java.util.List;

public class PayResultEvent {
    private List<ProductBean> productBeans;
    private boolean isRun = false;//是否已经执行，解决onEvent()重复执行的问题

    public PayResultEvent(List<ProductBean> productBeans) {
        this.productBeans = productBeans;
    }

    public List<ProductBean> getProductBeans() {
        return productBeans;
    }

    public void setProductBeans(List<ProductBean> productBeans) {
        this.productBeans = productBeans;
    }

    public boolean isRun() {
        return isRun;
    }

    public void setRun(boolean run) {
        isRun = run;
    }
}

package com.sisyphe.gaea.pojo.response;

/**
 * CancelOrderModel
 *
 * @author : Snow
 * @date : 2019-11-13 11:52
 */
public class CancelOrderModel {

    private String type;
    private String content;

    /**
     * 是否恢复到购物车
     */
    private boolean isRestore;

    public CancelOrderModel() {

    }

    public CancelOrderModel(String type, String content) {
        this.type = type;
        this.content = content;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public void setRestore(boolean isRestore){
        this.isRestore = isRestore;
    }

    public boolean isRestore() {
        return isRestore;
    }

    @Override
    public String toString() {
        return "CancelOrderModel{" +
                "type='" + type + '\'' +
                ", content='" + content + '\'' +
                '}';
    }
}

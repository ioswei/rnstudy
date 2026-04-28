package com.sisyphe.gaea.pojo.response;


import android.os.Parcel;
import android.os.Parcelable;

/**
 * GoodsListModel
 *
 * @author : Snow
 * @date : 2019-11-15 08:51
 */
public class GoodsListModel implements Parcelable {

    public static final Creator<GoodsListModel> CREATOR = new Creator<GoodsListModel>() {
        @Override
        public GoodsListModel createFromParcel(Parcel source) {
            return new GoodsListModel(source);
        }

        @Override
        public GoodsListModel[] newArray(int size) {
            return new GoodsListModel[size];
        }
    };
    private boolean isShow;
    private boolean isSelect;
    private String goodId;
    private String bookUrl;
    private String bookName;
    private String author;
    private String publisher;
    private String price;
    private String num;
    private String id;
    private String productCategoryId;
    private String productSynopsis;
    /**
     * 表示从详情还是确认订单页
     * 默认 false 订单页
     * true 详情页进入
     */
    private boolean isDetail;
    /**
     * 是否已经发起售后 0：没有发起售后 1：发起了售后
     */
    private String isSaleAfter;
    /**
     * 0:待处理 1：进行中 2：已完成 3：拒绝
     */
    private String saleAfterStatus;
    /**
     * 售后类型 0:退货 1：换货 2：退款
     */
    private String saleAfterType;
    /**
     * 0:正常订单 1：预售订单 2：换货订单
     */
    private String type;

    public GoodsListModel() {
    }

    protected GoodsListModel(Parcel in) {
        this.isShow = in.readByte() != 0;
        this.isSelect = in.readByte() != 0;
        this.goodId = in.readString();
        this.bookUrl = in.readString();
        this.bookName = in.readString();
        this.author = in.readString();
        this.publisher = in.readString();
        this.price = in.readString();
        this.num = in.readString();
        this.id = in.readString();
        this.isDetail = in.readByte() != 0;
        this.isSaleAfter = in.readString();
        this.saleAfterStatus = in.readString();
        this.saleAfterType = in.readString();
        this.type = in.readString();
        this.productCategoryId = in.readString();
        this.productSynopsis = in.readString();
    }

    public String getProductSynopsis() {
        return productSynopsis;
    }

    public void setProductSynopsis(String productSynopsis) {
        this.productSynopsis = productSynopsis;
    }

    public String getProductCategoryId() {
        return productCategoryId;
    }

    public void setProductCategoryId(String productCategoryId) {
        this.productCategoryId = productCategoryId;
    }

    public String getIsSaleAfter() {
        return isSaleAfter;
    }

    public void setIsSaleAfter(String isSaleAfter) {
        this.isSaleAfter = isSaleAfter;
    }

    public boolean isShow() {
        return isShow;
    }

    public void setShow(boolean show) {
        isShow = show;
    }

    public boolean isSelect() {
        return isSelect;
    }

    public void setSelect(boolean select) {
        isSelect = select;
    }

    public boolean isDetail() {
        return isDetail;
    }

    public void setDetail(boolean detail) {
        isDetail = detail;
    }

    public String getGoodId() {
        return goodId;
    }

    public void setGoodId(String goodId) {
        this.goodId = goodId;
    }

    public String getBookUrl() {
        return bookUrl;
    }

    public void setBookUrl(String bookUrl) {
        this.bookUrl = bookUrl;
    }

    public String getBookName() {
        return bookName;
    }

    public void setBookName(String bookName) {
        this.bookName = bookName;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getPublisher() {
        return publisher;
    }

    public void setPublisher(String publisher) {
        this.publisher = publisher;
    }

    public String getPrice() {
        return price;
    }

    public void setPrice(String price) {
        this.price = price;
    }

    public String getNum() {
        return num;
    }

    public void setNum(String num) {
        this.num = num;
    }

    public String isSaleAfter() {
        return isSaleAfter;
    }

    public void setSaleAfter(String saleAfter) {
        isSaleAfter = saleAfter;
    }

    public String getSaleAfterStatus() {
        return saleAfterStatus;
    }

    public void setSaleAfterStatus(String saleAfterStatus) {
        this.saleAfterStatus = saleAfterStatus;
    }

    public String getSaleAfterType() {
        return saleAfterType;
    }

    public void setSaleAfterType(String saleAfterType) {
        this.saleAfterType = saleAfterType;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    @Override
    public String toString() {
        return "GoodsListModel{" +
                "isShow=" + isShow +
                ", isSelect=" + isSelect +
                ", goodId='" + goodId + '\'' +
                ", bookUrl='" + bookUrl + '\'' +
                ", bookName='" + bookName + '\'' +
                ", author='" + author + '\'' +
                ", publisher='" + publisher + '\'' +
                ", price='" + price + '\'' +
                ", num='" + num + '\'' +
                ", isDetail=" + isDetail +
                ", isSaleAfter='" + isSaleAfter + '\'' +
                ", saleAfterStatus='" + saleAfterStatus + '\'' +
                ", saleAfterType='" + saleAfterType + '\'' +
                ", type='" + type + '\'' +
                '}';
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeByte(this.isShow ? (byte) 1 : (byte) 0);
        dest.writeByte(this.isSelect ? (byte) 1 : (byte) 0);
        dest.writeString(this.goodId);
        dest.writeString(this.bookUrl);
        dest.writeString(this.bookName);
        dest.writeString(this.author);
        dest.writeString(this.publisher);
        dest.writeString(this.price);
        dest.writeString(this.num);
        dest.writeString(this.id);
        dest.writeByte(this.isDetail ? (byte) 1 : (byte) 0);
        dest.writeString(this.isSaleAfter);
        dest.writeString(this.saleAfterStatus);
        dest.writeString(this.saleAfterType);
        dest.writeString(this.type);
        dest.writeString(this.productCategoryId);
        dest.writeString(this.productSynopsis);
    }
}

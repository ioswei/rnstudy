/**
 * Native 路由表
 */
const Router = {
  /**
   * 通用 ReactNative 容器
   */
  reactNativeContainer: "v1/app/reactNative",

  /**
   * 通用 WebView 容器
   */
  webContainer: "v1/app/website",

  /**
   * 帮助与反馈
   */
  feedback: "v1/standard/setting/helperRouteCompose",

  /**
   * 公司证照
   */
  license: "v1/user/license",

  /**
   * 个人信息下载
   */
  personalDownload: "v1/user/personalMaterialDownload",

  /**
   * 个人资料
   */
  personalMaterial: "v1/user/personalMaterial",

  /**
   * 设备信息
   */
  deviceInfo: "v1/user/deviceInfo",

  /**
   * 实名认证
   */
  realName: "v1/user/realName",

  /**
   * 修改密码
   */
  modifyPassword: "v1/user/modifyPassword",

  /**
   * 修改手机号
   */
  modifyMobile: "v1/user/modifyPhone",

  /**
   * 积分商品列表
   */
  integralProduct: "v1/app/integralProductList",

  /**
   * 积分商品详情
   * productCode String
   * productType String
   * ruleId Int
   * productName  String
   */
  integralProductDetails: "v1/user/vipIntegralCouponDetail",

  /**
   * login
   */
  login: "v1/login/login",

  /**
   * 设置页面
   */
  settings: "v1/app/reactNative",
  /**
   * 我的页面
   */
  userHome: "v1/app/reactNative",
  /**
   * 消息通知
   */
  messageNotify: "v1/app/messageNotify",
  /**
   * 会员码
   */
  userCode: "v1/user/userCode",
  /**
   * 会员积分
   */
  vipIntegral: "v1/user/vipIntegral",
  /**
   * 优惠券列表
   */
  couponList: "v1/user/couponList",
  /**
   * 卡包
   */
  cardpackages: "v1/user/cardpackages",
  /**
   * 订单详情
   */
  orderList: "v1/order/orderList",
  /**
   * 售后订单详情
   */
  afterSaleOrderList: "v1/order/afterSaleOrderList",
  /**
   * 我的收藏
   */
  myFavoritesList: "v1/user/myFavoritesList",
  /**
   * 浏览历史
   */
  myFootprint: "v1/market/myFootprint",
  /**
   * 收货地址
   */
  addressManager: "v1/user/addressManager",
  /**
   * 文化活动
   */
  myCultureList: "v1/culture/myCultureList",
  /**
   * 点赞评论
   */
  thumbUpComments: "v1/user/thumbUpComments",
  /**
   * 我的勋章
   */
  userMedal: "v1/user/userMedal",
  /**
   * 门店找书
   */
  findBook: "v1/mirror/findBook",
  /**
   *  客服
   */
  customerService: "v1/framework/customerService",
  /**
   * 附近门店
   */
  localStores: "v1/app/storeIndex",
  /**
   *   个人主页
   */
  userInfo: "v1/user/userInfo",
  /**
   *   账号安全
   */
  accountSecurity: "v1/user/accountSecurity",
  /**
   *   隐私设置
   */
  settingPrivacy: "v1/user/settingPrivacy",
  /**
   *   通用设置
   */
  settingGeneral: "v1/user/settingGeneral",
  /**
   *   帮助与反馈
   */
  helperRouteCompose: "v1/standard/setting/helperRouteCompose",
  /**
   *   去给好评
   */
  rating: "v1/app/rating",
  /**
   *   关于我们
   */
  aboutUs: "v1/user/aboutUs",
  /**
   *   批量采购
   */
  bulkPurchase: "v1/web/bulkPurchase",

  /**
   * android 批量采购
   */
  bulkPurchaseAndroid: "v1/app/activityWeb",
  /**
   * placeholder。占位使用，不能跳转。
   */
  placeholder: "v1/placeholder",
};

export default Router;

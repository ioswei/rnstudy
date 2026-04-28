package com.sisyphe.toolkit


object Router {

    object ActivityScope {

        const val webContainer = "/web/webContainer"

        /**
         * RN 索引页
         */
        const val reactIndexActivity = "/app/reactIndex"

        /**
         * 门店首页
         */
        const val STORE_INDEX_ACTIVITY = "/app/storeIndex"

        /**
         * 逛店首页
         */
        const val storeAroundActivity = "/app/shopAround"

        /**
         * 逛店Ai首页
         */
        const val storeAroundAiActivity = "/app/shopAroundAi"

        /**
         * ai荐书
         */
        const val shopAroundAiRecommendationActivity = "/app/shopAroundAiRecommendationActivity"

        /**
         * 逛店首页
         */
        const val storeAroundCouponActivity = "/app/shopAroundCoupon"

        /**
         * 重磅推荐
         */
        const val shopAroundHeavyRecommendActivity = "/app/shopAroundHeavyRecommendActivity"

        /**
         * 逛店详情
         */
        const val storeAroundDetailActivity = "/app/shopAroundDetail"
        /**
         * 逛店会员码
         */
        const val storeAroundMemberShipActivity = "/app/storeAroundMemberShipActivity"

        /**
         * 逛店营销活动搜索
         */
        const val storeAroundDetailSearch= "/app/storeAroundDetailSearch"

        /**
         * 本店优惠
         */
        const val shopAroundDiscountsActivity = "/app/shopAroundDiscountsActivity"

        /**
         * 主推商品
         */
        const val mainPushGoodsActivity = "/app/mainPushGoodsActivity"

        /**
         * 普通门店全部分类
         */
        const val storeCategoryActivity = "/mirror/storeCategory"

        /**
         * 概念店全部分类
         */
        const val winWillStoreCategoryActivity = "/mirror/winWillStoreCategory"

        /**
         * 登录提示
         */
        const val loginTips = "/framework/tips"

        /**
         * 空白跳转中间界面
         */
        const val injectCommon = "/framework/injectCommon"

        /**
         * 首页
         */
        const val MAIN_ACTIVITY = "/app/main"

        /**
         * 选择门店
         */
        const val chooseBookForRn = "/mirror/findBook"

        /**
         * 实名认证
         */
        const val realNameForRn = "/user/realNameForRn"

        /**
         * 书单详情
         */
        const val bookListDetail = "/read/detail"

        /**
         * 视频详情
         */
        const val videoDetail = "/read/videoDetail"

        /**
         * 新书（新品速递）
         */
        const val newBookActivity = "/read/newBook"

        /**
         * 扫描-补充图书资料
         */
        const val scanAddBookInfoActivity = "/scan/scanAddBookInfo"

        /**
         * 扫描-非指定类型
         */
        const val scanNonSpecifiedTypeActivity = "/scan/scanNonSpecifiedType"

        /**
         * 扫描-补充图书资料-提交成功
         */
        const val scanAddBookInfoSuccessActivity = "/scan/scanAddBookInfoSuccess"

        /**
         * 新版购物车
         */
        const val shoppingCart = "/order/shoppingCart"

        /**
         * website
         */
        const val websiteAct = "/app/website"

        /**
         * 年度榜单活动
         */
        const val topActivityWebViewActivity = "/read/topActivityWebView"

        /**
         * 新搜索-171版本
         */
        const val searchNewActivity = "/search/searchNew"

        /**
         * 文章分类（书单分类+专栏分类）
         */
        const val categoryToArticleAct = "/read/ArticleCategory"

        /**
         * 原生阅历
         */
        const val calendarActivity = "/read/NativeCalendar"

        /**
         * 阅历龙字成就页面
         */
        @Deprecated(
            message = "龙字签到页面于2024年12月31日废弃，2025年将启用新签到页面",
            replaceWith = ReplaceWith(
                expression = "CALENDAR_ACHIEVEMENT_ACTIVITY",
                imports = arrayOf("com.sisyphe.toolkit.Router")
            ),
            level = DeprecationLevel.WARNING
        )
        const val calendarDragonWordAchievementActivity = "/read/calendarDragonWordAchievement"

        /**
         * 签到送积分页面
         */
        const val CALENDAR_ACHIEVEMENT_ACTIVITY = "/read/calendarAchievement"

        /**
         * 龙字点亮记录
         */
        const val CALENDAR_DRAGON_WORD_ACHIEVEMENT_HISTORY_ACTIVITY = "/read/CalendarDragonWordAchievementHistory"

        /**
         * 新版主题找书
         */
        const val themeBookSearchAnimActivity = "/market/themeBookSearchAnim"

        /**
         * 新版主题找书主题列表页
         */
        const val ThemeSearchBookThemeListActivity = "/market/ThemeSearchBookThemeList"

        /**
         * 商城分类-分类详情
         */
        const val marketHomeCategoryDetail = "/market/marketHomeCategoryDetail"

        /**
         * 优惠券
         */
        const val couponListActivity = "/user/couponList"

        /**
         * 兑换优惠券
         */
        const val exchangeCouponActivity = "/user/exchangeCoupon"

        /**
         * 赠送优惠券
         */
        const val couponGiveActivity = "/user/couponGive"

        /**
         * 会员码
         */
        const val userCode = "/user/userCode"

        /**
         * 勋章
         */
        const val userMedalAct = "/user/userMedal"

        /**
         * 我的收藏列表
         */
        const val myFavoritesList = "/user/myFavoritesList"

        /**
         * 地址管理
         */
        const val addressManagerAct = "/user/addressManager"

        /**
         * 地址管理
         */
        const val addressNewAct = "/user/addressNew"

        /**
         * 个人信息
         */
        const val userInfoAct = "/user/userInfo"

        /**
         * 个人信息（注册）
         */
        const val userInfoRegisterAct = "/user/userInfoRegister"

        /**
         * 修改个人简介 For Compose
         */
        const val modifyPersonalIntroduceForCompose = "/user/modifyPersonalIntroduce"

        /**
         * 修改密码 For Compose
         */
        const val MODIFY_PASSWORD_FOR_COMPOSE = "/user/modifyPassword"

        /**
         * 校验原手机号 For Compose
         */
        const val checkOriginPhoneForCompose = "/user/checkOriginPhone"

        /**
         * 修改手机号 For Compose
         */
        const val modifyPhoneForCompose = "/user/modifyPhone"

        /**
         * 个人隐私设置
         */
        const val settingPrivacyAct = "/user/settingPrivacy"

        /**
         * 通用设置
         */
        const val settingGeneralAct = "/user/settingGeneral"

        /**
         * 视频自动播放设置
         */
        const val settingGeneralVideoNetworkAct = "/user/settingGeneralVideoNetwork"

        /**
         * 账号安全 For Compose
         */
        const val accountSecurityForCompose = "/user/accountSecurity"

        /**
         * 举报用户
         */
        const val reportUser = "/user/setting/reportUser"

        /**
         * 意见反馈 For Compose
         */
        const val feedBackForCompose = "/user/feedback"

        /**
         * 关于我们 For Compose
         */
        const val aboutUsForCompose = "/user/aboutUs"

        /**
         * 头像预览
         */
        const val avatarPreAct = "/vip/setting/avatarPre"

        /**
         * 更新昵称
         */
        const val updateNickNameAct = "/user/updateNickName"

        /**
         * 我的赠送记录
         */
        const val giftRecord = "/user/giftRecord"

        /**
         * 客服页面
         */
        const val sobotChatActivity = "/framework/customerService"


        /**
         * 购物车动画
         */
        const val shoppingCardAnimActivity = "/framework/ShoppingCardAnimActivity"

        /**
         * 赠品详情
         */
        const val productDetailWithGifts = "/market/productDetail/gifts"

        /**
         * 商品活动详情
         */
        const val goodsPreferentialDetailActivity = "/market/goodsPreferentialDetail"

        /**
         * 显示图片
         */
        const val showPic = "/market/showPic"

        /**
         * 订单列表
         */
        const val orderListActivity = "/order/orderList"

        /**
         * 订单搜索
         */
        const val orderListSearchActivity = "/order/orderListSearch"

        /**
         * 线上订单详情
         */
        const val onlineOrderDetailActivity = "/order/onlineOrderDetail"

        /**
         * 积分订单详情
         */
        const val integralOrderDetailActivity = "/app/integralOrderDetail"

        /**
         * 积分兑换结果页
         */
        const val integralOrderResultActivity = "/app/integralOrderResult"

        /**
         * 线下订单详情
         */
        const val offlineOrderDetailActivity = "/order/offlineOrderDetail"

        /**
         * 订单物流列表
         */
        const val orderLogisticsList = "/order/orderLogisticsList"

        /**
         * 订单物流详情
         */
        const val orderLogisticsDetailNew = "/order/orderLogisticsDetail"

        /**
         * 线上售后订单详情
         */
        const val onlineAfterSaleOrderDetail = "/order/onlineAfterSaleOrderDetail"

        /**
         * 线下售后订单详情
         */
        const val offlineAfterSaleOrderDetail = "/order/offlineAfterSaleOrderDetail"

        /**
         * 售后申请页
         */
        const val applyAfterSale = "/order/applyAfterSale"

        /**
         * 售后商品选择页
         */
        const val applyAfterSaleList = "/order/applyAfterSaleList"

        /**
         * 批量收货-选择商品
         */
        const val applyAfterSaleMoreProduct = "/order/applyAfterSaleMoreProduct"

        /**
         * 线上订单售后记录列表（某一订单）
         */
        const val onlineAfterSaleOrderRecordList = "/order/onlineAfterSaleOrderRecordList"

        /**
         * 线下订单售后记录列表
         */
        const val offlineAfterSaleOrderRecordList = "/order/offlineAfterSaleOrderRecordList"

        /**
         * 申请售后寄回商品页
         */
        const val applyAfterSalePostBack = "/order/applyAfterSalePostBack"

        /**
         * 申请售后确认页
         */
        const val applyAfterSaleConfirm = "/order/applyAfterSaleConfirm"

        /**
         * 购物车-确认订单V2
         */
        const val confirmOrderNewAct = "/order/ConfirmOrder"

        /**
         * 积分订单确认页
         */
        const val integralOrderConfirm = "/app/integralOrderConfirm"

        /**
         * 积分兑换商品售后列表
         */
        const val integralAfterSaleListActivity = "/app/integralAfterSaleListActivity"

        /**
         * 购物车-商品预览
         */
        const val productPreviewAct = "/order/productPreview"

        /**
         * 批量售后-商品预览
         */
        const val afterSaleProductPreviewAct = "/order/afterSaleProductPreview"

        /**
         * 购物车-订单支付结果
         */
        const val orderPayResultAct = "/order/OrderPayResult"

        /**
         * 购物车-订单收银台
         */
        const val orderPayCashierAct = "/order/OrderCashier"

        /**
         * 购物车-订单空白收银台
         */
        const val emptyOrderPayCashierAct = "/order/EmptyOrderCashier"

        /**
         * 全部分类列表(主列表)
         */
        const val allCategorys = "/market/AllCategoryToMain"

        /**
         * 商品分类列表
         */
        const val productCategoryList = "/market/productCategoryList"

        /**
         * 多作者弹窗
         */
        const val authorListSheet = "/market/authorListSheet"

        /**
         * 人气新品商品列表
         */
        const val newBookProductList = "/market/newBookProductList"

        /**
         * 推荐好物、最新上架、限时特惠、角落好书
         */
        const val productList = "/market/productList"

        /**
         * 商品分组
         */
        const val groupProductList = "/market/groupProductList"

        /**
         * 帮助与反馈
         */
        const val helperRouteCompose = "/standard/setting/helperRouteCompose"

        /**
         * 注销账号须知页面
         */
        const val logoutProtocol = "/user/logoutProtocol"

        /**
         * 注销账号（入参清单）
         */
        const val logoutAccount2Assets = "/user/logoutAccount2Assets"

        /**
         * 注销挽留页
         */
        const val logoutAccount2Retain = "/user/logoutAccount2Retain"

        /**
         * 注销原因页
         */
        const val logoutAccount2Reason = "/user/logoutAccount2Reason"

        /**
         * 注销成功页
         */
        const val logoutAccount2Successfully = "/user/logoutAccount2Successfully"

        /**
         * 营业执照|公司证照
         */
        const val licenseAct = "/user/license"

        /**
         * 消息通知
         */
        const val messageNotify = "/app/messageNotify"

        /**
         * 通知页面
         */
        const val noticeActivity = "/message/notice"

        /**
         * 大图浏览
         */
        const val previewActivity = "/message/preview"

        /**
         * 文化活动详情
         */
        const val cultureDetail = "/culture/cultureDetail"

        /**
         * 文化活动回顾照片预览
         */
        const val culturePreviewGalleryPreviewForCompose = "/culture/culturePreviewGalleryPreviewForCompose"

        /**
         * 实名须知
         */
        const val cultureRealNameRule = "/culture/realNameRule"

        /**
         * 文化活动集合
         */
        const val cultureSessionDetail = "/culture/cultureSessionDetail"

        /**
         * 文化活动报名人信息页面
         */
        const val cultureApplicantInfoActivity = "/culture/cultureApplicantInfo"

        /**
         * 我的报名人管理列表
         */
        const val myApplicantList = "/culture/myApplicantList"

        /**
         * 文化活动报名成功
         */
        const val cultureApplySuccess = "/culture/cultureApplySuccess"

        /**
         * 我的文化活动列表
         */
        const val myCultureList = "/culture/myCultureList"

        /**
         * 日历文化活动列表
         */
        const val calendarCultureList = "/culture/calendarCultureList"

        /**
         * 地区文化活动列表
         */
        const val areaCultureList = "/culture/areaCultureList"

        /**
         * 文化活动列表
         */
        const val cultureList = "/culture/cultureList"

        /**
         * 阅历福利彩蛋领取记录列表页面
         */
        const val calendarEasterEggRecordListActivity = "/read/calendarEasterEggRecordList"

        /**
         * 评论与赞
         */
        const val commentAndPraiseActivity = "/message/commentAndPraise"

        /**
         * 评论--所有评论列表页面
         */
        const val allCommentsX = "/comments/allCommentsX"

        /**
         * 评论--单条评论详情页面
         */
        const val oneCommentX = "/comments/oneCommentX"

        /**
         * 会员积分
         */
        const val vipIntegral = "/user/vipIntegral"

        /**
         * 积分抽奖
         */
        const val integralLuckyDraw = "/user/integralLuckyDraw"

        /**
         * 积分兑换记录
         */
        const val vipIntegralRecordConversion = "/user/vipIntegralRecordConversion"

        /**
         * 积分兑换详情
         */
        const val vipIntegralCouponDetail = "/user/vipIntegralCouponDetail"

        /**
         * 积分兑换成功详情
         */
        const val vipIntegralSuccessfullyDetail = "/user/vipIntegralSuccessfullyDetail"

        /**
         * 会员积分明细记录
         */
        const val vipIntegralList = "/user/vipIntegralList"

        /**
         * 门店查询
         */
        const val shopSearch = "/im/shopSearch"

        /**
         * 发票查询
         */
        const val receiptSearch = "/order/receiptSearch"

        /**
         * 城市列表
         */
        const val citySearch = "/im/citySearch"

        /**
         * 点赞与评论
         */
        const val thumbUpComments = "/user/thumbUpComments"

        /**
         * 我的关注
         */
        const val personalFollow = "/user/personalFollow"

        /**
         * 新售后订单页
         */
        const val afterSaleOrderList = "/order/afterSaleOrderList"

        /**
         * 镜像店详情错误页
         */
        const val mirrorStoreDetailError = "/mirror/mirrorStroeDetailError"

        /**
         * 问闻书店-天地千问
         */
        const val winWillQuestion = "/mirror/winWillQuestion"

        /**
         * 镜像店-问闻书店-介绍页
         */
        const val winWillIntroduction = "/mirror/winWillIntroduction"

        /**
         * 设计者说
         */
        const val winWillTalk = "/mirror/winWillTalk"

        /**
         * 问闻书店-热门主题
         */
        const val winWillHotTheme = "/mirror/winWillHotTheme"

        /**
         * 问闻书店-新品上架
         */
        const val winWillNewBook = "/mirror/winWillNewBook"

        /**
         * 问闻书店-不二生活
         */
        const val winWillBookArt = "/mirror/winWillBookArt"

        /**
         * 问闻书店-特色专区
         */
        const val winWillFeature = "/mirror/winWillFeature"

        /**
         * 问闻书店-热门主题-标签
         */
        const val winWillHotThemeTag = "/mirror/winWillHotThemeTag"

        /**
         * 问闻书店-十大主题
         */
        const val winWillTenTheme = "/mirror/winWillTenTheme"

        /**
         * 镜像店-问闻书店-商品列表
         */
        const val mirrorWinWillProducts = "/mirror/winWillProducts"

        /**
         * 镜像店-标准店+问闻书店-全部分类
         */
        const val mirrorWinWillCategory = "/mirror/mirrorWinWillCategory"

        /**
         * 镜像店-全部分类
         */
        const val mirrorAllCategory = "/mirror/allCategory"

        /**
         * 镜像店-商品列表
         */
        const val mirrorGoodsList = "/mirror/goodsList"

        /**
         * 镜像店-区域商品列表
         */
        const val areaMirrorGoodsList = "/mirror/areaGoodsList"

        /**
         * 镜像店-搜索商品
         */
        const val mirrorSearchGoods = "/mirror/searchGoods"

        /**
         * 镜像店-搜索门店
         */
        const val mirrorSearchStore = "/mirror/searchStore"

        /**
         * 镜像店-搜索商品结果
         */
        const val mirrorSearchGoodsResult = "/mirror/searchGoodsResult"

        /**
         * 榜单首页
         */
        const val brandHomeActivity = "/market/brandHome"

        /**
         * 热门关注榜单详情
         */
        const val hotBrandDetailActivity = "/market/hotBrandDetail"

        /**
         * 新书榜单详情
         */
        const val newBookBrandDetailActivity = "/market/newBookBrandDetail"

        /**
         * 分类榜单详情
         */
        const val categoryBrandDetailActivity = "/market/categoryBrandDetail"

        /**
         * 主题榜单详情
         */
        const val themeBrandDetailActivity = "/market/themeBrandDetail"

        /**
         * 年度榜单详情
         */
        const val annualBrandDetailActivity = "/market/annualBrandDetail"

        /**
         * 镜像店店铺首页
         */
        const val mirrorStoreHome = "/mirror/mirrorStoreHome"

        /**
         * 问闻书店首页
         */
        const val winWillStoreHome = "/mirror/winWillStoreHome"

        /**
         * 作者详情页
         */
        const val authorDetail = "/account/authorDetail"

        /**
         * 作者图书列表页
         */
        const val authorGoods = "/account/authorGoods"

        /**
         * 上海世茂店
         */
        const val travelStoreHome = "/mirror/travelStoreHome"

        /**
         * 室内地图-展示商品
         */
        const val indoorMapShowActivity = "/indoor/indoorMapShow"

        /**
         * 室内地图-搜索商品
         */
        const val indoorMapSearchActivity = "/indoor/indoorMapSearch"

        /**
         * 个人信息查询
         */
        const val personalInfoCheck = "/user/personalInfoCheck"

        /**
         * 个人信息下载
         */
        const val personalMaterialDownload = "/user/personalMaterialDownload"

        /**
         * 个人资料
         */
        const val personalMaterial = "/user/personalMaterial"

        /**
         * 设备信息
         */
        const val deviceInfo = "/user/deviceInfo"

        /**
         * 发票列表
         */
        const val invoiceList = "/order/invoiceList"

        /**
         * 发票预览页
         */
        const val invoicePreview = "/order/invoicePreview"


        /**
         * 储值卡-我的卡包
         */
        const val cardPackages = "/user/cardpackages"

        /**
         * 储值卡-我的卡包-亲情卡赠送记录
         */
        const val familyCardRecord = "/user/familyCardRecord"

        /**
         * 储值卡-已购电子卡
         */
        const val eCardPurchased = "/user/eCardPurchased"

        /**
         * 我的抽奖记录
         */
        const val luckyDrawRecordsActivity = "/user/LuckyDrawRecords"

        /**
         * 储值卡-详情
         */
        const val cardDetails = "/user/cardDetails"

        /**
         * 储值卡-亲情卡详情
         */
        const val familyCardDetails = "/user/familyCardDetails"

        /**
         * 实名认证页
         */
        const val realNameAuthorizationForCompose = "/user/realNameAuthorizationForCompose"

        /**
         * 实名认证删除确认页
         */
        const val realNameAuthorizationDeleteConfirmActivity = "/user/realNameAuthorizationDeleteConfirm"

        /**
         * 储值卡-操作记录查询
         */
        const val cardOperationLog = "/user/cardOperationLog"

        /**
         * 储值卡-亲情卡操作记录查询
         */
        const val familyCardOperationLog = "/user/familyCardOperationLog"

        /**
         * 我的足迹
         */
        const val myFootprintActivity = "/market/myFootprint"

        /**
         * 少儿馆榜单列表
         */
        const val childrenHallBrandListActivity = "/market/childrenHallBrandList"

        /**
         * 少儿馆榜单商品列表
         */
        const val childrenHallBrandProductListActivity = "/market/childrenHallBrandProductList"

        /**
         * 新版商品详情页（包含图书和文创）
         */
        const val COMMODITY_MATERIAL_ACTIVITY = "/app/commodityMaterial"

        /**
         * 活动链接
         */
        const val activityWebActivity = "/app/activityWeb"

        /**
         * 少儿馆搜索
         */
        const val searchChildrenActivity = "/market/SearchChildren"

        /**
         * 少儿（馆）分类
         */
        const val childrenCategoryActivity = "/market/childrenCategory"

        /**
         * 少儿（馆）分类商品列表
         */
        const val childrenCategoryProductListActivity = "/market/childrenCategoryProductList"

        /**
         * 少儿馆首页精选系列商品列表页
         */
        const val childrenGoodsListActivity = "/market/childrenGoodsList"

        /**
         * 书摘、书摘、动态书单、阅读瞬间详情
         */
        const val bookExtractActivity = "/read/bookExtract"

        /**
         * 本书其他版本
         */
        const val otherVersionBookListActivity = "/market/OtherVersionBookList"

        /**
         * 出版社商品搜索
         */
        const val pressProductActivity = "/search/pressProduct"

        /**
         * 线下订单电子小票预览
         */
        const val offlineDetailTicketPreviewActivity = "/order/offlineDetailTicketPreview"

        /**
         * 选规格赠品列表
         */
        const val giftsListActivity = "/market/giftsList"

        /**
         * 通用馆
         */
        const val normalMuseumActivity = "/market/NormalMuseum"

        /**
         * 文创榜单
         */
        const val culturalMuseumBrandDetailActivity = "/market/culturalMuseumBrandDetail"

        /**
         * 文创重点推荐列表
         */
        const val culturalMuseumImportantActivity = "/market/culturalMuseumImportant"

        /**
         * 更新拦截页面
         */
        const val updateInterceptorDialogActivity = "/user/updateInterceptorDialog"

        /**
         * 文创馆
         */
        const val culturalMuseumActivity = "/market/CulturalMuseum"

        /**
         * 童书馆
         */
        const val CHILDREN_BOOK_ACTIVITY = "/market/childrenHall"

        /**
         * 动漫馆
         */
        const val animeDetailActivity = "/market/animeDetail"

        /**
         * 动漫馆活动
         */
        const val animeDoingsActivity = "/market/animeDoings"

        /**
         * 找相似
         */
        const val similarityActivity = "/app/similarity"

        /**
         * ai 历史记录
         */
        const val aiMessageHistoryActivity = "/app/AiMessageHistoryActivity"

        /**
         * ai 主页面
         */
        const val aiConversationActivity = "/app/AiConversationActivity"

        /**
         * 重磅聚合页
         */
        const val heavyAggregateActivity = "/market/heavyAggregate"

        /**
         * 需要登录校验路由
         */
        val loginMap = arrayListOf<String>()

        val realNameMap = arrayListOf<String>()

        init {
            loginMap.add(shoppingCart)
            loginMap.add(userInfoAct)
            loginMap.add(couponListActivity)
            loginMap.add(exchangeCouponActivity)
            loginMap.add(addressManagerAct)
            loginMap.add(accountSecurityForCompose)
            loginMap.add(cultureApplicantInfoActivity)
            loginMap.add(cultureApplySuccess)
            loginMap.add(myCultureList)
            loginMap.add(orderListActivity)
            loginMap.add(onlineAfterSaleOrderDetail)
            loginMap.add(applyAfterSale)
            loginMap.add(messageNotify)
            loginMap.add(afterSaleOrderList)
            loginMap.add(realNameAuthorizationForCompose)
            loginMap.add(myFootprintActivity)
            loginMap.add(cardDetails)
            loginMap.add(eCardPurchased)
            loginMap.add(vipIntegral)
            loginMap.add(integralLuckyDraw)
            loginMap.add(luckyDrawRecordsActivity)
            loginMap.add(userMedalAct)
            loginMap.add(myFavoritesList)
            loginMap.add(modifyPersonalIntroduceForCompose)
            loginMap.add(MODIFY_PASSWORD_FOR_COMPOSE)
            loginMap.add(checkOriginPhoneForCompose)
            loginMap.add(userCode)
            loginMap.add(cardPackages)
            loginMap.add(sobotChatActivity)
            loginMap.add(CALENDAR_ACHIEVEMENT_ACTIVITY)
            realNameMap.add(cardPackages)
        }
    }

    object FragmentScope {

        /**
         * 商城Fragment
         */
        const val marketIndexFragment = "/market/indexMarketFragment"

        /**
         * 文创馆Fragment
         */
        const val marketCulturalFragment = "/market/marketCulturalFragment"

        /**
         * 新首页
         */
        const val MAIN_FRAGMENT = "/app/mainFragment"

        /**
         * 文创馆-更多推荐
         */
        const val culturalMuseumRecommendFragment = "/market/culturalMuseumRecommendFragment"

        /**
         * 商城首页-大家都在看（热词搜索）
         */
        const val hotWordsFragment = "/market/hotWordsFragment"

        /**
         * 聚焦首页文化活动
         */
        const val focusIndexCultureFragment = "/culture/focusIndexCultureFragment"

        /**
         * 购物车
         */
        const val shoppingCartFragment = "/order/shoppingCartFragment"

        /**
         * 线上订单列表（父页面）
         */
        const val onlineOrderListParentFragment = "/order/onlineOrderListParentFragment"

        /**
         * 线上订单列表（子页面）
         */
        const val onlineOrderListFragment = "/order/onlineOrderListFragment"

        /**
         * 线上售后订单列表（父页面）
         */
        const val onlineAfterSaleOrderListParentFragment = "/order/onlineAfterSaleOrderListParentFragment"

        /**
         * 线下订单列表
         */
        const val offlineOrderListFragment = "/order/offlineOrderListFragment"

        /**
         * 线下售后订单列表
         */
        const val offlineAfterSaleOrderListFragment = "/order/offlineAfterSaleOrderListFragment"

        /**
         * 售后订单列表（子页面）
         */
        const val onlineAfterSaleOrderListFragment = "/order/onlineAfterSaleOrderListFragment"

        /**
         * 商品详情 Banner 图片
         */
        const val productDetailBannerImageFragment = "/market/productDetailBannerImageFragment"

        /**
         * 商品详情 Banner 视频
         */
        const val productDetailBannerVideoFragment = "/market/productDetailBannerVideoFragment"

        /**
         * 商品 Banner 图片
         */
        const val productBannerImageFragment = "/market/productBannerImageFragment"

        /**
         * 商品 Banner 视频
         */
        const val productBannerVideoFragment = "/market/productBannerVideoFragment"

        /**
         * 少儿馆图书详情Banner视频播放页面
         */
        const val childrenBookBannerVideoFragment = "/market/childrenBookBannerVideoFragment"

        /**
         * 展示图片 - 图片
         */
        const val showPicImageFragment = "/market/showPicImageFragment"

        /**
         * 展示图片 - 视频
         */
        const val showPicVideoFragment = "/market/showPicVideoFragment"

        /**
         * 展示图片2 - 图片
         */
        const val showPicImageTwoFragment = "/market/showPicImageTwoFragment"

        /**
         * 展示图片2 - 视频
         */
        const val showPicVideoTwoFragment = "/market/showPicVideoTwoFragment"

        /**
         * 我的收藏视频Fragment
         */
        const val myVideoListFragment = "/user/myVideoListFragment"

        /**
         * 我的点赞
         */
        const val myThumbUpFragment = "/user/myThumbUpFragment"

        /**
         * 我的收藏商品Fragment
         */
        const val myProductListFragment = "/user/myProductListFragment"

        /**
         * 我的收藏文化活动Fragment
         */
        const val myCultureListFragment = "/culture/myCultureListFragment"

        /**
         * 我的评论Fragment
         */
        const val myCommentFragment = "/user/myCommentFragment"

        /**
         * 发票状态订单
         */
        const val invoicedFragment = "/order/invoicedFragment"

        /**
         * 我的点赞-评论点赞
         */
        const val personalFabulousCommentFragment = "/user/personalFabulousCommentFragment"

        /**
         * 我的关注
         */
        const val personalFollowFragment = "/user/personalFollowFragment"

        /**
         * 会员积分明细fragment
         */
        const val vipIntegralAll = "/user/vipIntegralAll"
        const val vipIntegralGet = "/user/vipIntegralGet"
        const val vipIntegralCost = "/user/vipIntegralCost"
        const val vipIntegralPast = "/user/vipIntegralPast"

        /**
         * 评论与赞
         */
        const val commentFragment = "/message/commentFragment"

        /**
         * 私信查看大图
         */
        const val preViewFragment = "/message/preViewFragment"

        /**
         * 门店首页
         */
        const val STORE_INDEX_FRAGMENT = "/mirror/mirrorStoreIndexFragment"

        /**
         * 问闻书店-首页
         */
        const val winWillMainFragment = "/mirror/winWillMainFragment"

        /**
         * 搜索结果页
         */
        const val searchResultFragment = "/search/searchResultFragment"

        /**
         * 搜索结果页-少儿馆
         */
        const val searchChildrenResultFragment = "/market/searchChildrenResultFragment"

        /**
         * 镜像店-搜索商品结果
         */
        const val mirrorSearchGoodsResultFragment = "/mirror/searchGoodsResultFragment"

        /**
         * 主题-新版搜索主题主页 热门主题
         */
        const val SearchThemeBookSearchHistoryFragment = "/market/SearchThemeBookSearchHistoryFragment"


        /**
         * 我的主题-我的订阅和浏览历史
         */
        const val ThemeSearchBookMyThemeFragment = "/market/ThemeSearchBookMyThemeFragment"


        /**
         * 主题-搜索主题联想词页
         */
        const val ThemeSearchBookAnimAssociatedFragment = "/market/ThemeSearchBookAnimAssociatedFragment"

        /**
         * 主题-搜索主题结果页
         */
        const val ThemeSearchBookSearchResultFragment = "/market/ThemeSearchBookSearchResultFragment"

        /**
         * 镜像店-搜索门店结果
         */
        const val mirrorSearchStoreResultFragment = "/mirror/searchStoreResultFragment"

        /**
         * 优惠券
         */
        const val couponListFragment = "/user/couponListFragment"


        /**
         * 文章分类（书单分类）
         */
        const val categoryToArticleFragment = "/read/categoryArticleFragment"

        /**
         * 镜像店店铺页
         */
        const val storeDetailFragment = "/mirror/storeDetailFragment"

        /**
         * 上海世茂首页
         */
        const val TradeIndexFragment = "/mirror/TradeIndexFragment"

        /**
         * 全部商品
         */
        const val storeAllProductFragment = "/mirror/storeAllProductFragment"

        /**
         * 问闻书店-首页new
         */
        const val winWillIndexFragment = "/mirror/winWillIndexFragment"

        /**
         * 问闻书店-全部商品
         */
        const val winWillStoreAllProductFragment = "/mirror/winWillStoreAllProductFragment"

        /**
         * 分类（镜像店）
         */
        const val storeCategoryFragment = "/mirror/storeCategoryFragment"

        /**
         * 分类（问闻店）
         */
        const val winWillstoreCategoryFragment = "/mirror/winWillStoreCategoryFragment"

        /**
         * 问闻书店-店铺动态
         */
        const val winWillStoreDynamicFragment = "/mirror/winWillStoreDynamicFragment"

        /**
         * 店铺动态
         */
        const val storeDynamicFragment = "/mirror/storeDynamicFragment"

        /**
         * 我的卡包-储值卡
         */
        const val storeCardFragment = "/user/storeCardFragment"

        /**
         * 我的卡包-礼品卡
         */
        const val giftCardFragment = "/user/giftCardFragment"

        /**
         * 少儿馆榜单商品列表Fragment
         */
        const val childrenHallBrandProductListFragment = "/market/childrenHallBrandProductListFragment"

        /**
         * 新版主题找书主题商品
         */
        const val ThemeBookSearchAnimThemeGoodsFragment = "/market/ThemeBookSearchAnimThemeGoodsFragment"

        /**
         * 新版主题找书主题列表页
         */
        const val ThemeBookSearchAnimThemeFragment = "/market/ThemeBookSearchAnimThemeFragment"

        /**
         * 榜单（列表）首页-新书畅销榜
         */
        const val brandNewBookFragment = "/market/brandNewBookFragment"

        /**
         * 新品（书）速递容器碎片
         */
        const val newBookContainerFragment = "/read/newBookContainerFragment"

        /**
         * 新品（书）速递碎片
         */
        const val newBookFragment = "/read/newBookFragment"

        /**
         * 客服订单列表线上订单容器碎片
         */
        const val imOrderOnlineDialogFragment = "/im/imOrderOnlineDialogFragment"

        /**
         * 客服订单列表线下订单容器碎片
         */
        const val imOrderOfflineDialogFragment = "/im/imOrderOfflineDialogFragment"

        /**
         * 惜福阅历扫描器
         */
        const val isbnScannerFragment = "/framework/isbnScannerFragment"

        /**
         * 惜福阅历扫描器
         */
        const val calendarScannerFragment = "/framework/calendarScannerFragment"

    }

    object ReactNativeScope {

        /**
         * 关于我们 For ReactNative
         */
        const val ABOUT_US = "/app/aboutUs"

        /**
         * 新增地址 For ReactNative
         */
        const val ADD_ADDRESS = "/app/addAddress"

        /**
         * 帮助与反馈
         */
        const val HELP_FEED_BACK = "/app/helpFeedBack"

        /**
         * 调试页面
         */
        const val DEBUG_SCREEN = "/app/debugScreen"

        /**
         * 积分商品列表
         */
        const val INTEGRAL_PRODUCT_LIST = "/app/integralProductList"

        /**
         * 通用 ReactNative 容器
         */
        const val REACT_CONTAINER = "/app/reactNative"

    }

    object ReactModuleScope {

        /**
         * 通用 ReactNative 容器
         */
        const val REACT_CONTAINER = "ReactNativeContainerView"

        /**
         * 积分商品列表模块名
         */
        const val INTEGRAL_PRODUCT_LIST = "RewardPointsProductListView"

    }

    /**
     * 路由、模块映射表
     */
    private val reactModuleMap = hashMapOf(
        ReactNativeScope.REACT_CONTAINER to ReactModuleScope.REACT_CONTAINER,
        ReactNativeScope.INTEGRAL_PRODUCT_LIST to ReactModuleScope.INTEGRAL_PRODUCT_LIST,
    )

    /**
     * 通过路由获取模块名
     */
    fun getReactModuleScope(path: String): String? {
        return if (reactModuleMap.containsKey(path)) {
            reactModuleMap[path]
        } else {
            null
        }
    }
}

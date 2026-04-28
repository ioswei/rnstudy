//
//  QBPointConfig.swift
//  SISYPHE
//
//  Created by sy.best on 2023/11/20.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//


import typealias SiSYPHEBase.Function
import Foundation

/// 埋点事件
struct QBuryPoint {
    
    /// 首页曝光 - 用户进入页面时上报
    static let MainPageView = "MainPageView"
    
    /// 首页重磅发售区发售时间按钮点击 - 用户点击首页重磅发售区顶部发售时间轴上任一按钮时上报 - 按钮上/下的展示文本 示例：ButtonName : 11月8日莫奈手稿
    static let MainPageMajorReleaseAreaReleaseDateButtonClick = "MainPageMajorReleaseAreaReleaseDateButtonClick"
    
    /// 首页重磅发售区发售日历按钮点击 - 用户点击首页重磅发售区顶部发售时间轴右边“发售日历”按钮时上报
    static let MainPageMajorReleaseAreaReleaseCalendarButtonClick = "MainPageMajorReleaseAreaReleaseCalendarButtonClick"
    
    /// 首页重磅发售区商品卡片点击 - 用户点击首页重磅发售区任一商品卡片（不包含心形图标）时上报 - 重磅发售id MajorReleaseId
    static let MainPageMajorReleaseAreaGoodsCardClick = "MainPageMajorReleaseAreaGoodsCardClick"
    
    /// 重磅发售商品页确认弹窗确定按钮点击 - 在“立即购买”或“预售购买”唤起的确认弹窗中，用户点击“确认”按钮或“预售购买”按钮时上报 - 购买方式    BuyType {枚举：立即购买（点击“确定”时）、预售购买（点击“预售购买”按钮时）}   商品SPU编码    GoodsSpuCode    商品SPU名称    GoodsSpuName    商品SKU编码    GoodsSkuCode    商品SKU名称    GoodsSkuName    商品SKU数    GoodsSkuQty
    static let MajorReleaseGoodsPageComfirmPopupComfirmButtonClick = "MajorReleaseGoodsPageComfirmPopupComfirmButtonClick"
    
    /// 门店页曝光  - 用户进入页面时上报 - 纬度    Latitude    经度    Longitude
    static let OfflineStorePageView = "OfflineStorePageView"
    
    /// 首页重磅发售区顶部贴片按钮点击
    static let MainPageMajorReleaseAreaStickerButtonClick = "MainPageMajorReleaseAreaStickerButtonClick"

    /// SystemLog 系统日志
    static let SystemLog = "SystemLog"
    
    /// SystemLog 系统错误日志
    static let SystemError = "SystemError"
    
}

//MARK: - 少儿
extension QBuryPoint {
    
    /// 少儿搜索
    static let KidsStorePageSearchBoxClick = "KidsStorePageSearchBoxClick"
    
    /// 少儿馆页搜索框扫一扫按钮点击
    static let KidsStorePageSearchBoxScanButtonClick = "KidsStorePageSearchBoxScanButtonClick"
}

//MARK: - 文创
extension QBuryPoint {
    
    /// 文创馆页搜索框点击
    static let CCStorePageSearchBoxClick = "CCStorePageSearchBoxClick"
    
    /// 文创馆页搜索框扫一扫按钮点击
    static let CCStorePageSearchBoxScanButtonClick = "CCStorePageSearchBoxScanButtonClick"
}

//MARK: - 商城首页
extension QBuryPoint {

    /// 商城页热门分类区楼层商品卡片点击
    static let OnlineStorePageCategoryAreaFloorGoodsCardClick = "OnlineStorePageCategoryAreaFloorGoodsCardClick"
    
    /// 商城页新人专区点击点击
    static let OnlineStorePageNewUserExclusiveAreaClick = "OnlineStorePageNewUserExclusiveAreaClick"
    
    /// 商城页榜单区“全部”按钮点击
    static let OnlineStorePageRankAreaAllButtonClick = "OnlineStorePageRankAreaAllButtonClick"

    /// 商城页营销楼层区楼层全部按钮点击
    static let OnlineStorePagePromoteAreaFloorAllButtonClick = "OnlineStorePagePromoteAreaFloorAllButtonClick"
    
    /// 商城页主题找书区点击
    static let OnlineStorePageFindByThemeAreaClick = "OnlineStorePageFindByThemeAreaClick"
    
    /// 商城页广告图区卡片点击
    static let OnlineStorePageAdsAreaCardClick = "OnlineStorePageAdsAreaCardClick"
    
    /// 商城页热门策划区卡片点击
    static let OnlineStorePagePlanningAreaCardClick = "OnlineStorePagePlanningAreaCardClick"
    
    /// 商城页热搜区按钮点击
    static let OnlineStorePageHotSearchAreaCardClick = "OnlineStorePageHotSearchAreaCardClick"
    
    ///  商城页榜单区卡片点击
    static let OnlineStorePageRankAreaCardClick = "OnlineStorePageRankAreaCardClick"
    
    /// 商城页营销楼层区楼层商品卡片点击
    static let OnlineStorePagePromoteAreaFloorGoodsCardClick = "OnlineStorePagePromoteAreaFloorGoodsCardClick"
    
    /// 商城页金刚区卡片点击
    static let OnlineStorePageShardAreaCardClick = "OnlineStorePageShardAreaCardClick"
    
    /// 商城页搜索框扫一扫按钮点击
    static let OnlineStorePageSearchBoxScanButtonClick = "OnlineStorePageSearchBoxScanButtonClick"
    
    /// 商城页“更多”按钮点击
    static let OnlineStorePageMoreButtonClick = "OnlineStorePageMoreButtonClick"
    
    /// 商城页购物车按钮点击
    static let OnlineStorePageCartButtonClick = "OnlineStorePageCartButtonClick"
    
    /// 商城页搜索框点击
    static let OnlineStorePageSearchBoxClick = "OnlineStorePageSearchBoxClick"
    
    /// 商城页活动楼层区楼层banner卡片点击
    static let OnlineStorePageCampaignAreaFloorBannerCardClick = "OnlineStorePageCampaignAreaFloorBannerCardClick"
    
    /// 商城页活动楼层区楼层卡片点击
    static let OnlineStorePageCampaignAreaFloorCardClick = "OnlineStorePageCampaignAreaFloorCardClick"
    
    /// 商城页banner卡片点击
    static let OnlineStorePageBannerCardClick = "OnlineStorePageBannerCardClick"
    
}

//MARK: - 搜索
struct QSearchBuryPoint {
    
    /**
     搜索页搜索发现区搜索词按钮点击 - 用户点击搜索词按钮时上报
     来源页面    SourcePage
     搜索词    SearchWord
     是否为热词    IsHotSearchWord
     */
    static let SearchPageDiscoverAreaWordButtonClick = "SearchPageDiscoverAreaWordButtonClick"
    
    /**
     用户编辑搜索框中文本后触发获取联想词，需上报本次获取到并已在前端展现的所有联想词，每个词作为一次曝光事件上报；如果用户上下拖动列表使得拖动前未展现的词被展现，则上报该词
     来源页面    SourcePage    String    进入搜索页前的上一个页面
     枚举：首页、发现页、商城页、少儿馆页、文创馆页、其它（当来源页面不是前五个时）
     搜索词    SearchWord    String    用户在搜索框中输入的文本
     搜索联想词    SearchSuggestWord    String    用户在搜索框中输入文本后获取到的联想词文本
     展示序号    DisplaySortNo    Number    从1开始，从上向下计数该卡片的位置
     */
    static let SearchPageSuggestWordView = "SearchPageSuggestWordView"
    
    /**
     搜索页联想词点击
     来源页面    SourcePage    String    进入搜索页前的上一个页面
     枚举：首页、发现页、商城页、少儿馆页、文创馆页、其它（当来源页面不是前五个时）
     搜索词    SearchWord    String    用户在搜索框中输入的文本
     搜索联想词    SearchSuggestWord    String    用户在搜索框中输入文本后获取到的联想词文本
     展示序号    DisplaySortNo    Number    从1开始，从上向下计数该卡片的位置
     */
    static let SearchPageSuggestWordClick = "SearchPageSuggestWordClick"
    
    /**
     搜索页搜索按钮点击 - 用户点击搜索按钮（存在多个，目前有搜索框右侧搜索按钮和键盘上的搜索按钮）时上报
     来源页面    SourcePage    String    进入搜索页前的上一个页面
     枚举：首页、发现页、商城页、少儿馆页、文创馆页、其它（当来源页面不是前五个时）
     搜索词    SearchWord    String    用户在搜索框中输入的文本
     是否底纹框词    IsDefaultFillWord    String    判断用户点击搜索按钮时，搜索框中的文本与当前配置的底纹框词是否相同 枚举：是、否
     */
    static let SearchPageSearchButtonClick = "SearchPageSearchButtonClick"
    
    /**
     搜索结果页搜索结果卡片曝光 - 用户界面中出现搜索结果卡片（任一部分）时上报
     来源页面    SourcePage    String    进入搜索页前的上一个页面
     枚举：首页、发现页、商城页、少儿馆页、文创馆页、其它（当来源页面不是前五个时）
     搜索词    SearchWord    String    用户在搜索框中输入的文本
     当前tab    CurrentTab    String    当前所在的tab页名称   ，少儿馆和文创馆搜索本参数为空字符
     枚举：综合、商品、文章、用户
     是否底纹框词    IsDefaultFillWord    String    判断用户点击搜索按钮时，搜索框中的文本与当前配置的底纹框词是否相同
     枚举：是、否
     是否有最佳结果    IsExistBestMatch    String    本次搜索结果中是否存在最佳结果，少儿馆和文创馆搜索本参数为空字符
     枚举：是、否
     是否为最佳结果    IsBestMatch    String    该条搜索结果是否是最佳结果，少儿馆和文创馆搜索本参数为空字符
     枚举：是、否
     搜索结果类型    SearchResultType    String    搜索结果所对应的对象的类型
     枚举：文章、商品、用户
     搜索结果编码    SearchResultCode    String    搜索结果所对应的对象的编码
     搜索结果名称    SearchResultName    String    搜索结果所对应的对象的名称
     展示序号    DisplaySortNo    Number    从1开始，从上向下计数该卡片的位置
     */
    static let SearchResultPageSearchResultCardView = "SearchResultPageSearchResultCardView"
    
    /**
     搜索结果页搜索结果卡片点击 - 用户点击任一搜索结果卡片（不包含加入购物车按钮）时上报
     来源页面    SourcePage    String    进入搜索页前的上一个页面
     枚举：首页、发现页、商城页、少儿馆页、文创馆页、其它（当来源页面不是前五个时）
     搜索词    SearchWord    String    用户在搜索框中输入的文本
     当前tab    CurrentTab    String    当前所在的tab页名称   ，少儿馆和文创馆搜索本参数为空字符
     枚举：综合、商品、文章、用户
     是否底纹框词    IsDefaultFillWord    String    判断用户点击搜索按钮时，搜索框中的文本与当前配置的底纹框词是否相同
     枚举：是、否
     是否有最佳结果    IsExistBestMatch    String    本次搜索结果中是否存在最佳结果，少儿馆和文创馆搜索本参数为空字符
     枚举：是、否
     是否为最佳结果    IsBestMatch    String    该条搜索结果是否是最佳结果，少儿馆和文创馆搜索本参数为空字符
     枚举：是、否
     搜索结果类型    SearchResultType    String    搜索结果所对应的对象的类型
     枚举：文章、商品、用户
     搜索结果编码    SearchResultCode    String    搜索结果所对应的对象的编码
     搜索结果名称    SearchResultName    String    搜索结果所对应的对象的名称
     展示序号    DisplaySortNo    Number    从1开始，从上向下计数该卡片的位置
     */
    static let SearchResultPageSearchResultCardClick = "SearchResultPageSearchResultCardClick"
    
    
    /**
     搜索页搜索历史区搜索词按钮点击
     来源页面    SourcePage    String    进入搜索页前的上一个页面
     枚举：首页、发现页、商城页、少儿馆页、文创馆页、其它（当来源页面不是前五个时）
     搜索词    SearchWord    String    用户在搜索框中输入的文本
     当前tab    CurrentTab    String    当前所在的tab页名称   ，少儿馆和文创馆搜索本参数为空字符
     枚举：综合、商品、文章、用户
     是否底纹框词    IsDefaultFillWord    String    判断用户点击搜索按钮时，搜索框中的文本与当前配置的底纹框词是否相同
     枚举：是、否
     */
    
    static let SearchPageSearchHistoryAreaSearchWordButtonClick = "SearchPageSearchHistoryAreaSearchWordButtonClick"
    
    
    
    /**
     搜索结果页搜索结果服务端返回
     当前tab    CurrentTab    String    当前所在的tab页名称   ，少儿馆和文创馆搜索本参数为空字符
     枚举：综合、商品、文章、用户

     */
    
    static let SearchResultPageSearchResultRecall = "SearchResultPageSearchResultRecall"
    
    
    
}

//MARK: - 曝光

extension QBuryPoint {
  
    ///商城页曝

    static let OnlineStorePageView = "OnlineStorePageView"
    
    ///商城页曝光

    static let CalendarPageView = "CalendarPageView"
    
    ///文化活动页曝光

    static let ActivityPageView = "ActivityPageView"
    
    
    ///书单页曝光

    static let ArticlePageView = "ArticlePageView"
    
    ///搜索页曝光
    ///
    static let SearchPageView = "SearchPageView"
    
    ///搜索结果页曝光

    static let SearchResultPageView = "SearchResultPageView"
    
    ///  订单确认页曝光
    static let OrderConfirmPageView = "OrderConfirmPageView"
    
    ///  文创馆页曝光
    static let CCStorePageView = "CCStorePageView"
    
    ///  动漫馆页曝光
    static let ACGNStorePageView = "ACGNStorePageView"
    
    ///  少儿馆页曝光
    static let KidsStorePageView = "KidsStorePageView"

}

//MARK: - 找相识埋点击事件定义

extension QBuryPoint {
    ///  商品找相似请求
    static let GoodsSimilarityRequest = "GoodsSimilarityRequest"
    
    ///  商品找相似弹窗商品卡片点击
    static let GoodsSimilarityPopupGoodsCardClick = "GoodsSimilarityPopupGoodsCardClick"
}

//MARK: - 首页&&重磅发售点击事件定义

extension QBuryPoint {
    
    /// 首页搜索框点击
    static let MainPageSearchBoxClick = "MainPageSearchBoxClick"

    /// 首页搜索框扫一扫按钮点击
    static let MainPageSearchBoxScanButtonClick = "MainPageSearchBoxScanButtonClick"
    
    ///底部导航区按钮点击

    static let BottomNaviBarButtonClick = "BottomNaviBarButtonClick"
    
    ///首页阅历按钮点击

    static let MainPageCalendarButtonClick = "MainPageCalendarButtonClick"
    
    ///首页通知按钮点击

    static let MainPageNoticeButtonClick = "MainPageNoticeButtonClick"
    
    ///首页金刚区按钮点击

    static let MainPageShardAreaButtonClick = "MainPageShardAreaButtonClick"
    
    ///首页重磅发售区商品卡片“想要”按钮点击

    static let MainPageMajorReleaseAreaGoodsCardWantButtonClick = "MainPageMajorReleaseAreaGoodsCardWantButtonClick"
    
    ///首页banner卡片点击

    static let MainPageBannerCardClick = "MainPageBannerCardClick"
    
    ///重磅发售页发售时间按钮点击
    static let MajorReleasePageReleaseDateButtonClick = "MajorReleasePageReleaseDateButtonClick"
    
    ///重磅发售页日历按钮点击


    static let MajorReleasePageCalendarButtonClick = "MajorReleasePageCalendarButtonClick"
    
    ///重磅发售页商品卡片点击


    static let MajorReleasePageGoodsCardClick = "MajorReleasePageGoodsCardClick"
    
    ///重磅发售页商品卡片“想要”按钮点击


    static let MajorReleasePageGoodsCardWantButtonClick = "MajorReleasePageGoodsCardWantButtonClick"
    
    
    ///重磅发售商品页“想要”按钮点击


    static let  MajorReleaseGoodsPageWantButtonClick = "MajorReleaseGoodsPageWantButtonClick"
    
    /// 新首页
    
    ///首页banner卡片曝光
    static let MainPageBannerCardView = "MainPageBannerCardView"
    
    ///首页金刚区按钮曝光
    static let MainPageShardAreaButtonView = "MainPageShardAreaButtonView"
    
    ///首页金刚区按钮曝光
    static let MainPageMajorReleaseAreaStickerButtonView = "MainPageMajorReleaseAreaStickerButtonView"
    
    ///首页重磅发售区商品卡片曝光
    static let MainPageMajorReleaseAreaGoodsCardView = "MainPageMajorReleaseAreaGoodsCardView"
    
    /// 首页超高人气区大图商品卡片曝光
    static let MainPagePopularAreaGreaterGoodsCardView = "MainPagePopularAreaGreaterGoodsCardView"
    
    /// 首页超高人气区大图商品卡片点击
    static let MainPagePopularAreaGreaterGoodsCardClick = "MainPagePopularAreaGreaterGoodsCardClick"
    
    /// 首页超高人气区小书封商品卡片曝光
    static let MainPagePopularAreaSmallerGoodsCardView = "MainPagePopularAreaSmallerGoodsCardView"
    
    /// 首页超高人气区小书封商品卡片点击
    static let MainPagePopularAreaSmallerGoodsCardClick = "MainPagePopularAreaSmallerGoodsCardClick"
    
    /// 首页超高人气区广告图卡片曝光
    static let MainPagePopularAreaAdCardView = "MainPagePopularAreaAdCardView"
    
    /// 首页超高人气区广告图卡片点击
    static let MainPagePopularAreaAdCardClick = "MainPagePopularAreaAdCardClick"
    
    /// 首页独家专享区大图商品卡片曝光
    static let MainPageExclusiveAreaGreaterGoodsCardView = "MainPageExclusiveAreaGreaterGoodsCardView"

    /// 首页独家专享区大图商品卡片点击
    static let MainPageExclusiveAreaGreaterGoodsCardClick = "MainPageExclusiveAreaGreaterGoodsCardClick"
        
    /// 首页独家专享区小书封商品卡片曝光
    static let MainPageExclusiveAreaSmallerGoodsCardView = "MainPageExclusiveAreaSmallerGoodsCardView"
        
    /// 首页独家专享区小书封商品卡片点击
    static let MainPageExclusiveAreaSmallerGoodsCardClick = "MainPageExclusiveAreaSmallerGoodsCardClick"
        
    /// 首页独家专享区广告图卡片曝光
    static let MainPageExclusiveAreaAdCardView = "MainPageExclusiveAreaAdCardView"
        
    /// 首页独家专享区广告图卡片点击
    static let MainPageExclusiveAreaAdCardClick = "MainPageExclusiveAreaAdCardClick"
    
    /// 首页精选新书区“更多”按钮点击
    static let MainPageSelectAreaMoreButtonClick = "MainPageSelectAreaMoreButtonClick"
    
    /// 首页精选新书区大图商品卡片曝光
    static let MainPageSelectAreaGreaterGoodsCardView = "MainPageSelectAreaGreaterGoodsCardView"
    
    /// 首页精选新书区大图商品卡片点击
    static let MainPageSelectAreaGreaterGoodsCardClick = "MainPageSelectAreaGreaterGoodsCardClick"
    
    /// 首页精选新书区小书封商品卡片曝光
    static let MainPageSelectAreaSmallerGoodsCardView = "MainPageSelectAreaSmallerGoodsCardView"
    
    /// 首页精选新书区小书封商品卡片点击
    static let MainPageSelectAreaSmallerGoodsCardClick = "MainPageSelectAreaSmallerGoodsCardClick"
    
    /// 首页精选新书区广告图卡片曝光
    static let MainPageSelectAreaAdCardView = "MainPageSelectAreaAdCardView"
    
    /// 首页精选新书区广告图卡片点击
    static let MainPageSelectAreaAdCardClick = "MainPageSelectAreaAdCardClick"
    
    /// 首页精选新书区广告图卡片点击
    static let MainPageRecommandAreaAdCardClick = "MainPageRecommandAreaAdCardClick"
    
    /// 首页畅销推荐区“更多”按钮点击
    static let MainPageRecommandAreaMoreButtonClick = "MainPageRecommandAreaMoreButtonClick"
    
    /// 首页畅销推荐区商品卡片曝光
    static let MainPageRecommendAreaGoodsCardView = "MainPageRecommendAreaGoodsCardView"
    
    /// 首页畅销推荐区商品卡片点击
    static let MainPageRecommendAreaGoodsCardClick = "MainPageRecommendAreaGoodsCardClick"
    
    /// 首页畅销推荐区分类畅销楼层商品卡片曝光
    static let MainPageRecommendAreaCategoryFloorGoodsCardView = "MainPageRecommendAreaCategoryFloorGoodsCardView"
    
    /// 首页畅销推荐区分类畅销楼层商品卡片点击
    static let MainPageRecommendAreaCategoryFloorGoodsCardClick = "MainPageRecommendAreaCategoryFloorGoodsCardClick"
    
    /// 首页畅销推荐区广告图卡片曝光
    static let MainPageRecommendAreaAdCardView = "MainPageRecommendAreaAdCardView"
    
    /// 首页畅销推荐区广告图卡片点击
    static let MainPageRecommendAreaAdCardClick = "MainPageRecommendAreaAdCardClick"
    
    /// 首页即将上架区“更多”按钮点击
    static let MainPageComingSoonAreaMoreButtonClick = "MainPageComingSoonAreaMoreButtonClick"
    
    /// 首页即将上架区大图商品卡片曝光
    static let MainPageComingSoonAreaGreaterGoodsCardView = "MainPageComingSoonAreaGreaterGoodsCardView"
    
    /// 首页即将上架区大图商品卡片点击
    static let MainPageComingSoonAreaGreaterGoodsCardClick = "MainPageComingSoonAreaGreaterGoodsCardClick"
    
    /// 首页即将上架区小书封商品卡片曝光
    static let MainPageComingSoonAreaSmallerGoodsCardView = "MainPageComingSoonAreaSmallerGoodsCardView"
    
    /// 首页即将上架区小书封商品卡片点击
    static let MainPageComingSoonAreaSmallerGoodsCardClick = "MainPageComingSoonAreaSmallerGoodsCardClick"
    
    /// 首页即将上架区广告图卡片曝光
    static let MainPageComingSoonAreaAdCardView = "MainPageComingSoonAreaAdCardView"
    
    /// 首页即将上架区广告图卡片点击
    static let MainPageComingSoonAreaAdCardClick = "MainPageComingSoonAreaAdCardClick"
}

//MARK: - 积分&&劵包其他事件

extension QBuryPoint {
    ///我的积分页积分抽奖区banner卡片点击
    static let MyRewardPointsPageLotteryAreaBannerCardClick = "MyRewardPointsPageLotteryAreaBannerCardClick"
    ///我的券包页“兑换”按钮点击
    static let MyCouponPageRedeemButtonClick = "MyCouponPageRedeemButtonClick"
    ///我的券包页banner卡片点击
    static let MyCouponPageBannerCardClick = "MyCouponPageBannerCardClick"
    ///扫码查询弹窗扫惜福阅历tab识别按钮点击
    static let ScanQueryPopupScanCalendarTabRecognizeButtonClick = "ScanQueryPopupScanCalendarTabRecognizeButtonClick"
}

//MARK: - 订单确认页

extension QBuryPoint {
    
    /// 订单确认页-付款
    static let OrderConfirmPagePlaceOrderButtonClick = "OrderConfirmPagePlaceOrderButtonClick"
}


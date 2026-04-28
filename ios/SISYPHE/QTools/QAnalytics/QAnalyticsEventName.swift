//
//  QAnalyticsEventName.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2020/11/9.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import Foundation

protocol SysAnalytics {
    var rawValue: String {get}
}

/// 1.4.5文化活动相关埋点
enum SysAnalyticsCulturalActivitiesEventName: String, SysAnalytics {
    case xxfgoods_book_writer                       //商品详情页作者点击,1          多参数{spuCode: authorCode: authorName: }
    case xxfgoods_book_Pub_information_writer       //商品详情页出版信息按钮作者点击,1    多参数{spuCode: authorCode: authorName: }
    case xxwriter_detail_back                       //作者详情页返回,1         多参数{authorCode: authorName: }
    case xxwriter_detail_share                      //作者详情页分享,1          多参数{authorCode: authorName: }
    case xxwriter_detail_unfold                     //作者详情页作者详情展开,1     多参数{authorCode: authorName: }
    case xxwriter_detail_goods                      //作者详情页商品列表,1     多参数 {index: 位置，spuCode: }
    case xxwriter_detail_all_goods                  //作者详情页全部图书,1
    case xxwriter_detail_cart                       //作者详情页单本书购物车,1     多参数 {spuCode: }
    case xxwriter_detail_superlist_card             //作者详情页相关文章位置,1      多参数 {index: 位置，articleId：文章id}
    case xxwriter_detail_goods_list                 //作者图书列表页商品,1        多参数 {index: 位置，spuCode: }
    case xxwriter_detail_goods_cart                 //作者图书列表页商品上加入购物车按钮,1    多参数 {index: 位置，spuCode: }
    case xxwriter_detail_goods_default              //作者全部商品页默认按钮,1
    case xxwriter_detail_goods_price                //作者全部商品页价格按钮,1
    case xxwriter_detail_goods_sales                //作者全部商品页销量按钮,1
    case xxfactivity_list_channel_city              //文化活动频道页选择城市按钮,1
    case xxfactivity_list_channel_calendar          //文化活动频道页日期按钮,1
    case xxfactivity_list_channel_card              //文化活动频道页活动卡片点击,1            多参数 {index: 位置，activityId: }
    case xxfactivity_calendar_date                  //文化活动日历页日期点击,1
    case xxfactivity_calendar_card                  //文化活动日历页活动卡片点击,1             多参数{index: 位置，activityId: }
    case xxfactivity_calendar_back                  //文化活动日历页返回,1
    case xxfactivity_detail_back                    //文化活动详情页返回,1
    case xxfactivity_detail_share                   //文化活动详情页分享,1
    case xxfactivity_detail_navigation              //文化活动详情页导航按钮,1
    case xxfactivity_detail_tourcard                //文化活动详情页巡回活动点击,1             多参数{index: 位置，sessionid: 场次id}
    case xxfactivity_detail_alltour                 //文化活动详情页全部巡回活动入口曝光,1
    case xxfactivity_detail_guestgoods              //文化活动详情页嘉宾作品栏点击,1            多参数{type: 作者嘉宾/商品， code: 作者嘉宾id或者spucode}
    case xxfactivity_detail_details_goodscard       //文化活动详情页活动详情商品卡片点击,1        多参数 {spuCode: }
    case xxfactivity_detail_details_goodslink       //文化活动详情页活动详情商品链接点击,1          多参数 {spuCode: }
    case xxfactivity_detail_details_video           //文化活动详情页活动详情视频点击,1         多参数{index: activityId: }
    case xxfactivity_detail_details_articlecard     //文化活动详情页活动详情文章卡片点击,1        多参数 {articleId：文章id}
    case xxfactivity_detail_details_articlelink     //文化活动详情页活动详情文章链接点击,1        多参数 {articleId：文章id}
    case xxfactivity_detail_agreement               //文化活动详情页用户协议入口,1
    case xxfactivity_detail_collection              //文化活动详情页收藏按钮点击,1
    case xxfactivity_detail_comment                 /*文化活动详情页评论按钮点击,1   暂时没有评论 */
    case xxfactivity_detail_signup                  //文化活动详情页报名按钮点击,1            多参数{: type: 立即报名，查看二维码,其他}
    case xxfactivity_signup_add                     //文化活动报名页添加按钮点击,1
    case xxfactivity_signup_participants            //文化活动报名页报名人曝光点击,1
    case xxfactivity_signup_more                    //文化活动报名页更多按钮点击,1
    case xxfactivity_signup_confirm                 //文化活动报名页立即报名按钮点击,1
    case xxfactivity_paticipants_choose_add         //选择报名人页面新增点击,1
    case xxfactivity_newpaticipants_type            //新增报名人证件类型选择,1     多参数{type: 1,2,3,4}  1=身份证，2=港澳居民往来内地通行证，3=台胞证，4=护照
    case xxfactivity_newpaticipants_confirm         //新增报名人添加按钮点击,1
    case xxfactivity_newpaticipants_cancel          //新增报名人取消按钮点击,1
    case xxfactivity_newpaticipants_realnameinform  //新增报名人实名须知点击,1
    case xxfactivity_result_share                   //报名结果页分享一下按钮点击,1
    case xxfactivity_result_cancel                  //报名结果页取消报名按钮点击,1
    case xxfactivity_result_title                   //报名结果页活动名称点击,1
    case xxfactivity_my_card                        //我的活动页活动卡片点击,1            多参数{index: activityId: }
    case xxfactivity_my_enter                       //我的活动页查看二维码入口点击,1
    case xxfactivity_paticipants_add                //管理报名人页面新增点击,1
    case xxfactivity_paticipants_delete             //管理报名人页面删除点击,1
    case xxfactivity_tour_card                      //巡回活动页活动点击带活动ID,1            多参数{index: activityId: }
    case xxfactivity_city_card                      //单城市活动页活动点击,1            多参数{index: activityId: }
    case xxfrewardpoints_mall_back                  //积分商城返回,1
    case xxfrewardpoints_mall_details               //积分商城积分明细点击    ,1
    case xxfrewardpoints_mall_exchange_record       //积分商城兑换记录点击    ,1
    case xxfrewardpoints_mall_rules                 //积分商城规则说明点击    ,1
    case xxfrewardpoints_mall_card                  //积分商城商品点击,1                多参数{index: spuCode: }
    case xxfrewardpoints_record_all                 //积分明细全部积分按钮点击,1
    case xxfrewardpoints_record_get                 //积分明细获得按钮点击    ,1
    case xxfrewardpoints_record_got                 //积分明细获取已生效积分按钮点击    ,1
    case xxfrewardpoints_record_wait                //积分明细获取待生效积分按钮点击    ,1
    case xxfrewardpoints_record_use                 //积分明细消耗积分按钮点击,1
    case xxfrewardpoints_record_expire              //积分明细过期积分按钮点击,1
    case xxfrewardpoints_exchange_record_explod_card//积分兑换订单页已兑换商品点击,1           多参数{index: spuCode: }
}
/// 新分享渠道
enum SysAnalyticsShareChannelEventName: String, SysAnalytics {
    ///商品链接分享,1                                        多参数{share_channel: 渠道（传中文）}
    case clickGoodLinksShareChannel = "xxfgoods_share_link"
    ///商品卡片分享,1                                        多参数{share_channel: 渠道（传中文）}
    case clickGoodCardShareChannel = "xxfgoods_share_poster"
    ///文章链接分享,1                                       多参数{share_channel: 渠道（传中文）}
    case clickBookLinksShareChannel = "xxfbook_list_share_link"
    ///文章卡片分享,1                                    多参数{share_channel: 渠道（传中文）}
    case clickBookCardShareChannel = "xxfbook_list_share_poster"
    ///全部评论页卡片分享,1                                    多参数{share_channel: 渠道（传中文）}
    case clickAllCommentCardShareChannel = "xxfcomment_all_share_poster"
    ///单条评论页卡片分享,1                                    多参数{share_channel: 渠道（传中文）}
    case clicksSingleCommentCardShareChannel = "xxfcomment_one_share_poster"
    ///作者分享弹窗按钮,1                   {参数share_channel: 值:微信,微信朋友圈,微博,下载,站内信,生成海报}
    case xxfwriter_share
    ///文化活动详情页分享弹窗按钮             {参数share_channel: 值:微信,微信朋友圈,微博,下载,站内信,生成海报}
    case xxfactivity_detail_share_channel
    ///文化活动详情页卡片分享弹窗私信按钮       {参数share_channel: 值:微信,微信朋友圈,微博,下载,站内信,生成海报}
    case xxfactivity_detail_card_share
    ///巡回活动页分享弹窗按钮,1               {参数share_channel: 值:微信,微信朋友圈,微博,下载,站内信,生成海报}
    case xxfactivity_tour_share
    ///单城市活动页分享弹窗按钮,1             {参数share_channel: 值:微信,微信朋友圈,微博,下载,站内信,生成海报}
    case xxfactivity_city_share
}

/// 商城
enum SysAnalyticsStoreEventName: String, SysAnalytics {
    /// ,全部分类页-返回按钮,1
    case clickStoreAllTypeBack = "xxfstore_alltype_back"
    ///,全部分类页-类目按钮,1                                            多参数{index: 位置，typeId: 内容ID}
    case clickStoreAllType = "xxfstore_alltype_type"
    ///,全部分类页-类目按钮下的下级类目按钮,1                               多参数{index: 一级目录位置，index2: 位置  typeId: 内容ID}
    case clickStoreAllTypeTag = "xxfstore_alltype_type_tag"
    ///  ,类目列表页-切换按钮,1
    case clickStoreTypeListChange = "xxfstore_typelist_change"
    /// ,类目列表页-默认按钮,1
    case clickStoreTypeListToolBarDefault = "xxfstore_typelist_default"
    /// ,类目列表页-价格按钮,1
    case clickStoreTypeListToolBarPrice = "xxfstore_typelist_price"
    /// ,类目列表页-销量按钮,1
    case clickStoreTypeListToolBarSales = "xxfstore_typelist_sales"
    ///,类目列表页-商品点击需要带商SPU、商品类目,1                       多参数{index: 位置   typeId: 类目ID，spuCode: spu}
    case clickStoreTypeListGoods = "xxfstore_typelistgoods"
    ///,类目列表页-商品列表下，每个商品上加入购物车按钮                    多参数{index: 位置    typeId: 类目ID，spuCode: spu}
    case clickStoreTypeListGoodsCart = "xxfstore_typelistgoodsCart"
}

/// 商品详情（图书）
enum SysAnalyticsGoodsDetailEventName: String, SysAnalytics {
    ///, (H5)商品详情页-详情按钮,1
    case clickBookDetailContentGoodsDetail = "xxfgoods_book_details"
    ///, (H5)商品详情页-目录按钮,1 H5
    case clickBookDetailContentGoodsContent = "xxfgoods_book_content"
    /// (H5)商品详情页-详情按钮下的banner,1        多参数{index: 下标位置, bannerType: banner类型}
    case clickBookDetailBanner = "xxfgoods_book_details_goods_banner"
}

/// 商品详情（文创）
enum SysAnalyticsLifeDetailEventName: String, SysAnalytics {
    case clickLifeDetailBanner = "xxfgoods_cultural_goods_banner"
}

///搜索
enum SysAnalyticsSearchEventName: String, SysAnalytics {
    ///,搜索结果页-商品按钮点击,1
    case clickSearchResultClickGoodsList = "xxfsearch_result_tabbar_2"
    ///,搜索结果页-商品列表-默认按钮,1
    case clickSearchResultClickGoodsListToolBarDefault = "xxfsearch_result_tabbar_2_good_default"
    ///,搜索结果页-商品列表-价格排序按钮,1
    case clickSearchResultClickGoodsListToolBarPrice = "xxfsearch_result_tabbar_2_price"
    ///,搜索结果页-商品列表-销量排序按钮,1
    case clickSearchResultClickGoodsListToolBarSales = "xxfsearch_result_tabbar_2_sales"
}

///阅历
enum SysAnalyticsxxfCalendarEventName: String, SysAnalytics {
    ///阅历页_返回,1
    case clickCalendarBack = "xxfcalendar_back"
    ///阅历页_日期选择按钮,1
    case clickCalendarDate = "xxfcalendar_date"
    ///阅历页_分享按钮1
    case clickCalendarShare = "xxfcalendar_share"
    ///阅历页_回到今日按钮(h5 js)
    case clickCalendarToday = "xxfcalendar_reture_today"
    ///阅历页点击评论按钮
    case clickCalendarComment = "xxfcalendar_clickcomment"
}

///书单列表
enum SysAnalyticsBookListEventName: String, SysAnalytics {
    ///,类目书单页-收起按钮,1
    case clickBookListfold  = "xxftype_list_fold"
}


///书单详情
enum SysAnalyticsBookListDetailEventName: String, SysAnalytics {
    /// ,书单详情页下的商品加入购物车,1                多参数：{index：列表位置，spuCode：spu}
    case clickBookListDetailH5ListCart = "xxfbook_list_goods_cart"
    ///,书单详情页-底部的一键购买按钮,1
    case clickBookListDetailBuyAll = "xxfbook_list_buy_all"
}

/// 评论
enum SysAnalyticsCommentDetailEventName: String, SysAnalytics {
    ///,评论详情页-被评论的文章,1                        多参数：{articleId：文章ID}
    case clickCommentDetailSubjectArticle = "comment_detail_article"
    ///,评论详情页-被评论的文章,1                        多参数：{pageIndex：评论页数（从0开始）}
    case clickCommentDetailMore = "comment_detail_more"
}

/// 收藏
enum SysAnalyticsCollectionEventName: String, SysAnalytics {
    /// ,收藏页-返回按钮,1
    case clickCollectionBack = "xxfcollection_back"
}

/// 消息
enum SysAnalyticMessageEventName: String, SysAnalytics {
    ///  , 点击消息通知列表,1  多参数 {index: 下标位置，type: 类型}
    case clickMessageList = "xxfmessage_tabbar_1_message"
    /// 消息首页_全部已读按钮,1
    case clickMessageCenterAllRead = "xxfmessage_allread"
    ///  ,消息首页_订单消息按钮,1
    case clickMessageCenterOrder = "xxfmessage_order"
    ///  ,消息首页_评论与赞按钮,1
    case clickMessageCenterComment = "xxfmessage_comment_likes"
    ///  消息首页_新增关注按钮,1
    case clickMessageCenterAddFollow = "xxfmessage_newfollowed"
    ///评论与赞页_评论我的按钮,1
    case clickMessagetabBarComment = "xxfinteraction_comment"
    ///评论与赞页_点赞我的按钮,1
    case clickMessagetabBarLike = "xxfinteraction_like"
}

/// 我的
enum SysAnalyticsNewAccountEventName: String, SysAnalytics {
    case  clickAccountCenterOrderStatus = "xxfme_order_status"
    ///,我的页面-我的客服按钮,1 -
    case  clickAccountCenterCustomer = "xxfme_customer"
    ///,我的点赞页-返回按钮,1 -
    case  clickAccountCenterLikesListBack = "xxflikes_back"
    ///,隐私设置_收藏,1 {参数： privacyState: 打开/关闭}-
    case  clickAccountCenterLPrivacyCollection = "xxfprivacy_collection"
    ///隐私设置_评论,1  {参数： privacyState: 打开/关闭}-
    case  clickAccountCenterLPrivacyComment = "xxfprivacy_comment"
    ///隐私设置_点赞,1  {参数： privacyState: 打开/关闭}-
    case  clickAccountCenterLPrivacyLikes = "xxfprivacy_likes"
}

/// 购物车
enum SysAnalyticsCartEventName: String, SysAnalytics {
    ///,购物车_去结算按钮,1                                    多参数：{skuCodes：商品SKU（用“,”分隔）}
    case clickCartBuyNow = "xxfcart_buy_now"
}

/// 订单
enum SysAnalyticsOrderEventName: String, SysAnalytics {
    ///,我的订单页-返回按钮,1
    case clickOrderManagerBack = "xxfmy_order_back"
    ///,我的订单页-搜索按钮,1
    case clickOrderManageSearch = "xxfmy_order_search"
    ///,我的订单页-订单状态按钮,1                          多参数：{ statusName：状态名称【全部、待付款、待发货、待收货、退款/售后】}
    case clickOrderManageStatus = "xxfmy_order_status"
    ///,我的订单页-全部按钮下的订单点击,1                   多参数：{index：订单角标（从0开始），orderId：带订单ID}
    case clickOrderManageStatusAllgoods = "xxfmy_order_status_0_goods"
    ///,我的订单页-待付款按钮下的订单点击,1                     多参数：{index：订单角标（从0开始），orderId：带订单ID}
    case clickOrderManageStatusPayment = "xxfmy_order_status_1_goods"
    ///,我的订单页-待发货按钮下的订单点击,1                      多参数：{index：订单角标（从0开始），orderId：带订单ID}
    case clickOrderManageStatusSendgoods = "xxfmy_order_status_2_goods"
    ///,我的订单页-待收货按钮下的订单点击,1                     多参数：{index：订单角标（从0开始），orderId：带订单ID}
    case clickOrderManageStatusForgoods = "xxfmy_order_status_3_goods"
    ///,我的订单页-退款和售后按钮下的订单点击,1                   多参数：{index：订单角标（从0开始），orderId：带订单ID}
    case clickOrderManageStatusOrderAfter = "xxfmy_order_status_4_goods"
}
/// 订单详情
enum SysAnalyticsOrderDetailEventName: String, SysAnalytics {
    ///,订单详情页-返回按钮,1
    case clickOrderDetailBack = "xxforder_detail_back"
    ///,订单详情页-客服按钮,1
    case clickOrderDetailService = "xxforder_detail_service"
    /// ,订单详情页-商品点击,1                    多参数：{index：商品角标，skuCode：商品SKU}
    case clickOrderDetailGoods = "xxforder_detail_goods"
    ///  ,订单详情页-取消订单,1                   多参数：多参数：{orderId：商品角标}
    case clickOrderDetailCancelOrder = "xxforder_detail_cancel_order"
    ///   ,订单详情页-补开发票,1                     多参数：多参数：{orderId：商品角标}
    case clickOrderDetailSupplementalInvoice = "xxforder_detail_supplemental_invoice"
    ///   ,订单详情页-修改发票,1                     多参数：多参数：{orderId：商品角标}
    case clickOrderDetailInvoice = "xxforder_detail_modify_invoice"
    ///  ,取消发货页面-确定,1                            多参数：{skuCodes：带取消发货商品SKU（多商品以“,”分隔）}
    case clickOrderDetailCancelconfirm = "xxforder_cancel_confirm"
}

/// 地址管理
enum SysAnalyticsAddressEventName: String, SysAnalytics {
    ///,地址管理页-返回按钮,1
    case clickAddressBack = "xxfaddress_administration_back"
    ///,地址管理页-新增按钮
    case clickAddressAdd = "xxfaddress_administration_new_address"
    ///,地址管理页-新增地址后保存按钮,1
    case clickAddressAddSave = "xxfaddress_administration_save"
    ///,地址管理页-返回按钮,1
    case clickAddressEdit = "xxfaddress_administration_edit_address"
    ///,地址编辑页_保存按钮,1
    case clickAddressEditSave = "xxfaddress_edit_save"
}

/// 设置管理
enum SysAnalyticsSettingEventName: String, SysAnalytics {
    ///,设置页-账号安全按钮,1
    case clickSettingAccount = "xxfsetting_acount"
    ///,关于我们页-用户协议,1
    case clickSettingAboutAgreement = "xxfabout_us_agreement"
    ///,关于我们页-隐私政策,1
    case clickSettingAboutPrivacy = "xxfabout_us_privacy-policy"
    ///,关于我们页-账号注销须知,1
    case clickSettingAboutAccountNotice = "xxfabout_us_acount_close_notice"
    ///, ,关于我们页-公司证照,1
    case clickSettingAboutCompanyCertificates = "xxfabout_us_certificates"
}












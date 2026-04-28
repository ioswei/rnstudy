//
//  QAnalyticsPublicEventFunction.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2020/11/10.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//


import typealias SiSYPHEBase.Function
import UIKit
// import GrowingAutoTrackKit

/// 分享渠道事件
enum ImageShareViewStyle {
    /// 阅历分享渠道
    case calendarCardShareChannal
    /// 阅读日活动分享渠道
    case readActivityCardShareChannal
    /// 全部评论分享渠道
    case allCommentCardShareChannal
    /// 单条评论分享渠道
    case singleCommentCardShareChannal
    /// 活动榜单分享渠道
    case activityListLinksShareChannal
    /// 书单链接分享渠道
    case bookLinksShareChannal
    /// 书单卡片分享渠道
    case bookCardShareChannal
    /// 商品链接分享渠道
    case goodsLinksShareChannal
    /// 商品卡片分享渠道
    case goodsCardShareChannal
    /// 个人主页卡片分享渠道
    case personalCardShareChannal
    /// 门店链接分享渠道
    case storeLinksShareChannal
    /// 门店卡片分享渠道
    case storeCardShareChannal
    /// 问闻书店链接分享渠道
    case winwillLinkShareChannel
    /// 问闻书店海报分享渠道
    case winwillCardShareChannel
    /// 千闻千问链接分享渠道
    case questionLinkShareChannel
    /// 千闻千问海报分享渠道
    case questionCardShareChannel
    /// 文化活动链接分享渠道
    case activityLinkShareChannel
    /// 文化活动海报分享渠道
    case activityCardShareChannel
    /// 作者链接分享渠道
    case authorLinkShareChannel
    /// 巡回活动链接分享渠道
    case tourActivityLinkShareChannel
    /// 文化活动城市页面链接分享渠道
    case activityCityPageLinkShareChannel
    /// 积分活动分享
    case integralActivityLinkShareChannel
    /// 视频链接分享渠道
    case videoLinkShareChannel
    /// 视频海报分享
    case videoCardShareChannel
    /// 小王子图书分享
    case littleKingCardShareChannel
    /// 少儿馆排行榜列表分享
    case childrenRankListShareChannel
    /// ugc书摘,书评,书摘合集 分享
    case ugcBookShareChannal
    /// ugc书摘,书评,书摘合集 卡片分享
    case ugcBookCardShareChannal
    /// 新品速递
    case newBookShareChannal
    /// ugc阅读计划分享渠道
    case readPlanLinkShareChannel
    /// ugc阅读计划
    case readPlanShareChannal
    /// 活动分享海报
    case activityH5ShareChannal
    /// 活动链接分享海报
    case activityH5LinkShareChannal
    /// 30周年活动链接分享
    case yearsActivityH5LinkShareChannal
    /// 30周年活动分享 海报
    case yearsActivityH5PosterShareChannal
    /// 科幻月活动分享
    case scienceFictionShareChannal
    /// 重磅详情分享
    case blockbusterDetailShareChannal
    /// 蓝色勋章
    case blueBage
}

class QAnalyticsPublicEventFunction: NSObject {
    
    /// 分享渠道弹窗开始页面
    /// - Parameter style: ImageShareViewStyle
    class func beginPagePopViewShareChannel(style: ImageShareViewStyle) {
        
    }
    
    /// 分享渠道弹窗结束页面
    /// - Parameter style: ImageShareViewStyle
    class func endPagePopViewShareChannel(style: ImageShareViewStyle) {
        
    }
    /// tabbar底部埋点
    /// - Parameters:
    ///   - oldSelectIndex: oldSelectIndex
    ///   - selectedIndex: selectedIndex
    class func clickTabbar(oldSelectIndex: Int = 0 , selectedIndex: Int = 0) {
        switch  oldSelectIndex {
        case 0:
            if  selectedIndex == 1 {
                Tracker.track(event: SysAnalyticsUpdateEventName.xxfhome_bottom_2.rawValue)
            } else if  selectedIndex == 2 {
                Tracker.track(event: SysAnalyticsUpdateEventName.xxfhome_bottom_3.rawValue)
            } else if selectedIndex == 3 {
                Tracker.track(event: SysAnalyticsUpdateEventName.xxfhome_bottom_4.rawValue)
            }
        case 1:
            if  selectedIndex == 0 {
                Tracker.track(event: SysAnalyticsVirtualStoreEventName.xxfmirrorstore_bottom_1.rawValue)
            } else if  selectedIndex == 2 {
                Tracker.track(event: SysAnalyticsVirtualStoreEventName.xxfmirrorstore_bottom_2.rawValue)
            } else if selectedIndex == 3 {
                Tracker.track(event: SysAnalyticsVirtualStoreEventName.xxfmirrorstore_bottom_3.rawValue)
            }
        case 2:
            if  selectedIndex == 0 {
                Tracker.track(event: SysAnalyticsUpdateEventName.xxfstore_bottom_1.rawValue)
            } else if  selectedIndex == 1 {
                Tracker.track(event: SysAnalyticsUpdateEventName.xxfstore_bottom_2.rawValue)
            } else if selectedIndex == 3 {
                Tracker.track(event: SysAnalyticsUpdateEventName.xxfstore_bottom_4.rawValue)
            }
        case 3:
            if  selectedIndex == 0 {
                Tracker.track(event: SysAnalyticsUpdateEventName.xxfme_bottom_1.rawValue)
            } else if  selectedIndex == 1 {
                Tracker.track(event: SysAnalyticsUpdateEventName.xxfme_bottom_2.rawValue)
            } else if selectedIndex == 2 {
                Tracker.track(event: SysAnalyticsUpdateEventName.xxfme_bottom_3.rawValue)
            }
        default:
            break
        }
    }
    /// 分享渠道
    class func eventShareChannelAnalytics(index: Int, shareEventCategory: ImageShareViewStyle, shareModel: ShareModel?) {
        
        var clickParams = ["share_channel": "微信"]
        switch index {
        case 0:
            clickParams = ["share_channel": "微信"]
        case 1:
            clickParams = ["share_channel": "微信朋友圈"]
        case 2:
            clickParams = ["share_channel": "微博"]
        case 3:
            clickParams = ["share_channel": "下载"]
        case 5:
            clickParams = ["share_channel": "生成海报"]
        default:
            break
        }
        
        switch shareEventCategory {
            /// 全部评论分享渠道
        case .allCommentCardShareChannal:
            Tracker.track(event: SysAnalyticsShareChannelEventName.clickAllCommentCardShareChannel.rawValue, properties: clickParams)
            /// 单条评论分享渠道
        case .singleCommentCardShareChannal:
            Tracker.track(event: SysAnalyticsShareChannelEventName.clicksSingleCommentCardShareChannel.rawValue, properties: clickParams)
            ///作者分享链接分享渠道
        case .authorLinkShareChannel:
            Tracker.track(event: SysAnalyticsShareChannelEventName.xxfwriter_share.rawValue, properties: clickParams)
            ///巡回活动链接分享渠道
        case .tourActivityLinkShareChannel:
            Tracker.track(event: SysAnalyticsShareChannelEventName.xxfactivity_tour_share.rawValue, properties: clickParams)
            ///单城市活动链接分享渠道
        case .activityCityPageLinkShareChannel:
            Tracker.track(event: SysAnalyticsShareChannelEventName.xxfactivity_city_share.rawValue, properties: clickParams)
            ///文化活动详情链接分享渠道
        case .activityLinkShareChannel:
            Tracker.track(event: SysAnalyticsShareChannelEventName.xxfactivity_detail_share_channel.rawValue, properties: clickParams)
            ///文化活动详情海报分享渠道
        case .activityCardShareChannel:
            Tracker.track(event: SysAnalyticsShareChannelEventName.xxfactivity_detail_card_share.rawValue, properties: clickParams)
        default:
            break
        }
    }
}

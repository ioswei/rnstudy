//
//  BlockbusterModel.swift
//  SISYPHE
//
//  Created by 王科茗 on 2023/9/22.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSON
import UIKit

class BlockbusterModel: HandyJSON,Equatable {
    static func == (lhs: BlockbusterModel, rhs: BlockbusterModel) -> Bool {
        return lhs.wantedAvatarString == rhs.wantedAvatarString && lhs.homeTitle == rhs.homeTitle && lhs.homeSubTitle == rhs.homeSubTitle
    }

/// 首页背景 string
    var homeBackgroundColor:String = "#FFFFFF"
    var themeColor: UIColor = .clear
/// 日期标签 string
    var homeDateTag:String = ""
/// 封面图 string
    var homeImageUrl:String = ""
/// 商品副标题 string
    var homeSubTitle:String = ""
/// 商品标题 string
    var homeTitle:String = ""
/// 封面视频 string
    var homeVideoUrl:String = ""
/// 商品是否开售 boolean
    var openSale:Bool = false
/// 发售日历Id integer
    var releaseCalendarId:String = ""
/// 发售日期 string
    var releaseDate:String = ""
/// 发售时间 string
    var releaseTime:String = ""
/// 开售按钮文案 string
    var saleButtonShow:String = ""
/// 开售时间戳 integer
    var saleTimeStamp:CGFloat = 0
/// 今日开售 boolean
    var todaySale:Bool = false
/// 想要状态
    var wanted:Bool = false
/// 本地数组，数据结构改变做映射
    var wantedAvatarString:[String] = [String]()
/// 想要人数头像 array
    var wantedAvatarUrl:[BlockbusterAvatarModel] = []
/// 想要人数 integer
    var wantedNum:Int = 0
    
    var wantedIndex = 0

    /// 跳转类型
    var linkType: QNewLinkType = .NONE

    /// 跳转名称    string
    var skipName = ""

    /// 跳转值
    var skipValue = ""

    /// 二级跳转类型
    var subSkipType: Int = 0

    /// 二级跳转值
    var subSkipValue = ""

    /// 卡片跳转类型(1-重磅详情页,2-其它页面)
    var cardLinkType = 1

    /// 跳转开始时间戳
    var cardLinkStartTimeStamp: TimeInterval = 0

    /// 跳转结束时间戳
    var cardLinkEndTimeStamp: TimeInterval = 0

    /// 可跳转的时间秒数
    var cardLinkSeconds: Int = 0
    
    required init() {}

    func didFinishMapping() {
        handleWantedAvatarString()
//        wantedAvatarString.removeAll()
        themeColor = .adapterColor(homeBackgroundColor)
//        for item in wantedAvatarUrl {
//            wantedAvatarString.append(item.url)
//        }
        
        func isDateInFuture(_ seconds: TimeInterval) -> Bool {
            let date = Date(timeIntervalSince1970: seconds)
            return date > QSign.shared.getSystemTime()
        }

        if !isDateInFuture(cardLinkEndTimeStamp) || isDateInFuture(cardLinkStartTimeStamp) {
            cardLinkType = 1
        }
       
        cardLinkSeconds = Int(cardLinkEndTimeStamp - cardLinkStartTimeStamp)
    }
    
    private func handleWantedAvatarString() {
        wantedAvatarString.removeAll()
        for item in wantedAvatarUrl {
            wantedAvatarString.append(item.url)
        }
    }
    
    func handlyWantedUrl() {
        if wanted == true {
            if let _ = wantedAvatarUrl.firstIndex(where: { $0.userCode == SiSYPHEAuth.userModel?.userCode ?? ""}) {
                   
            } else {
                let model = BlockbusterAvatarModel()
                model.userCode = SiSYPHEAuth.userModel?.userCode ?? ""
                model.url = SiSYPHEAuth.userModel?.avatarUrl ?? ""
                wantedAvatarUrl.append(model)
            }
        } else {
            if let index = wantedAvatarUrl.firstIndex(where: { $0.userCode == SiSYPHEAuth.userModel?.userCode ?? ""}) {
                wantedAvatarUrl.remove(at: index)
            }
        }
        handleWantedAvatarString()
    }
}

class BlockbusterAvatarModel: HandyJSON {
    required init() {}
    var userCode:String = ""
    var url:String = ""
}

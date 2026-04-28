//
//  SIShareModel.swift
//  SISYPHE
//
//  Created by awl on 2024/7/16.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

//MARK: - 分享
class SIShareBaseInfo: Codable {
    
    /** 分享地址，(必传) */
    public var shareUrl: String = ""
      /** 分享标题 */
    public var shareTitle: String = ""
      /** 分享简介 */
    public var shareDescribe: String = ""
      /** 分享图链接 */
    public var shareImg: String = ""
      /** 分享正方形图链接 */
    public var shareSquareImg: String = ""
      /** 分享海报图图链接 */
    public var posterImg: String = ""
    
    public required init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let shareUrl = try? container.decode(String.self, forKey: CodingKeys.shareUrl) {
            self.shareUrl = shareUrl
        }
        if let shareTitle = try? container.decode(String.self, forKey: CodingKeys.shareTitle) {
            self.shareTitle = shareTitle
        }
        if let shareDescribe = try? container.decode(String.self, forKey: CodingKeys.shareDescribe) {
            self.shareDescribe = shareDescribe
        }
        if let shareImg = try? container.decode(String.self, forKey: CodingKeys.shareImg) {
            self.shareImg = shareImg
        }
        if let shareSquareImg = try? container.decode(String.self, forKey: CodingKeys.shareSquareImg) {
            self.shareSquareImg = shareSquareImg
        }
        if let posterImg = try? container.decode(String.self, forKey: CodingKeys.posterImg) {
            self.posterImg = posterImg
        }
    }
    
    enum CodingKeys: String, CodingKey {
        case shareUrl
        case shareTitle
        case shareDescribe
        case shareImg
        case shareSquareImg
        case posterImg
    }
    
}

class SIShareInfo: SIShareBaseInfo {
    
    //分享类型
    enum ShareInfoPageType: String, Codable {
        case DEFAULT = "DEFAULT" //通用分享
        case BLUE_LOCK_RANK = "BLUE_LOCK_RANK" //蓝色禁区-投票
        case BLUE_LOCK_PARTNER = "BLUE_LOCK_PARTNER" //蓝色禁区-搭档
        case BADGE = "BADGE" //蓝色禁区-勋章
    }
    
    // 不渲染底部（二维码）
    public var noBottom: Bool = false
     /** 分享类型 (必传)  */
    public var pageType: ShareInfoPageType = .DEFAULT
     /** 是否需要展示海报 */
    public var needPoster: Bool?
     /** 自定义渲染数据 */
    @SIJSON var renderData: Any?
     /** 埋点数据 */
    @SIJSON var eventTrackingData: Any?
     /** 其余数据 */
    @SIJSON var extraData: Any?
    
    public required init(from decoder: Decoder) throws {
        try super.init(from: decoder)
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let noBottom = try? container.decode(Bool.self, forKey: CodingKeys.noBottom) {
            self.noBottom = noBottom
        }
        if let pageType = try? container.decode(ShareInfoPageType.self, forKey: CodingKeys.pageType) {
            self.pageType = pageType
        }
        if let needPoster = try? container.decode(Bool.self, forKey: CodingKeys.needPoster) {
            self.needPoster = needPoster
        }
        if let renderData = try? container.decode(SIJSON.self, forKey: CodingKeys.renderData) {
            self.renderData = renderData.wrappedValue
        }
        if let eventTrackingData = try? container.decode(SIJSON.self, forKey: CodingKeys.eventTrackingData) {
            self.eventTrackingData = eventTrackingData.wrappedValue
        }
        if let extraData = try? container.decode(SIJSON.self, forKey: CodingKeys.extraData) {
            self.extraData = extraData.wrappedValue
        }
    }
    
    enum CodingKeys: String, CodingKey {
        case noBottom
        case pageType
        case needPoster
        case renderData
        case eventTrackingData
        case extraData
    }
}

public enum SIShareChannelEnum: String, Codable {
    case wechat
    case moments
    case weibo
    case innerApp
}

class SIAppShareInfo: SIShareInfo {
    /** 如果 channels 为空，默认分享全部，如果传一个则直接打开该分享 */
    public var channels: [SIShareChannelEnum] = []
    /** ios 不支持分渠道分享，安卓可以 **/
    /** 站内 */
    public var innerApp: SIShareInfo?
    /** 微信 */
    public var wechat: SIShareInfo?
    /** 朋友圈 */
    public var moments: SIShareInfo?
    /** 微博 */
    public var weibo: SIShareInfo?
    
    public required init(from decoder: Decoder) throws {
        try super.init(from: decoder)
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let channels = try? container.decode([SIShareChannelEnum].self, forKey: CodingKeys.channels) {
            self.channels = channels
        }
        if let innerApp = try? container.decode(SIShareInfo.self, forKey: CodingKeys.innerApp) {
            self.innerApp = innerApp
        }
        if let wechat = try? container.decode(SIShareInfo.self, forKey: CodingKeys.wechat) {
            self.wechat = wechat
        }
        if let moments = try? container.decode(SIShareInfo.self, forKey: CodingKeys.moments) {
            self.moments = moments
        }
        if let weibo = try? container.decode(SIShareInfo.self, forKey: CodingKeys.weibo) {
            self.weibo = weibo
        }
    }
    
    enum CodingKeys: String, CodingKey {
        case channels
        case innerApp
        case wechat
        case moments
        case weibo
    }
    
}

/// 搭档分享
class SISharePartnerModel: Codable {
    
    var rankData: SIShareRankModel?
    
    var rankList: [SIBLRankListItemShareModel]?
    
    public required init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)

        if let rankData = try? container.decode(SIShareRankModel.self, forKey: CodingKeys.rankData) {
            self.rankData = rankData
        }
        
        if let rankList = try? container.decode([SIBLRankListItemShareModel].self, forKey: CodingKeys.rankList) {
            self.rankList = rankList
            
        }

    }
    
    // 分享预加载所有图片
    func getAllRoleImages() -> [String] {
        var imageArray: [String] = []
        
        rankList?.forEach { item in
            item.roleInfo?.forEach { role in
                imageArray.append(role.img)
            }
        }
        

        rankData?.roleInfo.forEach { role in
            imageArray.append(role.img)
        }

        if PersonalInfo.instance.avatarUrl.count > 0 {
            imageArray.append(PersonalInfo.instance.avatarUrl)
        }
        
        
        return imageArray
    }
    
    enum CodingKeys: String, CodingKey {
        case rankData
        case rankList
    }
}


class SIShareRankModel: Codable {
    /** 角色信息（2 个人） */
    var roleInfo: [SIShareRoleModel] = [SIShareRoleModel]()
    /** 组合角色编码 */
    var comboRoleCode = ""
    /** 总票数 */
    var num = 0
    /** 排名 */
    var rankNum = 0
    /** 我投票的票数 */
    var myRankNum = 0

    public required init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        
        if let roleInfo = try? container.decode([SIShareRoleModel].self, forKey: CodingKeys.roleInfo) {
            self.roleInfo = roleInfo
        }
        
        if let comboRoleCode = try? container.decode(String.self, forKey: CodingKeys.comboRoleCode) {
            self.comboRoleCode = comboRoleCode
        }

        if let num = try? container.decode(Int.self, forKey: CodingKeys.num) {
            self.num = num
        }

        if let rankNum = try? container.decode(Int.self, forKey: CodingKeys.rankNum) {
            self.rankNum = rankNum
        }
        
        if let myRankNum = try? container.decode(Int.self, forKey: CodingKeys.myRankNum) {
            self.myRankNum = myRankNum
        }
        
    }
    
    enum CodingKeys: String, CodingKey {
        case roleInfo
        case comboRoleCode
        case num
        case rankNum
        case myRankNum
    }
    
}

/// 角色分享
class SIShareRoleModel: Codable {
    ///角色图片
    var img = ""
    ///角色名
    var name = ""

    public required init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        
        if let img = try? container.decode(String.self, forKey: CodingKeys.img) {
            self.img = img
        }
        
        if let name = try? container.decode(String.self, forKey: CodingKeys.name) {
            self.name = name
        }
    }
    
    enum CodingKeys: String, CodingKey {
        case img
        case name
    }
    
}

/// 蓝色勋章
class SIBlueBageShareModel: Codable {
    var badgeInfo: SIBlueBageShareInfoModel?

    public required init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let badgeInfo = try? container.decode(SIBlueBageShareInfoModel.self, forKey: CodingKeys.badgeInfo) {
            self.badgeInfo = badgeInfo
        }
    }
}

/// 蓝色勋章
class SIBlueBageShareInfoModel: Codable {
    /** 勋章编码 */
    var badgeCode = ""
    /** 勋章图 */
    var badgeImage = ""
    /** 勋章背景图 */
    var badgeBgImage = ""
    /** 勋章名称 */
    var badgeName = ""
    /** 勋章描述 */
    var badgeRemark = ""
    /** 获取时间(yyyy.M.d) */
    var getTime = ""
    /** 排名 */
    var rank = 0

    public required init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)

        if let badgeCode = try? container.decode(String.self, forKey: CodingKeys.badgeCode) {
            self.badgeCode = badgeCode
        }

        if let badgeImage = try? container.decode(String.self, forKey: CodingKeys.badgeImage) {
            self.badgeImage = badgeImage
        }

        if let badgeBgImage = try? container.decode(String.self, forKey: CodingKeys.badgeBgImage) {
            self.badgeBgImage = badgeBgImage
        }

        if let badgeName = try? container.decode(String.self, forKey: CodingKeys.badgeName) {
            self.badgeName = badgeName
        }

        if let badgeRemark = try? container.decode(String.self, forKey: CodingKeys.badgeRemark) {
            self.badgeRemark = badgeRemark
        }

        if let getTime = try? container.decode(String.self, forKey: CodingKeys.getTime) {
            self.getTime = getTime
        }

        if let rank = try? container.decode(Int.self, forKey: CodingKeys.rank) {
            self.rank = rank
        }
    }
}


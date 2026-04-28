//
//  VideoDetailModel.swift
//  SISYPHE
//
//  Created by 张晨曦 on 2022/9/1.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import protocol HandyJSON.HandyJSON
import Foundation

class VideoDetailModel: HandyJSON {
    /// 视频基本信息
    var videoBaseFrontDTO = VideoBaseInfo()
    /// 人物
    var videoRelatedPersonFrontDTO = [VideoPerson]()
    /// 相关好物
    var goodsSearchResponseDTO = [ArticleGoodsModel]()
    /// 评论列表
    var appCommentListV2DTOS = [CommentList]()
    /// 更多推荐 - 视频
    var moreVideoBaseFrontDTOS = [MoreRecommendVideo]()
    /// 更多推荐 - 文章
    var moreArticleRecommends = [MoreRecommendArticle]()
    /// h5分享页面地址
    var shareUrl = ""
    /// 点赞数
    var thumbsUpNum = 0
    /// 评论数
    var commentNum = 0
    /// 收藏数
    var collectionNum = 0
    /// 浏览数
    var viewNum = 0
    /// 是否收藏
    var isCollection = false
    /// 是否点赞
    var isThumbsUp = false
    ///视频发布者信息
    var pushUser = FollowUserModel()
    
    var thumbsUpCountStr: String {
        if thumbsUpNum == 0 {
            return ""
        }
        return thumbsUpNum < 1000 ? "\(thumbsUpNum)" : "999+"
    }

    var commentCountStr: String {
        if commentNum == 0 {
            return ""
        }
        return commentNum < 1000 ? "\(commentNum)" : "999+"
    }

    var collectionCountStr: String {
        if collectionNum == 0 {
            return ""
        }
        return collectionNum < 1000 ? "\(collectionNum)" : "999+"
    }

    func getThumbsUpCountStr(number: Int = 0) -> String {
        if number == 0 {
            return ""
        }
        return number < 1000 ? "\(number)" : "999+"
    }

    func getCollectionCountStr(number: Int = 0) -> String {
        if number == 0 {
            return ""
        }
        return number < 1000 ? "\(number)" : "999+"
    }
    
    required init() {}
}

class VideoBaseInfo: HandyJSON {
    /// 视频首次发布时间
    var firstReleaseTime = ""
    /// 视频播放次数
    var playCount = 0
    /// 视频简介
    var videoDescribe = ""
    /// 视频时长
    var videoDuration = 0
    /// 视频id
    var videoId = ""
    /// 视频图片
    var videoImgUrl = ""
    /// 视频标题
    var videoTitle = ""
    /// 视频播放地址
    var videoUrl = ""
    /// 视频状态 ：0创作中,1待审核,2审核未通过,3待发布,4已发布, 5已下架,6 已删除
    var status = 0
    
    /// 显示播放次数
    var displayViewCount = ""
    
    func didFinishMapping() {
        if playCount > 10000 {
            let count = playCount / 1000
            self.displayViewCount = String(format: "%.1f", CGFloat(count)/10.0) + "w"
        }else{
            self.displayViewCount = "\(playCount)"
        }
    }
    
    required init() {}
}

class VideoPerson: HandyJSON {
    /// 图片地址
    var personageImgUrl = ""
    /// 人物名称
    var personageName = ""
    /// 简介
    var describe = ""
    /// 人物类型：1站内作者 2嘉宾
    var personageType = ""
    /// 关联人物id
    var personageId = ""
    
    required init() {}
}

class CommentList: HandyJSON {
    /// 头像
    var avatarUrl = ""
    /// 昵称
    var name = ""
    /// 评价内容
    var content = ""
    /// 时间戳
    var createTimeLong: Double = 0.0
    /// 请求的ip所属地
    var ipAddress = ""
    
    /// 点赞数
    var thumbsUp = 0
    /// 是否点赞： 0点赞 1未点赞
    var hasThumbsUp = 0
    /// 评论ID
    var commentCode = ""
    /// 关联类型 1文章2阅历 ,
    var refType: CommentRefType = .article
    /// 用户状态
    var status = PersonalStatus.normal
    /// 性别 UNKNOWN 未知 | MALE 男 | FEMALE女 = ['UNKNOWN', 'MALE', 'FEMALE'],
    var gender: String = "UNKNOWN"
    /// 默认头像
    var deaultImage: UIImage {
        if gender == "FEMALE" {
            return R.image.pld_avatar_female()!
        } else {
            return R.image.pld_avatar_male()!
        }
    }
    /// 是否是官方账号
    var isOfficialAccount: Bool = false
    
    /// 用户身份认证信息
    var userIdentityInfoResponses: [UserIdentityModel]?
    /// 官方
    var officialIdentityInfo: UserIdentityModel?
    /// 官方V
    var officialIdentityImageUrl = ""

    /// 展示ip
    var showIpAddress = ""
    func didFinishMapping() {
        if ipAddress.count == 0 {
            showIpAddress = ""
        }else{
            showIpAddress = "来自" + ipAddress
        }
        officialIdentityInfo = userIdentityInfoResponses?.first(where: {$0.identityCode == SSIdentityCodeType.officialLogo.rawValue})
        if let item = officialIdentityInfo {
            isOfficialAccount = true
            officialIdentityImageUrl = item.identityIconUrl ?? ""
        }
    }
    
    required init() {}
}

class MoreRecommendVideo: HandyJSON, Equatable {
    static func == (lhs: MoreRecommendVideo, rhs: MoreRecommendVideo) -> Bool {
        return lhs.videoId == rhs.videoId
    }
    
    /// 视频首次发布时间
    var firstReleaseTime = ""
    /// 视频播放次数
    var playCount = 0 {
        didSet {
            self.didFinishMapping()
        }
    }
    /// 视频简介
    var videoDescribe = ""
    /// 视频时长
    var videoDuration = 0
    /// 视频id
    var videoId = ""
    /// 视频图片
    var videoImgUrl = ""
    /// 视频标题
    var videoTitle = ""
    /// 视频播放地址
    var videoUrl = ""
    /// 收藏/点赞  时间
    var operationTime = ""
    /// 是否收藏
    var isCollection = true
    
    /// 是否是点赞列表
    var isZanList = false
    
    /// 显示播放次数
    var displayViewCount = ""
    
    func didFinishMapping() {
        if playCount > 10000 {
            let count = playCount/1000
            self.displayViewCount = String(format: "%.1f", CGFloat(count)/10.0) + "w"
        }else{
            self.displayViewCount = "\(playCount)"
        }
    }
    
    required init() {}
}

class MoreRecommendArticle: HandyJSON {
    /// 文章ID
    var articleId = ""
    /// 文章简介
    var description = ""
    /// 商品数量
    var goodsCount = ""
    /// spu封面
    var img = ""
    /// 标题
    var title = ""
   
    required init() {}
}

// 获取视频热数据
class VideoHotDataModel: HandyJSON {
    /// 视频ID
    var videoId = ""
    /// 浏览数
    var viewNum = 0
   
    required init() {}
}

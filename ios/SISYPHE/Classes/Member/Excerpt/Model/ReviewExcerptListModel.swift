//
//  ReviewExcerptListModel.swift
//  SISYPHE
//
//  Created by Somer.King on 2022/11/28.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSONEnum
import protocol HandyJSON.HandyJSON
import UIKit
import Kingfisher

/// 1-书评,2-书摘,3-视频,4-书单,5-阅读动态,可用值:1,2,3,4,5
enum ReviewType:Int, HandyJSONEnum {
    case all = 0
    case review = 1
    case excerpt = 2
    case video = 3
    case readList = 4
    case readDynamic = 5
}

/// 0-待审核,1-审核通过,2-审核未通过,3-屏蔽,可用值:0,1,2,3
enum ExamineStateType:Int, HandyJSONEnum {
    case notCheck = 0
    case success = 1
    case failed = 2
    case shield = 3
}

class ReviewExcerptListModel: HandyJSON, Equatable {
    static func == (lhs: ReviewExcerptListModel, rhs: ReviewExcerptListModel) -> Bool {
        return lhs.currentDataInfo.reviewId == rhs.currentDataInfo.reviewId
    }
    ///  阅读月 书单
    var readBookInfo:ReviewModel = ReviewModel()
    ///  阅读月 阅读动态
    var readTrendsInfo:ReviewModel = ReviewModel()
    var examineState: ExamineStateType = .notCheck
    var currentDataInfo: ReviewModel = ReviewModel()
    ///  书摘信息，资源为书摘时有值
    var reviewAbstract:ReviewModel = ReviewModel()
    ///  书评信息，资源为书评时有值
    var reviewComment:ReviewModel = ReviewModel()
    ///  书评书摘扩展信息
    var reviewToolDTO:ReviewToolModel = ReviewToolModel()
    var reviewType: ReviewType = .all
    ///  用户信息
    var reviewUser: FollowUserModel = FollowUserModel()
    /// 需要展示的勋章信息，如果为null ，则不需要展示
    var userBadge: AwardDetailModel?
    ///视频内容
    var reviewVideo: ReviewVideoCategoryModel = ReviewVideoCategoryModel()
    /// 评论条数
    var commentCount = 0
    /// 评论详情顶部
    var commentDetailTop: Bool = false
    /// 分享模型
    var shareModel: ShareModel = ShareModel()
    ///推荐更多列表，底部 名称
    var moreTitle: String = ""
    var moreIsBook: Bool = false
    
    func didFinishMapping() {
        if reviewType == .excerpt {
            currentDataInfo = reviewAbstract
        } else if reviewType == .review {
            currentDataInfo = reviewComment
        } else if reviewType == .readList {
            currentDataInfo = readBookInfo
        } else if reviewType == .readDynamic {
            currentDataInfo = readTrendsInfo
        }
        //推荐更多列表
        if subTitle?.count ?? 0 > 0 {
            moreTitle = subTitle ?? ""
            if moreTitle.last == "》" {
                moreTitle.removeLast()
                moreIsBook = true
            }
        } else {
            moreTitle = reviewUser.nickName
        }
        self.shareModel = self.getShareModel()
    }
    ///
    var isMessageList: Bool = false
    /// 返回错误
    var responseType: QResp = .success
    /// 推荐列表，同作者 同书籍 时的 底部作者展示
    var subTitle: String?
    
    required init() {}
}


extension ReviewExcerptListModel {
    
    /// 返回阅读活动分享模型
    func getReadAcitvityShareModel() -> ShareModel {
        let shareModel = ShareModel()
        shareModel.readActivityModel = self
        return shareModel
    }
    
    func getShareModel() -> ShareModel {
        let shareModel = ShareModel()

        // 链接相关
        shareModel.shareUrl = currentDataInfo.codePath
        
        shareModel.desc = currentDataInfo.reviewTitle
        shareModel.shareType = 11
        shareModel.coverImage = currentDataInfo.reviewGoodsInfo.appImgUrl
        
        if let url = URL(string: currentDataInfo.reviewGoodsInfo.appImgUrl) {
            KingfisherManager.shared.retrieveImage(with: url) { result in
                switch result {
                case .success(let imageResult):
                    shareModel.thumbImage = imageResult.image.compressed(quality: 0.02)
                default:
                    break
                }
            }
        }
        
        // 海报相关
        let ugcModel = UGCShareModel()
        if reviewType == .excerpt { //书摘
            shareModel.sinaTitle = "\(reviewUser.nickName) 为你推荐了一篇书摘"
            shareModel.title = "\(reviewUser.nickName) 为你推荐了一篇书摘"
            shareModel.inAppTitle = "为你推荐一篇书摘"
        } else { //书评
            shareModel.sinaTitle = "\(reviewUser.nickName) 为你推荐了一篇书评 \(currentDataInfo.reviewTitle)"
            shareModel.title = "\(reviewUser.nickName) 为你推荐了一篇书评"
            shareModel.inAppTitle = "为你推荐一篇书评"
        }
        ugcModel.coverImageUrl = currentDataInfo.reviewGoodsInfo.appImgUrl
        ugcModel.spuName = currentDataInfo.reviewGoodsInfo.appShowName
        ugcModel.authorName = currentDataInfo.reviewGoodsInfo.authorName
        ugcModel.pressName = currentDataInfo.reviewGoodsInfo.pressName
        ugcModel.pageNum = currentDataInfo.pageNum
        ugcModel.codeId = currentDataInfo.reviewId
        
        
        ugcModel.shareTime = QDate.timeTransYearFormat(timeStamp: currentDataInfo.createTime)
        
        ugcModel.avatarUrl = reviewUser.avatarUrl
        
        if reviewUser.nickName.count > 12 {
            ugcModel.userName = reviewUser.nickName.prefix(12) + "..."
        } else {
            ugcModel.userName = reviewUser.nickName
        }
        ugcModel.genderType = reviewUser.genderType
        
        ugcModel.digestTitle = currentDataInfo.reviewTitle
        ugcModel.digestNote = currentDataInfo.reviewContext
        
        ugcModel.commentTitle = currentDataInfo.reviewTitle
        ugcModel.commentContent = currentDataInfo.reviewContext
        
        shareModel.ugcModel = ugcModel
        return shareModel
    }
}

/// 书评书摘扩展信息
class ReviewToolModel: HandyJSON {
    var collectCount = 0
    /// 当前用户是否收藏
    var collectSelf = false
    var commentCount = 0
    var thumbsCount = 0
    /// 当前用户是否点赞
    var thumbsSelf = false
    var thumbsTime = ""
    var collectTime = ""
    
    // 处理后的点赞/评论/收藏
    var thumbsUpCountStr: String {
        if thumbsCount < 0 {
            return "0"
        }
        return thumbsCount < 1000 ? "\(thumbsCount)" : "999+"
    }

    var commentCountStr: String {
        if commentCount < 0 {
            return "0"
        }
        return commentCount < 1000 ? "\(commentCount)" : "999+"
    }
    
    var collectCountStr: String {
        if collectCount < 0 {
            return "0"
        }
        return collectCount < 1000 ? "\(collectCount)" : "999+"
    }

    required init() {}
}

//
//  BookDetailCommentModel.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2020/4/26.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import Foundation
import protocol HandyJSON.HandyJSON
import UIKit

class BookDetailCommentModel: HandyJSON {
    /// 总的评论数
    var total = 0
    /// 评论列表
    var list: [BookDetailCommentListModel]?
    /// 当前页码
    var pageNum = 1
    /// 评论页码步长
    var pageSize = 1
    /// 步长
    var size = 1
    ///
    var startRow = 1
    ///
    var endRow = 1
    ///
    var pages = 1
    ///
    var prePage = 1
    ///
    var nextPage = 1
    ///
    var isFirstPage = true
    ///
    var isLastPage = false
    ///
    var hasPreviousPage = false
    ///
    var hasNextPage = false
    ///
    var navigatePages = 1
    ///
    var navigatepageNums = [Int].self
    ///
    var navigateFirstPage = 1
    ///
    var navigateLastPage = 1

    required init() {
    }
}

class BookDetailCommentListModel: HandyJSON {
    // 评论id
    var commentId: String?
    /// 当前商品id
    var productId: String?
    /// 用户id
    var creatorId: String?
    var commentRealAvatar: String? {
        var tmp: String?
        if creatorWeChatHeadImg != nil && creatorWeChatHeadImg!.count > 0 {
            tmp = creatorWeChatHeadImg!
        }
        if creatorAvatar != nil && creatorAvatar!.count > 0 {
            tmp = creatorAvatar!
        }
        return tmp
    }

    /// 用户头像
    var creatorAvatar: String?
    /// 用户昵称
    var creatorName: String?
    /// 用户头像
    var creatorWeChatHeadImg: String?
    /// 用户昵称
    var creatorWeChatNickName: String?
    /// 用户昵称
    var content: String?
    /// 点赞数
    var thumbsUp: Int = 0
    /// 是否是本人的
    var isOwner: Bool = false
    // 点赞文案
    var likeStr: String? {
        if thumbsUp == 0 {
            return ""
        }
        if thumbsUp > 100000 {
            return "10w+"
        }
        return String(describing: thumbsUp)
    }

    var commentCnt = 0
    /// 底部评论数
    var commentCntStr: String? {
        return "共\(commentCnt > 100000 ? "10w+" : String(describing: commentCnt))条回复>"
    }

    ///
    var commentTime: String?
    ///
    var isThumbsUp = false
    /// 点赞图片
    var likeImg: UIImage {
        if isThumbsUp {
            // 点过的
            return UIImage(named: "ic_comment_like")!
        } else {
            return UIImage(named: "ic_comment_unlike")!
        }
    }

    required init() {
    }
}

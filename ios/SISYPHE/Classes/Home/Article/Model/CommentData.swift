//
//  CommentData.swift
//  SISYPHE
//
//  Created by liyuanbo on 2019/12/3.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import protocol HandyJSON.HandyJSON
import Foundation
import HandyJSON

class CommentData: HandyJSON {
    var total: Int?
    var list: [CommentModel]?
    var isFirstPage: Bool {
        return pageNum <= 1
    }
    var isLastPage: Bool {
        return pageNum >= pages
    }
    ///当前页码
    var pageNum: Int = 1
    ///总页书
    var pages: Int = 1

    required init() {

    }
}

class CommentModel: HandyJSON {
    var topCommentId: String?
    var commentId: String?
    ///评论内容
    var content: String?
    ///创建时间
    var createTime: String?
    ///评论人用户头像
    var creatorAvatar: String?
    ///性别
    var sex: QGenderType = .none
    ///产品id
    var booklistId: String?
    var bookId: String?
    var repliedCommentId: String?
    var repliedUserId: String?
    var parentId: String?
    var replyCount: Int?
    var userId: String?
    var node: CommentModel?
    var userName: String?
    var wechatHeadImg: String?
    var headImg: String?

    ///评论人微信头像
    var creatorWeChatNickName: String?
    ///评论人微信昵称
    var creatorWeChatHeadImg: String?
    ///根据微信头像以及系统头像综合出来的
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
    ///点赞图片
    var likeImg: UIImage {
        if isThumb {
            //点过的
            return UIImage.init(named: "ic_comment_like")!
        } else {
            return UIImage.init(named: "ic_comment_unlike")!
        }
    }
    //点赞文案
    var likeStr: String? {
        if thumbCount == 0 {
            return ""
        }
        if thumbCount > 100000 {
            return "10w+"
        }
        return String(describing: thumbCount)
    }
    ///评论人用户ID
    var commentID: String?
    ///评论人用户ID
    var creatorId: String?
    ///评论人用户名称
    var creatorName: String = ""
    ///被回复评论id
    //var repliedCommentId:String?
    ///被回复用户头像
    var repliedCustomerAvatar: String?
    ///被回复用户ID
    var repliedCustomerId: String?
    ///被回复用户名称
    var repliedCustomerName: String = ""
    //是否删除：1 删除，0 未删除，默认 0
    var isDeleted: Bool = false
    //是否本人，0 否，1 是
    var isOwner: Bool = false
    //是否点赞了，0 未点赞，1 已点赞
    var isThumb: Bool = false
    //点赞数
    var thumbCount: Int = 0
    //子评论总数
    var commentCnt: Int = 0
    var childCommentCount: Int {
        return child?.count ?? 0
    }
    ///二级评论
    var child: [CommentModel]?

    required init() {

    }
    public func mapping(mapper: HelpingMapper) {
        mapper <<< self.commentID <-- "id"
    }
}

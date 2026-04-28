//
//  MessageModel.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2020/12/24.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import HandyJSON
import protocol HandyJSON.HandyJSONEnum
import protocol HandyJSON.HandyJSON
import UIKit


/// 消息模型
enum MessageType: Int, HandyJSONEnum {
    /// 无
    case none = 0
    /// 官方消息
    case official = 1
    /// 会员消息
    case member = 2
    /// 订单消息
    case order  = 5
    /// 系统消息
    case system = 7
    /// 评论我的
    case commentMy = 8
    /// 点赞我的
    case thubmsUpMy = 9
    /// 关注
    case followMy = 10
}

class MessageModel: HandyJSON {
    /// 消息ID
    var messageId: String = ""
    /// 消息内容
    var content: String?
    /// 创建时间
    var createTime: String?
    /// 1-已读 0-未读
    var status: Int = 0
    /// 消息类型
    var tag = MessageType.none
    /// 跳转类型
//    var pageType = QLinkType.none
    
    var linkType: QNewLinkType = .NONE
    // 1图书  3是文创
    var subSkipType = 0
    /// 跳转的参数(如：网页就是网页url，书单：书单ID)
    var url: String?
    /// 评论内容
    var appComment: CommentListModel =  CommentListModel()
    /// 点赞内容
    var commentThumbup: CommentListModel =  CommentListModel()
    /// 书摘书评内容
    var review: ReviewExcerptListModel?
    /// 表示当前 书评书摘是否可以显示
    var show = true
    /// 表示当前书评书摘不能显示的原因
    var errorMessage = ""
    /// 关注列表
    var focus: FollowUserModel =  FollowUserModel()
    /// 标题
    var title: String?
    /// 消息图片
    var imageUrl: String?
    /// 本地简写标题
    var localLitle: String? {
        switch tag {
        case .system:
            return "系统通知"
        case .member:
            return "会员消息"
        case .order:
            return "订单消息"
        case .official:
            return "官方消息"
        default:
            return "官方消息"
        }
    }

    ///展示时间
    var timeYMD: String {
        return createTime?.dateTimeIOS15_4?.si.stringIOS15_4(withFormat: "yyyy-MM-dd") ?? ""
    }
    ///本地展示图标
    var icon: UIImage? {
        switch tag {
        case .system:
            return R.image.messageCenter_notification()
        case .member:
            return R.image.ic_message_vip()
        case .order:
            return R.image.messageCenter_order()
        case .official:
            return R.image.ic_message_xixifu()
        default:
            return R.image.ic_message_xixifu()
        }
    }
    required init() {

    }

    func mapping(mapper: HelpingMapper) {
        mapper <<<
            self.messageId <-- "id"
    }
    
    func didFinishMapping() {
        if self.review != nil && !self.show {
            self.appComment.parentDTO.showStatus = 1
        }
    }
}

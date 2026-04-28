//
//  CommentListModel.swift
//  SISYPHE
//
//  Created by AWL on 2020/9/17.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//  评论模型


import protocol HandyJSON.HandyJSONEnum
import protocol HandyJSON.HandyJSON
import let SiSYPHEBase.QWidthScreen
import UIKit

/// 审核状态 1待审核 2审核通过 3审核拒绝
enum CommentExamineStateType:Int, HandyJSONEnum {
    case notCheck = 1
    case success = 2
    case failed = 3
}

class CommentListModel: HandyJSON {

    required init() {

    }
    /// 主键
    var id: Int = 0
    
    ///全部一级评论数
    var allComment: Int = 0
    
    /// 展示规则
    var showRule: CommentShowRule = .all
    
    ///全部回复数
    var allReply: Int = 0
    ///头像
    var avatarUrl: String = ""
    ///评论ID
    var commentCode: String = ""
    ///评价内容
    var content: String = ""
    /// 审核状态
    var auditStatus: CommentExamineStateType = .notCheck
    ///评价内容
    var contentAttributedString = NSMutableAttributedString()
    
    ///时间
    var createTime: String = ""
    ///时间,时间戳
    var createTimeLong: Double = 0.0
    ///是否点赞 0点赞 1未点赞 ,
    var hasThumbsUp: Int = 0
    ///不显示原因
    var hideReason: String = ""
    /// 是否是官方账号
    var isOfficialAccount: Bool = false
    /// 用户身份认证信息
    var userIdentityInfoResponses: [UserIdentityModel]?
    /// 官方
    var officialIdentityInfo: UserIdentityModel?
    /// 官方V
    var officialIdentityImageUrl = ""
    
    ///昵称
    var name: String = ""
    ///父级评论id 顶级评论父级id为0 ,
    var parentCode: String = "0"
    ///手机号 ,
    var phone: String = ""
    /// 区号 ,
    var phoneAreaCode: String = ""
    ///关联ID
    var refId: String?
    ///关联类型 1文章2阅历 3 商品
    var refType: CommentRefType = .article
    /// 商品类型：1.书籍；3.文创；
    var spuType = 0
    ///显示状态（前台） 1不显示 2显示 3仅对自己显示 ,
    var showStatus: Int = 1
    ///点赞数
    var thumbsUp: Int = 0
    ///会员code
    var userCode: String = ""
    /// 性别 UNKNOWN 未知| MALE 男| FEMALE女 = ['UNKNOWN', 'MALE', 'FEMALE'],
    var gender: String = "UNKNOWN"
    /// 用户状态
    var status = PersonalStatus.normal
    ///被回复评论(父级）
    var parentDTO: CommentListParentModel = CommentListParentModel()
    
    ///被回复评论数组
    var childComments: [CommentListModel] = []
    
    /// 评论等级
    var commentLevel: String = ""
    
    /// 点赞时间
    var thumbUpTime = ""
    
    ///评论主体信息
    var appCommentMainDTO: CommentSubjectModel = CommentSubjectModel()

    ///被回复评论(顶级级）
    weak var parentOneLevelItem: CommentListModel?
    
    /// 是否展示显示全部评论
    var showMore = false
    /// 是否展示加载更多按钮
    var hasLoadMore = false
    /// 是否高亮
    var isHighlight = false
    /// 是否是顶部的cell，适配特殊情况下的cell
    var isTopCommentCell = false
    
    /// 是否是第一个二级评论
    var isSubFirst = false
    /// 是否是最后一个二级评论
    var isSubLast = false
    
    /// 是否展开
    var isOpen = false
    
    /// 精选是否置顶（1：置顶 不传或者0为不置顶）
    var top = false
    
    /// 是否加精（1：加精 不传或者0为不加精）
    var adds = false
    
    /// 评论ip地址
    var ipAddress = "未知"
    /// 默认头像
    var deaultImage: UIImage {
        if gender == "FEMALE" {
            return R.image.pld_avatar_female()!
        } else {
            return R.image.pld_avatar_male()!
        }
    }

    var isJudgeLikeAnimation = true
    //点赞文案
    var likeStr: String? {
        if thumbsUp <= 0 {
            return ""
        }
//        if thumbsUp > 100000  {
//            return "10w+"
//        }
        return String(describing: thumbsUp)
    }

    //点赞文案
    func thumbsUpLikeStr(thumbsUp: Int = 0) -> String? {
        if thumbsUp <= 0 {
            return ""
        }
        //        if thumbsUp > 100000  {
        //            return "10w+"
        //        }
        return String(describing: thumbsUp)
    }

    /// 展示ip
    var showIpAddress = ""

    func didFinishMapping() {
        appCommentMainDTO.refType = refType
//        status = .writeOff //测试数据
        if self.status != .writeOff {
            if (self.userIdentityInfoResponses?.filter({$0.identityCode == SSIdentityCodeType.officialLogo.rawValue}))?.first != nil {
                self.isOfficialAccount = true
            }
        }
        if ipAddress.count == 0 {
            showIpAddress = ""
        }else{
            showIpAddress = "来自" + ipAddress
        }
        officialIdentityInfo = userIdentityInfoResponses?.first(where: {$0.identityCode == SSIdentityCodeType.officialLogo.rawValue})
        if let item = officialIdentityInfo {
            officialIdentityImageUrl = item.identityIconUrl ?? ""
        }
    }
    
    /// 我的评论，点赞等页面，当有子评论时计算
    func calculateCommentCellHeight() {
        if parentCode != "0" { // 子评论
            var commentString = ""
            var fontColor = UIColor.x7A7A7A
            let prefix = self.parentDTO.status == .writeOff ? "" : self.parentDTO.name
            if self.parentDTO.showStatus == 1 {
                commentString = "\(prefix)：\(self.parentDTO.hideReason)"
                fontColor = UIColor(hex: 0xC1C1C1)!
            } else {
                commentString = "\(prefix)：\(self.parentDTO.content)"
            }
            let paragraphStyle = NSMutableParagraphStyle()
//            paragraphStyle.lineBreakMode = .byTruncatingTail
//            paragraphStyle.alignment = .left
            paragraphStyle.firstLineHeadIndent = self.parentDTO.status == .writeOff ? 60 : 0
            let attributes: [NSMutableAttributedString.Key: Any] = [
                .font: UIFont.xRegular(12), .paragraphStyle: paragraphStyle, .foregroundColor: fontColor
            ]

//            let attributedString = NSMutableAttributedString(string: commentString)
//            attributedString.addAttribute(.foregroundColor, value: UIColor.adapterColor("#048726"), range: NSRange(location: 0, length: prefix.count+1))
//            attributedString.addAttribute(.font, value: UIFont.xRegular(12), range: NSRange(location: 0, length: prefix.count+1))
//            attributedString.addAttribute(.foregroundColor, value: UIColor.adapterColor("#7A7A7A"), range: NSRange(location: prefix.count + 1, length: attributedString.length - prefix.count - 1))
//            attributedString.addAttribute(.font, value: UIFont.xLight(12), range: NSRange(location: 3, length: attributedString.length - prefix.count - 1))
                        

            let attributedString = NSMutableAttributedString(string: commentString, attributes: attributes)
            self.parentDTO.parentCommentContent = attributedString
            self.parentDTO.parentCommentHeight = attributedString.boundingRect(
                with: CGSize(width: QWidthScreen - 104, height: 1000),
                options: [.usesFontLeading, .usesLineFragmentOrigin],
                context: nil
            ).height
            
            if self.parentDTO.parentCommentHeight > 85 {
                self.parentDTO.parentCommentHeight = 85
            }
        }
    }
    
    func covertListModalToParentModal() -> CommentListParentModel {
        let parentModal = CommentListParentModel()
        parentModal.commentCode = self.commentCode
        parentModal.avatarUrl = self.avatarUrl
        parentModal.content = self.content
        parentModal.allReply = self.allReply
        parentModal.showRule = self.showRule
        parentModal.showMore = self.showMore
        parentModal.id = self.id
        parentModal.name = self.name
        return parentModal
    }
}

class CommentListParentModel: HandyJSON {

    required init() {

    }
    /// 主键
    var id: Int = 0
    
    ///全部一级评论数
    var allComment: Int = 0
    
    /// 展示规则
    var showRule: CommentShowRule = .all
    
    /// 是否展示显示全部评论
    var showMore = false
    
    ///全部回复数
    var allReply: Int = 0
    ///头像
    var avatarUrl: String = ""
    ///评论ID
    var commentCode: String = ""
    ///评价内容
    var content: String = ""
    var createTime: Double = 0.0
    ///时间戳
    var createTimeLong: Double = 0.0
    ///不显示原因
    var hideReason: String = ""
    ///昵称
    var name: String = ""
    ///手机号 ,
    var phone: String = ""
    /// 区号 ,
    var phoneAreaCode: String = ""
    ///关联ID
    var refId: String?
    ///关联类型 1文章2阅历 ,
    var refType: CommentRefType = .article
    ///显示状态（前台） 1不显示 2显示 3仅对自己显示 ,
    var showStatus: Int = 0
    ///会员code
    var userCode: String = ""
    /// 用户状态
    var status = PersonalStatus.normal
    
    /// 评论等级
    var commentLevel: String = ""
    
    /// 我的评论回复的主评论
    var parentCommentContent = NSAttributedString()
    var parentCommentHeight: CGFloat = 41.0
    
    /// 是否展开
    var isOpen = false
    
    /// 是否是官方账号
    var isOfficialAccount: Bool = false
    /// 用户身份认证信息
    var userIdentityInfoResponses: [UserIdentityModel]?
    /// 官方
    var officialIdentityInfo: UserIdentityModel?
    /// 官方V
    var officialIdentityImageUrl = ""
    
    func didFinishMapping() {
        if self.status != .writeOff {
            if (self.userIdentityInfoResponses?.filter({$0.identityCode == SSIdentityCodeType.officialLogo.rawValue}))?.first != nil {
                self.isOfficialAccount = true
            }
        }
        
        officialIdentityInfo = userIdentityInfoResponses?.first(where: {$0.identityCode == SSIdentityCodeType.officialLogo.rawValue})
        if let item = officialIdentityInfo {
            officialIdentityImageUrl = item.identityIconUrl ?? ""
        }
    }
}

class CommentLimitModel: HandyJSON {
    required init() {

    }
    /// 管控消息
    var toast: String = ""
    /// true 启动
    var toggle: Bool = true
}

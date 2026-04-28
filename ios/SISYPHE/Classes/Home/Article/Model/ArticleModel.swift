//
//  ArticleModel.swift
//  SISYPHE
//
//  Created by AWL on 2021/3/5.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import HandyJSON
import protocol HandyJSON.HandyJSONEnum
import protocol HandyJSON.HandyJSON
import UIKit

enum ArticleStatus: Int, HandyJSONEnum {
    /// 创作中
    case createIng = 0
    /// 待审核
    case pendingReview = 1
    /// 审核未通过
    case unReview = 2
    /// 待发布
    case pendingRelease = 3
    /// 已发布
    case release = 4
    /// 已删除
    case delete = 5
}

enum ArticleStyle: String, HandyJSONEnum {

    case none = ""
    ///阅历
    case calendar
    ///banner
    case banner
    ///更多书单
    case bookListMore
    ///更多专栏
    case columnListMore
    ///其他分类(榜单，话题)
    case otherType
    ///书单
    case book
//    ///专栏
//    case column
    ///重磅
    case blockbuster
    ///榜单
    case rank
//    ///话题
//    case topic
    ///活动
    case activity
    ///镜像店
    case virtualStore
    ///视频
    case video
}

// DETAIL("DETAIL", "主图样式"), LIST("LIST", "单封面"), HOME("HOME", "多种类型");
enum BookStyle: String, HandyJSONEnum {
    case DETAIL
    case LIST
    case HOME
}


// DETAIL("DETAIL", "主图样式"), HOME("HOME", "多种类型");
enum ShowImgTypeEnum: String, HandyJSONEnum {
    case DETAIL
    case HOME
}

class ArticleSpecialListModel: HandyJSON {
    required init() {}
    /// 关联书单信息
    var articleBookVos: [ArticleListModel]?
    /// 书单ID
    var articleId: String = ""
    /// 标签id,分类之间-分隔
    var showCategoryId: String = ""
    /// 展示标签,分类之间-分隔
    var showCategoryName: String = ""
    /// 专题描述
    var specialDescription: String = ""
    ///左下角 标签名称拆分
    var drawingCategoryName: String? {
        get {
            if self.showCategoryName.count > 0 {
                return self.showCategoryName.components(separatedBy: "-").joined(separator: "/")
            }
            return nil
        }
    }
    ///左下角 标签id拆分
    var drawingCategoryId: [String]? {
        get {
            return self.showCategoryId.components(separatedBy: "-")
        }
    }
    
    func didFinishMapping() {
        self.articleBookVos?.forEach({$0.recommendSpecialArticle = true})
    }
}

class ArticleListModel: HandyJSON, Equatable {
    static func == (lhs: ArticleListModel, rhs: ArticleListModel) -> Bool {
        return lhs.articleId == rhs.articleId && lhs.viewNumStr == rhs.viewNumStr && lhs.thumbsUpNumStr == rhs.thumbsUpNumStr && lhs.collectionNumStr == rhs.collectionNumStr
    }
    
    /// 新增枚举  1.7.0版本
    /**
     是书单的时候，会增加这个值，表名书单封面类型
     DETAIL("DETAIL", "主图样式"), LIST("LIST", "单封面"), HOME("HOME", "多种类型")
   文化活动类型，增加视频icon的播放地址：activityVideoUrl
     */
    var showImgTypeEnumV2: BookStyle = .HOME //1.9.0版本
    //增加视频icon的播放地址
    var activityVideoUrl = ""
    var phraseTag = ""
    var videoId : String = "" /// 热度查询用
    
    var section : String = ""
    /// 文章ID
    var articleId: String = ""
    var isCollection: Bool = true
    /// 收藏数
    var collectionNum: Int = 0
    var collectionNumStr: String {
        return collectionNum < 1000 ? "\(collectionNum)" : "999+"
    }
    /// 浏览数
    var viewNum: Int = 0
    var viewNumStr: String {
        return viewNum < 1000 ? "\(viewNum)" : "999+"
    }
    /// 评论数
    var commentNum: Int = 0
    var commentNumStr: String {
        return commentNum < 1000 ? "\(commentNum)" : "999+"
    }
    /// 点赞数
    var thumbsUpNum: Int = 0
    var thumbsUpNumStr: String {
        return thumbsUpNum < 1000 ? "\(thumbsUpNum)" : "999+"
    }
    /// 是否是推荐专题文章
    var recommendSpecialArticle: Bool = false
    /// 文章简介
    var description: String = ""
    /// 商品数量
    var goodsCount: Int = 0
    /// 商品数据
    var goodsDTOS: [ArticleGoodsDTO] = [ArticleGoodsDTO]()
    /// 分隔文案 为空则不分隔
    var separateText: String = ""
    /// 展示标签,分类之间,分隔
    var showCategoryId: String = ""
    /// 展示标签,分类之间,分隔
    var showCategoryName: String = ""
    /// 推荐显示日期
    var showDate: String = ""
    /// 展示图片，多图之间,分隔 ,
    var showImgDTO = ArticleShowImgDTO()
    /// 商品数量(作者详情用)
    var goodsTotal: Int = 0
    /// 展示图片，多图之间,分隔 ,(作者详情用)
    var articleShowImgDTOS: [AuthorArticleImageModel]?
    /// 文章类型 book书单 column专栏 blockbuster重磅 rank榜单 topic话题 activity活动
    var style: ArticleStyle = .book
    /// 标题
    var title: String = ""
    /// 状态 0创作中,1待审核,2审核未通过,3待发布,4已发布,5已删除
    var status: ArticleStatus = .release
    /// 类型 0分割线 1文章
    var type: Int = 1
    /// 收藏时间
    var collectionTime: String = ""
    ///热度
    var heat: Int = 0
    var heatStr: String {
        return heat < 1000 ? "\(heat)" : "999+"
    }
    ///点赞时间
    var thumbUpTime = ""
    ///左下角 标签名称拆分(/拼接)
    var drawingCategoryName: String? {
        get {
            if self.showCategoryName.count > 0 {
                return self.showCategoryName.components(separatedBy: "-").joined(separator: " - ")
            }
            return nil
        }
    }
    ///左下角 标签名称拆分(·拼接)
    var drawingCategoryNameDot: String? {
        get {
            if self.showCategoryName.count > 0 {
                return self.showCategoryName.components(separatedBy: "-").joined(separator: " - ")
            }
            return nil
        }
    }
    ///左下角 标签id拆分
    var drawingCategoryId: [String]? {
        get {
            return self.showCategoryId.components(separatedBy: "-")
        }
    }
    ///行数
    var index: Int = 0
    
    /// 首页书单cell高度缓存使用
    var cellHeight: CGFloat = 0.0
    /// 图片高度
    var cellImgHeight: CGFloat = 128.fit
    required init() {

    }
}

class AuthorArticleImageModel: HandyJSON  {
    required init() {}
    var showChannel: AuthorArticleImageChannel = .DETAIL
    var image: String = ""
}

enum AuthorArticleImageChannel: String, HandyJSONEnum {
    case DETAIL,
         LIST,
         SHARE,
         HOME
}

class ArticleModel: HandyJSON {

    //---------------------------------ArticleBaseDTO(基础信息共有)---------------------------------
    ///ArticleBaseDTO基础,总共有以下几个分类,以下几个继承ArticleBaseDTO
    ///文章类型 book书单 column专栏 blockbuster重磅 rank榜单 topic话题 activity活动
    var style:ArticleStyle = .book
    /// 提审时间
    var applyAuditTime:String?
    /// 文章ID ,
    var articleId = ""
    /// 审核操作人code ,
    var auditOprCode:String?
    /// 审核操作人名称 ,
    var auditOprName:String?
    /// 审核时间 ,
    var auditTime:String?
    /// 作者code ,
    var authorCode:String?
    /// 作者名称
    var authorName:String?
    /// 文章详情 ,
    var content = ""
    ///  创建操作人code ,
    var createOprCode:String?
    /// 创建操作人名称 ,
    var createOprName:String?
    /// 创建时间
    var createTime:String?
    /// 文章简介 ,
    var description = ""
    /// 定时发布时间 ,
    var executeReleaseTime:String?
    /// 首次发布时间 ,
    var firstReleaseTime:String?
    /// 文章商品信息 ,
    var goodsDTOS = [ArticleGoodsDTO]()
    /// 自定义热度 ,
    var heat = 0
    /// 最后发布时间
    var lastReleaseTime = ""
    /// 文章纯文本 ,
    var pureContent = ""
    /// 发布方式 1立即发布 2定时发布
    var releaseType = 1
    /// 展示图片，多图之间,分隔 ,
    var showImgDTO = ArticleShowImgDTO()
    ///  状态 0创作中,1待审核,2审核未通过,3待发布,4已发布,5已删除 ,
    var status = 0
    /// 自定义点赞数 ,
    var thumbsUp = 0
    /// 标题 ,
    var title:String?
    /// 更新操作人code ,
    var updateOprCode = ""
    /// 更新操作人名称 ,
    var updateOprName = ""
    /// 更新时间
    var updateTime = ""
    /// 版本 默认1
    var version = 1
    
    /// 展示类型 DETAIL("DETAIL", "主图样式"), HOME("HOME", "多种类型");
    var showImgTypeEnum: ShowImgTypeEnum = .DETAIL

    //---------------------------------ArticleExtTopicDTO(话题),ArticleExtRankDTO(榜单),ArticleExtBlockbusterDTO(重磅)---------------------------------
    /// 封面图,多图之间,分隔
    var coverImg = ""


    //---------------------------------ArticleExtColumnDTO(专栏)---------------------------------
    /// 专栏分类ID
    var columnCategoryId = 0
    /// 专栏分类链路，-分隔
    var columnCategoryPath = ""
    /// 专栏分类链路名字，-分隔
    var columnCategoryPathName = ""

    //---------------------------------ArticleExtBookDTO(书单)---------------------------------
    var configSpuCode = ""
    var configSkuCode = ""
    var showCategoryId = ""
    var showCategoryName = ""
    var bookCategoryDTOS = [ArticleExtBookCategoryDTO]() //分类信息

    //---------------------------------活动---------------------------------
    ///活动视频
    var activityVideo = ""
    var activityVideoCoverImg = ""

    required init() {

    }

}

class ArticleDetailModel: HandyJSON {

    ///文章基本信息
    var articleModel:ArticleModel = ArticleModel()
    ///文章ID
    var articleId:String?
    ///内嵌h5页面地址
    var pageUrl:String?
    ///h5分享页面地址
    var shareUrl:String?
    ///文章类型 book书单 column专栏 blockbuster重磅 rank榜单 topic话题 activity活动
    var style:ArticleStyle = .book

    required init() {

    }

    func mapping(mapper: HelpingMapper) {
        mapper <<<
            self.articleModel <-- "articleBaseDTO"
    }

}

extension ArticleDetailModel {
    func shareModel(_ isFocus: Bool = false) -> ShareModel {
        let shareModel = ShareModel()
        shareModel.shareUrl = shareUrl
        shareModel.showImgTypeEnum = articleModel.showImgTypeEnum
        shareModel.articleId = articleId
        shareModel.title = articleModel.title
        if style == .blockbuster {
            shareModel.urlTitle = "西西弗重磅 | " + (articleModel.title ?? "")
        } else if style == .rank || style == .book {
            shareModel.urlTitle = "西西弗书单 | " + (articleModel.title ?? "")
        } else {
            shareModel.urlTitle = "西西弗推荐 | " + (articleModel.title ?? "")
        }
        shareModel.desc = articleModel.description
        shareModel.style = style
        shareModel.shareType = 1
        shareModel.blockbuster = (style == .blockbuster)
        if shareModel.blockbuster == false {
            shareModel.bookImages =  articleModel.goodsDTOS.map {$0.image}
        }
        shareModel.coverImage = articleModel.showImgDTO.showShareImg?.first
        
        // DETAIL("DETAIL", "主图样式"), HOME("HOME", "多种类型");
        if shareModel.showImgTypeEnum == .HOME {
            // 用封面图
            shareModel.coverImage = articleModel.showImgDTO.showShareImg?.first
        }
        
        if let blockbuster = shareModel.blockbuster, blockbuster {
            // 重磅
            // 用封面图
            shareModel.coverImage = articleModel.showImgDTO.showHomeImg?.first
        }
        
        shareModel.bookCategoryDTOS = articleModel.bookCategoryDTOS
        return shareModel
    }

}

class ArticleGoodsDTO: HandyJSON {

    /// 文章ID ,
    var articleId: String = ""
    /// 商品图片 ,
    var image: String = ""
    /// 商品名
    var name: String = ""
    ///  sku编码 ,
    var skuCode: String = ""
    /// 商品编码(spu编码) ,
    var spuCode: String = ""
    /// 1书 3非书（文创）
    var spuType: Int = 0
    /// 查预售标识
    var advanceSale: Int = 0
    /// 卖点
    var operatorAdvertise: String = ""
    /// 出版社
    var press: String = ""
    
    /// 作者信息
    var authorName: String = ""
    var authorAdapter: [AuthorModel]?
    var authorDisplayText: String {
        if let authorArray = self.authorAdapter {
            return AuthorModel.joinedAuthorName(at: authorArray)
        }
//        return ""
        return self.authorName
    }
    required init() {

    }
}

class ArticleShowImgDTO: HandyJSON {

    /// 文章详情顶部背景图
    var detailImg: String = ""
    /// 卡片封面图 ,
    var homeImg: String = ""
    /// 列表展示封面图 ,
    var listImg: String = ""
    /// 海报分享图
    var shareImg: String = ""
    var isCardImage: Bool = true //1.9.0版本
    /// 文章详情顶部背景图
    var showDetailImg: [String]? {
        get {
            return self.detailImg.components(separatedBy: ",")
        }
    }
    /// 卡片封面图 ,
    var showHomeImg: [String]? {
        get {
            return self.homeImg.components(separatedBy: ",")
        }
    }
    /// 列表展示封面图 ,
    var showListImg: [String]? {
        get {
            return self.listImg.components(separatedBy: ",")
        }
    }
    /// 海报分享图
    var showShareImg: [String]? {
        get {
            return self.shareImg.components(separatedBy: ",")
        }
    }

    required init() {

    }
}

class ArticleDetailHot: HandyJSON {

    var articleId:String = ""
    ///收藏数
    var collectionNum = 0
    ///评论数
    var commentNum = 0
    ///分享次数
    var shareCount = 0
    ///点赞数
    var thumbsUpNum = 0
    var viewNum: Int = 0
    ///是否点赞
    var isThumbsUp: Bool = false
    ///是否收藏
    var isCollection: Bool = false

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

    required init() {

    }
}


class ArticleExtBookCategoryDTO: HandyJSON {

    /// 文章ID ,
    var articleId:String = ""
    /// 书单分类ID ,
    var bookCategoryId:String = ""
    /// 书单分类链路
    var bookCategoryPath:String = ""
    /// 书单分类链路名字，-分隔
    var bookCategoryPathName:String = ""


    required init() {

    }
}

/// 书单分类
class ArticleBookListCategoryDTO: HandyJSON, Equatable {
    static func == (lhs: ArticleBookListCategoryDTO, rhs: ArticleBookListCategoryDTO) -> Bool {
        return (lhs.categoryId == rhs.categoryId &&
            lhs.categoryName == rhs.categoryName)
    }

    /// 书单分类ID ,
    var categoryId: String = ""
    /// 书单分类链路，-分隔
    var categoryPath: String = ""
    /// 分类名称
    var categoryName: String = ""
    /// 下级分类
    var childNodes: [ArticleBookListCategoryDTO]?
    /// 描述
    var description: String = ""
    /// 文章背景图 ,
    var articleBackendImg: String = ""
    /// 频道背景图 ,
    var channelBackendImg: String = ""
    /// 频道页入口图片
    var displayImage: String = ""
    ///父级分类id,
    var parentCategoryId: String = ""
    ///备注
    var remark: String = ""
    ///类型 1文章类型 2书单一级分类 3专栏一级分类
    var type: Int = 2
    /// 数量
    var updateQuantity = 0
    /// 新书总数量
    var rootArticleBookTotal = 0
    /// 本机计数
    var localBookTotal = 0
    ///
    var level = ""
    /// 是否末级 0否 1是
    var last = ""
    
    /// 分类名称width
    var lineWidth: CGFloat = 0
    
    /// 是否选中
    var isSelect: Bool = false
    var isCategorySelect: Bool = false
    /// 关联的书单信息
    var joinArticleList: [ArticleListModel] =  [ArticleListModel]()
    /// 是否是少儿馆分类
    var isChildenCategory: Bool = false
    required init() {

    }
    
    func didFinishMapping() {
        /// 用于判断是否是2行
        lineWidth = self.categoryName.si.widthForComment(font: UIFont.sBold(14))
    }
}

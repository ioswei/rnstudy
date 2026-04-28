//
//  ImageShareActionView.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/2/7.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSONEnum
import protocol HandyJSON.HandyJSON
import class SiSYPHEBase.DebugLogTool
import let SiSYPHEBase.QiPhoneX
import typealias SiSYPHEBase.Function
import let SiSYPHEBase.QWidthScreen

import UIKit
import RxCocoa
import RxGesture
import SnapKit
import SwifterSwift
import Then
import let SiSYPHEBase.QNotification

import Kingfisher
import SiSYPHEUIKit


/// 分享类型
enum ShareKitType {
    /// 链接
    case link
    /// 海报
    case poster
}

///通用排序枚举
enum Note01FlowStatus: String, HandyJSONEnum {
    /// 已预约
    case RESERVATION
    /// 已过期
    case EXPIRE
    ///已签到
    case SIGN
    ///签到未核销
    case SIGN_NOT_CANCEL
    ///已核销
    case CANCEL
}

class ShareModel: HandyJSON {
    
    ///30周年分享文案，各渠道 标题不同
    var channelTitleModel: YearsShareMessageModel?
    ///30周年实体勋章分享
    var yearsShareModels: [YearsEntityShareItemModel]?
    ///30周年分享来源
    var shareChannel: String?
    ///30周年 单个出版社分享
    var yearsPressShareModel: YearsPressShareModel?
    /// 科幻月分享
    var scienceFictionShareModel: ScienceFictionShareModel?
    /// 重磅详情分享
    var blockbusterDetailShareModel: BlockbusterDetailShareModel?
    /// 重磅详情分享
    var note01FlowModel: Note01FlowShareModel?
    
    /// 搭档分享
    var partnerModel: SISharePartnerModel?
    /// 蓝色禁区排行榜分享
    var blueLockListModel: SIBLRankListShareModel?
    
    var infoModel: Any?
    
    ///文章ID
    var articleId: String?
    var shareId: String?
    var style: ArticleStyle = .book
    var coverImage: String?
    /// 缩略图url
    var thumbImageUrl: String?
    var posterImg: String?
    var bookImages: [String]? //多本书展示？
    var blockbuster: Bool? //重磅分享
    var bookCategoryDTOS = [ArticleExtBookCategoryDTO]()//分类
    var title: String?
    var urlTitle: String? //连接分享标题
    var sinaTitle: String? //连接分享标题
    var inAppTitle: String? //站内信标题
    var inAppDes: String?   //站内信描述
    var desc: String?
    var shareDigest: String = ""
    /// [国籍]作家
    var authorNationalityStr: String?
    /// 出版社
    var press: String?
    var shareUrl: String?
    /// 1010陈娜添加外部shareUrl和sim需要区分
    var simShareUrl = ""
    ///分享微信好友和朋友圈缩略图
    var thumbImage: UIImage?
    ///分享站内信展示图片
    var thumbInAppImage: UIImage?
    // spuType == 1 书类商品。 spuType != 1 非书类商品
    var spuType: Int = 1
    /// 商品---只有海报图片
    var spuOnlyPosterImage = false
    /// 1 书单，2商品，3个人主页, 4 店铺 10西西弗榜单 11 ugc书摘,书评,书摘合集  // 营销工具 1:小王子  2:秒杀  3:活动链接 30:周年活动
    var shareType: Int = -1
    
    /// 书单 展示类型 DETAIL("DETAIL", "主图样式"), HOME("HOME", "多种类型");
    var showImgTypeEnum: ShowImgTypeEnum = .DETAIL
    
    var monthStr: String?
    var weekStr: String?
    var dayStr: String?
    ///店铺地址
    var storeAddress: String = ""
    ///店铺名称
    var storeName: String = ""
    ///评论主体信息
    var appCommentMainDTO: CommentSubjectModel = CommentSubjectModel()
    ///昵称
    var name: String = ""
    ///评价内容
    var content: String = ""
    ///副标题  阅读计划
    var subTitle: String = ""
    ///头像
    var avatarUrl: String = ""
    var avatarImage: UIImage?
    ///个人简介
    var brief: String = ""
    ///分享海报的结果图
    var cardImage: UIImage?
    /// 是否是官方账号
    var isOfficialAccount: Bool = false
    /// 商品编码
    var spuCode = ""
    /// 商品spu名称
    var spuName = ""
    /// 商品价格（文创商品为价格区间）
    var priceString = ""
    /// 用户编码
    var userCode = ""
    /// 性别
    var gender = SiSYPHEAuth.Gender.unknown
    /// 宝贝code
    var babyCode = ""

    /// 店铺编码
    var stationCode = ""
    var mirrorType: MirrorType = .none
    var questionCode = ""
    var questionContent = ""
    var questionIMGUrl = ""
    var stationType: StoreLogoType = .green
    
    /**** 榜单相关 ****/
    /// 正方形
    var squareImgUrl = ""
    /// 长方形
    var rectangleImgUrl = ""
    
    /// 积分分享的图片URL
    var integralImgUrl = ""

    /**** 活动信息 ****/

    /// 活动类型：0.单场活动；1.巡回活动
    var activityType = 0
    /// 活动id
    var activityId = ""
    /// 活动名称
    var activityName = ""
    /// 活动简介
    var activityContent = ""
    /// 活动开始时间
    var activityStartTime = ""
    /// 活动结束时间
    var activityEndTime = ""
    /// 活动地址
    var activityAddress = ""
    /// 活动内容h5地址
    var activityContentUrl = ""
    /// 活动海报图片
    var activityImage: UIImage?
    ///城市活动名称
    var cityName = ""
    /**** 作家信息 ****/
    /// 作家编码
    var authorCode = ""
    /// 祝福语
    var blessGreetings = ""

    /// 视频海报图片
    var videoImage: UIImage?
    /// 播放时长
    var duration = ""
    /// 小王子预约排名
    var orderRank = ""
    /// 盗墓笔记01分数
    var score = ""
    
    var ugcModel = UGCShareModel()
    /// 阅读数据
    var calendarModel: FocusConfigCalendarModel?
    
    /// 每日画题数据 -- 日历数据
    var drawingTopicCalendarModel: FocusConfigCalendarModel?
    
    /// 勋章数据
    var awardModel: AwardDetailModel?
    /// 阅读活动分享模型
    var readActivityModel: ReviewExcerptListModel?
    
    /// 分享图片高度
    var imgHeight: CGFloat = 0.0
    
    /// 榜单二级分类
    var childCode: String = ""
    
    /// 榜单分享标题描述
    var subtitle = ""
    
    /// 是否隐藏bottom的二维码
    var noBottomCode = false
    
    /// 商品赠送分享图
    var giftPictureShareUrl = ""
    /// 商品赠送分享图类型 1 banner图 2 封面图
    var giftPictureShareUrlType  = 1
    
    required init() {}

    func copy() -> ShareModel? {
        guard let json = self.toJSON() else { return nil}
        let copyModel = ShareModel.deserialize(from: json)
        return copyModel
    }
    
    /// 榜单分享缩略图
    func didFinishMapping() {
        if !squareImgUrl.isEmpty {
            var urlString = squareImgUrl
            if urlString.containsChineseCharacters {
                urlString = urlString.addingPercentEncoding(withAllowedCharacters: .urlQueryAllowed) ?? ""
            }
            coverImage = urlString
        }
        
        if !rectangleImgUrl.isEmpty {
            var urlString = rectangleImgUrl
            if urlString.containsChineseCharacters {
                urlString = urlString.addingPercentEncoding(withAllowedCharacters: .urlQueryAllowed) ?? ""
            }
            rectangleImgUrl = urlString
        }
    }
}

class UGCShareModel: HandyJSON {
    /************************************************公共部分*************************************************/
    /// 书籍封面图
    var coverImageUrl = ""
    /// 商品名称
    var spuName = ""
    /// 作者名称
    var authorName = ""
    /// 出版社名称
    var pressName = ""
    /// spuCode、书摘ID、书评ID
    var codeId = ""
    
    /// 用户头像
    var avatarUrl = ""
    /// 用户名
    var userName = ""
    /// 分享时间
    var shareTime = ""
    
    var genderType: SiSYPHEAuth.Gender = .male
    
    /************************************************书摘*************************************************/
    /// 书摘内容
    var digestTitle = ""
    /// 书摘随记
    var digestNote = ""
    /// 页码
    var pageNum = ""
    
    /************************************************书摘合集*************************************************/
    /// 书摘合集
    var digestList = [String]()
    /// 用户编码
    var userCode = ""
    
    /************************************************书评*************************************************/
    /// 书评标题
    var commentTitle = ""
    /// 书评内容
    var commentContent = ""
    
    required init() {}

}

//MARK: - 30周年分享
class YearsShareMessageModel: HandyJSON {
    var innerApp: YearsShareMessageItemModel?
    var wx: YearsShareMessageItemModel?
    var pyq: YearsShareMessageItemModel?
    var wb: YearsShareMessageItemModel?
    required init() {}
}

class YearsShareMessageItemModel: HandyJSON {
    var shareTitle: String?
    var shareDescribe: String?
    var shareImg: String?
    var shareSquareImg: String?
    var posterImg: String?
    required init() {}
}

/// 科幻月分享
class ScienceFictionShareModel: HandyJSON {
    
    /// /** 副标题 */
    var subtitle: String?
    ///     /** 专题标题 */
    var title: String?
    /// /** 简介 */
    var briefIntroduction: String?
    /// /** 分享海报配图 */
    var sharePosterIllustrationsUrl: String?
    ///     /** 分享缩略图 */
    var shareThumbnailsUrl: String?
    /// /** 分享书封面 */
    var spuCoverList = [ScienceFictionShareItemModel]()
    
    required init() {}
}

/// 重磅详情分享
class BlockbusterDetailShareModel: HandyJSON {
     /** 标题 */
    var title: String?

    /// /** 副标题 */
    var subtitle: String?

    /// /** 分享缩略图 */
    var thumbUrl: String?

    /// /** 海报描述 */
    var posterDesc: String?
    /// /** 海报书图 */
    var posterImageUrl: String?
    
    required init() {}
}

/// 盗墓笔记分享分享
class Note01FlowShareModel: HandyJSON {
     /** 标题 */
    var title: String = ""
    /// /** 副标题 */
    var subtitle: String = ""
    /// /** 分享缩略图 */
    var thumbUrl: String = ""

    //=============海报相关
    ///站点名称
    var stationName = ""
    ///预约记录状态
    var status = Note01FlowStatus.RESERVATION
    ///产品名称
    var productName = ""
    ///产品图片
    var productImg = ""
    ///产品描述
    var productDesc = ""
    required init() {}
}

class Note01ScoreShareModel: HandyJSON {
    ///产品描述
    var score = ""
    required init() {}
}

class ScienceFictionShareItemModel: HandyJSON {

    var appImgUrl: String?
    var appShowName: String?
    var spuCode: String?
    var spuType: String?
    var isTrueUrl: Bool = true
    
    required init() {}
}

/// 实体勋章分享
class YearsEntityShareModel: HandyJSON {
    var stationName = ""
    var shareUrl = ""
    var pageType = ""
    var pageName = ""
    var currentMedal = YearsEntityShareItemModel()
    var medalList = [YearsEntityShareItemModel]()
    required init() {}
}

class YearsEntityShareItemModel: HandyJSON {
    var medalName = ""
    var medalUrl = ""
    var medalImg: UIImage?
    required init() {}
}

/// 30周年 单个出版社分享
class YearsPressShareModel: HandyJSON {
    var count = ""
    var pressLogoUrl = ""
    var pressName = ""
    var recommendBookCover: [String]?
    required init() {}
}

/// 事件类型
enum ImageShareActionEventType: Int {
    case wxType
    case wxFriendsType
    case sinaType
    case makerPosterType
    case savePhotos
}

class ImageShareActionView: UIView {
    // MARK: - public
    var actionEventBlock: ((ImageShareActionEventType, ImageShareViewStyle) -> Void)?
    var shareSuccessBlock: ((ImageShareActionEventType, ImageShareViewStyle, Bool) -> Void)?
    var reportData:Function? // 上报数据回调
    /// 当前弹出 分享页面类型
    var shareKitType: ShareKitType = .link
    
    var shareModel: ShareModel?
    private let themeViewModel = ArticleViewModel()
    private let lifeViewModel = LifeViewModel()

    @discardableResult
    static func initWithStyle(viewStyle: ImageShareViewStyle,
                              show: Bool = false,
                              actionEventBlock: ((ImageShareActionEventType, ImageShareViewStyle) -> Void)?,
                              shareModel: ShareModel?,
                              shareSuccessBlock: ((ImageShareActionEventType, ImageShareViewStyle, Bool) -> Void)?) ->ImageShareActionView {
        let view = ImageShareActionView()
        view.shareViewStyle = viewStyle
        view.show = show
        view.shareModel = shareModel
        view.shareSuccessBlock = shareSuccessBlock
        view.actionEventBlock = actionEventBlock
        if show == true {
            UIWindow.key?.addSubview(view)
            view.snp.makeConstraints { make in
                make.edges.equalToSuperview()
            }
            view.backgroundColor = .clear
            view.backgroundView.transform.ty = Self.height
            UIView.animate(withDuration: 0.25) {
                view.backgroundView.transform.ty = 0
                view.backgroundColor = .xBlack(0.3)
            }
        } else {
            view.frame = CGRect(x: 0, y: 0, width: QWidthScreen, height: Self.height)
        }
        return view
    }

    // MARK: - private
    private var show: Bool = false {
        didSet {
            QAnalyticsPublicEventFunction.beginPagePopViewShareChannel(style: self.shareViewStyle)
            if self.show {
                self.backgroundView.snp.remakeConstraints { make in
                    make.leading.trailing.bottom.equalToSuperview()
                    make.height.equalTo(Self.height)
                }
            } else {
                self.backgroundView.snp.remakeConstraints { make in
                    make.edges.equalToSuperview()
                }
            }
        }
    }

    var shareViewStyle: ImageShareViewStyle = .bookLinksShareChannal {
        didSet {
            switch self.shareViewStyle {
            case .bookLinksShareChannal,
                 .goodsLinksShareChannal,
                 .ugcBookShareChannal,
                 .storeLinksShareChannal,
                 .winwillLinkShareChannel,
                 .activityLinkShareChannel,
                 .questionLinkShareChannel,
                 .videoLinkShareChannel,
                 .readPlanShareChannal,
                 .activityH5ShareChannal,
                 .yearsActivityH5LinkShareChannal,
                 .blockbusterDetailShareChannal,
                 .scienceFictionShareChannal:
                if !SiSYPHEAuth.isSignIn {
                    self.actionEvents = [.makerPosterType, .wxType, .wxFriendsType, .sinaType]
                } else {
                    self.actionEvents = [.makerPosterType, .wxType, .wxFriendsType, .sinaType]
                }
            case .singleCommentCardShareChannal:
                self.actionEvents = [.wxType, .wxFriendsType, .sinaType, .savePhotos]
            case .activityListLinksShareChannal,
                    .authorLinkShareChannel,
                    .tourActivityLinkShareChannel,
                    .activityCityPageLinkShareChannel,
                    .integralActivityLinkShareChannel,
                    .childrenRankListShareChannel:
                if !SiSYPHEAuth.isSignIn {
                    self.actionEvents = [.wxType, .wxFriendsType, .sinaType]
                } else {
                    self.actionEvents =  [.wxType, .wxFriendsType, .sinaType]
                }
            case .yearsActivityH5PosterShareChannal:
                if !SiSYPHEAuth.isSignIn {
                    self.actionEvents = [.wxType, .wxFriendsType, .sinaType, .savePhotos]
                } else {
                    self.actionEvents =  [.wxType, .wxFriendsType, .sinaType, .savePhotos]
                }
            case .newBookShareChannal:
                if !SiSYPHEAuth.isSignIn {
                    self.actionEvents = [.wxType, .wxFriendsType, .sinaType]
                } else {
                    self.actionEvents = [.wxType, .wxFriendsType, .sinaType]
                }
            default:
                if !SiSYPHEAuth.isSignIn {
                    self.actionEvents = [.wxType, .wxFriendsType, .sinaType, .savePhotos]
                } else {
                    self.actionEvents = [.wxType, .wxFriendsType, .sinaType, .savePhotos]
                }
            }
            self.collectionView.reloadData()
        }
    }
    
    /// 上报统计数据
    private func reportAction() {
        self.reportData?()
    }

    private func actionType(type: ImageShareActionEventType) {
        self.actionEventBlock?(type, self.shareViewStyle)
        if shareKitType == .poster {
            //海报分享
            self.shareChannelAnalytics(actionType: .makerPosterType)
        } else {
            self.shareChannelAnalytics(actionType: type)
        }
        if self.shareModel == nil {
            return
        }
        if type != .makerPosterType && type != .savePhotos {
            self.shareChannalUpload()
        }
        switch type {
        case .wxType,
             .wxFriendsType:
            self.reportAction()
            if self.shareViewStyle == .bookLinksShareChannal ||
                self.shareViewStyle == .goodsLinksShareChannal ||
                self.shareViewStyle == .ugcBookShareChannal ||
                self.shareViewStyle == .activityListLinksShareChannal ||
                self.shareViewStyle == .tourActivityLinkShareChannel ||
                self.shareViewStyle == .authorLinkShareChannel ||
                self.shareViewStyle == .activityLinkShareChannel ||
                self.shareViewStyle == .storeLinksShareChannal ||
                self.shareViewStyle == .winwillLinkShareChannel ||
                self.shareViewStyle == .activityCityPageLinkShareChannel ||
                self.shareViewStyle == .integralActivityLinkShareChannel ||
                self.shareViewStyle == .videoLinkShareChannel ||
                self.shareViewStyle == .childrenRankListShareChannel ||
                self.shareViewStyle == .newBookShareChannal  ||
                self.shareViewStyle == .readPlanShareChannal ||
                self.shareViewStyle == .activityH5ShareChannal ||
                self.shareViewStyle == .yearsActivityH5LinkShareChannal ||
                self.shareViewStyle == .blockbusterDetailShareChannal ||
                self.shareViewStyle == .scienceFictionShareChannal {
                var shareTitle = (self.shareModel!.shareType == 1 ||
                                    self.shareModel!.shareType == 3 ||
                                    self.shareModel!.shareType == 4) ? self.shareModel!.urlTitle : self.shareModel!.title
                
                if shareTitle == nil {
                    shareTitle = self.shareModel!.title
                }
                
                let thumbImage = (self.shareModel?.shareType == 2 ? self.shareModel?.thumbImage ?? R.image.store_goods_pld() :  self.shareModel?.thumbImage)
                QWeixin.share.exp_shareUrl(title: shareTitle,
                                           content: self.shareModel?.desc,
                                           url: self.shareModel?.shareUrl ?? "",
                                           thumImage: thumbImage,
                                           isTimeline: (type == .wxType ? false : true)) { (flag, _) in
                    self.shareSuccessBlock?(type, self.shareViewStyle, flag)
                    if flag {
                        QViewModel().uploadRankingListPv(type: 4, spuCode: "", orderCode: "", (type == .wxType ? 1 : 3))
                    }
                }

            } else {
                if let image = self.shareModel?.cardImage {
                    QWeixin.share.exp_shareImage(image: image,
                                                 thumImage: R.image.ic_login_logo()!,
                                                 isTimeline: (type == .wxType ? false : true)) { (flag, _) in
                        self.shareSuccessBlock?(type, self.shareViewStyle, flag)
                    }
                }
            }
            self.dismiss()
        case .sinaType:
            self.reportAction()
            if self.shareViewStyle == .bookLinksShareChannal ||
                self.shareViewStyle == .goodsLinksShareChannal ||
                self.shareViewStyle == .ugcBookShareChannal ||
                self.shareViewStyle == .activityListLinksShareChannal ||
                self.shareViewStyle == .tourActivityLinkShareChannel ||
                self.shareViewStyle == .authorLinkShareChannel ||
                self.shareViewStyle == .activityLinkShareChannel ||
                self.shareViewStyle == .storeLinksShareChannal ||
                self.shareViewStyle == .winwillLinkShareChannel ||
                self.shareViewStyle == .activityCityPageLinkShareChannel ||
                self.shareViewStyle == .integralActivityLinkShareChannel ||
                self.shareViewStyle == .videoLinkShareChannel ||
                self.shareViewStyle == .childrenRankListShareChannel ||
                self.shareViewStyle == .newBookShareChannal ||
                self.shareViewStyle == .readPlanShareChannal ||
                self.shareViewStyle == .activityH5ShareChannal ||
                self.shareViewStyle == .yearsActivityH5LinkShareChannal ||
                self.shareViewStyle == .blockbusterDetailShareChannal ||
                self.shareViewStyle == .scienceFictionShareChannal {
                let tempShareModel = self.shareModel
                if self.shareViewStyle == .activityCityPageLinkShareChannel {
                    tempShareModel?.thumbImage = R.image.im_share_activityiesList()
                } else if self.shareViewStyle == .integralActivityLinkShareChannel {
                    tempShareModel?.thumbImage = self.shareModel?.thumbImage
                }
                //增加30周年分享渠道判断-需求暂时移除
//                if let channelModel = shareModel?.channelTitleModel?.wb {
//                    tempShareModel?.title = (channelModel.shareTitle?.isEmpty ?? true) ? tempShareModel?.title : channelModel.shareTitle
//                    tempShareModel?.thumbImage = (channelModel.shareImg?.isEmpty ?? true) ? tempShareModel?.title : channelModel.shareTitle
//                }
                SinaWeibo.share.share(model: tempShareModel) { (flag, _) in
                    self.shareSuccessBlock?(ImageShareActionEventType.sinaType, self.shareViewStyle, flag)
                    if flag {
                        QViewModel().uploadRankingListPv(type: 4, spuCode: "", orderCode: "", 2)
                    }
                }
            } else {
                if let image = self.shareModel?.cardImage {
                    SinaWeibo.share.shareImage(image: image) { (flag, _) in
                        self.shareSuccessBlock?(ImageShareActionEventType.sinaType, self.shareViewStyle, flag)
                    }
                }
            }
            self.dismiss()
        case .makerPosterType:
            DebugLogTool.sprint("分享生成海报")
            self.dismiss(true)
        case .savePhotos:
            if let image = self.shareModel?.cardImage {
                UIImageWriteToSavedPhotosAlbum(image, self, #selector(save(image:didFinishSavingWithError:contextInfo:)), nil)
            }
            self.dismiss()
        }
    }

    func shareChannalUpload() {
        if self.shareViewStyle == .bookLinksShareChannal {
            if let shareId = self.shareModel?.articleId {
                self.themeViewModel.getaddBookArticleListShare(bookId: shareId)
            }
        } else if self.shareViewStyle == .bookCardShareChannal {
            if let shareId = self.shareModel?.articleId {
                self.themeViewModel.getaddBookCardListShare(bookId: shareId)
            }
        } else if self.shareViewStyle == .calendarCardShareChannal {
            self.lifeViewModel.uploadRate(refId: "", type: "5")
        }
    }
    
    private func shareChannelAnalytics(actionType: ImageShareActionEventType) {
        switch actionType {
        case .wxType:
            QAnalyticsPublicEventFunction.eventShareChannelAnalytics(index: 0, shareEventCategory: self.shareViewStyle, shareModel: self.shareModel)
        case .wxFriendsType:
            QAnalyticsPublicEventFunction.eventShareChannelAnalytics(index: 1, shareEventCategory: self.shareViewStyle, shareModel: self.shareModel)
        case .sinaType:
            QAnalyticsPublicEventFunction.eventShareChannelAnalytics(index: 2, shareEventCategory: self.shareViewStyle, shareModel: self.shareModel)
        case .savePhotos:
            QAnalyticsPublicEventFunction.eventShareChannelAnalytics(index: 3, shareEventCategory: self.shareViewStyle, shareModel: self.shareModel)
        case .makerPosterType:
            QAnalyticsPublicEventFunction.eventShareChannelAnalytics(index: 5, shareEventCategory: self.shareViewStyle, shareModel: self.shareModel)
        }
    }
    
    static let height: CGFloat = QiPhoneX ? 180 : 156
    
    let titleLabel = UILabel().then { label in
        label.font = .xMedium(14)
        label.textColor = .black
        label.textAlignment = .center
        label.text = "分享"
    }
    let backgroundView = UIView().then { view in
        view.backgroundColor = .white
    }
    lazy var collectionView: UICollectionView = {
        let layout = UICollectionViewFlowLayout()
        layout.scrollDirection = .horizontal
        layout.minimumLineSpacing = 0
        layout.sectionInset = UIEdgeInsets(top: 42, left: 8, bottom: 0, right: 8)
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.backgroundColor = .clear
        collectionView.showsHorizontalScrollIndicator = false
        collectionView.showsVerticalScrollIndicator = false
        if #available(iOS 11.0, *) {
            collectionView.contentInsetAdjustmentBehavior = .never
        }
        collectionView.register(cellWithClass: ShareItemCell.self)
        collectionView.dataSource = self
        collectionView.delegate = self
        return collectionView
    }()
    
    var actionEvents = [ImageShareActionEventType]()
    
    override func layoutSubviews() {
        super.layoutSubviews()
        self.backgroundView.si.roundCorners([.topLeft, .topRight], radius: 12)
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        self.addSubview(self.backgroundView)
        self.backgroundView.snp.makeConstraints { make in
            make.leading.trailing.bottom.equalToSuperview()
            make.height.equalTo(Self.height)
        }
        self.backgroundView.addSubviews([self.collectionView, self.titleLabel])
        self.collectionView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        self.titleLabel.snp.makeConstraints { make in
            make.top.equalToSuperview().offset(20)
            make.centerX.equalToSuperview()
            make.height.equalTo(22)
        }
        let tapGestureRecognizer = UITapGestureRecognizer(target: self, action: #selector(dismiss))
        tapGestureRecognizer.delegate = self
        self.addGestureRecognizer(tapGestureRecognizer)
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    @objc func dismiss(_ isPoster: Bool = false) {
        
        ///通知h5 finish
        if isPoster == false {
            QNotification.post(name: QNotificationKey.shareCloseResultKey.name, object: nil)
        }

        QAnalyticsPublicEventFunction.endPagePopViewShareChannel(style: self.shareViewStyle)
        let styles: [ImageShareViewStyle] = [
            .allCommentCardShareChannal, .singleCommentCardShareChannal, .bookCardShareChannal,
            .goodsCardShareChannal, .personalCardShareChannal, .storeCardShareChannal,
            .winwillCardShareChannel, .questionCardShareChannel, .calendarCardShareChannal,.readActivityCardShareChannal
        ]
        if styles.contains(self.shareViewStyle) {
            return
        }
        UIView.animate(withDuration: 0.25) {
            self.backgroundView.transform.ty = Self.height
            self.backgroundColor = .clear
        } completion: { _ in
            self.removeFromSuperview()
        }
    }

    @objc func save(image: UIImage, didFinishSavingWithError: NSError?, contextInfo: AnyObject) {
        if didFinishSavingWithError == nil {
            SIToast.makeToast("保存到相册成功")
        } else {
            SIToast.makeToast("保存到相册失败")
        }
    }
}

extension ImageShareActionView: UIGestureRecognizerDelegate {
    
    override func gestureRecognizerShouldBegin(_ gestureRecognizer: UIGestureRecognizer) -> Bool {
        if gestureRecognizer.isKind(of: UITapGestureRecognizer.self) {
            return gestureRecognizer.location(in: self.backgroundView).y < 0
        }
        return true
    }
}

extension ImageShareActionView: UICollectionViewDataSource, UICollectionViewDelegateFlowLayout {
    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        return self.actionEvents.count
    }
    
    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        let cell = collectionView.dequeueReusableCell(withClass: ShareItemCell.self, for: indexPath)
        let event = self.actionEvents[indexPath.item]
        var image: UIImage?
        var title = ""
        switch event {
        case .wxType:
            image = R.image.weChat()
            title = "微信好友"
        case .wxFriendsType:
            image = R.image.friendCircle()
            title = "朋友圈"
        case .sinaType:
            image = R.image.sina()
            title = "微博"
        case .makerPosterType:
            image = R.image.poster()
            title = "生成海报"
        case .savePhotos:
            image = R.image.shareDownload()
            title = "保存到相册"
        }
        cell.imageView.image = image
        cell.titleLabel.text = title
        return cell
    }
    
    func collectionView(_ collectionView: UICollectionView,
                        layout collectionViewLayout: UICollectionViewLayout,
                        sizeForItemAt indexPath: IndexPath) -> CGSize {
        let threshold = QWidthScreen - 16
        let maxWidth = (78 * self.actionEvents.count).cgFloat
        if maxWidth < threshold {
            let width = threshold / self.actionEvents.count.cgFloat
            return CGSize(width: width, height: Self.height - 42)
        } else {
            return CGSize(width: 78, height: Self.height - 42)
        }
    }
    
    func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        let event = self.actionEvents[indexPath.item]
        self.actionType(type: event)
    }
}

internal class ShareItemCell: UICollectionViewCell {
    
    let imageView = UIImageView().then { imageView in
        imageView.contentMode = .scaleAspectFill
    }
    let titleLabel = UILabel().then { label in
        label.font = .xLight(12)
        label.textColor = .x666666
        label.textAlignment = .center
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.contentView.addSubviews([self.imageView, self.titleLabel])
        self.imageView.snp.makeConstraints { make in
            make.width.height.equalTo(54)
            make.centerX.equalToSuperview()
            make.top.equalToSuperview().offset(16)
        }
        self.titleLabel.snp.makeConstraints { make in
            make.centerX.equalTo(self.imageView)
            make.top.equalTo(self.imageView.snp.bottom).offset(8)
        }
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}

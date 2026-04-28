//
//  ImageViewShareKit.swift
//  SISYPHE
//
//  Created by BANYAN on 2019/11/19.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QHeightStatus
import let SiSYPHEBase.QHeightBottom
import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QHeightScreen
import typealias SiSYPHEBase.Function
import let SiSYPHEBase.QWidthScreen
import let SiSYPHEBase.kMargin
import UIKit
import SnapKit
import let SiSYPHEBase.QNotification


enum ShareCardType: Int {
    /// 文章
    case article = 0
    /// 商品
    case goods
    /// 个人主页
    case personal
    /// 店铺
    case store
    /// 问闻书店
    case winwill
    /// 千闻千问
    case question
    /// 文化活动
    case culturalActivity
    /// 旅行定制店
    case travelCustom
    /// 赠送好友
    case bless
    /// 视频分享
    case video
    /// 小王子图书
    case littleKingBook
    /// 书评
    case bookComment
    /// 书摘
    case bookDigest
    /// 书摘集合
    case digestAssemble
    /// UGC分享
    case readPlanShare
    /// 阅历书摘
    case cardCalendarDigest
    /// 阅历
    case cardCalendar
    /// 阅历评论
    case cardCalendarComment
//    /// 每日画题
//    case drawingTopic
    /// 评论
    case comment
    /// 勋章
    case award
    /// 30周年勋章
    case yearsAward
    /// 30周年 实体勋章
    case yearsEntityAward
    /// 30周年 单个出版社分享
    case yearsOnePress
    
    /// 盗墓笔记活动主页面分享
    case notesMain
    /// 盗墓笔记活动分数页分享
    case notesScore
    /// 盗墓笔记活动流程页分享
    case notesFlow
    
    /// 蓝色禁区搭档分享
    case bluePartner
    /// 蓝色禁区排行榜分享
    case blueLockRank
    
    /// 蓝色禁区勋章
    case blueBage
    
    /// 阅读活动单张
    case readActivitySingle
    /// 阅读活动多张
    case readActivityMuti
    /// 阅读
    case h5ReadActivity
    // 重磅
    case blockbuster
    /// 科幻月
    case scienceFiction
    /// 重磅详情
    case blockbusterDetail
    /// 无
    case none
}

class ImageViewShareKit: UIView {
    
    var reportData:Function? // 上报数据回调

    private static let actionViewHeight: CGFloat = 180 + QHeightBottom - (QHeightBottom > 0 ? 34 : 24)

    var shareViewStyle: ImageShareViewStyle = .bookCardShareChannal {
        didSet {
            if self.shareActionView != nil {
                self.shareActionView.shareViewStyle = shareViewStyle
            }
        }
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        self.size = UIScreen.main.bounds.size
        self.addSubviews([self.backgroundView, self.scrollView, titleLabel, closeButton])
        self.backgroundView.snp.makeConstraints { maker in
            maker.edges.equalToSuperview()
        }
        
        closeButton.snp.makeConstraints { (make) in
            make.right.equalTo(-kMargin)
            make.top.equalTo(QHeightStatus + ImageViewShareKit.kCloseMargin)
            make.width.height.equalTo(20)
        }
        
        titleLabel.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.centerY.equalTo(closeButton)
        }
    }

    @available(*, unavailable)
    required init?(coder aDecoder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    // MARK: - lazy var
    lazy var personPageShareView = PersonalCardView()
    lazy var bookShareView = BookShareView(frame: CGRect(x: 0, y: 0, width: QWidthScreen, height: 0))
    lazy var blessShareView = BlessShareView(frame: CGRect(x: 0, y: 0, width: QWidthScreen, height: 0))
    lazy var subjectShareView = SubjectShareView(frame: CGRect(x: 0, y: 0, width: QWidthScreen, height: 0))
    lazy var blockbusterShareView = BlockBusterShareView(frame: CGRect(x: 0, y: 0, width: QWidthScreen, height: 0))
    lazy var storeShareView = StoreShareView()
    lazy var travelShareView = TravelCustomShareView()
    lazy var winwillShareView = WinWillShareView()
    lazy var questionShareView = QuestionShareView()
    lazy var culturalActivityShareView = CulturalActivityShareView()
    lazy var videoShareView = VideoShareView()
    lazy var littleKingBookShareView = LittleKingBookShareView()
    lazy var bookCommentView = BookCommentShareView(frame: CGRect(x: 0, y: 0, width: QWidthScreen, height: 0))
    lazy var bookDigestView = BookDigestShareView(frame: CGRect(x: 0, y: 0, width: QWidthScreen, height: 0))
    lazy var bookAssembleView = BookAssembleShareView(frame: CGRect(x: 0, y: 0, width: QWidthScreen, height: 0))
    lazy var readPlanShareView = ReadPlanShareView(frame: CGRect(x: 0, y: 0, width: QWidthScreen, height: 0))
    lazy var calendarShareView = CherishDateShareView(frame: CGRect(x: 0, y: 0, width: 0, height: 0))
    lazy var awardShareView = AwardShareView(frame: CGRect(x: 0, y: 0, width: QWidthScreen, height: 0))
    lazy var readActiviSingleView = ReadActivitySingleView(frame: CGRect(x: 0, y: 0, width: QWidthScreen, height: 0))
    lazy var readActiviMutiView = ReadActivityMutiView(frame: CGRect(x: 0, y: 0, width: QWidthScreen, height: 0))
    lazy var h5ReadActiviView = H5ActivityView(frame: CGRect(x: 0, y: 0, width: QWidthScreen, height: 0))
    //30周年勋章
    lazy var yearsAwardShareView = YearsAwardShareView(frame: CGRect(x: 0, y: 0, width: QWidthScreen, height: 0))
    //30周年 实体勋章
    lazy var yearsEntityAwardShareView = YearsEntityMedalShareView(frame: CGRect(x: 0, y: 0, width: QWidthScreen, height: 0))
    //30周年 单个出版社
    lazy var yearsPressShareView = YearsPressShareView(frame: CGRect(x: 0, y: 0, width: QWidthScreen, height: 0))
    
    
    //盗墓笔记活动主页面分享
    lazy var noteMainShareView = NotesMainShareView(frame: CGRect(x: 0, y: 0, width: QWidthScreen, height: 0))
    //盗墓笔记活动分数分享
    lazy var noteScoreShareView = NotesScoreShareView(frame: CGRect(x: 0, y: 0, width: QWidthScreen, height: 0))
    //盗墓笔记活动流程分享
    lazy var noteFlowShareView = NotesFlowShareView(frame: CGRect(x: 0, y: 0, width: QWidthScreen, height: 0))
    
    //科幻月
    lazy var scienceFictionShareView = ScienceFictionShareView(frame: CGRectMake(0, 0, QWidthScreen, 0))
    //重磅详情
    lazy var blockbusterDetailShareView = BlockbusterDetailShareView(frame: CGRectMake(0, 0, QWidthScreen, 0))
    //蓝色搭档分享
    lazy var bluePartnerShareView = SIBLPartnerShareView(frame: CGRect(x: 0, y: 0, width: QWidthScreen, height: 0))
    ///蓝色禁区排行榜分享
    lazy var blueLockRankListShareView = SIBLRankListShareView()
    /// 蓝色禁区勋章
    lazy var blueBageView = SIBlueBageShareView(frame: CGRectMake(0, 0, QWidthScreen, 0))
    
    private var shareActionView: ImageShareActionView!
    private var blurView: UIView?
    private lazy var shadowView = UIView()

    private lazy var scrollView = UIScrollView().then { scrollView in
        scrollView.alwaysBounceVertical = false
        scrollView.showsVerticalScrollIndicator = false
        scrollView.showsHorizontalScrollIndicator = false
        if #available(iOS 11.0, *) {
            scrollView.contentInsetAdjustmentBehavior = .never
        }
//        scrollView.contentInset.top = QHeightStatus
    }


    private weak var shareView: UIView?
    
    var actionEventBlock: ((ImageShareActionEventType, ImageShareViewStyle) -> Void)?
    var shareSuccessBlock: ((ImageShareActionEventType, ImageShareViewStyle, Bool) -> Void)?
    // MARK: - Setter
    var shareModel: ShareModel? {
        didSet {
            self.updateViewData()
        }
    }

    var shareCardType: ShareCardType = .none {
        didSet {
            self.updateViewData()
            self.viewLayout()
        }
    }
    lazy var shareImageView = UIImageView().then {
        $0.si.viewRadius(8)
        $0.backgroundColor = .clear
        $0.contentMode = .scaleAspectFit
    }
    private lazy var backgroundView = UIImageView().then {
        $0.isUserInteractionEnabled = true
        let blurView = $0.si.addCoverBlur()
        blurView.si.addGradientColor(colors: [UIColor(white: 0, alpha: 0.5).cgColor, UIColor.black.cgColor],
                                      locations: [0, 1], start: CGPoint(x: 0.5, y: 0.04),
                                      end: CGPoint(x: 1, y: 1))
        blurView.backgroundColor = .xBlack(0.4)
    }

    lazy var closeButton = UIButton().then { button in
        button.setImage(R.image.shareClose(), for: .normal)
        button.rx.tap.subscribe(onNext: { [weak self] _ in
            self?.close()
        }).disposed(by: self.rx.disposeBag)
    }
    
    lazy var titleLabel = UILabel.label(.xRegular(16), textColor: .white, text: "生成分享海报")

    // MARK: - public Methods
    func showCardType(cardType: ShareCardType) {
        self.shareCardType = cardType
        self.scrollView.setNeedsLayout()
        self.scrollView.layoutIfNeeded()
        DispatchQueue.main.asyncAfter(deadline: .now() + .milliseconds(100)) {
            switch self.shareCardType {
            case .article:
                if self.shareModel?.showImgTypeEnum == .DETAIL {
                    /// 主图模式下，分享的图片不是模糊的
                    self.subjectShareView.needBlur = false
                    self.subjectShareView.shareModel = self.shareModel
                }
                self.shareImageView.image = self.subjectShareView.si.screenshotContainsBlurEffect()
                self.shareModel?.cardImage = self.shareImageView.image
            case .blockbuster:
                self.shareImageView.image = self.blockbusterShareView.si.screenshotContainsBlurEffect()
                self.shareModel?.cardImage = self.shareImageView.image
            case .goods:
                self.shareImageView.image = self.bookShareView.screenshot
                self.shareModel?.cardImage = self.shareImageView.image
                
            case .bless:
                self.shareImageView.image = self.blessShareView.screenshot
                self.shareModel?.cardImage = self.shareImageView.image
                self.shareImageView.si.viewRadius(0)
            case .store:
                self.shareImageView.image = self.storeShareView.screenshot
                self.shareModel?.cardImage = self.shareImageView.image

            case .travelCustom:

                self.shareImageView.image = self.travelShareView.screenshot
                self.shareModel?.cardImage = self.shareImageView.image
                
            case .award:
                self.shareImageView.image = self.awardShareView.screenshot
                self.shareModel?.cardImage = self.shareImageView.image
             
            case .yearsAward:
                self.shareImageView.image = self.yearsAwardShareView.screenshot
                self.shareModel?.cardImage = self.shareImageView.image
              
            case .yearsEntityAward:
                self.shareImageView.image = self.yearsEntityAwardShareView.screenshot
                self.shareModel?.cardImage = self.shareImageView.image
                
            case .yearsOnePress: //30周年 单个出版社分享
                self.shareImageView.image = self.yearsPressShareView.screenshot
                self.shareModel?.cardImage = self.shareImageView.image
                
            case .notesMain: //盗墓笔记活动主页面分享
                self.shareImageView.si.viewRadius(0)
                self.shareImageView.image = self.noteMainShareView.screenshot
                self.shareModel?.cardImage = self.shareImageView.image
            case .notesScore: //盗墓笔记
                self.shareImageView.si.viewRadius(0)
                self.shareImageView.image = self.noteScoreShareView.screenshot
                self.shareModel?.cardImage = self.shareImageView.image
            case .bluePartner: //蓝色搭档
//                self.shareImageView.si.viewRadius(0)
                self.shareImageView.image = self.bluePartnerShareView.screenshot
                self.shareModel?.cardImage = self.shareImageView.image
            case .blueLockRank://蓝色禁区排行榜
                self.shareImageView.image = self.blueLockRankListShareView.screenshot
                self.shareModel?.cardImage = self.shareImageView.image
            case .notesFlow: //盗墓笔记活动流程分享
                self.shareImageView.si.viewRadius(0)
                self.shareImageView.image = self.noteFlowShareView.screenshot
                self.shareModel?.cardImage = self.shareImageView.image
                
            case .readActivitySingle:
                self.shareImageView.image = self.readActiviSingleView.si.takeSnapshot()
                self.shareModel?.cardImage = self.shareImageView.image
                
            case .readActivityMuti:
                self.shareImageView.image = self.readActiviMutiView.si.takeSnapshot()
                self.shareModel?.cardImage = self.shareImageView.image
                
            case .h5ReadActivity:
                self.shareImageView.image = self.h5ReadActiviView.si.takeSnapshot()
                self.shareModel?.cardImage = self.shareImageView.image

            case .personal:
                self.shareImageView.image = self.personPageShareView.screenshot
                self.shareModel?.cardImage = self.shareImageView.image

            case .winwill:
                self.shareImageView.image = self.winwillShareView.screenshot
                self.shareModel?.cardImage = self.shareImageView.image
            case .question:
                self.shareImageView.image = self.questionShareView.screenshot
                self.shareModel?.cardImage = self.shareImageView.image
            case .cardCalendar:
                self.shareImageView.image = self.calendarShareView.screenshot
                self.shareModel?.cardImage = self.shareImageView.image
                
            case .culturalActivity:
                self.shareImageView.image = self.culturalActivityShareView.screenshot
                self.shareModel?.cardImage = self.shareImageView.image
            case .video:
                self.shareImageView.image = self.videoShareView.screenshot
                self.shareModel?.cardImage = self.shareImageView.image
            case .littleKingBook:
                self.shareImageView.image = self.littleKingBookShareView.screenshot
                self.shareModel?.cardImage = self.shareImageView.image
            case .bookComment:
                self.shareImageView.image = self.bookCommentView.screenshot
                self.shareModel?.cardImage = self.shareImageView.image
                if let cgColor = self.bookCommentView.backBorderColor {
                    self.shareImageView.layer.borderColor = cgColor
                    self.shareImageView.layer.borderWidth = 0.5
                }
                
            case .bookDigest:
                self.shareImageView.image = self.bookDigestView.screenshot
                self.shareModel?.cardImage = self.shareImageView.image
                if let cgColor = self.bookDigestView.backBorderColor {
                    self.shareImageView.layer.borderColor = cgColor
                    self.shareImageView.layer.borderWidth = 0.5
                }
                
            case .digestAssemble:
                self.shareImageView.image = self.bookAssembleView.screenshot
                self.shareModel?.cardImage = self.shareImageView.image
                if let cgColor = self.bookAssembleView.backBorderColor {
                    self.shareImageView.layer.borderColor = cgColor
                    self.shareImageView.layer.borderWidth = 0.5
                }
            case .readPlanShare:
                self.shareImageView.image = self.readPlanShareView.screenshot
                self.shareModel?.cardImage = self.readPlanShareView.outputImage
            //科幻月
            case .scienceFiction:
                self.shareImageView.image = self.scienceFictionShareView.screenshot
                self.shareModel?.cardImage = self.shareImageView.image
            //重磅
            case .blockbusterDetail:
                self.shareImageView.si.viewRadius(0)
                self.shareImageView.image = self.blockbusterDetailShareView.screenshot
                self.shareModel?.cardImage = self.shareImageView.image
            //蓝色禁区勋章
            case .blueBage:
                self.shareImageView.image = self.blueBageView.screenshot
                self.shareModel?.cardImage = self.shareImageView.image
            default:
                break
            }
            self.shareActionView.shareModel = self.shareModel
            self.shareActionView.shareViewStyle = self.shareViewStyle

            //测试数据
//            self.shareImageView.addSubview(self.travelShareView)
//            self.travelShareView.snp_remakeConstraints({ (make) in
//                make.edges.equalToSuperview()
//            })

            guard let keyWindow = UIWindow.key else { return }
            keyWindow.addSubview(self)
            self.snp.makeConstraints { maker in
                maker.edges.equalToSuperview()
            }
            self.scrollView.transform.ty = QHeightScreen
            self.titleLabel.transform.ty = QHeightScreen
            self.closeButton.transform.ty = QHeightScreen
            self.shareActionView.transform.ty = Self.actionViewHeight
            UIView.animate(withDuration: 0.5, animations: {
                self.scrollView.transform.ty = 0
                self.titleLabel.transform.ty = 0
                self.closeButton.transform.ty = 0
                self.shareActionView.transform.ty = 0
            })
        }
    }

    // MARK: - Private Methods
    private func updateViewData() {
        switch self.shareCardType {
        case .article:
            self.backgroundView.kf.setImage(with: URL(string: self.shareModel?.coverImage))
            self.subjectShareView.shareModel = self.shareModel
            
        case .blockbuster:
            self.backgroundView.kf.setImage(with: URL(string: self.shareModel?.coverImage))
            self.blockbusterShareView.shareModel = self.shareModel

        case .goods:
            self.backgroundView.si.loadImagePath(path: shareModel?.coverImage)
            self.bookShareView.shareModel = self.shareModel
        case .bless:
//            self.backgroundView.exp_loadImagePath(path: shareModel?.coverImage)
//
            self.backgroundView.subviews.forEach({ $0.removeFromSuperview() })
            self.backgroundView.layer.sublayers?.forEach({ $0.removeFromSuperlayer() })
            self.backgroundView.backgroundColor = UIColor.adapterColor("#65543E")

//            self.backgroundView.si.addGradientColor(
//                to: UIScreen.main.bounds,
//                colors: [UIColor.adapterColor("#7A654A").cgColor, UIColor.adapterColor("#A88C6A").cgColor],
//                locations: [0, 1],
//                start: CGPoint(x: 0.5, y: 1),
//                end: CGPoint(x: 0.5, y: 1)
//            )
            self.blessShareView.shareModel = self.shareModel
 
        case .store:
            self.backgroundView.image = R.image.store_share_bg()
            self.storeShareView.shareModel = self.shareModel

        case .travelCustom:
            self.backgroundView.image = R.image.store_travel_share_bg()
            self.travelShareView.shareModel = self.shareModel
            
        case .award:

            self.awardShareView.shareModel = self.shareModel ?? ShareModel()
  
            self.backgroundView.subviews.forEach({ $0.removeFromSuperview() })
            self.backgroundView.layer.sublayers?.forEach({ $0.removeFromSuperlayer() })
            self.backgroundView.backgroundColor = UIColor.adapterColor("#046626")
            self.backgroundView.image = R.image.award_share_texture()
            self.backgroundView.contentMode = .top
            
        case .yearsAward://30周年勋章

            self.yearsAwardShareView.shareModel = self.shareModel ?? ShareModel()
  
            self.backgroundView.subviews.forEach({ $0.removeFromSuperview() })
            self.backgroundView.layer.sublayers?.forEach({ $0.removeFromSuperlayer() })
            self.backgroundView.backgroundColor = UIColor.adapterColor("#0F1017")
            self.backgroundView.contentMode = .top
            
        case .yearsEntityAward:
            self.yearsEntityAwardShareView.shareModel = self.shareModel ?? ShareModel()
  
            self.backgroundView.subviews.forEach({ $0.removeFromSuperview() })
            self.backgroundView.layer.sublayers?.forEach({ $0.removeFromSuperlayer() })
            self.backgroundView.backgroundColor = UIColor.adapterColor("#0F1017")
            self.backgroundView.contentMode = .top
            
        case .yearsOnePress: //30周年单个出版社
            self.yearsPressShareView.shareModel = self.shareModel ?? ShareModel()
  
            self.backgroundView.subviews.forEach({ $0.removeFromSuperview() })
            self.backgroundView.layer.sublayers?.forEach({ $0.removeFromSuperlayer() })
            self.backgroundView.backgroundColor = UIColor.adapterColor("#BF9A6B")
            self.backgroundView.contentMode = .top
            
        case .notesMain: //盗墓笔记活动主页面分享
            
            self.backgroundView.si.loadImagePath(path: shareModel?.coverImage)
            self.noteMainShareView.shareModel = self.shareModel ?? ShareModel()
  
            
        case .notesScore: //盗墓笔记活动
            
            self.backgroundView.image = UIImage.cachedOSSImage("notes_score_bg")
            self.noteScoreShareView.shareModel = self.shareModel ?? ShareModel()
  
        case .notesFlow: //盗墓笔记活动
            
            self.backgroundView.si.loadImagePath(path: shareModel?.coverImage)
            self.noteFlowShareView.shareModel = self.shareModel ?? ShareModel()
        case .bluePartner: //蓝色搭档
            
            self.backgroundView.image = UIImage.cachedOSSImage("notes_score_bg")
            self.bluePartnerShareView.shareModel = self.shareModel ?? ShareModel()
        case .blueLockRank:///蓝色禁区排行榜
//            self.backgroundView.image = R.image.bl_rl_bg()
            self.backgroundView.subviews.forEach({ $0.removeFromSuperview() })
            let blurView = self.backgroundView.si.addCoverBlur()
            blurView.backgroundColor = UIColor(hex: 0xffffff)?.withAlphaComponent(0.2)
            self.blueLockRankListShareView.shareModel = self.shareModel ?? ShareModel()
            
        case .readActivitySingle:

            self.readActiviSingleView.model = self.shareModel?.readActivityModel ?? ReviewExcerptListModel()
  
            self.backgroundView.subviews.forEach({ $0.removeFromSuperview() })
            self.backgroundView.layer.sublayers?.forEach({ $0.removeFromSuperlayer() })
            self.backgroundView.backgroundColor = UIColor.adapterColor("#817756")
            
        case .readActivityMuti:

            self.readActiviMutiView.model = self.shareModel?.readActivityModel ?? ReviewExcerptListModel()
  
            self.backgroundView.subviews.forEach({ $0.removeFromSuperview() })
            self.backgroundView.layer.sublayers?.forEach({ $0.removeFromSuperlayer() })
            self.backgroundView.backgroundColor = UIColor.adapterColor("#817756")
            
        case .h5ReadActivity:

            //全图
            self.backgroundView.si.loadImagePath(path: self.shareModel?.posterImg)
            
            self.backgroundView.subviews.forEach({ $0.removeFromSuperview() })
          
            let blurView = self.backgroundView.si.addCoverBlur()
            blurView.si.addGradientColor(colors: [UIColor(white: 0, alpha: 0.5).cgColor, UIColor.black.cgColor],
                                          locations: [0, 1], start: CGPoint(x: 0.5, y: 0.04),
                                          end: CGPoint(x: 1, y: 1))
            blurView.backgroundColor = .xBlack(0.4)
            
            let cover = self.backgroundView.si.addTransCover(0.3)
            cover.backgroundColor = .xBlack(0.3)

            self.h5ReadActiviView.model = self.shareModel ?? ShareModel()

        case .personal:
            self.backgroundView.si.setOSSImage("personal_share_bg")
            self.personPageShareView.shareModel = self.shareModel ?? ShareModel()

        case .winwill:
            self.backgroundView.image = UIImage()
            self.backgroundView.subviews.forEach({ $0.removeFromSuperview() })
            self.backgroundView.layer.sublayers?.forEach({ $0.removeFromSuperlayer() })
//            self.backgroundView.si.addGradientColor(
//                to: UIScreen.main.bounds,
//                colors: [UIColor(hex: 0x0C1324)!.cgColor, UIColor(hex: 0x475268)!.cgColor],
//                locations: [NSNumber(value: 0), NSNumber(value: 1)],
//                start: CGPoint(x: 0.5, y: 0),
//                end: CGPoint(x: 0.5, y: 1)
//            )
            self.backgroundView.si.gradientColor(CGPoint(x: 0.5, y: 0), CGPoint(x: 0.5, y: 1), [UIColor(hex: 0x0C1324)!.cgColor, UIColor(hex: 0x475268)!.cgColor])
            self.winwillShareView.shareModel = self.shareModel

        case .question:
            self.backgroundView.setWinWillImage("winwill-share-background")
            self.questionShareView.shareModel = self.shareModel

        case .cardCalendar:
            if let image = self.shareModel?.calendarModel?.festivalsBackImage {
                if image == "mask_bg_no_fu" {
                    self.backgroundView.image = R.image.mask_bg_no_fu()
                } else {
                    self.backgroundView.si.setOSSImage(image)
                }
            }
            self.calendarShareView.model = self.shareModel?.calendarModel
            
        case .culturalActivity:
            self.backgroundView.image = self.shareModel?.activityImage
            self.culturalActivityShareView.shareModel = self.shareModel
        case .video:
            self.videoShareView.shareModel = self.shareModel
        case .littleKingBook:
            self.backgroundView.si.loadImagePath(path: self.shareModel?.coverImage)
            self.backgroundView.subviews.forEach({ $0.removeFromSuperview() })
            let blurView = self.backgroundView.si.addCoverBlur()
            blurView.backgroundColor = UIColor(hex: 0x121422)?.withAlphaComponent(0.5)
            self.littleKingBookShareView.shareModel = self.shareModel
        case .bookComment:
            self.backgroundView.si.loadImagePath(path: shareModel?.coverImage)
            self.bookCommentView.shareModel = self.shareModel
        case .bookDigest:
            self.backgroundView.si.loadImagePath(path: shareModel?.coverImage)
            self.bookDigestView.shareModel = self.shareModel
            
        case .digestAssemble:
            self.backgroundView.si.loadImagePath(path: shareModel?.coverImage)
            self.bookAssembleView.shareModel = self.shareModel
        case .readPlanShare:
            self.backgroundView.si.setOSSImage("ugc_plan_share_back")
            self.readPlanShareView.shareModel = self.shareModel
        case .scienceFiction: ///科幻月
            self.backgroundView.si.loadImagePath(path: self.shareModel?.scienceFictionShareModel?.sharePosterIllustrationsUrl ?? "")
            self.scienceFictionShareView.shareModel = self.shareModel
        case .blockbusterDetail: ///重磅
            self.backgroundView.si.loadImagePath(path: self.shareModel?.blockbusterDetailShareModel?.posterImageUrl ?? "")
            self.blockbusterDetailShareView.shareModel = self.shareModel
        case .blueBage://蓝色禁区 勋章
            self.blueBageView.shareModel = self.shareModel ?? ShareModel()
//            self.backgroundView.subviews.forEach({ $0.removeFromSuperview() })
//            self.backgroundView.layer.sublayers?.forEach({ $0.removeFromSuperlayer() })
//            self.backgroundView.backgroundColor = UIColor.adapterColor("#046626")
//            self.backgroundView.image = R.image.award_share_texture()
//            self.backgroundView.contentMode = .top
        default:
            break
        }
    }
    private func resetShareActionView() {
        self.shareActionView = ImageShareActionView.initWithStyle(
            viewStyle: self.shareViewStyle,
            show: false,
            actionEventBlock: { [weak self] (type, viewStyle) in
                self?.actionEventBlock?(type, viewStyle)
                self?.close()
            },
            shareModel: self.shareModel,
            shareSuccessBlock: { [weak self] (eventType, viewStyle, flag) in
                self?.shareSuccessBlock?(eventType, viewStyle, flag)
            })
        self.shareActionView.shareKitType = .poster
        self.addSubview(self.shareActionView)
        self.shareActionView.snp.makeConstraints { maker in
            maker.leading.trailing.bottom.equalToSuperview()
            maker.height.equalTo(Self.actionViewHeight)
        }
        self.shareActionView.reportData = self.reportData
    }
    
    static let kScroNavMargin: CGFloat = 24
    static let kCloseMargin: CGFloat = 12

    private func viewLayout() {
        var contentHeight: CGFloat = 0
        var scroNavMargin: CGFloat = ImageViewShareKit.kScroNavMargin
        switch self.shareCardType {
        case .article:
            self.subjectShareView.refreshLayout()
            contentHeight = self.subjectShareView.viewHight
            self.shareView = self.subjectShareView
        case .blockbuster:
            self.blockbusterShareView.refreshLayout()
            contentHeight = self.blockbusterShareView.viewHight
            self.shareView = self.blockbusterShareView
        case .store:
            contentHeight = StoreShareView.height
            self.shareView = self.storeShareView
        case .travelCustom:
            contentHeight = TravelCustomShareView.height
            self.shareView = self.travelShareView
            
        case .award:
            contentHeight = AwardShareView.height
            self.shareView = self.awardShareView
        case .yearsAward: // 30周年勋章
            contentHeight = YearsAwardShareView.height
            self.shareView = self.yearsAwardShareView
        case .yearsEntityAward:
            contentHeight = YearsEntityMedalShareView.height
            self.shareView = self.yearsEntityAwardShareView
        case .yearsOnePress://30周年单个出版社
            contentHeight = YearsPressShareView.height
            self.shareView = self.yearsPressShareView
        case .notesMain://盗墓笔记活动主页面分享
            contentHeight = NotesMainShareView.height
            self.shareView = self.noteMainShareView
        case .notesScore://盗墓笔记
            contentHeight = NotesScoreShareView.height
            self.shareView = self.noteScoreShareView
        case .notesFlow://盗墓笔记
            contentHeight = NotesFlowShareView.height
            self.shareView = self.noteFlowShareView
        case .bluePartner://蓝色搭档
            contentHeight = SIBLPartnerShareView.height.sfit
            self.shareView = self.bluePartnerShareView
        case .blueLockRank:///蓝色禁区排行榜分享
            self.blueLockRankListShareView.refreshLayout()
            contentHeight = self.blueLockRankListShareView.viewHight
            self.shareView = self.blueLockRankListShareView
        case .readActivitySingle:
            self.readActiviSingleView.refreshLayout()
            contentHeight = self.readActiviSingleView.viewHight
            self.shareView = self.readActiviSingleView
        case .readActivityMuti:
            self.readActiviMutiView.refreshLayout()
            contentHeight = self.readActiviMutiView.viewHight
            self.shareView = self.readActiviMutiView
        case .h5ReadActivity:
            self.h5ReadActiviView.refreshLayout()
            contentHeight = self.h5ReadActiviView.viewHight
            self.shareView = self.h5ReadActiviView
        case .goods:
            contentHeight = BookShareView.height
            self.shareView = self.bookShareView
        case .bless:
            self.blessShareView.refreshLayout()
            contentHeight = self.blessShareView.viewHight
            scroNavMargin = 4
            self.shareView = self.blessShareView
        case .personal:
            contentHeight = PersonalCardView.height
            self.shareView = self.personPageShareView
        case .winwill:
            contentHeight = WinWillShareView.height
            self.shareView = self.winwillShareView
        case .question:
            contentHeight = QuestionShareView.height
            self.shareView = self.questionShareView
        case .culturalActivity:
            self.culturalActivityShareView.refreshLayout()
            contentHeight = self.culturalActivityShareView.viewHight
            self.shareView = self.culturalActivityShareView
        case .video:
            self.videoShareView.refreshLayout()
            contentHeight = self.videoShareView.viewHight
            self.shareView = self.videoShareView
        case .littleKingBook:
            contentHeight = LittleKingBookShareView.height
            self.shareView = self.littleKingBookShareView
        case .bookComment:
            self.bookCommentView.refreshLayout()
            contentHeight = self.bookCommentView.viewHight
            self.shareView = self.bookCommentView
        case .bookDigest:
            self.bookDigestView.refreshLayout()
            contentHeight = self.bookDigestView.viewHight
            self.shareView = self.bookDigestView
            
        case .digestAssemble:
            self.bookAssembleView.refreshLayout()
            contentHeight = self.bookAssembleView.viewHight
            self.shareView = self.bookAssembleView
            
        case .readPlanShare:
            contentHeight = self.readPlanShareView.finalHeight
            self.shareView = self.readPlanShareView
        case .cardCalendar:
            contentHeight = CherishDateShareView.height
            self.shareView = self.calendarShareView
        case .scienceFiction: /// 科幻月
            contentHeight = ScienceFictionShareView.viewHeight
            self.shareView = self.scienceFictionShareView
            
        case .blockbusterDetail: ///重磅详情
            self.blockbusterDetailShareView.refreshLayout()
            contentHeight = self.blockbusterDetailShareView.viewHight
            self.shareView = self.blockbusterDetailShareView
        case .blueBage: //蓝色禁区勋章
            contentHeight = SIBlueBageShareView.height
            self.shareView = self.blueBageView
        default:
            break
        }

        guard let shareView = self.shareView,
              let keyWindow = UIWindow.key
               else { return }
        self.resetShareActionView()
        self.scrollView.snp.remakeConstraints { maker in
            maker.top.equalTo(NavBarHeight + scroNavMargin)
            maker.leading.trailing.equalToSuperview()
            maker.bottom.equalTo(self.shareActionView.snp.top)
        }
        keyWindow.insertSubview(shareView, at: 0)
        shareView.snp.remakeConstraints { maker in
            maker.leading.equalToSuperview()
            maker.trailing.equalToSuperview()
            maker.width.equalToSuperview()
            maker.height.equalTo(contentHeight)
            maker.top.equalToSuperview()
        }
        
        let scale = (QWidthScreen - kShareMargin * 2)/QWidthScreen
        let scaleHeight = scale * contentHeight
        
        scrollView.addSubview(shareImageView)
        shareImageView.snp.remakeConstraints { make in
            make.top.equalToSuperview()
            make.left.equalTo(kShareMargin)
            make.width.equalTo(QWidthScreen - kShareMargin * 2)
            make.height.equalTo(scaleHeight)
        }
        
        scrollView.contentSize.height = scaleHeight + 30
    }
    
    let kShareMargin: CGFloat = 24
    
    private func close() {
        
        ///通知h5 finish
        QNotification.post(name: QNotificationKey.shareCloseResultKey.name, object: nil)
        
        switch self.shareCardType {
        case .culturalActivity:
            self.culturalActivityShareView.removeFromSuperview()
        case .video:
            self.videoShareView.removeFromSuperview()
        case .readPlanShare:
            self.readPlanShareView.removeFromSuperview()
            self.readPlanShareView.outputView.removeFromSuperview()
            
        default:
            break
        }
        
        if let shareView = shareView {
            shareView.removeFromSuperview()
        }
        
        UIView.animate(withDuration: 0.3, animations: {
            self.shareActionView.transform.ty = Self.actionViewHeight
            self.scrollView.transform.ty = QHeightScreen
            self.closeButton.transform.ty = QHeightScreen
            self.titleLabel.transform.ty = QHeightScreen
        }, completion: { _ in
            self.removeFromSuperview()
        })
    }
    
}

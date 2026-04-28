//
//  ImageViewShareCollectKit.swift
//  SISYPHE
//
//  Created by BANYAN on 2019/11/19.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//

import class RxSwift.MainScheduler
import typealias RxSwift.RxTimeInterval
import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QHeightStatus
import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QHeightScreen
import typealias SiSYPHEBase.Function
import let SiSYPHEBase.QWidthScreen
import let SiSYPHEBase.kMargin

import UIKit
import SnapKit


extension ImageViewShareCollectKit: UICollectionViewDataSource, UICollectionViewDelegate {
    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        
        if self.shareCardType == .cardCalendar {
            if let shareModel = self.shareModel, let calendarModel = shareModel.calendarModel, calendarModel.commentList.count > 0 {
                return 3
            }
            return 2
        }  else if self.shareCardType == .goods {
            if !(self.shareModel?.spuOnlyPosterImage ?? false) {
                return 2
            }
            return 1
        } else {
            return 0
        }
    }
    
    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
    
        var identifier = ""
        
        if self.shareCardType == .cardCalendar {
            if indexPath.item == 0 {
                identifier = kCalendarCardID
            } else if indexPath.item == 1 {
                identifier = kCalendarArtID
            } else if indexPath.item == 2 {
                identifier = kCalendarID
            }
            
            guard let cell = collectionView.dequeueReusableCell(withReuseIdentifier: identifier,
                                                           for: indexPath) as? ImageViewShareSubCell else { return ImageViewShareSubCell() }
            cell.viewWidth = self.calendarWidth
            if self.shareViewImageArray.count > indexPath.item {
                cell.image = self.shareViewImageArray[indexPath.item]
            }
            
            return cell
        } else if self.shareCardType == .goods {
            
            
            if indexPath.item == 0 {
                identifier = kGoodShareID
            } else if indexPath.item == 1 {
                identifier = kGoodCardID
            }

            guard let cell = collectionView.dequeueReusableCell(withReuseIdentifier: identifier,
                                                           for: indexPath) as? ImageViewShareSubCell else { return ImageViewShareSubCell() }
            cell.viewWidth = self.calendarWidth
            if self.shareModel?.spuOnlyPosterImage ?? false {
                cell.viewWidth = QWidthScreen - 24 * 2
            }
            cell.image = self.shareViewImageArray[indexPath.item]
            return cell
            
        } else {
            return ImageViewShareSubCell()
        }

    }
    
    func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {

    }
    
    func scrollViewDidScroll(_ scrollView: UIScrollView) {
        
        //监听scrollView停止滚动
        NSObject.cancelPreviousPerformRequests(withTarget: self)
        perform(#selector(scrollViewDidEndScrollingAnimation(_:)), with: scrollView, afterDelay: 0.1)

    }
    

    func scrollViewDidEndScrollingAnimation(_ scrollView: UIScrollView) {

        NSObject.cancelPreviousPerformRequests(withTarget: self)
        
        let contentOffsetX = scrollView.contentOffset.x
        let item = Int(floor(contentOffsetX / (calendarMargin + calendarWidth) + 0.5))
        currentIndex = item
        self.shareModel?.cardImage = self.shareViewImageArray[item]
        if self.shareCardType == .cardCalendar {
            /// 阅历分享
  
            ///阅历 主页样式分享 - 分为 标准 和 龙版
            if let shareModel = self.shareModel, let calendarModel = shareModel.calendarModel {
                if calendarModel.calendarType == .norm {
                    self.backgroundView.image = nil
                    self.backgroundView.backgroundColor = .adapterColor("#043C26")
                } else {
                    self.backgroundView.image = nil
                    self.backgroundView.backgroundColor = .adapterColor("#101010")
                }
            } else {
                self.backgroundView.image = nil
                self.backgroundView.backgroundColor = .xBlack(0.3)
            }
            
            if item == 0 {
                if let festivalColor = self.shareModel?.calendarModel?.cardfestivalColor {
                    self.backgroundView.image = nil
                    self.backgroundView.backgroundColor = festivalColor
                }
            }
            
        }
        
        
//        if self.shareCardType == .drawingTopic {
//            self.backgroundView.contentMode = .scaleAspectFill
//            self.backgroundView.subviews.forEach({ $0.isHidden = true })
//            self.backgroundView.backgroundColor = UIColor.clear
//            var urlStr = ShareData.instance.todayGallery
//            if let url = self.shareModel?.drawingTopicCalendarModel?.url {
//                urlStr = url
//            }
//            
//            backgroundView.si.sLoadImageUrlString(path: urlStr)
//            if let view = backgroundView.viewWithTag(101) {
//                view.isHidden = false
//            }
//        }

    }

}

class ImageViewShareCollectKit: UIView {
    
    let kCalendarCardID = "kCalendarCardID"
    let kCalendarArtID = "kCalendarArtID"
    let kCalendarID = "kCalendarID"
    
    let kGoodShareID = "kGoodShareID"
    let kGoodCardID = "kGoodCardID"
    
    var reportData:Function? // 上报数据回调

    private var actionViewHeight: CGFloat {
        get {
//            if self.shareCardType == .drawingTopic {
//                // 每日画题的分享view高度
//                return 144.fit
//            }
            return 180.fit
        }
    }
    
    var calendarWidth: CGFloat = 300.fit
    var calendarMargin: CGFloat = 16

    var shareViewStyle: ImageShareViewStyle = .bookCardShareChannal {
        didSet {
            if self.shareActionView != nil {
                self.shareActionView?.shareViewStyle = shareViewStyle
            }
        }
    }

//    /// 只用于初始化 每日画题 下载界面 -- 图片的宽度不是固定的，需要根据屏幕高度来计算
//    init(drawingTopicType: ShareCardType = .drawingTopic) {
//        super.init(frame: CGRectZero)
//        self.shareCardType = drawingTopicType
//
//        let itemHeight = QHeightScreen - self.actionViewHeight - NavBarHeight - ImageViewShareKit.kScroNavMargin
//        calendarWidth = (itemHeight/QHeightScreen) * QWidthScreen
//
//        itemSize = CGSize(width: calendarWidth, height: itemHeight)
//        self.size = UIScreen.main.bounds.size
//        self.addSubviews([self.backgroundView, self.scrollView, self.collectionView, titleLabel, closeButton])
//        self.backgroundView.snp.makeConstraints { maker in
//            maker.edges.equalToSuperview()
//        }
//
//        closeButton.snp.makeConstraints { (make) in
//            make.right.equalTo(-kMargin)
//            make.top.equalTo(QHeightStatus + ImageViewShareKit.kCloseMargin)
//            make.width.height.equalTo(20)
//        }
//
//        titleLabel.snp.makeConstraints { make in
//            make.centerX.equalToSuperview()
//            make.centerY.equalTo(closeButton)
//        }
//    }
    
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        itemSize = CGSize(width: calendarWidth, height: QHeightScreen - self.actionViewHeight - NavBarHeight - ImageViewShareKit.kScroNavMargin)
        self.size = UIScreen.main.bounds.size
        self.addSubviews([self.backgroundView, self.scrollView, self.collectionView, titleLabel, closeButton])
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
    lazy var goodCardView = GoodCardShareView(frame: CGRect(x: 0, y: 0, width: QWidthScreen, height: 0))
    lazy var goodShareView = BookShareView(frame: CGRect(x: 0, y: 0, width: QWidthScreen, height: 0))
    // 卡片
    lazy var calendarCardView = CalendarCardShareView(frame: CGRect(x: 0, y: 0, width: QWidthScreen, height: 0))
    // 插画===>已经改为阅历
    lazy var calendarArtView = CalendarArtShareView(frame: CGRect(x: 0, y: 0, width: QWidthScreen, height: 0))
//    //旧版
//    lazy var calendarShareView = CherishDateShareView(frame: CGRect(x: 0, y: 0, width: QWidthScreen, height: 0))
    //阅历评论
    lazy var calendarCommentShareView = NCCalendarCommentShareView(frame: CGRect(x: 0, y: 0, width: QWidthScreen, height: 0))
    
//    /// 今日画题 -- 壁纸
//    lazy var drawingTopicWallPaperShareView = DrawingtopicShareView(frame: CGRect(x: 0, y: 0, width: QWidthScreen, height: QHeightScreen)).then{
//        $0.viewType = .wallPaperType
//    }
//    /// 今日画题 -- 书摘
//    lazy var drawingTopicBookExcerptShareView = DrawingtopicShareView(frame: CGRect(x: 0, y: 0, width: QWidthScreen, height: QHeightScreen)).then{
//        $0.viewType = .bookExcerptType
//    }
    
    
    /// 每日话题 - 当前准备下载的样式 0壁纸 1书摘
    var currentIndex: Int = 0
    
    private var shareActionView: ImageShareActionView?
    
    /// 保存相册按钮
    private var downloadActionView: UIButton?
    
    private var blurView: UIView?
    private lazy var shadowView = UIView()

    private lazy var scrollView = UIScrollView().then { scrollView in
        scrollView.alwaysBounceVertical = false
        scrollView.showsVerticalScrollIndicator = false
        scrollView.showsHorizontalScrollIndicator = false
        if #available(iOS 11.0, *) {
            scrollView.contentInsetAdjustmentBehavior = .never
        }
        scrollView.contentInset.top = QHeightStatus
    }
    var itemSize = CGSize(width: 0, height: 0)
    
    lazy var closeButton = UIButton().then { button in
        button.setImage(R.image.shareClose(), for: .normal)
        button.rx.tap.subscribe(onNext: { [weak self] _ in
            self?.close()
        }).disposed(by: self.rx.disposeBag)
    }
    
    lazy var titleLabel = UILabel.label(.xRegular(16), textColor: .white, text: "生成分享海报")

    lazy var layout = HomePageFlowLayout()
    lazy var collectionView: UICollectionView = {
        layout.scrollPageWidth = self.itemSize.width + calendarMargin
        layout.scrollDirection = .horizontal
        layout.minimumInteritemSpacing = calendarMargin
        layout.minimumLineSpacing = calendarMargin
        
        var sectionInset = calendarMargin
//        if self.shareCardType == .drawingTopic {
//            // 如果是每日画题，间距需要调整
//            sectionInset = (QWidthScreen - self.itemSize.width) / 2
//        } else {
            sectionInset = (QWidthScreen - self.calendarWidth) / 2
//        }
        
        layout.sectionInset = UIEdgeInsets(top: NavBarHeight + ImageViewShareKit.kScroNavMargin, left: sectionInset, bottom: 0, right: sectionInset)
        layout.itemSize = self.itemSize
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.backgroundColor = .white
        collectionView.showsHorizontalScrollIndicator = false
        collectionView.dataSource = self
        collectionView.delegate = self
        if #available(iOS 11.0, *) {
            collectionView.contentInsetAdjustmentBehavior = .never
        }
        collectionView.showsVerticalScrollIndicator = false
        collectionView.showsHorizontalScrollIndicator = false
        collectionView.alwaysBounceVertical = false
        
        collectionView.register(ImageViewShareSubCell.self, forCellWithReuseIdentifier: kCalendarID)
        collectionView.register(ImageViewShareSubCell.self, forCellWithReuseIdentifier: kCalendarArtID)
        collectionView.register(ImageViewShareSubCell.self, forCellWithReuseIdentifier: kCalendarCardID)
        collectionView.register(ImageViewShareSubCell.self, forCellWithReuseIdentifier: kGoodShareID)
        collectionView.register(ImageViewShareSubCell.self, forCellWithReuseIdentifier: kGoodCardID)
        collectionView.backgroundColor = UIColor.clear
        return collectionView
    }()

    var shareViewArray = [UIView]()
    var shareViewHeightArray = [CGFloat]()
    var shareViewImageArray = [UIImage]()
    
    var actionEventBlock: ((ImageShareActionEventType, ImageShareViewStyle) -> Void)?
    var shareSuccessBlock: ((ImageShareActionEventType, ImageShareViewStyle, Bool) -> Void)?
    // MARK: - Setter
    var shareModel: ShareModel? {
        didSet {
            self.updateViewData()
        }
    }

    var shareCardType: ShareCardType = .article {
        didSet {
            self.updateViewData()
            self.viewLayout()

        }
    }
    private lazy var backgroundView = UIImageView().then { imageView in
        imageView.contentMode = .scaleAspectFill
        imageView.isUserInteractionEnabled = true
    
        let blurView = imageView.si.addCoverBlur()
        blurView.si.addGradientColor(colors: [UIColor(white: 0, alpha: 0.5).cgColor, UIColor.black.cgColor],
                                      locations: [0, 1], start: CGPoint(x: 0.5, y: 0.04),
                                      end: CGPoint(x: 1, y: 1))
        blurView.backgroundColor = .xBlack(0.4)
        
        let coverView = UIView()
        coverView.backgroundColor = .adapterColor("#000000", 0.3)
        coverView.tag = 102
        imageView.addSubview(coverView)
        coverView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        
    }

    // MARK: - public Methods
    func showCardType(cardType: ShareCardType) {

        self.shareCardType = cardType
        self.scrollView.setNeedsLayout()
        self.scrollView.layoutIfNeeded()
        DispatchQueue.main.asyncAfter(deadline: .now() + .milliseconds(100)) {
            switch self.shareCardType {

            case .goods:
                self.shareViewImageArray.append(self.goodCardView.si.screenshotContainsBlurEffect() ?? UIImage())
                if !(self.shareModel?.spuOnlyPosterImage ?? false) {
                    self.shareViewImageArray.append(self.goodShareView.si.screenshotContainsBlurEffect() ?? UIImage())
                } else {
                    self.layout.sectionInset.left = 24
                    self.layout.sectionInset.right = 24
                    self.layout.itemSize = CGSizeMake(QWidthScreen - 24*2, self.itemSize.height)
                }
          
            case .cardCalendar:
                self.shareViewImageArray.append(self.calendarCardView.si.screenshotContainsBlurEffect() ?? UIImage())
                self.shareViewImageArray.append(self.calendarArtView.si.screenshotContainsBlurEffect() ?? UIImage())
                if let shareModel = self.shareModel, let calendarModel = shareModel.calendarModel {
                    self.calendarCommentShareView.calendarModel = calendarModel
                    DispatchQueue.main.asyncAfter (deadline: .now() + 0.5) {
                        self.shareViewImageArray.append(self.calendarCommentShareView.si.screenshotContainsBlurEffect() ?? UIImage())
                        DispatchQueue.main.async {
                            self.collectionView.reloadData()
                        }
                    }
                }
//                self.shareViewImageArray.append(self.calendarShareView.si.screenshotContainsBlurEffect() ?? UIImage())

//            case .drawingTopic:
//                self.shareViewImageArray.append(self.drawingTopicWallPaperShareView.si.screenshotContainsBlurEffect() ?? UIImage())
//                self.shareViewImageArray.append(self.drawingTopicBookExcerptShareView.si.screenshotContainsBlurEffect() ?? UIImage())
                
            default:
                break
                
            }
            self.shareActionView?.shareModel = self.shareModel
            self.shareActionView?.shareViewStyle = self.shareViewStyle
            self.scrollViewDidScroll(self.scrollView)

            guard let keyWindow = UIWindow.key else { return }
            keyWindow.addSubview(self)
            self.snp.makeConstraints { maker in
                maker.edges.equalToSuperview()
            }
            self.scrollView.transform.ty = QHeightScreen
            self.collectionView.transform.ty = QHeightScreen
            self.titleLabel.transform.ty = QHeightScreen
            self.closeButton.transform.ty = QHeightScreen
            self.shareActionView?.transform.ty = self.actionViewHeight
            self.downloadActionView?.transform.ty = self.actionViewHeight

            UIView.animate(withDuration: 0.5) {
                self.scrollView.transform.ty = 0
                self.collectionView.transform.ty = 0
                self.shareActionView?.transform.ty = 0
                self.downloadActionView?.transform.ty = 0
                
                self.titleLabel.transform.ty = 0
                self.closeButton.transform.ty = 0
                
            } completion: { _ in
                self.layoutIfNeeded()
                self.collectionView.reloadData()
            }

        }
    }

    // MARK: - Private Methods
    private func updateViewData() {
        switch self.shareCardType {

        case .goods:
            self.backgroundView.si.loadImagePath(path: shareModel?.coverImage)
            self.goodCardView.shareModel = self.shareModel
            self.goodShareView.shareModel = self.shareModel

        case .cardCalendar:
//            self.calendarShareView.model = self.shareModel?.calendarModel
            self.calendarArtView.model = self.shareModel?.calendarModel
            self.calendarCardView.model = self.shareModel?.calendarModel
            self.calendarCommentShareView.calendarModel = self.shareModel?.calendarModel
//        case .drawingTopic:
//            self.drawingTopicWallPaperShareView.configModel(drawingModel: shareModel?.drawingTopicDayModel, calendarModel: shareModel?.drawingTopicCalendarModel)
//            self.drawingTopicBookExcerptShareView.configModel(drawingModel: shareModel?.drawingTopicDayModel, calendarModel: shareModel?.drawingTopicCalendarModel)
            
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
        self.addSubview(self.shareActionView!)
        self.shareActionView?.snp.makeConstraints { maker in
            maker.leading.trailing.bottom.equalToSuperview()
            maker.height.equalTo(self.actionViewHeight)
        }
        self.shareActionView?.reportData = self.reportData
    }
    
    private func resetdownloadActionView() {
//        if self.shareCardType != .drawingTopic {
//            return
//        }
//        
//        self.downloadActionView = UIButton()
//        self.downloadActionView?.setTitle("保存至相册", for: .normal)
//        self.downloadActionView?.setTitleColor(.adapterColor("#046626"), for: .normal)
//        self.downloadActionView?.titleLabel?.font = .xMedium(14)
//        self.downloadActionView?.backgroundColor = .white
//        self.downloadActionView?.layer.cornerRadius = 4
//        self.downloadActionView?.layer.masksToBounds = true
//        
//        self.addSubview(self.downloadActionView!)
//        
//        self.downloadActionView?.snp.makeConstraints { maker in
//            maker.left.equalTo(38)
//            maker.right.equalTo(-38)
//            maker.height.equalTo(48)
//            maker.bottom.equalTo(-55)
//        }
//        
//        // 保存图片
//        self.downloadActionView?.rx.tap.throttle(RxTimeInterval.seconds(1), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] _ in
//            if let img = self?.shareModel?.cardImage {
//                //壁纸要水印，书摘不需要
//                QTools.shared.saveImage(image: img, imageUrl: nil, isWatermark: self?.currentIndex == 0, isPreview: true)
//                self?.close()
//            }
//        }).disposed(by: self.rx.disposeBag)
    }
    

    private func viewLayout() {
        self.shareViewArray.removeAll()
        self.shareViewHeightArray.removeAll()
        self.shareViewImageArray.removeAll()

        switch self.shareCardType {

        case .goods:
            if let spuOlnyPosterImage = self.shareModel?.spuOnlyPosterImage, spuOlnyPosterImage {
                shareViewHeightArray.append(self.goodCardView.spuOnlyPosterImageHeight)
            } else {
                shareViewHeightArray.append(BookShareView.height)
            }
            self.shareViewArray.append(self.goodCardView)
            if !(self.shareModel?.spuOnlyPosterImage ?? false) {
                shareViewHeightArray.append(BookShareView.height)
                self.shareViewArray.append(self.goodShareView)
            }
            
        case .cardCalendar:
            
//            self.calendarCardView.refreshLayout()
            self.calendarArtView.refreshLayout()
            
            
            shareViewHeightArray.append(calendarCardView.viewHight)
            self.shareViewArray.append(self.calendarCardView)
            
            shareViewHeightArray.append(calendarArtView.viewHight)
            self.shareViewArray.append(self.calendarArtView)
            
//            shareViewHeightArray.append(CherishDateShareView.height)
//            self.shareViewArray.append(self.calendarShareView)
            self.calendarCommentShareView.tableView.reloadData()
            DispatchQueue.main.asyncAfter (deadline: .now() + 0.2) {
                self.shareViewHeightArray.append(self.calendarCommentShareView.contentHeight)
                self.shareViewArray.append(self.calendarCommentShareView)
                DispatchQueue.main.async {
                    self.collectionView.reloadData()
                }
            }
//        case .drawingTopic:
//
//            self.calendarArtView.refreshLayout()
//            
//            
//            shareViewHeightArray.append(QHeightScreen)
//            self.shareViewArray.append(self.drawingTopicWallPaperShareView)
//            
//            shareViewHeightArray.append(QHeightScreen)
//            self.shareViewArray.append(self.drawingTopicBookExcerptShareView)

        default:
            break
            
        }


        guard let keyWindow = UIWindow.key,
              self.shareViewArray.count > 0 else { return }

        
//        if self.shareCardType == .drawingTopic {
//            // 画题分享
//            self.resetdownloadActionView()
//            self.scrollView.snp.remakeConstraints { maker in
//                maker.top.equalToSuperview()
//                maker.leading.trailing.equalToSuperview()
//                maker.bottom.equalTo(self.downloadActionView!.snp.top).offset(-40)
//            }
//            self.collectionView.snp.remakeConstraints { maker in
//                maker.top.equalToSuperview()
//                maker.leading.trailing.equalToSuperview()
//                maker.bottom.equalTo(self.downloadActionView!.snp.top).offset(-40)
//            }
//            
//            return
//        }
        
        self.resetShareActionView()
        self.scrollView.snp.remakeConstraints { maker in
            maker.top.equalToSuperview()
            maker.leading.trailing.equalToSuperview()
            maker.bottom.equalTo(self.shareActionView!.snp.top)
        }
        self.collectionView.snp.remakeConstraints { maker in
            maker.top.equalToSuperview()
            maker.leading.trailing.equalToSuperview()
            maker.bottom.equalTo(self.shareActionView!.snp.top)
        }
        
        
        for (index, view) in self.shareViewArray.enumerated() {
            
            keyWindow.insertSubview(view, at: 0)
            view.snp.remakeConstraints { maker in
                maker.leading.equalToSuperview()
                maker.trailing.equalToSuperview()
                maker.width.equalToSuperview()
                maker.height.equalTo(self.shareViewHeightArray[index])
                maker.top.equalToSuperview()
            }
        
        }
    }
    
    private func close() {
        for view in self.shareViewArray {
            view.removeFromSuperview()
        }
        UIView.animate(withDuration: 0.3, animations: {
            self.shareActionView?.transform.ty = self.actionViewHeight
            self.downloadActionView?.transform.ty = self.actionViewHeight
            self.scrollView.transform.ty = QHeightScreen
            self.collectionView.transform.ty = QHeightScreen
            self.closeButton.transform.ty = QHeightScreen
            self.titleLabel.transform.ty = QHeightScreen
        }, completion: { _ in
            self.removeFromSuperview()
        })
    }
}

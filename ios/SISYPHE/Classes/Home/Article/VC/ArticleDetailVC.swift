//
//  ArticleDetailVC.swift
//  SISYPHE
//  文章详情页
//  Created by liyuanbo on 2019/11/4.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//

import class RxSwift.MainScheduler
import class RxSwift.Observable
import protocol RxSwift.ReactiveCompatible
import typealias RxSwift.RxTimeInterval
import class SiSYPHEBase.DebugLogTool
import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QHeightStatus
import let SiSYPHEBase.QiPhoneX
import let SiSYPHEBase.QNotification
import let SiSYPHEBase.QWidthScreen
import SiSYPHEUrlRoutes

import Kingfisher
import NSObject_Rx
import RxGesture
import UIKit
import WebKit
import SiSYPHEUIKit

let h5ActionToBookDetail = "toDetail"
let h5ActionAddCart = "addCart" // ✅
let h5ActionAddCartWithGroup = "addCartWithGroup" // ✅
let h5ActionallBuy = "buyAll"
let h5ActionToastMessage = "bookToastMessage"
let h5ActionSubjectType = "articleClassify"
let h5ExplodeVideoPlay = "explodeVideoPlay" // 视频点击事件   {type,articleId,activityId,videoCounter} //type 文章1 活动2
let h5ExplodeVideoData = "explodeVideoData" // 视频曝光事件   {type,videoCounter} //type 文章1 活动2
let h5ExplodeDetailsData = "explodeDetailsData" // 视频曝光事件   {type,spuCode,articleId,link} //type 文章1 活动2

class ArticleDetailVC: SBaseViewController {
    deinit {
        QNotification.removeObserver(self)
    }
    
    // 页面来源 - 埋点专用
    var OriginPage_Pvar = ""
    
    // MARK: - override
    
    override func viewWillAppear(_ animated: Bool) {
        super.viewWillAppear(animated)
        SILuanchGetConfiguration.instance.activityShareId = ""
    }
    
    override func viewDidDisappear(_ animated: Bool) {
        super.viewDidDisappear(animated)
    }
    
    override func viewDidLoad() {
        super.viewDidLoad()
        self.isHiddenCustomNavBarView = true
        self.pageViewName = "书单详情页"
        self.viewLayout()
        self.view.clipsToBounds = true
        self.layoutSkeletonableView()
        self.showSkeleton()
    }
    
    override func viewWillDisappear(_ animated: Bool) {
        super.viewWillDisappear(animated)
        QTools.restrictRotation(false)
        self.localVideoPause()
    }
    
    override func viewDidLayoutSubviews() {
        super.viewDidLayoutSubviews()
    }
    
    override func baseLoginSucessDataRefresh() {
        self.refresh()
    }
    
    // MARK: - Properties
    
    var kScrollFlag = false
    var viewModel = ArticleViewModel()
    var lifeModel = LifeViewModel()
    var pageUrl: String?
    var shareModel: ShareModel = .init()
    
    let kBackBtnContentMagin: CGFloat = 48.0
    /// 是否
    var isFold: Bool = false
    var viewModelCount: Int = 1
    var isFullscreen: Bool = false
    
    var articleModel = ArticleModel()
    
    var videoURL: String {
        if articleModel.style == .activity {
            return articleModel.activityVideo
        }
        return ""
    }
    
    lazy var headerView: ArticleVideoView = { // 视频轮播
        let video = ArticleVideoView(frame: CGRect(x: 0, y: 0, width: QWidthScreen, height: 175))
        video.parentVC = self
        return video
    }()
    
    lazy var fakeNavView = UIView().then { view in
        view.addSubview(backBtn)
        view.addSubview(navtitleL)
        view.addSubview(cartButton)
        view.addSubview(shareBtn)
        // 返回按钮
        backBtn.snp.makeConstraints {
            $0.leading.equalTo(15)
            $0.top.equalTo(QHeightStatus + 11)
            $0.width.height.equalTo(24)
        }
        backBtn.si.setEnlargeEdge(top: 15, bottom: 15, left: 15, right: 15)
        
        // 购物车按钮
        cartButton.snp.makeConstraints {
            $0.trailing.equalTo(-16)
            $0.centerY.equalTo(backBtn)
            $0.width.height.equalTo(backBtn)
        }
        cartButton.si.setEnlargeEdge(top: 15, bottom: 15, left: 15, right: 15)
        
        // 分享按钮
        shareBtn.snp.makeConstraints { maker in
            maker.centerY.equalTo(cartButton)
            maker.right.equalTo(cartButton.snp.left).offset(-16)
            maker.width.height.equalTo(backBtn)
        }
        
        // 导航栏文案
        navtitleL.snp.makeConstraints { make in
            make.left.equalTo(backBtn.snp.right).offset(10)
            make.right.equalTo(shareBtn.snp.left).offset(-10)
            make.centerY.equalTo(backBtn)
        }
        
        view.addSubview(self.countLabel)
        self.countLabel.snp.makeConstraints { maker in
            maker.left.equalTo(self.cartButton.snp.right).offset(-10).priority(.high)
            maker.top.equalTo(self.cartButton).offset(-7)
            maker.width.height.equalTo(16)
            maker.trailing.lessThanOrEqualToSuperview().offset(-4)
        }
    }
    
    lazy var tableView: ArticleDetailBaseTablView = {
        let tableView = ArticleDetailBaseTablView(frame: CGRect(x: 0.0, y: 0, width: QWidthScreen, height: QHeightScreen), style: .plain)
        tableView.delegate = self
        tableView.dataSource = self
        tableView.separatorStyle = .none
        tableView.si.tableViewDefault(true)
        tableView.backgroundColor = .black
        tableView.showsVerticalScrollIndicator = false
        tableView.register(cellWithClass: ArticleDetailBookListCell.self)
        tableView.register(cellWithClass: ArticleDetailWebCell.self)
        tableView.register(cellWithClass: ArticleDetailSkeletonWebCell.self)
        // 推荐书单列表
        tableView.register(cellWithClass: ArticleListCell.self)
        
        tableView.bounces = false
        //        tableView.tableHeaderView = headerView
        return tableView
    }()
    
    lazy var contentV: UIView = {
        let view = UIView()
        view.clipsToBounds = false
        view.layer.masksToBounds = false
        return view
    }()
    
    lazy var navtitleL: UILabel = {
        let label = UILabel.label(.xRegular(14), textColor: UIColor.white, text: "")
        label.alpha = 0
        return label
    }()
    
    lazy var titleL = UILabel().then {
        $0.textColor = .white
        $0.numberOfLines = 2
        $0.font = .sBold20
        $0.lineBreakMode = .byTruncatingTail
    }
    
    lazy var titleLSkeleton = UIView().then { view in
        view.frame = CGRect(x: 0, y: 0, width: QWidthScreen - 32, height: 20)
    }
    
    lazy var descLineOneSkeleton = UIView().then { view in
        view.frame = CGRect(x: 0, y: 38, width: 243.fit, height: 18)
    }
    
    lazy var descL: UILabel = {
        let label = UILabel.label(.xRegular(14), textColor: UIColor.white.withAlphaComponent(0.6), text: "")
        label.numberOfLines = 2
        return label
    }()
    
    lazy var backBtn = UIButton().then {
        $0.setImage(EFIconFontSisypheTool.imageBackColor(), for: .normal)
        $0.contentHorizontalAlignment = .left
        $0.contentMode = .center
    }
    
    lazy var cartButton = UIButton().then {
        $0.setImage(ImageFromViewManager.instance.cartLargeWhite, for: .normal)
        $0.contentMode = .center
    }
    
    let countLabel = UILabel().then { label in
        label.font = .xRegular(12)
        label.textColor = .white
        label.cornerRadius = 8
        label.backgroundColor = .xE91331
        label.textAlignment = .center
        label.isHidden = true
    }
    
    lazy var shareBtn = UIButton().then {
        $0.setImage(EFIconFontSisypheTool.imageShareWhiteIcon(), for: .normal)
    }
    
    lazy var topMaskView: UIView = {
        let view = UIView()
        view.backgroundColor = UIColor.adapterColor("#D0D0D0", 1.0)
        return view
    }()
    
    lazy var buyView: ArticleBuyView = {
        let view = ArticleBuyView()
        view.cartReply.skip(1).subscribe(onNext: { [weak self] _ in
            //            if SiSYPHEAuth.isSignIn {
            //                CartCountRefreshManager.instance.fetchShoppingCartSum()
            //            }
        }).disposed(by: rx.disposeBag)
        return view
    }()
    
    lazy var shareViewKit: ImageViewShareKit = {
        let shareViewKit = ImageViewShareKit()
        shareViewKit.shareViewStyle = .bookCardShareChannal
        return shareViewKit
    }()
    
    lazy var h5WebViewCell = ArticleDetailWebCell()
    
    lazy var bookListCell = ArticleDetailBookListCell()
    
    var canScroll: Bool = true
    
    lazy var contentVTop: CGFloat = 59 + QHeightStatus
    /// 滑动的高度
    var scrollOffsetHeight: CGFloat {
        if videoURL.count > 0 {
            return videoHeaderHeight - self.contentV.y
        } else {
            return headerHeight - self.contentV.y
        }
    }
    
    /// 头部高度
    var headerHeight: CGFloat {
        return contentV.frame.maxY + 18
    }
    
    /// 活动视频头部高度
    var videoHeaderHeight: CGFloat {
        QWidthScreen * 9 / 16
    }
    
    override var prefersStatusBarHidden: Bool {
        return false
    }
    
    override var preferredStatusBarStyle: UIStatusBarStyle {
        if videoURL.count > 0 && fakeNavView.backgroundColor == UIColor.white {
            return .default
        }
        
        if self.isDeleted == false {
            return .lightContent
        } else {
            return .default
        }
    }
    
    var isDeleted: Bool = false {
        didSet {
            if isDeleted == true {
                let deleteView = ArticleDetailDeleteView()
                self.view.addSubview(deleteView)
                deleteView.snp.remakeConstraints { maker in
                    maker.top.equalTo(self.backBtn.snp.bottom)
                    maker.left.right.bottom.equalToSuperview()
                }
            }
        }
    }
    
    var articleId: String? {
        didSet {
            if let articleId = articleId {
                // 增加点击书单详情pv
                let detailViewModel = LifeViewModel()
                detailViewModel.uploadBookHeadAdd(bookId: articleId, type: "2")
            }
        }
    }
    
    var model: ArticleListModel? {
        didSet {
            if self.articleId == nil {
                self.articleId = model?.articleId
            }
        }
    }
}

// MARK: - UITableViewDataSource

extension ArticleDetailVC {
    func tableView(_ tableView: UITableView, estimatedHeightForRowAt indexPath: IndexPath) -> CGFloat {
        if indexPath.section == 0 {
            return 52
        } else {
            return 700
        }
    }
    
    func numberOfSections(in tableView: UITableView) -> Int {
        return 2
    }
    
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        if section == 0 {
            return viewModelCount
        } else {
            return 1
        }
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        if indexPath.section == 0 {
            let cell = tableView.dequeueReusableCell(withClass: ArticleDetailBookListCell.self)
            bookListCell = cell
            cell.modelList = viewModel.bookList.value
            cell.buyBlock = { [weak self] in
                guard let self = self else { return }
                self.buyView.show()
                self.buyView.list = self.viewModel.bookList.value
                //                if QLink.hasJumpLogin() {
                //                    self.buyView.show()
                //                    self.buyView.list = self.viewModel.bookList.value
                //                }
            }
            return cell
        } else {
            let cell = tableView.dequeueReusableCell(withClass: ArticleDetailWebCell.self)
            h5WebViewCell = cell
            
            h5WebViewCell.viewModel = viewModel
            h5WebViewCell.lifeModel = lifeModel
            
            h5WebViewCell.pageUrl = pageUrl ?? ""
            
            h5WebViewCell.refreshBlock = { [weak self] in
                guard let self = self else { return }
                self.refresh()
            }
            
            h5WebViewCell.didFinishLoadWeb = { [weak self] in
                guard let self = self else { return }
                DispatchQueue.main.asyncAfter(deadline: .now() + 0.35) {
                    self.hidenSkeleton()
                }
                /// 播放视频
                if self.videoURL.count > 0 {
                    DispatchQueue.main.async {
                        /// 预设值不顶用
                        self.headerView.videoContentView.playerCustomView.voiceButton.isSelected = true
                        self.headerView.videoContentView.playBtnClick()
                    }
                }
            }
            
            h5WebViewCell.h5BuyBlock = { [weak self] in
                guard let self = self else { return }
                self.buyView.show()
                self.buyView.list = self.viewModel.bookList.value
            }
            
            h5WebViewCell.leveTopActionBlock = { [weak self] in
                guard let self = self else { return }
                self.canScroll = true
                self.h5WebViewCell.cellCanScroll = false
            }
            
            return cell
        }
    }
    
    func tableView(_ tableView: UITableView, heightForRowAt indexPath: IndexPath) -> CGFloat {
        if indexPath.section == 0 {
            return isFold ? 172 : 52
        } else {
            var offset: CGFloat = 0.0
            if viewModelCount != 0 {
                offset = isFold ? 172 : 52
            }
            let height = self.tableView.height - offset - headerView.height
            return height > 0 ? height : 550
        }
    }
    
    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        if indexPath.section == 0 {
            foldRreshAll()
        }
    }
    
    func foldRreshAll(_ all: Bool = true) {
        if !all, !isFold {
            return
        }
        if viewModel.bookList.value.count == 0 {
            return
        }
        isFold = !isFold
        tableView.beginUpdates()
        bookListCell.isFold = isFold
        tableView.endUpdates()
    }
}

/// 骨架屏代理
extension ArticleDetailVC: SkeletonTableViewDelegate, SkeletonTableViewDataSource {
    func numSections(in collectionSkeletonView: UITableView) -> Int {
        return 2
    }
    
    func collectionSkeletonView(_ skeletonView: UITableView, numberOfRowsInSection section: Int) -> Int {
        if section == 0 {
            return 1
        } else {
            return 1
        }
    }
    
    func collectionSkeletonView(_ skeletonView: UITableView, cellIdentifierForRowAt indexPath: IndexPath) -> ReusableCellIdentifier {
        if indexPath.section == 0 {
            return String(describing: ArticleDetailBookListCell.self)
        } else {
            return String(describing: ArticleDetailSkeletonWebCell.self)
        }
    }
    
    func collectionSkeletonView(_ skeletonView: UITableView, skeletonCellForRowAt indexPath: IndexPath) -> UITableViewCell? {
        if indexPath.section == 0 {
            return skeletonView.dequeueReusableCell(withClass: ArticleDetailBookListCell.self)
        } else {
            return skeletonView.dequeueReusableCell(withClass: ArticleDetailSkeletonWebCell.self)
        }
    }
}

extension ArticleDetailVC {
    /// 骨架图布局
    func layoutSkeletonableView() {
        /// 标题等内容布局
        contentV.addSubviews([titleLSkeleton, descLineOneSkeleton])
        titleLSkeleton.isSkeletonable = true
        descLineOneSkeleton.isSkeletonable = true
        
        titleL.isHidden = true
        descL.isHidden = true
        
        // 头部视图
        contentV.isSkeletonable = true
        
        tableView.isSkeletonable = true
    }
    
    /// 显示骨架图
    func showSkeleton() {
        shareBtn.isEnabled = false
        cartButton.isEnabled = false
        view.isSkeletonable = true
        view.showSkeleton(usingColor: UIColor.adapterColor("#F2F2F2"), transition: .none)
        contentV.showSkeleton(usingColor: UIColor.adapterColor("#F2F2F2"), transition: .none)
    }
    
    /// 隐藏骨架图
    func hidenSkeleton() {
        cartButton.isEnabled = true
        view.hideSkeleton()
        contentV.hideSkeleton()
        topMaskView.backgroundColor = UIColor.adapterColor("#000000", 0.66)
        titleL.isHidden = false
        descL.isHidden = false
    }
    
    func playedToTheEnd() {
        headerView.videoContentView.playerCustomView.fullscreenButton.sendActions(for: .touchUpInside)
    }
    
    func localVideoPause() {
        headerView.videoContentView.playerView.pause()
        headerView.videoContentView.playerCustomView.hideLoader()
    }
    
    func configTableView(url: String?) {
        view.layoutIfNeeded()
        loadingUrlBgImage(url: url ?? "")
        
        var contentOffsetY: CGFloat
        if videoURL.count > 0 {
            /// 兼容iphone处理.,调整内容距离状态栏距离
            contentOffsetY = scrollOffsetHeight + QHeightStatus
            navtitleL.textColor = UIColor.clear
            tableView.backgroundColor = .black
            
            headerView.height = videoHeaderHeight
            tableView.tableHeaderView = UIView(frame: CGRect(x: 0, y: 0, width: QWidthScreen, height: videoHeaderHeight))
            // 1.16.2 活动视频
            view.addSubview(headerView)
            view.insertSubview(headerView, belowSubview: fakeNavView)
            headerView.snp.remakeConstraints { make in
                make.left.right.equalToSuperview()
                make.top.equalToSuperview().offset(QHeightStatus)
                make.height.equalTo(videoHeaderHeight)
            }
            
        } else {
            contentOffsetY = scrollOffsetHeight
            navtitleL.textColor = UIColor.white
            tableView.backgroundColor = .white
            
            headerView.height = headerHeight
            tableView.tableHeaderView = headerView
        }
        /// 必须同时设置,不然contentOffset.y的值不准备
        tableView.contentInset = UIEdgeInsets(top: contentOffsetY, left: 0, bottom: 0, right: 0)
        tableView.contentOffset.y = -contentOffsetY
        
        tableView.snp.updateConstraints { maker in
            maker.top.equalTo(-scrollOffsetHeight)
        }
    }
    
    func viewLayout() {
        refresh()
        addSubviews()
        makeConstraints()
        bind()
        self.setCount(CartCountRefreshManager.instance.cartCountVariable.value)
    }
    
    func loadingUrlBgImage(url: String) {
        var style: ArticleStyle
        if let model = model {
            style = model.style
        } else {
            style = articleModel.style
        }
        headerView.adaptData([url], videoURL, type: style)
    }
    
    // MARK: loginSucess.name
    
    @objc func refresh() {
        if let articleId = articleId {
            // 无网络点击加载切换
            h5WebViewCell.webView.isHidden = false
            h5WebViewCell.coverView.isScrollEnabled = true
            tableView.isScrollEnabled = true
            
            // 登录刷新后获取详情
            viewModel.getBookDetail(articleId: articleId)
        }
    }
    
    // MARK: - addSubviews
    
    func addSubviews() {
        view.backgroundColor = .white
        headerView.addSubview(topMaskView)
        headerView.addSubview(contentV)
        
        contentV.addSubview(titleL)
        contentV.addSubview(descL)
        
        view.addSubview(tableView)
        view.addSubview(fakeNavView)
    }
    
    // MARK: - private method
    
    @objc func loadUrl(url: String?) {
        guard url != nil else {
            return
        }
        pageUrl = url
        h5WebViewCell.pageUrl = url!
    }
    
    // MARK: - makeConstraints
    
    func makeConstraints() {
        // 遮罩
        topMaskView.snp.makeConstraints {
            $0.top.left.right.bottom.equalTo(headerView)
        }
        
        fakeNavView.snp.makeConstraints { make in
            make.left.top.equalToSuperview()
            make.width.equalTo(QWidthScreen)
            make.height.equalTo(contentVTop)
        }
        
        // 包裹内容
        contentV.snp.makeConstraints {
            $0.leading.equalTo(16)
            $0.trailing.equalTo(-16)
            $0.top.equalTo(contentVTop)
        }
        
        titleL.snp.makeConstraints {
            $0.top.leading.equalToSuperview()
            $0.right.equalToSuperview().offset(-10)
        }
        descL.snp.makeConstraints {
            $0.top.equalTo(titleL.snp.bottom).offset(10)
            $0.leading.bottom.equalToSuperview()
            $0.right.equalToSuperview().offset(-10)
        }
        
        tableView.snp.makeConstraints {
            $0.leading.trailing.bottom.equalToSuperview()
            $0.top.equalTo(-scrollOffsetHeight)
        }
        
        if model == nil || model?.articleId == nil {
            configTableView(url: "")
            return
        }
        
        if model?.style != .activity || NetwrokMonitor.shared.status.value != .reachable {
            titleL.text = model?.title ?? ""
            descL.text = model?.description
        }
        
        if model?.style == .activity {
            configTableView(url: "")
        } else {
            configTableView(url: model?.showImgDTO.showDetailImg?.first)
        }
    }
    
    func bind() {
        // 文创商品SKU
        lifeModel.lifeSpuMainRelay.asObservable().bind { lifeModel in
            guard lifeModel.appShowName != nil else { return }
            if lifeModel.spuStatus == 1 || lifeModel.spuStatus == 3 {
                SIToast.makeToast("商品已下架", .failure)
                return
            }
            let snapshotModel = SKUInfoModel()
            snapshotModel.spuName = lifeModel.appShowName ?? ""
            snapshotModel.imgUrl = lifeModel.appImgUrl ?? ""
            snapshotModel.salePrice = "\(lifeModel.salePrice)"
            snapshotModel.authorName = lifeModel.authorDisplayText
            snapshotModel.pressName = lifeModel.pressDisplayText
            snapshotModel.spuType = lifeModel.spuType
            SKUSheet.show(spuCode: lifeModel.spuCode,
                          usageChannel: .CART,
                          snapshotModel: snapshotModel)
            //            SKUComponent.show(from: nil, lifeModel: lifeModel, actionStyle: .cart)
        }.disposed(by: rx.disposeBag)
        
        viewModel.detailRelay.asDriver().drive(onNext: { [weak self] articleDetailModel in
            guard let self = self, articleDetailModel.articleModel.title != nil else { return }
            self.articleModel = articleDetailModel.articleModel
            
            /// 埋点
            Tracker.track(
                event: QBuryPoint.ArticlePageView,
                properties: [
                    "ArticleType": self.articleModel.style.rawValue,
                    "ArticleCode": self.articleModel.articleId,
                    "ArticleName": self.articleModel.title ?? ""
                ]
            )
            
            if self.articleModel.status != 4 {
                for subView in self.view.subviews {
                    if subView != self.backBtn {
                        subView.isHidden = true
                    } else {
                        self.backBtn.setImage(EFIconFontSisypheTool.imageBackColor(.black), for: .normal)
                    }
                }
                self.isHiddenCustomNavBarView = false
                self.isDeleted = true
                self.setNeedsStatusBarAppearanceUpdate()
                self.hidenSkeleton()
                return
            }
            /// 请求底部数据
            
            if self.videoURL.count > 0 {
                self.view.insertSubview(self.tableView, at: 0)
                self.topMaskView.isHidden = true
                self.contentV.isHidden = true
            }
            
            let list = self.articleModel.goodsDTOS.map { $0.spuCode }
            if list.count > 0 {
                self.viewModel.getBookList(ids: list)
            } else {
                self.viewModel.bookList.accept([])
            }
            
            self.titleL.text = self.articleModel.title
            self.navtitleL.text = self.articleModel.title
            self.descL.text = self.articleModel.description
            
            if self.articleModel.style == .activity, self.articleModel.activityVideo.count > 0 {
                self.configTableView(url: self.articleModel.activityVideoCoverImg)
            } else {
                self.configTableView(url: self.articleModel.showImgDTO.showDetailImg?.first)
            }
            
            self.shareModel = articleDetailModel.shareModel()
            
            var imageURL: String?
            imageURL = self.articleModel.showImgDTO.showShareImg?.first
            if imageURL?.count ?? 0 <= 0 {
                imageURL = self.articleModel.showImgDTO.showDetailImg?.first
            }
            if let url = URL(string: imageURL) {
                KingfisherManager.shared.retrieveImage(with: url) { result in
                    switch result {
                    case .success(let imageResult):
                        self.shareModel.thumbImage = imageResult.image.compressed(quality: 0.02)
                    default:
                        break
                    }
                }
            }
            self.shareBtn.isEnabled = true
            //
            if !self.viewModel.webViewLoaded {
                self.loadUrl(url: articleDetailModel.pageUrl)
            }
            
            self.scrollViewDidScroll(self.tableView)
        }).disposed(by: rx.disposeBag)
        viewModel.bookList.asDriver()
            .skip(1)
            .drive(onNext: { [weak self] list in
                self?.viewModelCount = list.count > 0 ? 1 : 0
                self?.tableView.reloadData()
            }).disposed(by: rx.disposeBag)
        
        backBtn.rx.tapGesture().when(.recognized).subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            
            if self.isFullscreen {
                self.headerView.videoContentView.playerCustomView.fullscreenButton.sendActions(for: .touchUpInside)
            } else {
                self.leftAction()
                /// 之前添加，因扫码跳转进入时 返回效果受影响，故移除
                //                self.dismiss(animated: true, completion: nil)
            }
        }).disposed(by: rx.disposeBag)
        
        cartButton.rx.tapGesture().when(.recognized).subscribe(onNext: { _ in
            if !SiSYPHEAuth.isSignIn {
                QLink.linkLogin()
                return
            }
            QLink.link(CartVC())
        }).disposed(by: rx.disposeBag)
        
        shareBtn.rx.tap.throttle(RxTimeInterval.seconds(1), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            self.share()
        }).disposed(by: rx.disposeBag)
        
        viewModel.resultObject.subscribe(onNext: { [weak self] action in
            guard let self = self else { return }
            switch action {
                //            case .refresh(let data):
                //                if let count = data as? Int {
                ////                    self.setCount(count)
                //                }
            case .failed:
                self.shareBtn.isEnabled = false
                self.viewModelCount = 0
                self.tableView.reloadData()
                self.hidenSkeleton()
            default:
                break
            }
        }).disposed(by: rx.disposeBag)
        
        CartCountRefreshManager.instance.cartCountVariable.subscribe(onNext: { [weak self] count in
            guard let self = self else { return }
            self.setCount(count)
        }).disposed(by: rx.disposeBag)
        
        viewModel.toastObject.subscribe(onNext: { msg in
            QToast(message: msg)
        }).disposed(by: rx.disposeBag)
    }
    
    func share() {
        ImageShareActionView.initWithStyle(viewStyle: .bookLinksShareChannal, show: true, actionEventBlock: { [weak self] eventType, _ in
            if eventType == .makerPosterType {
                self?.shareViewKit.shareModel = self?.shareModel
                self?.shareViewKit.showCardType(cardType: (self?.shareModel.blockbuster ?? false) ? .blockbuster : .article)
                
                self?.shareViewKit.shareSuccessBlock = { eventType, _, flag in
                    if flag, eventType != .savePhotos {
                        SIToast.makeToast("分享成功")
                    }
                }
            }
        }, shareModel: shareModel, shareSuccessBlock: { eventType, _, flag in
            if flag, eventType != .savePhotos {
                SIToast.makeToast("分享成功")
            }
        })
    }
    
    private func setCount(_ count: Int) {
        if count > 0 {
            countLabel.isHidden = false
            let originalString = countLabel.text ?? ""
            let countString = count > 99 ? "99+" : count.string
            countLabel.text = countString
            let labelWidth = countString.si.widthForComment(font: .xRegular(12))
            countLabel.snp.updateConstraints { maker in
                maker.width.equalTo(max(16, labelWidth + 8))
            }
            if countString != originalString, !originalString.isEmpty {
                UIView.animate(withDuration: 0.15) {
                    self.countLabel.transform = CGAffineTransform(scaleX: 0.7, y: 0.7)
                } completion: { _ in
                    self.countLabel.transform = .identity
                }
            }
        } else {
            countLabel.isHidden = true
        }
    }
}

extension ArticleDetailVC: UIScrollViewDelegate, BMPlayerDelegate {
    func scrollViewDidScroll(_ scrollView: UIScrollView) {
        // 监听距离与 tableview 和 webView的关系
        if scrollView.contentOffset.y >= 0 {
            if canScroll {
                canScroll = false
                h5WebViewCell.cellCanScroll = true
            }
            tableView.contentOffset = CGPoint(x: 0, y: 0)
        } else {
            if !canScroll {
                tableView.contentOffset = CGPoint(x: 0, y: 0)
            }
        }
        
        /// 当在伸展状态下,上滑到一定距离后收展
        let offsetY = scrollView.contentOffset.y
        
        if offsetY >= 0 && !kScrollFlag {
            kScrollFlag = true
            
            foldRreshAll(isFold)
            
        } else if offsetY < -1 && kScrollFlag {
            kScrollFlag = false
        }
        debugPrint(headerView.y, offsetY)
        /// 文本透明度变化
        if offsetY >= 0 {
            contentV.alpha = 0
            if videoURL.count == 0 {
                navtitleL.alpha = 1
            }
            /// 1.16.2 视频位置固定顶部，取消这些操作
            /*
             if videoURL.count > 0 {
             fakeNavView.backgroundColor = UIColor.white
             backBtn.setImage(EFIconFontSisypheTool.imageIconFont(.iconArrowLeft, 24, .black, nil), for: .normal)
             shareBtn.setImage(EFIconFontSisypheTool.imageIconFont(.iconShare, 24, .black, nil), for: .normal)
             cartButton.setImage(EFIconFontSisypheTool.imageIconFont(.iconCart, 24, .black, nil), for: .normal)
             self.setNeedsStatusBarAppearanceUpdate()
             }
             
             localVideoPause()
             */
            return
        }
        
        let alphaMemory = (-offsetY / kBackBtnContentMagin) >= 1.0 ? 1.0 : (-offsetY / kBackBtnContentMagin)
        
        contentV.alpha = alphaMemory
        if videoURL.count == 0 {
            navtitleL.alpha = 1 - alphaMemory
        }
        /// 1.16.2 视频位置固定顶部，取消这些操作
        /*
         if videoURL.count > 0 {
         let bgAlphacolor = UIColor(white: 1, alpha: navtitleL.alpha)
         let contentAlphacolor = UIColor(white: contentV.alpha, alpha: 1)
         
         backBtn.setImage(EFIconFontSisypheTool.imageIconFont(.iconArrowLeft, 24, contentAlphacolor, nil), for: .normal)
         shareBtn.setImage(EFIconFontSisypheTool.imageIconFont(.iconShare, 24, contentAlphacolor, nil), for: .normal)
         cartButton.setImage(EFIconFontSisypheTool.imageIconFont(.iconCart, 24, contentAlphacolor, nil), for: .normal)
         fakeNavView.backgroundColor = bgAlphacolor
         
         self.setNeedsStatusBarAppearanceUpdate()
         }
         */
    }
    
    func bmPlayer(player: BMPlayer, playerOrientChanged isFullscreen: Bool) {
        self.isFullscreen = isFullscreen
        if isFullscreen {
            tableView.snp.remakeConstraints { make in
                make.bottom.left.right.top.equalToSuperview()
                make.top.equalTo(-(scrollOffsetHeight + QHeightStatus))
            }
            
            shareBtn.isHidden = true
            cartButton.isHidden = true
            
            headerView.frame = CGRect(x: 0, y: 0, width: view.width, height: QWidthScreen)
            //            tableView.tableHeaderView = headerView
            tableView.isScrollEnabled = false // 禁止表格滚动
            headerView.snp.updateConstraints { make in
                make.top.equalToSuperview()
                make.height.equalTo(QWidthScreen)
            }
        } else {
            shareBtn.isHidden = false
            cartButton.isHidden = false
            headerView.frame = CGRect(x: 0, y: 0, width: view.width, height: videoHeaderHeight)
            
            //            self.tableView.tableHeaderView = headerView
            tableView.isScrollEnabled = true
            headerView.snp.updateConstraints { make in
                make.top.equalToSuperview().offset(QHeightStatus)
                make.height.equalTo(videoHeaderHeight)
            }
            tableView.snp.remakeConstraints {
                $0.leading.trailing.bottom.equalToSuperview()
                $0.top.equalTo(-scrollOffsetHeight)
            }
        }
    }
    
    // Call back when playing state changed, use to detect is playing or not
    func bmPlayer(player: BMPlayer, playerIsPlaying playing: Bool) {
        DebugLogTool.sprint("| BMPlayerDelegate | playerIsPlaying | playing - \(playing)")
    }
    
    // Call back when playing state changed, use to detect specefic state like buffering, bufferfinished
    func bmPlayer(player: BMPlayer, playerStateDidChange state: BMPlayerState) {
        //         DebugLogTool.sprint("| BMPlayerDelegate | playerStateDidChange | state - \(state)")
        if state == .error {
            headerView.videoContentView.playerCustomView.hideLoader()
            headerView.videoContentView.playerCustomView.bottomWrapperView.alpha = 0.0
            headerView.videoContentView.playerCustomView.errorPlayBtn.isHidden = false
            headerView.videoContentView.playerCustomView.errorLbl.isHidden = false
            headerView.videoContentView.playerCustomView.playButton.isHidden = true
            headerView.videoContentView.playerCustomView.customPlayBtn.isHidden = true
        }
    }
    
    // Call back when play time change
    func bmPlayer(player: BMPlayer, playTimeDidChange currentTime: TimeInterval, totalTime: TimeInterval) {}
    
    // Call back when the video loaded duration changed
    func bmPlayer(player: BMPlayer, loadedTimeDidChange loadedDuration: TimeInterval, totalDuration: TimeInterval) {}
}

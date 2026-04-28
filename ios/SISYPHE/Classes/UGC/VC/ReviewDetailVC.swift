//
//  ReviewDetailVC.swift
//  SISYPHE
//
//  Created by Somer.King on 2022/12/3.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//  书摘/书评 详情页

import class RxSwift.MainScheduler
import typealias RxSwift.RxTimeInterval
import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QHeightStatus
import let SiSYPHEBase.QHeightBottom
import var SiSYPHEBase.NavBarHeight
import class SiSYPHEBase.BaseCell
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QNotification
import let SiSYPHEBase.QWidthScreen

import UIKit
import SiSYPHEUIKit


class ReviewDetailVC: SBaseViewController {
    var refTuple: (String, Int)? {
        didSet {
            if let model = refTuple {
                if model.1 == CommentRefType.bookDigest.rawValue {
                    customTitle = "书摘"
                } else if model.1 == CommentRefType.bookComment.rawValue {
                    customTitle = "书评"
                } else if model.1 == CommentRefType.readMonth.rawValue {
                    customTitle = "阅读瞬间"
                    bottomCommentView.readMonth = true
                } else if model.1 == CommentRefType.bookList.rawValue {
                    customTitle = "阅读动态"
                    bottomCommentView.readMonth = true
                }
                ugcViewModel.refType = CommentRefType(rawValue: model.1) ?? .article
                refresh(showHud: true)
            }
        }
    }
    /// 是否锚点到评论
    var isAutoScrollToCommentModule = false
    
    var ugcViewModel = UGCDetailViewModel()
    let viewModel = CommentListViewModel() // 评论
    lazy var actionViewModel = MyExcerptViewModel()// 举报删除
    
    lazy var userInfoView = UGCUserInfoHeaderView().then { infoView in
        infoView.isNavView = true
        infoView.frame = CGRect(x: 42, y:QHeightStatus + 2.fit, width: QWidthScreen-42-56, height: 40)
        infoView.alpha = 0
    }
    
    var topHeaderCell: UGCDetailTopCell?
    
    /// 当前评论排序
    var sortType: CommentListNetType = .normal
    private var refType: CommentRefType = .article
    var isViewWillDisappear: Bool = false
    let kCommentTopTag = 101
    let kListFooterMoreH: CGFloat = 40.0
    
    var mainInfo = ReviewExcerptListModel()
    var commentList = [CommentListModel]()
    var shareKit: ImageViewShareKit?
    
    /// 是否展示数据-反向
    var showContent: Bool = false
    
    /// 埋点使用
    var firstSourcePage_Evar = ""
    
    lazy var coverView: UIView = {
        let view = UIView()
        view.alpha = 0
        view.backgroundColor = UIColor.xBlack(0.55)
        view.rx.anyGesture(.tap(), .swipe(direction: .down), .swipe(direction: .up)).when(.recognized).subscribe(onNext: { [weak self] _ in
            self?.commentView.endEditing(true)
            view.alpha = 0
        }).disposed(by: rx.disposeBag)
        return view
    }()
    
    lazy var commentView = QGlobalCommentView().then { view in
        view.isUGCComment = true
        view.textCommentSubject.subscribe(onNext: { [weak self] event in
            guard let self = self else { return }
            if let refTuple = self.refTuple {
                self.viewModel.addComment(event.0, event.1, refTuple.0, refTuple.1)
            }
        }).disposed(by: rx.disposeBag)
    }
    
    lazy var bottomCommentView = UGCBottomToolView().then { view in
        view.shareClickAction = {[weak self] in
            guard let self = self else { return }
            self.showReadAcitvitySharePopView()
            //            //底部分享-阅读月活动
            //            let shareViewKit = ImageViewShareKit().then { kit in
            //                kit.shareViewStyle = .readActivityCardShareChannal
            //            }
            //            self.shareKit = shareViewKit
            //            self.shareKit?.shareModel = self.mainInfo.getReadAcitvityShareModel()
            //            self.shareKit?.showCardType(cardType: self.mainInfo.reviewType == .readDynamic ? .readActivitySingle : .readActivityMuti)
        }
        view.clickTextAction = {[weak self] in
            guard let self = self else { return }
            if self.mainInfo.examineState == .success {
                self.commentView.commentTextView.becomeFirstResponder()
            }else{
                QToast(message: "内容审核中，暂不支持评论")
            }
        }
        view.commentPointAction = {[weak self] in
            guard let self = self else { return }
            if let cell = self.topHeaderCell {
                cell.layoutIfNeeded()
                cell.setNeedsLayout()
                let frame = cell.titleLbl.convert(cell.titleLbl.bounds, to: self.view)
                if frame.minY >= QHeightScreen - (self.commentView.kCommentViewHeight+40) {
                    self.scrollToComment()
                }else{
                    if self.mainInfo.examineState == .success {
                        self.commentView.commentTextView.becomeFirstResponder()
                    }else{
                        QToast(message: "内容审核中，暂不支持评论")
                    }
                }
            }
        }
    }
    
    lazy var topBackShadowView = UIView().then { backImageView in
        backImageView.frame = CGRect(x: 0, y: 0, width: QWidthScreen, height: NavBarHeight+13)
        backImageView.isUserInteractionEnabled = false
        backImageView.backgroundColor = .white
        backImageView.si.addShadowRoundCorner(ofColor: .adapterColor("#7A7A7A", 0.1), radius: 4.fit, corner: 0, offset: CGSize(width: 0, height: 3.fit), opacity: 1.0)
        backImageView.alpha = 0
    }
    
    lazy var customTableView: UITableView = {
        let view = UITableView(frame: .zero, style: .plain)
        view.si.tableViewDefault()
        view.separatorStyle = .none
        view.tableFooterView = UIView(frame: CGRect(x: 0, y: 0, width: QWidthScreen, height: QHeightBottom))
        view.delegate = self
        view.dataSource = self
        view.backgroundColor = .xFAFAFA
        view.accessibilityValue = kUGCDetailValue
        return view
    }()
    
    override func viewDidLoad() {
        super.viewDidLoad()
        customRightIcon = UIImage.init(named: "ugc_detail_nav_more")
        viewLayout()
        bindViewModel()
        ShareData.instance.commentListPopCount = 1
        
    }
    
    override func rightAction() {
        view.endEditing(true)
        showMoreView(commentModel: mainInfo)
    }
    
    override func viewWillAppear(_ animated: Bool) {
        super.viewWillAppear(animated)
        isViewWillDisappear = false
    }
    
    override func baseLoginSucessDataRefresh() {
        refresh()
    }
    
    override func viewWillDisappear(_ animated: Bool) {
        super.viewWillDisappear(animated)
        isViewWillDisappear = true
        customTableView.mj_header?.endRefreshing()
        if navigationController?.viewControllers.count ?? 0 > 0 {
            for viewController in navigationController!.viewControllers where
            object_getClass(viewController) == ReadCalendarVC.self {
                if let readCalendarVC = viewController as? ReadCalendarVC {
                    readCalendarVC.commentTotal = self.viewModel.totalVariable.value
                    return
                }
            }
        }
    }
    
    override func leftAction() {
        if let viewControllers = navigationController?.viewControllers {
            for subViewController in viewControllers where object_getClass(subViewController) == ArticleDetailVC.self ||
            object_getClass(subViewController) == ReadCalendarVC.self {
                if ShareData.instance.commentListPopCount > 0 {
                    ShareData.instance.commentListPopCount = 0
                    super.leftAction()
                } else {
                    ShareData.instance.commentListPopCount = 1
                    self.navigationController?.popToViewController(subViewController, animated: true)
                }
                return
            }
        }
        ShareData.instance.commentListPopCount = 1
        super.leftAction()
    }
    
    // MARK: - Priviate
    @objc func refresh(showHud:Bool = false) {
        if let model = refTuple {
            refType = CommentRefType(rawValue: model.1) ?? .article
            viewModel.getCommentList(model.0, model.1, sortType, false)
            viewModel.getCommentTotalCount(refId: model.0, refType: model.1)
            ugcViewModel.fetchPublicReviewInfo(reviewId: model.0, showHud: showHud)
            //获取更多推荐
            ugcViewModel.getMoreRecommendReviewInfo(reviewId: model.0)
            setNeedsStatusBarAppearanceUpdate()
        }
    }
    
    func jugeScrollToComment(requstBackCount: Int) {
        if requstBackCount != 2 || !isAutoScrollToCommentModule{
            return
        }
        DispatchQueue.main.asyncAfter(deadline: DispatchTime.now() + 0.1) { [weak self] in
            guard let self = self else { return }
            self.scrollToComment()
        }
    }
    
    func scrollToComment() {
        UIView.animate(withDuration: 0.25) {
            self.customTableView.scrollToRow(at: IndexPath.init(row: 1, section: 0), at: .top, animated: false)
            var offsetY = self.customTableView.contentOffset.y-40
            if offsetY <= 0 {
                offsetY = 0
            }
            self.customTableView.setContentOffset(CGPoint(x: 0, y: offsetY), animated: false)
        }
    }
    
    func bindViewModel() {
        customTableView.register(cellWithClass: UGCDetailTopCell.self)
        customTableView.register(cellWithClass: CommentListCell.self)
        customTableView.register(cellWithClass: CommentSubListCell.self)
        customTableView.register(cellWithClass: CommetNoDataCell.self)
        
        var requstBackCount = 0
        ugcViewModel.mainInfoVariable.asDriver().skip(1).drive(onNext: { [weak self] model in
            guard let self = self else { return }
            self.mainInfo = model
            self.userInfoView.userInfo = model.reviewUser
            if model.reviewType == .readList {
                //阅读月书单
                self.userInfoView.desLabel.text = "发布了阅读动态"
            } else if model.reviewType == .readDynamic {
                //阅读月动态
                self.userInfoView.desLabel.text = "发布了阅读瞬间"
            }
            self.bottomCommentView.configData(model: model)
            requstBackCount = requstBackCount + 1
            self.jugeScrollToComment(requstBackCount: requstBackCount)
            
            // 第一次发布阅读书单/阅读状态活动，拉取详情获取到了勋章，需要展示
            if let shareModel = self.mainInfo.userBadge, (self.refType == .readMonth || self.refType == .bookList) {
                AwardShareAlertView(type: .shareSuccessGet, model: shareModel).show() { [weak self] in //分享回调
                    self?.share(model: shareModel.getShareModel())
                }
            }
            
            if self.refType == .readMonth {
                //阅读-动态
                self.showContent = model.readTrendsInfo.reviewId.isEmpty
            } else if self.refType == .bookList {
                //阅读-书单
                self.showContent = model.readBookInfo.reviewId.isEmpty
            } else {
                self.showContent = model.currentDataInfo.reviewId.isEmpty
            }
            if self.showContent {
                self.customNavBarView.rightButton.isEnabled = false
                self.bottomCommentView.isHidden = true
                self.commentView.isHidden = true
                if model.responseType == .deleteUGC {
                    //                    self.customTableView.emptyMessage = "该动态已被删除"
                    self.customTableView.si.reloadDataWithStyle(.empty, "该动态已被删除")
                } else if model.responseType == .shieldUGC {
                    //                    self.customTableView.emptyMessage = "该动态已被屏蔽"
                    self.customTableView.si.reloadDataWithStyle(.empty, "该动态已被屏蔽")
                }
            }else{
                self.customNavBarView.rightButton.isEnabled = true
                self.bottomCommentView.isHidden = false
                self.commentView.isHidden = false
                self.customTableView.si.reloadDataWithStyle()
            }
            
            //判断审核状态 (阅读月活动)
            if model.examineState == .success && (model.reviewType == .readList || model.reviewType == .readDynamic) {
                self.bottomCommentView.shareButton.isHidden = false
            }
            
        }).disposed(by: rx.disposeBag)
        
        //更多推荐的数据
        ugcViewModel.recommendMoreInfo.asDriver().skip(1).drive(onNext: { [weak self] model in
            guard let self = self else { return }
            if let topHeaderCell = self.topHeaderCell {
                topHeaderCell.moreRecomView.configData(model: model)
            }
        }).disposed(by: rx.disposeBag)
        
        viewModel.commentListVariable.asDriver().skip(1).drive(onNext: { [weak self] _ in
            guard let self = self else { return }
            self.commentList = self.viewModel.commentList
            self.customTableView.reloadData()
            DispatchQueue.main.asyncAfter(deadline: DispatchTime.now() + 0.2) {
                self.commentView.clear()
            }
            requstBackCount = requstBackCount + 1
            self.jugeScrollToComment(requstBackCount: requstBackCount)
        }).disposed(by: rx.disposeBag)
        
        viewModel.totalVariable.asDriver().skip(1).drive(onNext: { [weak self] count in
            guard let self = self else { return }
            if let topHeaderCell = self.topHeaderCell {
                topHeaderCell.setCommentCount(count: self.viewModel.totalVariable.value)
            }
        }).disposed(by: rx.disposeBag)
        // 上拉刷新
        customTableView.si.addPullToRefresh { [weak self] in
            guard let self = self else { return }
            if self.refTuple != nil {
                self.refresh()
            } else {
                self.viewModel.resultObject.onNext(.lost)
            }
        }
        // 下拉刷新
        customTableView.si.addInfiniteScrolling { [weak self] in
            guard let self = self else { return }
            if let refTuple = self.refTuple {
                self.viewModel.getCommentList(refTuple.0, refTuple.1, self.sortType, true)
            } else {
                self.viewModel.resultObject.onNext(.lost)
            }
        }
        
        viewModel.resultObject.subscribe(onNext: { [weak self] action in
            guard let self = self else { return }
            self.customTableView.mj_header?.endRefreshing()
            switch action {
            case let .toast(message):
                QToast(message: message)
            case let .refresh(result):
                if let more = result as? Bool {
                    self.customTableView.mj_footer?.isHidden = more
                    self.customTableView.si.closeLoading(more)
                }
            case let .next(result):
                if let model = result as? CommentActionModel {
                    switch model.type {
                    case .add:
                        DispatchQueue.main.asyncAfter(deadline: DispatchTime.now() + 0.2) {
                            self.commentView.clear()
                        }
                    default:
                        break
                    }
                }
                
            case .failed:
                self.customTableView.reloadData()
                self.customTableView.mj_header?.endRefreshing()
                self.customTableView.mj_footer?.isHidden = true
            case .lost:
                self.customTableView.reloadData()
                self.customTableView.mj_header?.endRefreshing()
                self.customTableView.mj_footer?.isHidden = true
            default:
                break
            }
            
        }).disposed(by: rx.disposeBag)
    }
    
    func viewLayout() {
        view.backgroundColor = .xFAFAFA
        view.insertSubview(customTableView, at: 0)
        
        let topMargin = UIView.init(frame: CGRect(x: 0, y: NavBarHeight, width: QWidthScreen, height: 13))
        topMargin.backgroundColor = .white
        view.addSubview(topMargin)
        
        view.addSubview(coverView)
        view.addSubview(commentView)
        view.addSubview(bottomCommentView)
        customNavBarView.addSubview(userInfoView)
        view.insertSubview(topBackShadowView, at: 1)
        
        customTableView.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.top.equalTo(NavBarHeight+13)
            make.bottom.equalTo(commentView.snp.top)
        }
        
        coverView.snp.makeConstraints { maker in
            maker.edges.equalToSuperview()
        }
        
        commentView.coverView = coverView
        commentView.snp.makeConstraints { maker in
            maker.height.equalTo(commentView.kCommentViewHeight)
            maker.left.bottom.right.equalToSuperview()
        }
        commentView.commentPlaceHolderLable.text = "说点什么吧"
        
        bottomCommentView.snp.makeConstraints { maker in
            maker.height.equalTo(commentView.kCommentViewHeight)
            maker.left.bottom.right.equalToSuperview()
        }
    }
    
    /// 点击cell点赞按钮事件
    func likeButtonAction(moduleView: CommentBaseModuleView, listModel: CommentListModel) {
        if !SiSYPHEAuth.isSignIn {
            QLink.linkLogin()
            return
        }
        if listModel.hasThumbsUp == 0 { // 是否点赞 0点赞 1未点赞 -> 需要取消点赞
            // 假数据
            listModel.hasThumbsUp = 1
            listModel.thumbsUp = listModel.thumbsUp - 1
            let number = listModel.thumbsUp
            if listModel.refType == .winWill {
                moduleView.likeLbl.textColor = UIColor.adapterColor("#DFD3C3", 0.5)
            } else {
                moduleView.likeLbl.textColor = UIColor.adapterColor("#000000", 0.3)
            }
            moduleView.likeLbl.text = listModel.thumbsUpLikeStr(thumbsUp: number)
            moduleView.selectedLike = false
            self.viewModel.commentThumbup(listModel.commentCode, 2)
        } else {
            // 假数据
            listModel.hasThumbsUp = 0
            listModel.thumbsUp = listModel.thumbsUp + 1
            let number = listModel.thumbsUp
            if listModel.refType == .winWill {
                moduleView.likeLbl.textColor = UIColor.xDFA450
            } else {
                moduleView.likeLbl.textColor = UIColor.adapterColor("#C20000")
            }
            moduleView.likeLbl.text = listModel.thumbsUpLikeStr(thumbsUp: number)
            moduleView.upSelectedDelay = true
            moduleView.selectedLike = true
            self.viewModel.commentThumbup(listModel.commentCode, 1)
            listModel.isJudgeLikeAnimation = false
            moduleView.likeAnimationImageView.play { _ in
            }
        }
    }
    
    /// 点击全部回复按钮事件
    func replayButtonAction(listModel: CommentListModel) {
        let detailVC = CommentDetailVC()
        let codes = listModel.commentCode.split(separator: "-")
        detailVC.commentCode = "\(codes[0])"
        QLink.link(detailVC)
    }
    
    // 勋章分享回调
    var shareViewKit: ImageViewShareKit?
    func share(model: ShareModel) {
        let shareViewKit = ImageViewShareKit().then { kit in
            kit.shareViewStyle = .readActivityCardShareChannal
        }
        self.shareViewKit = shareViewKit
        self.shareViewKit?.shareModel = model
        self.shareViewKit?.showCardType(cardType: .award)
    }
    
    deinit {
        QNotification.removeObserver(self)
    }
}

extension ReviewDetailVC: UITableViewDataSource, UITableViewDelegate{
    func numberOfSections(in tableView: UITableView) -> Int {
        if showContent {
            return 0
        }
        return 1
    }
    
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        if showContent { // 无主信息
            return 0
        }
        if commentList.count == 0 && viewModel.isLoadNoData == true{
            return 2
        }
        return commentList.count + 1
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        var modelArray = [CommentListModel]()
        if commentList.count == 0 && indexPath.row == 1 {
            let cell = tableView.dequeueReusableCell(withClass: CommetNoDataCell.self)
            cell.type = .all
            cell.refType = refType
            if NetwrokMonitor.shared.status.value == .reachable {
                cell.emptyIMG.isHidden = false
                cell.emptyLbl.isHidden = false
            } else {
                cell.emptyIMG.isHidden = true
                cell.emptyLbl.isHidden = true
            }
            return cell
        }
        
        modelArray = commentList
        if indexPath.row == 0 { // 头部第一个cell
            let cell = tableView.dequeueReusableCell(withClass: UGCDetailTopCell.self)
            cell.moduleView.openActionBlock = {
                tableView.reloadData()
            }
            let listModel = ugcViewModel.mainInfoVariable.value
            cell.model = (listModel, "全部评论", self.refType)
            cell.setCommentCount(count: viewModel.totalVariable.value)
            self.bottomCommentView.setCommentCount(count: viewModel.totalVariable.value)
            // 点击排序
            cell.sortBlock = { [weak self] type in
                guard let self = self else { return }
                self.sortType = type
                self.refresh(showHud: true)
            }
            cell.hiddenSortModule(isHidden: commentList.count == 0)
            self.topHeaderCell = cell
            return cell
        } else {
            let listModel = modelArray[indexPath.row-1]
            
            if listModel.parentCode != "0" { // 子评论
                let cell = tableView.dequeueReusableCell(withClass: CommentSubListCell.self)
                cell.moduleView.openActionBlock = {
                    tableView.reloadData()
                }
                cell.model = (listModel, .all)
                cellSubActionBlock(cell: cell, listModel: listModel)
                
                let preModel = modelArray[indexPath.row-2]
                cell.moduleView.isFirstSubComment = preModel.parentCode == "0"
                if indexPath.row-1 < modelArray.count-1 {
                    let afterModel = modelArray[indexPath.row]
                    cell.moduleView.isLastSubComment = afterModel.parentCode == "0"
                }
                
                return cell
            } else { // 父评论
                let cell = tableView.dequeueReusableCell(withClass: CommentListCell.self)
                cell.moduleView.openActionBlock = {
                    tableView.reloadData()
                }
                cell.model = (listModel, .all)
                cellActionBlock(cell: cell, listModel: listModel)
                return cell
            }
        }
    }
    
    /// 设置block回调以及方法
    func cellActionBlock(cell: CommentBaseCell, listModel: CommentListModel) {
        cell.moduleView.moreButton.rx.tap.throttle(RxTimeInterval.seconds(1), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            self.moreButtonAction(listModel: listModel)
        }).disposed(by: cell.disposeBag)
        
        cell.moduleView.likeButton.rx.tap.throttle(RxTimeInterval.milliseconds(250), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            self.likeButtonAction(moduleView: cell.moduleView, listModel: listModel)
        }).disposed(by: cell.disposeBag)
        
        cell.moduleView.replayButton.rx.tap.throttle(RxTimeInterval.seconds(1), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { _ in
            self.replayButtonAction(listModel: listModel)
        }).disposed(by: cell.disposeBag)
    }
    
    /// 设置block回调以及方法
    func cellSubActionBlock(cell: CommentSubListCell, listModel: CommentListModel) {
        cell.moduleView.moreButton.rx.tap.throttle(RxTimeInterval.seconds(1), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            self.moreButtonAction(listModel: listModel)
        }).disposed(by: cell.disposeBag)
        
        cell.moduleView.likeButton.rx.tap.throttle(RxTimeInterval.milliseconds(250), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            self.likeButtonAction(moduleView: cell.moduleView, listModel: listModel)
        }).disposed(by: cell.disposeBag)
        
        cell.moduleView.replayButton.rx.tap.throttle(RxTimeInterval.seconds(1), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { _ in
            self.replayButtonAction(listModel: listModel)
        }).disposed(by: cell.disposeBag)
    }
    
    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        if indexPath.row == 0 {
            return
        }
        
        if commentList.count == 0 {
            return
        }
        
        let modelArray = commentList
        
        let model = modelArray[indexPath.row-1]
        let name = (model.status == .writeOff) ? model.userCode : model.name
        commentView.active("回复\(name)", model.commentCode)
    }
    
    func scrollViewDidScroll(_ scrollView: UIScrollView) {
        if self.mainInfo.currentDataInfo.reviewId.isEmpty && refType != .readMonth && refType != .bookList {
            return
        }
        if self.mainInfo.readTrendsInfo.reviewId.isEmpty && refType == .readMonth {
            //阅读月-动态
            return
        }
        if self.mainInfo.readBookInfo.reviewId.isEmpty && refType == .bookList {
            //阅读月-书单
            return
        }
        
        let offsetY = scrollView.contentOffset.y
        if offsetY > 64 {
            self.topHeaderCell?.userInfoView.alpha = 0
            self.customNavBarView.titleLabel.alpha = 0
            self.userInfoView.alpha = 1
            self.topBackShadowView.alpha = 1
            return
        }
        let changeOffsetY = offsetY - 22
        var changeAlp = (42 - changeOffsetY) / 42
        if changeAlp > 1 {
            changeAlp = 1
        }
        self.topHeaderCell?.userInfoView.alpha = changeAlp
        var titleAlpha = changeAlp*1.5
        if titleAlpha > 1 {
            titleAlpha = 1
        }
        self.customNavBarView.titleLabel.alpha = titleAlpha
        self.userInfoView.alpha = 1-changeAlp
        self.topBackShadowView.alpha = 1-changeAlp
    }
}

// 举报删除相关
extension ReviewDetailVC {
    func showCommentMoreView(_ listModel: CommentListModel) {
        var moreArray: [CommentsMoreType] = [.commentsMoreCopy]
        
        if SiSYPHEAuth.isSignIn {
            moreArray.append(listModel.userCode == SiSYPHEAuth.userModel?.userCode ? .commentsMoreDelete : .commentsMoreReport)
        }
        
        if !mainInfo.currentDataInfo.reviewId.isEmpty {
            moreArray.insert(listModel.auditStatus == .success ? .commentsMoreShare : .commentsMoreNotShare, at: 0)
        }
        
        QCommentMoreView.sharedInstance.contentsMoreTypes = moreArray
        QCommentMoreView.sharedInstance.show()
        QCommentMoreView.sharedInstance.resultBlock = { [weak self] model in
            guard let self = self else { return }
            if let model = model as? MyAfterRefundtypeModel { // 举报
                if model.editStatus == 0 { // 不可编辑
                    self.viewModel.reportComment(listModel.commentCode, model.code, model.content)
                } else {
                    CommonAlertView.exp_textFieldShow("\(model.content)", nil, "取消", "提交", "举报原因(选填)", { comfirm, text in
                        if comfirm {
                            self.viewModel.reportComment(listModel.commentCode, model.code, "\(model.content):\(text ?? "")")
                        }
                    })
                }
                
            } else if let model = model as? QCommtentMoreModel { // 删除等
                if model.type == .commentsMoreShare {
                    let shareView = UGCCommendShareKit()
                    shareView.singleShareViewLayout()
                    let item = CommentSubjectModel()
                    item.review = self.mainInfo
                    item.shareUrl = self.mainInfo.currentDataInfo.codePath ?? ""
                    shareView.appCommentMainDTO = item
                    shareView.shareModel = listModel
                    DispatchQueue.main.asyncAfter(deadline: 0.2) {
                        shareView.shotImageView.image = shareView.contentView.screenshot
                    }
                    UIWindow.key?.addSubview(shareView)
                    shareView.show()
                } else if model.type == .commentsMoreCopy {
                    DispatchQueue.global().async {
                        if listModel.content.count > 0 {
                            let pasteBoard = UIPasteboard.general
                            pasteBoard.string = listModel.content
                            QToast(message: "已复制")
                        }
                    }
                    
                } else if model.type == .commentsMoreDelete {
                    CommonAlertView.exp_show("是否删除该内容？", nil, "取消", "删除") { (cancel) -> Void in
                        if cancel {
                            self.viewModel.delComment(listModel.commentCode, listModel.parentCode, showMore: listModel.showMore, refId: self.refTuple?.0 ?? "", refType: self.refTuple?.1 ?? 1)
                        }
                    }
                }
            }
        }
    }
    
    /// 点击cell更多按钮事件
    func moreButtonAction(listModel: CommentListModel) {
        self.showCommentMoreView(listModel)
    }
    
    func showMoreView(commentModel: ReviewExcerptListModel) {
        var moreArray: [CommentsMoreType] = [CommentsMoreType]()
        if SiSYPHEAuth.isSignIn {
            if commentModel.reviewUser.userCode == SiSYPHEAuth.userCode {
                moreArray.append(.commentsMoreDelete)
            }else{
                moreArray.append(.commentsMoreReport)
            }
        }
        
        if commentModel.examineState == .success {
            moreArray.insert(.commentsMoreShare, at: 0)
        } else if commentModel.examineState == .notCheck  {
            //待审核
            moreArray.insert(.commentsMoreNotShare, at: 0)
        }
        QCommentMoreView.sharedInstance.contentsMoreTypes = moreArray
        QCommentMoreView.sharedInstance.show()
        QCommentMoreView.sharedInstance.resultBlock = { [weak self] model in
            guard let self = self else { return }
            if let model = model as? MyAfterRefundtypeModel {
                // 举报
                if model.editStatus == 0 {
                    let reviewId = commentModel.reviewType == .readList ? commentModel.readBookInfo.reviewId : commentModel.reviewType == .readDynamic ? commentModel.readTrendsInfo.reviewId : commentModel.currentDataInfo.reviewId
                    self.actionViewModel.tipOffReviewAndDigest(reviewId: reviewId, tipoffCode: model.code, tipoffReason: model.content)
                } else {
                    CommonAlertView.exp_textFieldShow(model.content,
                                                      nil,
                                                      "取消",
                                                      "提交",
                                                      "举报原因(选填)", { [weak self] comfirm, text in
                        if comfirm {
                            self?.actionViewModel.tipOffReviewAndDigest(reviewId: commentModel.currentDataInfo.reviewId, tipoffCode: model.code, tipoffReason: "\(model.content):\(text ?? "")")
                        }
                        
                    })
                }
            } else if let moreModel = model as? QCommtentMoreModel {
                switch moreModel.type {
                case .commentsMoreDelete:
                    CommonAlertView.exp_show("是否确认删除该动态？", nil, "取消", "确认") { (cancel) -> Void in
                        if cancel {
                            self.actionViewModel.deleteReviewAndDigest(reviewId: commentModel.currentDataInfo.reviewId, responseBlock: {[weak self] _ in
                                guard let self = self else { return }
                                NotificationCenter.default.post(name: QNotificationKey.deleteDigestComment.name, object: commentModel.currentDataInfo.reviewId)
                                self.navigationController?.popViewController()
                            })
                        }
                    }
                case .commentsMoreShare:
                    if self.mainInfo.reviewType == .readList || self.mainInfo.reviewType == .readDynamic {
                        //阅读月活动
                        self.showReadAcitvitySharePopView()
                        
                    } else {
                        let shareKit = ImageViewShareKit().then { kit in
                            kit.shareViewStyle = .ugcBookCardShareChannal
                        }
                        self.shareKit = shareKit
                        ImageShareActionView.initWithStyle(viewStyle: .ugcBookShareChannal, show: true, actionEventBlock: { (eventType, _) in
//                            guard let self = self else { return }
                            if eventType == .makerPosterType {
                                shareKit.shareModel = commentModel.shareModel
                                if commentModel.reviewType == .review {
                                    shareKit.showCardType(cardType: .bookComment)
                                } else {
                                    shareKit.showCardType(cardType: .bookDigest)
                                }
                                shareKit.shareSuccessBlock = { (eventType, _, flag) in
//                                    guard let self = self else { return }
                                    if flag && eventType != .savePhotos {
                                        SIToast.makeToast("分享成功")
                                    }
                                }
                            }
                        }, shareModel: commentModel.shareModel, shareSuccessBlock: { (eventType, _, flag) in
//                            guard let self = self else { return }
                            if flag && eventType != .savePhotos {
                                SIToast.makeToast("分享成功")
                            }
                        })
                    }
                default:
                    break
                }
            }
        }
    }
    
    /// 显示阅读计划分享popView
    private func showReadAcitvitySharePopView() {
        let shareViewKit = ImageViewShareKit().then { kit in
            kit.shareViewStyle = .readActivityCardShareChannal
        }
        self.shareKit = shareViewKit
        self.shareKit?.shareModel = self.mainInfo.getReadAcitvityShareModel()
        self.shareKit?.showCardType(cardType: self.mainInfo.reviewType == .readDynamic ? .readActivitySingle : .readActivityMuti)
    }
    
}

//埋点
extension ReviewDetailVC {
    
    //书摘详情页曝光
    static let ExcerptsDetailPage_View:String = "ExcerptsDetailPage_View"
    
    //书评详情页曝光
    static let BookReviewsDetailPage_View:String = "BookReviewsDetailPage_View"
    
    //以下目前只针对书单和阅读计划
    //分享
    static let ReadingActivity_TopicShareButton_Click:String = "ReadingActivity_TopicShareButton_Click"
    
    func getGrowingParameters() ->[String: Any] {
        var growingParameters = [String: Any]()
        growingParameters["FirstSourcePage_Evar"] =  self.firstSourcePage_Evar
        growingParameters["TopicEnter_Evar"] = self.mainInfo.currentDataInfo.activityTitle
        growingParameters["TopicComment_Evar"] = self.mainInfo.currentDataInfo.remarks
        growingParameters["SourceButton"] = "APP"
        growingParameters["TopicId_Evar"] = self.refTuple?.0
        
        if self.mainInfo.reviewType == .readDynamic {
            growingParameters["GoodsCode_Evar"] = self.mainInfo.currentDataInfo.goodsInfo.spuCode
            growingParameters["GoodsCodeType_Evar"] = self.mainInfo.currentDataInfo.goodsInfo.spuType
            growingParameters["AuthorName_Evar"] = self.mainInfo.currentDataInfo.goodsInfo.authorName
        } else if self.mainInfo.reviewType == .readList {
            var contentString = ""
            if self.mainInfo.currentDataInfo.goodsInfos.count > 0 {
                contentString = self.mainInfo.currentDataInfo.goodsInfos.map({$0.spuCode}).joined(separator: ",")
            }
            growingParameters["SpuCode_Evar"] = contentString
        }
        return growingParameters
    }
}

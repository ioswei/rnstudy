//
//  CommentDetailVC.swift
//  SISYPHE
//
//  Created by AWL on 2020/9/22.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import class RxSwift.MainScheduler
import typealias RxSwift.RxTimeInterval
import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QHeightBottom
import var SiSYPHEBase.NavBarHeight
import class SiSYPHEBase.BaseCell
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QWidthScreen
import SiSYPHEUrlRoutes
import Lottie
import UIKit



private let pageSize: Int = 10 // 分页
private let anchorSize: Int = 5 // 锚点分页

class CommentDetailVC: SBaseViewController {
    /// 通过某一个评论查看评论详情
    var selectedCommentCode: String? {
        didSet {
            isAnchorPoint = true
        }
    }

    var requsetRecord = 0 // 请求记录。用于第一次锚点请求，当两个请求同时完成后处理

    /// 是否使用锚点,false默认不使用
    var isAnchorPoint: Bool = false
    /// 是否折叠
    var isUnfold: Bool = false
    /// 展示更多的，模型数据
    var hasLoadMoreItem: CommentListModel?
    /// 头部Cell
    var topCell: CommentListTopCell? {
        didSet {
            topCell?.setCommentCount(count: topCommentCount)
        }
    }

    var topCommentCount: Int = 0 {
        didSet {
            guard let cell = topCell else { return }
            cell.setCommentCount(count: topCommentCount)
        }
    }

    var isViewWillDisappear: Bool = false
    let viewModel = CommentDetailViewModel()
    var mainInfo = CommentSubjectModel() /// 头部信息数据
    var allList = [CommentListModel]() /// 数据展示列表

    var topTwoCommentList = [CommentListModel]() /// 锚点时，顶部2条数据
    var anchorList = [CommentListModel]() /// 分段，下面的数据

    var detailList = [CommentListModel]()
    var tempCommentParams: [String] = [String]()
    var commentCode: String? {
        didSet {
            guard let code = commentCode else { return }
            let codes = code.split(separator: "-")
            if codes.count > 1 { // 判断是否有锚点
                selectedCommentCode = code
                commentCode = "\(codes[0])"
            }
            refresh()
        }
    }

    var refType: CommentRefType = .article {
        didSet {
            customTitle = QTools.getCommentTitleName(refType) + "详情"
        }
    }

    let kCommentTopTag = 101
    let kCommentTopReadTag = 188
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

    lazy var commentView = QGlobalCommentView().then { maker in
        maker.textCommentSubject.subscribe(onNext: { [weak self] event in
            guard let self = self else { return }
            self.tempCommentParams.append(event.0)
            self.tempCommentParams.append(event.1)

            var code = event.1
            if event.1 == "0" {
                code = self.commentCode ?? ""
            }
            let refId = self.detailList.first?.refId ?? "0"
            let refType = self.detailList.first?.refType ?? .article
            self.viewModel.addComment(event.0, code, refId, refType.rawValue)
        }).disposed(by: rx.disposeBag)
    }

    lazy var headerView: UIView = { // 头部view
        var height:CGFloat = 122
        if self.mainInfo.refType.rawValue == 7 { // 视频
            height = 116
        }
        let superView = UIView(frame: CGRect(x: 0, y: 0, width: self.view.width, height: height))
        superView.backgroundColor = UIColor.white
        let topView = CommentTopSubjectView()
        let model = CommentSubjectModel()
        topView.tag = kCommentTopTag
        topView.type = .comment
        superView.addSubview(topView)
        topView.snp.remakeConstraints { make in
            make.top.left.equalTo(16)
            make.bottom.right.equalTo(-16)
        }

        //阅读月
        let topReadView = ReadMonthContentView()
        topReadView.tag = kCommentTopReadTag
        topReadView.isHidden = true
        superView.addSubview(topReadView)
        topReadView.snp.remakeConstraints { make in
            make.top.left.equalTo(16)
            make.bottom.right.equalTo(-16)
        }
        
        let booksReviewTopView = CommentBooksSingleDetailContentView()
        booksReviewTopView.tag = 102
        superView.addSubview(booksReviewTopView)
        booksReviewTopView.snp.makeConstraints { make in
            make.top.left.equalTo(16)
            make.bottom.right.equalTo(-16)
        }
        
        if self.refType.rawValue == 8 || self.refType.rawValue == 9 {
            booksReviewTopView.isHidden = false
            topView.isHidden = true
        } else {
            booksReviewTopView.isHidden = true
            topView.isHidden = false
        }
        
        topView.rx.tapGesture().when(.recognized).subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            if (self.mainInfo.refId ?? "-1") == "-1" {
                return
            }
            if self.mainInfo.refType.rawValue == 1 { // 文章
                let detailVC = ArticleDetailVC()
                detailVC.OriginPage_Pvar = "评论详情页"
                detailVC.articleId = self.detailList.first?.refId ?? "0"
                self.navigationController?.pushViewController(detailVC, animated: true)
            } else if self.mainInfo.refType.rawValue == 3 { // 商品
                
                let vcModel = GoodsLinkModel(spuType: self.mainInfo.spuType, spuCode: self.mainInfo.refId ?? "", sourcePage: "评论详情页")
                QLink.linkGoodsVC(from: vcModel)

            } else if self.mainInfo.refType.rawValue == 4 {
                let detailVC = WinWillQuestionDetailVC()
                detailVC.questionId = self.mainInfo.refId ?? ""
                self.navigationController?.pushViewController(detailVC, animated: true)
            } else if self.mainInfo.refType.rawValue == 5 {
                let detailVC = CulturalActivityDetailVC()
                detailVC.activityId = self.mainInfo.refId ?? ""
                self.navigationController?.pushViewController(detailVC, animated: true)
            } else if self.mainInfo.refType.rawValue == 6 {
                routeToURL(SiSYPHEURLPathMap.routeAuthorDetail.rawValue, ["authorCode": self.mainInfo.refId ?? ""])
            } else if self.mainInfo.refType.rawValue == 7 {
                let detailVC = VideoDetailVC()
                    detailVC.videoId = self.mainInfo.refId ?? ""
                self.navigationController?.pushViewController(detailVC, animated: true)
            } else {
                if QTools.shared.isCherishCalendar(oldTime: self.mainInfo.calendarDate) {
                    routeToURL(URLPathMap.routeCherishCalendarVC,["date": self.mainInfo.calendarDateStr])
                } else {
                    let calendarVC = ReadCalendarVC()
                    calendarVC.createTimeLong = self.mainInfo.calendarDate
                    self.navigationController?.pushViewController(calendarVC, animated: true)
                }
            }
        }).disposed(by: rx.disposeBag)
        
        booksReviewTopView.rx.tapGesture().when(.recognized).subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            routeToURL(SiSYPHEURLPathMap.routeReadBookExtract.rawValue, ["categoryId": self.mainInfo.review?.currentDataInfo.reviewId ?? "", "refType": self.refType.rawValue])
//
//            let vc = ReviewDetailVC()
//            vc.refTuple = (self.mainInfo.review?.currentDataInfo.reviewId ?? "",self.refType.rawValue)
//            QLink.link(vc)
        }).disposed(by: rx.disposeBag)

        topReadView.rx.tapGesture().when(.recognized).subscribe(onNext: { [weak self] _ in
            guard let self = self, self.mainInfo.show else { return }
            if self.mainInfo.review?.reviewType == .readList {
                routeToURL(SiSYPHEURLPathMap.routeReadBookExtract.rawValue, ["categoryId": self.mainInfo.review?.readBookInfo.reviewId ?? "", "refType": 10, "commentSourceFrom": "评论详情"])
            } else if self.mainInfo.review?.reviewType == .readDynamic {
                routeToURL(SiSYPHEURLPathMap.routeReadBookExtract.rawValue, ["categoryId": self.mainInfo.review?.readTrendsInfo.reviewId ?? "", "refType": 11, "commentSourceFrom": "评论详情"])
            }
//            let vc = ReviewDetailVC()
//            vc.firstSourcePage_Evar = "评论详情"
//            if self.mainInfo.review?.reviewType == .readList {
//                vc.refTuple = (self.mainInfo.review?.readBookInfo.reviewId ?? "",10)
//            } else if self.mainInfo.review?.reviewType == .readDynamic {
//                vc.refTuple = (self.mainInfo.review?.readTrendsInfo.reviewId ?? "",11)
//            }
//            QLink.link(vc)
        }).disposed(by: rx.disposeBag)
        
        return superView
    }()

    lazy var customTableView: UITableView = {
        let view = UITableView(frame: .zero, style: .grouped)
        view.si.tableViewDefault()
        view.separatorStyle = .none
        view.tableFooterView = UIView(frame: CGRect(x: 0, y: 0, width: QWidthScreen, height: QHeightBottom))
        view.delegate = self
        view.dataSource = self
        view.backgroundColor = .xFAFAFA
        view.empty_verticalOffset = 15
        if self.refType == .winWill {
            view.accessibilityValue = kWinWillContentListValue
        } else {
            view.accessibilityValue = kContentListValue
        }
        return view
    }()

    override var preferredStatusBarStyle: UIStatusBarStyle {
        if refType == .winWill {
            return .lightContent
        } else {
            return .default
        }
    }

    override func viewDidLoad() {
        super.viewDidLoad()

        viewLayout()
        bindViewModel()
    }

    override func baseLoginSucessDataRefresh() {
        refresh()
        if let content = tempCommentParams.first, let commentCode = tempCommentParams.last {
            var code = commentCode
            if commentCode == "0" {
                code = self.commentCode ?? ""
            }
            let refId = detailList.first?.refId ?? "0"
            let refType = detailList.first?.refType ?? .article
            viewModel.addComment(content, code, refId, refType.rawValue)
            tempCommentParams.removeAll()
        }
    }

    override func viewWillAppear(_ animated: Bool) {
        super.viewWillAppear(animated)
        isViewWillDisappear = false
    }

    override func viewWillDisappear(_ animated: Bool) {
        super.viewWillDisappear(animated)
        customTableView.mj_header?.endRefreshing()
        isViewWillDisappear = true
    }

    override func leftAction() {
        if let viewControllers = navigationController?.viewControllers {
            if let subVC = viewControllers.first(where: { object_getClass($0) == CommentListVC.self }) {
                navigationController?.popToViewController(subVC, animated: true)
                return
            }
        }
        super.leftAction()
    }

    // MARK: - Priviate

    @objc func refresh() {
        if let code = commentCode {
            viewModel.getAppCommentDetail(code)
            // 第一次请求11条，如果没有11条，代表是10条内
            if isAnchorPoint == true {
                viewModel.getListComment(commentCode: "", ids: [], parentCommentCode: code, contains: false, stepLength: pageSize + 1, type: .top, false, false)
            } else {
                viewModel.getListComment(commentCode: "", ids: [], parentCommentCode: code, contains: false, stepLength: pageSize, type: .top, false, false)
            }
        }
    }

    func bindViewModel() {
        customTableView.register(cellWithClass: CommentListTopCell.self)
        customTableView.register(cellWithClass: CommentListCell.self)
        customTableView.register(cellWithClass: CommetNoDataCell.self)
        viewModel.mainInfoVariable.asDriver().skip(1).drive(onNext: { [weak self] model in
            guard let self = self else { return }

            self.refType = model.refType
            self.setNeedsStatusBarAppearanceUpdate()
            if self.refType == .winWill {
                self.customTableView.accessibilityValue = kWinWillContentListValue
            } else {
                self.customTableView.accessibilityValue = kContentListValue
            }
            self.updateIfWinWill()
            if model.refId == nil {
                self.customTableView.si.reloadDataWithStyle()
                return
            }
            self.mainInfo = model
            let booksReviewTopView = self.headerView.viewWithTag(102) as! CommentBooksSingleDetailContentView
            if model.review?.reviewType == .readDynamic || model.review?.reviewType == .readList {
                //阅读月 活动
                booksReviewTopView.isHidden = true
                let topView = self.headerView.viewWithTag(self.kCommentTopTag) as! CommentTopSubjectView
                topView.isHidden = true
                let topReadView = self.headerView.viewWithTag(self.kCommentTopReadTag) as! ReadMonthContentView
                topReadView.isDelete = !model.show
                topReadView.deleteView.deleteDesLabel.text = model.errorMessage
                topReadView.isHidden = false
                topReadView.updateUIBlock = { [weak self] (height) in
                    guard let self = self else { return }
                    self.headerView.frame = CGRect(x: 0, y: 0, width: QWidthScreen, height:  height+32)
                    self.customTableView.tableHeaderView = self.headerView
                }
                topReadView.model = model.review
                self.customTableView.tableHeaderView = self.headerView
            } else if model.review != nil && model.refId != nil && model.review?.reviewType != .video {
                //v1.12.0 赵鹏 接口新增视频返回review，reviewType=3为视频
                booksReviewTopView.isDelete = !model.show
                booksReviewTopView.deleteView.deleteDesLabel.text = model.errorMessage
                booksReviewTopView.updateUIBlock = { [weak self] (height) in
                    guard let self = self else { return }
                    self.headerView.frame = CGRect(x: 0, y: 0, width: QWidthScreen, height:  height+32+8)
                    self.customTableView.tableHeaderView = self.headerView
                }
                self.mainInfo.review?.commentDetailTop = true
                booksReviewTopView.model = self.mainInfo.review
            } else {
                booksReviewTopView.isHidden = true
                let topView = self.headerView.viewWithTag(self.kCommentTopTag) as! CommentTopSubjectView
                topView.isHidden = false
                topView.model = model
                self.customTableView.tableHeaderView = self.headerView
            }
            self.customTableView.si.reloadDataWithStyle()
            self.commentView.isHidden = false
        }).disposed(by: rx.disposeBag)

        viewModel.detailVariable.asDriver().skip(1).drive(onNext: { [weak self] model in
            guard let self = self else { return }
            self.detailList = model
            self.customTableView.si.reloadDataWithStyle()
            self.commentView.isHidden = false
        }).disposed(by: rx.disposeBag)

        viewModel.allListVariable.asDriver().skip(1).drive(onNext: { [weak self] model in
            guard let self = self else { return }
            let dataCount = model.count
            if self.isAnchorPoint == true { // 判断锚点位置
                if dataCount <= 10 { // 2级评论小于10条
                    for index in 0 ..< dataCount {
                        let item: CommentListModel = model[index]
                        if item.commentCode == self.selectedCommentCode { // 当前选中评论在前7个，不需要分段展示
                            self.isAnchorPoint = false
                            item.isHighlight = true // 高亮cell
                            self.allList = model
                            self.customTableView.si.reloadDataWithStyle()
                            DispatchQueue.main.asyncAfter(deadline: .now() + 0.05) {
                                if index >= 7 { // 只有一页，滚动到最后
                                    self.customTableView.safeScrollToRow(at: IndexPath(row: dataCount - 1, section: 1), at: .bottom, animated: true)
                                } else {
                                    self.customTableView.safeScrollToRow(at: IndexPath(row: index, section: 1), at: .middle, animated: true)
                                }
                            }
                            return
                        }
                    }
                    self.allList = model
                    self.customTableView.si.reloadDataWithStyle()
                    return
                } else { // 评论大于10条
                    for index in 0 ..< 8 {
                        let item: CommentListModel = model[index]
                        if item.commentCode == self.selectedCommentCode { // 当前选中评论在前7个，不需要分段展示
                            self.isAnchorPoint = false
                            item.isHighlight = true // 高亮cell
                            self.allList = model
                            self.customTableView.si.reloadDataWithStyle()
                            DispatchQueue.main.asyncAfter(deadline: .now() + 0.05) {
                                self.customTableView.safeScrollToRow(at: IndexPath(row: index, section: 1), at: .middle, animated: true)
                            }
                            return
                        }
                    }
                }
            } else { // 非锚点逻辑
                self.allList = model
                self.customTableView.si.reloadDataWithStyle()
                return
            }

            self.allList = model
            let allComentList: [CommentListModel] = model
            for index in 0 ..< 2 {
                self.topTwoCommentList.append(allComentList[index])
            }
            self.isUnfold = true

            self.requsetRecord = 0
            // 锚点不在第7位置
            self.viewModel.getListComment(commentCode: self.selectedCommentCode ?? "", ids: [], parentCommentCode: self.commentCode ?? "", contains: false, stepLength: 5, type: .anchorUp, false, false)
            self.viewModel.getListComment(commentCode: self.selectedCommentCode ?? "", ids: [], parentCommentCode: self.commentCode ?? "", contains: true, stepLength: 6, type: .anchorDown, false, false)

        }).disposed(by: rx.disposeBag)

        viewModel.anchorUpVariable.asDriver().skip(1).drive(onNext: { [weak self] model in
            guard let self = self else { return }
            self.requsetRecord += 1
            self.anchorList.insert(contentsOf: model, at: 0)
            if self.requsetRecord == 2 { // 2个都已经执行完
                self.customTableView.si.reloadDataWithStyle()
                DispatchQueue.main.asyncAfter(deadline: .now() + 0.05) {
                    self.customTableView.safeScrollToRow(at: IndexPath(row: 7, section: 1), at: .middle, animated: true)
                }
            } else if self.requsetRecord > 2 {
                self.customTableView.si.reloadDataWithStyle()
            }
        }).disposed(by: rx.disposeBag)

        viewModel.anchorDownVariable.asDriver().skip(1).drive(onNext: { [weak self] model in
            guard let self = self else { return }
            self.requsetRecord += 1
            self.anchorList.append(contentsOf: model)
            if self.requsetRecord == 2 { // 2个都已经执行完
                for item in self.anchorList { // 跳转高亮锚点
                    if item.commentCode == self.selectedCommentCode {
                        item.isHighlight = true
                        break
                    }
                }
                self.customTableView.si.reloadDataWithStyle()
                DispatchQueue.main.asyncAfter(deadline: .now() + 0.05) {
                    self.customTableView.safeScrollToRow(at: IndexPath(row: 7, section: 1), at: .middle, animated: true)
                }
            } else if self.requsetRecord > 2 {
                self.customTableView.si.reloadDataWithStyle()
            } else {
                for item in self.anchorList { // 跳转高亮锚点
                    if item.commentCode == self.selectedCommentCode {
                        item.isHighlight = true
                        break
                    }
                }
            }
        }).disposed(by: rx.disposeBag)

        viewModel.addCommentVariable.asDriver().skip(1).drive(onNext: { [weak self] model in
            guard let self = self else { return }
            if self.isUnfold == true && self.isAnchorPoint == true {
                self.topTwoCommentList.insert(model, at: 0)
                self.customTableView.si.reloadDataWithStyle()
            } else {
                var allList = self.viewModel.allListVariable.value
                allList.insert(model, at: 0)
                self.viewModel.allListVariable.accept(allList)
            }
        }).disposed(by: rx.disposeBag)

        // 上拉刷新
        customTableView.si.addPullToRefresh { [weak self] in
            guard let self = self else { return }
            self.isAnchorPoint = false
            self.isUnfold = false
            self.refresh()
        }
        // 下拉刷新
        customTableView.si.addInfiniteScrolling { [weak self] in
            guard let self = self else { return }
            self.loadMoreData()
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
                        self.scrollToNewCommentCell()
                    case .noData:
                        self.isAnchorPoint = false
                        self.isUnfold = false
                        self.hasLoadMoreItem?.hasLoadMore = false
                        var dataArray = [CommentListModel]()
                        dataArray.append(contentsOf: self.topTwoCommentList)
                        dataArray.append(contentsOf: self.anchorList)
                        self.viewModel.allListVariable.accept(dataArray)
                        self.topTwoCommentList.removeAll()
                        self.anchorList.removeAll()
                        self.customTableView.si.reloadDataWithStyle()
                    default:
                        break
                    }
                }
            case .failed:
                self.customTableView.tableHeaderView = nil
                self.customTableView.si.reloadDataWithStyle()
            default:
                break
            }
        }).disposed(by: rx.disposeBag)

        viewModel.totalVariable.asDriver().skip(1).drive(onNext: { [weak self] count in
            guard let self = self else { return }
            self.topCommentCount = count
        }).disposed(by: rx.disposeBag)
    }

    func loadMoreData() {
        if let commentCode = self.commentCode {
//                self.viewModel.getListComment(commentCode, true)
            if isAnchorPoint == true && isUnfold == true { // 有锚点并且折叠
                viewModel.getListComment(commentCode: anchorList.last?.commentCode ?? "", ids: [], parentCommentCode: commentCode, contains: false, stepLength: pageSize, type: .anchorDown, true, false)
            } else {
                viewModel.getListComment(commentCode: allList.last?.commentCode ?? "", ids: [], parentCommentCode: commentCode, contains: false, stepLength: pageSize, type: .top, true, false)
            }

        } else {
            viewModel.resultObject.onNext(.lost)
        }
    }

    func viewLayout() {
        view.backgroundColor = .xFAFAFA
        view.addSubview(customTableView)
        view.addSubview(coverView)
        view.addSubview(commentView)
        customTableView.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.top.equalTo(NavBarHeight)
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
        updateIfWinWill()
    }

    func updateIfWinWill() {
        if refType == .winWill {
            customNavBarView.titleLabel.textColor = UIColor.adapterColor("#FBE9D8")
            view.backgroundColor = UIColor.adapterColor("#0A080B")
            customNavBarView.backgroundColor = .clear
            customNavBarView.leftButton.setImage(R.image.global_back()?.si.imageWithTintColor(color: UIColor.adapterColor("#FFEDDC")), for: .normal)
            headerView.backgroundColor = UIColor.adapterColor("#0A080B")
            customTableView.backgroundColor = UIColor.adapterColor("#101010")
        }
    }

    func showMoreView(_ listModel: CommentListModel, _ isTopCell: Bool) {
        var moreArray: [CommentsMoreType] = [.commentsMoreCopy]

        if SiSYPHEAuth.isSignIn {
            moreArray.append(listModel.userCode == SiSYPHEAuth.userModel?.userCode ? .commentsMoreDelete : .commentsMoreReport)
        }

        if mainInfo.refId != "-1" {
            if self.refType.rawValue == 8 || self.refType.rawValue == 9 {
                if mainInfo.show {
                    moreArray.insert(listModel.auditStatus == .success ? .commentsMoreShare : .commentsMoreNotShare, at: 0)
                }
            } else {
                moreArray.insert(listModel.auditStatus == .success ? .commentsMoreShare : .commentsMoreNotShare, at: 0)
            }
        }

        QCommentMoreView.sharedInstance.contentsMoreTypes = moreArray
        QCommentMoreView.sharedInstance.show()
        QCommentMoreView.sharedInstance.resultBlock = { [weak self] model in
            guard let self = self else { return }
            if let model = model as? MyAfterRefundtypeModel { // 举报
                if model.editStatus == 0 { // 不可编辑
                    self.viewModel.reportComment(listModel.commentCode, model.code, model.content)
                } else {
                    CommonAlertView.exp_textFieldShow("\(model.content)原因", nil, "取消", "提交", "举报原因(选填)", { comfirm, text in
                        if comfirm {
                            self.viewModel.reportComment(listModel.commentCode, model.code, "\(model.content):\(text ?? "")")
                        }
                    })
                }

            } else if let model = model as? QCommtentMoreModel { // 删除等
                if model.type == .commentsMoreShare {
                    //v1.12.0 视频添加到动态列表 增加判断type
                    if let review = self.mainInfo.review, review.reviewType != .video  {
                        let shareView = UGCCommendShareKit()
                        shareView.singleShareViewLayout()
                        shareView.appCommentMainDTO = self.mainInfo
                        shareView.shareModel = listModel
                        DispatchQueue.main.asyncAfter(deadline: .now() + .milliseconds(10)) {
                            shareView.shotImageView.image = shareView.contentView.screenshot
                        }
                        UIWindow.key?.addSubview(shareView)
                        shareView.show()
                    } else {
                        let shareView = SingleCommentShareKit()
                        shareView.singleShareViewLayout()
                        shareView.appCommentMainDTO = self.mainInfo
                        shareView.shareModel = listModel
                        DispatchQueue.main.asyncAfter(deadline: .now() + .milliseconds(10)) {
                            shareView.shotImageView.image = shareView.contentView.screenshot
                        }
                        UIWindow.key?.addSubview(shareView)
                        shareView.show()
                    }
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
                            if isTopCell == false && self.isUnfold == true && self.isAnchorPoint == true {
                                self.topTwoCommentList = self.topTwoCommentList.filter { $0.commentCode != listModel.commentCode }
                                self.anchorList = self.anchorList.filter { $0.commentCode != listModel.commentCode }
                                self.customTableView.si.reloadDataWithStyle()
                                if self.anchorList.count < 10 {
                                    self.loadMoreData()
                                }
                                self.viewModel.delComment(listModel.commentCode, isTopCell, isUnfold: true)
                            } else {
                                self.viewModel.delComment(listModel.commentCode, isTopCell, isUnfold: false)
                            }
                        }
                    }
                }
            }
        }
    }

    func scrollToNewCommentCell() {
        if allList.count > 3 {
            let path = IndexPath(row: 0, section: 1)
            customTableView.safeScrollToRow(at: path, at: .top, animated: true)
        }
    }

    func likeClick(listModel: CommentListModel, subjectView: CommentModuleView) {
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
                subjectView.likeLbl.textColor = UIColor.adapterColor("#DFD3C3", 0.5)
            } else {
                subjectView.likeLbl.textColor = UIColor.adapterColor("#000000", 0.3)
            }

            subjectView.likeLbl.textColor = UIColor.adapterColor("#000000", 0.3)
            subjectView.likeLbl.text = listModel.thumbsUpLikeStr(thumbsUp: number)
//            subjectView.likeAnimationImageView.isHidden = true
            subjectView.selectedLike = false
            viewModel.commentThumbup(listModel.commentCode, 2)
        } else {
            // 假数据
            listModel.hasThumbsUp = 0
            listModel.thumbsUp = listModel.thumbsUp + 1
            let number = listModel.thumbsUp

            if listModel.refType == .winWill {
                subjectView.likeLbl.textColor = UIColor.xDFA450
            } else {
                subjectView.likeLbl.textColor = UIColor.adapterColor("#C20000")
            }
            subjectView.likeLbl.text = listModel.thumbsUpLikeStr(thumbsUp: number)
            listModel.isJudgeLikeAnimation = false
            subjectView.upSelectedDelay = true
            subjectView.selectedLike = true
            subjectView.likeAnimationImageView.play { _ in }
            viewModel.commentThumbup(listModel.commentCode, 1)
        }
    }
}

extension CommentDetailVC: UITableViewDataSource, UITableViewDelegate {
    func numberOfSections(in tableView: UITableView) -> Int {
        if mainInfo.refId == nil {
            return 0
        }
        return 2
    }

    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        if mainInfo.refId == nil { // 无主信息
            return 0
        }

        if allList.count == 0 && section == 1 && viewModel.isLoadNoData { // 防止无网络或服务器加载失败
            return 1
        }

        if section == 0 {
            return detailList.count
        } else {
            if isUnfold {
                return anchorList.count + topTwoCommentList.count
            }
            return allList.count
        }
    }

    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        if allList.count == 0 && indexPath.section == 1 {
            let cell = tableView.dequeueReusableCell(withClass: CommetNoDataCell.self)
            cell.type = .detail
            cell.refType = refType
            cell.titleLbl.text = "全部回复"
            return cell
        }

        if indexPath.section == 0 {
            let cell = tableView.dequeueReusableCell(withClass: CommentListCell.self)
            let listModel = detailList[indexPath.section]
            cell.moduleView.openActionBlock = {
    //            tableView.reloadRows(at: [indexPath], with: .automatic)
                tableView.reloadData()
            }
            if listModel.refType == .winWill {
                cell.backgroundColor = UIColor.adapterColor("#0A080B")
            }else{
                cell.backgroundColor = UIColor.white
            }
            
            cell.model = (listModel, .detail)
            cellActionBlock(cell: cell, listModel: listModel, indexPath: indexPath, isTopCell: true)
            return cell
        } else {
            if isUnfold == true && isAnchorPoint == true { // 有折叠，走折叠逻辑
                if topTwoCommentList.count > 0 { // 头部显示的评论有数据的情况
                    if indexPath.row == 0 {
                        let cell = tableView.dequeueReusableCell(withClass: CommentListTopCell.self)
                        cell.moduleView.openActionBlock = {
                            tableView.reloadData()
                        }
                        let listModel = topTwoCommentList[indexPath.row]
                        cell.model = (listModel, "全部回复", .detail)
                        topCell = cell
                        cellActionBlock(cell: cell, listModel: listModel, indexPath: indexPath, isTopCell: false)
                        return cell
                    } else {
                        var listModel: CommentListModel?
                        if indexPath.row < topTwoCommentList.count {
                            listModel = topTwoCommentList[indexPath.row]
                        } else {
                            let realIndex = indexPath.row - topTwoCommentList.count
                            listModel = anchorList[realIndex]
                            if realIndex == 0 { /// 显示加载更多的按钮
                                hasLoadMoreItem?.hasLoadMore = false
                                listModel?.hasLoadMore = true
                                hasLoadMoreItem = listModel
                            }
                        }

                        let cell = tableView.dequeueReusableCell(withClass: CommentListCell.self)
                        cell.moduleView.openActionBlock = {
                //            tableView.reloadRows(at: [indexPath], with: .automatic)
                            tableView.reloadData()
                        }
                        cell.model = (listModel ?? CommentListModel(), .detail)
                        cellActionBlock(cell: cell, listModel: listModel ?? CommentListModel(), indexPath: indexPath, isTopCell: false)
                        cell.backgroundColor = UIColor.clear
                        return cell
                    }
                } else { // 头部显示的评论全部被删除
                    if indexPath.row == 0 {
                        let cell = tableView.dequeueReusableCell(withClass: CommentListTopCell.self)
                        cell.moduleView.openActionBlock = {
                            tableView.reloadData()
                        }
                        let listModel = anchorList[indexPath.row]
                        /// 显示加载更多的按钮
                        hasLoadMoreItem?.hasLoadMore = false
                        listModel.hasLoadMore = true
                        hasLoadMoreItem = listModel

                        cell.model = (listModel, "全部回复", .detail)
                        topCell = cell
                        cellActionBlock(cell: cell, listModel: listModel, indexPath: indexPath, isTopCell: false)
                        return cell
                    } else {
                        let cell = tableView.dequeueReusableCell(withClass: CommentListCell.self)
                        cell.moduleView.openActionBlock = {
                //            tableView.reloadRows(at: [indexPath], with: .automatic)
                            tableView.reloadData()
                        }
                        cell.backgroundColor = UIColor.clear
                        let listModel = anchorList[indexPath.row]
                        cell.model = (listModel, .detail)
                        cellActionBlock(cell: cell, listModel: listModel, indexPath: indexPath, isTopCell: false)
                        return cell
                    }
                }
            } else { // 没有折叠，走正常加载逻辑
                if indexPath.row == 0 {
                    let cell = tableView.dequeueReusableCell(withClass: CommentListTopCell.self)
                    cell.moduleView.openActionBlock = {
                        tableView.reloadData()
                    }
                    let listModel = allList[indexPath.row]
                    cell.model = (listModel, "全部回复", .detail)
                    topCell = cell
                    cellActionBlock(cell: cell, listModel: listModel, indexPath: indexPath, isTopCell: false)
                    return cell
                } else {
                    let cell = tableView.dequeueReusableCell(withClass: CommentListCell.self)
                    cell.moduleView.openActionBlock = {
            //            tableView.reloadRows(at: [indexPath], with: .automatic)
                        tableView.reloadData()
                    }
                    cell.backgroundColor = UIColor.clear
                    let listModel = allList[indexPath.row]
                    cell.model = (listModel, .detail)
                    cellActionBlock(cell: cell, listModel: listModel, indexPath: indexPath, isTopCell: false)
                    return cell
                }
            }
        }
    }

    func tableView(_ tableView: UITableView, heightForHeaderInSection section: Int) -> CGFloat {
        if section == 0 {
            return 8
        }
        return 0
    }

    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        if allList.count == 0 && indexPath.section == 1 {
            return
        }
        var modelArray = [CommentListModel]()
        if indexPath.section == 0 {
            modelArray = detailList
        } else {
            modelArray = allList
        }
        let model = modelArray[indexPath.row]
        let name = (model.status == .writeOff) ? model.userCode : model.name
        commentView.active("回复\(name)", model.commentCode)
    }

    /// 设置block回调以及方法
    func cellActionBlock(cell: CommentBaseCell, listModel: CommentListModel, indexPath: IndexPath, isTopCell: Bool) {
        cell.moduleView.moreButton.rx.tap.throttle(RxTimeInterval.milliseconds(500), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            self.showMoreView(listModel, isTopCell)
        }).disposed(by: cell.disposeBag)

        cell.moduleView.likeButton.rx.tap.throttle(RxTimeInterval.milliseconds(250), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            self.likeClick(listModel: listModel, subjectView: cell.moduleView)
        }).disposed(by: cell.disposeBag)

        cell.moduleView.showMoreButton.rx.tap.throttle(RxTimeInterval.milliseconds(500), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            var ids = [Int]()
            for item in self.topTwoCommentList {
                ids.append(item.id)
            }
            self.viewModel.getListComment(commentCode: self.anchorList.first?.commentCode ?? "", ids: ids, parentCommentCode: self.commentCode ?? "", contains: false, stepLength: anchorSize, type: .anchorUp, false, false)
        }).disposed(by: cell.disposeBag)

        if listModel.isHighlight == true { // 高亮cell
            cell.highlightedFlash {
                listModel.isHighlight = false
            }
        } else {
            cell.highlightedView.backgroundColor = UIColor.clear
        }
    }
}

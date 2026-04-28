//
//  CommentListVC.swift
//  SISYPHE
//
//  Created by AWL on 2020/9/16.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//  全部评论页_评论列表

import class RxSwift.MainScheduler
import typealias RxSwift.RxTimeInterval
import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QHeightBottom
import var SiSYPHEBase.NavBarHeight
import class SiSYPHEBase.BaseCell
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QWidthScreen
import SiSYPHEUrlRoutes

import IQKeyboardManagerSwift
import RxKeyboard
import UIKit
import SiSYPHEUIKit


class CommentListVC: SBaseViewController {
    var refTuple: (String, Int)? {
        didSet {
            if let model = refTuple {
                viewModel.getAppCommentMainInfo(model.0, model.1, sortType)
                refresh()
            }
        }
    }

    /// 当前评论排序
    var sortType: CommentListNetType = .normal
    var refType: CommentRefType = .article
    var isViewWillDisappear: Bool = false
    let kCommentTopTag = 101
    let kListFooterMoreH: CGFloat = 40.0
    let viewModel = CommentListViewModel()
    var mainInfo = CommentSubjectModel()
    var commentList = [CommentListModel]()
    //是否可以分享
    var isEnbalShare: Bool = true
    //外部传过来,是否成为第一响应者
    var isOutFirstResponder: Bool = false
    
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
        view.textCommentSubject.subscribe(onNext: { [weak self] event in
            guard let self = self else { return }
            if let refTuple = self.refTuple {
                self.viewModel.addComment(event.0, event.1, refTuple.0, refTuple.1)
            }
        }).disposed(by: rx.disposeBag)
    }

    lazy var headerView: UIView = { // 头部view
        var height:CGFloat = 122
        if self.refTuple?.1 == 7 { // 视频
            height = 116
        }
        let superView = UIView(frame: CGRect(x: 0, y: 0, width: self.view.width, height: height))
        superView.backgroundColor = UIColor.white
        let topView = CommentTopSubjectView()
        topView.tag = kCommentTopTag
        topView.type = .comment
        superView.addSubview(topView)
        topView.snp.remakeConstraints { make in
            make.top.left.equalTo(16)
            make.bottom.right.equalTo(-16)
        }

        topView.rx.tapGesture().when(.recognized).subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            if let refTuple = self.refTuple {
                if (self.mainInfo.refId ?? "-1") == "-1" {
                    return
                }
                if refTuple.1 == 1 { // 文章
                    let clickParams = ["articleId": refTuple.0] as [String: Any]
                    Tracker.track(event: SysAnalyticsCommentDetailEventName.clickCommentDetailSubjectArticle.rawValue, properties: clickParams)

                    let detailVC = ArticleDetailVC()
                    detailVC.OriginPage_Pvar = "评论列表页"
                    detailVC.articleId = refTuple.0
                    self.navigationController?.pushViewController(detailVC, animated: true)
                } else if refTuple.1 == 3 { // 商品
                    let vcModel = GoodsLinkModel(spuType: self.mainInfo.spuType, spuCode: self.mainInfo.refId ?? "", sourcePage: "评论列表页")
                    QLink.linkGoodsVC(from: vcModel)
                } else if refTuple.1 == 4 {
                    let detailVC = WinWillQuestionDetailVC()
                    detailVC.questionId = refTuple.0
                    self.navigationController?.pushViewController(detailVC,
                                                                  animated: true)
                } else if refTuple.1 == 5 {
                    let detailVC = CulturalActivityDetailVC()
                    detailVC.activityId = refTuple.0
                    self.navigationController?.pushViewController(detailVC, animated: true)
                } else if refTuple.1 == 6 {
                    routeToURL(SiSYPHEURLPathMap.routeAuthorDetail.rawValue, ["authorCode": refTuple.0])
                } else if refTuple.1 == 7 {
                    let detailVC = VideoDetailVC()
                    detailVC.videoId = refTuple.0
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
            }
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

    func getTitleName() -> String {
        QTools.getCommentTitleName(refType)
    }

    override var preferredStatusBarStyle: UIStatusBarStyle {
        if refType == .winWill {
            return .lightContent
        } else {
            return .default
        }
    }

    override func viewDidLoad() {
        super.viewDidLoad()
        pageViewName = "全部评论页"
        customNavBarView.barRightStyle = .iconShare
        viewLayout()
        bindViewModel()
        ShareData.instance.commentListPopCount = 1
    }

    override func rightAction() {
        view.endEditing(true)
        
        if !self.isEnbalShare && refType == .calendar {
            //阅历分享 限制
            SIToast.makeToast("评论审核中，暂时无法分享", .warning)
            return
        }
        
        let shareVC = AllCommentShareVC()

        shareVC.mainInfo = mainInfo
        shareVC.refTuple = refTuple
        shareVC.totalVariable.accept(viewModel.totalVariable.value)
        UIWindow.key?.addSubview(shareVC.view)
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

    @objc func refresh() {
        if let model = refTuple {
            refType = CommentRefType(rawValue: model.1) ?? .article
            viewModel.getCommentList(model.0, model.1, sortType, false)
            viewModel.getCommentTotalCount(refId: model.0, refType: model.1)
            setNeedsStatusBarAppearanceUpdate()
        }
    }

    func bindViewModel() {
        customTableView.register(cellWithClass: CommentListTopCell.self)
        customTableView.register(cellWithClass: CommentListCell.self)
        customTableView.register(cellWithClass: CommetNoDataCell.self)
        customTableView.register(cellWithClass: CommentSubListCell.self)

        viewModel.mainInfoVariable.asDriver().skip(1).drive(onNext: { [weak self] model in
            guard let self = self else { return }
            if model.refId?.isEmpty == true {
                self.customNavBarView.rightButton.isEnabled = false
            }
            self.mainInfo = model
            let topView = self.headerView.viewWithTag(self.kCommentTopTag) as! CommentTopSubjectView // swiftlint:disable:this force_cast
            topView.model = model
            self.customTableView.tableHeaderView = self.headerView
            self.customTableView.reloadData()
            self.commentView.isHidden = false
        }).disposed(by: rx.disposeBag)

        viewModel.commentListVariable.asDriver().skip(1).drive(onNext: { [weak self] _ in
            guard let self = self else { return }
            self.commentList = self.viewModel.commentList
            if self.viewModel.pageNum == 1 {
                //如果是第一页
                let sucess = self.commentList.filter({ $0.auditStatus == .success })
                self.isEnbalShare = sucess.count > 0
            }
            
            if self.commentList.count > 0 {
                self.customNavBarView.rightButton.isEnabled = true
            } else {
                self.customNavBarView.rightButton.isEnabled = false
            }
            if self.mainInfo.refId == "-1" {
                self.customNavBarView.rightButton.isEnabled = false
            }
            self.customTableView.si.reloadDataWithStyle()
            self.commentView.isHidden = false
            DispatchQueue.main.asyncAfter(deadline: DispatchTime.now() + 0.2) {
                self.commentView.clear()
                if self.isOutFirstResponder {
                    self.isOutFirstResponder = false
                    self.commentView.commentTextView.becomeFirstResponder()
                }
            }
        }).disposed(by: rx.disposeBag)

        viewModel.totalVariable.asDriver().skip(1).drive(onNext: { [weak self] count in
            guard let self = self else { return }
            if count <= 0 {
                self.customTitle = self.getTitleName()
            } else {
                self.customTitle = self.getTitleName() + " \(count)"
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
                self.customTableView.tableHeaderView = nil
                self.customTableView.si.reloadDataWithStyle(.faild, nil)
                self.customNavBarView.rightButton.isEnabled = false
                self.customTableView.mj_header?.endRefreshing()
                self.customTableView.mj_footer?.isHidden = true
            case .lost:
                self.customNavBarView.rightButton.isEnabled = false
                self.customTableView.tableHeaderView = nil
                self.customTableView.si.reloadDataWithStyle(.lost)
                self.customTableView.mj_header?.endRefreshing()
                self.customTableView.mj_footer?.isHidden = true
            default:
                break
            }

        }).disposed(by: rx.disposeBag)
    }

    func viewLayout() {
        customTitle = getTitleName()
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

        if refType == .winWill {
            customNavBarView.titleLabel.textColor = UIColor.adapterColor("#FBE9D8")
            view.backgroundColor = UIColor.adapterColor("#0A080B")
            customNavBarView.backgroundColor = .clear
            customNavBarView.leftButton.setImage(R.image.global_back()?.si.imageWithTintColor(color: UIColor.adapterColor("#FFEDDC")), for: .normal)
            customNavBarView.rightButton.setImage(ImageFromViewManager.instance.shareIconColor(color: UIColor.adapterColor("#FFEDDC")), for: .normal)
            customNavBarView.rightButton.setImage(ImageFromViewManager.instance.shareIconColor(color: UIColor.adapterColor("#9F9FA0")), for: .disabled)
            headerView.backgroundColor = UIColor.adapterColor("#0A080B")
            customTableView.backgroundColor = UIColor.adapterColor("#101010")
            commentView.backgroundColor = UIColor.adapterColor("#D8D8D8")
        }
    }

    func showMoreView(_ listModel: CommentListModel) {
        var moreArray: [CommentsMoreType] = [.commentsMoreCopy]

        if SiSYPHEAuth.isSignIn {
            moreArray.append(listModel.userCode == SiSYPHEAuth.userModel?.userCode ? .commentsMoreDelete : .commentsMoreReport)
        }

        if mainInfo.refId != "-1" {
            if listModel.auditStatus == .success {
                moreArray.insert(.commentsMoreShare, at: 0)
            } else {
                moreArray.insert(.commentsMoreNotShare, at: 0)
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
                    CommonAlertView.exp_textFieldShow("\(model.content)", nil, "取消", "提交", "举报原因(选填)", { comfirm, text in
                        if comfirm {
                            self.viewModel.reportComment(listModel.commentCode, model.code, "\(model.content):\(text ?? "")")
                        }
                    })
                }

            } else if let model = model as? QCommtentMoreModel { // 删除等
                if model.type == .commentsMoreShare {
                    // 入口测试
//                    let shareView = UGCCommendShareKit()
                    let shareView = SingleCommentShareKit()
                    shareView.singleShareViewLayout()
                    shareView.appCommentMainDTO = self.mainInfo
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
    func moreButtonAction(listModel: CommentListModel, indexPath: IndexPath) {
        self.showMoreView(listModel)
        if indexPath.section == 0 {
            let clickParams = ["pageIndex": indexPath.row] as [String: Any]
            Tracker.track(event: SysAnalyticsCommentDetailEventName.clickCommentDetailMore.rawValue, properties: clickParams)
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
}

extension CommentListVC: UITableViewDataSource, UITableViewDelegate {
    func numberOfSections(in tableView: UITableView) -> Int {
        if mainInfo.refId == nil {
            customNavBarView.rightButton.isEnabled = false
            return 0
        }
        return 1
    }

    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        if mainInfo.refId == nil { // 无主信息
            return 0
        }

        if commentList.count == 0 && viewModel.isLoadNoData == true {
            return 1
        }
        return commentList.count
    }

    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        if commentList.count == 0 {
            let cell = tableView.dequeueReusableCell(withClass: CommetNoDataCell.self)
            cell.type = .all
            cell.refType = refType
            if NetwrokMonitor.shared.status.value == .reachable {
                cell.topIMG.isHidden = false
                cell.emptyIMG.isHidden = false
                cell.emptyLbl.isHidden = false
            } else {
                cell.topIMG.isHidden = true
                cell.emptyIMG.isHidden = true
                cell.emptyLbl.isHidden = true
            }
            return cell
        }

        var topStr = ""
        var modelArray = [CommentListModel]()

        topStr = "全部" + getTitleName()
        modelArray = commentList
        if indexPath.row == 0 { // 头部第一个cell
            let cell = tableView.dequeueReusableCell(withClass: CommentListTopCell.self)
            cell.moduleView.openActionBlock = {
                tableView.reloadData()
            }
            let listModel = modelArray[indexPath.row]
            cell.model = (listModel, topStr, .all)

            // 点击排序
            cell.sortBlock = { [weak self] type in
                guard let self = self else { return }
                self.sortType = type
                self.refresh()
            }

            cellActionBlock(cell: cell, listModel: listModel, indexPath: indexPath)

            return cell
        } else {
            let listModel = modelArray[indexPath.row]

            if listModel.parentCode != "0" { // 子评论
                let cell = tableView.dequeueReusableCell(withClass: CommentSubListCell.self)
//                cell.moduleView.levelType = .two
                cell.moduleView.openActionBlock = {
                    tableView.reloadData()
                }
                cell.model = (listModel, .all)
                cellSubActionBlock(cell: cell, listModel: listModel, indexPath: indexPath)
                
                let preModel = modelArray[indexPath.row-1]
                cell.moduleView.isFirstSubComment = preModel.parentCode == "0"
                if indexPath.row < modelArray.count-1 {
                    let afterModel = modelArray[indexPath.row+1]
                    cell.moduleView.isLastSubComment = afterModel.parentCode == "0"
                }
                
                return cell
            } else { // 父评论
                let cell = tableView.dequeueReusableCell(withClass: CommentListCell.self)
                cell.moduleView.openActionBlock = {
                    tableView.reloadData()
                }
                cell.model = (listModel, .all)
                cellActionBlock(cell: cell, listModel: listModel, indexPath: indexPath)
                return cell
            }
        }
    }

    /// 设置block回调以及方法
    func cellActionBlock(cell: CommentBaseCell, listModel: CommentListModel, indexPath: IndexPath) {
        cell.moduleView.moreButton.rx.tap.throttle(RxTimeInterval.seconds(1), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            self.moreButtonAction(listModel: listModel, indexPath: indexPath)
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
    func cellSubActionBlock(cell: CommentSubListCell, listModel: CommentListModel, indexPath: IndexPath) {
        cell.moduleView.moreButton.rx.tap.throttle(RxTimeInterval.seconds(1), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            self.moreButtonAction(listModel: listModel, indexPath: indexPath)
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
        if commentList.count == 0 {
            return
        }

        let modelArray = commentList

        let model = modelArray[indexPath.row]
        let name = (model.status == .writeOff) ? model.userCode : model.name
        commentView.active("回复\(name)", model.commentCode)
    }
}

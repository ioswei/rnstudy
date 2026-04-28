//
//  NCCalendarCommentDetailView.swift
//  SISYPHE
//
//  Created by blank on 2023/11/28.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import class RxSwift.MainScheduler
import typealias RxSwift.RxTimeInterval
import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QHeightBottom
import class SiSYPHEBase.BaseCell
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QNotification

import UIKit


private let pageSize: Int = 10 // 分页
private let anchorSize: Int = 5 // 锚点分页

/// 评论详情
class NCCalendarCommentDetailView: QModalView {
    /// 通过某一个评论查看评论详情
    var selectedCommentCode: String? {
        didSet {
            isAnchorPoint = true
        }
    }

    var refType: CommentRefType = .calendar {
        didSet {
            titleLabel.text = QTools.getCommentTitleName(refType) + "详情"
        }
    }

    /// 是否使用锚点,false默认不使用
    var isAnchorPoint: Bool = false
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

    var tempCommentParams: [String] = [String]()
    /// 数据展示列表
    private var allList = [CommentListModel]()
    /// 锚点时，顶部2条数据
    private var topTwoCommentList = [CommentListModel]()
    /// 分段，下面的数据
    private var anchorList = [CommentListModel]()
    /// 头部信息数据
    private var mainInfo = CommentSubjectModel()
    private var detailList = [CommentListModel]()

    private let viewModel = CommentDetailViewModel()

    /// 是否折叠
    var isUnfold: Bool = false
    /// 展示更多的，模型数据
    var hasLoadMoreItem: CommentListModel?
    /// 请求记录。用于第一次锚点请求，当两个请求同时完成后处理
    var requsetRecord = 0

    override init(frame: CGRect) {
        super.init(frame: frame)
        backgroundColor = .xBlack(0.6)
        backViewHeight = NCCalendarCommentSheetView.sheetMaxHeight
    }

    override func layoutSubviews() {
        self.checkAllButton.si.imagePosition(at: .left, space: 12)
        self.backView.si.roundCorners([.topLeft, .topRight], radius: 8)
    }
    
    override func viewLayout() {
        super.viewLayout()
        titleLabel.text = "评论详情"
        titleLabel.font = .xMedium(14)
        titleLabel.textColor = .black
        titleLabel.snp.remakeConstraints { make in
            make.left.equalTo(16)
            make.top.equalTo(17)
        }
        closeButton.isHidden = false
        backView.addSubview(customTableView)
        customTableView.snp.makeConstraints { make in
            make.top.equalTo(titleLabel.snp.bottom).offset(12)
            make.left.right.equalToSuperview()
        }
        backView.addSubview(commentView)
        commentView.snp.makeConstraints { make in
            make.top.equalTo(customTableView.snp.bottom)
            make.left.right.bottom.equalToSuperview()
            make.height.equalTo(NCCalendartInputBoxView.height + QHeightBottom)
        }
        addSubview(coverView)
        coverView.snp.makeConstraints { maker in
            maker.edges.equalToSuperview()
        }
        bindViewModel()
        QNotification.addObserver(self, selector: #selector(baseLoginSucessDataRefresh),
                                  name: SiSYPHEAuth.UserCenterNotificationKey.userLogin.name,
                                  object: nil)
    }

    // MARK: - bindViewModel

    private func bindViewModel() {
        viewModel.mainInfoVariable.asDriver().skip(1).drive(onNext: { [weak self] model in
            guard let self = self else { return }
            self.refType = model.refType
            if self.refType == .winWill {
                self.customTableView.accessibilityValue = kWinWillContentListValue
            } else {
                self.customTableView.accessibilityValue = kContentListValue
            }
//            self.updateIfWinWill()

            self.mainInfo = model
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
//        // 下拉刷新
//        customTableView.si.addInfiniteScrolling { [weak self] in
//            guard let self = self else { return }
//            self.loadMoreData()
//        }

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

        viewModel.totalVariable.asDriver().skip(1).drive(onNext: { [weak self] _ in
            guard let self = self else { return }
            self.customTableView.si.reloadDataWithStyle()
        }).disposed(by: rx.disposeBag)
    }

    // MARK: - QNotification

    ///登录成功后刷新
    @objc public func baseLoginSucessDataRefresh() {
        refresh()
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

    private func scrollToNewCommentCell() {
        if allList.count > 3 {
            let path = IndexPath(row: 0, section: 1)
            customTableView.safeScrollToRow(at: path, at: .top, animated: true)
        }
    }

    private func loadMoreData() {
        if let commentCode = commentCode {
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

    private func likeClick(listModel: CommentListModel, subjectView: CommentModuleView) {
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

    private func showMoreView(_ listModel: CommentListModel, _ isTopCell: Bool) {
        var moreArray: [CommentsMoreType] = [.commentsMoreCopy]

        if SiSYPHEAuth.isSignIn {
            moreArray.append(listModel.userCode == SiSYPHEAuth.userModel?.userCode ? .commentsMoreDelete : .commentsMoreReport)
        }

        // TODO: 这里需要确认

        if mainInfo.refId != "-1" {
            if refType.rawValue == 8 || refType.rawValue == 9 {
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
                    // TODO: 这里需要再次确认
                    // v1.12.0 视频添加到动态列表 增加判断type
                    if let review = self.mainInfo.review, review.reviewType != .video {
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
                    CommonAlertView.exp_show("是否删除该内容？", nil, "取消", "删除") { cancel in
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

    /// 设置block回调以及方法
    private func cellActionBlock(cell: CommentBaseCell, listModel: CommentListModel, indexPath: IndexPath, isTopCell: Bool) {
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

    // MARK: - Lazy

    private lazy var customTableView: UITableView = {
        let view = UITableView(frame: .zero, style: .grouped)
        view.si.tableViewDefault()
        view.separatorStyle = .none
        view.delegate = self
        view.dataSource = self
        view.backgroundColor = .white
        view.accessibilityValue = kContentListValue
        view.register(cellWithClass: NCCalendarCommentDetailCell.self)
        view.register(cellWithClass: NCCalendarCommentNoDataCell.self)        
        view.si.registerHeaderFooterClass(NCCalendarCommentDetailHeaderView.self)
        view.si.registerHeaderFooterClass(UITableViewHeaderFooterView.self)
        if #available(iOS 15.0, *) {
            view.sectionHeaderTopPadding = 0
        }
        view.empty_verticalOffset = 0
        view.contentInset = UIEdgeInsets(top: 0, left: 0,
                                         bottom: 0, right: 0)
        return view
    }()

    private lazy var commentView = NCCalendartInputBoxView().then { maker in
        maker.coverView = self.coverView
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
    
    private lazy var coverView: UIView = {
        let view = UIView()
        view.alpha = 0
        view.backgroundColor = UIColor.clear
        view.rx.anyGesture(.tap(), .swipe(direction: .down), .swipe(direction: .up)).when(.recognized).subscribe(onNext: { [weak self] _ in
            self?.commentView.endEditing(true)
            view.alpha = 0
        }).disposed(by: rx.disposeBag)
        return view
    }()
}

// MARK: - UITableViewDelegate, UITableViewDataSource

extension NCCalendarCommentDetailView: UITableViewDelegate, UITableViewDataSource {
    func numberOfSections(in tableView: UITableView) -> Int {
        return 2
    }

    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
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
            let cell = tableView.dequeueReusableCell(withClass: NCCalendarCommentNoDataCell.self)
            return cell
        }

        if indexPath.section == 0 {
            let cell = tableView.dequeueReusableCell(withClass: NCCalendarCommentDetailCell.self)
            let listModel = detailList[indexPath.section]
            cell.moduleView.openActionBlock = {
                tableView.si.reloadDataWithStyle()
            }
            if listModel.refType == .winWill {
                cell.backgroundColor = UIColor.adapterColor("#0A080B")
            } else {
                cell.backgroundColor = UIColor.white
            }
            cell.model = (listModel, .detail)
            cellActionBlock(cell: cell, listModel: listModel, indexPath: indexPath, isTopCell: true)
            cell.reloadUserHeaderLayout(isParent: true)
            return cell
        } else {
            if isUnfold == true && isAnchorPoint == true { // 有折叠，走折叠逻辑
                if topTwoCommentList.count > 0 { // 头部显示的评论有数据的情况
                    if indexPath.row == 0 {
                        let cell = tableView.dequeueReusableCell(withClass: NCCalendarCommentDetailCell.self)
                        cell.moduleView.openActionBlock = {
                            tableView.si.reloadDataWithStyle()
                        }
                        let listModel = topTwoCommentList[indexPath.row]
                        cell.model = (listModel, .detail)
                        cellActionBlock(cell: cell, listModel: listModel, indexPath: indexPath, isTopCell: false)
                        cell.reloadUserHeaderLayout(isParent: false)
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

                        let cell = tableView.dequeueReusableCell(withClass: NCCalendarCommentDetailCell.self)
                        cell.moduleView.openActionBlock = {
                            //            tableView.reloadRows(at: [indexPath], with: .automatic)
                            tableView.reloadData()
                        }
                        cell.model = (listModel ?? CommentListModel(), .detail)
                        cellActionBlock(cell: cell, listModel: listModel ?? CommentListModel(), indexPath: indexPath, isTopCell: false)
                        cell.reloadUserHeaderLayout(isParent: false)
                        return cell
                    }
                } else { // 头部显示的评论全部被删除
                    if indexPath.row == 0 {
                        let cell = tableView.dequeueReusableCell(withClass: NCCalendarCommentDetailCell.self)
                        cell.moduleView.openActionBlock = {
                            tableView.si.reloadDataWithStyle()
                        }
                        let listModel = anchorList[indexPath.row]
                        cell.model = (listModel, .detail)
                        cellActionBlock(cell: cell, listModel: listModel, indexPath: indexPath, isTopCell: false)

                        /// 显示加载更多的按钮
                        hasLoadMoreItem?.hasLoadMore = false
                        listModel.hasLoadMore = true
                        hasLoadMoreItem = listModel
                        cell.reloadUserHeaderLayout(isParent: false)
                        return cell
                    } else {
                        let cell = tableView.dequeueReusableCell(withClass: NCCalendarCommentDetailCell.self)
                        cell.moduleView.openActionBlock = {
                            //            tableView.reloadRows(at: [indexPath], with: .automatic)
                            tableView.si.reloadDataWithStyle()
                        }
                        let listModel = anchorList[indexPath.row]
                        cell.model = (listModel, .detail)
                        cellActionBlock(cell: cell, listModel: listModel, indexPath: indexPath, isTopCell: false)
                        cell.reloadUserHeaderLayout(isParent: false)
                        return cell
                    }
                }
            } else { // 没有折叠，走正常加载逻辑
                let cell = tableView.dequeueReusableCell(withClass: NCCalendarCommentDetailCell.self)
                cell.moduleView.openActionBlock = {
                    //            tableView.reloadRows(at: [indexPath], with: .automatic)
                    tableView.si.reloadDataWithStyle()
                }
                let listModel = allList[indexPath.row]
                cell.model = (listModel, .detail)
                cellActionBlock(cell: cell, listModel: listModel, indexPath: indexPath, isTopCell: false)
                cell.reloadUserHeaderLayout(isParent: false)
                return cell
            }
        }
    }

    func tableView(_ tableView: UITableView, viewForHeaderInSection section: Int) -> UIView? {
        if section == 1 {
            let header = tableView.dequeueReusableHeaderFooterView(withClass: NCCalendarCommentDetailHeaderView.self)
            header.countLabel.text = viewModel.totalVariable.value == 0 ? "" : "(\(viewModel.totalVariable.value))"
            return header
        }
        let header = tableView.dequeueReusableHeaderFooterView(withClass: UITableViewHeaderFooterView.self)
        header.contentView.backgroundColor = .clear
        return header
    }

    func tableView(_ tableView: UITableView, viewForFooterInSection section: Int) -> UIView? {
        let header = tableView.dequeueReusableHeaderFooterView(withClass: UITableViewHeaderFooterView.self)
        header.contentView.backgroundColor = .clear
        return header
    }

    func tableView(_ tableView: UITableView, heightForFooterInSection section: Int) -> CGFloat {
        return 0.01
    }

    func tableView(_ tableView: UITableView, heightForHeaderInSection section: Int) -> CGFloat {
        if section == 1 {
            return NCCalendarCommentDetailHeaderView.height
        }
        return 0.01
    }

    func tableView(_ tableView: UITableView, heightForRowAt indexPath: IndexPath) -> CGFloat {
        if allList.count == 0 && indexPath.section == 1 {
            return NCCalendarCommentSheetView.sheetMaxHeight - NCCalendarCommentDetailHeaderView.height - NCCalendartInputBoxView.height - QHeightBottom - 48
        }
        return UITableView.automaticDimension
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
}

// MARK: - 阅历评论详情Header

class NCCalendarCommentDetailHeaderView: UITableViewHeaderFooterView {
    static let height: CGFloat = 15 + 12 + 8 + 2

    override init(reuseIdentifier: String?) {
        super.init(reuseIdentifier: reuseIdentifier)
        contentView.backgroundColor = .white

        contentView.addSubviews([lineView, titleLbl, countLabel])

        lineView.snp.makeConstraints { make in
            make.left.right.top.equalToSuperview()
            make.height.equalTo(8)
        }

        titleLbl.snp.makeConstraints { make in
            make.top.equalTo(lineView.snp.bottom).offset(12)
            make.left.equalTo(16)
            make.height.equalTo(15)
            make.bottom.equalTo(-2)
        }

        countLabel.snp.makeConstraints { make in
            make.centerY.equalTo(titleLbl)
            make.left.equalTo(titleLbl.snp.right).offset(4)
        }
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    lazy var lineView = UIView().then { view in
        view.backgroundColor = UIColor.adapterColor("#F5F5F5")
    }

    lazy var titleLbl: UILabel = {
        let titleLbl = UILabel()
        titleLbl.textColor = UIColor.black
        titleLbl.font = .xMedium(14)
        titleLbl.text = "全部回复"
        return titleLbl
    }()

    lazy var countLabel: UILabel = {
        let titleLbl = UILabel()
        titleLbl.textColor = .adapterColor("#7A7A7A")
        titleLbl.font = .xRegular(12)
        titleLbl.text = "(999)"
        return titleLbl
    }()
}

// MARK: - 阅历评论详情cell

class NCCalendarCommentDetailCell: CommentListCell {

    override var model: (CommentListModel, CommentListType) {
        didSet {
            toppingLabel.isHidden = model.0.top ? false : true
            editorImageView.isHidden = model.0.adds ? false : true
            if model.0.top == false {
                editorImageView.snp.remakeConstraints { make in
                    make.bottom.equalTo(toppingLabel)
                    make.right.equalTo(0)
                }
            } else {
                editorImageView.snp.remakeConstraints { make in
                    make.bottom.equalTo(toppingLabel)
                    make.right.equalTo(toppingLabel.snp.left).offset(-12)
                }
            }
            if !model.0.showMore {
                moduleView.moreButton.snp.updateConstraints { make in
                    make.bottom.equalTo(-12)
                }
            }
        }
    }
    
    func reloadUserHeaderLayout(isParent: Bool) {
        moduleView.iconView.snp.remakeConstraints { make in
            make.top.equalTo(moduleView.showMoreButton.snp.bottom).offset(isParent ? 0 : 16)
            make.left.equalToSuperview()
            make.width.height.equalTo(36)
        }
    }
    
    override func viewLayout() {
        super.viewLayout()
    
        moduleView.addSubviews([toppingLabel, editorImageView])
        moduleView.nameLabel.snp.remakeConstraints { make in
            make.centerY.equalTo(moduleView.iconView)
            make.left.equalTo(moduleView.iconView.snp.right).offset(12)
            make.height.equalTo(22)
            make.right.lessThanOrEqualTo(editorImageView.snp.left).offset(-12)
        }
        toppingLabel.snp.makeConstraints { make in
            make.centerY.equalTo(moduleView.nameLabel)
            make.right.equalTo(0)
            make.size.equalTo(CGSize(width: 30, height: 16))
        }

        editorImageView.snp.makeConstraints { make in
            make.bottom.equalTo(toppingLabel)
            make.right.equalTo(toppingLabel.snp.left).offset(-12)
        }
        editorImageView.setContentCompressionResistancePriority(.defaultHigh, for: .horizontal)
        moduleView.nameLabel.setContentCompressionResistancePriority(.defaultLow, for: .horizontal)
    }

    // 小编觉得很赞图片
    lazy var editorImageView = UIImageView(image: R.image.find_editor()).then { imageView in
        imageView.contentMode = .scaleToFill
        imageView.clipsToBounds = true
    }

    // 置顶
    lazy var toppingLabel: UILabel = {
        let view = UILabel()
        view.font = .xMedium(10)
        view.textColor = .adapterColor("#046626")
        view.text = "置顶"
        view.backgroundColor = .adapterColor("#EDF4F0")
        view.si.viewRadius(16 / 2)
        view.textAlignment = .center
        return view
    }()
}

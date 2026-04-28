//
//  NCCalendarCommentView.swift
//  SISYPHE
//
//  Created by blank on 2023/11/27.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//


import class RxSwift.MainScheduler
import typealias RxSwift.RxTimeInterval
import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QHeightStatus
import let SiSYPHEBase.QHeightBottom
import class SiSYPHEBase.BaseCell
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QNotification
import typealias SiSYPHEBase.Function
import let SiSYPHEBase.QWidthScreen
import let SiSYPHEBase.kMargin
import UIKit

// MARK: - 阅历评论SheetView

class NCCalendarCommentSheetView: JXBottomSheetView {
    static let sheetMinHeight = QHeightBottom + NCCalendarCommentHeaderView.height + NCCalendartInputBoxView.height - 4 // 56header减去4的偏移量
    static let sheetMaxHeight = QHeightScreen - 93.fit - QHeightStatus
    
    /// 评论列表
    var commentView: NCCalendarCommentView?
    override init(contentView: UIScrollView) {
        super.init(contentView: contentView)
        contentView.bounces = true
        contentView.backgroundColor = .white
        minContentSize = CGSize(width: 0, height: NCCalendarCommentSheetView.sheetMaxHeight)
        addSubview(inputBoxView)
        insertSubview(bgView, at: 0)
        inputBoxView.snp.makeConstraints { make in
            make.left.right.bottom.equalToSuperview()
            make.height.equalTo(NCCalendartInputBoxView.height + QHeightBottom)
        }
        inputBoxView.updateSubFrame()
        bgView.snp.makeConstraints { make in
            make.left.right.bottom.equalToSuperview()
            make.top.equalTo(contentView.snp.bottom)
        }
        
        addSubview(coverView)
        coverView.snp.makeConstraints { maker in
            maker.edges.equalToSuperview()
        }
        
        // 输入框键盘弹起
        inputBoxView.inputBoxBecomeResponderBlock = { [weak self] in
            guard let self = self else { return }
            self.displayMax()
        }
        guard let contentView = contentView as? NCCalendarCommentView else { return }
        commentView = contentView
        
        // 清除输入框文字
        contentView.inputClearBlock = { [weak self] in
            guard let self = self else { return }
            self.inputBoxView.clear()
        }
        
        // 拉起输入框
        contentView.inputFirstResponderBlock = { [weak self] in
            guard let self = self else { return }
            self.inputBoxView.commentTextView.becomeFirstResponder()
        }
        
        // 可以展示输入框
        contentView.inputShowBlock = { [weak self] show in
            guard let self = self else { return }
            self.inputBoxView.isHidden = !show
        }
        
        // 输入框回复操作
        contentView.inputReplayBlock = { [weak self] name, commentCode in
            guard let self = self else { return }
            self.inputBoxView.active("回复\(name)", commentCode)
        }
        
        // 修改显示状态
        contentView.updateDisyplayStateBlock = { [weak self] in
            guard let self = self else { return }
            if self.displayState == .maxDisplay {
                self.displayMinAndScrollToTop()
            } else {
                self.displayMax()
            }
        }
        
        // 输入框添加评论操作
        inputBoxView.textCommentSubject.subscribe(onNext: { event in
            contentView.addComment(event.0, event.1)
        }).disposed(by: rx.disposeBag)
        
        commentView?.si.addInfiniteScrolling { [weak self] in
            guard let `self` = self else { return }
            self.commentView?.updateMoreData()
        }
        
    }
    
    public required init?(coder aDecoder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    /// 修改最小值
    /// - Parameter height: 高度
    func updateSheetMinHeight(height: CGFloat) {
        defaultMininumDisplayHeight = max(Self.sheetMinHeight, height)
        displayMin()
    }
    
    class func initJXBottomSheetView() -> NCCalendarCommentSheetView {
        let contentView = NCCalendarCommentView(frame: .zero, style: .plain)
        let bttomSheetView = NCCalendarCommentSheetView(contentView: contentView)
        bttomSheetView.defaultMininumDisplayHeight = Self.sheetMinHeight
        bttomSheetView.defaultMaxinumDisplayHeight = Self.sheetMaxHeight
        bttomSheetView.displayState = .minDisplay
        return bttomSheetView
    }
    
    /// 输入框
    lazy var inputBoxView: NCCalendartInputBoxView = {
        let view = NCCalendartInputBoxView()
        view.isHidden = true
        view.coverView = self.coverView
        return view
    }()
    
    lazy var bgView: UIView = {
        let view = UIView()
        view.backgroundColor = .white
        return view
    }()
    
    private lazy var coverView: UIView = {
        let view = UIView()
        view.alpha = 0
        view.backgroundColor = UIColor.clear
        view.rx.anyGesture(.tap(), .swipe(direction: .down), .swipe(direction: .up)).when(.recognized).subscribe(onNext: { [weak self] _ in
            self?.inputBoxView.endEditing(true)
            view.alpha = 0
        }).disposed(by: rx.disposeBag)
        return view
    }()
}

// MARK: - 阅历评论列表

class NCCalendarCommentView: UITableView {
    /// 输入框需要显示
    var inputShowBlock: ((Bool) -> Void)?
    
    /// 输入框清除文字
    var inputClearBlock: (() -> Void)?
    
    /// 输入框响应
    var inputFirstResponderBlock: (() -> Void)?
    
    /// 输入框回复
    var inputReplayBlock: ((String, String) -> Void)?
    
    /// 是否可以分享
    var canSharerBlock: ((Bool) -> Void)?
    
    /// 修改bottomsheet显示状态
    var updateDisyplayStateBlock: (() -> Void)?
    
    let viewModel = CommentListViewModel()
    private var mainInfo = CommentSubjectModel()
    var commentList = [CommentListModel]()
    /// 当前评论排序
    private var sortType: CommentListNetType = .normal
    // 是否可以分享
    private var isEnbalShare: Bool = true
    // 外部传过来,是否成为第一响应者
    private var isOutFirstResponder: Bool = false
    private var refType: CommentRefType = .calendar
    
    var refTuple: (String, Int)? {
        didSet {
            if let model = refTuple {
                contentOffset = .zero
                viewModel.getAppCommentMainInfo(model.0, model.1, sortType, true)
                refresh()
            }
        }
    }
    
    public required init?(coder aDecoder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    override init(frame: CGRect, style: UITableView.Style) {
        super.init(frame: frame, style: style)
        contentSize = CGSize(width: contentSize.width, height: NCCalendarCommentSheetView.sheetMaxHeight)
        setUpUI()
        bindViewModel()
        QNotification.addObserver(self, selector: #selector(baseLoginSucessDataRefresh),
                                  name: SiSYPHEAuth.UserCenterNotificationKey.userLogin.name,
                                  object: nil)
    }
    
    // MARK: - setUpUI
    
    private func setUpUI() {
        si.tableViewDefault()
        dataSource = self
        delegate = self
        separatorStyle = .none
        backgroundColor = .white
        layer.maskedCorners = [.layerMaxXMinYCorner, .layerMinXMinYCorner]
        layer.cornerRadius = 8
        register(cellWithClass: NCCalendarCommentCell.self)
        register(cellWithClass: CommentSubListCell.self)
        register(cellWithClass: NCCalendarCommentNoDataCell.self)
        si.registerHeaderFooterClass(NCCalendarCommentHeaderView.self)
    }
    
    // MARK: - bindViewModel
    
    private func bindViewModel() {
        viewModel.mainInfoVariable.asDriver().skip(1).drive(onNext: { [weak self] model in
            guard let self = self else { return }
            self.mainInfo = model
        }).disposed(by: rx.disposeBag)
        viewModel.commentListVariable.asDriver().skip(1).drive(onNext: { [weak self] _ in
            guard let self = self else { return }
            self.commentList = self.viewModel.commentList
            if self.viewModel.pageNum == 1 {
                // 如果是第一页
                let sucess = self.commentList.filter({ $0.auditStatus == .success })
                self.isEnbalShare = sucess.count > 0
            }
            
            self.reloadData()
            DispatchQueue.main.asyncAfter(deadline: DispatchTime.now() + 0.2) {
                self.inputClearBlock?()
                if self.isOutFirstResponder {
                    self.isOutFirstResponder = false
                    self.inputFirstResponderBlock?()
                }
                self.contentInset = UIEdgeInsets(top: 0, left: 0, bottom: NCCalendartInputBoxView.height + QHeightBottom + 10, right: 0)
            }
        }).disposed(by: rx.disposeBag)
        
        viewModel.totalVariable.asDriver().skip(1).drive(onNext: { [weak self] _ in
            guard let self = self else { return }
            self.reloadData()
        }).disposed(by: rx.disposeBag)
        
        viewModel.resultObject.subscribe(onNext: { [weak self] action in
            guard let self = self else { return }
            self.inputShowBlock?(true)
            self.mj_header?.endRefreshing()
            switch action {
            case let .toast(message):
                QToast(message: message)
            case let .refresh(result):
                if let more = result as? Bool {
                    self.mj_footer?.isHidden = more
                    self.si.closeLoading(more)
                }
            case let .next(result):
                if let model = result as? CommentActionModel {
                    switch model.type {
                    case .add:
                        self.safeScrollToRow(at: IndexPath(row: model.insetIndex ?? 0, section: 0), at: .top, animated: false)
                        DispatchQueue.main.asyncAfter(deadline: DispatchTime.now() + 0.2) {
                            self.inputClearBlock?()
                        }
                    default:
                        break
                    }
                }
                
            case .failed:
                self.reloadData()
                self.mj_header?.endRefreshing()
                self.mj_footer?.isHidden = true
            case .lost:
                self.reloadData()
                self.mj_header?.endRefreshing()
                self.mj_footer?.isHidden = true
            default:
                break
            }
            
        }).disposed(by: rx.disposeBag)
    }
    
    // MARK: - QNotification
    
    ///登录成功后刷新
    @objc public func baseLoginSucessDataRefresh() {
        refresh()
    }
    
    // MARK: - Public
    
    func addComment(_ content: String, _ parentCode: String) {
        if let refTuple = refTuple {
            viewModel.addComment(content, parentCode, refTuple.0, refTuple.1)
        }
    }
    
    func updateMoreData() {
        if let model = refTuple {
            viewModel.getCommentList(model.0, model.1, sortType, true, true, true)
        }
    }
    
    // MARK: - Priviate
    
    private func refresh() {
        if let model = refTuple {
            refType = CommentRefType(rawValue: model.1) ?? .article
            viewModel.getCommentList(model.0, model.1, sortType, false, true, true)
            viewModel.getCommentTotalCount(refId: model.0, refType: model.1, true)
        }
    }
    
    /// 点击cell更多按钮事件
    private func moreButtonAction(listModel: CommentListModel, indexPath: IndexPath) {
        showMoreView(listModel)
        if indexPath.section == 0 {
            let clickParams = ["pageIndex": indexPath.row] as [String: Any]
            Tracker.track(event: SysAnalyticsCommentDetailEventName.clickCommentDetailMore.rawValue, properties: clickParams)
        }
    }
    
    private func showMoreView(_ listModel: CommentListModel) {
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
                    CommonAlertView.exp_show("是否删除该内容？", nil, "取消", "删除") { cancel in
                        if cancel {
                            self.viewModel.delComment(listModel.commentCode, listModel.parentCode, showMore: listModel.showMore, refId: self.refTuple?.0 ?? "", refType: self.refTuple?.1 ?? 1)
                        }
                    }
                }
            }
        }
    }
    
    /// 点击cell点赞按钮事件
    private func likeButtonAction(moduleView: CommentBaseModuleView, listModel: CommentListModel) {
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
            viewModel.commentThumbup(listModel.commentCode, 2)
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
            viewModel.commentThumbup(listModel.commentCode, 1)
            listModel.isJudgeLikeAnimation = false
            moduleView.likeAnimationImageView.play { _ in
            }
        }
    }
    
    /// 点击全部回复按钮事件，进入评论详情弹框
    private func replayButtonAction(listModel: CommentListModel) {
        let detailView = NCCalendarCommentDetailView()
        let codes = listModel.commentCode.split(separator: "-")
        detailView.commentCode = "\(codes[0])"
        detailView.show()
        //        let detailVC = CommentDetailVC()
        //        let codes = listModel.commentCode.split(separator: "-")
        //        detailVC.commentCode = "\(codes[0])"
        //        QLink.link(detailVC)
    }
    
    /// 设置block回调以及方法
    private func cellActionBlock(cell: NCCalendarCommentCell, listModel: CommentListModel, indexPath: IndexPath) {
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
    private func cellSubActionBlock(cell: CommentSubListCell, listModel: CommentListModel, indexPath: IndexPath) {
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
    
    deinit {
        QNotification.removeObserver(self)
    }
}

// MARK: - UITableViewDelegate, UITableViewDataSource

extension NCCalendarCommentView: UITableViewDelegate, UITableViewDataSource {
    func numberOfSections(in tableView: UITableView) -> Int {
        return 1
    }
    
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        if commentList.count == 0 {
            return 1
        }
        return commentList.count
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        if commentList.count == 0 {
            let cell = tableView.dequeueReusableCell(withClass: NCCalendarCommentNoDataCell.self)
            return cell
        }
        let model = commentList[indexPath.row]
        if model.parentCode != "0" { // 子评论
            let cell = tableView.dequeueReusableCell(withClass: CommentSubListCell.self)
            cell.moduleView.openActionBlock = {
                tableView.reloadData()
            }
            cell.model = (model, .all)
            cellSubActionBlock(cell: cell, listModel: model, indexPath: indexPath)
            let preModel = commentList[indexPath.row - 1]
            cell.moduleView.isFirstSubComment = preModel.parentCode == "0"
            if indexPath.row < commentList.count - 1 {
                let afterModel = commentList[indexPath.row + 1]
                cell.moduleView.isLastSubComment = afterModel.parentCode == "0"
            }
            if indexPath.row == commentList.count - 1 {
                cell.moduleView.isLastSubComment = true
            }
            
            return cell
        } else { // 父评论
            let cell = tableView.dequeueReusableCell(withClass: NCCalendarCommentCell.self)
            cell.model = (model, .all)
            cell.moduleView.openActionBlock = {
                tableView.reloadData()
            }
            cellActionBlock(cell: cell, listModel: model, indexPath: indexPath)
            return cell
        }
    }
    
    func tableView(_ tableView: UITableView, viewForHeaderInSection section: Int) -> UIView? {
        let header = tableView.dequeueReusableHeaderFooterView(withClass: NCCalendarCommentHeaderView.self)
        header.countLabel.text = viewModel.totalVariable.value == 0 ? "" : "(\(viewModel.totalVariable.value))"
        header.sortBlock = { [weak self] type in
            guard let self = self else { return }
            self.sortType = type
            self.refresh()
        }
        header.tapBlock = { [weak self] in
            guard let self = self else { return }
            self.updateDisyplayStateBlock?()
        }
        return header
    }
    
    func tableView(_ tableView: UITableView, heightForHeaderInSection section: Int) -> CGFloat {
        return NCCalendarCommentHeaderView.height
    }
    
    func tableView(_ tableView: UITableView, heightForRowAt indexPath: IndexPath) -> CGFloat {
        if commentList.count == 0 {
            return NCCalendarCommentSheetView.sheetMaxHeight - NCCalendarCommentHeaderView.height
        }
        return UITableView.automaticDimension
    }
    
    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        if commentList.count == 0 {
            return
        }
        
        let modelArray = commentList
        
        let model = modelArray[indexPath.row]
        let name = (model.status == .writeOff) ? model.userCode : model.name
        inputReplayBlock?(name, model.commentCode)
    }
    
    func scrollViewDidScroll(_ scrollView: UIScrollView) {
        if scrollView.contentOffset.y < 0 {
            scrollView.contentOffset = CGPoint.zero
        }
    }
}

// MARK: - 阅历评论Header

class NCCalendarCommentHeaderView: UITableViewHeaderFooterView {
    static let height = 56.0
    
    /// 点击排序
    var sortBlock: ((CommentListNetType) -> Void)?
    var tapBlock: (() -> Void)?
    
    var selectedButton: UIButton?
    
    override init(reuseIdentifier: String?) {
        super.init(reuseIdentifier: reuseIdentifier)
        contentView.backgroundColor = .white
        
        contentView.addSubview(topView)
        topView.snp.makeConstraints { make in
            make.left.top.bottom.equalToSuperview()
            make.height.equalTo(56)
            make.width.equalTo(QWidthScreen)
        }
        
        topView.addSubviews([titleLbl, countLabel, separateLineView, tapButton, defaultButton, newButton])
        
        titleLbl.snp.makeConstraints { make in
            make.left.equalTo(16)
            make.bottom.equalTo(-12)
        }
        
        countLabel.snp.makeConstraints { make in
            make.centerY.equalTo(titleLbl)
            make.left.equalTo(titleLbl.snp.right).offset(4)
        }
        
        tapButton.snp.makeConstraints { make in
            make.left.right.bottom.top.equalToSuperview()
        }
        
        newButton.snp.makeConstraints { make in
            make.right.equalToSuperview().offset(-6)
            make.width.equalTo(44)
            make.centerY.equalTo(titleLbl)
            make.height.equalTo(20)
        }
        
        defaultButton.snp.makeConstraints { make in
            make.right.equalToSuperview().offset(-50)
            make.width.equalTo(44)
            make.centerY.equalTo(titleLbl)
            make.height.equalTo(20)
        }
        
        separateLineView.snp.makeConstraints { make in
            make.left.equalTo(defaultButton.snp.right)
            make.width.equalTo(0.5)
            make.height.equalTo(12)
            make.centerY.equalTo(titleLbl)
        }
        
        contentView.addSubview(lineView)
        lineView.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 32, height: 4))
            make.centerX.equalToSuperview()
            make.top.equalTo(8)
        }
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    /// 点击事件
    @objc func sortButtonClick(button: UIButton) {
        if button == selectedButton {
            return
        }
        selectedButton?.isSelected = false
        button.isSelected = true
        selectedButton = button
        
        if sortBlock != nil {
            sortBlock!(CommentListNetType(rawValue: button.tag) ?? CommentListNetType.normal)
        }
    }
    
    @objc func tapClick(button: UIButton) {
        tapBlock?()
    }
    
    lazy var lineView = UIView().then { view in
        view.backgroundColor = UIColor.adapterColor("#D8D8D8")
        view.si.viewRadius(4 / 2)
    }
    
    lazy var topView = UIView().then { view in
        view.backgroundColor = UIColor.white
    }
    
    lazy var separateLineView = UIView().then { view in
        view.backgroundColor = UIColor.adapterColor("#B5B5B5")
    }
    
    lazy var titleLbl: UILabel = {
        let titleLbl = UILabel()
        titleLbl.textColor = UIColor.black
        titleLbl.font = .xMedium(14)
        titleLbl.text = "书友回答"
        return titleLbl
    }()
    
    lazy var countLabel: UILabel = {
        let titleLbl = UILabel()
        titleLbl.textColor = .adapterColor("#7A7A7A")
        titleLbl.font = .xRegular(12)
        titleLbl.text = "(999)"
        return titleLbl
    }()
    
    /// 默认按钮
    lazy var defaultButton = UIButton().then { button in
        button.qk.setProperty(font: .xRegular(12), title: "默认", fontColor: .adapterColor("#999999"))
        button.setTitleColor(UIColor.black, for: .selected)
        button.isSelected = true
        button.addTarget(self, action: #selector(sortButtonClick), for: .touchUpInside)
        button.tag = CommentListNetType.normal.rawValue
        selectedButton = button
    }
    
    /// 最新按钮
    lazy var newButton = UIButton().then { button in
        button.qk.setProperty(font: .xRegular(12), title: "最新", fontColor: .adapterColor("#999999"))
        button.setTitleColor(UIColor.black, for: .selected)
        button.addTarget(self, action: #selector(sortButtonClick), for: .touchUpInside)
        button.tag = CommentListNetType.new.rawValue
    }
    
    /// 点击按钮
    lazy var tapButton = UIButton().then { button in
        button.backgroundColor = .clear
        button.addTarget(self, action: #selector(tapClick), for: .touchUpInside)
    }
}

// MARK: - 阅历评论无数据cell

class NCCalendarCommentNoDataCell: UITableViewCell {
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        selectionStyle = .none
        viewLayout()
        backgroundColor = UIColor.clear
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    private func viewLayout() {
        contentView.addSubview(emptyIMG)
        contentView.addSubview(emptyLbl)
        
        emptyIMG.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.bottom.equalTo(emptyLbl.snp.top).offset(-8)
        }
        
        emptyLbl.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.centerY.equalToSuperview()
        }
        emptyIMG.contentMode = .scaleAspectFit
    }
    
    private lazy var emptyIMG: UIImageView = UIImageView(image: R.image.n_c_editor_no_data())
    
    private lazy var emptyLbl: UILabel = {
        let titleLbl = UILabel()
        titleLbl.textColor = UIColor.x7A7A7A
        titleLbl.font = .xRegular(14)
        titleLbl.text = "还没有评论，写下你想说的吧"
        return titleLbl
    }()
}

// MARK: - 阅历评论Cell

class NCCalendarCommentCell: CommentBaseCell {
    /// 点击开更多按钮
    var showMoreBlock: Function? {
        didSet {
            moduleView.showMoreBlock = showMoreBlock
        }
    }
    
    var model: (CommentListModel, CommentListType) = (CommentListModel(), .all) {
        didSet {
            if model.1 == .all { // 处理时间规则
                moduleView.timeLbl.text = QDate.timeTransRule(timeStamp: model.0.createTimeLong)
            } else if model.1 == .detail { // 处理成 年月日
                moduleView.timeLbl.text = QDate.timeTransYearFormat(timeStamp: model.0.createTimeLong)
            }
            moduleView.type = model.1
            moduleView.model = model.0
            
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
                    make.bottom.equalTo(-8)
                }
            }
        }
    }
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        viewLayout()
        backgroundColor = UIColor.clear
        let longPressGes = UILongPressGestureRecognizer(target: self, action: #selector(longPressGestureClick(recognizer:)))
        longPressGes.minimumPressDuration = 0.5
        contentView.addGestureRecognizer(longPressGes)
        moduleView.iconViewTap.require(toFail: longPressGes)
        
        let longPressContentGes = UILongPressGestureRecognizer(target: self, action: #selector(longPressGestureClick(recognizer:)))
        moduleView.contentLabel.addGestureRecognizer(longPressContentGes)
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    @objc func longPressGestureClick(recognizer: UILongPressGestureRecognizer) {
        if recognizer.state == .began {
            moduleView.moreButton.sendActions(for: .touchUpInside)
        }
    }
    
    func viewLayout() {
        selectionStyle = .none
        contentView.addSubview(moduleView)
        moduleView.snp.makeConstraints { make in
            make.left.equalTo(kMargin)
            make.right.equalTo(-kMargin)
            make.top.equalToSuperview()
            make.bottom.equalToSuperview()
        }
        
        moduleView.addSubviews([toppingLabel, editorImageView])
        moduleView.nameLabel.snp.remakeConstraints { make in
            make.top.equalTo(moduleView.iconView.snp.top).offset(4)
            make.left.equalTo(moduleView.iconView.snp.right).offset(12)
            make.height.equalTo(22)
            make.right.lessThanOrEqualTo(editorImageView.snp.left).offset(-12)
        }
        moduleView.contentLabel.snp.remakeConstraints { make in
            make.top.equalTo(moduleView.nameLabel.snp.bottom).offset(4)
            make.left.equalTo(moduleView.nameLabel)
            make.right.equalToSuperview()
        }
        
        moduleView.contentLabel.snp.remakeConstraints { make in
            make.top.equalTo(moduleView.nameLabel.snp.bottom).offset(4)
            make.left.equalTo(moduleView.nameLabel)
            make.right.equalToSuperview()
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

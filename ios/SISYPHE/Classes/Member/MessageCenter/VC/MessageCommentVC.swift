//
//  QMessageCommentVC.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2020/9/17.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//  消息评论

import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QiPhoneX
import let SiSYPHEBase.QHeightScreen
import typealias SiSYPHEBase.Function
import SiSYPHEUrlRoutes

import UIKit
import JXSegmentedView


class MessageCommentVC: SBaseViewController {
    let messageViewModel: MessageVModel = MessageVModel()
    var refreshAllMessageBlock: Function?
    var tempIndexPath: IndexPath?
    
    override func viewDidLoad() {
        super.viewDidLoad()
        self.pageViewName = "评论我的页面"
        viewLayout()
        bindViewModel()
        self.messageViewModel.getCommentOrThumbsUpList(true, true)
    }
    
    override func baseLoginSucessDataRefresh() {
        self.messageViewModel.getCommentOrThumbsUpList(true, true)
    }
    
    // MARK: - system
    
    override func viewWillAppear(_ animated: Bool) {
        super.viewWillAppear(animated)
    }
    
    // MARK: - bindViewModel
    
    func bindViewModel() {
        self.customTableView.si.addPullToRefresh { [weak self] in
            guard let self = self else { return }
            self.messageViewModel.getCommentOrThumbsUpList(true, true)
        }
        self.customTableView.si.addInfiniteScrolling { [weak self] in
            guard let self = self else { return }
            self.messageViewModel.getCommentOrThumbsUpList(false, true)
        }
        self.customTableView.emptyTapBlock = { [weak self] in
            guard let self = self else { return }
            self.messageViewModel.getCommentOrThumbsUpList(true, true)
        }
        self.messageViewModel.resultObject.subscribe(onNext: { [weak self](action) in
            guard let self = self else { return }
            self.customTableView.si.closeLoading()
            switch action {
            case .toast(let message):
                QToast(message: message)
            case .refresh(let result):
                self.customTableView.si.reloadData()
                if let more = result as? Bool {
                    self.customTableView.si.closeLoading(more)
                }
            case .next(let result):
                if let mesageType = result as? MessageCenterResponNextEventType,
                   mesageType == .deleteMessage,
                   let indexPath = self.tempIndexPath {
                    self.deleteMessageUI(index: indexPath)
                }
            case .lost:
                self.customTableView.si.reloadData(.lost)
            case .failed:
                self.customTableView.si.reloadData(.faild)
            default:
                break
            }
        }, onError: nil, onCompleted: nil, onDisposed: nil).disposed(by: rx.disposeBag)

        self.refreshAllMessageBlock = { [weak self] in
            guard let self = self else { return }
            var newMessageModels = [MessageModel]()
            for messageModel in self.messageViewModel.commentDataModels {
                if messageModel.status == 0 {
                    messageModel.status = 1
                }
                newMessageModels.append(messageModel)
            }
            self.messageViewModel.commentDataModels = newMessageModels
            self.customTableView.si.reloadData()
        }
    }
    /// 删除消息
    func deleteMessageUI(index: IndexPath) {
        self.messageViewModel.commentDataModels.remove(at: index.row)
        self.customTableView.si.reloadData()
        if self.messageViewModel.commentDataModels.count <= 0 {
            self.messageViewModel.getCommentOrThumbsUpList(true, true)
        }
    }
    
    // MARK: - viewLayout
    
    func viewLayout() {
        self.isHiddenCustomNavBarView = true
        self.view.backgroundColor = .xFAFAFA
        self.view.addSubview(self.customTableView)
        self.customTableView.snp.makeConstraints { (make) in
            make.edges.equalToSuperview()
        }
    }

    // MARK: - lazy properties
    
    lazy var customTableView: UITableView = {
        let view = UITableView(frame: .zero, style: .plain)
        view.si.tableViewDefault()
        view.separatorStyle = .none
        view.si.bottomView(bottom: QiPhoneX ? 0:20.fit)
        view.delegate = self
        view.dataSource = self
        view.backgroundColor = .xFAFAFA
        view.register(cellWithClass: MessageCommentCell.self)
        view.contentInset = UIEdgeInsets.init(top: 8, left: 0, bottom: QHeightBottom, right: 0)
        return view
    }()
}

extension MessageCommentVC: UITableViewDataSource {

    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return self.messageViewModel.commentDataModels.count
    }

    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withClass: MessageCommentCell.self)
        let commentModel = self.messageViewModel.commentDataModels[indexPath.row]
        cell.backViewMyCommentView.isUserInteractionEnabled = true
        cell.booksDigestView.isUserInteractionEnabled = true
        cell.configModel(model: commentModel)
        cell.personPageClosure = { [weak self] (messageModel, messageCell) in
            guard let self = self else { return }
            let messageId = messageModel.messageId
            let indexPath = self.customTableView.indexPath(for: messageCell)
            if messageId.isEmpty == true || indexPath == nil {
                return
            }
        }
        
        cell.jumpBackCommentBlock = { (type) in
            //已读
            self.messageViewModel.fetchQuerySingleReadMsgByTag(msgModel: commentModel,
                                                               index: indexPath.row,
                                                               messageType: .commentMy)
            if type == .normal {
                if commentModel.appComment.parentDTO.showStatus == 1 {
                    if commentModel.review != nil && !commentModel.show {
                        QToast(message: commentModel.errorMessage)
                    } else {
                        QToast(message: commentModel.appComment.parentDTO.hideReason)
                    }
                    return
                }
                if commentModel.appComment.parentDTO.refType == .blockbuster {
                    /// 重磅发售
                    let toolsVC = ActivitiesToolsVC()
                    toolsVC.pageType = .blockbusterDetail
                    toolsVC.activityToolsId = commentModel.appComment.parentDTO.refId
                    toolsVC.commentCode = commentModel.appComment.parentDTO.commentCode
                    QLink.link(toolsVC)
                } else {
                    let commentDetailVC = CommentDetailVC()
                    commentDetailVC.refType = commentModel.appComment.parentDTO.refType
                    commentDetailVC.commentCode = commentModel.appComment.parentDTO.commentCode
                    QLink.link(commentDetailVC)
                }
            } else {
                if !commentModel.show {
                    QToast(message: commentModel.errorMessage)
                    return
                }
                
                if let review = commentModel.review {
                    if review.reviewType == .video {
                        // 视频
                        //视频详情
                        let detailVC = VideoDetailVC()
                        detailVC.videoId = review.reviewVideo.videoId
                        QLink.link(detailVC)
                        return
                    }
                }
                if let review = commentModel.review {
                    if review.reviewType == .review {
                        routeToURL(SiSYPHEURLPathMap.routeReadBookExtract.rawValue, ["categoryId": review.reviewComment.reviewId, "refType": 8])
                    } else if review.reviewType == .readList {
                        // 阅读书单
                        if !commentModel.show {
                            // 活动结束，不可点击
                            return
                        }
                        routeToURL(SiSYPHEURLPathMap.routeReadBookExtract.rawValue, ["categoryId": review.readBookInfo.reviewId, "refType": CommentRefType.bookList.rawValue])

                    } else if review.reviewType == .readDynamic {
                        // 阅读状态
                        if !commentModel.show {
                            // 活动结束，不可点击
                            return
                        }
                        routeToURL(SiSYPHEURLPathMap.routeReadBookExtract.rawValue, ["categoryId": review.readTrendsInfo.reviewId, "refType": CommentRefType.readMonth.rawValue])

                    } else {
                        routeToURL(SiSYPHEURLPathMap.routeReadBookExtract.rawValue, ["categoryId": review.reviewAbstract.reviewId, "refType": 9])
                    }
                }
                
//                let vc = ReviewDetailVC()
//                if let review = commentModel.review {
//                    if review.reviewType == .review {
//                        vc.refTuple = (review.reviewComment.reviewId, 8)
//                    } else if review.reviewType == .readList {
//                        // 阅读书单
//                        if !commentModel.show {
//                            // 活动结束，不可点击
//                            return
//                        }
//                        vc.refTuple = (review.readBookInfo.reviewId, CommentRefType.bookList.rawValue)
//                    } else if review.reviewType == .readDynamic {
//                        // 阅读状态
//                        if !commentModel.show {
//                            // 活动结束，不可点击
//                            return
//                        }
//                        vc.refTuple = (review.readTrendsInfo.reviewId, CommentRefType.readMonth.rawValue)
//                    } else {
//                        vc.refTuple = (review.reviewAbstract.reviewId, 9)
//                    }
//                    QLink.link(vc)
//                }
            }
            
            //埋点
            let clickParams = ["index": indexPath.row, "type": commentModel.tag.rawValue] as [String: Any]
            Tracker.track(event: SysAnalyticMessageEventName.clickMessageList.rawValue, properties: clickParams)
        }
        return cell
    }
}

// MARK: - JXSegmentedListContainerViewListDelegate

extension MessageCommentVC: JXSegmentedListContainerViewListDelegate {
    func listView() -> UIView {
        return view
    }
}

// MARK: - UITableViewDelegate

extension MessageCommentVC: UITableViewDelegate {
    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        tableView.deselectRow(at: indexPath, animated: true)
        let commentModel = self.messageViewModel.commentDataModels[indexPath.row]

        //已读
        self.messageViewModel.fetchQuerySingleReadMsgByTag(msgModel: commentModel,
                                                           index: indexPath.row,
                                                           messageType: .commentMy)
        if commentModel.appComment.showStatus == 1 {
            QToast(message: commentModel.appComment.hideReason)
            return
        } else {
            // 阅读书单/阅读动态
            if commentModel.review?.reviewType == .readList || commentModel.review?.reviewType == .readDynamic {
                if !commentModel.show {
                    // 活动结束，不可点击
                    return
                }
            }
            
            
            if commentModel.appComment.refType == .blockbuster {
                /// 重磅发售
                let toolsVC = ActivitiesToolsVC()
                toolsVC.pageType = .blockbusterDetail
                toolsVC.activityToolsId = commentModel.appComment.refId
                toolsVC.commentCode = commentModel.appComment.commentCode
                QLink.link(toolsVC)
            } else {
                let commentDetailVC = CommentDetailVC()
                commentDetailVC.refType = commentModel.appComment.refType
                commentDetailVC.commentCode = commentModel.appComment.commentCode
                QLink.link(commentDetailVC)
            }
        }
        //埋点
        let clickParams = ["index": indexPath.row, "type": commentModel.tag.rawValue] as [String: Any]
        Tracker.track(event: SysAnalyticMessageEventName.clickMessageList.rawValue, properties: clickParams)
    }
    //侧滑删除
    func tableView(_ tableView: UITableView, commit editingStyle: UITableViewCell.EditingStyle, forRowAt indexPath: IndexPath) {
        self.tempIndexPath = indexPath
        let model = self.messageViewModel.commentDataModels [indexPath.row]
        self.messageViewModel.deleteMessage(model.messageId)
    }
    func tableView(_ tableView: UITableView, editingStyleForRowAt indexPath: IndexPath) -> UITableViewCell.EditingStyle {
        return .delete
    }
    func tableView(_ tableView: UITableView, titleForDeleteConfirmationButtonForRowAt indexPath: IndexPath) -> String? {
        return "删除"
    }
    //设置进入编辑状态时，Cell不会缩进
    func tableView(_ tableView: UITableView, shouldIndentWhileEditingRowAt indexPath: IndexPath) -> Bool {
        return true
    }
    func tableView(_ tableView: UITableView, trailingSwipeActionsConfigurationForRowAt indexPath: IndexPath) -> UISwipeActionsConfiguration? {
        let action = UIContextualAction(style: .normal, title: "删除") {
            action, view, completionHandler in
            tableView.dataSource?.tableView?(tableView, commit: .delete, forRowAt: indexPath)
        }
        action.backgroundColor = .xE91331
        let configuration = UISwipeActionsConfiguration(actions: [action])
        return configuration
    }
}

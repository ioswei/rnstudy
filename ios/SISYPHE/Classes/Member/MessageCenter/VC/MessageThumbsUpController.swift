//
//  MessageThumbsUpController.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2020/12/22.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QHeightScreen
import typealias SiSYPHEBase.Function
import SiSYPHEUrlRoutes

import UIKit
import JXSegmentedView


class MessageThumbsUpController: SBaseViewController {
    
    let messageViewModel: MessageVModel = MessageVModel()
    var refreshAllMessageBlock: Function?
    var tempIndexPath: IndexPath?
    
    override func viewDidLoad() {
        super.viewDidLoad()
        self.pageViewName = "点赞我的页面"
        self.viewLayout()
        self.bindViewModel()
        self.messageViewModel.getCommentOrThumbsUpList(true, false)
    }
    
    override func baseLoginSucessDataRefresh() {
        self.messageViewModel.getCommentOrThumbsUpList(true, false)
    }
    
    override func viewWillAppear(_ animated: Bool) {
        super.viewWillAppear(animated)
    }

    override func viewWillDisappear(_ animated: Bool) {
        super.viewWillDisappear(animated)
    }
    
    // MARK: - bindViewModel
    
    func bindViewModel() {
        self.tableView.si.addPullToRefresh { [weak self] in
            guard let self = self else { return }
            self.messageViewModel.getCommentOrThumbsUpList(true, false)
        }
        self.tableView.si.addInfiniteScrolling { [weak self] in
            guard let self = self else { return }
            self.messageViewModel.getCommentOrThumbsUpList(false, false)
        }
        self.tableView.emptyTapBlock = { [weak self] in
            guard let self = self else { return }
            self.messageViewModel.getCommentOrThumbsUpList(true, false)
        }
        self.messageViewModel.resultObject.subscribe(onNext: { [weak self](action) in
            guard let self = self else { return }
            self.tableView.si.closeLoading()
            switch action {
            case .toast(let message):
                QToast(message: message)
            case .refresh(let result):
                self.tableView.si.reloadData()
                if let more = result as? Bool {
                    self.tableView.si.closeLoading(more)
                }
            case .next(let result):
                if let mesageType = result as? MessageCenterResponNextEventType,
                   mesageType == .deleteMessage,
                   let indexPath = self.tempIndexPath {
                    self.deleteMessageUI(index: indexPath)
                }
                if let mesageType = result as? MessageCenterResponNextEventType,
                   mesageType == .readMessage {
                    self.refreshAllMessageBlock?()
                }
            case .lost:
                self.tableView.si.reloadData(.lost)
            case .failed:
                self.tableView.si.reloadData(.faild)
             default:
                break
            }
        }, onError: nil, onCompleted: nil, onDisposed: nil).disposed(by: rx.disposeBag)
        
        self.refreshAllMessageBlock = { [weak self] in
            guard let self = self else { return }
            var newMessageModels = [MessageModel]()
            for messageModel in self.messageViewModel.thumbsUpDataModels {
                if messageModel.status == 0 {
                    messageModel.status = 1
                }
                newMessageModels.append(messageModel)
            }
            self.messageViewModel.thumbsUpDataModels = newMessageModels
            self.tableView.si.reloadData()
        }
    }
    /// 删除消息
    func deleteMessageUI(index: IndexPath) {
        self.messageViewModel.thumbsUpDataModels.remove(at: index.row)
        self.tableView.si.reloadData()
        if self.messageViewModel.thumbsUpDataModels.count <= 0 {
            self.messageViewModel.getCommentOrThumbsUpList(true, false)
        }
    }
    
    // MARK: - viewLayout
    
    func viewLayout() {
        self.customTitle = "点赞我的"
        self.isHiddenCustomNavBarView = true
        self.view.backgroundColor = .xFAFAFA
        self.view.addSubview(self.tableView)
        self.tableView.snp.makeConstraints { (maker) in
            maker.edges.equalToSuperview()
        }
    }
    
    // MARK: - lazy properties
    
    lazy var tableView: UITableView = {
        let view = UITableView(frame: .zero, style: .plain)
        view.si.tableViewDefault()
        view.delegate = self
        view.dataSource = self
        view.separatorStyle = .none
        view.backgroundColor = .xFAFAFA
        view.contentInset = UIEdgeInsets.init(top: 8, left: 0, bottom: QHeightBottom, right: 0)
        view.register(cellWithClass: MessageCommentCell.self)
        view.accessibilityValue =  kContentListValue
        
        return view
    }()
}

//MARK: - UITableViewDataSource

extension MessageThumbsUpController: UITableViewDataSource {
    
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return self.messageViewModel.thumbsUpDataModels.count
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withClass: MessageCommentCell.self)
        let thumbsUpModel = self.messageViewModel.thumbsUpDataModels[indexPath.row]
        cell.backViewMyCommentView.isUserInteractionEnabled = false
        cell.booksDigestView.isUserInteractionEnabled = false
        cell.isThumb = true
        cell.configModel(model: thumbsUpModel)
        cell.personPageClosure = { [weak self] (messageModel,messageCell) in
            guard let self = self else { return }
            let messageId = messageModel.messageId
            let indexPath = self.tableView.indexPath(for: messageCell)
            if messageId.isEmpty == true || indexPath == nil {
                return
            }
            
        }
        return cell
    }
}

//MARK: - JXSegmentedListContainerViewListDelegate

extension MessageThumbsUpController: JXSegmentedListContainerViewListDelegate {
    func listView() -> UIView {
        return view
    }
}

//MARK: - JXSegmentedListContainerViewListDelegate

extension MessageThumbsUpController: UITableViewDelegate {
    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        let thumbsUpModel = self.messageViewModel.thumbsUpDataModels[indexPath.row]
        //已读
        self.messageViewModel.fetchQuerySingleReadMsgByTag(msgModel:
                                                            thumbsUpModel,
                                                           index: indexPath.row,
                                                           messageType: .thubmsUpMy)
        
        if thumbsUpModel.linkType == .ACTIVITY_LINK {
            /// 活动链接
            if !thumbsUpModel.show {
                QToast(message: thumbsUpModel.appComment.hideReason)
                return
            }
            let jumpType = thumbsUpModel.linkType
            
            jumpType.linkJump(name: "评论与点赞", skipValue: thumbsUpModel.url ?? "", subSkipType: thumbsUpModel.subSkipType, pageName: "评论与点赞")
            return
        }
        
        if let review = thumbsUpModel.review {
            if !thumbsUpModel.show {
                QToast(message: thumbsUpModel.errorMessage)
                return
            }
            
            // 阅读书单/阅读动态
            if review.reviewType == .readList || review.reviewType == .readDynamic {
                if !thumbsUpModel.show {
                    // 活动结束，不可点击
                    return
                } else {
                    var reviewId = ""
                    var refType = CommentRefType.bookList
                    
                    if review.reviewType == .readList {
                        reviewId = review.readBookInfo.reviewId
                        refType = CommentRefType.bookList
                    } else {
                        reviewId = review.readTrendsInfo.reviewId
                        refType = CommentRefType.readMonth
                    }
                    routeToURL(SiSYPHEURLPathMap.routeReadBookExtract.rawValue, ["categoryId": reviewId, "refType": refType, "commentSourceFrom": "评论与赞"])
                }
            } else if review.reviewType == .video{
                //视频详情
                let detailVC = VideoDetailVC()
                detailVC.videoId = review.reviewVideo.videoId
                QLink.link(detailVC)
            } else {
                if review.reviewType == .review {
                    routeToURL(SiSYPHEURLPathMap.routeReadBookExtract.rawValue, ["categoryId": review.reviewComment.reviewId, "refType": 8])
                } else {
                    routeToURL(SiSYPHEURLPathMap.routeReadBookExtract.rawValue, ["categoryId": review.reviewAbstract.reviewId, "refType": 9])
                }
            }
            
        } else {
            if thumbsUpModel.appComment.showStatus == 1 {
                QToast(message: thumbsUpModel.appComment.hideReason)
                return
            }
            
            if thumbsUpModel.appComment.refType == .blockbuster {
                /// 重磅发售
                let toolsVC = ActivitiesToolsVC()
                toolsVC.pageType = .blockbusterDetail
                toolsVC.activityToolsId = thumbsUpModel.appComment.refId
                toolsVC.commentCode = thumbsUpModel.appComment.commentCode
                QLink.link(toolsVC)
            } else {
                let commentDetailVC = CommentDetailVC()
                commentDetailVC.refType = thumbsUpModel.commentThumbup.refType
                commentDetailVC.commentCode = thumbsUpModel.commentThumbup.commentCode
                QLink.link(commentDetailVC)
            }
        }
        //埋点
        let clickParams = ["index": indexPath.row, "type": thumbsUpModel.tag.rawValue] as [String: Any]
        Tracker.track(event: SysAnalyticMessageEventName.clickMessageList.rawValue, properties: clickParams)
    }
    //侧滑删除
    func tableView(_ tableView: UITableView, commit editingStyle: UITableViewCell.EditingStyle, forRowAt indexPath: IndexPath) {
        self.tempIndexPath = indexPath
        let model = self.messageViewModel.thumbsUpDataModels[indexPath.row]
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


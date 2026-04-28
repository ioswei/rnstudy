//
//  MessageCenterController.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2020/12/22.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QNotification
import let SiSYPHEBase.QWidthScreen
import SiSYPHEUrlRoutes
import SiSYPHEUIKit
import UIKit

class MessageCenterController: SBaseViewController {
    let messageViewModel = MessageVModel()

    private var readMsgType: MessageCenterHeaderType = .unknown

    override func viewDidLoad() {
        super.viewDidLoad()
        self.pageViewName = "消息首页"
        self.viewLayout()
        self.bindModel()
    }

    // MARK: - system

    override func viewWillAppear(_ animated: Bool) {
        super.viewWillAppear(animated)

        if self.readMsgType == .unknown {
            self.refreshMessageCount()
        } else {
            var tagList: [Int] = []
            if self.readMsgType == .notification {
                tagList = [MessageType.system.rawValue, MessageType.member.rawValue]
            } else if self.readMsgType == .orderInfo {
                tagList = [MessageType.order.rawValue]
            } else if self.readMsgType == .comment {
                tagList = [MessageType.commentMy.rawValue, MessageType.thubmsUpMy.rawValue]
            } 
            self.messageViewModel.fetchBlockAllReadMsgByTag(tagList: tagList) { _ in
                self.messageViewModel.queryMsgCount(tagList)
            }
        }
    }

    // MARK: - viewLayout

    private func viewLayout() {
        self.customTitle = "消息"
        self.view.backgroundColor = .white
        self.customNavBarView.backgroundColor = .white

        /// 导航
        customNavBarView.addSubview(customNav)
        customNav.snp.makeConstraints { make in
            make.bottom.left.right.equalToSuperview()
            make.height.equalTo(44)
        }

        self.view.addSubview(self.tableView)
        self.tableView.snp.makeConstraints { maker in
            maker.leading.trailing.bottom.equalToSuperview()
            maker.top.equalTo(customNavBarView.snp.bottom)
        }
    }

    // MARK: - bindModel
    
    private func bindModel() {
        self.tableView.si.addPullToRefresh { [weak self] in
            guard let self = self else { return }
            self.refresh()
            self.refreshMessageCount()
        }
        
        self.tableView.si.addInfiniteScrolling { [weak self] in
            guard let self = self else { return }
            self.messageViewModel.getNoticeList(false, [MessageType.official.rawValue], false)
        }

        self.tableView.emptyTapBlock = { [weak self] in
            guard let self = self else { return }
            self.refresh()
            self.refreshMessageCount()
        }
        
        self.messageViewModel.resultObject.subscribe(onNext: { [weak self] action in
            guard let self = self else { return }
            switch action {
            case let .toast(message):
                QToast(message: message)
            case .refresh(let result):
                self.tableView.si.reloadData(.empty, UIImage.init(named: "no_contentList"))
                self.tableView.si.closeLoading()
                if let more = result as? Bool {
                    self.tableView.si.closeLoading(more)
                }
            case .lost:
                self.tableView.si.closeLoading()
                self.tableView.si.reloadData(.lost)
            case .failed:
                self.tableView.si.closeLoading()
                self.tableView.si.reloadData(.faild)
            case let .next(result):
                if let type = result as? MessageCenterResponNextEventType {
                    if type == .readMessage {
                        self.refresh()
                        self.refreshMessageCount()
                    }
                }
            default:
                break
            }
        }).disposed(by: self.rx.disposeBag)
        self.refresh()

//        self.messageViewModel.refreshObject.subscribe(onNext: { [weak self] sender in
//            guard let self = self,
//                  let row = sender as? Int else { return }
//            self.tableView.deleteRows(at: [IndexPath(row: (self.isOfficial ? row+1 : row), section: 0)], with: .automatic)
//        }).disposed(by: self.rx.disposeBag)
    }

    // MARK: - Method

    override func baseLoginSucessDataRefresh() {
        self.refresh()
    }

    private func refresh() {
        self.messageViewModel.getNoticeList(true, [MessageType.official.rawValue], false)
    }

    private func refreshMessageCount() {
        // 通知消息(.official, .member, .system),
        // 订单消息(.order),
        // 评论与赞(.commentMy,.thubmsUpMy),
        let tagList = [MessageType.official.rawValue,
                       MessageType.member.rawValue,
                       MessageType.system.rawValue,
                       MessageType.order.rawValue,
                       MessageType.commentMy.rawValue,
                       MessageType.thubmsUpMy.rawValue]
        self.messageViewModel.queryMsgCount(tagList)
    }

    override func rightAction() {
        // 埋点
        Tracker.track(event: SysAnalyticMessageEventName.clickMessageCenterAllRead.rawValue)
        if UnreadManager.instance.unreadCount.value > 0 {
            self.showAlert(title: "确认标记所有消息为已读？", message: nil, buttonTitles: ["取消", "确认"], highlightedButtonIndex: 1) { index in
                if index == 1 {
                    let tagList = [MessageType.official.rawValue,
                                   MessageType.member.rawValue,
                                   MessageType.system.rawValue,
                                   MessageType.order.rawValue,
                                   MessageType.commentMy.rawValue,
                                   MessageType.thubmsUpMy.rawValue,
                                   MessageType.followMy.rawValue]
                    self.messageViewModel.fetchQueryAllReadMsgByTag(tagList: tagList)
                }
            }
        } else {
            self.view.makeToast("暂无任何未读消息")
        }
    }

    deinit {
        QNotification.removeObserver(self)
    }

    // MARK: - lazy properties

    private lazy var tableView: UITableView = {
        let tableView = UITableView(frame: .zero, style: .plain)
        tableView.si.tableViewDefault()
        tableView.backgroundColor = .xFAFAFA
        tableView.separatorStyle = .none
        tableView.contentInset = UIEdgeInsets(top: 0, left: 0, bottom: QHeightBottom, right: 0)
        tableView.register(cellWithClass: SIMessageCenterCell.self)
        tableView.register(headerFooterViewClassWith: MessageCenterSectionHeaderView.self)
        tableView.dataSource = self
        tableView.delegate = self
        tableView.empty_verticalOffset = 0
        return tableView
    }()

    /// 导航栏
    private lazy var customNav = SINavigationBar().then { navBar in
        navBar.title = "消息"
        navBar.titleColor = .color_text_icon_black_1
        navBar.backgroundColor = .white
        navBar.addLeftButton(barButton: leftButton) { [weak self] in
            guard let `self` = self else { return }
            /// 返回上页
            self.leftAction()
        }
        navBar.addRightButton(barButton: rightButton) { [weak self] in
            guard let `self` = self else { return }
            self.rightAction()
        }
    }

    /// 返回按钮
    private lazy var leftButton = SIBarButton(image: UIImage.kitIcon(.arrow_left))

    /// 标记已读
    private lazy var rightButton = SIBarButton(title: "标为已读", font: .font_label_02_400(), color: .color_text_icon_black_2)
}

extension MessageCenterController: UITableViewDataSource, UITableViewDelegate {
    func numberOfSections(in tableView: UITableView) -> Int {
        return 1
    }

    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return messageViewModel.dataModels.count
    }

    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withClass: SIMessageCenterCell.self)
        let model = messageViewModel.dataModels[indexPath.row]
        cell.configModel(model: model)
        return cell
    }

    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        let model = self.messageViewModel.dataModels[indexPath.row]
        QPageLink.skip(type: model.linkType, skipValue: model.url, skipName: model.title ?? model.localLitle)
        //已读
        self.messageViewModel.fetchQuerySingleReadMsgByTag(msgModel: model,
                                                           index: indexPath.row,
                                                           messageType: model.tag)
        //埋点
        let clickParams = ["index": indexPath.row, "type": model.tag.rawValue] as [String: Any]
        Tracker.track(event: SysAnalyticMessageEventName.clickMessageList.rawValue, properties: clickParams)
    }

    func tableView(_ tableView: UITableView, viewForHeaderInSection section: Int) -> UIView? {
        let header = tableView.dequeueReusableHeaderFooterView(withClass: MessageCenterSectionHeaderView.self)
        header.itemsView.tagCounts = messageViewModel.tagCounts
        header.configModel(unReadNumber: messageViewModel.fetchQueryMessageCuont(tagList: [.official]))
        header.itemsView.functionBlock = { [weak self] params in
            if let type = params as? Int {
                let messageType = MessageCenterHeaderType(rawValue: type)
                if let messageType = messageType {
                    self?.readMsgType = messageType
                }
                switch messageType {
                case .notification:
                    routeToURL(SiSYPHEURLPathMap.routeMessageNotice.rawValue)
                case .orderInfo:
                    routeToURL(SiSYPHEURLPathMap.routeMessageNotice.rawValue, ["style": 2])
                    // 埋点
                    Tracker.track(event: SysAnalyticMessageEventName.clickMessageCenterOrder.rawValue)
                case .comment:
                    // 点赞我与评论我
                    let commentVC = MessageCommentController()
                    self?.navigationController?.pushViewController(commentVC)
                    // 埋点
                    Tracker.track(event: SysAnalyticMessageEventName.clickMessageCenterComment.rawValue)
                default:
                    break
                }
            }
        }
        return header
    }

    func tableView(_ tableView: UITableView, heightForHeaderInSection section: Int) -> CGFloat {
        return MessageCenterSectionHeaderView.height
    }
}

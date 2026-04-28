//
//  MessageNoticeController.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2020/12/22.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QiPhoneX
import let SiSYPHEBase.QHeightScreen
import UIKit
import JXSegmentedView


class MessageNoticeController: SBaseViewController {
    
    let messageViewModel = MessageVModel()
    var tagList = [MessageType.system.rawValue, MessageType.member.rawValue]
    var tempIndexPath: IndexPath?
    override func viewDidLoad() {
        super.viewDidLoad()
        viewLayout()
        bindViewModel()
        self.messageViewModel.getNoticeList(true, tagList)
        if MessageType.init(rawValue: tagList.first ?? 0) == MessageType.system {
            self.pageViewName = "通知页"
        } else if MessageType.init(rawValue: tagList.first ?? 0) == MessageType.order  {
            self.pageViewName = "订单消息页"
        } else if MessageType.init(rawValue: tagList.first ?? 0) == MessageType.official  {
            self.pageViewName = "官方消息页"
        }
        
    }
    
    
    override func baseLoginSucessDataRefresh() {
        self.messageViewModel.getNoticeList(true, tagList)
    }
    
    override func viewWillDisappear(_ animated: Bool) {
        super.viewWillDisappear(animated)
    }
    // MARK: - system
    override func viewWillAppear(_ animated: Bool) {
        super.viewWillAppear(animated)
        self.messageViewModel.queryMsgCount(self.tagList)
    }
    
    // MARK: - bindViewModel
    func bindViewModel() {
        self.customTableView.si.addPullToRefresh { [weak self] in
            guard let self = self else { return }
            self.messageViewModel.getNoticeList(true, self.tagList)
        }
        self.customTableView.si.addInfiniteScrolling { [weak self] in
            guard let self = self else { return }
            self.messageViewModel.getNoticeList(false, self.tagList)
        }
        self.customTableView.emptyTapBlock = { [weak self] in
            guard let self = self else { return }
            self.messageViewModel.getNoticeList(true, self.tagList)
        }
        self.messageViewModel.resultObject.subscribe(onNext: { [weak self] (action) in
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
                   mesageType == .readMessage {
                    self.viewWillAppear(true)
                    var newMessageModels = [MessageModel]()
                    for messageModel in self.messageViewModel.dataModels {
                        if messageModel.status == 0 {
                            messageModel.status = 1
                        }
                        newMessageModels.append(messageModel)
                    }
                    self.messageViewModel.dataModels = newMessageModels
                    self.customTableView.si.reloadDataWithStyle()
                }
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
    }
    /// 删除消息
    func deleteMessageUI(index: IndexPath) {
        if index.row < messageViewModel.dataModels.count {
            self.messageViewModel.dataModels.remove(at: index.row)
        }
        
        self.customTableView.si.reloadDataWithStyle()
        if self.messageViewModel.dataModels.count <= 0 {
            self.messageViewModel.getNoticeList(true, self.tagList)
        }
    }
    // MARK: - viewLayout
    func viewLayout() {
        switch MessageType.init(rawValue: self.tagList.first ?? 7) {
        case .official:
            self.customTitle = "官方消息"
        case .order:
            self.customTitle = "订单消息"
        default:
            self.customTitle = "通知"
        }
        self.view.backgroundColor = .xFAFAFA
        self.view.addSubview(self.customTableView)
        self.customTableView.snp.makeConstraints { maker in
            maker.leading.trailing.bottom.equalToSuperview()
            maker.top.equalTo(self.customNavBarView.snp.bottom)
        }
    }
    
    lazy var customTableView = UITableView().then { tableView in
        tableView.si.tableViewDefault()
        tableView.backgroundColor = .xFAFAFA
        tableView.separatorStyle = .none
        tableView.si.bottomView(bottom: QiPhoneX ? QHeightBottom : 20.fit)
        tableView.contentInset = UIEdgeInsets(top: 16, left: 0, bottom: QHeightBottom, right: 0)
        tableView.register(cellWithClass: MessageCell.self)
        tableView.dataSource = self
        tableView.delegate = self
    }
    
}

extension MessageNoticeController: UITableViewDataSource {
    
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return self.messageViewModel.dataModels.count
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withClass: MessageCell.self)
        let model = self.messageViewModel.dataModels[indexPath.row]
        cell.configModel(model: model)
        return cell
    }
}

// MARK: - JXSegmentedListContainerViewListDelegate
extension MessageNoticeController: JXSegmentedListContainerViewListDelegate {
    func listView() -> UIView {
        return view
    }
}

// MARK: - UITableViewDelegate
extension MessageNoticeController: UITableViewDelegate {
    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        let model = self.messageViewModel.dataModels[indexPath.row]
        QPageLink.skip(type: model.linkType, skipValue: model.url, skipName: model.title ?? model.localLitle)
        //已读
        self.messageViewModel.fetchQuerySingleReadMsgByTag(msgModel: model,
                                                           index: indexPath.row,
                                                           messageType: model.tag)
        if model.tag == .order {
            let clickParams = ["messageId": model.messageId, "index": indexPath.row] as [String: Any]
            Tracker.track(event: SysAnalyticsWinWillEventName.xxforder_massage.rawValue, properties: clickParams)
            
        } else if model.tag == .system {
            let clickParams = ["messageId": model.messageId, "index": indexPath.row] as [String: Any]
            Tracker.track(event: SysAnalyticsWinWillEventName.xxfinform_message.rawValue, properties: clickParams)
            
        } else {
            //埋点
            let clickParams = ["index": indexPath.row, "type": model.tag.rawValue] as [String: Any]
            Tracker.track(event: SysAnalyticMessageEventName.clickMessageList.rawValue, properties: clickParams)
        }
    }
    
    //侧滑删除
    func tableView(_ tableView: UITableView, commit editingStyle: UITableViewCell.EditingStyle, forRowAt indexPath: IndexPath) {
        self.tempIndexPath = indexPath
        if let model = self.messageViewModel.dataModels[safe: indexPath.row] {
            self.messageViewModel.deleteMessage(model.messageId)
        }
        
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


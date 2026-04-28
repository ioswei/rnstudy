//
//  CardGiftRecordVC.swift
//  SISYPHE
//
//  Created by 王科茗 on 2023/12/4.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QHeightScreen
import UIKit


class CardGiftRecordVC: SBaseViewController {
    var reGiftBlock: ((CardGiftRecordModel) -> Void)?
    var certificateCode: String! {
        didSet {
            self.viewModel.fetchGiftRecordCardsList(certificateCode: certificateCode) {[weak self] models in
                self?.listArray = models
            }
        }
    }
    
    lazy var againPopView = AgainSharePopView()
    
    lazy var tableView = UITableView().then { tableView in
        tableView.separatorStyle = .none
        tableView.showsVerticalScrollIndicator = false
        tableView.register(cellWithClass: CardGiftRecordCell.self)
        tableView.si.tableViewDefault()
        tableView.dataSource = self
        tableView.contentInset = UIEdgeInsets.init(top: 8, left: 0, bottom: QHeightBottom, right: 0)
        tableView.accessibilityValue = kCardsListValue
        //        tableView.emptyMessage = "这张卡还没有赠送记录"
        tableView.delegate = self
        tableView.backgroundColor = .clear
    }
    
    var listArray:[CardGiftRecordModel] = [CardGiftRecordModel]() {
        didSet {
            self.tableView.si.reloadDataWithStyle(.empty, "这张卡还没有赠送记录")
        }
    }
    
    var viewModel: CardGiftViewModel = CardGiftViewModel()
    
    override func viewDidLoad() {
        super.viewDidLoad()
        view.addSubview(tableView)
        customTitle = "赠送记录"
        view.backgroundColor = .xFAFAFA
        self.tableView.snp.makeConstraints { make in
            make.leading.trailing.bottom.equalToSuperview()
            make.top.equalTo(self.customNavBarView.snp.bottom)
        }
    }
}

extension CardGiftRecordVC: UITableViewDataSource, UITableViewDelegate {
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return listArray.count
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withClass: CardGiftRecordCell.self)
        let model = listArray[indexPath.row]
        cell.model = model
        cell.cancelGiftBlock = { [weak self] in
            guard let self = self else { return }
            let alertView = CommonAlertView(title: "取消赠送", message: "取消赠送后，该用户将无法领取您送出的亲情卡，确认取消吗？")
            let cancelAction = CommonAlertAction(title: "取消",
                                                 type: .cancel, handler: {
            })
            let confirmAction = CommonAlertAction(title: "确认") {[weak self] in
                guard let self = self else { return }
                self.viewModel.cancleSendGiftRecord(inviteId: "\(model.inviteId)") {
                    self.listArray.remove(at: indexPath.row)
                    self.tableView.si.reloadDataWithStyle(.empty, "这张卡还没有赠送记录")
                    
                    NotificationCenter.default.post(name: Notification.Name(notificationCenterUpdateChoseList), object: nil)
                }
            }
            alertView.actions = [cancelAction, confirmAction]
            alertView.show()
        }
        cell.operationBlock = { [weak self] in
            guard let self = self else { return }
            switch model.status {
            case .receive:
                // 跳转详情
                let cardsDetailVC = CardDetailController()
                cardsDetailVC.viewModel.certificateCode = model.certificateCode
                cardsDetailVC.viewModel.accountType = .ACCOUNT_PREPAID_CARD
                QLink.link(cardsDetailVC)
            case .noReceive:
                // 再次分享
                self.againPopView.shareUrl = model.url
                self.againPopView.userName = "\(model.nickName)(\(model.name))"
                self.againPopView.show()
                break
            case .expired:
                self.navigationController?.popViewController(animated: true) {  [weak self] in
                    self?.reGiftBlock?(model)
                }
            case .none:
                break
            }
        }
        return cell
    }
    
    func tableView(_ tableView: UITableView, canEditRowAt indexPath: IndexPath) -> Bool {
        return true
    }
    
    func tableView(_ tableView: UITableView, commit editingStyle: UITableViewCell.EditingStyle, forRowAt indexPath: IndexPath) {
        if editingStyle == .delete {
            let type = listArray[indexPath.row].status
            if type == .noReceive {
                QToast(message: "无法删除待领取的记录")
            } else {
                self.viewModel.deleteGiftRecord(inviteId: "\(self.listArray[indexPath.item].inviteId)") {[weak self] in
                    guard let self = self else { return }
                    self.listArray.remove(at: indexPath.row)
                    self.tableView.si.reloadDataWithStyle(.empty, "这张卡还没有赠送记录")
                }
            }
        }
    }
    
    func tableView(_ tableView: UITableView, trailingSwipeActionsConfigurationForRowAt indexPath: IndexPath) -> UISwipeActionsConfiguration? {
        let deleteAction = UIContextualAction(style: .normal, title: "删除记录") {
            action, view, completionHandler in
            tableView.dataSource?.tableView?(tableView, commit: .delete, forRowAt: indexPath)
        }
        deleteAction.backgroundColor = .xE91331
        let configuration = UISwipeActionsConfiguration(actions: [deleteAction])
        return configuration
    }
}

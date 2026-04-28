//
//  QAddressListVC.swift
//  SISYPHE
//
//  Created by 西西弗文化传播有限公司 on 2019/11/18.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QiPhoneX

import UIKit
import RxCocoa
import RxDataSources
import SnapKit
import SwifterSwift
import Then


class QAddressListVC: SBaseViewController {
    
    // 从地址列表页直接返回 中奖or中奖记录列表页 通知
    static let RefreshIntegralPopViewAddressNotification = "RefreshIntegralPopViewAddressNotification"
    // 从地址列表页点击cell后返回 中奖页 通知
    static let RefreshIntegralPopViewAddressAfterSelectedNotification = "RefreshIntegralPopViewAddressAfterSelectedNotification"
    // 从哪个页面过来的
    var fromView: String = ""
    // 中奖记录里的中奖id
    var winRecordId: String = ""
    // 确认提交使用的vm
    private let integralViewModel = IntegralActivityViewModel()
    
    lazy var tableView = UITableView().then { tableView in
        tableView.si.tableViewDefault()
        tableView.backgroundColor = .xFAFAFA
        tableView.separatorStyle = .none
        tableView.tableFooterView = UIView()
        tableView.contentInset = UIEdgeInsets(top: 8, left: 0, bottom: 44 + (QiPhoneX ? 40 : 16), right: 0)
        tableView.register(cellWithClass: QAddressListCell.self)
        tableView.dataSource = self
        tableView.delegate = self
    }
    lazy var newlyButton = UIButton().then { button in
        button.setTitle(R.string.localizable.addressInsertTitle(), for: .normal)
        button.titleLabel?.font = .xMedium(14)
        button.cornerRadius = 4
        button.si.backgroundColor(UIColor(hex: 0x046626)!, for: .normal)
        button.rx.tap.subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            Tracker.track(event: SysAnalyticsAddressEventName.clickAddressAdd.rawValue)
            let addressVC = QAddressVC()
            addressVC.isAddAction = true
            addressVC.addressCount = self.viewModel.addressList.count
            addressVC.result = { [weak self] _ in
                self?.viewModel.fetchAddressList()
            }
            self.navigationController?.pushViewController(addressVC, animated: true)
        }).disposed(by: self.rx.disposeBag)
    }

    var needsSelection = false
    var result: ((QAddressModel?) -> Void)?
    let viewModel = QAddressVModel()

    override func viewDidLoad() {
        super.viewDidLoad()
        self.pageViewName = "地址管理页"
        
        if fromView == "积分抽奖活动页奖品弹窗" || fromView == "积分抽奖活动页中奖记录" || fromView == "积分兑换商品详情页" {
            self.customTitle = "选择收货地址"
        } else {
            self.customTitle = R.string.localizable.addressNavigationTitle()
        }
        
        self.view.addSubviews([self.tableView, self.newlyButton])
        self.tableView.snp.makeConstraints { make in
            make.leading.trailing.bottom.equalToSuperview()
            make.top.equalTo(self.customNavBarView.snp.bottom)
        }
        self.newlyButton.snp.makeConstraints { make in
            make.leading.equalToSuperview().offset(16)
            make.trailing.equalToSuperview().offset(-16)
            make.height.equalTo(44)
            make.bottom.equalToSuperview().offset(QiPhoneX ? -40 : -16)
        }
        self.tableView.emptyTapBlock = {[weak self] in
            guard let self = self else { return }
            self.viewModel.fetchAddressList()
        }
        self.bind()
    }
    
    func bind() {
        self.viewModel.refreshObject.subscribe(onNext: { [weak self] _ in
            self?.tableView.si.reloadData(.empty, R.image.no_addressList(), "暂无地址，先添加您的地址吧")
        }).disposed(by: self.rx.disposeBag)
        self.viewModel.resultObject.subscribe(onNext: { [weak self] action in
            guard let self = self else { return }
            switch action {
            case .refresh(let sender):
                if let index = sender as? Int {
                    self.tableView.deleteRows(at: [IndexPath(row: index, section: 0)], with: .automatic)
                }
            case .toast(let message):
                QToast(message: message)
            case .lost:
                self.tableView.si.reloadData(.lost)
            case .failed:
                self.tableView.si.reloadData(.faild)
            default:
                break
            }
        }).disposed(by: self.rx.disposeBag)
    }
    
    override func viewWillAppear(_ animated: Bool) {
        super.viewWillAppear(animated)
        if SiSYPHEAuth.isSignIn {
            self.viewModel.fetchAddressList()
        }
    }

    override func baseLoginSucessDataRefresh() {
        self.viewModel.fetchAddressList()
    }
    
    override func leftAction() {
        
        if fromView == "积分抽奖活动页中奖记录" {
            if self.viewModel.addressList.count > 0 {
                self.navigationController?.popViewController()
//                self.integralViewModel.sureAddressRelay.subscribe(onNext: { [weak self] status in
//                    guard let self = self else { return }
//                    if status {
//                        UIView.performWithoutAnimation {
//                            // 发送通知，中奖弹框的地址刷新一下
//                            NotificationCenter.default.post(name: Notification.Name(rawValue: QAddressListVC.RefreshIntegralPopViewAddressNotification), object: nil)
//                            // 再返回
//                            self.navigationController?.popViewController()
//                        }
//                    }
//                }).disposed(by: self.rx.disposeBag)
//
//                if let phone = self.viewModel.addressList.first?.telephone, let areaCode =  self.viewModel.addressList.first?.newAreaCode {
//                    let tel = areaCode.displayText + " " + phone
//                    self.integralViewModel.integralActivitySureAddress(consigneeAddress: self.viewModel.addressList.first?.allAddress ?? "",
//                                                                       consigneeName: self.viewModel.addressList.first?.addressee ?? "",
//                                                                       consigneeTel: tel,
//                                                                       recordId: self.winRecordId)
//                }
            } else {
                popCommonAlertView()
            }
        }
        else if fromView == "积分抽奖活动页奖品弹窗" {
            if self.viewModel.addressList.count > 0 {
                // 发送通知，中奖弹框的地址刷新一下
                NotificationCenter.default.post(name: Notification.Name(rawValue: QAddressListVC.RefreshIntegralPopViewAddressNotification), object: nil)
                // 再返回
                self.navigationController?.popViewController()
            } else {
                popCommonAlertView()
            }
        }
        else if fromView == "积分兑换商品详情页" {
            // 判断列表是否为空
//            if self.viewModel.addressList.count > 0 {
                // 不为空，发个通知，回到之前界面，有默认取默认，没默认，取第一条
                NotificationCenter.default.post(name: Notification.Name(rawValue: QAddressListVC.RefreshIntegralPopViewAddressNotification), object: nil)
//            }
            self.navigationController?.popViewController()
        }
        // 1.7.0之前原逻辑
        else {
            self.result?(self.viewModel.addressModel.value)
            super.leftAction()
        }
    }
    
    private func popCommonAlertView() {
        // 判断 如果列表为空，则弹窗
        CommonAlertView.exp_show("确定放弃提交奖品收货地址?", "奖品收货地址需在活动结束前填写完毕，若过期该奖品将被视为作废", "确定放弃", "取消") { cancel in
            // 1.取消，关闭这个弹窗即可    2.确定放弃，回到中奖弹框
            if !cancel {
                // 发送通知，中奖弹框的地址刷新一下
                NotificationCenter.default.post(name: Notification.Name(rawValue: QAddressListVC.RefreshIntegralPopViewAddressNotification), object: nil)
                self.navigationController?.popViewController()
            }
        }
    }

    override func willMove(toParent parent: UIViewController?) {
        super.willMove(toParent: parent)
        if parent == nil {
            Tracker.track(event: SysAnalyticsAddressEventName.clickAddressBack.rawValue)
        }
    }
}

extension QAddressListVC: UITableViewDataSource, UITableViewDelegate {
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return self.viewModel.addressList.count
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withClass: QAddressListCell.self)
        let address = self.viewModel.addressList[indexPath.row]
        cell.lineView.isHidden = (indexPath.row == self.viewModel.addressList.count - 1)
        cell.config(needsSelection: self.needsSelection, address: address)
        cell.checkbox.isSelected = address.addressId == self.viewModel.addressModel.value.addressId
        cell.detailClosure = { [weak self] actionCell in
            guard let self = self,
                  let index = self.tableView.indexPath(for: actionCell)?.row
            else { return }
            Tracker.track(event: SysAnalyticsAddressEventName.clickAddressEdit.rawValue)
            let addressVC = QAddressVC()
            let address = self.viewModel.addressList[index]
            let copiedModel = QAddressModel.deserialize(from: address.toJSON())
            addressVC.originalAddress = copiedModel
            self.navigationController?.pushViewController(addressVC, animated: true)
            var items = try! addressVC.viewModel.dataModel.value()
            items[0].items = [address.addressee ?? ""]
            items[1].items = [address.telephone ?? ""]
            items[2].items = [address.proviceCityArea]
            items[3].items = [address.address ?? ""]
            items[4].items = [address.isDefault]
            addressVC.viewModel.dataModel.onNext(items)
            addressVC.viewModel.areaCode = address.newAreaCode
            addressVC.viewModel.addressModel.accept(address)
            addressVC.result = { [weak self] model in
                guard let self = self else { return }
                if let addressModel = model, addressModel.addressId == self.viewModel.addressModel.value.addressId {
                    self.viewModel.addressModel.accept(addressModel)
                } else {
                    if model?.isDefault ?? false {
                        self.viewModel.addressModel.value.isDefault = false
                    }
                }
            }
        }
        if fromView == "积分抽奖活动页奖品弹窗" || fromView == "积分抽奖活动页中奖记录" || fromView == "积分兑换商品详情页" {
            cell.disclosure.setImage(R.image.editAddress(), for: .normal)
        }
        return cell
    }
    
    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        if self.needsSelection {
            let address = self.viewModel.addressList[indexPath.row]
            self.result?(address)
            self.navigationController?.popViewController(animated: true)
        }
        
        if fromView == "积分抽奖活动页中奖记录" {
            let addressModel = self.viewModel.addressList[indexPath.row]
            self.integralViewModel.sureAddressRelay.subscribe(onNext: { [weak self] status in
                guard let self = self else { return }
                if status  {
                    UIView.performWithoutAnimation {
                        // 发送通知，中奖弹框的地址刷新一下
                        NotificationCenter.default.post(name: Notification.Name(rawValue: QAddressListVC.RefreshIntegralPopViewAddressNotification), object: self.winRecordId)
                        
                        // 再返回
                        self.navigationController?.popViewController()
                    }
                }
            }).disposed(by: self.rx.disposeBag)
            self.integralViewModel.integralActivitySureAddress(addressModel: addressModel,
                                                               recordId: self.winRecordId)
        } else if fromView == "积分抽奖活动页奖品弹窗" || fromView == "积分兑换商品详情页" {
            let address = self.viewModel.addressList[indexPath.row]
            NotificationCenter.default.post(name: Notification.Name(rawValue: QAddressListVC.RefreshIntegralPopViewAddressAfterSelectedNotification), object: address)
            // 再返回
            self.navigationController?.popViewController()
        }
    }

    func tableView(_ tableView: UITableView, trailingSwipeActionsConfigurationForRowAt indexPath: IndexPath) -> UISwipeActionsConfiguration? {
        let deleteAction = UIContextualAction(style: .normal, title: "删除") {
            action, view, completionHandler in
            tableView.dataSource?.tableView?(tableView, commit: .delete, forRowAt: indexPath)
        }
        deleteAction.backgroundColor = .xE91331
        let configuration = UISwipeActionsConfiguration(actions: [deleteAction])
        return configuration
    }
    
    func tableView(_ tableView: UITableView, commit editingStyle: UITableViewCell.EditingStyle, forRowAt indexPath: IndexPath) {
        if editingStyle == .delete {
            let address = self.viewModel.addressList[indexPath.row]
            self.viewModel.addressDelete(pid: address.addressId, index: indexPath.row)
        }
    }
    
}

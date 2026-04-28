//
//  CartChoseAddressPopView.swift
//  SISYPHE
//
//  Created by Link on 2023/5/5.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QiPhoneX

import JXSegmentedView
import RxCocoa
import SnapKit
import SwifterSwift
import Then
import UIKit


class CartChoseAddressPopView: QModalView {
    lazy var tableView = UITableView().then { tableView in
        tableView.si.tableViewDefault()
        tableView.backgroundColor = .white
        tableView.separatorStyle = .none
        tableView.tableFooterView = UIView()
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
                self?.loadData()
            }
            self.si.getCurrentVC()?.navigationController?.pushViewController(addressVC, animated: true)
        }).disposed(by: self.rx.disposeBag)
    }

    var needsSelection = true
    var result: ((QAddressModel?) -> Void)?
    let viewModel = QAddressVModel()

    override init(frame: CGRect) {
        super.init(frame: frame)
        viewLayout()
        bind()
    }

    override func viewLayout() {
        super.viewLayout()
        backViewHeight = 524
        titleLabel.font = .xRegular(16)
        titleLabel.text = "收货地址"
        titleLabel.snp.remakeConstraints { make in
            make.leading.trailing.equalToSuperview()
            make.top.equalTo(16)
            make.height.equalTo(24)
        }
        backView.addSubviews([tableView, newlyButton])
        let tableHeight = backViewHeight - 16 - 24 - 12 - 44 - 10 + (QiPhoneX ? -40 : -16)
        tableView.snp.makeConstraints { make in
            make.leading.trailing.equalToSuperview()
            make.top.equalTo(self.titleLabel.snp.bottom).offset(12)
            make.height.equalTo(tableHeight)
        }
        newlyButton.snp.makeConstraints { make in
            make.leading.equalToSuperview().offset(16)
            make.trailing.equalToSuperview().offset(-16)
            make.height.equalTo(44)
            make.bottom.equalToSuperview().offset(QiPhoneX ? -40 : -16)
        }
        self.tableView.emptyView.backgroundColor = .white
        self.tableView.emptyTapBlock = {[weak self] in
            guard let self = self else { return }
            self.loadData()
        }
    }

    func bind() {
        viewModel.refreshObject.subscribe(onNext: { [weak self] _ in
            self?.tableView.si.reloadData(.empty, R.image.no_addressList(), "暂无地址，先添加您的地址吧")
            self?.si.dismissHud()
        }).disposed(by: rx.disposeBag)
        viewModel.resultObject.subscribe(onNext: { [weak self] action in
            guard let self = self else { return }
            switch action {
            case let .refresh(sender):
                if let index = sender as? Int {
                    self.tableView.deleteRows(at: [IndexPath(row: index, section: 0)], with: .automatic)
                }
            case let .toast(message):
                QToast(message: message)
            case .lost:
                self.tableView.si.reloadData(.lost)
                self.si.dismissHud()
            case .failed:
                self.tableView.si.reloadData(.faild)
                self.si.dismissHud()
            default:
                break
            }
        }).disposed(by: rx.disposeBag)
    }
    
    private func loadData() {
        self.si.addHud()
        viewModel.fetchAddressList(false)
    }
    
    override func show() {
        loadData()
        super.show()
    }
}

extension CartChoseAddressPopView: UITableViewDataSource, UITableViewDelegate {
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return viewModel.addressList.count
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
            self.si.getCurrentVC()?.navigationController?.pushViewController(addressVC, animated: true)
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
                self.loadData()
                if let addressModel = model, addressModel.addressId == self.viewModel.addressModel.value.addressId {
                    self.result?(addressModel)
                }
            }
        }
//        if fromView == "积分抽奖活动页奖品弹窗" || fromView == "积分抽奖活动页中奖记录" || fromView == "积分兑换商品详情页" {
//            cell.disclosure.setImage(R.image.editAddress(), for: .normal)
//        }
        return cell
    }

    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        if needsSelection {
            let address = viewModel.addressList[indexPath.row]
            result?(address)
            dismiss()
        }
    }
}

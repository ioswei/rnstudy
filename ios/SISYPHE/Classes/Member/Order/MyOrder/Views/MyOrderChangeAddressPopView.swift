//
//  MyOrderChangeAddressPopView.swift
//  SISYPHE
//
//  Created by Link on 2023/5/19.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QiPhoneX
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QNotification
import let SiSYPHEBase.QWidthScreen

import JXSegmentedView
import RxCocoa
import SnapKit
import SwifterSwift
import Then
import UIKit


class MyOrderChangeAddressPopView: QModalView {
    lazy var tableView = UITableView(frame: CGRect.zero, style: .grouped).then { tableView in
        tableView.si.tableViewDefault()
        tableView.accessibilityValue = kAddressListValue
        tableView.backgroundColor = .clear
        tableView.separatorStyle = .none
        tableView.tableFooterView = UIView()
        tableView.register(cellWithClass: QChangeAddressListCell.self)
        tableView.register(cellWithClass: QDisableAddressListCell.self)
        tableView.dataSource = self
        tableView.delegate = self
    }

    var preSelCell: QChangeAddressListCell?
    var selIndex = 0

    lazy var noticeView = UIView().then { view in
        view.cornerRadius = 2
        view.backgroundColor = .adapterColor("#FBF5EF", 1.0)

//        let iconImg = UIImageView.init(image: R.image.order_changeAddress_icon())
//        view.addSubview(iconImg)
//        iconImg.snp.makeConstraints { make in
//            make.left.equalTo(8)
//            make.top.equalTo(7)
//            make.width.height.equalTo(12)
//        }

        view.addSubview(self.noticeLabel)
        self.noticeLabel.snp.makeConstraints { make in
//            make.left.equalTo(iconImg.snp.right).offset(4)
            make.left.equalTo(12)
            make.top.equalTo(9)
            make.bottom.equalTo(-9)
            make.right.equalTo(-12)
        }
    }

    lazy var addButton = UIButton().then { button in
        button.qk.setProperty(font: .xRegular(14), title: "新增", fontColor: .adapterColor("#D7A462"))
        button.rx.tap.subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            Tracker.track(event: SysAnalyticsAddressEventName.clickAddressAdd.rawValue)
            let addressVC = QAddressVC()
            addressVC.isAddAction = true
            addressVC.addressCount = self.viewModel.changeAddressRelay.value.availableAddresses.count + self.viewModel.changeAddressRelay.value.unavailableAddresses.count
            addressVC.result = { [weak self] _ in
                self?.viewModel.fetchChangeAddress()
            }
            self.si.getCurrentVC()?.navigationController?.pushViewController(addressVC, animated: true)
        }).disposed(by: self.rx.disposeBag)
    }

    lazy var noticeLabel = UILabel().then { label in
        label.numberOfLines = 0
        label.qk.setProperty(font: .xRegular(13), title: "温馨提示：修改地址可能导致订单运费和参与活动变化。如有疑问，请联系客服", fontColor: .adapterColor("#C5AB89"))
    }

    lazy var newlyButton = UIButton().then { button in
        button.setTitle("确认", for: .normal)
        button.titleLabel?.font = .xMedium(14)
        button.cornerRadius = 4
        button.si.backgroundColor(UIColor(hex: 0x046626)!, for: .normal)
        button.rx.tap.subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            let address = self.viewModel.changeAddressRelay.value.availableAddresses[self.selIndex]
            if self.preSelCell == nil {
//                self.dismiss()
                return
            }
            if address.defaultSelected == true {
                self.dismiss()
                return
            }
            self.viewModel.choseAddress = address
            if self.orderStatus == .unpay {
                self.viewModel.checkPostagePrice()
            } else {
                self.viewModel.changeOrderAddress()
            }
        }).disposed(by: self.rx.disposeBag)
    }
    
    var needsSelection = true
    var result: ((QAddressModel?) -> Void)?
    let viewModel = ChangeAddressViewModel()

    var orderStatus: QOrderReposeState = .unpay {
        didSet {
            if orderStatus == .unpay {
                noticeLabel.attributedText = "温馨提示：修改地址可能导致订单运费和参与活动变化。如有疑问，请联系客服".masString(masString: "温馨提示：", color: .adapterColor("#C5AB89"), font: .xMedium(13))
//                noticeLabel.text = "温馨提示：修改地址可能导致订单运费和参与活动变化。如有疑问，请联系客服"
            } else {
                noticeLabel.attributedText = "温馨提示：若发生运费变化、商品出库等将造成修改地址失败。如有疑问，请联系客服".masString(masString: "温馨提示：", color: .adapterColor("#C5AB89"), font: .xMedium(13))
//                noticeLabel.text = "温馨提示：若发生运费变化、商品出库等将造成修改地址失败。如有疑问，请联系客服"
            }
        }
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        viewLayout()
        bind()
    }

    override func viewLayout() {
        super.viewLayout()
        backView.backgroundColor = .adapterColor("#F7F7F7")
        var height: CGFloat = 650
        let maxHeight = QHeightScreen - 130
        if maxHeight < 650 {
            height = maxHeight
        }
        
        backViewHeight = height
        titleLabel.font = .xMedium(16)
        titleLabel.text = "收货地址"
        titleLabel.snp.remakeConstraints { make in
            make.leading.trailing.equalToSuperview()
            make.top.equalTo(16)
            make.height.equalTo(24)
        }
        backView.addSubviews([noticeView, tableView, newlyButton, addButton])
        noticeView.snp.makeConstraints { make in
            make.left.equalTo(16)
            make.right.equalTo(-16)
            make.top.equalTo(titleLabel.snp.bottom).offset(12)
        }

        tableView.snp.makeConstraints { make in
            make.leading.trailing.equalToSuperview()
            make.top.equalTo(self.noticeView.snp.bottom).offset(12)
            make.bottom.equalTo(newlyButton.snp.top).offset(-10)
        }

        newlyButton.snp.makeConstraints { make in
            make.leading.equalToSuperview().offset(16)
            make.trailing.equalToSuperview().offset(-16)
            make.height.equalTo(44)
            make.bottom.equalToSuperview().offset(QiPhoneX ? -40 : -16)
        }

        addButton.snp.makeConstraints { make in
            make.right.equalTo(-6)
            make.height.equalTo(34)
            make.width.equalTo(48)
            make.centerY.equalTo(titleLabel)
        }
    }

    func bind() {
        viewModel.changeAddressRelay.skip(1).subscribe(onNext: { [weak self] model in
            guard let self = self else { return }
//            for (index, item) in model.availableAddresses.enumerated() {
//                if item.defaultSelected {
//                    self.selIndex = index
//                    break
//                }
//            }
            self.preSelCell = nil
            self.selIndex = 0
            self.tableView.si.reloadDataWithStyle()
        }).disposed(by: rx.disposeBag)

        viewModel.changeCheckRelay.skip(1).subscribe(onNext: { [weak self] model in
            guard let self = self else { return }
            self.changeCheckOperation(model: model)
        }).disposed(by: rx.disposeBag)

        viewModel.changeResultRelay.skip(1).subscribe(onNext: { [weak self] model in
            guard let self = self else { return }
            if model.modificationSuccessful {
                QNotification.post(name: QNotificationKey.orderFresh.name, object: nil)
                QToast(message: model.msg)
                self.dismiss()
            } else {
                let alertView = CommonAlertView(title: "修改失败", message: model.msg)
                let confirmAction = CommonAlertAction(title: "我知道了") {}
                alertView.actions = [confirmAction]
                alertView.show()
            }
        }).disposed(by: rx.disposeBag)
    }

    func changeCheckOperation(model: ChangeCheckModel) {
        if model.shippingFeeChanged == true {
            let priceString = "\(model.shippingFeeChangeAmount.priceString)元"
            let noticeString = "新地址将导致运费增加\(priceString)，是否确认继续操作？"
            let alertView = CommonAlertView(title: noticeString, message: "")
            alertView.hightString = priceString
            let cancelAction = CommonAlertAction(title: "确认", type: .cancel) {
                self.viewModel.changeOrderAddress()
            }
            let confirmAction = CommonAlertAction(title: "取消", handler: {})
            alertView.actions = [cancelAction, confirmAction]
            alertView.show()
        } else {
            viewModel.changeOrderAddress()
        }
    }
}

extension MyOrderChangeAddressPopView: UITableViewDataSource, UITableViewDelegate {
    func numberOfSections(in tableView: UITableView) -> Int {
        return 3
    }

    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        if section == 0 {
            return 1
        } else if section == 1 {
            return viewModel.changeAddressRelay.value.availableAddresses.count
        } else {
            return viewModel.changeAddressRelay.value.unavailableAddresses.count
        }
    }

    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        if indexPath.section == 0 {
            let cell = tableView.dequeueReusableCell(withClass: QDisableAddressListCell.self)
            let address = viewModel.changeAddressRelay.value.originOrderConsigneeInfo
            cell.config(needsSelection: needsSelection, address: address)
            return cell
        } else if indexPath.section == 1 {
            let cell = tableView.dequeueReusableCell(withClass: QChangeAddressListCell.self)
            let address = viewModel.changeAddressRelay.value.availableAddresses[indexPath.row]
            cell.config(needsSelection: needsSelection, address: address)
            if selIndex == indexPath.row && preSelCell != nil {
                cell.checkbox.isSelected = true
            } else {
                cell.checkbox.isSelected = false
            }
            
            cell.hasCornor = indexPath.row == viewModel.changeAddressRelay.value.availableAddresses.count - 1
            cell.detailClosure = { [weak self] actionCell in
                guard let self = self
                 else { return }
                Tracker.track(event: SysAnalyticsAddressEventName.clickAddressEdit.rawValue)
                let addressVC = QAddressVC()
                let address = self.viewModel.changeAddressRelay.value.availableAddresses[indexPath.row]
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
                    self.viewModel.fetchChangeAddress()
                }
            }
            return cell
        } else {
            let cell = tableView.dequeueReusableCell(withClass: QDisableAddressListCell.self)
            let address = viewModel.changeAddressRelay.value.unavailableAddresses[indexPath.row]
            cell.config(needsSelection: needsSelection, address: address)
            return cell
        }
    }

    func tableView(_ tableView: UITableView, heightForHeaderInSection section: Int) -> CGFloat {
        if section == 0 {
            return 22
        } else if section == 1 {
            if viewModel.changeAddressRelay.value.availableAddresses.count == 0 {
                return 0.01
            }
            return 44
        } else {
            if viewModel.changeAddressRelay.value.unavailableAddresses.count == 0 {
                return 0.01
            }
            return 36
        }
    }

    func tableView(_ tableView: UITableView, viewForHeaderInSection section: Int) -> UIView? {
        if section == 0 {
            let headerSectionView = UIView().then { view in
                view.frame = CGRect(x: 0, y: 0, width: QWidthScreen, height: 22)
            }
            let label = UILabel()
            label.qk.setProperty(font: .xMedium(14), title: "原地址", fontColor: .black)
            headerSectionView.addSubview(label)
            label.snp.makeConstraints { make in
                make.bottom.equalTo(-2)
                make.left.equalTo(16)
            }
            return headerSectionView
        } else if section == 1 {
            if viewModel.changeAddressRelay.value.availableAddresses.count == 0 {
                return nil
            }
            let headerSectionView = UIView().then { view in
                view.frame = CGRect(x: 0, y: 0, width: QWidthScreen, height: 44)
            }
            let topView = UIView(frame: CGRect(x: 16, y: 12, width: QWidthScreen-32, height: 32))
            topView.backgroundColor = .white
            headerSectionView.addSubview(topView)
            topView.si.roundCorners([.topLeft, .topRight], radius: 4)
            
            let label = UILabel()
            label.qk.setProperty(font: .xMedium(14), title: "可选地址", fontColor: .black)
            topView.addSubview(label)
            label.snp.makeConstraints { make in
                make.top.equalTo(12)
                make.left.equalTo(12)
            }
            return headerSectionView
        } else {
            if viewModel.changeAddressRelay.value.unavailableAddresses.count == 0 {
                return nil
            }
            let headerSectionView = UIView().then { view in
                view.frame = CGRect(x: 0, y: 0, width: QWidthScreen, height: 36)
            }
            let label = UILabel()
            label.qk.setProperty(font: .xMedium(14), title: "以下地址不可选择", fontColor: .x333333)
            headerSectionView.addSubview(label)
            label.snp.makeConstraints { make in
                make.bottom.equalToSuperview()
                make.left.equalTo(16)
            }
            return headerSectionView
        }
    }

    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        if indexPath.section == 1 {
            preSelCell?.checkbox.isSelected = false
            let cell = tableView.cellForRow(at: indexPath) as? QChangeAddressListCell ?? QChangeAddressListCell()
//            cell.checkbox.isSelected = true
            preSelCell = cell
            selIndex = indexPath.row
            tableView.si.reloadDataWithStyle()
        }
    }
}

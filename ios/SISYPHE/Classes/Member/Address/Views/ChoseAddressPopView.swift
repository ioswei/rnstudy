//
//  ChoseAddressPopView.swift
//  SISYPHE
//
//  Created by Link on 2023/5/5.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//


import protocol RxSwift.ReactiveCompatible
import JXSegmentedView
import RxCocoa
import SnapKit
import SwifterSwift
import Then
import UIKit

class ChoseAddressPopView: QModalView {

    var selCell: ChoseAddressCell?
    
    var addressSelected: ((QAddressModel) -> Void)?
    
    var outShowAddressId = 0
    
    private lazy var tableView = UITableView().then { tableView in
        tableView.separatorStyle = .none
        tableView.showsVerticalScrollIndicator = false
        tableView.rowHeight = 46
        tableView.register(cellWithClass: ChoseAddressCell.self)
        tableView.dataSource = self
        tableView.delegate = self
    }
    
    lazy var choseOtherButton = UIButton(type: .custom).then { button in
        button.borderColor = .x046626
        button.borderWidth = 0.6
        button.cornerRadius = 4
        button.addTarget(self, action: #selector(choseOtherAddress), for: .touchUpInside)
        button.qk.setProperty(font: .xRegular(14), title: "选择其他地区配送", fontColor: .x046626)
    }
    
    var regionComponent: RegionSelectionComponent?
    
    var result: ((QAddressModel?) -> Void)?
    let viewModel = QAddressVModel()
    
    /// 选择其他地址
    @objc func choseOtherAddress() {
        self.dismiss()
        self.regionComponent?.show()
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        viewLayout()
        bind()
    }
    
    func resetSelCell() {
        self.selCell?.choseButton.isSelected = false
        self.selCell = nil
    }

    override func viewLayout() {
        super.viewLayout()
        backViewHeight = 442
        titleLabel.font = .xRegular(16)
        titleLabel.text = "配送至"
        titleLabel.snp.remakeConstraints { make in
            make.leading.trailing.equalToSuperview()
            make.top.equalTo(16)
            make.height.equalTo(24)
        }
        backView.addSubviews([tableView,choseOtherButton])
        choseOtherButton.snp.makeConstraints { make in
            make.left.equalTo(16)
            make.right.equalTo(-16)
            make.bottom.equalTo(-40)
            make.height.equalTo(44)
        }
        let tableViewHeight = backViewHeight-84-10-16-24-12
        tableView.snp.makeConstraints { make in
            make.leading.trailing.equalToSuperview()
            make.top.equalTo(self.titleLabel.snp.bottom).offset(12)
            make.height.equalTo(tableViewHeight)
        }
        layoutIfNeeded()
    }
    
    func bind() {
        self.viewModel.refreshObject.subscribe(onNext: { [weak self] _ in
            self?.tableView.reloadData()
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
            default:
                break
            }
        }).disposed(by: self.rx.disposeBag)
    }
}

extension ChoseAddressPopView: UITableViewDataSource, UITableViewDelegate {
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return self.viewModel.addressList.count
    }

    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withClass: ChoseAddressCell.self)
        let address = self.viewModel.addressList[indexPath.row]
        let storeId = AddressStoreManager.instance.fetchAddressModal().addressId
        if storeId == 0 {
            if address.addressId == outShowAddressId {
                cell.choseButton.isSelected = true
                self.selCell = cell
            } else{
                cell.choseButton.isSelected = false
            }
        } else {
            if address.addressId == storeId {
                cell.choseButton.isSelected = true
                self.selCell = cell
            } else{
                cell.choseButton.isSelected = false
            }
        }
        
        cell.titleLabel.text = address.allAddress
        return cell
    }

    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        let address = self.viewModel.addressList[indexPath.row]
        self.selCell?.choseButton.isSelected = false
        let cell = tableView.cellForRow(at: indexPath) as? ChoseAddressCell ?? ChoseAddressCell()
        cell.choseButton.isSelected = true
        self.selCell = cell
        AddressStoreManager.instance.storeAddressModal(address: address)
        addressSelected?(address)
        dismiss()
    }
}

//
//  QAddressVC.swift
//  SISYPHE
//
//  Created by 西西弗文化传播有限公司 on 2019/11/18.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//

import class RxRelay.BehaviorRelay
import class RxSwift.MainScheduler
import class RxSwift.Observable
import typealias RxSwift.RxTimeInterval
import protocol RxSwift.ReactiveCompatible
import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QWidthScreen
import Differentiator


import RxCocoa
import RxDataSources
import SnapKit
import SwifterSwift
import Then
import UIKit


class QAddressVC: SBaseViewController {
    
    var result: ((QAddressModel?) -> Void)?
    // 记录操作状态，新增还是修改
    var isAddAction = false
    var addressCount = 0
    
    let viewModel = QAddressVModel()
    var originalAddress: QAddressModel?
    private var addressChanged = BehaviorRelay<Bool>(value: false)
    
    override func viewDidLoad() {
        super.viewDidLoad()
        self.viewLayout()
        self.bindViewModel()
        SILuanchGetConfiguration.instance.allAddress(false)
    }
    
    //MARK: - bindViewModel
    func bindViewModel() {
        customTableView.register(cellWithClass: QAddressCell.self)
        customTableView.register(cellWithClass: QTextViewCell.self)
        customTableView.register(cellWithClass: QAddressDefaultCell.self)
        
        if self.isAddAction && self.addressCount == 0{
            self.viewModel.dataModel.onNext([SectionModel(model: "0", items: [""]),
                                             SectionModel(model: "1", items: [""]),
                                             SectionModel(model: "2", items: [""]),
                                             SectionModel(model: "3", items: [""]),
                                             SectionModel(model: "4", items: [true])])
            self.viewModel.addressModel.value.isDefault = true
        }
        
        let dataSource = RxTableViewSectionedReloadDataSource<SectionModel<String, Any>>(
            configureCell: {
                [weak self] (source, tableView, path, model) -> UITableViewCell in
                guard let self = self else { return UITableViewCell() }
                let section = path.section
                if section < 3 {
                    let cell = tableView.dequeueReusableCell(withClass: QAddressCell.self)
                    cell.textField.textInsets.left = 78
                    cell.textField.textInsets.right = 30
                    cell.textField.beginView.font = .xRegular(14)
                    cell.textField.beginView.frame = CGRect(x: 0, y: 0, width: 75, height: 30)
                    cell.textField.beginView.text = self.configs[section].0
                    cell.textField.font = .xRegular(14)
                    let placeholderAttributes: [NSAttributedString.Key: Any] = [
                        .foregroundColor: UIColor(hex: 0xc1c1c1)!,
                        .font: UIFont.xRegular(14),
                    ]
                    cell.textField.attributedPlaceholder = NSAttributedString(
                        string: self.configs[section].1,
                        attributes: placeholderAttributes)
                    cell.textField.text = model as? String
                    cell.textField.isUserInteractionEnabled = true
                    cell.textField.keyboardType = .default
                    cell.textField.rightViewMode = .never
                    cell.textField.bottomBorderHeight = 0.5
                    cell.textField.bottomBorder.backgroundColor = .xF0F0F0
                    cell.textField.bottomBorder.isHidden = false
                    cell.textField.textColor = UIColor.x333333
                    if section == 0 {
                        cell.areaCodeView.isHidden = true
                    } else if section == 1 {
                        cell.areaCodeView.isHidden = false
                        cell.areaCodeView.arrowImgView.isHidden = true
                        cell.areaCodeView.areaCode = self.viewModel.areaCode
                        cell.areaCodeClosure = { [weak self] (areaCode) in
                            guard let self = self else { return }
                            self.viewModel.areaCode = areaCode
                            let address = self.viewModel.addressModel.value
                            switch areaCode {
                            case .hk:
                                address.areaCode = "2"
                            case .macao:
                                address.areaCode = "3"
                            case .taiwan:
                                address.areaCode = "4"
                            default:
                                address.areaCode = "1"
                            }
                            self.viewModel.addressModel.accept(address)
                        }
                        cell.textField.rightViewMode = .always
                        cell.textField.keyboardType = .numberPad
                    } else if section == 2 {
                        cell.areaCodeView.isHidden = true
                        cell.textField.isUserInteractionEnabled = false
                        cell.textField.rightViewMode = .always
                    }
                    
                    if section < 2 {
                        cell.textField.rx.text.orEmpty.asObservable().map({ (text) -> String in
                            var temp = text
                            if section == 0 {
                                if temp.count > 10 {
                                    temp = temp[safe: 0..<10] ?? temp
                                }
                            }
                            if section == 1 {
                                if temp.count > 0 && !temp.isDigits {
                                    temp = temp[safe: 0..<temp.count - 1] ?? temp
                                }
                                if temp.count > 11 {
                                    temp = temp[safe: 0..<11] ?? temp
                                }
                            }
                            if cell.textField.markedTextRange?.isEmpty ?? true {
                                cell.textField.text = temp.disableEmojis
                            }
                            return temp
                        }).subscribe(onNext: { [weak self] (text) in
                            guard let self = self else { return }
                            let address = self.viewModel.addressModel.value
                            if section == 0 {
                                address.addressee = text
                            } else {
                                address.telephone = text
                            }
                            self.viewModel.addressModel.accept(address)
                        }).disposed(by: cell.disposeBag)
                    }
                    cell.selectionStyle = .none
                    return cell
                } else if section == 3 {
                    let cell = tableView.dequeueReusableCell(withClass: QTextViewCell.self)
                    cell.bgView.backgroundColor = .clear
                    cell.bgView.snp.updateConstraints { (maker) in
                        maker.height.equalTo(85)
                    }
                    cell.titleLabel.text = R.string.localizable.addressLocationDetail()
                    cell.titleLabel.snp.updateConstraints { (maker) in
                        maker.leading.equalToSuperview().offset(4.5)
                    }
                    cell.titleLabel.font = .xRegular(14)
                    cell.titleLabel.textColor = .black
                    cell.placeholdLabel.font = .xRegular(14)
                    cell.placeholdLabel.textColor = UIColor(hex: 0xc1c1c1)!
                    cell.placeholdLabel.text = R.string.localizable.addressLocationDetailPlaceHolder()
                    cell.placeholdLabel.snp.updateConstraints { (maker) in
                        maker.left.equalTo(cell.textView).offset(72.5)
                    }
                    cell.textView.backgroundColor = .clear
                    cell.textView.font = .xRegular(14)
                    cell.textView.text = model as? String
                    cell.textView.textContainerInset = UIEdgeInsets(top: 0, left: 66.5, bottom: 0, right: 0)
                    cell.countLabel.isHidden = true
                    cell.selectionStyle = .none
                    cell.textView.textColor = .x333333
                    cell.textView.rx.text.orEmpty.asObservable().subscribe(onNext: { [weak self] (text) in
                        guard let self = self else { return }
                        var temp = text.withoutNewLines.disableEmojis
                        if temp.count > 100 {
                            temp = temp[safe: 0..<100] ?? temp
                        }
                        cell.countLabel.text = "\(temp.count)/100"
                        let address = self.viewModel.addressModel.value
                        address.address = temp
                        self.viewModel.addressModel.accept(address)
                        if text.count > 0 {
                            cell.placeholdLabel.isHidden = true
                        } else {
                            cell.placeholdLabel.isHidden = false
                        }
                        if cell.textView.markedTextRange?.isEmpty ?? true {
                            cell.textView.text = temp
                        }
                    }).disposed(by: cell.disposeBag)
                    return cell
                } else {
                    let cell = tableView.dequeueReusableCell(withClass: QAddressDefaultCell.self)
                    cell.titleLabel.font = .xRegular(14)
                    cell.titleLabel.textColor = .black
                    let isOn = model as! Bool
                    cell.switchButton.isOn = isOn
                    cell.switchButton.rx.isOn
                        .changed
                        .debounce(RxTimeInterval.milliseconds(500), scheduler: MainScheduler.instance)
                        .distinctUntilChanged()
                        .subscribe(onNext: { [weak self] (isOn) in
                            self?.viewModel.cellEdit.onNext((path, isOn))
                        }).disposed(by: cell.disposeBag)
                    cell.selectionStyle = .none
                    return cell
                }
            })
        
        Observable.zip(customTableView.rx.itemSelected, customTableView.rx.modelSelected(Any.self))
            .bind { [weak self] indexPath, item in
                self!.customTableView.deselectRow(at: indexPath, animated: true)
                let section = indexPath.section
                if section == 2 {
                    self?.regionComponent.show()
                }
                self!.view.endEditing(true)
            }.disposed(by: rx.disposeBag)
        
        self.viewModel.dataModel.bind(to: customTableView.rx.items(dataSource: dataSource)).disposed(
            by: rx.disposeBag)
        self.customNavBarView.rightButton.rx.tap.bind(to: self.viewModel.saveTap).disposed(
            by: rx.disposeBag)
        
        self.addressChanged.bind(to: self.customNavBarView.rightButton.rx.isEnabled).disposed(
            by: self.rx.disposeBag)
        if let originalAddress = self.originalAddress {
            self.viewModel.addressModel.map({ model -> Bool in
                guard let name = model.addressee?.withoutSpacesAndNewLines,
                      let phone = model.telephone?.withoutSpacesAndNewLines,
                      let zone = model.areaId?.withoutSpacesAndNewLines,
                      let address = model.address?.withoutSpacesAndNewLines,
                      let areaCode = model.areaCode?.withoutNewLines,
                      let oldName = originalAddress.addressee,
                      let oldPhone = originalAddress.telephone,
                      let oldZone = originalAddress.areaId,
                      let oldAddress = originalAddress.address,
                      let oldAreaCode = originalAddress.areaCode
                else { return false }
                if !name.isEmpty && phone.count == 11 && !zone.isEmpty && !address.isEmpty {
                    return name != oldName || phone != oldPhone || zone != oldZone || address != oldAddress
                    || areaCode != oldAreaCode || model.isDefault != originalAddress.isDefault
                } else {
                    return false
                }
            }).bind(to: self.addressChanged).disposed(by: self.rx.disposeBag)
        } else {
            self.viewModel.addressModel.map({ model -> Bool in
                guard let name = model.addressee?.withoutSpacesAndNewLines,
                      let phone = model.telephone?.withoutSpacesAndNewLines,
                      let zone = model.areaId?.withoutSpacesAndNewLines,
                      let address = model.address?.withoutSpacesAndNewLines
                else { return false }
                return !name.isEmpty && phone.count == 11 && !zone.isEmpty && !address.isEmpty
            }).bind(to: self.addressChanged).disposed(by: self.rx.disposeBag)
        }
        
        self.viewModel.resultObject.subscribe(onNext: { [weak self] (action) in
            switch action {
            case .next(let model):
                self?.result?(model as? QAddressModel)
                self?.navigationController?.popViewController(animated: true)
            case .toast(let message):
                QToast(message: message)
            default:
                break
            }
        }).disposed(by: self.rx.disposeBag)
    }
    
    override func leftAction() {
        self.view.endEditing(true)
        if self.addressChanged.value {
            let alertView = CommonAlertView(title: "是否保存此次修改的信息？", message: nil)
            let cancelAction = CommonAlertAction(
                title: "不保存",
                type: .cancel
            ) { [weak self] in
                self?.navigationController?.popViewController(animated: true)
            }
            let confirmAction = CommonAlertAction(title: "保存") { [weak self] in
                self?.viewModel.saveTap.onNext(())
            }
            alertView.actions = [cancelAction, confirmAction]
            alertView.show()
            return
        }
        self.navigationController?.popViewController(animated: true)
    }
    
    // MARK: - viewLayout
    func viewLayout() {
        self.view.backgroundColor = .xFAFAFA
        let model = self.viewModel.addressModel.value
        self.customTitle = "新增地址"
        self.pageViewName = "新增地址页"
        if model.areaId != nil {
            self.customTitle = R.string.localizable.addressEditTitle()
            self.pageViewName = "地址编辑页"
        }
        self.customNavBarView.rightTitle = "保存"
        self.customNavBarView.rightButton.isEnabled = false
        self.view.addSubview(self.customTableView)
        self.customTableView.snp.makeConstraints { (maker) in
            maker.leading.trailing.bottom.equalToSuperview()
            maker.top.equalTo(NavBarHeight)
        }
    }
    
    // MARK: - lazy properties
    lazy var configs: [(String, String)] = {
        return [
            (R.string.localizable.addressConsignee(), R.string.localizable.addressConsigneePlaceHolder()),
            (R.string.localizable.addressMobile(), R.string.localizable.addressMobilePlaceHolder()),
            (R.string.localizable.addressLocation(), R.string.localizable.addressLocationPlaceHolder()),
            (R.string.localizable.addressLocationDetail(), R.string.localizable.addressLocationDetailPlaceHolder()),
            (R.string.localizable.addressSetDefaultTitle(), ""),
        ]
    }()
    
    lazy var customTableView: UITableView = {
        let tableView = UITableView(frame: .zero, style: .plain)
        tableView.si.tableViewDefault()
        let footerView = UIView(frame: CGRect(x: 0, y: 0, width: QWidthScreen, height: 45)).then {
            (view) in
            view.backgroundColor = .clear
            let totalTipsWidth =
            R.string.localizable.addressLimitExplain().si.widthForComment(font: .xRegular(12)) + 4.0 + 13.0
            let leftX = (QWidthScreen - totalTipsWidth) / 2
            //tips
            let label = UILabel().then { (label) in
                label.font = .xRegular(12)
                label.textColor = .xC1C1C1
                label.text = R.string.localizable.addressLimitExplain()
            }
            view.addSubview(label)
            //icon
            let imageView = UIImageView(image: R.image.ic_adress_tips())
            view.addSubview(imageView)
            
            //makeConstraints
            imageView.snp.makeConstraints { (maker) in
                maker.size.equalTo(CGSize(width: 13, height: 13))
                maker.leading.equalTo(leftX)
                maker.centerY.equalTo(label.snp.centerY)
            }
            label.snp.makeConstraints { (maker) in
                maker.left.equalTo(imageView.snp.right).offset(4)
                maker.centerY.equalToSuperview()
            }
        }
        tableView.tableFooterView = footerView
        tableView.contentInset = UIEdgeInsets(top: 8, left: 0, bottom: 0, right: 0)
        tableView.separatorStyle = .none
        tableView.backgroundColor = .xFAFAFA
        return tableView
    }()
    
    lazy var regionComponent = RegionSelectionComponent().then { component in
        component.regionSelected = { [weak self] address in
            let indexPath = IndexPath(row: 0, section: 2)
            self?.viewModel.cellEdit.onNext((indexPath, address))
        }
    }
}

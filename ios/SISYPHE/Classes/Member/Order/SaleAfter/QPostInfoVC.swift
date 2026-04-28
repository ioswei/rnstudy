//
//  QPostInfoVC.swift
//  SISYPHE
//
//  Created by 西西弗文化传播有限公司 on 2019/11/25.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//  寄回商品


import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QHeightZero
import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QNotification
import UIKit
import SiSYPHEUIKit

class QPostInfoVC: SBaseViewController {
    let viewModel = QSaleAfterVModel()
    var afterDetailModel = QAfterSalesDetailModel()
    var afterId: String?
    var expressId: String = "-1"
    var expressNo: String?
    
    override func rightAction() {
        if self.expressId == "-1" {
            SIToast.makeToast("请选择快递公司", .warning)
            return
        }
        if self.afterId == nil {
            SIToast.makeToast("售后ID为空", .warning)
            return
        }
        
        if self.expressNo == nil || self.expressNo!.withoutSpacesAndNewLines.count == 0 {
            SIToast.makeToast("请输入快递单号", .warning)
            return
        }
        self.viewModel.afterPost(number: self.expressNo ?? "", afterId: self.afterId ?? "", expressId: self.expressId)
    }
    
    override func viewDidLoad() {
        super.viewDidLoad()
        self.viewLayout()
        self.bindVModel()
        self.tapButton.rx.tap.subscribe(onNext: { (_) in
            if self.viewModel.expressObject.value.count == 0 {
                self.viewModel.expressList()
                return
            }
            self.companyView.dataList = self.viewModel.expressObject.value
            self.companyView.show()
        }, onError: nil, onCompleted: nil, onDisposed: nil).disposed(by: rx.disposeBag)
    }
    
    // MARK: - bindVModel
    func bindVModel() {
        viewModel.resultObject.subscribe(onNext: { (action) in
            switch action {
            case .toast(let message):
                QToast(message: message)
                break
            case .next(nil):
                QNotification.post(name: QNotificationKey.orderFresh.name, object: nil)
                QLink.dismiss()
                break
            default:
                break
            }
        }, onError: nil, onCompleted: nil, onDisposed: nil).disposed(by: rx.disposeBag)
        
        numberField.rx.text.orEmpty.subscribe(onNext: { (text) in
            self.expressNo = text
        }, onError: nil, onCompleted: nil, onDisposed: nil).disposed(by: rx.disposeBag)
        
        numberField.visiButton.rx.tap.subscribe(onNext: { (_) in
            self.numberField.clear()
        }, onError: nil, onCompleted: nil, onDisposed: nil).disposed(by: rx.disposeBag)
        
        viewModel.expressList()
    }
    
    // MARK: - viewLayout
    func viewLayout() {
        view.backgroundColor = .xFAFAFA
        self.customTitle  = "寄回商品"
        self.customNavBarView.barRightStyle = .textSingleEdit
        
        self.view.addSubview(customTableView)
        self.customTableView.register(cellWithClass: QAfterReturnAdressCell.self)
        self.customTableView.register(cellWithClass: QAfterGoodsSubCell.self)
        self.customTableView.register(cellWithClass: QAfterDetailSegmentTitleCell.self)
        self.customTableView.register(cellWithClass: QAfterDetailTipCell.self)
        self.customTableView.register(cellWithClass: QAfterDetailSegmentTitleCell.self)
        self.customTableView.register(cellWithClass: QAfterSendBackTitleCell.self)
        
        self.footerView.addSubview(numberField)
        self.footerView.addSubview(tapButton)
        self.footerView.addSubview(numberField)
        
        self.footerView.frame = CGRect(x: 0, y: 0, width: self.view.width, height: 108)
        self.customTableView.tableFooterView =   self.footerView
        self.customTableView.snp.makeConstraints { (make) in
            make.left.right.bottom.equalToSuperview()
            make.top.equalTo(NavBarHeight)
        }
        
        self.footerView.addSubview(companyField)
        self.companyField.snp.makeConstraints { (make) in
            make.top.equalTo(0)
            make.left.right.width.equalToSuperview()
            make.height.equalTo(54)
        }
        
        self.footerView.addSubview(tapButton)
        self.tapButton.snp.makeConstraints { (make) in
            make.left.right.width.equalToSuperview()
            make.top.equalTo(0)
            make.height.equalTo(54)
        }
        
        
        self.numberField.snp.makeConstraints { (make) in
            make.top.equalTo(companyField.snp.bottom)
            make.left.right.equalToSuperview()
            make.height.equalTo(54)
        }
    }
    
    // MARK: - lazy properties
    lazy var footerView: UIView = {
        let view = UIView()
        view.backgroundColor = .white
        return view
    }()
    
    lazy var tapButton: UIButton = {
        let view = UIButton()
        
        return view
    }()
    
    lazy var companyField: QTextField = {
        let view = QTextField()
        view.isEnabled = false
        view.backgroundColor = .clear
        view.placeholder = R.string.localizable.expressCompanyPlacehodler()
        view.setPlaceHolderTextColor(.x7A7A7A)
        view.textColor = .black
        view.font = .xLight(14)
        view.keyboardType = .asciiCapable
        view.returnKeyType = .next
        view.clearButtonMode = .whileEditing
        view.bottomBorder.backgroundColor = .xE5E5E5
        view.leftViewMode = .always
        view.textInsets.left = 95
        view.textInsets.right = 30
        view.beginView.frame = CGRect(x: 0, y: 0, width: 75.fit, height: 30.fit)
        view.leftInset = UIEdgeInsets(top: 0, left: 16, bottom: 0, right: 0)
        view.beginView.textColor = .black
        view.beginView.font = .xRegular(14)
        view.beginView.text = R.string.localizable.expressCompanyTitle()
        view.rightViewMode = .always
        view.textAlignment = .right
        view.visiButton.setImage(R.image.ic_more_gray(), for: .normal)
        view.visiButton.frame = CGRect(x: 0, y: 0, width: 24, height: 24)
        view.rightInset = UIEdgeInsets(top: 0, left: 0, bottom: 0, right: 16)
        view.borderBottomInset = UIEdgeInsets(top: 0, left: 15.fit, bottom: 0, right: 15.fit)
        view.visiButton.isUserInteractionEnabled = false
        
        return view
    }()
    
    lazy var numberField: QTextField = {
        let view = QTextField()
        view.backgroundColor = .clear
        view.placeholder = R.string.localizable.expressNumberPlacehodler()
        view.setPlaceHolderTextColor(.x7A7A7A)
        view.textColor = .black
        view.font = .xLight(14)
        view.keyboardType = .asciiCapable
        view.returnKeyType = .next
        view.rightViewMode = .whileEditing
        view.bottomBorder.backgroundColor = .xBlack(0.08)
        view.leftViewMode = .always
        view.textInsets.left = 95
        view.textInsets.right = 16
        view.beginView.frame = CGRect(x: 0, y: 0, width: 75.fit, height: 30.fit)
        view.leftInset = UIEdgeInsets(top: 0, left: 16, bottom: 0, right: 0)
        view.beginView.textColor = .black
        view.beginView.font = .xRegular(14)
        view.beginView.text = R.string.localizable.expressNumberTitle()
        view.bottomBorder.isHidden = true
        view.textAlignment = .right
        view.rightInset = UIEdgeInsets(top: 0, left: 0, bottom: 0, right: 16)
        view.visiButton.frame = CGRect(x: 0, y: 0, width: 30, height: 30)
        view.visiButton.setImage(R.image.ic_close_2(), for: .normal)
        view.visiButton.isHidden = true
        return view
    }()
    
    lazy var companyView: QCompanyView = {
        let view = QCompanyView()
        view.resultBlock = { data in
            if let dict = data as? [String:Any],
               let logisticsCompanyCode =  dict["companyCode"] as? String,
               let logisticsCompanyName =  dict["companyName"] as? String {
                self.expressId = logisticsCompanyCode
                self.companyField.text = logisticsCompanyName
            }
        }
        
        return view
    }()
    
    // MARK: - system
    override func viewWillDisappear(_ animated: Bool) {
        super.viewWillDisappear(animated)
        self.view.endEditing(true)
    }
    
    // MARK: - lazy properties
    lazy var customTableView: UITableView = {
        let view = UITableView(frame: .zero, style: .grouped)
        view.si.tableViewDefault()
        view.separatorStyle = .none
        view.si.headerView()
        view.delegate = self
        view.dataSource = self
        view.backgroundColor = .xFAFAFA
        view.contentInset = UIEdgeInsets(top: 8, left: 0, bottom: 0, right: 0)
        return view
    }()
}

extension QPostInfoVC: UITableViewDataSource, UITableViewDelegate {
    func numberOfSections(in tableView: UITableView) -> Int {
        return 2
    }
    
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        if section == 0 {
            return  self.afterDetailModel.sendBackShowDetailList.count
        }
        return 1
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let section = indexPath.section
        if section == 0 {
            let goods = self.afterDetailModel.sendBackShowDetailList[indexPath.row]
            if goods.isShowSegmentTitle == -1 {
                let cell = tableView.dequeueReusableCell(withClass: QAfterSendBackTitleCell.self)
                return cell
            } else if goods.isShowSegmentTitle == 0 {
                let cell = tableView.dequeueReusableCell(withClass: QAfterGoodsSubCell.self)
                cell.isSendBack = true
                cell.detail = true
                cell.goodsModel = goods
                return cell
            } else if goods.isShowSegmentTitle ==  1 {
                let cell = tableView.dequeueReusableCell(withClass: QAfterDetailSegmentTitleCell.self)
                cell.gifts = goods.gifts
                return cell
            } else {
                let cell = tableView.dequeueReusableCell(withClass: QAfterDetailTipCell.self)
                cell.isSendBack = true
                return cell
            }
        } else{
            let cell = tableView.dequeueReusableCell(withClass: QAfterReturnAdressCell.self)
            let shortAddress = "\(self.afterDetailModel.shortAddress ?? "")"
            cell.provincesDesLabel.text  = shortAddress

            cell.provincesLabel.text = "省市区"
            cell.detailedAddressLabel.text = "详细地址"
            cell.contactLabel.text = "联系人"

            let address = "\(self.afterDetailModel.address ?? "")"
            cell.detailedAddressDesLabel.text = address
            
            let consigneePhone = "\(self.afterDetailModel.consignee ?? "") \(self.afterDetailModel.consigneePhone ?? "")"
            cell.contactDesLabel.text = consigneePhone
            
            cell.copyAdrsssBlock = { [weak self] in
                guard let self = self else { return }
                self.afterDetailModel.copyAdrsss()
            }
            return cell
        }
    }
    
    func tableView(_ tableView: UITableView, heightForHeaderInSection section: Int) -> CGFloat {
        return QHeightZero
    }
    
    func tableView(_ tableView: UITableView, heightForFooterInSection section: Int) -> CGFloat {
        if section == 2 {
            return QHeightZero
        }
        return 8
    }
}


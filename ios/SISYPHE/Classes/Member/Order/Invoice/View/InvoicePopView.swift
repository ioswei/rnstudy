//
//  InvoiceModalView.swift
//  SISYPHE
//
//  Created by AWL on 2022/1/24.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSONEnum
import protocol HandyJSON.HandyJSON
import class RxRelay.BehaviorRelay
import class RxSwift.Observable
import protocol RxSwift.ReactiveCompatible
import enum SiSYPHEBase.PFFont
import let SiSYPHEBase.QiPhoneX
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QWidthScreen

import UIKit
import SnapKit

import RxCocoa
import SiSYPHEUIKit

enum QInvoiceType: Int, HandyJSONEnum {
    case none = -1
    ///企业发票
    case enterprise = 0
    ///个人发票
    case person = 1
}

enum QInvoiceCodeType: String, HandyJSONEnum {
    /// 普票
    case nomal = "A"
    /// 专票
    case profession = "B"
}

class InvoicePopView: QModalView {
//    var isOffline = false
    
    var resultBlock: ((InvoiceModel?, _ isNeedBtnClick: Bool) -> Void)?
    lazy var viewModel = InvoicePopVModel()
    var whetherNeedInvoice = BehaviorRelay<Bool?>(value: false)//是否需要开票
    lazy var selectTag = -1
    lazy var personView = InvoicePersonView()
    lazy var enterpriseView = InvoiceEnterpriseView()
    /// 发票编码
    lazy var code = ""
    
    lazy var orderCode = ""
//    {
//        didSet {
//            self.enterpriseView.orderCode = orderCode
//            self.personView.orderCode = orderCode
//        }
//    }
    
    lazy var popType: MyOrderActionType = .addTicket {
        didSet {
            if popType == .addTicket { //请求用户接口
                self.viewModel.getCurrentUserInvoiceInfo(orderCode)
            } else if popType == .modifyTicket { //请求修改接口
                self.saveButton.setTitle("保存", for: .normal)
                self.viewModel.getInvoiceBuyerInfoByOrderCode(orderCode: orderCode)
            } else if popType == .replaceInvoice { //请求修改接口
                self.saveButton.setTitle("保存", for: .normal)
                self.viewModel.getInvoiceBuyerInfoByOrderCode(orderCode: orderCode)
            }
        }
    }

    override init(frame: CGRect) {
        super.init(frame: frame)

        self.actonConfigUI(tag: QInvoiceType.enterprise.rawValue)

        self.personView.nameField.rx.text.bind(to: self.viewModel.personNameText).disposed(by: rx.disposeBag)
        self.personView.emailField.rx.text.bind(to: self.viewModel.personEmailText).disposed(by: rx.disposeBag)

        self.enterpriseView.nameField.rx.text.bind(to: self.viewModel.enterpriseNameText).disposed(by: rx.disposeBag)
        self.enterpriseView.emailField.rx.text.bind(to: self.viewModel.enterpriseEmaiText).disposed(by: rx.disposeBag)
        self.enterpriseView.codeField.rx.text.bind(to: self.viewModel.enterpriseCodeText).disposed(by: rx.disposeBag)

        self.enterpriseView.bankField.rx.text.bind(to: self.viewModel.enterpriseBankText).disposed(by: rx.disposeBag)
        self.enterpriseView.bankAccountField.rx.text.bind(to: self.viewModel.enterpriseAccountText).disposed(by: rx.disposeBag)
        self.enterpriseView.adressField.rx.text.bind(to: self.viewModel.enterpriseAddressText).disposed(by: rx.disposeBag)
        self.enterpriseView.phoneField.rx.text.bind(to: self.viewModel.enterpriseTelText).disposed(by: rx.disposeBag)

        self.viewModel.saveEnable.bind(to: self.saveButton.rx.isEnabled).disposed(by: self.rx.disposeBag)

        self.bind()

    }

    func bind() {
        self.viewModel.invoiceModel.skip(1).subscribe(onNext: { [weak self] model in
            guard let self = self else { return }
            
//            if model.buyerProperty == QInvoiceType.none && self.isOffline == true{
//                QToast(message: "当前订单无法线上自主开票，若需开具发票请联系对应的门店工作人员，请谅解")
//            }
            
//            if model.buyerProperty == QInvoiceType.person { //个人
                self.personView.nameField.text = model.buyerName
                self.personView.emailField.text = model.buyerRecipientMail
                self.personView.nameField.sendActions(for: .allEditingEvents)
                self.personView.emailField.sendActions(for: .allEditingEvents)
//            } else {
                self.enterpriseView.nameField.text = model.buyerName
                self.enterpriseView.emailField.text = model.buyerRecipientMail
                self.enterpriseView.codeField.text = model.buyerTaxpayerId

                self.enterpriseView.bankField.text = model.buyerBank
                self.enterpriseView.bankAccountField.text = model.buyerAccount
                self.enterpriseView.adressField.text = model.buyerAddress
                self.enterpriseView.phoneField.text = model.buyerTel

                self.enterpriseView.nameField.sendActions(for: .allEditingEvents)
                self.enterpriseView.emailField.sendActions(for: .allEditingEvents)
                self.enterpriseView.codeField.sendActions(for: .allEditingEvents)
                self.enterpriseView.bankField.sendActions(for: .allEditingEvents)
                self.enterpriseView.bankAccountField.sendActions(for: .allEditingEvents)
                self.enterpriseView.adressField.sendActions(for: .allEditingEvents)
                self.enterpriseView.phoneField.sendActions(for: .allEditingEvents)
//            }
            self.selectTag = -1
            self.actonConfigUI(tag: model.buyerProperty.rawValue)

            self.personView.invoiceModel = model
            self.enterpriseView.invoiceModel = model
            self.viewModel.invoicCodeType = model.appInvoiceType.code
//            self.personView.searchPopView.dismiss()
//            self.enterpriseView.searchPopView.dismiss()
            
        }).disposed(by: self.rx.disposeBag)

    }

    func actonConfigUI(tag: Int) {
        if self.selectTag == tag {
            return
        }
//        self.endEditing(true)
        self.selectTag = tag
        self.personView.updateBtnUI(tag)
        self.enterpriseView.updateBtnUI(tag)
        if tag == QInvoiceType.person.rawValue {
            self.viewModel.invoicType = .person
            self.viewModel.invoicCodeType = self.personView.selInvoiceModel.code
            
            self.personView.isHidden = false
            self.enterpriseView.isHidden = true
            self.personView.backgroundScrollView.contentOffset.y = self.enterpriseView.backgroundScrollView.contentOffset.y
        } else {
            self.viewModel.invoicType = .enterprise
            self.viewModel.invoicCodeType = self.enterpriseView.selInvoiceModel.code
            
            self.personView.isHidden = true
            self.enterpriseView.isHidden = false
            self.enterpriseView.backgroundScrollView.contentOffset.y = self.personView.backgroundScrollView.contentOffset.y
        }
    }

    // MARK: - viewLayout
    override func viewLayout() {
        super.viewLayout()
        self.backgroundColor = .xBlack(0.5)
        self.backViewHeight = QHeightScreen * 0.85
        self.titleLabel.isHidden = false
        self.lineView.isHidden = true
        self.titleLabel.text = "开票详情"

        backView.addSubview(personView)
        personView.actionBlock = { [weak self] (tag) in
            guard let self = self else { return }
            if let tag = tag as? Int {
                self.actonConfigUI(tag: tag)
            }
        }
        personView.actionTypeBlock = { [weak self] (tag) in
            guard let self = self else { return }
            if let tag = tag as? Int {
                self.enterpriseView.updateInvoiceTypeBtnUI(tag)
                self.personView.updateInvoiceTypeBtnUI(tag)
                self.viewModel.invoicCodeType = self.personView.selInvoiceModel.code
            }
        }
        
        backView.addSubview(enterpriseView)
        enterpriseView.isHidden = true
        enterpriseView.actionBlock = { [weak self] (tag) in
            guard let self = self else { return }
            if let tag = tag as? Int {
                self.actonConfigUI(tag: tag)
            }
        }
        enterpriseView.actionTypeBlock = { [weak self] (tag) in
            guard let self = self else { return }
            if let tag = tag as? Int {
                self.enterpriseView.updateInvoiceTypeBtnUI(tag)
                self.personView.updateInvoiceTypeBtnUI(tag)
                self.viewModel.invoicCodeType = self.enterpriseView.selInvoiceModel.code
            }
        }
        
        var bottomBtnWidth = (QWidthScreen - 32 - 23)/2
        whetherNeedInvoice.asDriver()
            .skip(1)
            .drive(onNext: {[weak self] (isShow) in
                guard let self = self else { return }
                if isShow.value == true {
                    self.backView.addSubview(self.noNeedButton)
                    self.noNeedButton.snp.makeConstraints { (make) in
                        make.leading.equalToSuperview().offset(16)
                        make.height.equalTo(44)
                        make.width.equalTo(bottomBtnWidth)
                        make.bottom.equalToSuperview().offset(QiPhoneX ? -40 : -16)
                    }
                } else {
                    //不展示不需要了按钮
                    bottomBtnWidth = QWidthScreen - 32
                }
                self.backView.addSubview(self.saveButton)
                self.saveButton.snp.makeConstraints { (make) in
                    make.trailing.equalToSuperview().offset(-16)
                    make.height.equalTo(44)
                    make.width.equalTo(bottomBtnWidth)
                    make.bottom.equalToSuperview().offset(QiPhoneX ? -40 : -16)
                }
            })
            .disposed(by: rx.disposeBag)


        personView.snp.makeConstraints { (make) in
            make.left.right.equalToSuperview()
            make.top.equalToSuperview().offset(64)
            let bottom = QiPhoneX ? 40 : 16

            make.bottom.equalTo(-bottom - 44)
        }

        enterpriseView.snp.makeConstraints { make in
            make.edges.equalTo(personView)
        }

        NotificationCenter.default.rx.notification(UIResponder.keyboardWillChangeFrameNotification)
            .take(until: self.rx.deallocated).subscribe { (notification) in
            if let keyRect = (notification.element?.userInfo?[UIResponder.keyboardFrameEndUserInfoKey] as? NSValue)?.cgRectValue {
                var offsetY: CGFloat  = 0
                if keyRect.origin.y == QHeightScreen {
                    offsetY = 0
                } else {
                    offsetY = QHeightScreen * 0.1
                }
                self.personView.remakeBottomView(isEdit: keyRect.origin.y != QHeightScreen)
                self.enterpriseView.remakeBottomView(isEdit: keyRect.origin.y != QHeightScreen)

                self.backView.transform = CGAffineTransform(translationX: 0, y: -offsetY)

            }
        }.disposed(by: rx.disposeBag)

        self.noNeedButton.rx.tap.subscribe(onNext: {[weak self] (_) in
            guard let self = self else { return }

            self.personView.nameField.text = ""
            self.personView.emailField.text = ""

            self.enterpriseView.nameField.text = ""
            self.enterpriseView.emailField.text = ""
            self.enterpriseView.codeField.text = ""

            self.enterpriseView.bankField.text = ""
            self.enterpriseView.bankAccountField.text = ""
            self.enterpriseView.adressField.text = ""
            self.enterpriseView.phoneField.text = ""

            self.personView.nameField.sendActions(for: .allEditingEvents)
            self.personView.emailField.sendActions(for: .allEditingEvents)
            self.enterpriseView.nameField.sendActions(for: .allEditingEvents)
            self.enterpriseView.emailField.sendActions(for: .allEditingEvents)
            self.enterpriseView.codeField.sendActions(for: .allEditingEvents)
            self.enterpriseView.bankField.sendActions(for: .allEditingEvents)
            self.enterpriseView.bankAccountField.sendActions(for: .allEditingEvents)
            self.enterpriseView.adressField.sendActions(for: .allEditingEvents)
            self.enterpriseView.phoneField.sendActions(for: .allEditingEvents)

//            self.saveButton.isEnabled = false
            self.resultBlock?(nil, true)
            self.dismiss()
        }).disposed(by: self.rx.disposeBag)

        self.saveButton.rx.tap.subscribe { [weak self](_) in
            guard let self = self else { return }

            if self.viewModel.invoicType == .person { //个人
                if !(self.viewModel.result.person.buyerRecipientMail.isValidEmail) {
                    SIToast.makeToast("邮箱格式不正确", .failure)
                    return
                }
            } else {

                if !(self.viewModel.result.enterprise.buyerRecipientMail.isValidEmail) {
                    SIToast.makeToast("邮箱格式不正确", .failure)
                    return
                }
                let count = self.viewModel.result.enterprise.buyerTaxpayerId.count
                if count == 15 || count == 17 || count == 18 || count == 20 {
                }else{
                    if self.viewModel.invoicCodeType == .nomal && count == 0 {
                    } else {
                        SIToast.makeToast("纳税人识别号填写不符合规范，请准确填写", .failure)
                        return
                    }
                }
            }

            if self.orderCode.count > 0 {
                self.viewModel.result.person.orderCode = self.orderCode
                self.viewModel.result.enterprise.orderCode = self.orderCode
            }
            
            if self.code.count > 0 {
                self.viewModel.result.person.code = self.code
                self.viewModel.result.enterprise.code = self.code
            }
            
            if self.popType == .replaceInvoice {
                var vmodel = self.viewModel.result.enterprise
                if self.viewModel.invoicType == .person {
                    vmodel = self.viewModel.result.person
                }
                self.viewModel.changeInvoiceInfo(model: vmodel) { [weak self] in
                    guard let self = self else { return }
                    self.resultBlock?(vmodel, false)
                    self.dismiss()
                }
            } else {
                if self.viewModel.invoicType == .person {
                    self.resultBlock?(self.viewModel.result.person, false)
                } else {
                    self.resultBlock?(self.viewModel.result.enterprise, false)
                }
                self.dismiss()
            }
        }.disposed(by: self.rx.disposeBag)
    }

    lazy var buttons: [NoHighlightButton] = {
        var views: [NoHighlightButton] = []
        let titles = [R.string.localizable.invoicePerson(), R.string.localizable.invoiceEnterprise()]
        for index in 0 ..< 2 {
            let view = NoHighlightButton()
            view.cornerRadius = 2
            view.borderColor = .clear
            view.borderWidth = 0.5
            view.si.backgroundColor(UIColor(hex: 0xF0F0F0), for: .normal)
            view.si.backgroundColor(UIColor.xE91331.withAlphaComponent(0.05), for: .selected)
            view.setTitleColor(.x7A7A7A, for: .normal)
            view.setTitleColor(.xE91331, for: .selected)
            view.titleLabel?.font = PFFont.pingFangSCRegular.of(size: 12)
            view.setTitle(titles[index], for: .normal)
            view.tag = 100 + index
            views.append(view)
        }
        return views
    }()

    lazy var noNeedButton: UIButton = {
        let view = UIButton()
        view.setTitle("不需要了", for: .normal)
        view.setTitleColor(UIColor.x046626, for: .normal)
        view.titleLabel?.font = .xRegular(14)
        view.cornerRadius = 4
        view.backgroundColor = UIColor.clear
        view.layer.borderColor = UIColor.x046626.cgColor
        view.layer.borderWidth = 0.5
        return view
    }()

    lazy var saveButton: UIButton = {
        let view = UIButton()
        view.setTitle("确定", for: .normal)
        view.setTitleColor(.white, for: .normal)
        view.titleLabel?.font = .xMedium(14)
        view.cornerRadius = 4
        view.si.backgroundColor(.xD9D9D9, for: .disabled)
        view.si.backgroundColor(UIColor.x046626, for: .normal)
        return view
    }()
}


class InvoicePopVModel: InvoiceOrderViewModel {

    lazy var invoicType = QInvoiceType.person {
        didSet {
            self.result.person.buyerProperty = invoicType
            self.result.enterprise.buyerProperty = invoicType
            //用于触发Observable.combineLatest
            personNameText.accept(result.person.buyerName)
        }
    }
    
    lazy var invoicCodeType = QInvoiceCodeType.nomal {
        didSet {
            self.result.person.appInvoiceTypeCode = invoicCodeType
            self.result.enterprise.appInvoiceTypeCode = invoicCodeType
            //用于触发Observable.combineLatest
            personNameText.accept(result.person.buyerName)
        }
    }

    let personNameText = BehaviorRelay<String?>(value: nil)
    let personEmailText = BehaviorRelay<String?>(value: nil)

    let enterpriseNameText = BehaviorRelay<String?>(value: nil)//发票抬头
    let enterpriseEmaiText = BehaviorRelay<String?>(value: nil)//电子邮箱
    let enterpriseCodeText = BehaviorRelay<String?>(value: nil)//纳税人识别号

    let enterpriseBankText = BehaviorRelay<String?>(value: nil)//开户银行
    let enterpriseAccountText = BehaviorRelay<String?>(value: nil)//银行账户
    let enterpriseAddressText = BehaviorRelay<String?>(value: nil)//企业地址
    let enterpriseTelText = BehaviorRelay<String?>(value: nil)//企业电话

    let saveEnable = BehaviorRelay(value: true)

    lazy var result = (person: InvoiceModel(), enterprise: InvoiceModel())

    func filterTextField(text: String?) -> Bool {
        if text == nil || text!.withoutSpacesAndNewLines.count == 0 {
            return false
        }
        return true
    }

    override init() {
        super.init()
        // 个人
        let personNameVaild = BehaviorRelay(value: true)
        personNameText.map { (text) -> Bool in
           self.result.person.buyerName = text ?? ""
           return self.filterTextField(text: text)

        }.bind(to: personNameVaild).disposed(by: rx.disposeBag)

        let personEmailVaild = BehaviorRelay(value: true)
        personEmailText.map({ (text) -> Bool in
            let tempText = text?.replacingOccurrences(of: " ", with: "") ?? ""
            self.result.person.buyerRecipientMail = tempText
            return self.filterTextField(text: tempText)
        }).bind(to: personEmailVaild).disposed(by: rx.disposeBag)

        // 企业
        let enterpriseNameVaild = BehaviorRelay(value: true)
        enterpriseNameText.map { (text) -> Bool in
            self.result.enterprise.buyerName = text ?? ""
            return self.filterTextField(text: text)
        }.bind(to: enterpriseNameVaild).disposed(by: rx.disposeBag)

        let enterpriseEmailVaild = BehaviorRelay(value: true)
        enterpriseEmaiText.map({ (text) -> Bool in
            let tempText = text?.replacingOccurrences(of: " ", with: "") ?? ""
            self.result.enterprise.buyerRecipientMail = tempText
            return self.filterTextField(text: tempText)
        }).bind(to: enterpriseEmailVaild).disposed(by: rx.disposeBag)

        let enterpriseCodeVaild = BehaviorRelay(value: true)
        enterpriseCodeText.map({ (text) -> Bool in
            self.result.enterprise.buyerTaxpayerId = text ?? ""
            return self.filterTextField(text: text)
        }).bind(to: enterpriseCodeVaild).disposed(by: rx.disposeBag)

        let enterpriseBankVaild = BehaviorRelay(value: true)
        enterpriseBankText.map({ (text) -> Bool in
            self.result.enterprise.buyerBank = text ?? ""
            return self.filterTextField(text: text)
        }).bind(to: enterpriseBankVaild).disposed(by: rx.disposeBag)

        let enterpriseAccountVaild = BehaviorRelay(value: true)
        enterpriseAccountText.map({ (text) -> Bool in
            self.result.enterprise.buyerAccount = text ?? ""
            return self.filterTextField(text: text)
        }).bind(to: enterpriseAccountVaild).disposed(by: rx.disposeBag)

        let enterpriseAddressVaild = BehaviorRelay(value: true)
        enterpriseAddressText.map({ (text) -> Bool in
            self.result.enterprise.buyerAddress = text ?? ""
            return self.filterTextField(text: text)
        }).bind(to: enterpriseAddressVaild).disposed(by: rx.disposeBag)

        let enterpriseTelVaild = BehaviorRelay(value: true)
        enterpriseTelText.map({ (text) -> Bool in
            self.result.enterprise.buyerTel = text ?? ""
            return self.filterTextField(text: text)
        }).bind(to: enterpriseTelVaild).disposed(by: rx.disposeBag)


         Observable.combineLatest(
            personNameVaild,
            personEmailVaild,
            enterpriseNameVaild,
            enterpriseEmailVaild,
            enterpriseCodeVaild
        ) {
            if self.invoicType == .person {
                return $0 && $1
            } else {
                if self.invoicCodeType == .profession {
                    return $2 && $3 && $4
                } else {
                    return $2 && $3
                }
            }
        }.share(replay: 1)
            .bind(to: saveEnable).disposed(by: rx.disposeBag)
    }
    
    func searchCompany(name: String ,responseBlock: (([InvoiceSearchModel]) -> Void)? = nil) {
        QNetworking.request(QOrderApi.invoiceSearch(parameters: ["name":name]).mapi) { response in
            if response.code == .success {
                let responseList = response.transform(
                    type: InvoiceSearchModel.self, data: response.data as? [Any]
                ) ?? [InvoiceSearchModel]()
                responseBlock?(responseList)
            } else {
                responseBlock?([InvoiceSearchModel]())
            }
        }
    }
}

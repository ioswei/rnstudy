//
//  InvoiceBaseView.swift
//  SISYPHE
//
//  Created by 王科茗 on 2024/3/20.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import enum SiSYPHEBase.PFFont
import typealias SiSYPHEBase.FunctionParam
import typealias SiSYPHEBase.Function
import let SiSYPHEBase.QWidthScreen
import let SiSYPHEBase.kMargin
import UIKit


class InvoiceBaseView: UIView {
    var actionBlock: FunctionParam?
    var actionTypeBlock: FunctionParam?
    
    let kTextFieldLeft: CGFloat = 110
    let kTitleTFLeft: CGFloat = 1
    lazy var viewModel = InvoicePopVModel()
    
    /// 记录上次公司名称
    var preText = ""

    lazy var backgroundScrollView = UIScrollView().then({ $0.showsVerticalScrollIndicator = false })
    
//    lazy var orderCode = "" {
//        didSet {
//            self.viewModel.getCurrentUserInvoiceInfo(orderCode)
//        }
//    }
    /// 当前选中类型
    var selInvoiceModel: InvoiceNewTypeModel = InvoiceNewTypeModel() {
        didSet {
            /// “普票”时非必填。“专票”时必填
            if selInvoiceModel.code == .profession { /// 专票时，只能显示单位
                titleTypeLeftBtn.isHidden = true
                self.titleTypeRightBtn.snp.remakeConstraints { make in
                    make.width.equalTo(48)
                    make.height.equalTo(26)
                    make.left.equalTo(kTextFieldLeft)
                    make.centerY.equalToSuperview()
                }
                let attr = NSMutableAttributedString(string: "*纳税人识别号")
                attr.addAttribute(.foregroundColor, value: UIColor.xE91331, range: NSRange(location: 0, length: 1))
                self.codeField.beginView.attributedText = attr
                actionBlock?(self.titleTypeRightBtn.tag)
            } else {
                titleTypeLeftBtn.isHidden = false
                self.titleTypeRightBtn.snp.remakeConstraints { make in
                    make.width.equalTo(48)
                    make.height.equalTo(26)
                    make.left.equalTo(titleTypeLeftBtn.snp.right).offset(8)
                    make.centerY.equalToSuperview()
                }
                self.codeField.beginView.text = "纳税人识别号"
            }
        }
    }
    /// 当前选中button
    var selInvoiceButton: UIButton = UIButton()
    
    var invoiceModel: InvoiceModel = InvoiceModel() {
        didSet {
            invoiceTypeRightBtn.isHidden = false
            invoiceTypeLeftBtn.isHidden = false
            selButtonLayoutUI(sender: invoiceTypeLeftBtn, isSelect: true)
            if invoiceModel.appInvoiceTypeList.count == 1 {
                let item0 = invoiceModel.appInvoiceTypeList[0]
                if item0.code == .nomal {
                    self.invoiceTypeLeftBtn.setTitle(item0.name, for: .normal)
                    invoiceTypeRightBtn.isHidden = true
                    self.selInvoiceModel = item0
                    updateInvoiceTypeBtnUI(0)
                } else {
                    self.invoiceTypeRightBtn.setTitle(item0.name, for: .normal)
                    invoiceTypeLeftBtn.isHidden = true
                    self.selInvoiceModel = item0
                    updateInvoiceTypeBtnUI(1)
                }
            } else if invoiceModel.appInvoiceTypeList.count == 2{
                let item0 = invoiceModel.appInvoiceTypeList[0]
                let item1 = invoiceModel.appInvoiceTypeList[1]
                self.invoiceTypeLeftBtn.setTitle(item0.name, for: .normal)
                self.invoiceTypeRightBtn.setTitle(item1.name, for: .normal)
                selButtonLayoutUI(sender: invoiceTypeRightBtn, isSelect: false)
                self.selInvoiceModel = item0
                if invoiceModel.appInvoiceType.code == .nomal {
                    updateInvoiceTypeBtnUI(0)
                } else {
                    updateInvoiceTypeBtnUI(1)
                }
            }
        }
    }
    
    lazy var contentView = UIView()
    
    lazy var bottomTextView = UIView().then { view in
        var tipLabel = UILabel.label(.xRegular(12), textColor: .x333333, text: "发票须知：")
        var textView = UIView()
        view.addSubviews([tipLabel,textView])
        tipLabel.snp.makeConstraints { make in
            make.top.equalTo(12)
            make.left.equalTo(kMargin)
        }
        textView.snp.makeConstraints { make in
            make.top.equalTo(tipLabel.snp.bottom)
            make.left.right.bottom.equalToSuperview()
        }

        var tagLabel: UILabel?
        for index in 0...5 {

            var title = ""
            if index == 0 {
                title = "开票信息请务必准确填写，如因本人信息填写有误导致的无效开票，不予重新开具"
            } else if index == 1 {
                title = "依照税局最新开票法规，发票开具均为明细"
            } else if index == 2 {
                title = "发票金额为消费者实付款金额，优惠金额部分不在开票范围内"
            } else if index == 3 {
                title = "发票金额为0将不开具发票"
            } else if index == 4 {
                title = "若产生商品售后，将自动冲红该发票，若需重开发票，可再次提交申请"
            } else if index == 5 {
                title = "电子发票将会在订单下所有包裹确认收货后进行开具"
            }

            var label = UILabel.label(.xRegular(12), textColor: .x7A7A7A, text: title)
            label.numberOfLines = 0
            var dotsView = UIView()
            dotsView.backgroundColor = UIColor.adapterColor("#78797A")
            dotsView.si.viewRadius(2)

            textView.addSubviews([label,dotsView])

            label.snp.makeConstraints { make in
                if let tagLabel = tagLabel {
                    make.top.equalTo(tagLabel.snp.bottom).offset(6)
                } else {
                    make.top.equalTo(8)
                }
                make.left.equalTo(28)
                make.right.equalTo(-23)
                if index == 5 {
                    make.bottom.equalToSuperview()
                }
            }

            dotsView.snp.makeConstraints { make in
                make.width.height.equalTo(4)
                make.left.equalTo(kMargin)
                make.top.equalTo(label).offset(4)
            }

            tagLabel = label
        }

    }
    
    lazy var titleTypeLeftBtn = NoHighlightButton().then { button in
        let imageSize =  CGSize.init(width: 48, height: 26)
        button.setTitle("个人", for: .normal)
        button.titleLabel?.font = .xRegular(12)
        button.setTitleColor(.x7A7A7A, for: .normal)
        button.setTitleColor(.x046626, for: .selected)
        button.setBackgroundImage(UIImage.init(color: .xF0F0F0,
                                                size: imageSize), for: .normal)
        button.setBackgroundImage(UIImage.init(color: UIColor.adapterColor("#046626",0.05),
                                                size: imageSize), for: .selected)
        button.si.viewRadius(2.0)
        button.tag = QInvoiceType.person.rawValue
        button.borderWidth = 0.5
    }

    lazy var titleTypeRightBtn = NoHighlightButton().then { button in
        let imageSize =  CGSize.init(width: 48, height: 26)
        button.setTitle("单位", for: .normal)
        button.titleLabel?.font = .xRegular(12)
        button.setTitleColor(.x7A7A7A, for: .normal)
        button.setTitleColor(.x046626, for: .selected)
        button.setBackgroundImage(UIImage.init(color: .xF0F0F0,
                                                size: imageSize), for: .normal)
        button.setBackgroundImage(UIImage.init(color: UIColor.adapterColor("#046626",0.05),
                                                size: imageSize), for: .selected)
        button.si.viewRadius(2.0)
        button.tag = QInvoiceType.enterprise.rawValue
        button.borderWidth = 0.5
    }
    
    lazy var invoiceTypeLeftBtn = NoHighlightButton().then { button in
        let imageSize =  CGSize.init(width: 96, height: 26)
        button.setTitle("电子普通发票", for: .normal)
        button.titleLabel?.font = .xRegular(12)
        button.setTitleColor(.x7A7A7A, for: .normal)
        button.setTitleColor(.x046626, for: .selected)
        button.setBackgroundImage(UIImage.init(color: .xF0F0F0,
                                                size: imageSize), for: .normal)
        button.setBackgroundImage(UIImage.init(color: UIColor.adapterColor("#046626",0.05),
                                                size: imageSize), for: .selected)
        button.si.viewRadius(2.0)
        button.tag = 0
        button.borderWidth = 0.5
        button.isHidden = true
        button.addTarget(self, action: #selector(invoiceClick), for: .touchUpInside)
    }

    lazy var invoiceTypeRightBtn = NoHighlightButton().then { button in
        let imageSize =  CGSize.init(width: 96, height: 26)
        button.setTitle("电子专用发票", for: .normal)
        button.titleLabel?.font = .xRegular(12)
        button.setTitleColor(.x7A7A7A, for: .normal)
        button.setTitleColor(.x046626, for: .selected)
        button.setBackgroundImage(UIImage.init(color: .xF0F0F0,
                                                size: imageSize), for: .normal)
        button.setBackgroundImage(UIImage.init(color: UIColor.adapterColor("#046626",0.05),
                                                size: imageSize), for: .selected)
        button.si.viewRadius(2.0)
        button.tag = 1
        button.borderWidth = 0.5
        button.isHidden = true
        button.addTarget(self, action: #selector(invoiceClick), for: .touchUpInside)
    }
    
    /// 点击发票类型
    @objc func invoiceClick(sender: UIButton) {
        if sender == self.selInvoiceButton {
            return
        }
        actionTypeBlock?(sender.tag)
    }
    
    func updateInvoiceTypeBtnUI(_ tag: Int) {
        if tag == 0 {
            selButtonLayoutUI(sender: self.invoiceTypeRightBtn, isSelect: false)
            selButtonLayoutUI(sender: self.invoiceTypeLeftBtn, isSelect: true)
            self.selInvoiceModel = self.invoiceModel.appInvoiceTypeList[tag]
            self.selInvoiceButton = self.invoiceTypeLeftBtn
        } else {
            selButtonLayoutUI(sender: self.invoiceTypeLeftBtn, isSelect: false)
            selButtonLayoutUI(sender: self.invoiceTypeRightBtn, isSelect: true)
            if self.invoiceModel.appInvoiceTypeList.count == 1 {
                self.selInvoiceModel = self.invoiceModel.appInvoiceTypeList[0]
            } else {
                self.selInvoiceModel = self.invoiceModel.appInvoiceTypeList[tag]
            }
            self.selInvoiceButton = self.invoiceTypeRightBtn
        }
    }
    
    func selButtonLayoutUI(sender: UIButton, isSelect: Bool) {
        sender.isSelected = isSelect
        if isSelect {
            sender.borderColor = .x046626
        } else {
            sender.borderColor = .xF0F0F0
        }
    }
    
    func typeBtnClick(_ tag: Int) {
        updateBtnUI(tag)
        actionBlock?(tag)
    }
    
    func updateBtnUI(_ tag: Int) {
        if tag == QInvoiceType.person.rawValue {//个人
            selButtonLayoutUI(sender: titleTypeLeftBtn, isSelect: true)
            selButtonLayoutUI(sender: titleTypeRightBtn, isSelect: false)
            
        } else {//企业
            selButtonLayoutUI(sender: titleTypeLeftBtn, isSelect: false)
            selButtonLayoutUI(sender: titleTypeRightBtn, isSelect: true)
        }
    }

    lazy var invoiceTitleLbl = UILabel().then { rightLabel in
        rightLabel.textColor = .x333333
        rightLabel.font = .xRegular(14)
    }
    
    ///发票类型
    lazy var invoiceTopView = UIView().then { view in
        view.backgroundColor = UIColor.white
        var leftLabel = UILabel()
        leftLabel.textColor = UIColor.black
        leftLabel.font = .xRegular(14)
        leftLabel.text = "发票类型"

        var lineView = UIView()
        lineView.backgroundColor = .xF0F0F0

        view.addSubviews([leftLabel, invoiceTitleLbl, lineView])
        
        view.addSubviews([leftLabel, self.invoiceTypeLeftBtn, self.invoiceTypeRightBtn, lineView])

        self.invoiceTypeLeftBtn.snp.makeConstraints { make in
            make.width.equalTo(96)
            make.height.equalTo(26)
            make.left.equalTo(kTextFieldLeft)
            make.centerY.equalToSuperview()
        }
        self.invoiceTypeRightBtn.snp.makeConstraints { make in
            make.width.equalTo(96)
            make.height.equalTo(26)
            make.left.equalTo(invoiceTypeLeftBtn.snp.right).offset(8)
            make.centerY.equalToSuperview()
        }
        
        leftLabel.snp.makeConstraints { make in
//            make.left.equalTo(kMargin)
            make.centerY.left.equalToSuperview()
        }
//        invoiceTitleLbl.snp.makeConstraints { make in
//            make.left.equalTo(kTextFieldLeft)
//            make.centerY.equalToSuperview()
//        }
        lineView.snp.makeConstraints { make in
            make.bottom.left.right.equalToSuperview()
            make.height.equalTo(0.5)
        }
    }
    
    ///抬头类型
    lazy var titleTypeView = UIView().then { view in
        view.backgroundColor = UIColor.white
        
        var leftLabel = UILabel()
        leftLabel.textColor = UIColor.black
        leftLabel.font = .xRegular(14)
        let attr = NSMutableAttributedString(string: "*抬头类型")
        attr.addAttribute(.foregroundColor, value: UIColor.xE91331, range: NSRange(location: 0, length: 1))
        leftLabel.attributedText = attr

        var lineView = UIView()
        lineView.backgroundColor = .xF0F0F0

        view.addSubviews([leftLabel, self.titleTypeLeftBtn, self.titleTypeRightBtn, lineView])
        leftLabel.snp.makeConstraints { make in
//            make.left.equalTo(kMargin)
            make.centerY.left.equalToSuperview()
        }
        self.titleTypeLeftBtn.snp.makeConstraints { make in
            make.width.equalTo(48)
            make.height.equalTo(26)
            make.left.equalTo(kTextFieldLeft)
            make.centerY.equalToSuperview()
        }
        self.titleTypeRightBtn.snp.makeConstraints { make in
            make.width.equalTo(48)
            make.height.equalTo(26)
            make.left.equalTo(titleTypeLeftBtn.snp.right).offset(8)
            make.centerY.equalToSuperview()
        }

        lineView.snp.makeConstraints { make in
            make.bottom.left.right.equalToSuperview()
            make.height.equalTo(0.5)
        }
    }
    
    ///发票内容
    lazy var invoiceContentView = UIView().then { view in
        view.backgroundColor = UIColor.white
        var leftLabel = UILabel()
        leftLabel.textColor = UIColor.black
        leftLabel.font = .xRegular(14)
        let attr = NSMutableAttributedString(string: "*发票内容")
        attr.addAttribute(.foregroundColor, value: UIColor.xE91331, range: NSRange(location: 0, length: 1))
        leftLabel.attributedText = attr

        var rightLabel = UILabel()
        rightLabel.textColor = .x333333
        rightLabel.font = .xRegular(14)
        rightLabel.text = "商品明细"

        var lineView = UIView()
        lineView.backgroundColor = .xF0F0F0
        
        view.addSubviews([leftLabel, rightLabel, lineView])
        leftLabel.snp.makeConstraints { make in
            make.centerY.left.equalToSuperview()
        }
        rightLabel.snp.makeConstraints { make in
            make.left.equalTo(kTextFieldLeft)
            make.centerY.equalToSuperview()
        }
        lineView.snp.makeConstraints { make in
            make.bottom.left.right.equalToSuperview()
            make.height.equalTo(0.5)
        }
    }
    
    ///发票抬头
    lazy var nameField: QTextField = {
        let view = QTextField()
        view.placeholder = "请输入抬头名称"
        view.setPlaceHolderTextColor(.xCCCCCC)
        view.textColor = .x333333
        view.font = .xRegular(14)
        view.keyboardType = .default
//        view.returnKeyType = .next
        view.clearButtonMode = .whileEditing
        view.bottomBorder.backgroundColor = .xE5E5E5
        view.leftViewMode = .always
        view.textInsets.left = kTextFieldLeft
        view.textInsets.right = 20
        view.leftInset = UIEdgeInsets(top: 0, left: kTitleTFLeft, bottom: 0, right: 0)
        view.beginView.frame = CGRect(x: 0, y: 0, width: 120, height: 30)
        view.beginView.textColor = UIColor.black
        view.beginView.font = PFFont.pingFangSCRegular.of(size: 14)

        let attr = NSMutableAttributedString(string: "*发票抬头")
        attr.addAttribute(.foregroundColor, value: UIColor.xE91331, range: NSRange(location: 0, length: 1))
        view.beginView.attributedText = attr
        
        view.addTarget(self, action: #selector(nameDidChanged), for: .editingChanged)
        view.addTarget(self, action: #selector(nameDidEnd), for: .editingDidEnd)

        return view
    }()
    
    ///电子邮箱
    lazy var emailField: QTextField = {
        let view = QTextField()
        view.placeholder = "用来接收电子发票邮件"
        view.setPlaceHolderTextColor(.xCCCCCC)
        view.textColor = .x333333
        view.font = .xRegular(14)
        view.keyboardType = .emailAddress
        view.autocorrectionType = .no
//        view.returnKeyType = .next
        view.clearButtonMode = .whileEditing
        view.bottomBorder.backgroundColor = .xE5E5E5
        view.leftViewMode = .always
        view.textInsets.left = kTextFieldLeft
        view.textInsets.right = 20
        view.leftInset = UIEdgeInsets(top: 0, left: kTitleTFLeft, bottom: 0, right: 0)
        view.beginView.frame = CGRect(x: 0, y: 0, width: 120, height: 30)
        view.beginView.textColor = UIColor.black
        view.beginView.font = PFFont.pingFangSCRegular.of(size: 14)

        let attr = NSMutableAttributedString(string: "*电子邮箱")
        attr.addAttribute(.foregroundColor, value: UIColor.xE91331, range: NSRange(location: 0, length: 1))
        view.beginView.attributedText = attr

        return view
    }()
    
    /// 搜索框弹窗
    lazy var searchPopView = InvoiceSearchPopView().then { view in
        view.frame = CGRect.init(x: 0, y: 0, width: QWidthScreen-32, height: InvoiceSearchCell.cellHeight*4+12)
        view.si.add(cornerRadius: 4, shadowColor: .xBlack(0.05), shadowOffset: CGSize.init(width: 0, height: 1), shadowRadius: 4)
        view.isHidden = true
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        layoutUI()
        
        self.titleTypeLeftBtn.rx.tap.subscribe { [weak self](btn) in
            guard let self = self else { return }
            self.typeBtnClick(self.titleTypeLeftBtn.tag)
        }.disposed(by: self.rx.disposeBag)

        self.titleTypeRightBtn.rx.tap.subscribe { [weak self](btn) in
            guard let self = self else { return }
            self.typeBtnClick(self.titleTypeRightBtn.tag)
        }.disposed(by: self.rx.disposeBag)
        
        self.typeBtnClick(self.titleTypeLeftBtn.tag)
        
//        self.viewModel.invoiceModel.skip(1).subscribe(onNext: { [weak self] model in
//            guard let `self` = self else { return }
//            //发票信息
//            self.invoiceTitleLbl.text = model.invoiceType?.desc ?? ""
//           
//        }).disposed(by: self.rx.disposeBag)
        
        self.searchPopView.choseResultBlock = { [weak self] model in
            guard let self = self else { return }
            self.preText = model.buyerName
            self.nameField.text = model.buyerName
            self.codeField.text = model.buyerTaxpayerId
            self.bankField.text = model.buyerBank
            self.bankAccountField.text = model.buyerAccount
            self.adressField.text = model.buyerAddress
            self.phoneField.text = model.buyerTel
            
            self.nameField.sendActions(for: .allEditingEvents)
            self.codeField.sendActions(for: .allEditingEvents)
            self.bankField.sendActions(for: .allEditingEvents)
            self.bankAccountField.sendActions(for: .allEditingEvents)
            self.adressField.sendActions(for: .allEditingEvents)
            self.phoneField.sendActions(for: .allEditingEvents)
            
            self.endEditing(true)
            self.searchPopView.dismiss()
        }
        
        self.moreChooseView.rx.tap().subscribe { [weak self](btn) in
            guard let self = self else { return }
            self.isFold = !self.isFold
        }.disposed(by: self.rx.disposeBag)
    }
    
    func layoutUI() {
        self.backgroundColor = UIColor.white

        self.addSubview(self.backgroundScrollView)
        self.backgroundScrollView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        self.backgroundScrollView.addSubview(self.contentView)
        self.contentView.snp.makeConstraints { (maker) in
            maker.edges.equalToSuperview()
            maker.width.equalTo(self)
        }
        
        self.backgroundScrollView.addSubview(self.searchPopView)
        
        self.contentView.addSubviews([invoiceTopView,titleTypeView,invoiceContentView,nameField,emailField,bottomTextView])
        
        invoiceTopView.snp.makeConstraints { make in
            make.left.equalTo(kMargin)
            make.right.equalTo(-kMargin)
            make.height.equalTo(60)
            make.top.equalToSuperview()
        }

        titleTypeView.snp.makeConstraints { make in
            make.left.right.height.equalTo(invoiceTopView)
            make.top.equalTo(invoiceTopView.snp.bottom)
        }

        invoiceContentView.snp.makeConstraints { make in
            make.left.right.height.equalTo(invoiceTopView)
            make.top.equalTo(titleTypeView.snp.bottom)
        }

        nameField.snp.makeConstraints { make in
            make.left.right.height.equalTo(invoiceTopView)
            make.top.equalTo(invoiceContentView.snp.bottom)
        }
        
        self.searchPopView.snp.makeConstraints { make in
            make.top.equalTo(nameField.snp.bottom).offset(-2)
            make.centerX.equalTo(self.contentView)
            make.width.equalTo(QWidthScreen-32)
            make.height.equalTo(InvoiceSearchCell.cellHeight*4+12)
        }

        emailField.snp.makeConstraints { make in
            make.left.right.height.equalTo(invoiceTopView)
            make.top.equalTo(nameField.snp.bottom)
        }

        bottomTextView.snp.makeConstraints { make in
            make.top.equalTo(emailField.snp.bottom)
            make.bottom.equalTo(-42)
            make.left.right.equalToSuperview()
        }
    }
    
    @objc func nameDidChanged(textField: UITextField) {
        if (textField.text?.count ?? 0) >= 2 && textField.isFirstResponder && self.preText != textField.text ?? "" && titleTypeLeftBtn.isSelected == false {
            self.viewModel.searchCompany(name: textField.text ?? "") {[weak self] models in
                guard let self = self else { return }
                self.searchPopView.show()
                self.searchPopView.configSearchData(models: models, searchKey: textField.text ?? "")
            }
        } else {
            self.searchPopView.dismiss()
        }
        self.preText = textField.text ?? ""
    }
    
    @objc func nameDidEnd(textField: UITextField) {
        self.searchPopView.dismiss()
    }
    
    /// 弹出提示
    @objc func noticePop() {
        noticeAlertView.show()
    }
    
    func remakeBottomView(isEdit: Bool){
        if isEdit {
            bottomTextView.snp.remakeConstraints { make in
                make.top.equalTo(emailField.snp.bottom)
                make.bottom.equalTo(-110).priority(.high)
                make.left.right.equalToSuperview()
            }
        } else {
            bottomTextView.snp.remakeConstraints { make in
                make.top.equalTo(emailField.snp.bottom)
                make.bottom.equalTo(-42).priority(.high)
                make.left.right.equalToSuperview()
            }
        }
        self.bottomTextView.layoutIfNeeded()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    /// 企业信息
    lazy var moreTitleLabel = UILabel.label(.xRegular(12), textColor: .xD7A462, text: "更多选填项")

    ///纳税人识别号
    lazy var codeField: QTextField = {
        let view = QTextField()
        view.placeholder = "请输入纳税人识别号"
        view.setPlaceHolderTextColor(.xCCCCCC)
        view.textColor = .x333333
        view.font = .xRegular(14)
        view.keyboardType = .asciiCapable
//        view.returnKeyType = .next
        view.clearButtonMode = .never
        view.bottomBorder.backgroundColor = .xE5E5E5
        view.leftViewMode = .always
        view.textInsets.left = kTextFieldLeft
        view.textInsets.right = 20
        view.leftInset = UIEdgeInsets(top: 0, left: kTitleTFLeft, bottom: 0, right: 0)
        view.beginView.frame = CGRect(x: 0, y: 0, width: 120, height: 30)
        view.beginView.textAlignment = .justified
        view.beginView.textColor = UIColor.black
        view.beginView.font = PFFont.pingFangSCRegular.of(size: 14)
        view.delegate = self
        view.addTarget(self, action: #selector(codeDidChange), for: .editingChanged)
        let attr = NSMutableAttributedString(string: "*纳税人识别号")
        attr.addAttribute(.foregroundColor, value: UIColor.xE91331, range: NSRange(location: 0, length: 1))
        view.beginView.attributedText = attr
        
        let noticeButton = NoHighlightButton().then { button in
            button.setImage(R.image.invoice_code_notice(), for: .normal)
            button.addTarget(self, action: #selector(noticePop), for: .touchUpInside)
        }
        view.addSubview(noticeButton)
        noticeButton.snp.makeConstraints { make in
            make.right.top.bottom.equalToSuperview()
            make.width.equalTo(38)
        }
        
        return view
    }()
    
    lazy var moreImageArrow = UIImageView().then {
        $0.image = EFIconFontSisypheTool.imageIconFont(.iconArrowDown, 16, UIColor.adapterColor("#D7A462"), nil)
        $0.isUserInteractionEnabled = true
    }

    /// 更多选填项
    lazy var moreChooseView = UIView().then { view in
        view.backgroundColor = UIColor.white
        view.addSubviews([moreTitleLabel, self.moreImageArrow])
        moreTitleLabel.snp.makeConstraints { make in
            make.centerX.equalToSuperview().offset(-10)
            make.centerY.equalToSuperview().offset(10)

        }
        self.moreImageArrow.snp.makeConstraints { make in
            make.width.height.equalTo(12)
            make.centerY.equalTo(moreTitleLabel)
            make.left.equalTo(moreTitleLabel.snp.right).offset(4)
        }
    }

    ///开户银行
    lazy var bankField: QTextField = {
        let view = QTextField()
        view.placeholder = "请输入开户银行名称"
        view.setPlaceHolderTextColor(.xCCCCCC)
        view.textColor = .x333333
        view.font = .xRegular(14)
        view.keyboardType = .default
//        view.returnKeyType = .next
        view.clearButtonMode = .whileEditing
        view.bottomBorder.backgroundColor = .xE5E5E5
        view.leftViewMode = .always
        view.textInsets.left = kTextFieldLeft
        view.textInsets.right = 20
        view.leftInset = UIEdgeInsets(top: 0, left: kTitleTFLeft, bottom: 0, right: 0)
        view.beginView.frame = CGRect(x: 0, y: 0, width: 85, height: 30)
        view.beginView.textAlignment = .justified
        view.beginView.textColor = UIColor.black
        view.beginView.font = PFFont.pingFangSCRegular.of(size: 14)
        view.beginView.text = "开户银行"

        view.beginView.si.lineHeight(15)
        view.isSecureTextEntry = false
        view.isHidden = true
        return view
    }()

    ///银行账户
    lazy var bankAccountField: QTextField = {
        let view = QTextField()
        view.placeholder = "请输入开户银行账户"
        view.setPlaceHolderTextColor(.xCCCCCC)
        view.textColor = .x333333
        view.font = .xRegular(14)
        view.keyboardType = .default
//        view.returnKeyType = .next
        view.clearButtonMode = .whileEditing
        view.bottomBorder.backgroundColor = .xE5E5E5
        view.leftViewMode = .always
        view.textInsets.left = kTextFieldLeft
        view.textInsets.right = 20
        view.leftInset = UIEdgeInsets(top: 0, left: kTitleTFLeft, bottom: 0, right: 0)
        view.beginView.frame = CGRect(x: 0, y: 0, width: 85.fit, height: 30.fit)
        view.beginView.textAlignment = .justified
        view.beginView.textColor = UIColor.black
        view.beginView.font = PFFont.pingFangSCRegular.of(size: 14)
        view.beginView.text = "银行账户"

        view.beginView.si.lineHeight(15)
        view.isSecureTextEntry = false
        view.isHidden = true
        return view
    }()

    ///企业地址
    lazy var adressField: QTextField = {
        let view = QTextField()
        view.placeholder = "请输入营业执照上注册地址"
        view.setPlaceHolderTextColor(.xCCCCCC)
        view.textColor = .x333333
        view.font = .xRegular(14)
        view.keyboardType = .default
//        view.returnKeyType = .next
        view.clearButtonMode = .whileEditing
        view.bottomBorder.backgroundColor = .xE5E5E5
        view.leftViewMode = .always
        view.textInsets.left = kTextFieldLeft
        view.textInsets.right = 20
        view.leftInset = UIEdgeInsets(top: 0, left: kTitleTFLeft, bottom: 0, right: 0)
        view.beginView.frame = CGRect(x: 0, y: 0, width: 85, height: 30)
        view.beginView.textAlignment = .justified
        view.beginView.textColor = UIColor.black
        view.beginView.font = PFFont.pingFangSCRegular.of(size: 14)
        view.beginView.text = "企业地址"

        view.beginView.si.lineHeight(15)
        view.isSecureTextEntry = false
        view.isHidden = true
        return view
    }()

    ///企业电话
    lazy var phoneField: QTextField = {
        let view = QTextField()
        view.placeholder = "请输入税务登记的电话号码"
        view.setPlaceHolderTextColor(.xCCCCCC)
        view.textColor = .x333333
        view.font = .xRegular(14)
        view.keyboardType = .asciiCapable
//        view.returnKeyType = .next
        view.clearButtonMode = .whileEditing
        view.bottomBorder.backgroundColor = .xE5E5E5
        view.leftViewMode = .always
        view.textInsets.left = kTextFieldLeft
        view.textInsets.right = 20
        view.leftInset = UIEdgeInsets(top: 0, left: kTitleTFLeft, bottom: 0, right: 0)
        view.beginView.frame = CGRect(x: 0, y: 0, width: 85, height: 30)
        view.beginView.textAlignment = .justified
        view.beginView.textColor = UIColor.black
        view.beginView.font = PFFont.pingFangSCRegular.of(size: 14)
        view.beginView.text = "企业电话"

        view.beginView.si.lineHeight(15)
        view.isSecureTextEntry = false
        view.isHidden = true
        return view
    }()
    
    lazy var noticeAlertView = InvoiceCodeNoticeAlertView()
    
    var isFold = false {
        didSet {
            if isFold { //展开
                self.moreImageArrow.transform = CGAffineTransform.init(rotationAngle: CGFloat(Double.pi))
                moreTitleLabel.text = "收起选填项"

                bankField.isHidden = false
                bankAccountField.isHidden = false
                adressField.isHidden = false
                phoneField.isHidden = false

                bankField.snp.remakeConstraints { make in
                    make.left.right.height.equalTo(invoiceTopView)
                    make.top.equalTo(codeField.snp.bottom)
                }

                bankAccountField.snp.remakeConstraints { make in
                    make.left.right.height.equalTo(invoiceTopView)
                    make.top.equalTo(bankField.snp.bottom)
                }

                adressField.snp.remakeConstraints { make in
                    make.left.right.height.equalTo(invoiceTopView)
                    make.top.equalTo(bankAccountField.snp.bottom)
                }

                phoneField.snp.remakeConstraints { make in
                    make.left.right.height.equalTo(invoiceTopView)
                    make.top.equalTo(adressField.snp.bottom)
                }

                moreChooseView.snp.remakeConstraints { make in
                    make.left.right.equalTo(invoiceTopView)
                    make.height.equalTo(44)
                    make.top.equalTo(phoneField.snp.bottom)
                }

            } else { //收起
                moreTitleLabel.text = "更多选填项"
                moreChooseView.snp.remakeConstraints { make in
                    make.left.right.equalTo(invoiceTopView)
                    make.height.equalTo(44)
                    make.top.equalTo(codeField.snp.bottom)
                }

                self.moreImageArrow.transform = CGAffineTransform.identity

                bankField.isHidden = true
                bankAccountField.isHidden = true
                adressField.isHidden = true
                phoneField.isHidden = true

            }
        }
    }
}


extension InvoiceBaseView: UITextFieldDelegate {
    /// 只能输数字
    func textField(_ textField: UITextField, shouldChangeCharactersIn range: NSRange, replacementString string: String) -> Bool {
        let filterCharacter = CharacterSet(charactersIn: kNumberStringInputAllow)
        let filtered = string.components(separatedBy: filterCharacter).joined()
        return filtered == ""
    }
    
    @objc func codeDidChange(textField: UITextField) {
        if let text = textField.text?.uppercased() {
            textField.text = text
        }
    }
    
    func textFieldShouldReturn(_ textField: UITextField) -> Bool {
        textField.endEditing(true)
        return true
    }
}

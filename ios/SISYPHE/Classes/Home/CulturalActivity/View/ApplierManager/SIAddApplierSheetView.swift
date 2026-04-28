//
//  SIAddApplierSheetView.swift
//  SISYPHE
//
//  Created by blank on 2025/2/21.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import SiSYPHEUIKit
import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QWidthScreen
import RxKeyboard
import typealias SiSYPHEBase.FunctionParam
import IQKeyboardManagerSwift

class SIAddApplierSheetView: QModalView {

    var addApplierBlock: FunctionParam?
    
    /// 原始高度
    private let originalHeight: CGFloat = 436.sfit
    
    private var keyboardHeight: CGFloat = 0
    private let idTitleArray = ["身份证", "港澳居民往来内地通行证", "台胞证", "护照"]
    private let filterNumber = [18, 11, 10, 9] /// id位数
    private var selectedIndex: Int = 0
    
    private var viewModel: ApplyComfirmViewModel = ApplyComfirmViewModel()
    
    // 身份类型popView
//    private lazy var idTypePopView = SIIdTypePopView(frame: .zero).then { view in
//        
//    }
    private lazy var idTypePikerView = SIPickerView()
    
    private lazy var navigationBar: SITopNavigationView = {
        let navigationBar = SITopNavigationView()
        navigationBar.title = "新增报名人"
        return navigationBar
    }()
    
    private lazy var mainScrollView: UIScrollView = {
        let view = UIScrollView()
        view.showsVerticalScrollIndicator = false
        view.alwaysBounceHorizontal = false
        return view
    }()
    
    private lazy var bottomView: UIView = {
        let view = UIView()
        return view
    }()
    
    private lazy var cardRightView: UIView = {
        let view = UIView()
        let button = UIButton()
        button.setImage(SIKitIcon(.chevron_down).withTintColor(.color_text_icon_black_4), for: .normal)
        view.addSubview(button)
        button.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 24, height: 24).sfit)
            make.edges.equalToSuperview()
        }
        return view
    }()
    
    /// 证件类型
    private lazy var cardTextFeild: SITextFiledView = {
        let view = SITextFiledView(style: .vertical, fieldStyle: .border, limit: 0, right: cardRightView)
        view.showlimit = false
        view.textField.showLimit = false
        view.showSupple = false
        view.textField.showClearButton = false
        view.textField.field.text = "身份证"
        view.markLabel.text = "证件类型"
        view.textField.field.isEnabled = false
        return view
    }()
    
    /// 证件类型点击按钮
    private lazy var identityTypeActionButton = UIButton()
    
    private lazy var nameTextFeild: SITextFiledView = {
        let view = SITextFiledView(style: .vertical, fieldStyle: .border, limit: 0, right: nil)
        view.showlimit = false
        view.textField.showLimit = false
        view.showSupple = false
        view.textField.placeholder = "请输入"
        view.markLabel.text = "真实姓名"
        view.delegate = self
        return view
    }()
    
    private lazy var cardNumberTextFeild: SITextFiledView = {
        let view = SITextFiledView(style: .vertical, fieldStyle: .border, limit: 0, right: nil)
        view.showlimit = false
        view.textField.showLimit = false
        view.showSupple = false
        view.textField.placeholder = "请输入"
        view.textField.field.keyboardType = .asciiCapable
        view.markLabel.text = "证件号码"
        view.delegate = self
        return view
    }()
    
    private lazy var checkbox = UIButton().then { button in
        button.setImage(UIImage.creatOptionImage(.checkBox, false, false), for: .normal)
        button.setImage(UIImage.creatOptionImage(.checkBox, true, false), for: .selected)
//        button.setImage(R.image.applier_manager_agree_nor(), for: .normal)
//        button.setImage(R.image.applier_manager_agree_sel(), for: .selected)
        button.si.setEnlargeEdge(top: 10, bottom: 10, left: 10, right: 10)
        button.addTarget(self, action: #selector(checkboxAction), for: .touchUpInside)
    }
    
    private lazy var protocolButton = UIButton().then { button in
        button.titleLabel?.font = .font_label_02_400()
        button.setTitle("《实名须知》", for: .normal)
        button.setTitleColor(UIColor.color_text_icon_brand_primary, for: .normal)
        button.addTarget(self, action: #selector(protocolAction), for: .touchUpInside)
    }
    
    private lazy var agreeView = UIView().then { view in
        view.addSubview(self.checkbox)
        self.checkbox.snp.makeConstraints { maker in
            maker.leading.centerY.equalToSuperview()
            maker.width.height.equalTo(20.sfit)
            maker.top.bottom.equalToSuperview()
        }
        
        let label = UILabel()
        label.font = .font_label_02_400()
        label.textColor = .color_text_icon_black_1
        label.text = "勾选表示已阅读并同意"
        view.addSubview(label)
        label.snp.makeConstraints { maker in
            maker.centerY.equalToSuperview()
            maker.left.equalTo(self.checkbox.snp.right).offset(SpacingMacro.spacing_xs)
        }
        
        view.addSubview(protocolButton)
        protocolButton.snp.makeConstraints { maker in
            maker.left.equalTo(label.snp.right)
            maker.firstBaseline.equalTo(label)
        }
    }
    
    private lazy var sureButton: SIBoxButton = {
        let sureButton = SIBoxButton(type: .solid, size: .L)
        sureButton.setTitle("确定", .normal, .center)
        sureButton.addTarget(self, action: #selector(sureScreenButtonPressed), for: .touchUpInside)
        return sureButton
    }()
    
    private lazy var agreeWebBottomView = UIView().then { view in
        view.backgroundColor = .white
        view.frame = CGRect(x: 0, y: QHeightScreen - 52 - QHeightBottom - 14, width: QWidthScreen, height: 66+QHeightBottom)
        view.addSubview(agreeBackButton)
    }
    
    /// 协议知道了按钮
    private lazy var agreeBackButton = UIButton().then { button in
        button.qk.setProperty(font: .xRegular(14), title: "知道了", fontColor: .white, frame: CGRect(x: 16, y: 14, width: QWidthScreen - 32, height: 40))
        button.cornerRadius = 4
        button.backgroundColor = .adapterColor("#004F23")
        button.rx.tap.subscribe(onNext: { [weak self] _ in
            self?.agreeWeb.navigationController?.popViewController(animated: true)
        }).disposed(by: self.rx.disposeBag)
    }
    
    private lazy var agreeWeb: QWebVC = {
        let agreeWeb = QWebVC()
        return agreeWeb
    }()
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        bind()
    }
    
    override func viewLayout() {
        super.viewLayout()
        
        backViewHeight = originalHeight
        let right = UIButton(type: .custom)
        right.setImage(SIKitIcon(.close_regular).si.imageWithTintColor(color: .color_text_icon_black_1), for: .normal)
        // 添加右侧按钮
        navigationBar.addRightButton(barButton: right) {[weak self] in
            self?.dismiss()
        }
        
        backView.addSubview(navigationBar)
        navigationBar.snp.makeConstraints { make in
            make.top.left.right.equalToSuperview()
            make.height.equalTo(SINavigationBar.height)
        }
        
        backView.addSubview(mainScrollView)
        mainScrollView.snp.makeConstraints { make in
            make.top.equalTo(navigationBar.snp.bottom)
            make.left.equalTo(SpacingMacro.spacing_m)
            make.right.equalTo(-SpacingMacro.spacing_m)
        }
        
        mainScrollView.addSubview(cardTextFeild)
        cardTextFeild.snp.makeConstraints { make in
            make.top.equalTo(mainScrollView.snp.top)
            make.left.right.equalToSuperview()
            make.width.equalTo(mainScrollView.snp.width).offset(-0.1)
        }
        
        mainScrollView.addSubview(identityTypeActionButton)
        identityTypeActionButton.snp.makeConstraints { make in
            make.left.right.top.bottom.equalTo(cardTextFeild.textField)
        }
        
        mainScrollView.addSubview(nameTextFeild)
        nameTextFeild.snp.makeConstraints { make in
            make.left.right.equalTo(cardTextFeild)
            make.top.equalTo(cardTextFeild.snp.bottom).offset(SpacingMacro.spacing_xl)
        }
        
        mainScrollView.addSubview(cardNumberTextFeild)
        cardNumberTextFeild.snp.makeConstraints { make in
            make.left.right.equalTo(cardTextFeild)
            make.top.equalTo(nameTextFeild.snp.bottom).offset(SpacingMacro.spacing_xl)
            make.bottom.equalToSuperview()
        }
        
        backView.addSubview(bottomView)
        bottomView.snp.makeConstraints { make in
            make.top.equalTo(mainScrollView.snp.bottom).offset(SpacingMacro.spacing_xl)
            make.left.right.equalTo(cardTextFeild)
            make.bottom.equalToSuperview().offset(-SpacingMacro.spacing_m)
        }
        
        bottomView.addSubview(agreeView)
        agreeView.snp.makeConstraints { make in
            make.left.right.equalTo(cardTextFeild)
            make.top.equalToSuperview()
        }
        
        bottomView.addSubview(sureButton)
        sureButton.snp.makeConstraints { make in
            make.left.right.equalTo(cardTextFeild)
            make.top.equalTo(agreeView.snp.bottom).offset(SpacingMacro.spacing_xs)
            make.height.equalTo(40.sfit)
            make.bottom.equalToSuperview()
        }
        
    }
    
    private func bind() {
        idTypePikerView.delegate = self
        let params = ["type": "1"]
        Tracker.track(event: SysAnalyticsCulturalActivitiesEventName.xxfactivity_newpaticipants_type.rawValue, properties: params)
        identityTypeActionButton.rx.tap.subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
//            let rectInMainScrollView = CGRect(x: cardTextFeild.x, y: cardTextFeild.bottom + 4, width: cardTextFeild.width, height: 150)
//            let rect = self.mainScrollView.convert(rectInMainScrollView, to: self.backView)
            self.cardTextFeild.textField.state = .selected
            self.endEditing(true)
            self.idTypePikerView.showPop()
//            self.idTypePopView.show(toView: self.backView, rect: rect)
        }).disposed(by: rx.disposeBag)
        
//        idTypePopView.dismissBlock = { [weak self] in
//            self?.cardTextFeild.textField.state = .normal
//        }
        
//        idTypePopView.selectRowBlock = { [weak self] index in
//            self?.selectedIndexCard(index: index as! Int)
//            let params = ["type": "\((self?.selectedIndex ?? 0) + 1)"]
//            Tracker.track(event: SysAnalyticsCulturalActivitiesEventName.xxfactivity_newpaticipants_type.rawValue, properties: params)
//        }
//        
//        idTypePopView.dataArray = idTitleArray
        
        RxKeyboard.instance.visibleHeight
            .drive(onNext: { [weak self] keyboardVisibleHeight in
                guard let self = self else { return }
                self.keyboardHeight = keyboardVisibleHeight
                self.updateBottomLayout()
                
            }).disposed(by: self.rx.disposeBag)
    }
    
    private func updateBottomLayout() {
        bottomView.snp.remakeConstraints { make in
            make.top.equalTo(mainScrollView.snp.bottom).offset(SpacingMacro.spacing_xl)
            make.left.right.equalTo(cardTextFeild)
            make.bottom.equalToSuperview().offset(-self.keyboardHeight-SpacingMacro.spacing_m)
        }
//        mainScrollView.snp.remakeConstraints { make in
//            make.top.equalTo(navigationBar.snp.bottom)
//            make.left.equalTo(SpacingMacro.spacing_m)
//            make.right.equalTo(-SpacingMacro.spacing_m)
//            make.bottom.equalToSuperview().offset(-self.keyboardHeight)
//        }
        var allHeight = originalHeight
        let errorHeight = UIFont.font_label_03_400().slineHeight + SpacingMacro.spacing_s

        allHeight = allHeight + (nameTextFeild.isError ? errorHeight : 0.0) + (cardNumberTextFeild.isError ? errorHeight : 0.0)
        if allHeight + self.keyboardHeight > QHeightScreen {
            let offset = allHeight + self.keyboardHeight - QHeightScreen
            backViewHeight = allHeight + keyboardHeight - offset
            return
        }
        backViewHeight = allHeight + keyboardHeight
    }
    
    
    private func selectedIndexCard(index: Int) {
        selectedIndex = index
        cardTextFeild.textField.field.text = idTitleArray[index]
    }
    
    // 获取有效证件类型
    private func fetchIdType() -> IdCardType {
        switch selectedIndex {
        case 0:
            return .idcard
        case 1:
            return .hk_card
        case 2:
            return .tw_card
        case 3:
            return .passport
        default:
            return .idcard
        }
    }
    
    /// 清楚弹窗内容
    func clearContenInfo() {
        idTypePikerView.selectRow(0)
        nameTextFeild.showSupple = false
        cardNumberTextFeild.showSupple = false
        nameTextFeild.textField.reset()
        cardNumberTextFeild.textField.reset()
        selectedIndex = 0
        checkbox.isSelected = false
        selectedIndexCard(index: 0)
    }
    
    /// 阅读并同意《实名须知》
    @objc private func checkboxAction() {
        self.checkbox.isSelected = !self.checkbox.isSelected
    }
    
    ///《实名须知》
    @objc private func protocolAction() {
        agreeWeb.urlString = QWebUrl.autonymAgree
        QLink.link(agreeWeb)
        agreeWeb.webView.scrollView.contentInset = UIEdgeInsets(top: 0, left: 0, bottom: self.agreeWebBottomView.height, right: 0)
        agreeWeb.view.addSubview(self.agreeWebBottomView)
        Tracker.track(event: SysAnalyticsCulturalActivitiesEventName.xxfactivity_newpaticipants_realnameinform.rawValue)
    }
    
    /// 确认
    @objc private func sureScreenButtonPressed() {
        if self.nameTextFeild.textField.field.text?.count == 0 {
            self.nameTextFeild.suppleLabel.text = "请输入姓名"
            self.nameTextFeild.showSupple = true
            self.nameTextFeild.isError = true
//            SIToast.makeToast("请输入姓名", .failure, false, .window)
            self.nameTextFeild.textField.state = .error
            updateBottomLayout()
            return
        }
        
        if self.cardNumberTextFeild.textField.field.text?.count == 0 {
            self.cardNumberTextFeild.suppleLabel.text = "请输入证件号"
            self.cardNumberTextFeild.showSupple = true
            self.cardNumberTextFeild.isError = true
            updateBottomLayout()
//            SIToast.makeToast("请输入证件号", .failure, false, .window)
//            self.cardNumberTextFeild.textField.state = .error
            return
        }
        
        /**
         ）身份证：18位数校验
         2）港澳居民往来内地通行证：11位数校验
         3）台胞证：10位数校验
         4）护照：9位数校验
         */
        if self.cardNumberTextFeild.textField.field.text?.count != self.filterNumber[self.selectedIndex] {
            self.cardNumberTextFeild.suppleLabel.text = "请输入正确位数的证件号"
            self.cardNumberTextFeild.showSupple = true
            self.cardNumberTextFeild.isError = true
            updateBottomLayout()
//            SIToast.makeToast("请输入正确位数的证件号", .failure, false, .window)
//            self.cardNumberTextFeild.textField.state = .error
            return
        }
        
        if self.checkbox.isSelected != true {
            SIToast.makeToast("请先阅读并同意《实名须知》", .failure, false, .window)
            return
        }
        
        // 设置新增报名人参数
        let params = ["name": self.nameTextFeild.textField.field.text ?? "",
                      "credentialsNo": self.cardNumberTextFeild.textField.field.text ?? "",
                      "credentialsType": self.fetchIdType().rawValue] as [String: Any]
        viewModel.addApplier(params: params, returnBlock: {[weak self] isSuccess in
            guard let self = self else { return }
            if isSuccess {
                self.clearContenInfo()
                self.dismiss()
                self.addApplierBlock?(params)
            }
        })
    }
    override func show() {
        super.show()
        self.nameTextFeild.textField.field.becomeFirstResponder()
        IQKeyboardManager.shared.shouldResignOnTouchOutside = false
        IQKeyboardManager.shared.enable = false
    }
    
    override func dismiss() {
        super.dismiss()
        self.endEditing(true)
        IQKeyboardManager.shared.shouldResignOnTouchOutside = true
        IQKeyboardManager.shared.enable = true
    }
}

extension SIAddApplierSheetView: SITextFiledViewDelegate {
    
    public func textFieldStateUpdate(_ textFiledView: SITextFiledView, _ state: SITextField.TextFieldState) {
        if state != .error {
            textFiledView.isError = false
            textFiledView.showSupple = false
        }
        updateBottomLayout()
    }
    
    public func textFieldEnd(_ textFiledView: SITextFiledView) {
    }
    
    func textFieldValueChange(_ textFiledView: SITextFiledView, _ textField: UITextField, _ value: String) {
        textFiledView.showSupple = false
        textFiledView.isError = false
    }
    
    func textField(_ textFiledView: SITextFiledView,
                   _ textField: UITextField, shouldChangeCharactersIn
                   range: NSRange,
                   replacementString string: String) -> Bool {
        if textFiledView == cardNumberTextFeild {
            let filterCharacter = CharacterSet(charactersIn: "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789")
            let filtered = string.components(separatedBy: filterCharacter).joined()
            return filtered == ""
        }
        return true
    }
}

extension SIAddApplierSheetView: SIPickerViewDelegate {
    func pickerViewNumberOfRows(_ pickerView: SiSYPHEUIKit.SIPickerView) -> Int {
        return idTitleArray.count
    }

    func pickerView(_ pickerView: SiSYPHEUIKit.SIPickerView, viewForRow row: Int, reusing view: UILabel) {
        view.text = idTitleArray[row]
    }

    func pickerVieweDidSelect(_ view: SiSYPHEUIKit.SIPickerView, _ row: Int) {
        self.selectedIndexCard(index: row)
        let params = ["type": "\(row + 1)"]
        Tracker.track(event: SysAnalyticsCulturalActivitiesEventName.xxfactivity_newpaticipants_type.rawValue, properties: params)
    }

    func pickerVieweDidScroll(_ view: SiSYPHEUIKit.SIPickerView, _ row: Int) {
        
    }

    func pickerViewDismiss(_ view: SiSYPHEUIKit.SIPickerView) {
        self.cardTextFeild.textField.state = .normal
    }
}

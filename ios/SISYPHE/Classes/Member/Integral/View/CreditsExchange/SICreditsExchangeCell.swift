//
//  SICreditsExchangeCell.swift
//  SISYPHE
//
//  Created by 张传海 on 2024/7/25.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import class SiSYPHEBase.BaseCell
import SiSYPHEUIKit
import RxSwift
import RxCocoa

class SICreditsExchangeCell: BaseCell {

    ///cell位置类型
    enum CEStyleEnum {
        case cart
        case check
    }
    
    /// 减号禁止图片
    private let reduceLimitImg = SIKitIcon(.minus_circle_line).si.imageWithTintColor(color: .color_text_icon_black_5)
    
    /// 加号禁止图片
    private let addLimitImg = SIKitIcon(.plus_circle_filled).si.imageWithTintColor(color: .color_text_icon_black_5)
    
    /// 加号 节流
    private let eventSubject = PublishSubject<Any>()
    
    /// 减号 节流
    private let eventReduceSubject = PublishSubject<Any>()
    
    var viewModel = SICEViewModel()
    
    /// 当前位置类型
    var styleEnum: CEStyleEnum = .cart
    
    /// 当前数据模型
    var goodsModel: IntegralGoodsModel?
    
    ///用来记录修改前的数量
    var current: Int = 0
    
    /// 最后一个cell不现实分割线
    var isShowBottomLine: Bool = true
    
    /// 是第一个元素
    var isFirstOne: Bool = false
    
    lazy var switchButton = NoHighlightButton().then { button in
        button.setImage(UIImage.creatOptionImage(.checkBox), for: .normal)
        button.setImage(UIImage.creatOptionImage(.checkBox, true), for: .selected)
        button.si.setEnlargeEdge(top: Float(12.sfit), bottom: Float(12.sfit), left: Float(12.sfit), right: Float(12.sfit))
        button.addTarget(self, action: #selector(toggleSelected(_:)), for: .touchUpInside)
    }

    lazy var goodsImgView = UIImageView().then { imgView in
        imgView.contentMode = .scaleAspectFill
        imgView.cornerRadius = SpacingMacro.radius_s
    }
    
    lazy var titleLabel = SILabel().then { label in
        label.text = "标题"
        label.textColor = .color_text_icon_black_1
        label.font = .font_body_02_400()
    }
    
    lazy var descLabel = SILabel().then { label in
        label.text = "复杂信息"
        label.textColor = .color_text_icon_black_3
        label.font = .font_body_03_400()
    }
    
    lazy var countLabel = SILabel().then { label in
        label.text = "500积分"
        label.textColor = UIColor.color_text_icon_brand_secondary
        label.font = .font_label_02_500()
    }
    
    lazy var stepperView = SIStepperView().then { view in
        view.current = 1
        view.delegate = self
        view.numTextField.delegate = self
        view.reduceButton.setImage(reduceLimitImg, for: .selected)
        view.addButton.setImage(addLimitImg, for: .selected)
    }
    
    lazy var oldCoverView = UIView().then { view in
        view.backgroundColor = .xWhite(0.2)
        view.addSubview(coverTipLabel)
        view.isHidden = true
        coverTipLabel.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 48.sfit, height: 48.sfit))
            make.center.equalToSuperview()
        }
    }
    
    lazy var coverTipLabel = UILabel(text: "已下架").then { label in
        label.textColor = .color_text_icon_white_1
        label.backgroundColor = .xBlack(0.4)
        label.cornerRadius = 24.sfit
        label.textAlignment = .center
        label.font = .font_title_05_400()
    }
    
    lazy var coverContentView = UIView().then { view in
        view.backgroundColor = .xWhite(0.4)
        view.isHidden = true
    }
    
    ///底部分割线
    lazy var bottomLine = UIView().then { view in
        view.backgroundColor = .color_line_gray_2
    }
    
    //MARK: - init funcs
    override func mounted() {
        contentView.backgroundColor = .color_background_white
        
    }
    
    override func viewLayout() {
        contentView.addSubviews([switchButton, goodsImgView, titleLabel, descLabel, countLabel, stepperView])
        switchButton.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 20.sfit, height: 20.sfit))
            make.centerY.equalToSuperview()
            make.left.equalToSuperview().offset(SpacingMacro.spacing_s)
        }
        
        goodsImgView.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 80.sfit, height: 80.sfit))
            make.left.equalTo(switchButton.snp.right).offset(SpacingMacro.spacing_s)
            make.top.equalToSuperview().offset(SpacingMacro.spacing_xs)
            make.bottom.equalToSuperview().offset(-SpacingMacro.spacing_s)
        }
        
        titleLabel.snp.makeConstraints { make in
            make.left.equalTo(goodsImgView.snp.right).offset(SpacingMacro.spacing_s)
            make.top.equalTo(goodsImgView)
            make.height.equalTo(UIFont.font_body_02_400().slineHeight)
            make.right.equalToSuperview().offset(-SpacingMacro.spacing_s)
        }
        
        descLabel.snp.makeConstraints { make in
            make.left.width.equalTo(titleLabel)
            make.top.equalTo(titleLabel.snp.bottom).offset(SpacingMacro.spacing_xxs)
            make.height.equalTo(UIFont.font_body_03_400().slineHeight)
        }
        
        countLabel.snp.makeConstraints { make in
            make.left.width.equalTo(titleLabel)
            make.bottom.equalTo(goodsImgView.snp.bottom)
            make.height.equalTo(UIFont.font_label_02_500().slineHeight)
        }
        
        stepperView.snp.makeConstraints { make in
            make.bottom.right.equalTo(countLabel)
        }
        
        goodsImgView.addSubview(oldCoverView)
        oldCoverView.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 80.sfit, height: 80.sfit))
            make.center.equalTo(goodsImgView)
        }
        
        contentView.addSubview(coverContentView)
        coverContentView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets(top: 0, left: 40.sfit, bottom: 0, right: 0))
        }
        
        contentView.addSubview(bottomLine)
        bottomLine.snp.makeConstraints { make in
            make.height.equalTo(0.5)
            make.left.equalToSuperview().offset(44.sfit)
            make.right.equalToSuperview().inset(SpacingMacro.spacing_s)
            make.bottom.equalToSuperview()
        }
        
    }
    
    //MARK: - 修改弹窗样式
    public func checkDialogCSS() {
        switchButton.isHidden = true
        countLabel.isHidden = true
        goodsImgView.snp.remakeConstraints { make in
            make.size.equalTo(CGSize(width: 80.sfit, height: 80.sfit))
            make.left.equalToSuperview()
            make.top.equalToSuperview().offset(SpacingMacro.spacing_xs)
            make.bottom.equalToSuperview().offset(-SpacingMacro.spacing_s)
        }
        
        titleLabel.snp.remakeConstraints { make in
            make.left.equalTo(goodsImgView.snp.right).offset(SpacingMacro.spacing_s)
            make.top.equalTo(goodsImgView)
            make.height.equalTo(UIFont.font_body_02_400().slineHeight)
            make.right.equalToSuperview()
        }
        
        bottomLine.snp.updateConstraints { make in
            make.right.left.equalToSuperview()
        }
    }
    
    override func bind() {
        
        ///兑换数量改变
        viewModel.refreshObject.subscribe(onNext: { [weak self] num in
            QLoadActivity.share.dismiss()
            guard let number = num as? Int, let `self` = self else {
                return
            }
            
            self.goodsModel?.number = number
            if self.goodsModel?.selected ?? false {
                self.delegate?.action?(model: self.goodsModel, additionalModel: true)
            }
            
            ///重新获取总数量 - 暂时用接口
            SICEViewModel.share.fetchScreditsExchangeAllCount()
            
        }).disposed(by: rx.disposeBag)
        
        ///节流
        eventSubject.debounce(RxTimeInterval.milliseconds(500), scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] _ in
            guard let `self` = self else { return }
            self.si.makeToast("已达到剩余兑换次数上限", .failure, false, .window)
        }).disposed(by: rx.disposeBag)
        
        ///减号节流
        eventReduceSubject.debounce(RxTimeInterval.milliseconds(500), scheduler: MainScheduler.instance).subscribe(onNext: { [weak self]  _ in
            guard let `self` = self else { return }
            self.si.makeToast("数量不能再少啦", .failure, false, .window)
        }).disposed(by: rx.disposeBag)
        
    }
    
    //MARK: - 全部选中
    /// 全部选中
    /// - Parameter selected: 选中状态
    public func setCureentSelected(_ selected: Bool){
        switchButton.isSelected = selected
        delegate?.action?(model: goodsModel, additionalModel: selected)
    }
    
    //MARK: - 切换
    /// cell点击切换选中
    /// - Parameter sender: 按钮
    @objc func toggleSelected(_ sender: UIButton) {
        sender.isSelected = !sender.isSelected
        goodsModel?.selected = sender.isSelected
        delegate?.action?(model: goodsModel, additionalModel: sender.isSelected)
    }
    
    //MARK: - funcs
    func setupModel(_ model: IntegralGoodsModel) {
        goodsModel = model
        switchButton.isSelected = model.selected
        goodsImgView.si.loadGoodsImagePath(path: model.productImgList?.first, type: .cultural)
        titleLabel.text = model.productName
        descLabel.text = model.tooltipMsg
        countLabel.text = model.stateInfoDTO?.needValueStr
        stepperView.current = model.number
        ///记录
        current = model.number
        
        ///下架状态不现实积分
        countLabel.isHidden = (model.stateInfoDTO?.shelfStatus != .UP)
        
        coverContentView.isHidden = true
        oldCoverView.isHidden = true
        ///判断不可用的各个状态
        if model.stateInfoDTO?.isSellOut ?? false || model.stateInfoDTO?.shelfStatus != .UP {
            stepperView.numTextField.isEnabled = false
            stepperView.reduceButton.isEnabled = false
            stepperView.addButton.isEnabled = false
            switchButton.isEnabled = false
            oldCoverView.isHidden = false
            coverContentView.isHidden = false
            if model.stateInfoDTO?.isSellOut ?? false {
                coverTipLabel.text = "已抢光"
            } else if model.stateInfoDTO?.shelfStatus != .UP {
                coverTipLabel.text = "已下架"
            }
        } else {
            stepperView.numTextField.isEnabled = true
            stepperView.reduceButton.isEnabled = true
            stepperView.addButton.isEnabled = true
            switchButton.isEnabled = true
            oldCoverView.isHidden = true
            coverContentView.isHidden = true
        }
        
        ///步进器按钮状态
        stepperView.reduceButton.isSelected = model.number <= 1
        if let max = model.stateInfoDTO?.userLeftAmount {
            stepperView.addButton.isSelected = model.number >= max
            stepperView.max = max
        }
        
    }
    
    ///确认修改弹窗
    public func modifyDescString(_ desc: String) {
        descLabel.text = desc
    }
    
    ///确认修改弹窗
    public func modifyStepperNum(_ num: Int) {
        stepperView.current = num
    }
    
    //MARK: - sys funcs
    override func layoutSubviews() {
        super.layoutSubviews()
        //增加圆角显示
        if isFirstOne {
            setupTopLeftRightCordaius()
        } else {
            contentView.si.roundCorners([.topLeft, .topRight], radius: 0)
        }
        
        if isShowBottomLine {
            setupBottomLeftRightCordaius()
        } else {
            contentView.si.roundCorners([.bottomLeft, .bottomRight], radius: 0)
        }
    }
}

//MARK: - <SIStepperNumExchangeDelegate>
extension SICreditsExchangeCell: SIStepperNumExchangeDelegate {
    
    func setAddButtonPressed(_ limit: Bool) -> Bool {
        if limit {
            eventSubject.onNext(())
        }
        return !limit
    }
    
    func setReduceButtonPressed(_ limit: Bool) -> Bool {
        if limit {
            eventReduceSubject.onNext(())
        }
        return !limit
    }
    
    func setTextFieldChangeValuePressed() {
        
    }
    
    
    ///步进器更改数量
    func setpperNumExchange(_ current: Int) {
        
        ///如果当前大于最大值，则默认为最大值
        var canUseNum = current
        
        if let max = goodsModel?.stateInfoDTO?.userLeftAmount, current > max {
            canUseNum = max
            goodsModel?.number = canUseNum
            stepperView.current = canUseNum
        }
        
        ///数量未变
        if self.current == canUseNum {
            return
        }
        
        ///如果是修改弹窗 不需要请求更改
        if let productCode = goodsModel?.productCode, let ruleId = goodsModel?.stateInfoDTO?.ruleId, styleEnum == .cart {
            QLoadActivity.share.loading()
            viewModel.fetchExchangeIntegralProduct(number: canUseNum, productCode: productCode, ruleId: ruleId)
        }
        
        if styleEnum == .check {
            goodsModel?.number = canUseNum
        }
        
        self.current = canUseNum
        
        ///步进器按钮状态
        stepperView.reduceButton.isSelected = canUseNum <= 1
        if let max = goodsModel?.stateInfoDTO?.userLeftAmount {
            stepperView.addButton.isSelected = canUseNum >= max
        }
        
    }
    
    //MARK: - 设置上圆角
    func setupTopLeftRightCordaius() {
        contentView.layoutIfNeeded()
        contentView.si.roundCorners([.topLeft, .topRight], radius: SpacingMacro.radius_s)
    }
    
    //MARK: - 设置下圆角
    func setupBottomLeftRightCordaius() {
        contentView.layoutIfNeeded()
        contentView.si.roundCorners([.bottomLeft, .bottomRight], radius: SpacingMacro.radius_s)
    }
    
}

//MARK: - <UITextFieldDelegate>
extension SICreditsExchangeCell: UITextFieldDelegate {
    public func textField(_ textField: UITextField, shouldChangeCharactersIn range: NSRange, replacementString string: String) -> Bool {
        // 当前文本内容
        let currentText = textField.text ?? ""
        
        // 将要变成的文本内容
        let prospectiveText = (currentText as NSString).replacingCharacters(in: range, with: string)
        
        // 检查是否是空字符串（删除所有字符）
        if prospectiveText.isEmpty {
            return true
        }
        
        // 检查是否是纯数字
        if Int(prospectiveText) != nil {
            // 检查是否以0开头且长度大于1，或单独输入0
            if prospectiveText.first == "0" && prospectiveText.count > 1 || prospectiveText == "0" {
                return false
            }
            return true
        } else {
            return false
        }
    }
    
}



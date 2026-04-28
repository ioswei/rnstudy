//
//  SKUBottomButtonsView.swift
//  SISYPHE
//
//  Created by 张传海 on 2024/12/23.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import SiSYPHEUIKit
import func SiSYPHEBase.QSafeHeightBottom
import class RxSwift.MainScheduler
import typealias RxSwift.RxTimeInterval

public protocol SKUBottomButtonsViewDelegate: AnyObject {
    func buttonAction(buttonType: SKUButtonType)
}

class SKUBottomButtonsView: UIView {
    
    lazy var contentView: UIStackView = {
        let contentView = UIStackView()
        contentView.cornerRadius = .radius_s
        contentView.spacing = 0
        contentView.alignment = .fill
        contentView.axis = .horizontal
        contentView.distribution = .fillEqually
        return contentView
    }()
    
    lazy var leftButton: NoHighlightButton = {
        let button = NoHighlightButton(type: .custom)
        button.setTitle("加入购物车", for: .normal)
        button.titleLabel?.font = .font_label_02_500()
        button.setTitleColor(.color_text_icon_brand_tertiary, for: .normal)
        button.backgroundColor = .color_background_brand_tertiary_1
        return button
    }()
    
    lazy var rightButton: SKUConfirmButton = {
        let button = SKUConfirmButton()
        button.setTitle("立即购买", for: .normal)
        button.sku_updatePrice("¥15.20")
        button.backgroundColor = .color_background_brand_tertiary_6
        return button
    }()
    
    weak var delegate: SKUBottomButtonsViewDelegate?

    override init(frame: CGRect) {
        super.init(frame: frame)
        
        viewLayout()
        bind()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func viewLayout() {
        addSubview(contentView)
        contentView.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.top.equalToSuperview().offset(SpacingMacro.spacing_s)
            make.height.equalTo(40.sfit)
        }
        
    }
    
    func bind() {
        
    }
    
    /// 设置按钮
    /// - Parameter buttons: 按钮列表
    /// - Parameter buttonInfo: 底部按钮信息
    func setupButtons(_ buttonInfo: SKUDynInfoButtonsModel) {
        contentView.removeSubviews()
        var actionButton: UIButton?
        for button in buttonInfo.buttonList {
            switch button {
            case .CART:
                let button = NoHighlightButton(type: .custom)
                button.setTitle("加入购物车", for: .normal)
                button.titleLabel?.font = .font_label_02_500()
                if buttonInfo.buttonList.count > 1 {
                    button.setTitleColor(.color_text_icon_brand_tertiary, for: .normal)
                    button.backgroundColor = .color_background_brand_tertiary_1
                } else {
                    button.setTitleColor(.color_text_icon_white_1, for: .normal)
                    button.backgroundColor = .color_background_brand_tertiary_6
                }
                actionButton = button
            case .PRESALE_NOT_STARTED:
                let button = NoHighlightButton(type: .custom)
                button.setTitle("预售未开始", for: .normal)
                button.titleLabel?.font = .font_label_02_500()
                button.setTitleColor(.color_text_icon_black_5, for: .normal)
                button.backgroundColor = .color_background_gray_3
                button.isEnabled = false
                actionButton = button
            case .BUY_PRESALE:
                let button = SKUConfirmButton()
                button.setTitle("预售购买", for: .normal)
                button.sku_updatePrice("¥\(buttonInfo.discountedPrice)")
                button.backgroundColor = .color_background_brand_tertiary_6
                actionButton = button
            case .PRESALE_SOLD_OUT:
                let button = NoHighlightButton(type: .custom)
                button.setTitle("预售售罄", for: .normal)
                button.titleLabel?.font = .font_label_02_500()
                button.setTitleColor(.color_text_icon_black_5, for: .normal)
                button.backgroundColor = .color_background_gray_3
                button.isEnabled = false
                actionButton = button
            case .ARRIVAL_REMINDER:
                let button = NoHighlightButton(type: .custom)
                button.setTitle("到货提醒", for: .normal)
                button.titleLabel?.font = .font_label_02_500()
                button.setTitleColor(.color_text_icon_white_1, for: .normal)
                button.backgroundColor = .color_background_brand_primary_6
                actionButton = button
            case .BUY_NOW:
                let button = SKUConfirmButton()
                button.setTitle("立即购买", for: .normal)
                button.sku_updatePrice("¥\(buttonInfo.discountedPrice)")
                button.backgroundColor = .color_background_brand_tertiary_6
                actionButton = button
            case .SECKILL_IN_PROGRESS:
                let button = NoHighlightButton(type: .custom)
                button.setTitle("商品正在秒杀，去看看", for: .normal)
                button.titleLabel?.font = .font_label_02_500()
                button.setTitleColor(.color_text_icon_white_1, for: .normal)
                button.backgroundColor = .color_background_brand_primary_6
                actionButton = button
            case .BUY_NOT_SUPPORTED:
                let button = NoHighlightButton(type: .custom)
                button.setTitle("商品不支持购买", for: .normal)
                button.titleLabel?.font = .font_label_02_500()
                button.setTitleColor(.color_text_icon_black_5, for: .normal)
                button.backgroundColor = .color_background_gray_3
                button.isEnabled = false
                actionButton = button
            case .SOLD_OUT:
                let button = NoHighlightButton(type: .custom)
                button.setTitle("库存不足", for: .normal)
                button.titleLabel?.font = .font_label_02_500()
                button.setTitleColor(.color_text_icon_black_5, for: .normal)
                button.backgroundColor = .color_background_gray_3
                button.isEnabled = false
                actionButton = button
            case .BUY_NOW_DISABLED:
                let button = SKUConfirmButton()
                button.setTitle("立即购买", for: .normal)
                button.sku_updatePrice("¥\(buttonInfo.discountedPrice)")
                button.backgroundColor = .color_background_brand_tertiary_6
                button.isEnabled = false
                actionButton = button
            case .CART_DISABLED:
                let button = NoHighlightButton(type: .custom)
                button.setTitle("加入购物车", for: .normal)
                button.titleLabel?.font = .font_label_02_500()
                button.setTitleColor(.color_text_icon_brand_tertiary, for: .normal)
                button.backgroundColor = .color_background_brand_tertiary_1
                button.isEnabled = false
                actionButton = button
            case .TIMED_SALE:
                let button = NoHighlightButton(type: .custom)
                button.setTitle(buttonInfo.onSaleInfo.showText, for: .normal)
                button.titleLabel?.font = .font_label_02_500()
                button.setTitleColor(.color_text_icon_black_5, for: .normal)
                button.backgroundColor = .color_background_gray_3
                actionButton = button
            case .GO_EXCHANGE:
                /// 去兑换
                let button = NoHighlightButton(type: .custom)
                button.setTitle("去兑换", for: .normal)
                button.titleLabel?.font = .font_label_02_500()
                button.setTitleColor(.color_text_icon_white_1, for: .normal)
                button.backgroundColor = .color_background_brand_tertiary_6
                actionButton = button
            case .CART_CONFIRM_CHANGE_SPEC:
                /// 选择规格 确认
                let button = NoHighlightButton(type: .custom)
                button.setTitle("确定", for: .normal)
                button.titleLabel?.font = .font_label_02_500()
                button.setTitleColor(.color_text_icon_white_1, for: .normal)
                button.backgroundColor = .color_background_brand_tertiary_6
                actionButton = button
            }
            if let actionButton = actionButton {
                actionButton.rx.tap
                    .throttle(RxTimeInterval.milliseconds(500), latest: false, scheduler: MainScheduler.instance)
                    .subscribe(onNext: { [weak self] _ in
                        self?.delegate?.buttonAction(buttonType: button)
                    }).disposed(by: rx.disposeBag)
                contentView.addArrangedSubview(actionButton)
            }
        }
    }
    
    //MARK: - 高度
    class func cellHeight() -> CGFloat {
        let bottom = QSafeHeightBottom() > 0 ? 21.sfit : 0
        return 40.sfit + bottom + SpacingMacro.spacing_s
    }
    
}


class SKUConfirmButton: UIButton {
    
    lazy var normalTitleLabel: UILabel = {
        let label = UILabel()
        label.font = .font_label_02_500()
        label.textAlignment = .center
        label.textColor = .white
        return label
    }()
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        addSubview(normalTitleLabel)
        normalTitleLabel.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets(top: 0, left: 0, bottom: 0, right: 0))
        }
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    override func setTitle(_ title: String?, for state: UIControl.State) {
        normalTitleLabel.text = title
    }
    
    override func setTitleColor(_ color: UIColor?, for state: UIControl.State) {
        normalTitleLabel.textColor = color
    }
    
    /// 设置title
    /// - Parameters:
    ///   - title: 标题
    ///   - state: 状态
    func sku_setTitle(_ title: String?, for state: UIControl.State) {
        normalTitleLabel.text = title
    }
    
    func sku_updatePrice(_ price: String?) {
        if var title = normalTitleLabel.text?.components(separatedBy: "¥").first, let calcPrice = price {
            let attr = NSMutableAttributedString(string: "\(title.trim()) ")
            attr.append(calcPrice.formatCurrency())
            normalTitleLabel.attributedText = attr
        } else {
            if let title = normalTitleLabel.text?.components(separatedBy: "¥").first {
                normalTitleLabel.text = title
            }
        }
    }
    
}

extension String {
    func formatCurrency() -> NSAttributedString {
        // 创建一个富文本字符串
        let attributedString = NSMutableAttributedString(string: self)
        
        // 设置字体样式
        let smallFont = UIFont.font_label_03_500()  // ¥和小数的字体
        let largeFont = UIFont.font_label_02_500()  // 整数的字体
        
        // 查找¥符号的位置
        if let symbolRange = self.range(of: "¥") {
            let nsRange = NSRange(symbolRange, in: self)
            attributedString.addAttribute(.font, value: smallFont, range: nsRange)
        }
        
        // 查找小数点及后续数字的位置
        if let decimalRange = self.range(of: "\\.\\d{2}", options: .regularExpression) {
            let nsRange = NSRange(decimalRange, in: self)
            attributedString.addAttribute(.font, value: smallFont, range: nsRange)
        }
        
        // 查找整数部分的位置
        if let numberRange = self.range(of: "\\d{1,3}(,\\d{3})*", options: .regularExpression) {
            let nsRange = NSRange(numberRange, in: self)
            attributedString.addAttribute(.font, value: largeFont, range: nsRange)
        }
        
        return attributedString
    }
}

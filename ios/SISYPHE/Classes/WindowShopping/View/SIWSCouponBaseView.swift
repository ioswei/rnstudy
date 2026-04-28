//
//  SIWSCouponBaseView.swift
//  SISYPHE
//
//  Created by yh on 2025/4/17.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//

import SiSYPHEUIKit
import UIKit

protocol SIWSCouponBaseViewDelegate: NSObject {
    
    /// 使用优惠券
    /// - Parameter model: 活动信息
    func useCoupon(_ model: SIWSGoodsInfoDiscountsModel)
}

class SIWSCouponBaseView: UIView {
    
    weak var delegate: SIWSCouponBaseViewDelegate?
    
    /// 是否显示去使用
    var showUseButton: Bool = true {
        didSet {
            if oldValue == showUseButton {
                return
            }
            centerView.snp.makeConstraints { make in
                make.centerY.equalToSuperview()
                make.left.equalTo(leftView.snp.right).offset(SpacingMacro.spacing_s)
                if showUseButton {
                    make.right.equalTo(-60.sfit - SpacingMacro.spacing_s - SpacingMacro.spacing_s)
                } else {
                    make.right.equalTo(-SpacingMacro.spacing_s)
                }
            }
            useButton.isHidden = !showUseButton
        }
    }
    
    var model: SIWSGoodsInfoDiscountsModel? {
        didSet {
            guard let model = model else { return }
            switch model.activityCategory {
                /// 普通折扣券
            case .NORMAL_DISCOUNT:
                configureDiscount(model.discount, "折")
                /// 满金额减现金券
            case .FULL_PRICE_MINUS_CASH:
                configureDiscount(model.discount, "元")
                /// 满数量折扣券
            case .FULL_QUANTITY_DISCOUNT:
                configureDiscount(model.discount, "折")
                /// 固定数量折扣券
            case .FIXED_QUANTITY_DISCOUNT:
                configureDiscount(model.discount, "折")
                /// 满免券
            case .FULL_QUANTITY_FREE:
                numberLabel.font = .font_title_01_500()
                numberLabel.text = model.discount
                /// 兑换券
            case .EXCHANGE:
                numberLabel.font = .font_title_01_500()
                numberLabel.text = "兑换券"
            case .NONE:
                numberLabel.text = ""
            case .CASH_VOUCHER:
                // 代金券
                configureDiscount(model.discount, "元")
            }
            timeLabel.text = "\(model.endDate)过期"
            titleLabel.text = model.activityName
        }
    }
    
    private lazy var bgImageView: UIImageView = {
        let view = UIImageView()
        view.image = UIImage(named: "ws_coupon_bg")?.resizableImage(withCapInsets: UIEdgeInsets(top: 8.sfit, left: 94.2.sfit, bottom: 8.sfit, right: 8.sfit), resizingMode: .stretch)
        view.contentMode = .scaleToFill
        return view
    }()
    
    private lazy var leftView: UIView = {
        let view = UIView()
        view.backgroundColor = .clear
        return view
    }()
    
    private lazy var numberLabel: UILabel = {
        let label = UILabel()
        label.font = .xRegular(28.sfit)
        label.textColor = .color_background_brand_tertiary_6
        label.text = "99"
        label.textAlignment = .center
        label.setContentHuggingPriority(.defaultLow, for: .horizontal)
        return label
    }()
    
    private lazy var centerView: UIView = {
        let view = UIView()
        view.backgroundColor = .clear
        return view
    }()
    
    private lazy var titleLabel: SILabel = {
        let label = SILabel()
        label.numberOfLines = 2
        label.font = .font_title_04_500()
        label.textColor = .color_text_icon_black_2
        label.text = "购《活着》满1本赠送冰箱贴"
        return label
    }()
    
    lazy var timeLabel: UILabel = {
        let label = UILabel()
        label.font = .font_label_03_400()
        label.textColor = .color_text_icon_black_4
        label.text = "2025.04.20 结束"
        label.setContentHuggingPriority(.defaultLow, for: .horizontal)
        return label
    }()
    
    lazy var chevronRightImageView: UIImageView = {
        let view = UIImageView()
        view.image = UIImage.kitIcon(.chevron_right).si.imageWithTintColor(color: .color_text_icon_black_4)
        view.setContentHuggingPriority(.required, for: .horizontal)
        return view
    }()
    
    private lazy var useButton: SIBoxButton = {
        let button = SIBoxButton(type: .solid, size: .S, block: true)
        button.setTitle("去使用", .normal)
        button.setBackgroundColor(.color_background_brand_tertiary_6, .selected)
        button.setBackgroundColor(.color_background_brand_tertiary_6, .highlight)
        button.setBackgroundColor(.color_background_brand_tertiary_6, .normal)
        button.setColor(.color_text_icon_white_1, .normal)
        button.setColor(.color_text_icon_white_1, .highlight)
        button.setColor(.color_text_icon_white_1, .selected)
        button.addTarget(self, action: #selector(useAction), for: .touchUpInside)
        button.setContentHuggingPriority(.required, for: .horizontal)
        return button
    }()
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        viewLayout()
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    override func layoutSubviews() {
        super.layoutSubviews()
    }
    
    private func viewLayout() {
        
        
        leftView.addSubviews([numberLabel])
        
        numberLabel.snp.makeConstraints { make in
            make.height.equalTo(36.sfit)
            make.centerY.equalToSuperview()
            make.left.equalTo(SpacingMacro.spacing_xs)
            make.right.equalTo(-SpacingMacro.spacing_xs)
        }
        
        addSubviews([bgImageView,
                     leftView,
                     centerView,
                     useButton])
        
        bgImageView.snp.makeConstraints { make in
            make.top.left.right.bottom.equalToSuperview()
            make.height.equalTo(82.2.sfit)
        }
        
        leftView.snp.makeConstraints { make in
            make.top.left.bottom.equalToSuperview()
            make.width.equalTo(89.7.sfit)
        }
        
        centerView.addSubviews([titleLabel,
                                timeLabel,
                                chevronRightImageView])
        centerView.snp.makeConstraints { make in
            make.centerY.equalToSuperview()
            make.left.equalTo(leftView.snp.right).offset(SpacingMacro.spacing_s)
            make.right.equalTo(-60.sfit - SpacingMacro.spacing_s - SpacingMacro.spacing_s)
        }
        
        titleLabel.snp.makeConstraints { make in
            make.top.equalTo(SpacingMacro.spacing_xs)
            make.left.right.equalToSuperview()
        }
        
        timeLabel.snp.makeConstraints { make in
            make.top.equalTo(titleLabel.snp.bottom).offset(SpacingMacro.spacing_xxs)
            make.left.equalToSuperview()
            make.height.equalTo(UIFont.font_label_03_400().slineHeight)
            make.bottom.equalTo(-SpacingMacro.spacing_xs)
        }
        
        chevronRightImageView.snp.makeConstraints { make in
            make.centerY.equalTo(timeLabel.snp.centerY)
            make.left.equalTo(timeLabel.snp.right).offset(SpacingMacro.spacing_xxs)
            make.size.equalTo(CGSize(width: 12, height: 12).sfit)
            make.right.lessThanOrEqualToSuperview()
        }
        
        useButton.snp.makeConstraints { make in
            make.centerY.equalToSuperview()
            make.right.equalTo(-SpacingMacro.spacing_s)
            make.size.equalTo(CGSize(width: 60.sfit, height: 24.sfit))
        }
    }
    
    @objc private func useAction() {
        guard let model = model else { return }
        self.delegate?.useCoupon(model)
    }
    
    private func configureDiscount(_ discountText: String, _ unit: String) {
        // 内容 数值 样式
        let discountFont =  UIFont.xbarlowBoldItalic(28.sfit)
        let discountParagraphStyle = NSMutableParagraphStyle()
        discountParagraphStyle.minimumLineHeight = 36.sfit
        discountParagraphStyle.maximumLineHeight = 36.sfit
        discountParagraphStyle.lineHeightMultiple = 0
        discountParagraphStyle.alignment = .center  // ✅ 居中
        let discountAttr: [NSAttributedString.Key: Any] = [
            .font: discountFont,
            .paragraphStyle: discountParagraphStyle
        ]
        
        let discountAttrText = NSAttributedString(string: discountText, attributes: discountAttr)
        
        var salesStringattText: NSAttributedString?
        
        if !unit.isEmpty {
            salesStringattText = NSMutableAttributedString(string: " \(unit)",
                                                           attributes: [
                                                            .font: UIFont.font_label_03_400(),
                                                            .foregroundColor: UIColor.color_background_brand_tertiary_6])
            
        }
        
        // 合并
        let finalAttr = NSMutableAttributedString()
        finalAttr.append(discountAttrText)
        if let salesStringattText = salesStringattText {
            finalAttr.append(salesStringattText)
        }
        numberLabel.attributedText = finalAttr
    }
    
}

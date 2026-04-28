//
//  SICartProductGiftsView.swift
//  SISYPHE
//
//  Created by blank on 2024/12/19.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import SiSYPHEUIKit

/// 商品赠品显示
class SICartProductGiftsView: UIView {
    
    static let height: CGFloat = 24
    
    var giftInfo: CartSkuGiftInfo = CartSkuGiftInfo() {
        didSet {
            giftTitleLabel.text = giftInfo.showText
            // 赠品状态  1更换赠品 2赠品已领完 3不满足条件
            actionButton.isHidden = giftInfo.status == 3
            giftSubTitleLabel.isHidden = giftInfo.status != 3
            giftSubTitleLabel.snp.removeConstraints()
            if giftInfo.status == 1 {
                arrrowImageView.isHidden = false
                giftTitleLabel.text = "\(giftInfo.showText)x\(giftInfo.quantity)"
                if giftInfo.conditionActivityType == .EACH_REACH_GIFT {
                    actionButton.setTitle("查看赠品", for: .normal)
                } else {
                    actionButton.setTitle("更换赠品", for: .normal)
                }
                actionButton.setTitleColor(.color_text_icon_brand_tertiary, for: .normal)
                actionButton.titleEdgeInsets = UIEdgeInsets(top: 0, left: 0, bottom: 0, right: 12.0 + SpacingMacro.spacing_xxs)
                meetTheConditions()
            } else if giftInfo.status == 2 {
                arrrowImageView.isHidden = true
                actionButton.setTitle("赠品已领完", for: .normal)
                actionButton.setTitleColor(.color_text_icon_black_4, for: .normal)
                actionButton.titleEdgeInsets = UIEdgeInsets(top: 0, left: 0, bottom: 0, right: SpacingMacro.spacing_xxs)
                meetTheConditions()
            } else if giftInfo.status == 3 {
                giftSubTitleLabel.text = "，还差\(giftInfo.needSkuQuantity)件可获得赠品"
                notMeetTheConditions()
            }
            /// 满足条件
            func meetTheConditions() {
                giftTitleLabel.snp.remakeConstraints { make in
                    make.centerY.equalToSuperview()
                    make.left.equalTo(iconView.snp.right).offset(SpacingMacro.spacing_xs)
                    make.right.lessThanOrEqualTo(actionButton.snp.left).offset(-SpacingMacro.spacing_xs)
                }
            }
            /// 未满足条件
            func notMeetTheConditions() {
                giftTitleLabel.snp.remakeConstraints { make in
                    make.centerY.equalToSuperview()
                    make.left.equalTo(iconView.snp.right).offset(SpacingMacro.spacing_xs)
//                    make.right.equalTo(giftSubTitleLabel.snp.left)
                }
                giftSubTitleLabel.snp.remakeConstraints { make in
                    make.left.equalTo(giftTitleLabel.snp.right)
                    make.centerY.equalToSuperview()
                    make.right.lessThanOrEqualTo(-SpacingMacro.spacing_xs)
                }
            }
        }
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        viewLayout()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    private func viewLayout() {

        backgroundColor = .color_background_brand_tertiary_1
        cornerRadius = .radius_s
        
        addSubviews([iconView, giftTitleLabel, giftSubTitleLabel, actionButton])
        iconView.snp.makeConstraints { make in
            make.left.top.bottom.equalToSuperview()
        }
        iconView.setContentHuggingPriority(.defaultHigh, for: .horizontal)

        giftTitleLabel.snp.makeConstraints { make in
            make.centerY.equalToSuperview()
            make.left.equalTo(iconView.snp.right).offset(SpacingMacro.spacing_xs)
            make.right.lessThanOrEqualTo(actionButton.snp.left).offset(-SpacingMacro.spacing_xs)
        }

        actionButton.snp.makeConstraints { make in
            make.right.equalToSuperview()
            make.centerY.equalToSuperview()
            make.height.equalTo(24)
            make.width.equalTo(64.sfit)
        }
        actionButton.setContentHuggingPriority(.defaultHigh, for: .horizontal)

    }
    
    private lazy var giftTitleLabel = UILabel().then { label in
        label.font = .xRegular(12)
        label.textColor = .color_text_icon_brand_tertiary
        label.textAlignment = .left
        label.numberOfLines = 1
        label.text = "赠品名称"
    }
    
    private lazy var giftSubTitleLabel = UILabel().then { label in
        label.font = .xRegular(12)
        label.textColor = .color_text_icon_brand_tertiary
        label.textAlignment = .left
        label.numberOfLines = 1
        label.text = "还差x件可获得赠品"
        label.isHidden = true
        label.setContentCompressionResistancePriority(.required, for: .horizontal)
    }
    
    private lazy var iconView = UIImageView().then { view in
        view.image = UIImage(named: "cart_product_gifts")
        view.contentMode = .scaleAspectFill
        view.setContentCompressionResistancePriority(.required, for: .horizontal)
    }
    
    private lazy var actionButton = UIButton().then { button in
        button.titleLabel?.font = .xRegular(12)
        button.setTitleColor(.color_text_icon_brand_tertiary, for: .normal)
        button.setTitle("更换赠品", for: .normal)
        button.contentHorizontalAlignment = .right
        button.titleEdgeInsets = UIEdgeInsets(top: 0, left: 0, bottom: 0, right: 12.0 + SpacingMacro.spacing_xxs)
        button.addSubview(arrrowImageView)
        arrrowImageView.snp.makeConstraints { maker in
            maker.width.height.equalTo(12)
            maker.centerY.equalToSuperview()
            maker.trailing.equalToSuperview().offset(-SpacingMacro.spacing_xxs)
        }
        button.isEnabled = false
    }
    
    private lazy var arrrowImageView: UIImageView = {
        let arrow = UIImageView(image: EFIconFontSisypheTool.imageArrowRight(color: .color_text_icon_brand_tertiary, size: 12))
        return arrow
    }()
}

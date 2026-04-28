//
//  SIIntegralConfirmOrderCell.swift
//  SISYPHE
//
//  Created by blank on 2024/7/24.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//
import SiSYPHEUIKit

import UIKit

class SIIntegralConfirmOrderCell: UITableViewCell {
    
    var model:(SIIntegralConfirmOrderModel?, IntegralConfirmOrdeRowType?, String) = (nil, nil, "") {
        didSet {
            if let infoModel = model.0, let type = model.1 {
                titleLabel.text = type.rawValue
                if type == .invoice || type == .remark {
                    desLabel.snp.remakeConstraints { make in
                        make.left.equalTo(titleLabel.snp.right).offset(SpacingMacro.spacing_m)
                        make.right.equalTo(arrow.snp.left).offset(-SpacingMacro.spacing_xxs)
                        make.centerY.equalTo(titleLabel)
                    }
                    arrow.isHidden = false
                } else {
                    desLabel.snp.remakeConstraints { make in
                        make.left.equalTo(titleLabel.snp.right).offset(SpacingMacro.spacing_m)
                        make.right.equalTo(-SpacingMacro.spacing_m)
                        make.centerY.equalTo(titleLabel)
                    }
                    arrow.isHidden = true
                }
                contentView.layoutIfNeeded()
                switch type {
                case .invoice:
                    desLabel.textColor = model.2.isEmpty ? .color_text_icon_black_4 : .color_text_icon_black_1
                    desLabel.font = .font_body_02_400()
                    desLabel.text = model.2.isEmpty ? "不需要" : model.2
                    lineView.isHidden = true
                case .remark:
                    desLabel.textColor = model.2.isEmpty ? .color_text_icon_black_4 : .color_text_icon_black_1
                    desLabel.font = .font_body_02_400()
                    desLabel.text = model.2.isEmpty ? "无备注" : model.2
                    lineView.isHidden = true
                case .integral:
                    desLabel.textColor = .color_text_icon_black_4
                    desLabel.text = "\(infoModel.consumeIntegralAmount.handlingDecimalPoints())积分"
                    lineView.isHidden = true
                case .freight:
                    let attr = NSMutableAttributedString(string: "￥\(String(format: "%.2f", infoModel.freightAmount))")
                    attr.addAttribute(.font, value: UIFont.font_price_05_400(), range: NSRange(location: 0, length: 1))
                    attr.addAttribute(.font, value: UIFont.font_price_04_600(), range: NSRange(location: 1, length: attr.length - 1))
                    desLabel.attributedText = attr
                    desLabel.textColor = .color_text_icon_black_2
                    lineView.isHidden = false
                case .price:
                    let attr = NSMutableAttributedString(string: "￥\(String(format: "%.2f", infoModel.tradeAmount))")
                    attr.addAttribute(.font, value: UIFont.font_price_05_400(), range: NSRange(location: 0, length: 1))
                    attr.addAttribute(.font, value: UIFont.font_price_04_600(), range: NSRange(location: 1, length: attr.length - 1))
                    desLabel.attributedText = attr
                    desLabel.textColor = .color_text_icon_brand_tertiary
                    lineView.isHidden = true
                }
            }
        }
    }

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        selectionStyle = .none
        clipsToBounds = true
        contentView.addSubviews([titleLabel, desLabel, arrow, lineView])

        titleLabel.snp.makeConstraints { maker in
            maker.left.equalTo(SpacingMacro.spacing_m)
            maker.top.equalTo(SpacingMacro.spacing_s)
            maker.height.equalTo(UIFont.font_body_02_400().slineHeight)
            maker.bottom.equalTo(-SpacingMacro.spacing_s)
        }

        arrow.snp.makeConstraints { maker in
            maker.trailing.equalToSuperview().offset(-16)
            maker.centerY.equalTo(self.titleLabel.snp.centerY)
            maker.width.height.equalTo(15)
        }
        
        desLabel.snp.makeConstraints { make in
            make.left.equalTo(titleLabel.snp.right).offset(SpacingMacro.spacing_m)
            make.right.equalTo(arrow.snp.left).offset(-SpacingMacro.spacing_xxs)
            make.centerY.equalTo(titleLabel)
        }
        
        lineView.snp.makeConstraints { make in
            make.bottom.equalToSuperview()
            make.height.equalTo(1)
            make.left.equalTo(SpacingMacro.spacing_m)
            make.right.equalTo(-SpacingMacro.spacing_m)
        }
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    let titleLabel = SILabel().then { label in
        label.textColor = .color_text_icon_black_1
        label.font = .font_body_02_400()
        label.setContentHuggingPriority(.defaultHigh, for: .horizontal)
    }

    let desLabel = UILabel().then { label in
        label.textColor = .color_text_icon_black_1
        label.font = .xRegular(14.sfit)
        label.text = "确认收货7天后到账"
        label.textAlignment = .right
    }

    let arrow = UIImageView(image: R.image.ic_more_gray()).then { view in
        view.isHidden = true
    }
    
    let lineView = UIView().then { view in
        view.backgroundColor = .color_line_gray_2
    }
}

//
//  IntegralAfterOrderGoodsCell.swift
//  SISYPHE
//
//  Created by blank on 2024/7/29.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//
import SiSYPHEUIKit

import UIKit

class IntegralAfterOrderGoodsCell: UITableViewCell {
    
    var isFirst:Bool = false {
        didSet {
            goodsShadowView.snp.updateConstraints { make in
                make.top.equalTo(isFirst ? SpacingMacro.spacing_s : SpacingMacro.spacing_xs)
            }
        }
    }
    
    var model: IntegralAfterDetailListModel = IntegralAfterDetailListModel() {
        didSet {
            titleLabel.text = model.appShowName
            numberLabel.text = "x\(model.afterSaleAmount)"
            integralLabel.text = "\(model.applyRefundIntegralAmount.handlingDecimalPoints())积分"
            goodsImageView.si.loadImagePath(path: model.skuImageUrl, type: .cultural)
        }
    }

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        viewLayout()
    }

    required init?(coder: NSCoder) {
        super.init(coder: coder)
        viewLayout()
    }

    private func viewLayout() {
        selectionStyle = .none
        contentView.backgroundColor = .color_line_gray_2
        contentView.addSubview(containerView)
        containerView.snp.makeConstraints { make in
            make.left.equalTo(SpacingMacro.spacing_s)
            make.right.equalTo(-SpacingMacro.spacing_s)
            make.top.bottom.equalToSuperview()
        }

        containerView.addSubviews([goodsShadowView, goodsBgView, titleLabel, numberLabel, integralLabel])

        titleLabel.snp.makeConstraints { make in
            make.top.equalTo(goodsShadowView.snp.top)
            make.left.equalTo(goodsShadowView.snp.right).offset(SpacingMacro.spacing_s)
        }

        numberLabel.snp.makeConstraints { make in
            make.top.equalTo(goodsShadowView.snp.top)
            make.right.equalTo(-SpacingMacro.spacing_s)
            make.left.equalTo(titleLabel.snp.right).offset(SpacingMacro.spacing_xs)
            make.height.equalTo(UIFont.font_body_02_400().slineHeight)
        }
        numberLabel.setContentHuggingPriority(.defaultHigh, for: .horizontal)

        integralLabel.snp.makeConstraints { make in
            make.bottom.equalTo(goodsShadowView.snp.bottom)
            make.height.equalTo(UIFont.font_body_02_500().slineHeight)
            make.left.equalTo(titleLabel.snp.left)
        }

        contentView.addSubview(separatorLine)
        separatorLine.snp.makeConstraints { make in
            make.bottom.equalToSuperview()
            make.left.equalTo(SpacingMacro.spacing_s * 2)
            make.right.equalTo(-SpacingMacro.spacing_s * 2)
            make.height.equalTo(0.5)
        }

        goodsBgView.addSubview(goodsImageView)

        goodsShadowView.snp.makeConstraints { make in
            make.left.top.equalTo(SpacingMacro.spacing_s)
            make.size.equalTo(CGSize(width: 80, height: 80).sfit)
            make.bottom.equalTo(-SpacingMacro.spacing_s)
        }

        goodsBgView.snp.makeConstraints { make in
            make.left.top.equalTo(SpacingMacro.spacing_s)
            make.size.equalTo(CGSize(width: 80, height: 80).sfit)
        }

        goodsImageView.snp.remakeConstraints { make in
            make.edges.equalToSuperview()
        }
    }

    override func awakeFromNib() {
        super.awakeFromNib()
        // Initialization code
    }

    private lazy var containerView = UIView().then { view in
        view.backgroundColor = .white
    }

    private lazy var goodsImageView = SIImageView(imageType: .cultural).then { view in
        view.clipsToBounds = true
        view.cornerRadius = 4.sfit
    }

    private lazy var goodsBgView = UIView().then { view in
        view.backgroundColor = .white
    }

    private lazy var goodsShadowView = UIView().then { view in
        view.backgroundColor = .white
        view.layer.shadowColor = UIColor(red: 0, green: 0, blue: 0, alpha: 0.06).cgColor
        view.layer.shadowOpacity = 1
        view.layer.shadowRadius = 8.sfit
        view.layer.shadowOffset = CGSize(width: 0, height: 1.sfit)
    }

    private lazy var titleLabel = UILabel().then { label in
        label.textColor = .color_text_icon_black_1
        label.font = .font_body_02_400()
    }

    private lazy var numberLabel = UILabel().then { label in
        label.textColor = .color_text_icon_black_4
        label.font = .font_body_02_400()
        label.textAlignment = .right
    }

    private lazy var integralLabel = UILabel().then { label in
        label.textColor = .color_background_brand_secondary_6
        label.font = .font_body_02_500()
    }

    private lazy var separatorLine = UIView().then { view in
        view.backgroundColor = .color_line_gray_2
    }
}

//
//  CartToolBar.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/7/14.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QHeightScreen
import SiSYPHEUIKit
import UIKit


class CartToolBar: UIView {

    static let height = QHeightBottom + 62

    private let bottomView = UIView().then({ $0.backgroundColor = .white })

    private lazy var toolBar = UIView().then { view in
        view.backgroundColor = .white
        view.addSubview(self.allButton)
        self.allButton.snp.makeConstraints { maker in
            maker.leading.top.bottom.equalToSuperview()
            maker.width.equalTo(87)
        }
        view.addSubview(self.settlementView)
        self.settlementView.snp.makeConstraints { maker in
            maker.left.equalTo(self.allButton.snp.right)
            maker.top.trailing.bottom.equalToSuperview()
        }
        view.addSubview(self.deleteButton)
        self.deleteButton.snp.makeConstraints { maker in
            maker.size.equalTo(CGSize(width: 80, height: 32))
            maker.trailing.equalToSuperview().offset(-16)
            maker.centerY.equalToSuperview()
        }
    }

    private lazy var settlementView = UIView().then { view in
        view.addSubview(self.settlementButton)
        self.settlementButton.snp.makeConstraints { maker in
            maker.size.equalTo(CGSize(width: 88, height: 44))
            maker.trailing.equalToSuperview().offset(-16)
            maker.centerY.equalToSuperview()
        }
        view.addSubview(self.amountView)
        self.amountView.snp.makeConstraints { maker in
            maker.leading.equalToSuperview()
            maker.right.equalTo(self.settlementButton.snp.left).offset(-8)
            maker.centerY.equalToSuperview()
            maker.height.equalTo(17)
        }
        view.addSubview(self.discountButton)
        self.discountButton.snp.makeConstraints { maker in
            maker.right.equalTo(self.amountView)
            maker.top.equalTo(self.amountView.snp.bottom).offset(4)
            maker.size.equalTo(CGSize(width: 114, height: 16))
        }
    }

    lazy var allButton = NoHighlightButton().then { button in
        button.titleLabel?.font = .xLight(14)
        button.setImage(R.image.checkBoxNormal(), for: .normal)
        button.setImage(R.image.ic_selected_s(), for: .selected)
        button.setTitleColor(.black, for: .normal)
        button.contentHorizontalAlignment = .left
        button.imageEdgeInsets = UIEdgeInsets(top: 0, left: 16, bottom: 0, right: -16)
        button.titleEdgeInsets = UIEdgeInsets(top: 0, left: 28, bottom: 0, right: -28)
        button.setTitle("全选", for: .normal)
    }

    lazy var settlementButton = UIButton().then { button in
        button.cornerRadius = 4
        button.si.backgroundColor(UIColor.x046626, for: .normal)
        button.si.backgroundColor(UIColor.xC1C1C1, for: .disabled)
        button.isEnabled = false
        button.titleLabel?.font = .xSemibold(14)
        button.setTitleColor(.white, for: .normal)
        button.setTitle("去结算", for: .normal)
    }

    lazy var amountView = UIView().then { view in
        let totalLabel = UILabel()
        totalLabel.font = .xMedium(12)
        totalLabel.textColor = .black
        totalLabel.text = "合计："
        view.addSubview(totalLabel)
        view.addSubview(self.amountLabel)
        self.amountLabel.snp.makeConstraints { maker in
            maker.left.equalTo(totalLabel.snp.right)
            maker.right.equalToSuperview()
            maker.trailing.equalToSuperview()
            maker.firstBaseline.equalTo(totalLabel)
        }
        totalLabel.snp.makeConstraints { maker in
            maker.bottom.equalToSuperview()
            maker.width.equalTo(36)
        }
    }

    lazy var amountLabel = UILabel().then { label in
        label.font = .sBold(16)
        label.textColor = UIColor(hex: 0xC50000)!
        let attributedText = NSMutableAttributedString(string: "¥ 0.00")
        attributedText.addAttributes([.font: UIFont.sBold(14)], range: NSRange(location: 0, length: 2))
        label.attributedText = attributedText
    }

    lazy var discountButton = UIButton().then { button in
        button.cornerRadius = 8
        button.titleLabel?.font = .xRegular(10)
        button.setTitleColor(.color_text_icon_brand_tertiary, for: .normal)
        button.setTitle("优惠金额: ¥800.00", for: .normal)
        button.contentHorizontalAlignment = .left
        button.titleEdgeInsets = UIEdgeInsets(top: 0, left: 8, bottom: 0, right: -8)
        let arrow = UIImageView(image: R.image.cartDiscountClosed()?.si.imageWithTintColor(color: .color_text_icon_brand_tertiary))
        button.addSubview(arrow)
        arrow.snp.makeConstraints { maker in
            maker.top.bottom.equalToSuperview()
            maker.trailing.equalToSuperview().offset(-4)
            maker.width.equalTo(16)
        }
        button.isHidden = true
    }

    lazy var deleteButton = UIButton().then { button in
        button.setTitle(R.string.localizable.cartDeleteButtonTitle(), for: .normal)
        button.setTitleColor(.black, for: .normal)
        button.titleLabel?.font = .xLight(14)
        button.cornerRadius = 4
        button.borderColor = .xBFBFBF
        button.borderWidth = 0.5
        button.isHidden = true
    }

    var isEditing = false {
        didSet {
            if self.isEditing {
                self.settlementView.isHidden = true
                self.deleteButton.isHidden = false
            } else {
                self.settlementView.isHidden = false
                self.deleteButton.isHidden = true
            }
        }
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        self.addSubviews([self.bottomView, self.toolBar])
        self.toolBar.snp.makeConstraints { maker in
            maker.leading.top.trailing.equalToSuperview()
            maker.height.equalTo(62)
        }
        self.bottomView.snp.makeConstraints { maker in
            maker.leading.trailing.bottom.equalToSuperview()
            maker.top.equalTo(self.toolBar.snp.bottom)
        }
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    func update(_ calculator: CartCalculatorModel) {
        if (calculator.totalDiscountPrice.double() ?? 0) > 0 {
            self.discountButton.isHidden = false
            self.amountView.snp.updateConstraints { maker in
                maker.centerY.equalToSuperview().offset(-8)
            }
            let discountString = "优惠金额：¥\((calculator.totalDiscountPrice.double() ?? 0).priceString)"
            self.discountButton.setTitle(discountString, for: .normal)
            let discountWidth = discountString.si.widthForComment(font: .xRegular(10)) + 28
            self.discountButton.snp.updateConstraints { maker in
                maker.width.equalTo(discountWidth)
            }
        } else {
            self.discountButton.isHidden = true
            self.amountView.snp.updateConstraints { maker in
                maker.centerY.equalToSuperview()
            }
        }
        let amountString = "¥ " + (calculator.afterDiscountPrice.double() ?? 0).priceString
        let attributedAmount = NSMutableAttributedString(string: amountString)
        attributedAmount.addAttribute(.font, value: UIFont.sBold(14), range: NSRange(location: 0, length: 2))
        self.amountLabel.attributedText = attributedAmount
    }
}

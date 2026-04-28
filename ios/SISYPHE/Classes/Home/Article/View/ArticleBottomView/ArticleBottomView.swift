//
//  BookDetailBottomView.swift
//  SISYPHE
//
//  Created by liyuanbo on 2019/11/7.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QiPhoneX
import UIKit

class ArticleBottomView: UIView {
    // MARK: - system

    override func awakeFromNib() {
        super.awakeFromNib()
        // Initialization code
        viewLayout()
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        viewLayout()
    }

    required init?(coder aDecoder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    // MARK: - viewLayout

    func viewLayout() {
        // addSubViews
        addSubview(backView)
        addSubview(cartButton)
        addSubview(priceLabel)
        addSubview(priceConditionsLabel)
        makeConstraints()
    }

    // MARK: - makeConstraints

    func makeConstraints() {
        backView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        if QiPhoneX {
            cartButton.snp.makeConstraints {
                $0.trailing.equalTo(-16)
                $0.top.equalTo(12)
                $0.height.equalTo(44)
                $0.width.equalTo(98)
            }
        } else {
            cartButton.snp.makeConstraints {
                $0.trailing.equalTo(-16)
                $0.centerY.equalToSuperview()
                $0.height.equalTo(44)
                $0.width.equalTo(98)
            }
        }
        priceConditionsLabel.snp.makeConstraints {
            $0.leading.equalTo(12)
            $0.bottom.equalTo(cartButton.snp.centerY)
            $0.trailing.equalTo(cartButton.snp.leading).offset(-2)
        }

        priceLabel.snp.makeConstraints {
            $0.leading.equalTo(12)
            $0.top.equalTo(cartButton.snp.centerY)
            $0.trailing.equalTo(cartButton.snp.leading).offset(-2)
        }
    }

    override func layoutSubviews() {
        super.layoutSubviews()
        cartButton.si.roundCorners(.allCorners, radius: 4)
    }

    // MARK: - action

    func price(_ price: String?) -> NSMutableAttributedString? {
        guard var text = price else {
            return nil
        }
        text = "¥ " + text
        let attr = NSMutableAttributedString(string: text)
        attr.addAttribute(NSAttributedString.Key.font, value: UIFont.sBold12, range: NSRange(location: 0, length: 1))
        return attr
    }

    // MARK: - Properties

    var total: String = "0.00" {
        didSet {
            priceLabel.attributedText = price(String(format: "%.2f", total.double() ?? 0))
        }
    }

    var totalNumber: Int = 0 {
        didSet {
            self.priceConditionsLabel.text = "小计（\(totalNumber)件）"
        }
    }

    // MARK: - - lazy

    lazy var backView: UIView = {
        let view = UIView()
        view.backgroundColor = UIColor(white: 1, alpha: 1.0)
        return view
    }()

    lazy var buyButton: UIButton = {
        let buyButton = UIButton.button(.xSemibold(14), textColor: .white, text: R.string.localizable.bookBuyTitle())
        buyButton.backgroundColor = .xE91331
        buyButton.tag = 1
        return buyButton
    }()

    lazy var cartButton: UIButton = {
        let cartButton = UIButton.button(.xSemibold(14), textColor: .white, text: R.string.localizable.bookAddCartTitle())
        cartButton.backgroundColor = .x046626
        cartButton.tag = 2
        return cartButton
    }()

    lazy var priceLabel: UILabel = {
        let priceLabel = UILabel.label(.sBold14, textColor: .xC50000, text: "")
        priceLabel.attributedText = self.price("0.00")
        return priceLabel
    }()

    lazy var priceConditionsLabel: UILabel = {
        let priceConditionsLabel = UILabel.label(.xLight(12), textColor: .black, text: "小计（0件）")
        return priceConditionsLabel
    }()
}

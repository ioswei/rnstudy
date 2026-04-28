//
//  SobotOrderCell.swift
//  SISYPHE
//
//  Created by trimaximus on 2020/11/12.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import typealias SiSYPHEBase.FunctionParam
import typealias SiSYPHEBase.Function
import let SiSYPHEBase.kMargin
import UIKit


class SobotGoodsItmeCell: UITableViewCell {

    var selectOrderClosure: FunctionParam?
    var model :AnyObject?
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        selectionStyle = .none
        viewLayout()
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    func viewLayout() {

        contentView.addSubview(bookView)
        bookView.snp.makeConstraints { maker in
            maker.leading.equalToSuperview().offset(kMargin)
            maker.trailing.equalToSuperview().offset(-kMargin)
            maker.top.equalToSuperview().offset(14)
        }

        contentView.addSubview(sendButton)
        sendButton.snp.makeConstraints { maker in
            maker.top.equalTo(self.bookView.snp.bottom).offset(12)
            maker.right.equalTo(-kMargin)
            maker.width.equalTo(48)
            maker.height.equalTo(28)
        }

        contentView.addSubview(priceLabel)
        priceLabel.snp.makeConstraints { maker in
            maker.right.equalTo(self.sendButton.snp.left).offset(-15)
            maker.centerY.equalTo(self.sendButton)
        }

        contentView.addSubview(amountLabel)
        amountLabel.snp.makeConstraints { maker in
            maker.right.equalTo(self.priceLabel.snp.left).offset(-4)
            maker.firstBaseline.equalTo(self.priceLabel)
        }

        contentView.addSubview(bottomLineView)
        bottomLineView.snp.makeConstraints { maker in
            maker.top.equalTo(self.sendButton.snp.bottom).offset(12)
            maker.bottom.left.right.equalToSuperview()
            maker.height.equalTo(8)
        }
        
        bookImageView.addSubview(giftTagLabel) // 这里有问题，满赠商品和预售商品标签重叠了
        giftTagLabel.snp.makeConstraints { maker in
            maker.left.right.bottom.equalToSuperview()
        }
        
        contentView.addSubview(soldOutLabel)
        soldOutLabel.snp.makeConstraints { maker in
            maker.right.equalTo(-16)
            maker.width.equalTo(48)
            maker.centerY.equalTo(self.skuLabel)
            maker.height.equalTo(24)
        }
    }

     // MARK: - method
    
    func config(_ model: GoodsResultModel) {
        self.model = model
        updateUI(spuType: model.spuType)
        amountLabel.isHidden = true
        bookTitleLabel.text = model.appShowName
        preSaleFlag.isHidden = model.spuAdvanceSale == 0
        giftTagLabel.isHidden = true
        soldOutLabel.isHidden = true

        if model.spuType == 1 || model.spuType == 4 {
            // 图书
            bookImageView.exp_loadImagePath(path: model.appImgUrl, placeholder: R.image.store_goods_pld(), true)
            authorLabel.text = model.authorDisplayText
            pressLabel.text = model.pressInfo?.pressName ?? (model.pressName ?? "")
            let attr = NSMutableAttributedString(string: "¥\(model.salePrice.priceString)")
            attr.addAttribute(.font, value: UIFont.sBold12, range: NSRange(location: 0, length: 1))
            attr.addAttribute(.font, value: UIFont.sBold14, range: NSRange(location: 1, length: attr.length-1))
            priceLabel.attributedText = attr
        } else {
            // 文创
            bookImageView.exp_loadImagePath(path: model.appImgUrl, placeholder: R.image.store_goods_life_pld(), true)
            if model.minSalePrice < model.maxSalePrice {
                let attr = NSMutableAttributedString(string: "¥\(model.minSalePrice.priceString)-\(model.maxSalePrice.priceString)")
                attr.addAttribute(.font, value: UIFont.sBold12, range: NSRange(location: 0, length: 1))
                attr.addAttribute(.font, value: UIFont.sBold14, range: NSRange(location: 1, length: attr.length-1))
                priceLabel.attributedText = attr
            } else {
                let attr = NSMutableAttributedString(string: "¥\(model.minSalePrice.priceString)")
                attr.addAttribute(.font, value: UIFont.sBold12, range: NSRange(location: 0, length: 1))
                attr.addAttribute(.font, value: UIFont.sBold14, range: NSRange(location: 1, length: attr.length-1))
                priceLabel.attributedText = attr
            }
        }
    }

    func config(_ model: CartItemModel) {
        self.model = model
        updateUI(spuType: model.spuType)
        amountLabel.isHidden = true
        bookTitleLabel.text = model.appShowName
        preSaleFlag.isHidden = !model.isAdvanceSale
        if model.isExpire == true {
            soldOutLabel.text = "下架"
            soldOutLabel.isHidden = false
        } else if model.isSoldOut == true {
            soldOutLabel.text = "缺货"
            soldOutLabel.isHidden = false
        } else {
            soldOutLabel.isHidden = true
        }

        if model.spuType == 1 || model.spuType == 4 {
            // 图书
            bookImageView.exp_loadImagePath(path: model.imgUrl, placeholder: R.image.store_goods_pld(), true)
            var authorName = ""
            if let authors = model.authorAdapter {
                authorName = AuthorModel.joinedAuthorName(at: authors)
            }
            authorLabel.text = authorName
            pressLabel.text = model.pressInfo?.pressName ?? ""
        } else {
            // 文创
            bookImageView.exp_loadImagePath(path: model.imgUrl, placeholder: R.image.store_goods_life_pld(), true)
            skuLabel.isHidden = !(model.skuProperty.count > 0)
            skuLabel.setTitle("\(model.skuProperty)", for: .normal)
        }

        var priceStr = "¥\(model.price.priceString)"
        if model.goodsType == 2 {
            giftTagLabel.isHidden = false
            giftTagLabel.text = "换购商品"
            giftTagLabel.si.lineHeight(14, .center, lineBreakMode: .byTruncatingTail)
            priceStr = "¥\(model.redeemPrice.priceString)"

            priceLabel.isHidden = false

        } else if model.goodsType == 3 {
            giftTagLabel.isHidden = false
            giftTagLabel.text = "满赠商品"
            giftTagLabel.si.lineHeight(14, .center, lineBreakMode: .byTruncatingTail)

            priceStr = "¥\(model.redeemPrice.priceString)"
            priceLabel.isHidden = false
        } else {
            giftTagLabel.isHidden = true
        }

        let attr = NSMutableAttributedString(string: priceStr)
        attr.addAttribute(.font, value: UIFont.sBold12, range: NSRange(location: 0, length: 1))
        attr.addAttribute(.font, value: UIFont.sBold14, range: NSRange(location: 1, length: attr.length-1))
        self.priceLabel.attributedText = attr

    }

    // MARK: - Method

    private func reloadGoodsImageView(isBook: Bool) {
        bookImageView.snp.remakeConstraints { maker in
            maker.leading.top.bottom.equalToSuperview()
            maker.width.equalTo(80.0)
            maker.height.equalTo(isBook ? 120.0 : 80.0)
        }
        bookImageView.style = isBook ? ImageShadowConfig.bookLight : ImageShadowConfig.culturalLight
    }
    
    private func updateUI(spuType: Int) {
        reloadGoodsImageView(isBook: (spuType == 1 || spuType == 4) ? true : false)
        if spuType == 1 || spuType == 4 {
            // 图书
            self.bookImageView.style = ImageShadowConfig.bookLight
            authorLabel.isHidden = false
            pressLabel.isHidden = false
            skuLabel.isHidden = true
        } else {
            // 文创
            self.bookImageView.style = ImageShadowConfig.culturalLight
            authorLabel.isHidden = true
            pressLabel.isHidden = true
            skuLabel.isHidden = true
        }
    }
    
    // MARK: - Action

    @objc func sendAction() {
        if let model = self.model {
            self.selectOrderClosure?(model)
        }
    }

    // MARK: - Lazy
    
    private lazy var bookView = UIView().then { view in
        view.backgroundColor = .clear
        view.isUserInteractionEnabled = false
        view.addSubview(self.bookImageView)
        view.addSubview(self.bookTitleLabel)
        view.addSubview(self.pressLabel)
        view.addSubview(self.authorLabel)
        view.addSubview(self.skuLabel)

        self.bookImageView.snp.makeConstraints { maker in
            maker.left.top.bottom.equalToSuperview()
            maker.width.equalTo(80.0)
            maker.height.equalTo(121)
        }

        self.bookTitleLabel.snp.makeConstraints { maker in
            maker.left.equalTo(self.bookImageView.snp.right).offset(12)
            maker.top.equalTo(self.bookImageView)
            maker.trailing.equalToSuperview()
        }

        self.authorLabel.snp.makeConstraints { maker in
            maker.left.equalTo(self.bookTitleLabel)
            maker.top.equalTo(self.bookTitleLabel.snp.bottom).offset(2)
            maker.right.equalTo(self.bookTitleLabel)
        }

        self.pressLabel.snp.makeConstraints { maker in
            maker.left.right.equalTo(self.authorLabel)
            maker.top.equalTo(self.authorLabel.snp.bottom)
        }

        self.skuLabel.snp.makeConstraints { maker in
            maker.left.equalTo(self.bookTitleLabel)
            maker.top.equalTo(self.bookTitleLabel.snp.bottom).offset(2)
            maker.height.equalTo(24)
        }
    }

    private lazy var bookTitleLabel = UILabel().then { label in
        label.font = .sBold14
        label.textColor = .adapterColor("#141514")
        label.numberOfLines = 2
    }

    private lazy var bookImageView = ImageShadowBaseView().then { imageView in
        imageView.style = ImageShadowBaseViewStyle.high.shadowLayerType
//        imageView.cornerRadius = 4
//        imageView.backgroundColor = .lightGray
        imageView.addSubview(self.preSaleFlag)
    }

    private lazy var preSaleFlag = UILabel.advanceBuyLabel()
    private lazy var pressLabel = UILabel().then { label in
        label.font = .sRegular(12)
        label.textColor = .x666666
    }

    private lazy var authorLabel = UILabel().then { label in
        label.font = .sRegular(12)
        label.textColor = .x666666
    }

    private lazy var skuLabel = UIButton().then { (label) in
        label.backgroundColor = .xF0F0F0
        label.titleLabel?.font = .xLight(12)
        label.setTitleColor(.x7A7A7A, for: .normal)
        label.cornerRadius = 2
        label.contentEdgeInsets = UIEdgeInsets.init(top: 0, left: 5, bottom: 0, right: 5)
        label.isUserInteractionEnabled = false
    }
    
    private lazy var priceLabel = UILabel().then { label in
        label.font = .sBold(14)
        label.textColor = .adapterColor("#191B19")
//        label.minimumScaleFactor = 0.5
//        label.adjustsFontSizeToFitWidth = true
        label.setContentCompressionResistancePriority(.defaultLow, for: .horizontal)
    }

    private lazy var amountLabel = UILabel().then { label in
        label.font = .xRegular(14)
        label.textColor = .x7A7A7A
        label.text = "x6"
    }

    private lazy var sendButton = UIButton().then { button in
        button.setTitle("发送", for: .normal)
        button.setTitle("发送", for: .highlighted)
        button.si.backgroundColor(.x046626, for: .normal)
        button.si.backgroundColor(.x046626, for: .highlighted)
        button.setTitleColor(UIColor.white, for: .normal)
        button.titleLabel?.font = .xMedium(12)
        button.cornerRadius = 2
        button.addTarget(self, action: #selector(sendAction), for: .touchUpInside)
    }
    
    private lazy var bottomLineView = UIView().then { view in
        view.backgroundColor = .xFAFAFA
    }
    
    private lazy var giftTagLabel = UILabel().then { label in
        label.font = .xRegular(10)
        label.textColor = .white
        label.textAlignment = .center
        label.backgroundColor = UIColor.black.withAlphaComponent(0.4)
        label.isHidden = true
    }

    private lazy var soldOutLabel = UILabel().then { label in
        label.font = .sBold14
        label.font = .xRegular(12)
        label.textAlignment = .center
        label.text = "缺货"
        label.backgroundColor = UIColor.black.withAlphaComponent(0.05)
        label.textColor = UIColor.black.withAlphaComponent(0.2)
        label.si.viewRadius(12)
        label.isHidden = true
    }
    
}

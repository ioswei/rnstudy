//
//  SKUBookInfoHeader.swift
//  SISYPHE
//
//  Created by 张传海 on 2024/12/23.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
// - 书本信息

import UIKit
import SiSYPHEUIKit

class SKUBookInfoHeader: UIView {
    
    lazy var preSaleFlag = UILabel.advanceBuyLabel()
    
    /// 封面
    lazy var coverImageView = UIImageView().then { imageView in
        imageView.addSubview(preSaleFlag)
        imageView.clipsToBounds = true
        imageView.si.boderColor(.color_line_gray_2, boderWidth: 1)
    }
    
    /// 标题
    lazy var nameLabel = UILabel().then { label in
        label.textColor = .color_text_icon_black_1
        label.numberOfLines = 2
        label.font = .font_title_serif_04_600()
        label.text = ""
    }
    
    /// 价格
    lazy var priceLabel = UILabel().then { label in
        label.textColor = .color_text_icon_brand_tertiary
        label.font = .font_price_04_600()
        label.text = "¥0.00"
    }
    
    /// 作者
    lazy var authorLabel = UILabel().then { label in
        label.textColor = .color_text_icon_black_4
        label.font = .font_label_05_400()
        label.text = ""
    }
    
    lazy var standardPriceLabel = UILabel().then { label in
        label.textColor = .adapterColor("#979797")
        label.font = .sRegular(12.sfit)
        label.isHidden = true
    }
    
    /// 组合商品数量
    lazy var combCountLabel = UILabel().then { label in
        label.font = .xRegular(14.sfit)
        label.textColor = .black
        label.isHidden = true
    }
    
    /// 组合价格立即
    lazy var cutMoneyContentView = UIView().then { view in
        view.backgroundColor = .adapterColor("#D7A462", 0.1)
        view.cornerRadius = 8.sfit
        view.isHidden = true
    }
    
    lazy var discountLabel = UILabel().then { label in
        label.font = .xRegular(10.sfit)
        label.textColor = .adapterColor("#D19E58")
    }
    
    /// 当前选中规格
    lazy var selDesLabel = UILabel().then { label in
        label.textColor = .color_text_icon_black_1
        label.font = .font_label_05_400()
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        
        viewLayout()
        bind()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func viewLayout() {
        addSubviews([coverImageView, priceLabel, standardPriceLabel, nameLabel, authorLabel, combCountLabel, selDesLabel])
        coverImageView.snp.makeConstraints { maker in
            maker.top.left.equalToSuperview()
            maker.size.equalTo(CGSize(width: 60.sfit, height: 90.sfit))
        }
        
        nameLabel.snp.makeConstraints { maker in
            maker.left.equalTo(coverImageView.snp.right).offset(SpacingMacro.spacing_s)
            maker.top.equalTo(coverImageView)
            maker.trailing.equalToSuperview()
        }
        
        authorLabel.snp.makeConstraints { maker in
            maker.left.right.equalTo(nameLabel)
            maker.top.equalTo(nameLabel.snp.bottom).offset(SpacingMacro.spacing_xxs)
        }
        
        standardPriceLabel.snp.makeConstraints { maker in
            maker.left.equalTo(priceLabel.snp.right).offset(SpacingMacro.spacing_xs)
            maker.centerY.equalTo(priceLabel)
        }
        
        combCountLabel.snp.makeConstraints { make in
            make.left.equalTo(nameLabel)
            make.centerY.equalTo(coverImageView)
        }
        
        selDesLabel.snp.makeConstraints { make in
            make.left.equalTo(nameLabel)
            make.bottom.equalTo(coverImageView)
            make.trailing.equalToSuperview()
        }
        
        priceLabel.snp.makeConstraints { make in
            make.left.equalTo(nameLabel)
            make.height.equalTo(20.sfit)
            make.bottom.equalTo(selDesLabel.snp.top).offset(-SpacingMacro.spacing_xxxs)
        }
        
        addSubview(cutMoneyContentView)
        cutMoneyContentView.addSubview(discountLabel)
        cutMoneyContentView.snp.makeConstraints { make in
            make.left.equalTo(priceLabel.snp.right).offset(SpacingMacro.spacing_xxs)
            make.centerY.equalTo(priceLabel)
            make.height.equalTo(16.sfit)
        }
        
        discountLabel.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(SpacingMacro.spacing_xs)
            make.top.bottom.equalToSuperview()
            make.right.equalToSuperview().offset(-SpacingMacro.spacing_xs)
        }
        
    }
    
    func bind() {
        let linePrice = "￥\(2.33.priceString)"
        let priceString = NSMutableAttributedString.init(string: linePrice)
        priceString.addAttribute(.strikethroughStyle, value: NSUnderlineStyle.single.rawValue, range: NSRange(location: 0, length: linePrice.count))
        standardPriceLabel.attributedText = priceString
        standardPriceLabel.isHidden = true
        
        combCountLabel.text = "共2件"
        
        
        cutMoneyContentView.isHidden = true
        discountLabel.isHidden = true
        discountLabel.text = "已减 2.00"
        
        selDesLabel.text = ""
        
    }
    
    /// 单规格隐藏 选中文案
    /// - Parameter hidden: hidden
    public func toggleChooseCurrentHidden(_ hidden: Bool = false) {
        selDesLabel.isHidden = hidden
        if hidden {
            priceLabel.snp.remakeConstraints { make in
                make.left.equalTo(nameLabel)
                make.height.equalTo(20.sfit)
                make.bottom.equalTo(coverImageView.snp.bottom)
            }
        } else {
            priceLabel.snp.remakeConstraints { make in
                make.left.equalTo(nameLabel)
                make.height.equalTo(20.sfit)
                make.bottom.equalTo(selDesLabel.snp.top).offset(-SpacingMacro.spacing_xxxs)
            }
        }
    }
    
    /// 设置当前规格选中
    /// - Parameter currentSkuModel: 选中模型
    public func setupSkuModel(_ currentSkuModel: SKUInfoModel?) {
        guard let model = currentSkuModel else {
            selDesLabel.text = "已选：请选择规格"
            return
        }
        standardPriceLabel.isHidden = true
        if model.standardPrice > model.salePrice {
            let linePrice = String(format: "%.2f", model.standardPrice.float() ?? 0.0)
            let priceString = NSMutableAttributedString.init(string: linePrice)
            priceString.addAttribute(.strikethroughStyle, value: NSUnderlineStyle.single.rawValue, range: NSRange(location: 0, length: linePrice.count))
            standardPriceLabel.attributedText = priceString
            standardPriceLabel.isHidden = false
        }
        
        coverImageView.snp.updateConstraints { maker in
            if model.spuType == 3 {
                maker.size.equalTo(CGSize(width: 80.sfit, height: 80.sfit))
            } else {
                maker.size.equalTo(CGSize(width: 60.sfit, height: 90.sfit))
            }
        }
        
        coverImageView.si.loadGoodsImagePath(path: model.imgUrl, type: model.spuType == 3 ? SIImageType.cultural : SIImageType.book)
        
        if !model.authorName.isEmpty && !model.pressName.isEmpty {
            authorLabel.text = "\(model.authorName) | \(model.pressName)"
        } else {
            authorLabel.text = "\(model.authorName)\(model.pressName)"
        }
        authorLabel.isHidden = false
        
        discountLabel.isHidden = true
        cutMoneyContentView.isHidden = true
        combCountLabel.isHidden = true
        
        setPrice("¥\(model.salePrice)")
        
        nameLabel.text = model.spuName
        
        selDesLabel.text = model.saleProperty.isEmpty ? "" : "已选：\(model.saleProperty)"
        
        preSaleFlag.isHidden = !model.presale
    }
    
    
    /// 设置优惠组合
    /// - Parameter currentComboModel: 组合model
    public func setupComboSkuModel(_ currentComboModel: SKUComModel?) {
        guard let model = currentComboModel else {
            selDesLabel.text = "已选：请选择规格"
            return
        }
        
        standardPriceLabel.isHidden = true
//        if model.standardPrice != model.salePrice {
//            let linePrice = String(format: "%.2f", model.standardPrice.float() ?? 0.0)
//            let priceString = NSMutableAttributedString.init(string: linePrice)
//            priceString.addAttribute(.strikethroughStyle, value: NSUnderlineStyle.single.rawValue, range: NSRange(location: 0, length: linePrice.count))
//            standardPriceLabel.attributedText = priceString
//            standardPriceLabel.isHidden = false
//        }
        
        coverImageView.si.loadGoodsImagePath(path: model.imgUrl, type: SIImageType.book )

        authorLabel.isHidden = true
        
        if model.discountAmount != 0 {
            discountLabel.isHidden = false
            cutMoneyContentView.isHidden = false
            discountLabel.text = "已减 \(abs(model.discountAmount))"
        } else {
            discountLabel.isHidden = true
            cutMoneyContentView.isHidden = true
        }
        
        combCountLabel.isHidden = false
        combCountLabel.text = "共\(model.comboAmount)件"
        
        setPrice("¥\(model.comboPrice)")

        nameLabel.text = model.comboName
        
        selDesLabel.text = "已选：\(model.comboName)"
    }
    
    private func setPrice(_ price: String) {
        // 创建一个富文本字符串
        let attributedString = NSMutableAttributedString(string: price)
        
        // 设置字体样式
        let symbolFont = UIFont.font_price_05_400()  // ¥
        let largeFont = UIFont.font_price_04_600()  // 整数的字体
        let decimalFont = UIFont.font_price_05_600()  // 整数的字体

        // 查找¥符号的位置
        if let symbolRange = price.range(of: "¥") {
            let nsRange = NSRange(symbolRange, in: price)
            attributedString.addAttribute(.font, value: symbolFont, range: nsRange)
        }
        
        // 查找小数点及后续数字的位置
        if let decimalRange = price.range(of: "\\.\\d{2}", options: .regularExpression) {
            let nsRange = NSRange(decimalRange, in: price)
            attributedString.addAttribute(.font, value: decimalFont, range: nsRange)
        }
        
        // 查找整数部分的位置
        if let numberRange = price.range(of: "\\d{1,3}(,\\d{3})*", options: .regularExpression) {
            let nsRange = NSRange(numberRange, in: price)
            attributedString.addAttribute(.font, value: largeFont, range: nsRange)
        }
        priceLabel.attributedText = attributedString
    }
        
    //MARK: - 高度
    class func cellHeight(spuType: Int) -> CGFloat {
        return spuType == 3 ? 80.sfit : 90.sfit
    }
}


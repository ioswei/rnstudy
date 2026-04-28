//
//  BookDetailView.swift
//  SISYPHE
//
//  Created by liyuanbo on 2019/11/5.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//

import class SiSYPHEBase.SISLabel
import enum SiSYPHEBase.VerticalAlignment
import UIKit

class BookDetailView: UIView {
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
        addSubview(titleL)
        addSubview(authorL)
        addSubview(skuButton)
        addSubview(bookIV)
        bookIV.addSubview(labelIV)
        addSubview(activityDisplayLableView)
        addSubview(pressL)
        addSubview(priceL)
        addSubview(exchangePriceL)
        addSubview(tagPriceL)
        addSubview(countView)
        addSubview(outL)
        addSubview(giftNumberL)
        addSubview(stockAmountLabel)
        addSubview(coverView)
        makeConstraints()
    }

    override func layoutSubviews() {
        super.layoutSubviews()
        if isActivityGift == false {
            skuButton.si.imagePosition(at: .right, space: 4)
        }
    }

    // MARK: - makeConstraints

    func makeConstraints() {
        bookIV.snp.makeConstraints { maker in
            maker.leading.equalTo(0)
            maker.width.equalTo(90)
            maker.height.equalTo(135)
            maker.top.bottom.equalToSuperview()
        }
        labelIV.snp.makeConstraints { maker in
            maker.leading.equalTo(10.fit)
            maker.top.equalToSuperview()
            maker.width.equalTo(26.fit)
            maker.height.equalTo(49.fit)
        }
        titleL.snp.makeConstraints { maker in
            maker.leading.equalTo(bookIV.snp.trailing).offset(12)
            maker.trailing.equalTo(-12)
            maker.top.equalTo(bookIV)
        }
        authorL.snp.makeConstraints { maker in
            maker.leading.trailing.equalTo(titleL)
            maker.top.equalTo(titleL.snp.bottom).offset(4)
        }

        skuButton.snp.makeConstraints { maker in
            maker.leading.equalTo(titleL)
            maker.top.equalTo(titleL.snp.bottom).offset(8)
            maker.height.equalTo(22)
            maker.width.equalTo(100)
        }

        pressL.snp.makeConstraints { maker in
            maker.leading.trailing.equalTo(titleL)
            maker.top.equalTo(authorL.snp.bottom)
        }

        activityDisplayLableView.snp.makeConstraints { maker in
            maker.left.equalTo(self.authorL)
//            maker.height.equalTo(14)
            maker.bottom.equalTo(bookIV)
            maker.right.equalTo(outL.snp.left).offset(-12)
//            maker.top.equalTo(self.pressL.snp.bottom).offset(4)
        }

        priceL.setContentHuggingPriority(.required, for: .horizontal)
        priceL.snp.makeConstraints { maker in
            maker.leading.equalTo(titleL)
            maker.bottom.equalTo(bookIV)
            maker.height.equalTo(20.fit)
        }

        exchangePriceL.snp.makeConstraints { maker in
            maker.leading.equalTo(titleL)
            maker.bottom.equalTo(priceL.snp.top).offset(1.5)
        }

        tagPriceL.snp.makeConstraints { maker in
            maker.leading.equalTo(priceL.snp.trailing).offset(2)
            maker.height.bottom.equalTo(priceL)
        }
        countView.snp.makeConstraints { maker in
            maker.trailing.equalTo(0)
            maker.width.equalTo(72)
            maker.centerY.equalTo(priceL)
        }
        outL.snp.makeConstraints { maker in
            maker.trailing.equalTo(0)
            maker.bottom.equalTo(bookIV)
            maker.height.equalTo(24)
            maker.width.equalTo(48)
        }
        giftNumberL.snp.makeConstraints { maker in
            maker.trailing.equalTo(0)
            maker.top.equalTo(bookIV.snp.top)
        }
        stockAmountLabel.snp.makeConstraints { maker in
            maker.leading.equalTo(bookIV.snp.trailing).offset(12)
            maker.width.equalTo(56)
            maker.height.equalTo(20)
            maker.bottom.equalTo(bookIV.snp.bottom).offset(-4)
        }
        coverView.snp.makeConstraints { maker in
            maker.edges.equalToSuperview()
        }
    }

    // MARK: - private method

    func price(_ price: String?) -> NSMutableAttributedString? {
        guard var text = price else {
            return nil
        }
        text = "¥ " + text
        let attr = NSMutableAttributedString(string: text)
        attr.addAttribute(.font, value: UIFont.sBold(12), range: NSMakeRange(0, 1))
        return attr
    }

    func tagPrice(_ price: String?) -> NSMutableAttributedString? {
        guard var text = price else {
            return nil
        }
        text = "¥ " + text
        let attr = NSMutableAttributedString(string: text)
        attr.addAttribute(.strikethroughStyle, value: NSNumber(value: 1),
                          range: NSRange(location: 0, length: text.count))
        return attr
    }

    // MARK: - Properties

    var isActivityGift: Bool = false {
        didSet {
            if isActivityGift {
                bookIV.snp.remakeConstraints { make in
                    make.leading.equalTo(0)
                    make.width.equalTo(80)
                    make.top.bottom.equalToSuperview()
                }
                titleL.snp.remakeConstraints { maker in
                    maker.leading.equalTo(bookIV.snp.trailing).offset(12)
                    maker.trailing.equalTo(-38)
                    maker.top.equalTo(bookIV)
                }
                activityDisplayLableView.isHidden = true
            }
        }
    }

    var model: ArticleGoodsModel? {
        didSet {
            if let model = model {
                outL.isHidden = true
                authorL.text = model.authorDisplayText
                pressL.text = model.pressInfo?.pressName ?? ""
                authorL.isHidden = !(model.spuType == 1 || model.spuType == 4)
                pressL.isHidden = !(model.spuType == 1 || model.spuType == 4)
                countView.isHidden = !model.defaultChecked
                if !model.defaultChecked {
                    if model.spuAdvanceSale != 0 || model.onSaleStatus == 0 {
                        outL.isHidden = true
                    } else {
                        outL.isHidden = false
                    }
                }

                if model.skuAttributeDisPlay == false || model.skuPrimaryProperty.count == 0 {
                    skuButton.isHidden = true
                } else {
                    skuButton.isHidden = false
                }

                if model.spuType == 1 || model.spuType == 4 {
                    titleL.numberOfLines = (!skuButton.isHidden ? 1 : 2)
                    skuButton.snp.remakeConstraints { maker in
                        maker.leading.equalTo(titleL)
                        maker.top.equalTo(pressL.snp.bottom).offset(4)
                        maker.height.equalTo(22)
                        maker.width.equalTo(100)
                    }
                    bookIV.snp.updateConstraints { make in
                        make.height.equalTo(135)
                    }
                } else {
                    bookIV.snp.updateConstraints { make in
                        make.height.equalTo(90)
                    }
                    titleL.numberOfLines = (!skuButton.isHidden ? 1 : 2)
                    skuButton.snp.remakeConstraints { maker in
                        maker.leading.equalTo(titleL)
                        maker.top.equalTo(titleL.snp.bottom).offset(4)
                        maker.height.equalTo(22)
                        maker.width.equalTo(100)
                    }
                }

                if let selectSKUModel = model.selectSKUModel {
                    let buttonTitle = selectSKUModel.primaryProperty
                    let buttonWidth = buttonTitle.si.widthForComment(font: .xLight(12))
                    skuButton.setTitle(selectSKUModel.primaryProperty, for: .normal)
                    skuButton.snp.updateConstraints { maker in
                        maker.width.equalTo(buttonWidth + 30)
                    }

                    countView.number = selectSKUModel.number
                    countView.maxNumber = min(999, selectSKUModel.stockAmount)
                    titleL.text = model.appShowName
                    priceL.attributedText = price(String(format: "%.2f", selectSKUModel.salePrice))

                    if (model.goodsActivityDTOS?.count ?? 0) > 0 || !(selectSKUModel.advanceSale == 0) {
                        priceL.snp.remakeConstraints { maker in
                            maker.leading.equalTo(titleL)
                            maker.bottom.equalTo(activityDisplayLableView.snp.top).offset(-6.5)
                            maker.height.equalTo(20.fit)
                        }
                    } else {
                        priceL.snp.remakeConstraints { maker in
                            maker.leading.equalTo(titleL)
                            maker.bottom.equalTo(bookIV).offset(1)
                            maker.height.equalTo(20.fit)
                        }
                    }

                    activityDisplayLableView.setAdvanceBuy(isAdvanceBuy: !(selectSKUModel.advanceSale == 0), goodsActivityDTOS: model.goodsActivityDTOS)
                } else {
                    countView.isHidden = true
                    // spu 价格+图片+名称
                    let buttonTitle = "请选择规格"
                    let buttonWidth = buttonTitle.si.widthForComment(font: .xLight(12))
                    skuButton.setTitle(buttonTitle, for: .normal)
                    skuButton.snp.updateConstraints { maker in
                        maker.width.equalTo(buttonWidth + 16 + 4 + 10)
                    }
                    if model.minSalePrice < model.maxSalePrice {
                        priceL.text = String(format: "¥ %.2f-%.2f", model.minSalePrice, model.maxSalePrice)
                    } else {
                        priceL.text = String(format: "¥ %.2f", model.salePrice)
                    }
                    titleL.text = model.appShowName
                    countView.number = 1
                    countView.maxNumber = 1

                    if (model.goodsActivityDTOS?.count ?? 0) > 0 || !(model.advanceSale == 0) {
                        priceL.snp.remakeConstraints { maker in
                            maker.leading.equalTo(titleL)
                            maker.bottom.equalTo(activityDisplayLableView.snp.top).offset(-6.5)
                            maker.height.equalTo(20.fit)
                        }
                    } else {
                        priceL.snp.remakeConstraints { maker in
                            maker.leading.equalTo(titleL)
                            maker.bottom.equalTo(bookIV).offset(1)
                            maker.height.equalTo(20.fit)
                        }
                    }
                    activityDisplayLableView.setAdvanceBuy(isAdvanceBuy: !(model.advanceSale == 0), goodsActivityDTOS: model.goodsActivityDTOS)
                }

                /// 同时存在规格和活动时标题变1行
                if model.goodsActivityDTOS != nil && model.exts?.count ?? 0 > 1 {
                    titleL.numberOfLines = 1
                } else {
                    titleL.numberOfLines = model.spuType == 3 ? 1 : 2
                }
                // 1.7.4 下架 改成 失效 新样式
                outL.isHidden = false
                if model.ifExpired {
                    outL.text = "已失效"
                    authorL.isHidden = true
                    pressL.isHidden = true
                    priceL.isHidden = true
                    bookIV.coverImageView.image = R.image.store_goods_pld()
                } else if model.ifSoldOut {
                    outL.text = "缺货"
                    priceL.isHidden = false
                    if let selectSKUModel = model.selectSKUModel {
                        bookIV.exp_loadImagePath(path: (selectSKUModel.imgUrl ?? "").isEmpty ? model.appImgUrl : selectSKUModel.imgUrl, placeholder: R.image.store_goods_pld(), true)
                    } else {
                        bookIV.exp_loadImagePath(path: model.appImgUrl, placeholder: R.image.store_goods_pld(), true)
                    }
                } else {
                    outL.text = ""
                    outL.isHidden = true
                    priceL.isHidden = false
                    if let selectSKUModel = model.selectSKUModel {
                        bookIV.exp_loadImagePath(path: (selectSKUModel.imgUrl ?? "").isEmpty ? model.appImgUrl : selectSKUModel.imgUrl, placeholder: R.image.store_goods_pld(), true)
                    } else {
                        bookIV.exp_loadImagePath(path: model.appImgUrl, placeholder: R.image.store_goods_pld(), true)
                    }
                }

                bookIV.setupTagInfo(operationType: model.operationType)
                titleL.addTagText(featureType: model.featureType)
            }
        }
    }

    var giftModel: ActivityGiftsModel? {
        didSet {
            if let giftModel = self.giftModel {
                titleL.text = giftModel.appShowName
                authorL.isHidden = true
                pressL.isHidden = true
                countView.isHidden = true
                priceL.isHidden = true
                tagPriceL.isHidden = true
                giftNumberL.text = "x\(giftModel.number)"
                giftNumberL.isHidden = giftModel.number <= 0
                stockAmountLabel.isHidden = !(giftModel.stockAmount <= 0)
                if giftModel.giftTypeEnum != .REAL_GIFT {
                    bookIV.exp_loadImagePath(path: giftModel.imgUrl ?? "", placeholder: R.image.virtual_incentive_list(), true)
                } else {
                    if giftModel.spuType == 1 || giftModel.spuType == 4 {
                        bookIV.exp_loadImagePath(path: giftModel.imgUrl ?? "", placeholder: R.image.store_goods_pld(), true)
                    } else {
                        bookIV.exp_loadImagePath(path: giftModel.imgUrl ?? "", placeholder: R.image.store_goods_pld(), true)
                    }
                }
                skuButton.isHidden = giftModel.skuProperty.isEmpty
                skuButton.isUserInteractionEnabled = false
                let buttonTitle = giftModel.skuProperty
                let buttonWidth = buttonTitle.si.widthForComment(font: .xLight(12))
                skuButton.setTitle(giftModel.skuProperty, for: .normal)
                skuButton.setImage(nil, for: .normal)
                skuButton.snp.updateConstraints { maker in
                    maker.width.equalTo(buttonWidth + 16)
                }
            }
        }
    }

    var groupGoodItem: GroupGoodsListComponentModel? {
        didSet {
            if let model = self.groupGoodItem {
                outL.isHidden = true
                self.authorL.text = model.authorDisplayText
                self.pressL.text = model.pressInfo?.pressName ?? ""
                self.countView.isHidden = true
                self.titleL.numberOfLines = 2
                self.bookIV.exp_loadImagePath(path: model.imgUrl, placeholder: R.image.store_goods_pld(), true)
                self.priceL.attributedText = self.price(model.salePrice)
                self.titleL.text = model.appShowName
                self.skuButton.isHidden = model.primaryProperty.isEmpty
                self.skuButton.setTitle(model.primaryProperty, for: .normal)
                if model.skuType == 1 || model.skuType == 4 {
                    self.skuButton.snp.remakeConstraints { maker in
                        maker.leading.equalTo(titleL)
                        maker.top.equalTo(pressL.snp.bottom).offset(4)
                        maker.height.equalTo(22)
                        maker.width.equalTo(100)
                    }
                } else {
                    self.skuButton.snp.remakeConstraints { maker in
                        maker.leading.equalTo(titleL)
                        maker.top.equalTo(titleL.snp.bottom).offset(4)
                        maker.height.equalTo(22)
                        maker.width.equalTo(100)
                    }
                }
            }
        }
    }

    // MARK: - - lazy

    lazy var activityDisplayLableView = ActivityDisplayAndAdvanceLableView().then { label in
        label.style = .redBorderHeightLow
    }

    lazy var skuButton = UIButton().then { button in
        button.backgroundColor = .xF0F0F0
        button.titleLabel?.font = .xLight(12)
        button.setImage(R.image.icon_cart_sku(), for: .normal)
        button.contentEdgeInsets = UIEdgeInsets(top: 0, left: 8, bottom: 0, right: 8)
        button.setTitleColor(.x7A7A7A, for: .normal)
        button.cornerRadius = 2
        button.titleLabel?.lineBreakMode = .byTruncatingTail
        button.isHidden = true
    }

    lazy var titleL: UILabel = {
        let label = UILabel.label(.sBold14, textColor: .xBlack(0.9), text: "从远古到20世纪的历史书写")
        label.numberOfLines = 2
        label.si.lineHeight(24.fit)
        return label
    }()

    lazy var giftNumberL: UILabel = {
        let label = UILabel.label(.xRegular(14), textColor: .x7A7A7A, text: "x1")
        label.textAlignment = .right
        label.isHidden = true
        return label
    }()

    lazy var authorL: UILabel = {
        let label = UILabel.label(.sRegular12, textColor: .xBlack(0.3), text: "[英] 约翰•布罗")
        label.numberOfLines = 1
        label.si.lineHeight(12.fit)
        return label
    }()

    lazy var pressL: UILabel = {
        let label = UILabel.label(.sRegular12, textColor: .xBlack(0.3), text: "广西师范大学出版社")
        label.numberOfLines = 1
        label.si.lineHeight(12.fit)
        return label
    }()

    lazy var priceL: SISLabel = {
        let label = SISLabel()
        label.font = .sBold(14)
        label.textColor = .xC50000
        label.attributedText = self.price("0.00")
        label.adjustsFontSizeToFitWidth = true
        // 此处的0.6是缩小到0.6倍就不缩小了，如果还是超过那么就省略显示多余部分
        label.minimumScaleFactor = 0.6
        label.verticalAlignment = .VerticalAlignmentBottom
        return label
    }()

    lazy var tagPriceL: SISLabel = {
        let label = SISLabel()
        label.font = .sBold(10)
        label.textColor = .xBlack(0.20)
        label.attributedText = self.tagPrice("0.00")
        label.verticalAlignment = .VerticalAlignmentBottom
        label.isHidden = true
        return label
    }()

    lazy var exchangePriceL: SISLabel = {
        let label = SISLabel()
        label.font = .sRegular(10)
        label.textColor = .xE91331
        label.text = "换购价"
        label.verticalAlignment = .VerticalAlignmentMiddle
        label.isHidden = true
        return label
    }()

    lazy var bookIV = ImageShadowBaseView().then { shadowBaseView in
        shadowBaseView.style = ImageShadowBaseViewStyle.high.shadowLayerType
    }

    lazy var labelIV: UIImageView = {
        let iv = UIImageView()
        iv.contentMode = .scaleAspectFill
        iv.isHidden = true
        return iv
    }()

    lazy var countView = QCountView()

    lazy var coverView: UIView = {
        let view = UIView()
        view.backgroundColor = UIColor.white.withAlphaComponent(0.45)
        view.isHidden = true
        return view
    }()

    lazy var outL: UILabel = {
        let label = UILabel.label(UIFont.xRegular(12), textColor: UIColor.xC1C1C1, text: "缺货")
        label.isHidden = true
        label.backgroundColor = .xF0F0F0
        label.cornerRadius = 2
        label.textAlignment = .center
        return label
    }()

    lazy var stockAmountLabel: UILabel = {
        let label = UILabel.label(UIFont.xRegular(10), textColor: UIColor.xC50000, text: "已领完")
        label.isHidden = true
        label.backgroundColor = UIColor.xC50000.withAlphaComponent(0.05)
        label.cornerRadius = 2
        label.textAlignment = .center
        return label
    }()
}

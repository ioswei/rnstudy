//
//  GoodsResultItemCreativeCell.swift
//  SISYPHE
//
//  Created by blank on 2023/5/6.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import enum SiSYPHEBase.PFFont
import let SiSYPHEBase.QWidthScreen
import let SiSYPHEBase.kMargin
import UIKit


/// 商品列表  只针对全部为文创商品的列表进行使用
class GoodsResultItemCreativeCell: UICollectionViewCell {
    override init(frame: CGRect) {
        super.init(frame: frame)
        viewLayout()
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    func viewLayout() {
        contentView.backgroundColor = .white
        
        contentView.snp.makeConstraints { maker in
            maker.edges.equalTo(UIEdgeInsets.zero)
            maker.width.equalTo(QWidthScreen)
        }
        
        contentView.addSubview(coverImageView)
        coverImageView.snp.makeConstraints { maker in
            maker.leading.equalToSuperview().offset(kMargin)
            maker.top.equalToSuperview().offset(7)
            maker.bottom.equalToSuperview().offset(-7)
            maker.size.equalTo(CGSize(width: 121, height: 121))
        }
        coverImageView.addSubview(advanceBuyLabel)

        contentView.addSubview(describeView)
        describeView.snp.makeConstraints { maker in
            maker.left.equalTo(self.coverImageView).offset(4)
            maker.right.bottom.equalTo(self.coverImageView).offset(-4)
            maker.height.equalTo(22)
        }

        contentView.addSubview(noticeLabel)
        noticeLabel.snp.makeConstraints { maker in
            maker.leading.equalToSuperview().offset(4)
            maker.bottom.equalToSuperview().offset(-4)
            maker.height.equalTo(16)
        }

        contentView.addSubview(titleLabel)
        titleLabel.snp.makeConstraints { maker in
            maker.left.equalTo(self.coverImageView.snp.right).offset(12)
            maker.trailing.equalToSuperview().offset(-kMargin)
            maker.top.equalTo(self.coverImageView.snp.top)
        }

        contentView.addSubview(activityDisplayLableView)
        activityDisplayLableView.snp.makeConstraints { maker in
            maker.left.right.equalTo(self.titleLabel)
            maker.height.equalTo(14)
            maker.bottom.equalTo(self.coverImageView.snp.bottom)
        }

        contentView.addSubview(priceLabel)
        priceLabel.snp.makeConstraints { maker in
            maker.left.equalTo(self.titleLabel.snp.left)
            maker.bottom.equalTo(self.activityDisplayLableView.snp.top).offset(5)
        }

        contentView.addSubview(originPriceLabel)
        originPriceLabel.snp.makeConstraints { maker in
            maker.left.equalTo(self.priceLabel.snp.right).offset(6)
            maker.firstBaseline.equalTo(self.priceLabel.snp.firstBaseline)
        }

        contentView.addSubview(cartButton)
        cartButton.snp.makeConstraints { maker in
            maker.width.height.equalTo(24)
            maker.trailing.equalToSuperview().offset(-kMargin)
            maker.centerY.equalTo(priceLabel)
        }

        contentView.addSubview(redeemButton)
        redeemButton.snp.makeConstraints { maker in
            maker.size.equalTo(CGSize(width: 56, height: 24))
            maker.trailing.bottom.equalToSuperview().offset(-kMargin)
        }

        isSkeletonable = true
        contentView.subviews.forEach { subview in
            subview.isSkeletonable = true
        }
    }

    @objc func cartButtonClicked() {
        cartClosure?(self)
    }

    /// 去兑换
    @objc func redeemButtonClicked() {
    }

    func config(model: GoodsResultModel) {
        titleLabel.text = model.appShowName
        advanceBuyLabel.isHidden = (model.spuAdvanceSale == 0)
        if isOperatorAdvertise {
            describeView.isHidden = (model.operatorAdvertise ?? "").count == 0
            describeLabel.text = model.operatorAdvertise ?? ""
        } else {
            describeView.isHidden = true
        }
        cartButton.setImage(
            ImageFromViewManager.instance.cartMediumGreen, for: .normal)
        cartButton.displayAdvanceBuyButton(advanceSale: model.spuAdvanceSale, isOnSaleStatus: model.onSaleStatus == 0)
        activityDisplayLableView.isHidden = false
        coverImageView.exp_loadImagePath(path: model.appImgUrl)
    
        if model.minSalePrice < model.maxSalePrice {
            let attributedPrice = NSMutableAttributedString(
                string: String(format: "¥ %.2f-%.2f", model.minSalePrice, model.maxSalePrice))
            attributedPrice.addAttribute(
                .font, value: UIFont.sBold(12), range: NSRange(location: 0, length: 1))
            priceLabel.attributedText = attributedPrice
        } else {
            let attributedPrice = NSMutableAttributedString(
                string: String(format: "¥ %.2f", model.minSalePrice))
            attributedPrice.addAttribute(
                .font, value: UIFont.sBold(12), range: NSRange(location: 0, length: 1))
            priceLabel.attributedText = attributedPrice
        }
        originPriceLabel.isHidden = true
        if (model.goodsActivityDTOS?.count ?? 0) == 0 {
            priceLabel.snp.remakeConstraints { maker in
                maker.left.equalTo(self.titleLabel.snp.left)
                maker.bottom.equalTo(self.coverImageView.snp.bottom)
            }
        } else {
            priceLabel.snp.remakeConstraints { maker in
                maker.left.equalTo(self.titleLabel.snp.left)
                maker.bottom.equalTo(self.activityDisplayLableView.snp.top).offset(-5)
            }
        }
        activityDisplayLableView.models = model.goodsActivityDTOS
    }

    var hiddenActivityDisplayLableView: Bool = false {
        didSet {
            activityDisplayLableView.isHidden = hiddenActivityDisplayLableView
        }
    }

    var hiddenRedeemButtonView: Bool = false {
        didSet {
            redeemButton.isHidden = hiddenRedeemButtonView
            cartButton.isHidden = !hiddenRedeemButtonView
        }
    }

    // MARK: Properties

    var isOperatorAdvertise: Bool = false

    lazy var activityDisplayLableView = ActivityDisplayLableView().then { label in
        label.style = .redBorderHeightLow
        label.isHidden = true
    }

    lazy var describeView = UIView().then { view in
        view.backgroundColor = UIColor.x666666.withAlphaComponent(0.4)
        view.si.viewRadius(4)
        let blurView = view.si.addCoverBlur(.light, 1)
        view.addSubview(self.describeLabel)
        self.describeLabel.snp.makeConstraints { maker in
            maker.edges.equalToSuperview()
        }
        view.isHidden = true
    }

    lazy var describeLabel = UILabel().then { label in
        label.textColor = UIColor.white.withAlphaComponent(0.9)
        label.font = .xRegular(10)
        label.textAlignment = .center
        label.text = "励志强国精选好书"
    }

    lazy var coverImageView = ImageShadowBaseView().then { shadowBaseView in
        shadowBaseView.style = ImageShadowBaseViewStyle.high.shadowLayerType
    }

    lazy var noticeLabel = UILabel().then { label in
        label.text = " 补货中 "
        label.backgroundColor = .xBlack(0.5)
        label.textColor = .xWhite(0.85)
        label.font = PFFont.pingFangSCRegular.of(size: 10)
        label.isHidden = true
        label.cornerRadius = 2
    }

    lazy var titleLabel = UILabel().then { label in
        label.text = "欧洲音乐文化"
        label.textColor = .xBlack(0.9)
        label.font = .sBold(14).fit
        label.numberOfLines = 2
        label.lastLineFillPercent = 0
    }

    lazy var priceLabel = UILabel().then { label in
        label.text = "¥ 23.00"
        label.textColor = .xC50000
        label.font = .sBold(14)
    }

    lazy var originPriceLabel = UILabel().then { label in
        label.textColor = .xBlack(0.25)
        label.font = .sRegular(12)
        label.isHidden = true
    }

    lazy var cartButton = QButton().then { button in
        button.addTarget(self, action: #selector(cartButtonClicked), for: .touchUpInside)
    }

    lazy var redeemButton = UIButton().then { button in
        button.titleLabel?.font = .xRegular(12)
        button.setTitle("去兑换", for: .normal)
        button.setTitleColor(.x046626, for: .normal)
        button.cornerRadius = 12
        button.si.backgroundColor(.white, for: .normal)
        button.si.backgroundColor(.white, for: .disabled)
        button.borderColor = UIColor.x046626
        button.borderWidth = 1
        button.isHidden = true
        button.addTarget(self, action: #selector(redeemButtonClicked), for: .touchUpInside)
    }

    let advanceBuyLabel = UILabel.advanceBuyLabel()

    var cartClosure: ((GoodsResultItemCreativeCell) -> Void)?

    var redeemClosure: ((GoodsResultItemCreativeCell) -> Void)?

    class func cellSize() -> CGSize {
        return CGSize(width: QWidthScreen, height: 121+14)
    }
    
}

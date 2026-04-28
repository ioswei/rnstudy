//
//  AuthorGoodsView.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/9/3.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import enum SiSYPHEBase.VerticalAlignment
import enum SiSYPHEBase.PFFont
import class SiSYPHEBase.SISLabel
import typealias SiSYPHEBase.Function
import UIKit


class AuthorGoodsView: UIView {
    var addCartBlock: Function?
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    var isDetail: Bool = false {
        didSet {
//            if self.isDetail {
//                self.coverImageView.snp.remakeConstraints { (maker) in
//                    maker.leading.top.equalToSuperview().offset(16)
//                    maker.size.equalTo(CGSize(width: 90.fit, height: 135.fit))
//                }
//                self.cartButton.snp.remakeConstraints { (maker) in
//                    maker.trailing.equalToSuperview().offset(-12-16)
//                    maker.bottom.equalTo(contributionView.snp.top).offset(-12)
//                }
//            } else {
//                self.coverImageView.snp.remakeConstraints { (maker) in
//                    maker.leading.top.equalToSuperview().offset(12)
//                    maker.size.equalTo(CGSize(width: 80, height: 121))
//                }
//                self.cartButton.snp.remakeConstraints { (maker) in
//                    maker.trailing.equalToSuperview().offset(-12)
//                    maker.bottom.equalTo(contributionView.snp.top).offset(-12)
//                }
//            }
        }
    }
    
    func viewLayout() {
        self.addSubview(self.containerView)
        self.containerView.snp.makeConstraints { (maker) in
            maker.edges.equalToSuperview()
        }

        self.goodsContainerView.cartClosure = {[weak self] in
            guard let self = self else { return }
            if QLink.hasJumpLogin() {
                self.addCartBlock?()
            }
        }
        
        self.containerView.addSubview(self.goodsContainerView)
        self.goodsContainerView.snp.makeConstraints { make in
            make.left.equalTo(12)
            make.right.equalTo(-12)
            make.top.equalTo(7)
        }
        
        self.containerView.addSubview(self.contributionView)
        self.contributionView.snp.makeConstraints { (maker) in
            maker.left.equalTo(12)
            maker.right.equalTo(-12)
            maker.top.equalTo(goodsContainerView.snp.bottom).offset(12)
            maker.bottom.equalToSuperview().offset(-12)
        }
//
//        self.containerView.addSubview(self.coverImageView)
//        self.coverImageView.snp.makeConstraints { (maker) in
//            maker.leading.top.equalToSuperview().offset(12)
//            maker.size.equalTo(CGSize(width: 80, height: 121))
//        }
//        self.coverImageView.addSubview(self.advanceBuyLabel)
//
//        self.containerView.addSubview(self.contributionView)
//        self.contributionView.snp.makeConstraints { (maker) in
//            maker.left.equalTo(12)
//            maker.right.equalTo(-12)
//            maker.top.equalTo(coverImageView.snp.bottom).offset(12)
//            maker.bottom.equalToSuperview().offset(-12)
//        }
//
//        self.coverImageView.addSubview(self.noticeLabel)
//        self.noticeLabel.snp.makeConstraints { (maker) in
//            maker.leading.equalToSuperview().offset(4)
//            maker.bottom.equalToSuperview().offset(-4)
//            maker.height.equalTo(16)
//        }
//
//        self.containerView.addSubview(self.titleLabel)
//        self.titleLabel.snp.makeConstraints { (maker) in
//            maker.left.equalTo(self.coverImageView.snp.right).offset(12)
//            maker.trailing.equalToSuperview().offset(-12)
//            maker.top.equalTo(self.coverImageView.snp.top)
//        }
//
//        self.containerView.addSubview(self.authorLabel)
//        self.authorLabel.snp.makeConstraints { (maker) in
//            maker.left.right.equalTo(self.titleLabel)
//            maker.top.equalTo(self.titleLabel.snp.bottom).offset(4)
//        }
//
//        self.containerView.addSubview(self.pressLabel)
//        self.pressLabel.snp.makeConstraints { (maker) in
//            maker.left.right.equalTo(self.authorLabel)
//            maker.top.equalTo(self.authorLabel.snp.bottom).offset(2)
//        }
//
//        self.containerView.addSubview(self.activityDisplayLableView)
//        self.activityDisplayLableView.snp.makeConstraints { (maker) in
//            maker.left.right.equalTo(self.authorLabel)
//            maker.height.equalTo(14)
//            maker.top.equalTo(self.pressLabel.snp.bottom).offset(4)
//        }
//
//        self.containerView.addSubview(self.priceLabel)
//        self.priceLabel.snp.makeConstraints { (maker) in
//            maker.left.equalTo(self.authorLabel.snp.left)
//            maker.bottom.equalTo(self.coverImageView.snp.bottom)
//        }
//
//        self.containerView.addSubview(self.originPriceLabel)
//        self.originPriceLabel.snp.makeConstraints { (maker) in
//            maker.left.equalTo(self.priceLabel.snp.right).offset(6)
//            maker.firstBaseline.equalTo(self.priceLabel.snp.firstBaseline)
//        }
//
//        self.containerView.addSubview(self.cartButton)
//        self.cartButton.snp.makeConstraints { (maker) in
//            maker.trailing.equalToSuperview().offset(-12)
//            maker.bottom.equalTo(contributionView.snp.top).offset(-12)
//        }
    }
    var authorCode: String = ""
    func config(model: AuthorGoodsModel) {
        self.goodsContainerView.config(model: model.convertToGoodsResultModel())
        if model.showGoodsRelatedTitle.count > 0 {
            self.contributionView.isHidden = false
            self.contributionView.titleLabel.text = model.showGoodsRelatedTitle
            self.contributionView.snp.remakeConstraints { (maker) in
                maker.left.equalTo(12)
                maker.right.equalTo(-12)
                maker.top.equalTo(goodsContainerView.snp.bottom).offset(12)
                maker.bottom.equalToSuperview().offset(-12)
            }
        } else {
            self.contributionView.isHidden = true
            self.contributionView.titleLabel.text = ""
            self.contributionView.snp.remakeConstraints { (maker) in
                maker.left.equalTo(12)
                maker.right.equalTo(-12)
                maker.top.equalTo(goodsContainerView.snp.bottom).offset(12)
                maker.height.bottom.equalTo(0)
            }
        }
//        self.goodsContainerView.titleLabel.text = model.spuName
//        self.goodsContainerView.cartButton.displayAdvanceBuyButton(advanceSale: model.spuAdvanceSale, isOnSaleStatus: model.onSaleStatus == 0)
//
//        let attributedPrice = NSMutableAttributedString(string: String(format: "¥ %.2f", model.price))
//        attributedPrice.addAttribute(.font, value: R.font.notoSerifSCBold(size: 12)!, range: NSRange(location: 0, length: 1))
//        self.goodsContainerView.priceLabel.attributedText = attributedPrice
//
//        if model.spuType == 1 || model.spuType == 4{
//            // 书类商品
//            self.goodsContainerView.coverImageView.exp_loadImagePath(path: model.appImgUrl, placeholder: R.image.store_goods_pld(), true)
//            self.goodsContainerView.pressLabel.text = model.pressName
//            self.goodsContainerView.authorLabel.text = model.authorDisplayText
//            self.goodsContainerView.originPriceLabel.isHidden = true
//        } else {
//            // 非书商品
//            self.goodsContainerView.coverImageView.exp_loadImagePath(path: model.appImgUrl)
//            self.goodsContainerView.pressLabel.text = ""
//            self.goodsContainerView.authorLabel.text = ""
//            self.goodsContainerView.originPriceLabel.isHidden = true
//        }
//        // 活动标签
//        self.goodsContainerView.activityDisplayAndAdvanceLableView.setAdvanceBuy(isAdvanceBuy: !(model.spuAdvanceSale == 0), goodsActivityDTOS: model.goodsActivityDTOS ?? [ProductActivityModel]())
//        self.goodsContainerView.activityDisplayAndAdvanceLableView.isShowActivity = !self.isDetail
//        self.goodsContainerView.updateActivityDisplayAndAdvanceLableViewLayout()
//        self.activityDisplayLableView.models = model.goodsActivityDTOS
//        self.activityDisplayLableView.isHidden = self.isDetail
    }

//    @objc private func addToCart() {
//        self.addCartBlock?()
//    }

    // MARK: Properties
//    lazy var activityDisplayLableView = ActivityDisplayLableView().then { label in
//        label.style = .redBorderHeightLow
//    }

    lazy var goodsContainerView = GoodsListContainerView().then { (view) in
        view.backgroundColor = .clear
    }

    lazy var containerView = UIView().then { (view) in
        view.backgroundColor = .white
    }

//    lazy var coverImageView = ImageShadowBaseView().then { shadowBaseView in
//        shadowBaseView.style = ImageShadowBaseViewStyle.high.shadowLayerType
//    }

//    lazy var noticeLabel = UILabel().then { (label) in
//        label.text = " 补货中 "
//        label.backgroundColor = .xBlack(0.5)
//        label.textColor = .xWhite(0.85)
//        label.font = PFFont.pingFangSCRegular.of(size: 10)
//        label.isHidden = true
//        label.cornerRadius = 2
//    }
//
//    lazy var titleLabel = UILabel().then { (label) in
//        label.text = "欧洲音乐文化如何起源的我怎么知道你自己看"
//        label.textColor = .xBlack(0.9)
//        label.font = .sBold(14).fit
//        label.numberOfLines = 2
//    }
//
//    lazy var authorLabel = UILabel().then { (label) in
//        label.text = "[英]柯律格"
//        label.textColor = .x7A7A7A
//        label.font = .sRegular(12)
//    }
//
//    lazy var pressLabel = UILabel().then { (label) in
//        label.text = "机械工业出版社"
//        label.textColor = .x7A7A7A
//        label.font = .sRegular(12)
//    }
//
//    lazy var priceLabel = UILabel().then { (label) in
//        label.text = "¥ 23.00"
//        label.textColor = .xE91331
//        label.font = R.font.notoSerifSCBold(size: 14)!
//    }
//
//    lazy var originPriceLabel = UILabel().then { (label) in
//        label.textColor = .xBlack(0.25)
//        label.font = R.font.notoSerifSCRegular(size: 12)!
//        label.isHidden = true
//    }
//
//    lazy var cartButton = QButton().then { button in
//        let image = EFIconFontSisypheTool.imageIconFont(EFIconFontSisyphe.iconCart, 24, .x046626)
//        button.setImage(image, for: .normal)
//        button.addTarget(self, action: #selector(addToCart), for: .touchUpInside)
//    }

//    lazy var coverImageView = ImageShadowBaseView().then { shadowBaseView in
//        shadowBaseView.style = ImageShadowBaseViewStyle.high.shadowLayerType
//    }
//
//    lazy var noticeLabel = UILabel().then { (label) in
//        label.text = " 补货中 "
//        label.backgroundColor = .xBlack(0.5)
//        label.textColor = .xWhite(0.85)
//        label.font = PFFont.pingFangSCRegular.of(size: 10)
//        label.isHidden = true
//        label.cornerRadius = 2
//    }
//
//    lazy var titleLabel = UILabel().then { (label) in
//        label.text = "欧洲音乐文化如何起源的我怎么知道你自己看"
//        label.textColor = .xBlack(0.9)
//        label.font = .sBold(14).fit
//        label.numberOfLines = 2
//    }
//
//    lazy var authorLabel = UILabel().then { (label) in
//        label.text = "[英]柯律格"
//        label.textColor = .x7A7A7A
//        label.font = .sRegular(12)
//    }
//
//    lazy var pressLabel = UILabel().then { (label) in
//        label.text = "机械工业出版社"
//        label.textColor = .x7A7A7A
//        label.font = .sRegular(12)
//    }
//
//    lazy var priceLabel = UILabel().then { (label) in
//        label.text = "¥ 23.00"
//        label.textColor = .xE91331
//        label.font = R.font.notoSerifSCBold(size: 14)!
//    }
//
//    lazy var originPriceLabel = UILabel().then { (label) in
//        label.textColor = .xBlack(0.25)
//        label.font = R.font.notoSerifSCRegular(size: 12)!
//        label.isHidden = true
//    }
//
//    lazy var cartButton = QButton().then { button in
//        let image = EFIconFontSisypheTool.imageIconFont(EFIconFontSisyphe.iconCart, 24, .x046626)
//        button.setImage(image, for: .normal)
//        button.addTarget(self, action: #selector(addToCart), for: .touchUpInside)
//    }
    /// 贡献
    lazy var contributionView = AuthorContributionView()
    /// 预售标识
//    lazy var advanceBuyLabel = UILabel.advanceBuyLabel()
}

class AuthorContributionView: UIView {
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
    }

    required init?(coder: NSCoder) {
        super.init(coder: coder)
        self.viewLayout()
    }

    func viewLayout() {
        self.backgroundColor = .xF5F5F5
        self.si.viewRadius(4)
        self.addSubview(self.titleLabel)
        self.titleLabel.snp.makeConstraints { (maker) in
            maker.left.top.equalTo(12)
            maker.bottom.right.equalTo(-12)
        }
    }

    lazy var titleLabel = SISLabel().then { (maker) in
        maker.textColor = UIColor.black
        maker.font = .xSemibold(12)
        maker.numberOfLines = 2
        maker.textAlignment = .left
        maker.lineBreakMode = .byTruncatingTail
        maker.verticalAlignment = VerticalAlignment.VerticalAlignmentTop
        maker.text = ""
    }
}



//
//  HotSearchGoodsResultItemCell.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2020/10/13.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import class RxSwift.DisposeBag
import enum SiSYPHEBase.PFFont

import UIKit


class HotSearchGoodsResultItemCell: UICollectionViewCell {

    var disposeBag = DisposeBag()

    override func prepareForReuse() {
        super.prepareForReuse()
        self.disposeBag = DisposeBag()
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
    }

    required init?(coder: NSCoder) {
        super.init(coder: coder)
        self.viewLayout()
    }

    func viewLayout() {
        self.contentView.addSubview(self.containerView)
        self.containerView.snp.makeConstraints { (maker) in
            maker.top.bottom.equalToSuperview()
            maker.left.equalTo(16)
            maker.right.equalTo(-16)
        }

        self.containerView.addSubview(self.sortImageView)
        self.sortImageView.snp.makeConstraints { (maker) in
            maker.centerY.equalToSuperview()
            maker.left.equalTo(12)
            maker.width.height.equalTo(30)
        }

        self.containerView.addSubview(self.sortLabel)
        self.sortLabel.snp.makeConstraints { (maker) in
            maker.centerY.equalToSuperview()
            maker.centerX.equalTo(self.sortImageView.snp.centerX)
            maker.width.height.equalTo(24)
        }

        self.containerView.addSubview(self.coverImageView)
        self.coverImageView.snp.makeConstraints { (maker) in
            maker.top.equalTo(12)
            maker.left.equalTo(self.sortImageView.snp.right).offset(8)
            maker.size.equalTo(CGSize(width: 80, height: 121))
        }
        self.coverImageView.addSubview(self.advanceBuyLabel)

        self.coverImageView.addSubview(self.noticeLabel)
        self.noticeLabel.snp.makeConstraints { (maker) in
            maker.leading.equalToSuperview().offset(4)
            maker.bottom.equalToSuperview().offset(-4)
            maker.height.equalTo(16)
        }

        self.containerView.addSubview(self.titleLabel)
        self.titleLabel.snp.makeConstraints { (maker) in
            maker.left.equalTo(self.coverImageView.snp.right).offset(12)
            maker.trailing.equalToSuperview().offset(-12)
            maker.top.equalTo(self.coverImageView.snp.top)
        }

        self.containerView.addSubview(self.authorLabel)
        self.authorLabel.snp.makeConstraints { (maker) in
            maker.left.right.equalTo(self.titleLabel)
            maker.top.equalTo(self.titleLabel.snp.bottom).offset(4)
        }

        self.containerView.addSubview(self.pressLabel)
        self.pressLabel.snp.makeConstraints { (maker) in
            maker.left.right.equalTo(self.authorLabel)
            maker.top.equalTo(self.authorLabel.snp.bottom)
        }

        self.containerView.addSubview(self.activityDisplayLableView)
        self.activityDisplayLableView.snp.makeConstraints { (maker) in
            maker.left.right.equalTo(self.authorLabel)
            maker.height.equalTo(14)
            maker.top.equalTo(self.pressLabel.snp.bottom).offset(4)
        }
        
        self.containerView.addSubview(self.priceLabel)
        self.priceLabel.snp.makeConstraints { (maker) in
            maker.left.equalTo(self.authorLabel.snp.left)
            maker.bottom.equalTo(self.coverImageView.snp.bottom)
        }

        self.containerView.addSubview(self.originPriceLabel)
        self.originPriceLabel.snp.makeConstraints { (maker) in
            maker.left.equalTo(self.priceLabel.snp.right).offset(6)
            maker.firstBaseline.equalTo(self.priceLabel.snp.firstBaseline)
        }

        self.containerView.addSubview(self.cartButton)
        self.cartButton.snp.makeConstraints { (maker) in
            maker.trailing.equalToSuperview().offset(-12)
            maker.bottom.equalTo(coverImageView.snp.bottom)
        }
    }

    func config(model: GoodsResultModel, row: Int) {
        if row <= 2 {
            self.sortImageView.image = UIImage.init(named: "rank_big_\(row+1)")
            self.sortImageView.isHidden = false
            self.sortLabel.isHidden = true
        } else {
            self.sortLabel.text = "\(row + 1)"
            self.sortLabel.isHidden = (row+1 >= 100)
            self.sortImageView.isHidden = true
        }

        self.titleLabel.text = model.appShowName
        self.advanceBuyLabel.isHidden = (model.spuAdvanceSale == 0)

        self.cartButton.setImage(ImageFromViewManager.instance.cartMediumGreen, for: .normal)
        self.cartButton.displayAdvanceBuyButton(advanceSale: model.spuAdvanceSale, isOnSaleStatus: model.onSaleStatus == 0)
        if model.spuType == 1 || model.spuType == 4{
            // 书类商品
            self.coverImageView.exp_loadImagePath(path: model.appImgUrl, placeholder: R.image.store_goods_pld(), true)
            self.pressLabel.text = model.pressInfo?.pressName ?? (model.pressName ?? "")
            self.authorLabel.text = model.authorDisplayText

            let attributedPrice = NSMutableAttributedString(string: String(format: "¥ %.2f", model.salePrice))
            attributedPrice.addAttribute(.font, value: UIFont.sBold(12), range: NSRange(location: 0, length: 1))
            self.priceLabel.attributedText = attributedPrice
            if model.salePrice < model.standardPrice {
                self.originPriceLabel.isHidden = false
                let attributedOriginPrice = NSAttributedString(string: String(format: "¥ %.2f", model.standardPrice), attributes: [.strikethroughStyle: NSUnderlineStyle.single.rawValue])
                self.originPriceLabel.attributedText = attributedOriginPrice
            } else {
                self.originPriceLabel.isHidden = true
            }
            self.activityDisplayLableView.snp.remakeConstraints { (maker) in
                maker.left.right.equalTo(self.authorLabel)
                maker.height.equalTo(14)
                maker.top.equalTo(self.pressLabel.snp.bottom).offset(4)
            }
        } else {
            // 非书商品
            self.pressLabel.text = ""
            self.authorLabel.text = ""
            self.coverImageView.exp_loadImagePath(path: model.appImgUrl)
            if model.minSalePrice < model.maxSalePrice {
                let attributedPrice = NSMutableAttributedString(string: String(format: "¥ %.2f-%.2f", model.minSalePrice, model.maxSalePrice))
                attributedPrice.addAttribute(.font, value: UIFont.sBold(12), range: NSRange(location: 0, length: 1))
                self.priceLabel.attributedText = attributedPrice
            } else {
                let attributedPrice = NSMutableAttributedString(string: String(format: "¥ %.2f", model.minSalePrice))
                attributedPrice.addAttribute(.font, value: UIFont.sBold(12), range: NSRange(location: 0, length: 1))
                self.priceLabel.attributedText = attributedPrice
            }

            self.originPriceLabel.isHidden = true
//            if model.minSalePrice < model.minStandardPrice {
//                self.originPriceLabel.isHidden = false
//                let attributedOriginPrice = NSAttributedString(string: String(format: "¥ %.2f", model.minStandardPrice), attributes: [.strikethroughStyle: NSUnderlineStyle.single.rawValue])
//                self.originPriceLabel.attributedText = attributedOriginPrice
//            } else {
//                self.originPriceLabel.isHidden = true
//            }

            self.activityDisplayLableView.snp.remakeConstraints { (maker) in
                maker.left.right.equalTo(self.authorLabel)
                maker.height.equalTo(14)
                maker.top.equalTo(self.titleLabel.snp.bottom).offset(8)
            }
        }
        self.activityDisplayLableView.models = model.goodsActivityDTOS

    }

    // MARK: Properties
    lazy var activityDisplayLableView = ActivityDisplayLableView().then { label in
        label.style = .redBorderHeightLow
    }
    lazy var containerView = UIView().then { (view) in
        view.backgroundColor = .white
        view.cornerRadius = 8
    }

    lazy var coverImageView = ImageShadowBaseView().then { shadowBaseView in
        shadowBaseView.style = ImageShadowBaseViewStyle.high.shadowLayerType
    }


    lazy var noticeLabel = UILabel().then { (label) in
        label.text = " 补货中 "
        label.backgroundColor = .xBlack(0.5)
        label.textColor = .xWhite(0.85)
        label.font = PFFont.pingFangSCRegular.of(size: 10)
        label.isHidden = true
        label.cornerRadius = 2
    }

    lazy var titleLabel = UILabel().then { (label) in
        label.text = "欧洲音乐文化如何起源的我怎么知道你自己看"
        label.textColor = .xBlack(0.9)
        label.font = .sBold(14)
        label.numberOfLines = 2
    }

    lazy var authorLabel = UILabel().then { (label) in
        label.text = "[英]柯律格"
        label.textColor = .xBlack(0.6)
        label.font = .sRegular(12)
    }

    lazy var pressLabel = UILabel().then { (label) in
        label.text = "机械工业出版社"
        label.textColor = .xBlack(0.6)
        label.font = .sRegular(12)
    }

    lazy var priceLabel = UILabel().then { (label) in
        label.text = "¥ 23.00"
        label.textColor = .xC50000
        label.font = .sBold(14)
    }

    lazy var originPriceLabel = UILabel().then { (label) in
        label.textColor = .xBlack(0.25)
        label.font = .sRegular(12)
        label.isHidden = true
    }

    lazy var sortImageView = UIImageView().then { (imageView) in
        imageView.isHidden = true
    }

    lazy var sortLabel = UILabel().then { (label) in
        label.isHidden = true
        label.layer.borderColor = UIColor.x046626.cgColor
        label.layer.borderWidth = 0.5
        label.textAlignment = .center
        label.font = .xLight(12)
        label.textColor = .x046626
        label.si.viewRadius(12)
    }

    lazy var cartButton = QButton()

    //预售标识
    lazy var advanceBuyLabel = UILabel.advanceBuyLabel()
}

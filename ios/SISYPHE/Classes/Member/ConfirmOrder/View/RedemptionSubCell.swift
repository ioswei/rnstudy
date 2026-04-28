//
//  RedemptionSubCell.swift
//  SISYPHE
//
//  Created by Link on 2023/1/30.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import class RxSwift.DisposeBag
import let SiSYPHEBase.QNotification

import SwifterSwift
import UIKit


class RedemptionSubCell: UICollectionViewCell {
    static let cellSize = CGSize(width: 148, height: 180)

    private let bgCornerRadius: CGFloat = 4

    /// 是否可以继续请求
    var addCommand: Bool = true
    /// 选择该商品时的 请求model
    var skuModel = ReplacementChoiceGoodModel()
    var disposeBag = DisposeBag()
    lazy var backView = UIView().then { view in
        view.backgroundColor = .xFAFAFA
        view.layer.cornerRadius = self.bgCornerRadius
        view.layer.masksToBounds = true
    }

    let coverImageView = ImageShadowBaseView().then { imageView in
        imageView.style = ImageShadowBaseViewStyle.high.shadowLayerType
        let shadow = UIImageView(image: R.image.mallGoods3d())
        shadow.isHidden = true
        imageView.addSubview(shadow)
        shadow.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
    }

    lazy var titleLabel = UILabel().then { label in
        label.font = .sBold(14)
        label.textColor = .black
        label.text = "唐朝穿越指南"
    }

    lazy var priceLabel = UILabel().then { label in
        label.font = .sBold(14)
        label.textColor = .xC50000
        label.text = "¥43.00"
    }

    lazy var origLabel = UILabel().then { label in
        label.font = .sBold(10)
        label.textColor = .xBlack(0.4)
        label.text = "¥43.00"
    }

    /// 省钱标签
    lazy var saveMoneyLabel = UILabel().then { label in
        label.frame = CGRect(x: 0, y: 0, width: 66, height: 20)
        label.backgroundColor = .xC50000
        label.textAlignment = .center
        label.qk.setProperty(font: .xSemibold(12), title: "省 ¥17.00", fontColor: .white)
    }

    lazy var saveMoneyBackView = UIView().then { view in
        view.backgroundColor = .xC50000
        view.layer.maskedCorners = .layerMaxXMaxYCorner
        view.layer.cornerRadius = self.bgCornerRadius
    }

    lazy var countView: QCountView = {
        let view = QCountView()
        view.counterPage = .swap
        view.customToastMessage = true
        return view
    }()

    func config(model: ReplacementGoodsModel) {
        skuModel.activityCode = model.activityCode
        skuModel.skuCode = model.skuCode
        // 是否可以继续添加
        countView.addCommand = model.addCommand
        addCommand = model.addCommand

        countView.maxNumber = model.addCommand ? model.stock : model.quantity
        countView.number = model.quantity
        backView.si.boderColor(.x046626, boderWidth: model.quantity > 0 ? 0.8 : 0)
        titleLabel.text = model.skuName
        priceLabel.text = model.discount.priceString
        saveMoneyLabel.text = "省 ¥\(model.difference.priceString)"
        if model.discount != model.price {
            origLabel.isHidden = false
            let attributedStandardPrice = NSAttributedString(string: "¥\(model.price.priceString)",
                                                             attributes: [.strikethroughStyle: NSUnderlineStyle.single.rawValue])
            origLabel.attributedText = attributedStandardPrice
        } else {
            origLabel.isHidden = true
        }
       
        coverImageView.exp_loadImagePath(path: model.imgUrl, placeholder: R.image.store_goods_pld(), true)
        let attributedPrice = NSMutableAttributedString(string: "¥ \(model.discount.priceString)")
        attributedPrice.addAttribute(.font, value: UIFont.sBold(10), range: NSMakeRange(0, 2))
        priceLabel.attributedText = attributedPrice
        saveMoneyBackView.isHidden = true

        coverImageView.snp.updateConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalToSuperview().offset(12)
            if model.spuType == 1 || model.spuType == 4 {
                make.width.equalTo(60)
            } else {
                make.width.equalTo(91)
            }
            make.height.equalTo(91)
        }
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        clipsToBounds = false
        disposeBag = DisposeBag()
        initViews()
        bind()
        contentView.si.viewRadius(bgCornerRadius)
    }

    func initViews() {
        contentView.addSubview(backView)
        backView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }

        backView.addSubviews([coverImageView, titleLabel, priceLabel, origLabel])
        backView.addSubview(countView)
        coverImageView.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalToSuperview().offset(12)
            make.height.equalTo(91)
            make.width.equalTo(60)
        }
        titleLabel.snp.makeConstraints { make in
            make.left.equalTo(8)
            make.right.equalTo(-8)
            make.top.equalTo(self.coverImageView.snp.bottom).offset(12)
            make.height.equalTo(14)
        }
        priceLabel.snp.makeConstraints { make in
            make.left.equalTo(self.titleLabel)
            make.centerY.equalTo(countView)
            make.height.equalTo(14)
        }
        origLabel.snp.makeConstraints { make in
            make.left.equalTo(self.titleLabel)
            make.top.equalTo(self.priceLabel.snp.bottom).offset(5)
            make.right.equalTo(-6)
        }

        contentView.addSubview(saveMoneyBackView)
        saveMoneyBackView.snp.makeConstraints { make in
            make.left.top.equalToSuperview()
            make.height.equalTo(20)
        }

        saveMoneyBackView.addSubview(saveMoneyLabel)
        saveMoneyLabel.snp.makeConstraints { make in
            make.centerY.equalToSuperview()
            make.left.equalToSuperview().offset(4)
            make.right.equalToSuperview().inset(4)
        }

        countView.snp.makeConstraints { make in
            make.width.equalTo(58)
            make.height.equalTo(18)
            make.right.equalTo(-8)
            make.top.equalTo(titleLabel.snp.bottom).offset(8)
        }
    }

    func bind() {
        countView.increaseNumberBlock = { [weak self] count in
            guard let self = self, let num = count as? Int else { return }
            self.skuModel.quantity = num
            QNotification.post(name: QNotificationKey.sureSwapChangeCount.name, object: ["activityCode": self.skuModel.activityCode, "skuCode": self.skuModel.skuCode, "quantity": num])
        }
        countView.reduceNumberBlock = { [weak self] count in
            guard let self = self, let num = count as? Int else { return }
            self.skuModel.quantity = num
            QNotification.post(name: QNotificationKey.sureSwapChangeCount.name, object: ["activityCode": self.skuModel.activityCode, "skuCode": self.skuModel.skuCode, "quantity": num])
        }
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}

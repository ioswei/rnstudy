//
//  CulturalAuthorProductionCell.swift
//  SISYPHE
//
//  Created by Link on 2021/9/2.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class CulturalAuthorProductionCell: UICollectionViewCell {
    var productModal: ActivityProductModel? {
        didSet {
            guard let productModal = productModal else { return }

            iconView.exp_loadImagePath(path: productModal.imgUrl)
            if productModal.goodsStatus == .goods {
                titleLabel.text = productModal.spuName
            } else {
                titleLabel.text = productModal.name
            }
            if productModal.goodsStatus == .goods {
                authorLabel.text = productModal.authorDisplayText
                authorLabel.numberOfLines = 1
                publisherLabel.text = productModal.press
            } else {
                authorLabel.numberOfLines = 3
                authorLabel.text = productModal.description
                publisherLabel.text = ""
            }
        }
    }

    lazy var iconView = ImageShadowBaseView().then { imageView in
        imageView.coverImageView.image = R.image.store_goods_pld()
    }

    lazy var titleLabel: UILabel = {
        let view = UILabel()
        view.font = .sBold(14)
        view.textColor = .xBlack(0.9)
        view.numberOfLines = 2
        return view
    }()

    lazy var authorLabel: UILabel = {
        let view = UILabel()
        view.font = .sRegular(11)
        view.textColor = .xBlack(0.6)
        view.numberOfLines = 1
        return view
    }()

    lazy var publisherLabel: UILabel = {
        let view = UILabel()
        view.font = .sRegular(11)
        view.textColor = .xBlack(0.6)
        view.numberOfLines = 1
        return view
    }()

    // 预售标识
    lazy var advanceBuyLabel = UILabel.advanceBuyLabel()

    func layoutView() {
        contentView.backgroundColor = UIColor.adapterColor("#F5F5F5")

        contentView.addSubview(iconView) // 图片IMG
        iconView.snp.makeConstraints { make in
            make.top.equalTo(12)
            make.left.equalTo(12)
            make.width.equalTo(60)
            make.height.equalTo(90)
        }
        iconView.addSubview(advanceBuyLabel)

        contentView.addSubview(titleLabel) // 标题
        titleLabel.snp.makeConstraints { make in
            make.top.equalTo(12)
            make.left.equalTo(iconView.snp.right).offset(12)
            make.right.equalTo(-4)
        }

        contentView.addSubview(authorLabel) // 作者
        authorLabel.snp.makeConstraints { make in
            make.top.equalTo(titleLabel.snp.bottom).offset(4)
            make.left.right.equalTo(titleLabel)
        }

        contentView.addSubview(publisherLabel) // 出版社
        publisherLabel.snp.makeConstraints { make in
            make.top.equalTo(authorLabel.snp.bottom).offset(4)
            make.left.right.equalTo(titleLabel)
        }
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        layoutView()
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}

class CulturalAuthorProductionSimpleCell: UICollectionViewCell {
    var productModal: ActivityProductModel? {
        didSet {
            guard let productModal = productModal else { return }

            iconView.exp_loadImagePath(path: productModal.imgUrl)
            if productModal.goodsStatus == .goods {
                titleLabel.text = productModal.spuName
            } else {
                titleLabel.text = productModal.name
            }
        }
    }

    lazy var iconView = ImageShadowBaseView().then { imageView in
        imageView.coverImageView.image = R.image.store_goods_pld()
    }

    lazy var titleLabel: UILabel = {
        let view = UILabel()
        view.font = .xRegular(12)
        view.textColor = .black
        view.numberOfLines = 2
        return view
    }()

    func layoutView() {
        contentView.addSubview(iconView) // 图片IMG
        iconView.snp.makeConstraints { make in
            make.top.left.equalTo(0)
            make.width.equalTo(90)
            make.height.equalTo(135)
        }

        contentView.addSubview(titleLabel) // 标题
        titleLabel.snp.makeConstraints { make in
            make.top.equalTo(iconView.snp.bottom).offset(4)
            make.left.right.equalTo(0)
        }
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        layoutView()
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}

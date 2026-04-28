//
//  ArticleListCell.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/3/12.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class ArticleListCell: UITableViewCell {
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)

        selectionStyle = .none
        isSkeletonable = true
        contentView.addSubview(frameView)
        frameView.addSubview(bookImageView)
        frameView.insertSubview(bookShadowImageView, belowSubview: bookImageView)
        contentView.addSubview(titleLabel)
        contentView.addSubview(subtitleLabel)
        contentView.addSubview(collectionDateLabel)
        contentView.addSubview(collectionDeleteLabel)
        collectionDateLabel.isHidden = true
        collectionDeleteLabel.isHidden = true

        bookImageView.addSubview(bookCountLabel)

        // Layout
        frameView.snp.makeConstraints { maker in
            maker.top.equalTo(0.fit)
            maker.bottom.equalTo(-16)
            maker.leading.equalTo(self).offset(16)
            maker.trailing.equalTo(self).offset(-16)
        }

        bookImageView.snp.makeConstraints { maker in
            maker.width.equalTo(80)
            maker.height.equalTo(120)
            maker.bottom.equalTo(-12)
            maker.top.left.equalTo(12)
        }

        collectionDeleteLabel.snp.makeConstraints { maker in
            maker.left.equalTo(bookImageView.snp.right).offset(20)
            maker.right.equalTo(self).offset(-16 - 12)
            maker.centerY.equalTo(bookImageView.snp.centerY)
        }

        collectionDateLabel.snp.makeConstraints { maker in
            maker.left.equalTo(bookImageView.snp.right).offset(20)
            maker.right.equalTo(self).offset(-16 - 12)
            maker.bottom.equalTo(self.frameView.snp.bottom).offset(-12)
        }

        bookShadowImageView.snp.makeConstraints { maker in
            maker.top.bottom.equalTo(bookImageView)
            maker.width.equalTo(12)
            maker.left.equalTo(bookImageView.snp.right).offset(-3)
        }

        titleLabel.snp.makeConstraints { maker in
            maker.top.equalTo(bookImageView)
            maker.left.equalTo(bookImageView.snp.right).offset(20)
            maker.right.equalTo(self).offset(-16 - 12)
            maker.bottom.equalTo(subtitleLabel.snp.top).offset(-8)
        }

        subtitleLabel.snp.makeConstraints { maker in
            maker.leading.equalTo(titleLabel)
            maker.right.equalTo(self).offset(-16 - 12)
        }

        bookCountLabel.snp.makeConstraints { maker in
            maker.leading.equalTo(4)
            maker.width.equalTo(32)
            maker.height.equalTo(16)
            maker.bottom.equalTo(-4)
        }
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    var frameMask: CGFloat = 0.5 {
        didSet {
            frameView.backgroundColor = UIColor.white.withAlphaComponent(frameMask)
        }
    }

    // MARK: - Setter

    var model: ArticleListModel? {
        didSet {
            guard model != nil else {
                return
            }
            bookImageView.si.loadBookImagePath(path: model?.showImgDTO.showListImg?.first, placeholder: R.image.store_goods_pld(), true)
            titleLabel.text = model?.title
            subtitleLabel.text = model?.description
            titleLabel.si.lineHeight(22.fit, .justified, lineBreakMode: .byTruncatingTail)
            subtitleLabel.si.lineHeight(20.fit, .justified, lineBreakMode: .byTruncatingTail)
            bookCountLabel.text = "\(model?.goodsCount ?? 0)本"
            bookCountLabel.isHidden = (model?.goodsCount == 0)
            if let goodsCount = model?.goodsCount, goodsCount > 1 {
                bookShadowImageView.image = R.image.book_no_Image_shadow()
            } else {
                bookShadowImageView.image = R.image.book_no_Image_shadow_single()
            }
            if !bookCountLabel.isHidden && bookCountLabel.text != nil {
                var bookSizeWidth = (bookCountLabel.text?.si.widthForComment(font: bookCountLabel.font))! + 12.0
                bookSizeWidth = (bookSizeWidth <= 32 ? 32 : bookSizeWidth)
                bookCountLabel.snp.remakeConstraints { maker in
                    maker.leading.equalTo(4)
                    maker.width.equalTo(bookSizeWidth)
                    maker.height.equalTo(16)
                    maker.bottom.equalTo(-4)
                }
            }
        }
    }

    var collectionModel: ArticleListModel? {
        didSet {
            guard collectionModel != nil else {
                return
            }
            collectionDeleteLabel.isHidden = true

            if collectionModel?.status == .release {
                subtitleLabel.numberOfLines = 2

                bookImageView.si.loadBookImagePath(path: collectionModel?.showImgDTO.showListImg?.first, placeholder: R.image.store_goods_pld(), true)
                titleLabel.text = collectionModel?.title
                subtitleLabel.text = collectionModel?.description
                titleLabel.si.lineHeight(22.fit)
                subtitleLabel.si.lineHeight(20.fit)
                collectionDateLabel.text = "收藏于 \(collectionModel?.collectionTime ?? "")"

                collectionDateLabel.isHidden = false
                bookCountLabel.text = "\(collectionModel?.goodsCount ?? 0)本"
                bookCountLabel.isHidden = (collectionModel?.goodsCount == 0)
                if let goodsCount = collectionModel?.goodsCount, goodsCount > 1 {
                    self.bookShadowImageView.image = R.image.book_no_Image_shadow()
                } else {
                    self.bookShadowImageView.image = R.image.book_no_Image_shadow_single()
                }
                if !bookCountLabel.isHidden && self.bookCountLabel.text != nil {
                    var bookSizeWidth = (bookCountLabel.text?.si.widthForComment(font: self.bookCountLabel.font))! + 12.0
                    bookSizeWidth = (bookSizeWidth <= 32 ? 32 : bookSizeWidth)
                    bookCountLabel.snp.remakeConstraints { maker in
                        maker.leading.equalTo(4)
                        maker.width.equalTo(bookSizeWidth)
                        maker.height.equalTo(16)
                        maker.bottom.equalTo(-4)
                    }
                }
            } else {
                bookImageView.image = R.image.store_goods_pld()
                titleLabel.text = ""
                subtitleLabel.text = ""
                collectionDateLabel.text = ""
                bookCountLabel.isHidden = true
                collectionDeleteLabel.isHidden = false

                if collectionModel?.status == .delete {
                    collectionDeleteLabel.text = "此内容已被删除"
                } else {
                    collectionDeleteLabel.text = "此内容已被作者撤回"
                }
            }
        }
    }

    lazy var frameView = UIView().then { maker in
        maker.backgroundColor = UIColor.white.withAlphaComponent(frameMask)
        maker.si.viewRadius(4)
        maker.isSkeletonable = true
    }

    lazy var bookImageView = ImageCommodityView().then { maker in
        maker.si.viewRadius(4)
        maker.backgroundColor = UIColor.adapterColor("#F5F5F5")
        maker.isSkeletonable = true
    }

    lazy var bookShadowImageView = UIImageView().then { maker in
        // x.si.viewRadius(4)
        maker.contentMode = .scaleAspectFit
        maker.image = R.image.book_no_Image_shadow()
    }

    lazy var titleLabel = UILabel().then { maker in
        maker.textColor = .black
        maker.font = .sBold(16)
        maker.si.lineHeight(22.fit)
        maker.numberOfLines = 2
        maker.isSkeletonable = true
    }

    lazy var subtitleLabel = UILabel().then { maker in
        maker.textColor = .x7A7A7A
        maker.font = .xLight(14)
        maker.si.lineHeight(20.fit)
        maker.numberOfLines = 3
        maker.isSkeletonable = true
    }

    lazy var bookCountLabel = UILabel().then { maker in
        maker.textColor = UIColor.white.withAlphaComponent(0.8)
        maker.layer.cornerRadius = 2
        maker.clipsToBounds = true
        maker.font = .xRegular(10)
        maker.textAlignment = .center
        maker.backgroundColor = .xBlack(0.5)
    }

    lazy var collectionDateLabel = UILabel().then { maker in
        maker.textColor = .x999999
        maker.font = .xLight(12)
        maker.textAlignment = .left
        maker.isSkeletonable = true
    }

    lazy var collectionDeleteLabel = UILabel().then { maker in
        maker.textColor = .xBlack(0.9)
        maker.font = .sBold14
        maker.textAlignment = .left
        maker.isSkeletonable = true
    }
}

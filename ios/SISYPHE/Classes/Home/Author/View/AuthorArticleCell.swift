//
//  AuthorArticleCell.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/9/3.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import class SiSYPHEBase.BaseCell
import UIKit


class AuthorArticleCell: BaseCell {

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.selectionStyle = .none
        self.backgroundColor = .white
        self.contentView.addSubview(self.frameView)
        self.frameView.addSubview(self.bookImageView)
        self.frameView.insertSubview(self.bookShadowImageView, belowSubview: self.bookImageView)
        self.addSubview(self.titleLabel)
        self.addSubview(self.subtitleLabel)
        self.bookImageView.addSubview(self.bookCountLabel)
        // Layout
        self.frameView.snp.makeConstraints { (maker) in
            maker.top.equalTo(0.fit)
            maker.bottom.equalTo(-16)
            maker.left.equalTo(16)
            maker.trailing.equalToSuperview()
        }

        self.bookImageView.snp.makeConstraints { (maker) in
            maker.width.equalTo(90)
            maker.height.equalTo(135)
            maker.left.bottom.top.equalToSuperview()
        }

        self.bookShadowImageView.snp.makeConstraints { (maker) in
            maker.top.equalTo(bookImageView.snp.top).offset(1)
            maker.bottom.equalTo(bookImageView.snp.bottom).offset(-1)
            maker.width.equalTo(12)
            maker.left.equalTo(bookImageView.snp.right).offset(-2)
        }

        self.titleLabel.snp.makeConstraints { (maker) in
            maker.top.equalTo(bookImageView)
            maker.left.equalTo(bookImageView.snp.right).offset(20)
            maker.right.equalTo(self).offset(-16)
            maker.bottom.equalTo(subtitleLabel.snp.top).offset(-8)
        }

        self.subtitleLabel.snp.makeConstraints { (maker) in
            maker.leading.equalTo(titleLabel)
            maker.right.equalTo(self).offset(-16)
        }

        self.bookCountLabel.snp.makeConstraints { (maker) in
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

    // MARK: - Setter
    override var model: Any? {
        didSet {
            guard model != nil else { return }
            if let model = self.model as?  ArticleListModel {
                var imageUrl = ""
                if let imageModel = model.articleShowImgDTOS?.first(where: {$0.showChannel == .LIST}) {
                    imageUrl = imageModel.image
                }
                bookImageView.si.loadBookImagePath(path: imageUrl, placeholder: R.image.store_goods_pld(), true)
                titleLabel.text = model.title
                subtitleLabel.text = model.description
                titleLabel.si.lineHeight(22.fit, .justified, lineBreakMode: .byTruncatingTail)
                subtitleLabel.si.lineHeight(20.fit, .justified, lineBreakMode: .byTruncatingTail)
                bookCountLabel.text = "\(model.goodsTotal)本"
                bookCountLabel.isHidden = (model.goodsTotal == 0)
                if model.goodsTotal > 1 {
                    self.bookShadowImageView.image = R.image.book_no_Image_shadow()
                } else {
                    self.bookShadowImageView.image = R.image.book_no_Image_shadow_single()
                }
                if !bookCountLabel.isHidden && self.bookCountLabel.text != nil {
                    var bookSizeWidth =  (bookCountLabel.text?.si.widthForComment(font: self.bookCountLabel.font))!+12.0
                    bookSizeWidth = (bookSizeWidth <= 32 ? 32: bookSizeWidth)
                    bookCountLabel.snp.remakeConstraints { (maker) in
                        maker.leading.equalTo(4)
                        maker.width.equalTo(bookSizeWidth)
                        maker.height.equalTo(16)
                        maker.bottom.equalTo(-4)
                    }
                }
            }
        }
    }

    lazy var frameView = UIView().then { (maker) in
        maker.backgroundColor = UIColor.white
        maker.si.viewRadius(4)
    }

    lazy var bookImageView = ImageCommodityView().then { (maker) in
        maker.si.viewRadius(4)
    }

    lazy var bookShadowImageView = UIImageView().then { (maker) in
        maker.contentMode = .scaleAspectFill
        maker.image = R.image.book_no_Image_shadow()
    }

    lazy var titleLabel = UILabel().then { (maker) in
        maker.textColor = .xBlack(0.9)
        maker.font = .sBold(16)
        maker.si.lineHeight(22.fit)
        maker.numberOfLines = 2
    }

    lazy var subtitleLabel = UILabel().then { (maker) in
        maker.textColor = .xBlack(0.5)
        maker.font = .xLight(14)
        maker.si.lineHeight(20.fit)
        maker.numberOfLines = 3
    }

    lazy var bookCountLabel = UILabel().then { (maker) in
        maker.textColor = UIColor.white.withAlphaComponent(0.8)
        maker.layer.cornerRadius = 2
        maker.clipsToBounds = true
        maker.font = .xRegular(10)
        maker.textAlignment = .center
        maker.backgroundColor = .xBlack(0.5)
    }
}

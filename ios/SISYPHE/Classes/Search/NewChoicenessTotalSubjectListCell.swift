//
//  NewChoicenessTotalSubjectListCell.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2020/7/2.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class NewChoicenessTotalSubjectListCell: UITableViewCell {

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)

        self.selectionStyle = .none

        self.addSubview(frameView)
        frameView.addSubview(bookImageView)
        frameView.insertSubview(bookShadowImageView, belowSubview: bookImageView)
        self.addSubview(titleLabel)
        self.addSubview(subtitleLabel)
        self.addSubview(collectionDateLabel)
        self.addSubview(collectionDeleteLabel)
        collectionDateLabel.isHidden = true
        collectionDeleteLabel.isHidden = true

        bookImageView.addSubview(bookCountLabel)

        // Layout
        frameView.snp.makeConstraints { (maker) in
            maker.top.equalTo(0.fit)
            maker.bottom.equalTo(-16)
            maker.leading.equalTo(self).offset(16)
            maker.trailing.equalTo(self).offset(-16)
        }

        bookImageView.snp.makeConstraints { (maker) in
            maker.width.equalTo(80)
            maker.height.equalTo(120)
            maker.bottom.equalTo(-12)
            maker.top.left.equalTo(12)
        }

        collectionDeleteLabel.snp.makeConstraints { (maker) in
            maker.left.equalTo(bookImageView.snp.right).offset(20)
            maker.right.equalTo(self).offset(-16-12)
            maker.centerY.equalTo(bookImageView.snp_centerY)
        }

        collectionDateLabel.snp.makeConstraints { (maker) in
            maker.left.equalTo(bookImageView.snp.right).offset(20)
            maker.right.equalTo(self).offset(-16-12)
            maker.bottom.equalTo(self.frameView.snp_bottom).offset(-12)
        }

        bookShadowImageView.snp.makeConstraints { (maker) in
            maker.top.bottom.equalTo(bookImageView)
            maker.width.equalTo(9)
            maker.left.equalTo(bookImageView.snp_right).offset(0)
        }

        titleLabel.snp.makeConstraints { (maker) in
            maker.top.equalTo(bookImageView)
            maker.left.equalTo(bookImageView.snp.right).offset(20)
            maker.right.equalTo(self).offset(-16-12)
            maker.bottom.equalTo(subtitleLabel.snp.top).offset(-8)
        }

        subtitleLabel.snp.makeConstraints { (maker) in
            maker.leading.equalTo(titleLabel)
            maker.right.equalTo(self).offset(-16-12)
        }

        bookCountLabel.snp.makeConstraints { (maker) in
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
            self.frameView.backgroundColor = UIColor.white.withAlphaComponent(frameMask)
        }
    }

    // MARK: - Setter
    var model: NewChoicenessSubjectModel? {
        didSet {
            guard model != nil else {
                return
            }


            bookImageView.loadImagePath(path: model?.images.listImages.first, placeholder: R.image.book_no_Image(), true)
            titleLabel.text = model?.title
            subtitleLabel.text = model?.description
            titleLabel.lineHeight(22.fit)
            subtitleLabel.lineHeight(20.fit)
            bookCountLabel.text = "\(model?.productCount ?? 0)本"
            bookCountLabel.isHidden = (model?.productCount == 0)
            if !bookCountLabel.isHidden && self.bookCountLabel.text != nil {
                var bookSizeWidth =  (bookCountLabel.text?.exp_widthForComment(font: self.bookCountLabel.font))!+12.0
                bookSizeWidth = (bookSizeWidth <= 32 ? 32: bookSizeWidth)
                bookCountLabel.snp.remakeConstraints { (maker) in
                    maker.leading.equalTo(4)
                    maker.width.equalTo(bookSizeWidth)
                    maker.height.equalTo(16)
                    maker.bottom.equalTo(-4)
                }
            }
            if model?.update == true {
                frameView.snp.remakeConstraints { (maker) in
                    maker.top.equalTo(0)
                    maker.bottom.equalTo(0).priorityHigh()
                    maker.leading.equalTo(self).offset(16)
                    maker.trailing.equalTo(self).offset(-16)
                }
            } else {
                frameView.snp.remakeConstraints { (maker) in
                    maker.top.equalTo(0)
                    maker.bottom.equalTo(-16).priorityHigh()
                    maker.leading.equalTo(self).offset(16)
                    maker.trailing.equalTo(self).offset(-16)
                }
            }
        }
    }

    var collectionModel: QMineCollectionListModel? {
        didSet {
            guard collectionModel != nil else {
                return
            }
            collectionDeleteLabel.isHidden = true
            if collectionModel?.available == 0 {
                bookImageView.image = R.image.book_no_Image()
                titleLabel.text = ""
                subtitleLabel.text = ""
                collectionDateLabel.text = ""
                bookCountLabel.isHidden = true
                collectionDeleteLabel.isHidden = false
                collectionDeleteLabel.text = "此内容已被删除"
            } else {
                subtitleLabel.numberOfLines = 2

                bookImageView.loadImagePath(path: collectionModel?.images.listImages.first, placeholder: R.image.book_no_Image(), true)
                titleLabel.text = collectionModel?.title
                subtitleLabel.text = collectionModel?.description
                titleLabel.lineHeight(22.fit)
                subtitleLabel.lineHeight(20.fit)
                collectionDateLabel.text = "收藏于 \(collectionModel?.createTime ?? "")"

                collectionDateLabel.isHidden = false
                bookCountLabel.text = "\(collectionModel?.productCount ?? 0)本"
                bookCountLabel.isHidden = (collectionModel?.productCount == 0)
                if !bookCountLabel.isHidden && self.bookCountLabel.text != nil {
                    var bookSizeWidth =  (bookCountLabel.text?.exp_widthForComment(font: self.bookCountLabel.font))!+12.0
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
        maker.backgroundColor = UIColor.white.withAlphaComponent(frameMask)
        maker.exp_viewRadius(4)
    }

    lazy var bookImageView = UIImageView().then { (maker) in
        maker.exp_viewRadius(4)
        maker.backgroundColor = UIColor.adapterColor("#F5F5F5")
        maker.contentMode = .scaleAspectFill
        let name = "pic_book_\(Int(arc4random()%12)+1)"
        maker.image = UIImage(named: name)
    }

    lazy var bookShadowImageView = UIImageView().then { (maker) in
        //x.exp_viewRadius(4)
        maker.contentMode = .scaleAspectFit
        maker.image = R.image.book_no_Image_shadow()
    }

    lazy var titleLabel = UILabel().then { (maker) in
        maker.textColor = .x000000_90
        maker.font = .sBold16
        maker.lineHeight(22.fit)
        maker.numberOfLines = 2
    }

    lazy var subtitleLabel = UILabel().then { (maker) in
        maker.textColor = .x000000_50
        maker.font = .xLight14
        maker.lineHeight(20.fit)
        maker.numberOfLines = 3
    }

    lazy var bookCountLabel = UILabel().then { (maker) in
        maker.textColor = UIColor.white.withAlphaComponent(0.8)
        maker.layer.cornerRadius = 2
        maker.clipsToBounds = true
        maker.font = .xRegular10
        maker.textAlignment = .center
        maker.backgroundColor = .x000000_50
    }

    lazy var collectionDateLabel = UILabel().then { (maker) in
        maker.textColor = UIColor.black.withAlphaComponent(0.5)
        maker.font = .xLight12
        maker.textAlignment = .left
    }

    lazy var collectionDeleteLabel = UILabel().then { (maker) in
        maker.textColor = .x000000_90
        maker.font = .sBold14
        maker.textAlignment = .left
    }
}

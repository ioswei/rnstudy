//
//  SearchChoicenessTotalSubjectListCell.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2020/10/15.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class SearchChoicenessTotalSubjectListCell: UITableViewCell {

    // MARK: - Lifecycle
    override func awakeFromNib() {
        super.awakeFromNib()
    }

    override func setSelected(_ selected: Bool, animated: Bool) {
        super.setSelected(selected, animated: animated)
    }

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)

        self.selectionStyle = .none
        self.backgroundColor = .white

        self.addSubview(frameView)
        frameView.addSubview(bookImageView)
        frameView.insertSubview(bookShadowImageView, belowSubview: bookImageView)
        self.addSubview(titleLabel)
        self.addSubview(subtitleLabel)
        self.addSubview(collectionDateLabel)
        self.addSubview(hotNumberButton)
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

        collectionDateLabel.snp.makeConstraints { (maker) in
            maker.left.equalTo(bookImageView.snp.right).offset(20)
            maker.width.equalTo(160)
            maker.bottom.equalTo(self.frameView.snp_bottom).offset(-12)
        }

        hotNumberButton.snp.makeConstraints { (maker) in
            maker.left.equalTo(collectionDateLabel.snp.right).offset(10)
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

    override func layoutSubviews() {
        super.layoutSubviews()
    }

    required init?(coder aDecoder: NSCoder) {
        super.init(coder: aDecoder)
    }
    // MARK: - Public Methods
    var frameMask: CGFloat = 0.5 {
        didSet {
            self.frameView.backgroundColor = UIColor.white.withAlphaComponent(frameMask)
        }
    }

    // MARK: - Setter
    var seachResultModel: SeachResultModel? {
        didSet {
            guard seachResultModel != nil else {
                return
            }
            
            bookImageView.loadImagePath(path: seachResultModel?.images.listImages.first, placeholder: R.image.book_no_Image(), true)
            titleLabel.text = seachResultModel?.title
            subtitleLabel.text = seachResultModel?.description
            titleLabel.lineHeight(22.fit)
            subtitleLabel.lineHeight(20.fit)
            bookCountLabel.text = "\(seachResultModel?.productCount ?? 0)本"
            bookCountLabel.isHidden = (seachResultModel?.productCount == 0)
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
            hotNumberButton.setTitle(seachResultModel?.heatStr, for: .normal)
            hotNumberButton.imagePosition(at: .left, space: 2)
        }
    }

    // MARK: - Getter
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
        maker.isHidden = true
        maker.textColor = .x999999
        maker.font = .xRegular10
        maker.text = ""
        maker.textAlignment = .left
    }

    lazy var hotNumberButton = UIButton().then { (maker) in
        maker.isHidden = true
        maker.setTitleColor(.x999999, for: .normal)
        maker.titleLabel?.font = .xRegular10
        maker.setImage(R.image.icon_fire_black(), for: .normal)
        maker.contentHorizontalAlignment = .right
    }
}

//
//  SICartoonActivityListCell.swift
//  SISYPHE
//
//  Created by awl on 2024/5/31.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import SiSYPHEBase
import SiSYPHEUIKit
import UIKit

class SICartoonActivityListCell: BaseCell {
    let coverImageView = UIImageView().then { imageView in
        imageView.contentMode = .scaleAspectFill
        imageView.clipsToBounds = true
        imageView.layer.cornerRadius = 8
    }

    let titleLabel = SILabel().then { label in
        label.font = UIFont.font_title_04_500()
        label.numberOfLines = 2
        label.textColor = UIColor.color_text_icon_black_1
    }

    let timeLabel = UILabel().then { label in
        label.font = UIFont.font_body_03_400()
        label.textColor = UIColor.color_text_icon_black_3
    }

    override var model: Any? {
        didSet {
            if let detailModel = model as? SICartoonActivityListModel {
                coverImageView.si.loadImagePath(path: detailModel.imgUrl, placeholder: R.image.mall_banner_placeholder(), true)

                titleLabel.attributedText = detailModel.title.si.stringToAttribute(titleLabel.font)

                timeLabel.text = detailModel.date

                coverImageView.backgroundColor = UIColor.adapterColor("#F8F8F8")
            }
        }
    }

    override func viewLayout() {
        addSubviews([coverImageView, titleLabel, timeLabel])
        coverImageView.snp.makeConstraints { make in
            make.left.equalTo(SpacingMacro.spacing_m)
            make.right.equalTo(-SpacingMacro.spacing_m)
            make.height.equalTo((QWidthScreen - 2 * SpacingMacro.spacing_m) * 202 / 358)
            make.top.equalToSuperview()
        }

        titleLabel.snp.makeConstraints { make in
            make.left.right.equalTo(coverImageView)
            make.top.equalTo(coverImageView.snp.bottom).offset(8)
        }

        timeLabel.snp.makeConstraints { make in
            make.top.equalTo(titleLabel.snp.bottom).offset(SpacingMacro.spacing_xxs)
            make.left.right.equalTo(titleLabel)
            make.bottom.equalToSuperview()
        }
    }

    override func bind() {
    }
}

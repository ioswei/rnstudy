//
//  CulturalAuthorCell.swift
//  SISYPHE
//
//  Created by Link on 2021/9/2.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class CulturalAuthorCell: UICollectionViewCell {
    var authorIsSelected = false
    var authorModal: ActivityAuthorModel? {
        didSet {
            headImageView.si.loadImagePath(path: authorModal?.imgUrl, placeholder: R.image.activity_head_placeholder())
            arrwoIconImageView.isHidden = !authorIsSelected
            nameLabel.text = authorModal?.type == .guest ? authorModal?.guestName : authorModal?.authorDisplayText
        }
    }

    var nameLabel: UILabel = {
        let label = UILabel()
        label.font = .xRegular(12)
        label.textColor = .black
        label.textAlignment = .center
        label.lineBreakMode = .byTruncatingTail
        return label
    }()

    // 头像
    lazy var headImageView = UIImageView().then { imageView in
        imageView.cornerRadius = 24
    }

    // arrow
    lazy var arrwoIconImageView = UIImageView().then { imageView in
        imageView.image = R.image.cultural_time_icon_up()
    }

    func layoutView() {
        contentView.addSubviews([headImageView, arrwoIconImageView, nameLabel])
        headImageView.snp.makeConstraints { make in
            make.top.equalTo(0)
            make.centerX.equalToSuperview()
            make.width.height.equalTo(48)
        }

        nameLabel.snp.makeConstraints { make in
            make.left.right.equalTo(0)
            make.top.equalTo(headImageView.snp.bottom).offset(8)
        }

        arrwoIconImageView.snp.makeConstraints { make in
            make.bottom.equalTo(0)
            make.width.equalTo(12)
            make.height.equalTo(8)
            make.centerX.equalToSuperview()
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

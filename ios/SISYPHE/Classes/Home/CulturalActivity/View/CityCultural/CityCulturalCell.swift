//
//  CityCulturalCell.swift
//  SISYPHE
//
//  Created by Link on 2021/11/3.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import class SiSYPHEBase.BaseCell
import UIKit

class CityCulturalCell: BaseCell {
    var myActivityModal: CulturalActivityListModel? {
        didSet {
            self.titleLabel.text = myActivityModal?.activityName
            self.activityTimeLabel.text = myActivityModal?.getActivityTimeStirng()
            self.activityLocationLabel.text = myActivityModal?.addressDetail
            self.iconView.si.loadImagePath(path: myActivityModal?.placardImg)
            self.activityLocationLabel.si.lineHeight(20.fit)
            self.titleLabel.si.lineHeight(26.fit)
        }
    }

    lazy var backImageView = UIImageView().then { imageView in
        imageView.backgroundColor = .white
        imageView.cornerRadius = 8
    }

    lazy var titleLabel = UILabel().then { label in
        label.qk.setProperty(font: .sBold16, title: "", fontColor: .black)
        label.numberOfLines = 2
        label.si.lineHeight(26)
    }

    /// 活动图片
    lazy var iconView = UIImageView().then { imageView in
        imageView.image = UIImage(named: "store_goods_pld")
        imageView.addShadow(ofColor: .x7A7A7A, radius: 6, offset: CGSize(width: 0, height: 3), opacity: 0.3)
        imageView.contentMode = .scaleAspectFill
        imageView.clipsToBounds = true
    }

    /// 虚线
    private let dashLine: UIImageView = {
        let dashLine: UIImageView = UIImageView(frame: CGRect(x: 135, y: 83.8, width: 200, height: 1))
        dashLine.backgroundColor = .adapterColor("#F0F0F0")

        return dashLine
    }()

    // 活动时间
    lazy var activityTimeLabel = UILabel().then { label in
        label.font = .xRegular(12.fit)
        label.textColor = .x333333
    }

    // 活动地点
    lazy var activityLocationLabel = UILabel().then { label in
        label.font = .xRegular(12.fit)
        label.textColor = .black
        label.numberOfLines = 2
    }

    lazy var timeIcon = UIImageView().then { timeIcon in
        timeIcon.frame = CGRect(x: 133, y: 103, width: 14, height: 14)
        timeIcon.image = R.image.cultural_time_icon()
    }

    lazy var locationIcon = UIImageView().then { locationIcon in
        locationIcon.frame = CGRect(x: 133, y: 125, width: 14, height: 14)
        locationIcon.image = R.image.cultural_location_icon()
    }

    override func viewLayout() {
        contentView.addSubview(backImageView)
        backImageView.snp.makeConstraints({ make in
            make.top.equalTo(contentView)
            make.left.equalTo(contentView).offset(14)
            make.right.equalTo(contentView).offset(-18)
            make.bottom.equalTo(contentView).offset(-10)
            make.height.equalTo(170)
        })

        contentView.addSubview(iconView)
        iconView.snp.makeConstraints { make in
            make.top.equalTo(contentView).offset(11)
            make.left.equalTo(contentView).offset(26)
            make.width.equalTo(98)
            make.height.equalTo(147)
        }

        contentView.addSubview(dashLine)

        contentView.addSubview(titleLabel)
        titleLabel.snp.makeConstraints { make in
            make.left.equalTo(iconView.snp.right).offset(12)
            make.top.equalTo(contentView).offset(17)
            make.right.equalTo(contentView).offset(-31)
        }

        contentView.addSubview(timeIcon)
        contentView.addSubview(activityTimeLabel)
        contentView.addSubview(locationIcon)
        contentView.addSubview(activityLocationLabel)

        dashLine.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(136)
            make.top.equalTo(titleLabel.snp.bottom).offset(13)
            make.right.equalToSuperview().offset(-39)
            make.height.equalTo(0.5)
        }

        timeIcon.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(133)
            make.top.equalTo(dashLine.snp.bottom).offset(14)
            make.width.height.equalTo(14)
        }

        locationIcon.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(133)
            make.top.equalTo(dashLine.snp.bottom).offset(36)
            make.width.height.equalTo(14)
        }

        activityTimeLabel.snp.makeConstraints { make in
            make.left.equalTo(timeIcon.snp.right).offset(6)
            make.centerY.equalTo(timeIcon)
        }

        activityLocationLabel.snp.makeConstraints { make in
            make.left.equalTo(locationIcon.snp.right).offset(6)
            make.top.equalTo(locationIcon).offset(-2)
            make.right.equalTo(contentView).offset(-36)
        }
    }
}

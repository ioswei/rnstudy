//
//  ActivityCollectionCell.swift
//  SISYPHE
//
//  Created by Link on 2021/12/23.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//  

import class SiSYPHEBase.BaseCell
import UIKit


class ActivityCollectionCell: BaseCell {
    var myActivityModal: MyActivityModel? {
        didSet {
            titleLabel.cityName = myActivityModal?.areaCity
            titleLabel.activeityTitle = myActivityModal?.activityName
            
            self.activityTimeLabel.text = myActivityModal?.getActivityTimeStirng()
            self.activityLocationLabel.text = myActivityModal?.addressDetail
            self.iconView.si.loadImagePath(path: myActivityModal?.placardImg)
            self.activityLocationLabel.si.lineHeight(20.fit)
        }
    }

    lazy var backImageView = UIImageView().then { imageView in
        imageView.backgroundColor = .white
        imageView.cornerRadius = 8
    }

    lazy var titleLabel = ActivityTitleLabel().then { label in
        label.isUserInteractionEnabled = false
        label.titleFont = UIFont.sBold(16)
        label.titleLineHeight = 24
//        label.cityOffsetY = 4.5.fit
        label.setupCityThemeColor(color: .adapterColor("#000000"))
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
        UIGraphicsBeginImageContext(dashLine.frame.size) // 位图上下文绘制区域
        dashLine.image?.draw(in: dashLine.bounds)

        let context: CGContext = UIGraphicsGetCurrentContext()!

        context.setLineCap(CGLineCap.square)

        let lengths: [CGFloat] = [4, 4]

        context.setStrokeColor(UIColor.adapterColor("#7A7A7A", 0.15).cgColor)
        context.setLineWidth(1.2)
        context.setLineDash(phase: 0, lengths: lengths)
        context.move(to: CGPoint(x: 0, y: 0.6))
        context.addLine(to: CGPoint(x: 184.fit, y: 0.6))
        context.strokePath()

        dashLine.image = UIGraphicsGetImageFromCurrentImageContext()

        return dashLine
    }()

    // 活动时间
    lazy var activityTimeLabel = UILabel().then { label in
        label.font = .xRegular(12.fit)
        label.textColor = .adapterColor("#333333", 0.5)
//        label.text = "2021.10.26 14:30 - 16:30"
    }

    // 活动地点
    lazy var activityLocationLabel = UILabel().then { label in
        label.font = .xRegular(12.fit)
        label.textColor = .adapterColor("#333333", 0.5)
//        label.text = "天津市河西区乐园道9号万象城b1大地厅地址 最多写两排每一排最多20字"
        label.numberOfLines = 2
    }

    lazy var timeIcon = UIImageView().then { timeIcon in
        timeIcon.frame = CGRect(x: 133, y: 103, width: 14, height: 14)
        timeIcon.image = R.image.myCollection_time_icon()
    }

    lazy var locationIcon = UIImageView().then { locationIcon in
        locationIcon.frame = CGRect(x: 133, y: 125, width: 14, height: 14)
        locationIcon.image = R.image.myCollection_loc_icon()
    }

    override func viewLayout() {
        contentView.addSubview(backImageView)
        backImageView.snp.makeConstraints({ make in
            make.top.equalTo(contentView).offset(11)
            make.left.equalTo(contentView).offset(16)
            make.right.equalTo(contentView).offset(-16)
            make.height.equalTo(145)
        })

        contentView.addSubview(iconView)
        iconView.snp.makeConstraints { make in
            make.top.equalTo(contentView).offset(23)
            make.left.equalTo(contentView).offset(28)
            make.width.equalTo(80)
            make.height.equalTo(121)
        }

        contentView.addSubview(dashLine)

        contentView.addSubview(titleLabel)
        titleLabel.snp.makeConstraints { make in
            make.left.equalTo(iconView.snp.right).offset(16)
            make.top.equalTo(contentView).offset(23)
            make.right.equalTo(contentView).offset(-32)
        }

        contentView.addSubview(timeIcon)
        contentView.addSubview(activityTimeLabel)
        contentView.addSubview(locationIcon)
        contentView.addSubview(activityLocationLabel)
        
        dashLine.snp.makeConstraints { make in
            make.left.right.equalTo(titleLabel)
            make.top.equalTo(titleLabel.snp.bottom).offset(8)
            make.height.equalTo(1.2)
        }
        
        timeIcon.snp.makeConstraints { make in
            make.left.equalTo(titleLabel)
            make.top.equalTo(dashLine.snp.bottom).offset(9)
            make.width.height.equalTo(14)
        }
        
        locationIcon.snp.makeConstraints { make in
            make.left.equalTo(titleLabel)
            make.top.equalTo(dashLine.snp.bottom).offset(29)
            make.width.height.equalTo(14)
        }

        activityTimeLabel.snp.makeConstraints { make in
            make.left.equalTo(timeIcon.snp.right).offset(5)
            make.centerY.equalTo(timeIcon)
        }

        activityLocationLabel.snp.makeConstraints { make in
            make.left.equalTo(locationIcon.snp.right).offset(5)
            make.top.equalTo(locationIcon).offset(-2)
            make.right.equalTo(titleLabel)
        }
        
    }

}

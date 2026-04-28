//
//  myActivityCell.swift
//  SISYPHE
//
//  Created by Link on 2021/9/16.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import class SiSYPHEBase.BaseCell
import UIKit

class MyActivityCell: BaseCell {
    var myActivityModal: MyActivityModel? {
        didSet {
            titleLabel.cityName = myActivityModal?.areaCity
            titleLabel.activeityTitle = myActivityModal?.activityName
            // 活动时间
            if let startTime = myActivityModal?.activityStartTime.dateTimeIOS15_4?.si.stringIOS15_4(withFormat: "yyyy.MM.dd HH:mm")
                , let endTime = myActivityModal?.activityEndTime.dateTimeIOS15_4?.si.stringIOS15_4(withFormat: "HH:mm") {
                activityTimeLabel.text = startTime + " - " + endTime
            }
            activityLocationLabel.text = myActivityModal?.addressDetail
            activityLocationLabel.si.lineHeight(20.fit)
            iconView.coverImageView.si.loadImagePath(path: myActivityModal?.placardImg)

            /// 已经报名
            if myActivityModal?.activityStatus == .notStart && myActivityModal?.publishStatus == .release {
                backImageView.image = R.image.my_activity_back_cell_appied()
                backImageView.snp.updateConstraints({ make in
                    make.height.equalTo(243.fit)
                })
                checkQrcodeButton.isHidden = false
                titleLabel.setupCityThemeColor(color: .adapterColor("#004F23"))
            } else {
                backImageView.image = R.image.my_activity_back_cell()
                backImageView.snp.updateConstraints({ make in
                    make.height.equalTo(202.fit)
                })
                checkQrcodeButton.isHidden = true
                titleLabel.setupCityThemeColor(color: .adapterColor("#000000"))

                Tracker.track(event: SysAnalyticsExposureName.xxfactivity_my_explod_enter.rawValue)
            }
        }
    }

    lazy var backImageView = UIImageView().then { imageView in
        imageView.image = R.image.my_activity_back_cell()
    }

    lazy var titleLabel = ActivityTitleLabel().then { label in
        label.isUserInteractionEnabled = false
        label.titleFont = .sBold(14.fit)
        label.cityCenterRatio = 0.15
    }

    /// 活动图片
    lazy var iconView = ImageShadowBaseView().then { imageView in
        imageView.coverImageView.cornerRadius = 0
    }

    /// 虚线
    private let dashLine: UIImageView = {
        let dashLine: UIImageView = UIImageView(frame: CGRect(x: 150.fit, y: 76.fit, width: 184.fit, height: 1.2))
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
        label.textColor = .x333333
//        label.text = "2021.10.26 14:30 - 16:30"
    }

    // 活动地点
    lazy var activityLocationLabel = UILabel().then { label in
        label.font = .xRegular(12.fit)
        label.textColor = .black
//        label.text = "天津市河西区乐园道9号万象城b1大地厅地址 最多写两排每一排最多20字"
        label.numberOfLines = 2
    }

    lazy var timeIcon = UIImageView().then { timeIcon in
        timeIcon.frame = CGRect(x: 148.fit, y: 96.fit, width: 14, height: 14)
        timeIcon.image = R.image.cultural_time_icon()
    }

    lazy var locationIcon = UIImageView().then { locationIcon in
        locationIcon.frame = CGRect(x: 148.fit, y: 118.fit, width: 14, height: 14)
        locationIcon.image = R.image.cultural_location_icon()
    }

    /// 查看二维码
    lazy var checkQrcodeButton = UIButton().then { button in
        button.qk.setProperty(font: .xRegular(12.fit), title: "查看报名二维码", fontColor: .adapterColor("#004F23"))
        button.setImageForAllStates(EFIconFontSisypheTool.imageArrowRight(color: .adapterColor("#004F23"), size: 12.fit))
    }

    override func viewLayout() {
        contentView.addSubview(backImageView)
        backImageView.snp.makeConstraints({ make in
            make.top.equalTo(contentView)
            make.left.equalTo(contentView).offset(7.fit)
            make.right.equalTo(contentView).offset(-9.fit)
            make.bottom.equalTo(contentView).offset(-2.fit)
            make.height.equalTo(202.fit)
        })

        contentView.addSubview(iconView)
        iconView.snp.makeConstraints { make in
            make.top.equalTo(contentView).offset(22.fit)
            make.left.equalTo(contentView).offset(37.fit)
            make.width.equalTo(98.fit)
            make.height.equalTo(147.fit)
        }

        contentView.addSubview(dashLine)

        contentView.addSubview(titleLabel)
        titleLabel.snp.makeConstraints { make in
            make.left.equalTo(iconView.snp.right).offset(12.fit)
            make.top.equalTo(contentView).offset(25.fit)
            make.right.equalTo(contentView).offset(-40.fit)
        }

        dashLine.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(148.fit)
            make.top.equalTo(titleLabel.snp.bottom).offset(12.fit)
            make.right.equalTo(-39.fit)
            make.height.equalTo(1.2)
        }

        contentView.addSubview(timeIcon)
        contentView.addSubview(activityTimeLabel)
        contentView.addSubview(locationIcon)
        contentView.addSubview(activityLocationLabel)
        // CGRect(x: 148.fit, y: 118.fit, width: 14, height: 14)
        timeIcon.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(148.fit)
            make.top.equalTo(dashLine.snp.bottom).offset(14.fit)
            make.width.height.equalTo(14)
        }

        locationIcon.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(148.fit)
            make.top.equalTo(dashLine.snp.bottom).offset(36.fit)
            make.width.height.equalTo(14)
        }

        activityTimeLabel.snp.makeConstraints { make in
            make.left.equalTo(timeIcon.snp.right).offset(6)
            make.centerY.equalTo(timeIcon)
        }

        activityLocationLabel.snp.makeConstraints { make in
            make.left.equalTo(locationIcon.snp.right).offset(6)
            make.top.equalTo(locationIcon).offset(-2.fit)
            make.right.equalTo(contentView).offset(-36.fit)
        }

        contentView.addSubview(checkQrcodeButton)
        checkQrcodeButton.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.bottom.equalToSuperview().offset(-19.fit)
            make.height.equalTo(42.fit)
        }
        checkQrcodeButton.si.imagePosition(at: .right, space: 6)
    }
}

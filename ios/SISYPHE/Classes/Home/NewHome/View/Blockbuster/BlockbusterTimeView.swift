//
//  BlockbusterTimeView.swift
//  SISYPHE
//
//  Created by 王科茗 on 2023/9/27.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import SiSYPHEUIKit
import UIKit

class BlockbusterTimeView: UIView {
    var timer: Timer? // 倒计时计时器

    lazy var preSaleLabel = UILabel().then { label in
        label.font = .font_label_03_400()
        label.textColor = .color_text_icon_black_3
    }

    lazy var contenView = UIView()

    lazy var dayLabel = UILabel().then { label in
        label.font = .font_label_03_500()
        label.textColor = .color_text_icon_white_1
        label.textAlignment = .center
        label.backgroundColor = .color_background_brand_tertiary_6
        label.cornerRadius = 2.fit
    }

    lazy var dayTitleLabel = UILabel().then { label in
        label.font = .font_label_03_400()
        label.textColor = .color_text_icon_black_3
        label.text = "天"
    }

    lazy var hourLabel = UILabel().then { label in
        label.font = .font_label_03_500()
        label.textColor = .color_text_icon_white_1
        label.textAlignment = .center
        label.backgroundColor = .color_background_brand_tertiary_6
        label.cornerRadius = 2.fit
    }

    lazy var hourColonLabel = UILabel().then { label in
        label.font = .font_label_03_400()
        label.textColor = .color_text_icon_black_3
        label.text = ":"
    }

    lazy var minuteLabel = UILabel().then { label in
        label.font = .font_label_03_500()
        label.textColor = .color_text_icon_white_1
        label.textAlignment = .center
        label.backgroundColor = .color_background_brand_tertiary_6
        label.cornerRadius = 2.fit
    }

    var model: SIHomeHeavyGoodsModel = SIHomeHeavyGoodsModel() {
        didSet {
            destroyTimer()

            // 若后台关闭显示卡片倒计时
            if !model.enableCountdown {
                showTime(model.showDateTime)
                return
            }

            // 没具体开售时间
            if model.saleTimeStamp == 0 {
                showTime(model.showDateTime)
                return
            }

            let saleTime = model.saleTimeStamp / 1000.0
            let nowTime = (QSign.shared.getSystemTimestamp() + QSign.shared.offsetTimestamp) / 1000.0
            let tempTime: Int64 = Int64(saleTime - nowTime)
            if tempTime > 0 {
                showCountdown()
            } else {
                if model.todaySale {
                    // 今日开售
                    showTime(model.showDateTime)
                } else {
                    /// 之前开售
                    let saleDate = Date(timeIntervalSince1970: saleTime)
                    showTime(saleDate.si.stringIOS15_4(withFormat: "MM月dd日"))
                }
            }
        }
    }
    
    /// 显示时间，不显示倒计时
    /// - Parameter time: 显示时间
    private func showTime(_ time: String) {
        contenView.isHidden = true
        preSaleLabel.text = time
        minuteLabel.snp.removeConstraints()
        preSaleLabel.snp.remakeConstraints { make in
            make.left.right.equalToSuperview()
            make.centerY.equalToSuperview()
        }
    }

    /// 显示倒计时
    private func showCountdown() {
        contenView.isHidden = false
        preSaleLabel.text = "距发售"
        preSaleLabel.snp.remakeConstraints { make in
            make.left.equalToSuperview()
            make.centerY.equalToSuperview()
        }
        minuteLabel.snp.remakeConstraints { make in
            make.left.equalTo(hourColonLabel.snp.right).offset(4.sfit)
            make.centerY.equalTo(dayLabel)
            make.width.equalTo(20.sfit)
            make.height.equalToSuperview()
            make.right.equalToSuperview()
        }
        timer = Timer(timeInterval: 1.0, target: self, selector: #selector(timerFired), userInfo: nil, repeats: true)
        if let timer = timer {
            RunLoop.current.add(timer, forMode: .common)
            timer.fire()
        }
    }

    private func destroyTimer() {
        timer?.invalidate()
        timer = nil
    }

    @objc func timerFired() {
        let saleTime = model.saleTimeStamp / 1000.0
        let nowTime = (QSign.shared.getSystemTimestamp() + QSign.shared.offsetTimestamp) / 1000.0
        var tempTime: Int64 = Int64(saleTime - nowTime)
        if tempTime < 0 {
            // 倒计时结束
            destroyTimer()
            if model.todaySale {
                // 今日开售
                showTime("今天")
            } else {
                /// 之前开售
                let saleDate = Date(timeIntervalSince1970: saleTime)
                showTime(saleDate.si.stringIOS15_4(withFormat: "MM月dd日"))
            }
            return
        }

        let days = tempTime / (24 * 3600)
        tempTime = tempTime % (24 * 3600)
        // 小时计算
        // 时
        let hour = tempTime / 3600
        tempTime = tempTime % 3600
        // 分
        let minute = tempTime / 60
        tempTime = tempTime % 60
        // 秒
        let second = tempTime
        
        let dayString = "\(days)"
        if days < 1 {
            dayLabel.text = String(format: "%.2d", hour)
            dayTitleLabel.text = ":"
            hourLabel.text = String(format: "%.2d", minute)
            minuteLabel.text = String(format: "%.2d", second)
        } else {
            dayLabel.text = dayString
            dayTitleLabel.text = "天"
            hourLabel.text = String(format: "%.2d", hour)
            minuteLabel.text = String(format: "%.2d", minute)
        }
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        layoutUI()
    }

    func layoutUI() {
        addSubviews([preSaleLabel, contenView])
        preSaleLabel.snp.makeConstraints { make in
            make.left.equalToSuperview()
            make.centerY.equalToSuperview()
        }

        contenView.snp.makeConstraints { make in
            make.left.equalTo(preSaleLabel.snp.right).offset(4.sfit)
            make.centerY.equalToSuperview()
            make.right.equalToSuperview()
        }

        contenView.addSubviews([dayLabel, dayTitleLabel, hourLabel, hourColonLabel, minuteLabel])
        dayLabel.snp.makeConstraints { make in
            make.left.height.equalToSuperview()
            make.centerY.equalToSuperview()
            make.width.equalTo(20.sfit)
        }

        dayTitleLabel.snp.makeConstraints { make in
            make.centerY.equalTo(dayLabel)
            make.left.equalTo(dayLabel.snp.right).offset(4.sfit)
        }

        hourLabel.snp.makeConstraints { make in
            make.left.equalTo(dayTitleLabel.snp.right).offset(4.sfit)
            make.centerY.equalTo(dayLabel)
            make.width.equalTo(20.sfit)
            make.height.equalToSuperview()
        }

        hourColonLabel.snp.makeConstraints { make in
            make.centerY.equalTo(dayLabel)
            make.left.equalTo(hourLabel.snp.right).offset(4.sfit)
        }

        minuteLabel.snp.makeConstraints { make in
            make.left.equalTo(hourColonLabel.snp.right).offset(4.sfit)
            make.centerY.equalTo(dayLabel)
            make.width.equalTo(20.sfit)
            make.height.equalToSuperview()
            make.right.equalToSuperview()
        }
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}

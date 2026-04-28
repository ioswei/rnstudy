//
//  SIHeavyweightReleaseTimeView.swift
//  SISYPHE
//
//  Created by blank on 2024/6/4.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import SiSYPHEUIKit
import UIKit

class SIHeavyweightReleaseTimeView: UIView {
    var timer: Timer? // 倒计时计时器

    private lazy var preSaleLabel: SILabel = {
        let label = SILabel.siLabel(UIFont.font_label_03_400(), textColor: .color_text_icon_white_3, text: "距发售")
        return label
    }()

    private lazy var releaseLabel: SILabel = {
        let label = SILabel.siLabel(UIFont.font_label_02_500(), textColor: .white, text: "5月31日发售")
        return label
    }()

    private lazy var contenView = UIView()

    private lazy var dayLabel: UILabel = {
        let label = UILabel()
        label.font = UIFont.font_label_03_500()
        label.textColor = .adapterColor("#2B1A12")
        label.textAlignment = .center
        label.backgroundColor = .xWhite(0.8)
        label.cornerRadius = SpacingMacro.radius_xs
        return label
    }()

    private lazy var dayTitleLabel: SILabel = {
        let label = SILabel.siLabel(UIFont.font_label_03_400(), textColor: .color_text_icon_white_3, text: "天")
        return label
    }()

    private lazy var hourLabel: UILabel = {
        let label = UILabel()
        label.font = UIFont.font_label_03_500()
        label.textColor = .adapterColor("#2B1A12")
        label.textAlignment = .center
        label.backgroundColor = .xWhite(0.8)
        label.cornerRadius = SpacingMacro.radius_xs
        return label
    }()

    private lazy var hourColonLabel: SILabel = {
        let label = SILabel.siLabel(UIFont.font_label_03_400(), textColor: .color_text_icon_white_3, text: ":")
        return label
    }()

    private lazy var minuteLabel: UILabel = {
        let label = UILabel()
        label.font = UIFont.font_label_03_500()
        label.textColor = .adapterColor("#2B1A12")
        label.textAlignment = .center
        label.backgroundColor = .xWhite(0.8)
        label.cornerRadius = SpacingMacro.radius_xs
        return label
    }()

    private lazy var minuteColonLabel: SILabel = {
        let label = SILabel.siLabel(UIFont.font_label_03_400(), textColor: .color_text_icon_white_3, text: ":")
        return label
    }()

    private lazy var secondLabel: UILabel = {
        let label = UILabel()
        label.font = UIFont.font_label_03_500()
        label.textColor = .adapterColor("#2B1A12")
        label.textAlignment = .center
        label.backgroundColor = .xWhite(0.8)
        label.cornerRadius = SpacingMacro.radius_xs
        return label
    }()

    var model: SIHeavyweightAggModel = SIHeavyweightAggModel() {
        didSet {
            destroyTimer()
            if model.textColor == 2 {
                releaseLabel.textColor = .color_text_icon_black_2
                preSaleLabel.textColor = .color_text_icon_black_2
                dayTitleLabel.textColor = .color_text_icon_black_2
                hourColonLabel.textColor = .color_text_icon_black_2
                minuteColonLabel.textColor = .color_text_icon_black_2
                dayLabel.backgroundColor = .color_text_icon_black_3
                hourLabel.backgroundColor = .color_text_icon_black_3
                minuteLabel.backgroundColor = .color_text_icon_black_3
                secondLabel.backgroundColor = .color_text_icon_black_3
                dayLabel.textColor = .color_text_icon_white_2
                hourLabel.textColor = .color_text_icon_white_2
                minuteLabel.textColor = .color_text_icon_white_2
                secondLabel.textColor = .color_text_icon_white_2
            } else {
                releaseLabel.textColor = .white
                preSaleLabel.textColor = .color_text_icon_white_3
                dayTitleLabel.textColor = .color_text_icon_white_3
                hourColonLabel.textColor = .color_text_icon_white_3
                minuteColonLabel.textColor = .color_text_icon_white_3
                dayLabel.backgroundColor = .white.withAlphaComponent(0.6)
                hourLabel.backgroundColor = .white.withAlphaComponent(0.6)
                minuteLabel.backgroundColor = .white.withAlphaComponent(0.6)
                secondLabel.backgroundColor = .white.withAlphaComponent(0.6)
                dayLabel.textColor = .color_text_icon_black_2
                hourLabel.textColor = .color_text_icon_black_2
                minuteLabel.textColor = .color_text_icon_black_2
                secondLabel.textColor = .color_text_icon_black_2
            }

            releaseLabel.text = "\(model.releaseShowTime)发售"

            updateNoSalesStatus()
        }
    }

    private func updateNoSalesStatus() {
        // 今日开售
        let saleTime = Double(model.releaseTimeStamp ?? Int(0.0)) / 1000.0
        switch model.noSalesStatus {
            
        case .today:
            let saleDate = Date(timeIntervalSince1970: saleTime)
            let dateString = saleDate.si.stringIOS15_4(withFormat: "HH:mm")
            releaseLabel.text = "今日 \(dateString) 开售"
            releaseLabel.isHidden = false
            contenView.isHidden = true
            preSaleLabel.isHidden = true
        case .noTime:
            releaseLabel.text = "敬请期待"
            releaseLabel.isHidden = false
            contenView.isHidden = true
            preSaleLabel.isHidden = true
        case .normal:
            releaseLabel.isHidden = true
            contenView.isHidden = false
            preSaleLabel.text = "距发售"
            preSaleLabel.isHidden = false
            timer = Timer(timeInterval: 1.0, target: self, selector: #selector(timerFired), userInfo: nil, repeats: true)
            if let timer = timer {
                RunLoop.current.add(timer, forMode: .common)
                timer.fire()
            }
        case .none:
            let dateString = model.releaseShowDate.si.stringIOS15_4(withFormat: "MM月dd日发售")
            releaseLabel.text = "\(dateString)"
            releaseLabel.isHidden = false
            contenView.isHidden = true
            preSaleLabel.isHidden = true
        }
    }
    
    private func destroyTimer() {
        timer?.invalidate()
        timer = nil
    }
    
    @objc func timerFired() {
        let nowTime = (QSign.shared.getSystemTimestamp() + QSign.shared.offsetTimestamp) / 1000.0
        var tempTime: Int64 = Int64(Double(model.releaseTimeStamp ?? Int(0.0)) / 1000.0 - nowTime)
        
        if tempTime < 0 {
            // 倒计时结束
            destroyTimer()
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
        dayLabel.text = dayString

        let dayTextWidth = dayString.si.widthForComment(font: UIFont.font_label_03_500(), height: 18.sfit) + 3.5 * 2

        if dayTextWidth < 20.sfit {
            dayLabel.snp.updateConstraints { make in
                make.size.equalTo(CGSize(width: 20.sfit, height: 18.sfit))
            }
        } else {
            dayLabel.snp.updateConstraints { make in
                make.size.equalTo(CGSize(width: dayTextWidth, height: 18.sfit))
            }
        }
        hourLabel.text = String(format: "%.2d", hour)
        minuteLabel.text = String(format: "%.2d", minute)
        secondLabel.text = String(format: "%.2d", second)
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        layoutUI()
    }

    func layoutUI() {
        addSubviews([releaseLabel, preSaleLabel, contenView])
        releaseLabel.snp.makeConstraints { make in
            make.left.right.centerY.equalToSuperview()
        }
        preSaleLabel.snp.makeConstraints { make in
            make.left.centerY.equalToSuperview()
            make.centerY.equalToSuperview()
        }

        contenView.snp.makeConstraints { make in
            make.centerY.equalToSuperview()
            make.right.equalToSuperview()
            make.height.equalTo(18.sfit)
        }

        contenView.addSubviews([dayLabel, dayTitleLabel, hourLabel, hourColonLabel, minuteLabel, minuteColonLabel, secondLabel])
        let size = CGSize(width: 20.sfit, height: 18.sfit)
        dayLabel.snp.makeConstraints { make in
            make.left.equalTo(preSaleLabel.snp.right).offset(SpacingMacro.spacing_xxs)
            make.centerY.equalToSuperview()
            make.size.equalTo(size)
        }

        dayTitleLabel.snp.makeConstraints { make in
            make.centerY.equalTo(dayLabel)
            make.left.equalTo(dayLabel.snp.right).offset(4.sfit)
        }

        hourLabel.snp.makeConstraints { make in
            make.left.equalTo(dayTitleLabel.snp.right).offset(4.sfit)
            make.centerY.equalTo(dayLabel)
            make.size.equalTo(size)
        }

        hourColonLabel.snp.makeConstraints { make in
            make.centerY.equalTo(dayLabel)
            make.left.equalTo(hourLabel.snp.right).offset(4.sfit)
        }

        minuteLabel.snp.makeConstraints { make in
            make.left.equalTo(hourColonLabel.snp.right).offset(4.sfit)
            make.centerY.equalTo(dayLabel)
            make.size.equalTo(size)
        }

        minuteColonLabel.snp.makeConstraints { make in
            make.centerY.equalTo(dayLabel)
            make.left.equalTo(minuteLabel.snp.right).offset(4.sfit)
        }

        secondLabel.snp.makeConstraints { make in
            make.left.equalTo(minuteColonLabel.snp.right).offset(4.sfit)
            make.centerY.equalTo(dayLabel)
            make.size.equalTo(size)
        }
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}

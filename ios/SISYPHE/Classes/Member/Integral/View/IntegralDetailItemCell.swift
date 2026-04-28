//
//  IntegralDetailItemCell.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/9/26.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import Then
import SnapKit
import SiSYPHEUIKit
import class SiSYPHEBase.BaseCell

class IntegralDetailItemCell: BaseCell {
    
    let titleLabel = UILabel().then { label in
        label.font = .font_label_02_400()
        label.textColor = .color_text_icon_black_1
        label.numberOfLines = 2
        label.setContentHuggingPriority(.defaultLow, for: .vertical)
        label.setContentHuggingPriority(.defaultLow, for: .horizontal)
    }
    
    ///第一行描述
    let descriptionLabel = UILabel().then { label in
        label.font = .font_label_03_400()
        label.textColor = .color_text_icon_black_4
        label.numberOfLines = 0
        label.setContentHuggingPriority(.defaultHigh, for: .vertical)
    }
    
    let integralLabel = UILabel().then { label in
        label.font = .font_label_02_400()
        label.setContentHuggingPriority(.defaultHigh, for: .horizontal)
    }
    
    let waitingLabel = UILabel().then { label in
        label.font = .xRegular(10)
        label.textColor = .x999999
        label.text = "待生效"
        label.isHidden = true
    }
    
    /// 最后一个cell
    var isLastOne: Bool = true
    
    /// 是第一个元素
    var isFirstOne: Bool = false
    
    //MARK: - init funcs
    override func mounted() {
        contentView.backgroundColor = .color_background_white
        
    }
    
    override func viewLayout() {
        self.contentView.addSubviews([
            self.titleLabel, self.descriptionLabel, self.integralLabel, self.waitingLabel
        ])
        self.titleLabel.snp.makeConstraints { maker in
            maker.leading.equalToSuperview().offset(SpacingMacro.spacing_m)
            maker.top.equalToSuperview().offset(SpacingMacro.spacing_m)
        }
        self.integralLabel.snp.makeConstraints { maker in
            maker.left.equalTo(self.titleLabel.snp.right).offset(SpacingMacro.spacing_m)
            maker.centerY.equalTo(titleLabel)
            maker.trailing.equalToSuperview().offset(-SpacingMacro.spacing_m)
        }
        self.descriptionLabel.snp.makeConstraints { maker in
            maker.left.equalTo(self.titleLabel)
            maker.right.equalToSuperview().offset(-SpacingMacro.spacing_m)
            maker.top.equalTo(self.titleLabel.snp.bottom).offset(SpacingMacro.spacing_xxxs)
            maker.bottom.equalToSuperview().offset(-SpacingMacro.spacing_xs)
        }
        
        self.waitingLabel.snp.makeConstraints { make in
            make.top.equalTo(self.integralLabel.snp.bottom).offset(SpacingMacro.spacing_xxxs)
            make.right.equalTo(self.integralLabel)
        }
        let separator = UIView()
        separator.backgroundColor = .color_line_gray_2
        self.contentView.addSubview(separator)
        separator.snp.makeConstraints { maker in
            maker.leading.equalToSuperview().offset(SpacingMacro.spacing_m)
            maker.trailing.equalToSuperview().offset(-SpacingMacro.spacing_m)
            maker.bottom.equalToSuperview()
            maker.height.equalTo(0.5)
        }
    }
    
    func config(_ model: IntegralDynamicModel) {
        self.titleLabel.text = model.title
        let date = model.time.dateTimeIOS15_4
        let timeString = date?.si.stringIOS15_4(withFormat: "yyyy.MM.dd") ?? "1970.01.01"
        ///交易时间
        let tradingHoursDate = model.tradingHours.dateTimeIOS15_4
        let tradingHoursTimeString = tradingHoursDate?.si.stringIOS15_4(withFormat: "yyyy.MM.dd") ?? "1970.01.01"
        self.integralLabel.text = String(
            format: "\((model.integral.double() ?? 0) > 0 ? "+" : "")%.2f",
            model.integral.double() ?? 0)
        switch model.batchState {
        case 1:
            // 获取
            var description = "获得时间：\(timeString)"
            if model.integralDetailType == .CONSUME_EVENT {
                // 行为为消费事件
                description = "交易完成时间：\(tradingHoursTimeString)"
                if model.integralDetailStatus == 0 {
                    description += "\n预计生效时间：\(timeString)\n如发生售后行为，积分将取消生效"
                    self.waitingLabel.isHidden = false
                } else {
                    self.waitingLabel.isHidden = true
                    description += "\n积分生效时间：\(timeString)"
                }
            }
            if !model.remark.isEmpty {
                description += "\n\(model.remark)"
            }
            setupDesc(description)
            self.integralLabel.textColor = .color_text_icon_brand_primary
        case 2, 3:
            // 消耗&过期
            var tempStr = ""
            if model.title.contains("积分商城兑换") {
                tempStr = "兑换"
            } else {
                tempStr = "消耗"
            }
            var description = "\(model.batchState == 2 ? tempStr : "过期")时间：\(timeString)"
            if !model.remark.isEmpty {
                description += "\n\(model.remark)"
            }
            setupDesc(description)
            self.integralLabel.textColor = .color_text_icon_black_2
            self.waitingLabel.isHidden = true
        default:
            break
        }
    }
    
    
    /// 设置文本
    /// - Parameter desc: text
    func setupDesc(_ desc: String) {
        let attributedString = NSMutableAttributedString(string: desc)
        // 创建段落样式
        let paragraphStyle = NSMutableParagraphStyle()
        paragraphStyle.lineSpacing = 2.sfit
        paragraphStyle.minimumLineHeight = 18.sfit
        paragraphStyle.maximumLineHeight = 18.sfit

        // 设置段落样式属性
        attributedString.addAttribute(.paragraphStyle, value: paragraphStyle, range: NSRange(location: 0, length: attributedString.length))
        descriptionLabel.attributedText = attributedString
    }
    
    //MARK: - sys funcs
    override func layoutSubviews() {
        super.layoutSubviews()
        //增加圆角显示
        if isFirstOne {
            setupTopLeftRightCordaius()
        } else {
            contentView.layer.mask = nil
        }
        
        if isLastOne {
            setupBottomLeftRightCordaius()
        } else {
            contentView.layer.mask = nil
        }
    }
    
    //MARK: - 设置上圆角
    func setupTopLeftRightCordaius() {
        contentView.si.roundCorners([.topLeft, .topRight], radius: SpacingMacro.radius_s)
    }
    
    //MARK: - 设置下圆角
    func setupBottomLeftRightCordaius() {
        contentView.si.roundCorners([.bottomLeft, .bottomRight], radius: SpacingMacro.radius_s)
    }
    
}

//
//  CulturalDetailFooterView.swift
//  SISYPHE
//
//  Created by Link on 2021/9/3.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QNotification
import let SiSYPHEBase.QWidthScreen
import SiSYPHEUIKit
import UIKit

class CulturalDetailFooterView: UIView {
    
    class GradientView: UIView {
        override class var layerClass: AnyClass {
            return CAGradientLayer.self
        }
        
        override init(frame: CGRect) {
            super.init(frame: frame)
            
            let gradienLayer = layer as! CAGradientLayer
            gradienLayer.colors = [
                UIColor(red: 0.016, green: 0.4, blue: 0.149, alpha: 0.02).cgColor,
                UIColor(red: 0.016, green: 0.4, blue: 0.149, alpha: 0.05).cgColor,
            ]
            gradienLayer.locations = [0, 1]
            gradienLayer.startPoint = CGPoint(x: 0.25, y: 0.5)
            gradienLayer.endPoint = CGPoint(x: 0.75, y: 0.5)
        }
        
        required init?(coder: NSCoder) {
            fatalError("init(coder:) has not been implemented")
        }
    }
    
    lazy var informationView: GradientView = {
        let view = GradientView()
        view.cornerRadius = 4
        return view
    }()
    
    var dispayHeight: CGFloat {
        let existPreApplyInfo = self.activityDynModel?.userBehaviorInfo.existPreApplyInfo ?? false
        let isApplied = self.activityDynModel?.userBehaviorInfo.applied ?? false
        let applyStatus = self.activityDynModel?.activityDynInfo.applyStatus
        if isApplied == true ||
            applyStatus == .end ||
            applyStatus == .applyFull ||
            (!existPreApplyInfo && applyStatus == .start) {
            return frame.size.height - 40
        } else {
            return frame.size.height
        }
    }
    
    lazy var informationStateButton: UIButton = {
        let button = UIButton()
        button.titleLabel?.font = .xMedium(12)
        button.titleForNormal = "预填报名人信息，抢座快人一步~"
        button.titleColorForNormal = .color_text_icon_brand_primary
        return button
    }()
    
    /// 收藏View
    let commentView = UIView()
    
    /// 收藏数量
    lazy var commentCountLable: UILabel = {
        let lable = UILabel()
        lable.font = .xRegular(12)
        lable.textAlignment = .left
        lable.textColor = .black
        return lable
    }()
    
    /// 报名按钮  报名状态   查看报名二维码    报名已满   报名已经结束/暂未开发报名
    lazy var applyButton = SIBoxButton(type: .solid, size: .XL).then { button in
        button.setTitle("立即报名", .normal)
        button.setTitle("立即报名", .disabled)
    }
    
    /// 开始时间/结束时间标题
    lazy var dateTitleLabel = UILabel().then { label in
        label.font = .xRegular(12)
        label.textColor = .x7A7A7A
    }
    
    /// 开始时间/结束时间
    lazy var dateLabel = UILabel().then { label in
        label.font = .xRegular(12)
        label.textColor = .black
        label.textAlignment = .right
    }
    
    /// 报名开始时间倒计时标题
    lazy var dateStartLabel = UILabel().then { label in
        label.font = .xRegular(10)
        label.textColor = .color_text_icon_black_3
    }
    
    /// 报名倒计时View
    lazy var countdownView = ApplyCountDownView().then { _ in
    }
    
    enum ActivityNotificationSubscribeType {
        case subscribe
        case unsubscribe
    }
    
//    var existPreApplyInfo = false
//    
//    var subscribe = false
    
    /// 设置模型
    private var modal: CulturalActivityModal?
    
    private var activityDynModel: CulturalActivityDynModel?
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        layoutView()
        bind()
        layer.shadowColor = UIColor(red: 0, green: 0, blue: 0, alpha: 0.1).cgColor
        layer.shadowOpacity = 1
        layer.shadowRadius = 8
        layer.shadowOffset = CGSize(width: 2, height: 2)
        
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    private func layoutView() {
        backgroundColor = .white
        addSubview(informationView)
        addSubview(commentView)
        addSubview(commentCountLable)
        addSubview(dateTitleLabel)
        addSubview(countdownView)
        addSubview(applyButton)
        
        informationView.snp.makeConstraints {
            $0.top.equalTo(self).offset(SpacingMacro.spacing_xs)
            $0.left.equalTo(self).offset(SpacingMacro.spacing_m)
            $0.right.equalTo(self).offset(-SpacingMacro.spacing_m)
            $0.height.equalTo(32)
        }
        
        let infoHintLabel = UILabel().then { label in
            label.text = "预填信息"
            label.font = .xMedium(14)
            label.textColor = .black
        }
        informationView.addSubview(infoHintLabel)
        infoHintLabel.snp.makeConstraints {
            $0.left.equalTo(informationView).offset(SpacingMacro.spacing_xs)
            $0.centerY.equalTo(informationView)
        }
        
        informationView.addSubview(informationStateButton)
        
        let rightArrowImageView = UIImageView().then { imageView in
            imageView.image = .kitIcon(.arrow_right).withTintColor(.color_text_icon_black_4)
            imageView.contentMode = .scaleAspectFit
        }
        informationView.addSubview(rightArrowImageView)
        informationStateButton.snp.makeConstraints {
            $0.right.equalTo(rightArrowImageView.snp.left).offset(-SpacingMacro.spacing_xxs)
            $0.centerY.equalTo(informationView)
        }
        rightArrowImageView.snp.makeConstraints {
            $0.right.equalTo(informationView).offset(-SpacingMacro.spacing_xs)
            $0.centerY.equalTo(informationView)
            $0.width.height.equalTo(12)
        }
        
        commentView.snp.makeConstraints {
            $0.left.equalTo(self).offset(SpacingMacro.spacing_m)
            $0.top.equalTo(informationView.snp.bottom).offset(SpacingMacro.spacing_xs)
            $0.width.equalTo(24)
            $0.height.equalTo(48)
        }
        
        let iconImageView = UIImageView().then { imageView in
            imageView.image = .kitIcon(.comment)
            imageView.contentMode = .scaleAspectFit
        }
        
        commentView.addSubview(iconImageView)
        
        let commentLabel = UILabel().then { label in
            label.text = "评论"
            label.font = .xRegular(12)
            label.textColor = .color_text_icon_black_3
        }
        
        commentView.addSubview(commentLabel)
        
        iconImageView.snp.makeConstraints {
            $0.left.right.equalToSuperview()
            $0.width.height.equalTo(24)
            $0.top.equalToSuperview()
        }
        
        commentLabel.snp.makeConstraints {
            $0.bottom.equalToSuperview()
            $0.left.right.equalToSuperview()
        }
        
        commentCountLable.snp.makeConstraints {
            $0.width.equalTo(80)
            $0.top.equalTo(commentView.snp.top)
            $0.left.equalTo(commentView.snp.right)
        }
        
        addSubview(dateLabel)
        dateLabel.snp.makeConstraints { make in
            make.right.equalTo(applyButton.snp.left).offset(-SpacingMacro.spacing_m)
            make.bottom.equalTo(countdownView.snp.top).offset(-SpacingMacro.spacing_xs)
        }
        
        addSubview(dateStartLabel)
        dateStartLabel.snp.makeConstraints { make in
            make.right.equalTo(applyButton.snp.left).offset(-SpacingMacro.spacing_m)
            make.bottom.equalTo(countdownView.snp.top).offset(-SpacingMacro.spacing_xs)
        }
        
        dateTitleLabel.snp.makeConstraints { make in
            make.right.equalTo(applyButton.snp.left).offset(-SpacingMacro.spacing_m)
            make.bottom.equalTo(countdownView.snp.top).offset(-SpacingMacro.spacing_xs)
        }
        
        countdownView.snp.makeConstraints { make in
            make.left.equalTo(commentView.snp.right).offset(SpacingMacro.spacing_m)
            make.top.equalTo(informationView.snp.bottom).offset(34)
            make.height.equalTo(18)
            make.width.equalTo(126)
        }
        
        applyButton.snp.remakeConstraints {
            $0.right.equalTo(self).offset(-SpacingMacro.spacing_m)
            $0.top.equalTo(informationView.snp.bottom).offset(SpacingMacro.spacing_xs)
            $0.left.equalTo(countdownView.snp.right).offset(SpacingMacro.spacing_m)
            $0.height.equalTo(48)
        }
        
        //        let tempModal = CulturalActivityModal()
        //        tempModal.collectCount = 10
        //        tempModal.applyStatus = .start
        //        tempModal.applyStartTime = "2021-09-08 01:40:00"
        //        tempModal.applyEndTime = "2021-09-11 01:40:00"
        //
        //        modal = tempModal
    }
    
    private func bind() {
        
        // 倒计时介绍 开始报名 回调
        countdownView.startApplyBlock = { [weak self] in
            guard let self = self else {
                return
            }
            self.activityDynModel?.activityDynInfo.applyStatus = .start
            self.modal?.applyStatus = .start
            self.resetUI()
            self.updateStartAndApplyFullStateUI()
            //                    QNotification.post(name: QNotificationKey.activityRefresh.name, object: nil)
        }
        
        countdownView.fiveMinitesBeforStartingApplyBlock = { [weak self] in
            guard let self = self else {
                return
            }
            self.applyButton.setTitle("即将开始报名", .disabled)
            self.applyButton.isEnabled = false
        }
    }
    
    private func resetUI() {
        dateTitleLabel.isHidden = true
        dateLabel.isHidden = true
        dateStartLabel.isHidden = true
        countdownView.isHidden = true
    }
    
    private func updateStartAndApplyFullStateUI() {
        dateTitleLabel.isHidden = false
        dateLabel.isHidden = false
        
        applyButton.setTitle("立即报名", .normal)
        applyButton.isEnabled = true
        dateTitleLabel.text = "截止时间"
        
        dateTitleLabel.snp.remakeConstraints { make in
            make.right.equalTo(applyButton.snp.left).offset(-SpacingMacro.spacing_m)
            make.top.equalTo(applyButton.snp.top).offset(6)
        }
        
        let endDate = modal?.applyEndTime.dateTimeIOS15_4
        dateLabel.text = endDate?.si.stringIOS15_4(withFormat: "YYYY.MM.dd HH:mm")
        dateLabel.font = .xMedium(12)
        dateLabel.textColor = .color_text_icon_black_1
        dateLabel.snp.remakeConstraints { make in
            make.left.equalTo(commentView.snp.right).offset(SpacingMacro.spacing_m)
            make.right.equalTo(applyButton.snp.left).offset(-SpacingMacro.spacing_m)
            make.top.equalTo(dateTitleLabel.snp.bottom).offset(SpacingMacro.spacing_xxs)
        }
        // 报名已满
        if self.activityDynModel?.activityDynInfo.applyStatus == .applyFull {
            addMaskView()
            applyButton.setTitle("报名人数已满", .disabled)
            applyButton.isEnabled = false
            
            applyButton.snp.remakeConstraints {
                $0.right.equalTo(self).offset(-SpacingMacro.spacing_m)
                $0.top.equalTo(informationView.snp.bottom).offset(SpacingMacro.spacing_xs)
                $0.left.equalTo(countdownView.snp.right).offset(SpacingMacro.spacing_m)
                $0.height.equalTo(48)
            }
        } else if self.activityDynModel?.activityDynInfo.applyStatus == .start {
            applyButton.snp.remakeConstraints {
                $0.right.equalTo(self).offset(-SpacingMacro.spacing_m)
                $0.top.equalTo(informationView.snp.bottom).offset(SpacingMacro.spacing_xs)
                $0.left.equalTo(countdownView.snp.right).offset(SpacingMacro.spacing_m)
                $0.height.equalTo(48)
            }
        }
    }
    
    /// 隐藏顶部预填提示
    private func addMaskView() {
        let maskView = UIView()
        maskView.backgroundColor = .white
        mask = maskView
        maskView.frame = .init(
            x: 0, y: 40, width: frame.size.width, height: frame.size.height - 40)
    }
  
    func updateData(_ model: CulturalActivityModal?, _ activityDynModel: CulturalActivityDynModel?) {
        // model是否变更
        let changeModel = model != self.modal
        self.modal = model
        self.activityDynModel = activityDynModel
        guard let model = model , let activityDynModel = activityDynModel else {
            return
        }
        resetUI()

        mask = nil
        
        if activityDynModel.userBehaviorInfo.existPreApplyInfo {
            informationStateButton.titleForNormal = "已填写"
            informationStateButton.titleColorForNormal = .black
            informationStateButton.setImage(
                .kitIcon(.check_cricle_filled).withTintColor(.color_text_icon_brand_primary).kf.resize(to: .init(width: 16, height: 16)), for: .normal)
        } else {
            informationStateButton.titleForNormal = "预填报名人信息，抢座快人一步~"
            informationStateButton.titleColorForNormal = .color_text_icon_brand_primary
            informationStateButton.setImage(nil, for: .normal)
            if activityDynModel.activityDynInfo.applyStatus == .start {
                addMaskView()
            }
        }
        
        applyButton.snp.remakeConstraints {
            $0.right.equalTo(self).offset(-SpacingMacro.spacing_m)
            $0.top.equalTo(informationView.snp.bottom).offset(SpacingMacro.spacing_xs)
            $0.left.equalTo(countdownView.snp.right).offset(SpacingMacro.spacing_m)
            $0.height.equalTo(48)
        }
        
        switch activityDynModel.activityDynInfo.applyStatus { // 按钮状态
        case .notStart:
            if activityDynModel.userBehaviorInfo.subscribe {
                applyButton.setTitle("已设置提醒", .disabled)
                applyButton.isEnabled = false
            } else {
                applyButton.setTitle("订阅提醒", .normal)
                applyButton.isEnabled = true
            }
            
            let nowDate = model.currentSystemTime.dateTimeIOS15_4 // 当前时间
            let startDate = model.applyStartTime.dateTimeIOS15_4
            
            guard let startDate = startDate, let nowDate = nowDate else {
                return
            }
            dateStartLabel.isHidden = false
            countdownView.isHidden = false
            
            dateStartLabel.text = startDate.si.stringIOS15_4(withFormat: "YYYY.MM.dd HH:mm 开始报名")
            var offsetTimeInterval = startDate.timeIntervalSince1970 - nowDate.timeIntervalSince1970 // 多少时间开始
            if offsetTimeInterval <= 0 {
                offsetTimeInterval = 0
            }
            
            if offsetTimeInterval < 5 * 60 {
                applyButton.setTitle("即将开始报名", .disabled)
                applyButton.isEnabled = false
            }
            if changeModel {
                countdownView.countDownTime = Int64(offsetTimeInterval)
            }
        case .start, .applyFull:
            updateStartAndApplyFullStateUI()
        case .end:
            addMaskView()
            applyButton.setTitle("活动报名已结束", .disabled)
            applyButton.isEnabled = false
            
            applyButton.snp.remakeConstraints {
                $0.right.equalTo(self).offset(-SpacingMacro.spacing_m)
                $0.top.equalTo(informationView.snp.bottom).offset(SpacingMacro.spacing_xs)
                $0.left.equalTo(commentView.snp.right).offset(SpacingMacro.spacing_m)
                $0.height.equalTo(48)
            }
        }
        
        if model.activityStatus == .end {
            applyButton.setTitle("活动已结束", .disabled)
            applyButton.isEnabled = false
        }
        appliedUpdate(activityDynModel.userBehaviorInfo.applied)
    }
    
    /// 报名更新
    private func appliedUpdate(_ isApplied: Bool) {
        if isApplied == true {
            dateTitleLabel.isHidden = true
            dateLabel.isHidden = true
            if modal?.activityStatus == .end {
                applyButton.setTitle("活动已结束", .disabled)
                applyButton.isEnabled = false
            } else {
                applyButton.setTitle("报名成功，查看我的报名信息", .normal)
                applyButton.isEnabled = true
            }
            applyButton.snp.remakeConstraints {
                $0.right.equalTo(self).offset(-SpacingMacro.spacing_m)
                $0.top.equalTo(informationView.snp.bottom).offset(SpacingMacro.spacing_xs)
                $0.left.equalTo(commentView.snp.right).offset(SpacingMacro.spacing_m)
                $0.height.equalTo(48)
            }
            addMaskView()
        }
    }
    
    func setCommentCount(total: String) {
        commentCountLable.isHidden = total == "0" ? true : false
        commentCountLable.text = total
    }
}

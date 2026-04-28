//
//  IntegralMallHeaderCell.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/9/28.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import var SiSYPHEBase.NavBarHeight
import typealias SiSYPHEBase.Function
import let SiSYPHEBase.QWidthScreen
import SnapKit
import SwifterSwift
import Then
import UIKit
import SiSYPHEUrlRoutes

class IntegralMallHeaderCell: UICollectionViewCell {
    
    static let size = CGSize(width: QWidthScreen, height: 168 + NavBarHeight)
    
    /// 积分详情
    var integralDetailClosure: Function?
    /// 兑换记录
    var changeRecordClosure: Function?
    
    let background = UIImageView().then { background in
        background.image = R.image.integral_detail_top_bg()
        background.contentMode = .scaleAspectFill
    }
    
    lazy var expireBar = UIView().then { view in
        view.backgroundColor = .xWhite(0.2)
        let icon = UIImageView(image: R.image.ic_order_integral()?.si.imageWithTintColor(color: .white))
        view.addSubviews([icon, self.expireLabel, self.closeButton])
        icon.snp.makeConstraints { make in
            make.width.height.equalTo(12)
            make.leading.equalToSuperview().offset(12)
            make.centerY.equalToSuperview()
        }
        self.expireLabel.snp.makeConstraints { make in
            make.left.equalTo(icon.snp.right).offset(4)
            make.centerY.equalTo(icon)
        }
        self.closeButton.snp.makeConstraints { make in
            make.width.height.equalTo(14)
            make.trailing.equalToSuperview().offset(-12)
            make.centerY.equalToSuperview()
        }
        view.isHidden = true
    }
    
    let expireLabel = UILabel().then { label in
        label.font = .xRegular(12)
        label.textColor = .white
        label.text = "100积分8月30日将过期，请注意使用哦～"
    }
    
    private lazy var closeButton = UIButton().then { button in
        button.setImage(R.image.integralExpireClose(), for: .normal)
        button.addTarget(self, action: #selector(closeExpireBar), for: .touchUpInside)
    }
    
    let integralLabel = UILabel().then { label in
        label.font = .sBold(24)
        label.textColor = .white
        label.text = "0.00"
    }
    
    lazy var borderView = UIView().then { view in
        view.isHidden = true
        let leftImageView = UIImageView(image: R.image.integralBorderLeft())
        let rightImageView = UIImageView(image: R.image.integralBorderRight())
        view.addSubviews([leftImageView, rightImageView])
        leftImageView.snp.makeConstraints { make in
            make.leading.top.bottom.equalToSuperview()
        }
        rightImageView.snp.makeConstraints { make in
            make.top.trailing.bottom.equalToSuperview()
            make.left.equalTo(leftImageView.snp.right)
            make.width.equalTo(leftImageView)
        }
        view.addSubview(self.waitingLabel)
        self.waitingLabel.snp.makeConstraints { make in
            make.leading.equalToSuperview().offset(8)
            make.trailing.equalToSuperview().offset(-8)
            make.top.equalToSuperview().offset(4.5)
        }
    }
    
    let waitingLabel = UILabel().then { label in
        label.font = .xRegular(10)
        label.textColor = UIColor(hex: 0xFFCB83)
        label.text = "含待生效100积分"
    }
    
    lazy var giftButton = self.createButton(with: "签到福利").then { button in
        button.addTarget(self, action: #selector(giftDetailClick), for: .touchUpInside)
    }
    
    lazy var detailButton = self.createButton(with: "积分明细").then { button in
        button.addTarget(self, action: #selector(integralDetailClick), for: .touchUpInside)
    }
    
    private lazy var detailActionButton = UIButton().then { button in
        button.addTarget(self, action: #selector(integralDetailClick), for: .touchUpInside)
    }
    
    lazy var recordButton = self.createButton(with: "兑换记录").then { button in
        button.addTarget(self, action: #selector(changeRecordClick), for: .touchUpInside)
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.clipsToBounds = false
        self.contentView.addSubviews([
            self.background, self.integralLabel,
            self.borderView, self.detailButton, self.recordButton,
            self.giftButton
        ])
        self.background.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        self.contentView.addSubview(self.expireBar)
        self.expireBar.snp.makeConstraints { make in
            make.leading.trailing.equalToSuperview()
            make.top.equalToSuperview().offset(NavBarHeight)
            make.height.equalTo(24)
        }
        self.integralLabel.snp.makeConstraints { make in
            make.top.equalToSuperview().offset(NavBarHeight+35)
            make.centerX.equalToSuperview()
        }
        let integralIcon = UIImageView(image: R.image.iconIntegral())
        self.contentView.addSubview(integralIcon)
        integralIcon.snp.makeConstraints { make in
            make.width.height.equalTo(16)
            make.centerY.equalTo(self.integralLabel).offset(4)
            make.right.equalTo(self.integralLabel.snp.left).offset(-8)
        }
        let nameLabel = UILabel()
        nameLabel.font = .xRegular(8)
        nameLabel.textColor = .white
        nameLabel.text = "积分"
        self.contentView.addSubview(nameLabel)
        nameLabel.snp.makeConstraints { make in
            make.firstBaseline.equalTo(self.integralLabel.snp.lastBaseline).offset(-0.5)
            make.left.equalTo(self.integralLabel.snp.right).offset(4)
        }
        
        self.contentView.addSubview(detailActionButton)
        detailActionButton.snp.makeConstraints { make in
            make.left.equalTo(integralIcon)
            make.top.bottom.equalTo(integralLabel)
            make.right.equalTo(nameLabel)
        }
        
        self.borderView.snp.makeConstraints { make in
            make.centerX.equalTo(self.integralLabel)
            make.top.equalTo(self.integralLabel.snp.bottom)
            make.height.equalTo(19)
        }
        
        giftButton.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 72, height: 24))
            make.right.equalTo(detailButton.snp.left).offset(-20)
            make.bottom.equalToSuperview().offset(-24)
        }
        
        giftButton.isHidden = !Date.shouldExecuteNewLogic()
        
        self.detailButton.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 72, height: 24))
            if Date.shouldExecuteNewLogic() {
                make.centerX.equalToSuperview()
            } else {
                make.centerX.equalToSuperview().offset(-46)
            }
            make.bottom.equalToSuperview().offset(-24)
        }
        
        self.recordButton.snp.makeConstraints { make in
            make.size.centerY.equalTo(self.detailButton)
            make.left.equalTo(self.detailButton.snp.right).offset(20)
        }
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    private func createButton(with title: String) -> UIButton {
        let button = UIButton()
        button.si.backgroundColor(.xWhite(0.1), for: .normal)
        button.cornerRadius = 12
        button.titleLabel?.font = .xRegular(12)
        button.setTitle(title, for: .normal)
        button.setTitleColor(.white, for: .normal)
        return button
    }
    
    /// 关闭积分过期提醒
    @objc func closeExpireBar() {
        UIView.animate(withDuration: 0.15) {
            self.expireBar.alpha = 0
        } completion: { flag in
            self.expireBar.removeFromSuperview()
            IntegralStatisticsModel.latestCloseTime = Date().timeIntervalSince1970
        }
    }
    
    /// 签到福利
    @objc func giftDetailClick() {
        routeToURL(SiSYPHEURLPathMap.routeReadRalendarAchievement.rawValue)
    }
    
    /// 积分明细点击
    @objc func integralDetailClick() {
        self.integralDetailClosure?()
        Tracker.track(event: SysAnalyticsCulturalActivitiesEventName.xxfrewardpoints_mall_details.rawValue)
    }
    
    /// 兑换记录点击
    @objc func changeRecordClick() {
        self.changeRecordClosure?()
        Tracker.track(event: SysAnalyticsCulturalActivitiesEventName.xxfrewardpoints_mall_exchange_record.rawValue)
    }
    
    func config(_ model: IntegralStatisticsModel) {
        self.integralLabel.text = String(format: "%.02f", model.totalAmount.double() ?? 0)
        self.waitingLabel.text = String(format: "含待生效%.02f积分", model.waitAmount.double() ?? 0)
        self.borderView.isHidden = (model.waitAmount.double() ?? 0) == 0
        if (model.willDueAmount.double() ?? 0) > 0 {
            if IntegralStatisticsModel.closedInToday {
                self.expireBar.isHidden = true
            } else {
                self.expireBar.isHidden = false
                let date = model.willDueDate.date(withFormat: "yyyy-MM-dd") ?? Date()
                let dateComponents = Calendar.current.dateComponents(
                    [.year, .month, .day], from: date)
                let month = dateComponents.month ?? 12
                let numberOfDaysInMonth = dateComponents.numberOfDaysInMonth
                self.expireLabel.text = String(
                    format: "%.02f积分%d月%d日将过期，请注意使用哦～",
                    model.willDueAmount.double() ?? 0, month, numberOfDaysInMonth)

                Tracker.track(event: SysAnalyticsExposureName.xxfrewardpoints_mall_explod_expire.rawValue)
            }
        } else {
            self.expireBar.isHidden = true
        }

        if !self.borderView.isHidden {
            Tracker.track(event: SysAnalyticsExposureName.xxfrewardpoints_mall_explod_wait.rawValue)
        }
    }
}

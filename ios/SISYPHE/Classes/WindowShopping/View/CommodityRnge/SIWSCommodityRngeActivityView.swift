//
//  SIWSCommodityRngeActivityView.swift
//  SISYPHE
//
//  Created by yh on 2025/4/18.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.Disposable
import class RxSwift.Observable
import class RxSwift.MainScheduler
import SiSYPHEUIKit
import UIKit

class SIWSCommodityRngeActivityView: UIView {
    
    /// 活动信息 主要是数据 code 起止时间 活动说明
    var discountsModel: SIWSGoodsInfoDiscountsModel? {
        didSet {
            guard let discountsModel = discountsModel else { return }
            titleLabel.text = discountsModel.activityName
            timeLabel.text = "\(discountsModel.startDate)~\(discountsModel.endDate)"
//            discountsModel.processingTimeShow()
//            updateTime()
//            if discountsModel.timeInterval > 0 {
//                startCountdown()
//            }
        }
    }
    
    private lazy var bgImageView: UIImageView = {
        let view = UIImageView()
        view.image = UIImage.init(named: "ws_activity_bg")
        view.contentMode = .scaleAspectFill
        return view
    }()
    
    private lazy var titleLabel: SILabel = {
        let label = SILabel()
        label.font = .font_title_04_500()
        label.textColor = .color_text_icon_black_2
        label.numberOfLines = 0
        return label
    }()
    
    private lazy var timeLabel: UILabel = {
        let label = UILabel()
        label.font = .font_label_03_400()
        label.textColor = .color_text_icon_black_4
        label.setContentHuggingPriority(.defaultLow, for: .horizontal)
        return label
    }()
    
    private lazy var chevronRightImageView: UIImageView = {
        let view = UIImageView()
        view.image = UIImage.kitIcon(.chevron_right).si.imageWithTintColor(color: .color_text_icon_black_4)
        view.setContentHuggingPriority(.required, for: .horizontal)
        return view
    }()
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        cornerRadius = 4.sfit
        layer.borderColor = UIColor.color_background_brand_tertiary_2.cgColor
        layer.borderWidth = 1
        backgroundColor = .white
        addSubview(bgImageView)
        bgImageView.snp.makeConstraints { make in
            make.top.equalTo(SpacingMacro.spacing_xs)
            make.left.right.bottom.equalToSuperview()
        }
        addSubview(titleLabel)
        titleLabel.snp.makeConstraints { make in
            make.top.equalTo(SpacingMacro.spacing_xs)
            make.left.equalTo(SpacingMacro.spacing_s)
            make.right.equalTo(-SpacingMacro.spacing_s)
        }
        addSubview(timeLabel)
        timeLabel.snp.makeConstraints { make in
            make.height.equalTo(UIFont.font_label_03_400().slineHeight)
            make.top.equalTo(titleLabel.snp.bottom).offset(SpacingMacro.spacing_xxs)
            make.left.equalTo(SpacingMacro.spacing_s)
            make.bottom.equalToSuperview().offset(-SpacingMacro.spacing_xs)
        }
        
        addSubview(chevronRightImageView)
        chevronRightImageView.snp.makeConstraints { make in
            make.centerY.equalTo(timeLabel.snp.centerY)
            make.left.equalTo(timeLabel.snp.right).offset(SpacingMacro.spacing_xxs)
            make.right.lessThanOrEqualToSuperview().offset(-SpacingMacro.spacing_s)
            make.size.equalTo(CGSize(width: 12, height: 12).sfit)
        }
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
//    // 启动倒计时
//    private func startCountdown() {
//        guard let model = discountsModel else { return }
//        Observable<Int>.timer(.seconds(0), period: .seconds(1), scheduler: MainScheduler.instance)
//            .map { _ in
//                model.countdown()
//                return Int(model.timeInterval)
//            }
//            .take(while: { $0 >= 0 }) // 直到倒计时结束（>= 0）
//            .subscribe(onNext: { remainingTime in
//                self.updateCountdownLabel(remainingTime)
//            }, onCompleted: {
//                self.endCountdown() // 倒计时结束
//            })
//            .disposed(by: rx.disposeBag)
//    }
//    
//    // 更新倒计时标签
//    private func updateCountdownLabel(_ remainingTime: Int) {
//        updateTime()
//    }
//    
//    // 倒计时结束
//    private func endCountdown() {
//        updateTime()
//    }
//    
//    private func updateTime() {
//        guard let discountsModel = discountsModel else { return }
//        timeLabel.textColor = discountsModel.displayCountdown ? .color_text_icon_error :  .color_text_icon_black_4
//        if discountsModel.displayCountdown {
//            if discountsModel.activityType == .COUPON {
//                timeLabel.text = "\(discountsModel.showTime)过期"
//            } else {
//                timeLabel.text = "\(discountsModel.showTime)结束"
//            }
//        } else {
//            timeLabel.text = "\(discountsModel.startDate)~\(discountsModel.endDate)"
//        }
//    }
}

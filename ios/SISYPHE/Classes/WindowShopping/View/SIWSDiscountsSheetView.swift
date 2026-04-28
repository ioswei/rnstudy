//
//  SIWSDiscountsSheetView.swift
//  SISYPHE
//
//  Created by yh on 2025/4/21.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import SiSYPHEUIKit
import protocol RxSwift.Disposable
import class RxSwift.Observable
import let SiSYPHEBase.QWidthScreen
import SiSYPHEUrlRoutes
import class RxSwift.MainScheduler

class SIWSDiscountsSheetView: SIActionSheetView {
    
    /// 活动类型 COUPON： 券活动，CONDITION：条件活动,可用值:CONDITION,COUPON    string
    var activityType: ActivityType = .UNKOWN {
        didSet {
            updateLayout()
        }
    }
    
    var stationCode: String = ""
    
    var model: SIWSGoodsInfoDiscountsModel? {
        didSet {
            guard let model = model else { return }
            couponView.isHidden = activityType != .COUPON
            barImageView.isHidden = activityType != .COUPON
            useButton.isHidden = activityType != .COUPON
            codeLabel.isHidden = activityType != .COUPON
            activityView.isHidden = activityType == .COUPON
            
            model.processingTimeShow()
            couponView.model = model
            activityView.model = model
            if model.timeInterval > 0 {
                startCountdown()
            }
            updateTime()
            timeLabel.titleLabel.text = "使用时间：\(model.startDate)~\(model.endDate)"
            desLabel.titleLabel.text = "\(model.visibleDescription)"
            DispatchQueue.global().async {
                let userBarImage = UIImage.generateBarCode(messgae: model.couponInfoCode, width: QWidthScreen - SpacingMacro.spacing_s * 2, height: 80.sfit)
                DispatchQueue.main.async {
                    self.barImageView.image = userBarImage
                }
            }
            codeLabel.text = model.couponInfoCode
        }
    }
    
    private lazy var barImageView = UIImageView().then { imageView in
        imageView.backgroundColor = .white
    }
    
    private lazy var couponView = SIWSCouponBaseView().then { view in
        view.showUseButton = false
        view.chevronRightImageView.isHidden = true
    }
    
    private lazy var activityView: SIWSActivityBaseView = {
        let view = SIWSActivityBaseView()
        view.tagLabel.numberOfLines = 0
        view.contentWidth = QWidthScreen - SpacingMacro.spacing_m * 2 - SpacingMacro.spacing_s * 2
        view.showRangeButton = false
        view.chevronRightImageView.isHidden = true
        return view
    }()
    
    private lazy var codeLabel: UILabel = {
        let label = UILabel()
        label.text = "D35K39FD82NDJ28MSD82JSI2MS9928782Q"
        label.textColor = UIColor.color_text_icon_black_1
        label.font = .font_label_01_400()
        label.textAlignment = .center
        return label
    }()
    
    private lazy var desTitleLabel: UILabel = {
        let label = UILabel()
        label.text = "使用须知"
        label.textColor = UIColor.color_text_icon_black_3
        label.font = .font_label_03_400()
        return label
    }()
    
    private lazy var desLabel: SIWSDiscountsSheetItemView = {
        let label = SIWSDiscountsSheetItemView()
        return label
    }()
    
    private lazy var timeLabel: SIWSDiscountsSheetItemView = {
        let label = SIWSDiscountsSheetItemView()
        return label
    }()
    
    private lazy var useButton: UIButton = {
        let button = UIButton()
        button.backgroundColor = .color_background_brand_tertiary_6
        button.titleLabel?.font = .font_label_01_500()
        button.setTitleColor(.white, for: .normal)
        button.setTitle("去使用", for: .normal)
        button.addTarget(self, action: #selector(useAction), for: .touchUpInside)
        button.cornerRadius = .radius_s
        return button
    }()
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        isHandleBar = true
    }
    
    
    @MainActor required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    override func viewLayout() {
        super.viewLayout()
        handView.backgroundColor = .clear
        mainView.backgroundColor = UIColor.white
        contentView.backgroundColor = UIColor.white
        
        contentView.addSubview(useButton)
        useButton.snp.makeConstraints { make in
            make.left.equalTo(SpacingMacro.spacing_s)
            make.right.equalTo(-SpacingMacro.spacing_s)
            make.height.equalTo(40.sfit)
            make.bottom.equalTo(-SpacingMacro.spacing_xxl)
        }
        
        contentView.addSubviews([couponView,
                                 activityView,
                                 barImageView,
                                 codeLabel,
                                 desTitleLabel,
                                 timeLabel,
                                 desLabel])
        
        couponView.snp.makeConstraints { make in
            make.top.equalToSuperview()
            make.left.equalTo(SpacingMacro.spacing_s)
            make.right.equalTo(-SpacingMacro.spacing_s)
        }
        
        activityView.snp.makeConstraints { make in
            make.top.equalToSuperview()
            make.left.equalTo(SpacingMacro.spacing_s)
            make.right.equalTo(-SpacingMacro.spacing_s)
            make.width.equalTo(self.snp.width).offset(-SpacingMacro.spacing_s * 2.0 - 0.1)
        }
        
        barImageView.snp.makeConstraints { make in
            make.top.equalTo(couponView.snp.bottom).offset(SpacingMacro.spacing_m)
            make.left.equalTo(SpacingMacro.spacing_s)
            make.right.equalTo(-SpacingMacro.spacing_s)
            make.height.equalTo(80.sfit)
        }
        
        codeLabel.snp.makeConstraints { make in
            make.top.equalTo(barImageView.snp.bottom).offset(SpacingMacro.spacing_xxs)
            make.left.equalTo(SpacingMacro.spacing_s)
            make.right.equalTo(-SpacingMacro.spacing_s)
            make.height.equalTo(UIFont.font_label_01_400().slineHeight)
        }
        
        desTitleLabel.snp.makeConstraints { make in
            make.top.equalTo(codeLabel.snp.bottom).offset(SpacingMacro.spacing_m)
            make.left.equalTo(SpacingMacro.spacing_s)
            make.height.equalTo(UIFont.font_label_03_400().slineHeight)
        }
        
        timeLabel.snp.makeConstraints { make in
            make.top.equalTo(desTitleLabel.snp.bottom).offset(SpacingMacro.spacing_xs)
            make.left.equalTo(SpacingMacro.spacing_s)
            make.right.equalTo(-SpacingMacro.spacing_s)
        }
        
        desLabel.snp.makeConstraints { make in
            make.top.equalTo(timeLabel.snp.bottom)
            make.left.equalTo(SpacingMacro.spacing_s)
            make.right.equalTo(-SpacingMacro.spacing_s)
            make.bottom.equalTo(-SpacingMacro.spacing_xxl)
        }
        
      
        
        //        mainView.emptyTapBlock = { [weak self] in
        //            guard let self = self else { return }
        //            self.refreshData()
        //        }
    }
    
    override func dismissCompletion() {
        self.removeFromSuperview()
    }
    
    // MARK: bind
    
    override func bind() {
        super.bind()
        //        viewModel.userInfoRelay.asDriver().skip(1).drive(onNext: { [weak self] model in
        //            guard let self = self, let model = model else { return }
        //            self.mainView.si.removeEmptyView()
        //            self.mainView.si.dismissHud()
        //        }).disposed(by: self.rx.disposeBag)
        //
        //        viewModel.resultObject.subscribe(onNext: { [weak self] action in
        //            guard let `self` = self else { return }
        //            self.mainView.si.dismissHud()
        //            switch action {
        //            case .failed:
        //                self.mainView.si.reloadEmptyView(.faild)
        //            case .toast(let message):
        //                self.mainView.si.reloadEmptyView(.faild)
        //                SIToast.makeToast(message, .failure)
        //            default:
        //                break
        //            }
        //        }).disposed(by: rx.disposeBag)
        //        refreshData()
    }
    
    // MARK: Method
    //
    //    private func refreshData() {
    //        self.mainView.si.addHud()
    //        self.viewModel.fetchUserInfo()
    //    }
    
    private func updateLayout() {
        if activityType == .COUPON {
            desTitleLabel.snp.remakeConstraints { make in
                make.top.equalTo(codeLabel.snp.bottom).offset(SpacingMacro.spacing_m)
                make.left.equalTo(SpacingMacro.spacing_s)
                make.height.equalTo(UIFont.font_label_03_400().slineHeight)
            }
        } else {
            desTitleLabel.snp.remakeConstraints { make in
                make.top.equalTo(activityView.snp.bottom).offset(SpacingMacro.spacing_m)
                make.left.equalTo(SpacingMacro.spacing_s)
                make.height.equalTo(UIFont.font_label_03_400().slineHeight)
            }
//            desLabel.snp.remakeConstraints { make in
//                make.top.equalTo(activityView.snp.bottom).offset(SpacingMacro.spacing_m)
//                make.left.equalTo(SpacingMacro.spacing_s)
//                make.right.equalTo(-SpacingMacro.spacing_s)
//                make.bottom.equalTo(-SpacingMacro.spacing_xxl)
//            }
        }
    }
    
    /// 去使用
    @objc private func useAction() {
        self.dismiss()
        guard let model = model else { return }
        let vc = SIWSCommodityRngeVC()
        vc.stationCode = stationCode
        vc.discountsModel = model
        QLink.link(vc)
    }
    
    // 启动倒计时
    private func startCountdown() {
        guard let model = model else { return }
        Observable<Int>.timer(.seconds(0), period: .seconds(1), scheduler: MainScheduler.instance)
            .map { _ in
                model.countdown()
                return Int(model.timeInterval)
            }
            .take(while: { $0 >= 0 }) // 直到倒计时结束（>= 0）
            .subscribe(onNext: { remainingTime in
                self.updateCountdownLabel(remainingTime)
            }, onCompleted: {
                self.endCountdown() // 倒计时结束
            })
            .disposed(by: rx.disposeBag)
    }
    
    // 更新倒计时标签
    private func updateCountdownLabel(_ remainingTime: Int) {
        updateTime()
    }
    
    // 倒计时结束
    private func endCountdown() {
        updateTime()
    }
    
    private func updateTime() {
        guard let model = model else { return }
        activityView.timeLabel.textColor = model.displayCountdown ? .color_text_icon_error :  .color_text_icon_black_4
        couponView.timeLabel.textColor = model.displayCountdown ? .color_text_icon_error :  .color_text_icon_black_4
        if model.displayCountdown {
            if activityType == .COUPON {
                couponView.timeLabel.text = "\(model.showTime)过期"
            } else {
                activityView.timeLabel.text = "\(model.showTime)结束"
            }
        } else {
            if activityType == .COUPON {
                couponView.timeLabel.text = "\(model.endDate)过期"
            } else {
                activityView.timeLabel.text = "\(model.endDate)结束"
            }
        }
    }
}

class SIWSDiscountsSheetItemView: UIView {
    
    fileprivate lazy var titleLabel: UILabel = {
        let label = SILabel()
        label.font = .font_body_03_400()
        label.numberOfLines = 0
        label.textColor = .color_text_icon_black_2
        label.text = "名称名称名称名称名称名称名称名称名称名称名称名称名称名称名称名称名称名称名称名称名称名称名称名称名称名称名称名称名称名称"
        label.setContentCompressionResistancePriority(.defaultLow, for: .horizontal)
        return label
    }()
    
    fileprivate lazy var ponitView: UIView = {
        let view = UIView()
        view.setContentHuggingPriority(.required, for: .horizontal)
        view.backgroundColor = .color_text_icon_black_2
        return view
    }()
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        backgroundColor = .clear
        addSubviews([ponitView,
                     titleLabel])
        
        titleLabel.snp.makeConstraints { make in
            make.height.greaterThanOrEqualTo(UIFont.font_body_03_400().slineHeight)
            make.top.bottom.equalToSuperview()
            make.left.equalTo(4.sfit + 4)
            make.right.equalToSuperview()
        }
        
        ponitView.snp.makeConstraints { make in
            make.left.equalToSuperview()
            make.top.equalTo((UIFont.font_body_03_400().slineHeight - 4.sfit) / 2.0)
            make.size.equalTo(CGSize(width: 4, height: 4).sfit)
        }
        ponitView.cornerRadius = 4.sfit / 2.0
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}


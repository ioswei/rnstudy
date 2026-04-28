//
//  SIGoodsDetailBottomToolView.swift
//  SISYPHE
//
//  Created by blank on 2024/10/16.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//
import class RxSwift.MainScheduler
import typealias RxSwift.RxTimeInterval
import typealias SiSYPHEBase.Function
import SiSYPHEUIKit
import UIKit

public protocol SIGoodsDetailBottomToolViewDelegate: AnyObject {
    func jumpToShoppingCart()
    func jumpToCustomerService()
    func collectProducts()
    func buttonAction(buttonType: SIGoodsDetailActionType)
}

class SIGoodsDetailBottomToolView: UIView {
    weak var delegate: SIGoodsDetailBottomToolViewDelegate?
    
    var model: SIGoodsDetailBottomModel = SIGoodsDetailBottomModel() {
        didSet {
            updateCollectState(model.collected)
            timeView.model = model
            updateActionView(model.buttonList)
            updateActionLayout(model)
        }
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        backgroundColor = .white
        addSubviews([collectView, imView, cartView, actionView, timeView, lineView])
        
        timeView.snp.makeConstraints { make in
            make.top.left.right.equalToSuperview()
        }
        
        collectView.snp.makeConstraints { make in
            make.left.equalTo(SpacingMacro.spacing_m)
            make.centerY.equalTo(actionView)
            make.width.equalTo(24.sfit)
        }
        
        imView.snp.makeConstraints { make in
            make.left.equalTo(collectView.snp.right).offset(SpacingMacro.spacing_m)
            make.top.equalTo(collectView)
            make.width.equalTo(24.sfit)
        }
        
        cartView.snp.makeConstraints { make in
            make.left.equalTo(imView.snp.right).offset(SpacingMacro.spacing_m)
            make.top.equalTo(collectView)
            make.width.equalTo(36.sfit)
        }
        
        actionView.snp.makeConstraints { make in
            make.top.equalTo(timeView.snp.bottom).offset(SpacingMacro.spacing_xs)
            make.left.equalTo(cartView.snp.right).offset(SpacingMacro.spacing_m)
            make.right.equalToSuperview().offset(-SpacingMacro.spacing_m)
            make.height.equalTo(40.sfit)
            make.bottom.equalTo(-SpacingMacro.spacing_xs)
        }
        
        lineView.snp.makeConstraints { make in
            make.left.right.top.equalToSuperview()
            make.height.equalTo(0.5)
        }
        
        updateCount(CartCountRefreshManager.instance.cartCountVariable.value)
        CartCountRefreshManager.instance.cartCountVariable.subscribe(onNext: { [weak self] count in
            guard let self = self else { return }
            self.updateCount(count)
        }).disposed(by: rx.disposeBag)
        
        timeView.timeEndBlock = {[weak self] in
            guard let self = self else { return }
            if !self.model.buttonList.contains([.PRESALE_SOLD_OUT]) {
                self.model.buttonList = [.CART, .BUY_PRESALE]
            }
            self.updateActionView(self.model.buttonList)
        }
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func updateCollectState(_ collected: Bool) {
        if collected {
            collectView.iconImageView.image = UIImage.kitIcon(.save_filled).si.imageWithTintColor(color: .color_background_brand_tertiary_6)
            collectView.titleLabel.text = "已收藏"
        } else {
            collectView.iconImageView.image = UIImage.kitIcon(.save_line).si.imageWithTintColor(color: .color_text_icon_black_1)
            collectView.titleLabel.text = "收藏"
        }
    }
    
    /// 刷新约束
    /// - Parameter model: 底部model
    private func updateActionLayout(_ model: SIGoodsDetailBottomModel) {
        var showTime = false
        if model.presaleInfo != nil || model.onSaleInfo != nil {
            showTime = true
        }
        var soldOut = false
        
        if (model.buttonList.filter({ $0 == .BUY_NOT_SUPPORTED}).first != nil) {
            // 是否已停售
            soldOut = true
        }
        
        collectView.isHidden = soldOut
        cartView.isHidden = soldOut
        imView.isHidden = soldOut
        
        actionView.snp.remakeConstraints { make in
            if showTime {
                make.top.equalTo(timeView.snp.bottom).offset(SpacingMacro.spacing_xs)
            } else {
                make.top.equalToSuperview().offset(SpacingMacro.spacing_xs)
            }
            if soldOut {
                make.left.equalTo(SpacingMacro.spacing_m)
            } else {
                make.left.equalTo(cartView.snp.right).offset(SpacingMacro.spacing_m)
            }
            make.right.equalToSuperview().offset(-SpacingMacro.spacing_m)
            make.height.equalTo(40.sfit)
            make.bottom.equalTo(-SpacingMacro.spacing_xs)
        }
        timeView.isHidden = !showTime
        lineView.isHidden = showTime
        
    }
    
    /// 更新显示数量
    /// - Parameters:
    ///   - count: 消息数量
    private func updateCount(_ count: Int) {
        cartView.countLabel.isHidden = count > 0 ? false : true
        cartView.countLabel.text = "\(count)"
        let countString = count > 99 ? "99+" : count.string
        cartView.countLabel.text = countString
        let labelWidth = countString.si.widthForComment(font: cartView.countLabel.font)
        cartView.countLabel.snp.updateConstraints { maker in
            maker.width.equalTo(max(16.sfit, labelWidth + 8))
        }
    }
    
    private func updateActionView(_ types: [SIGoodsDetailActionType]) {
        actionView.removeSubviews()
        var lastView: UIView?
        types.enumerated().forEach { index, type in
            let button = UIButton()
            button.titleLabel?.font = .font_label_02_500()
            switch type {
            case .CART:
                button.setTitle("加入购物车", for: .normal)
                button.setTitleColor(.color_text_icon_brand_tertiary, for: .normal)
                button.backgroundColor = .color_background_brand_tertiary_1
            case .SUBSCRIBE_PRESALE:
                /// SUBSCRIBE_PRESALE = 预售未开始&用户未订阅预售
                button.setTitle("订阅开售通知", for: .normal)
                button.setTitleColor(.color_text_icon_white_1, for: .normal)
                button.backgroundColor = .color_background_brand_primary_6
            case .SUBSCRIBED_PRESALE:
                /// 预售未开始&用户已订阅预售
                button.setTitle("已订阅", for: .normal)
                button.setTitleColor(.color_text_icon_black_5, for: .normal)
                button.backgroundColor = .color_background_gray_3
            case .BUY_PRESALE:
                button.setTitle("预售购买", for: .normal)
                button.setTitleColor(.color_text_icon_white_1, for: .normal)
                button.backgroundColor = .color_background_brand_tertiary_6
            case .PRESALE_SOLD_OUT:
                button.setTitle("预售已售罄", for: .normal)
                button.setTitleColor(.color_text_icon_black_5, for: .normal)
                button.backgroundColor = .color_background_gray_3
            case .ARRIVAL_REMINDER:
                button.setTitle("到货提醒", for: .normal)
                button.setTitleColor(.color_text_icon_white_1, for: .normal)
                button.backgroundColor = .color_background_brand_primary_6
            case .BUY_NOW:
                button.setTitle("立即购买", for: .normal)
                button.setTitleColor(.color_text_icon_white_1, for: .normal)
                button.backgroundColor = .color_background_brand_tertiary_6
                
            case .BUY_NOT_SUPPORTED:
                // BUY_NOT_SUPPORTED = 商品不支持购买（spu下架状态）
                button.setTitle("商品不支持购买", for: .normal)
                button.setTitleColor(.color_text_icon_black_5, for: .normal)
                button.backgroundColor = .color_background_gray_3
            case .SECKILL_IN_PROGRESS:
                button.setTitle("商品正在秒杀，去看看", for: .normal)
                button.setTitleColor(.color_text_icon_white_1, for: .normal)
                button.backgroundColor = .color_background_brand_primary_6
            case .BUY_NOW_DISABLED:
                /// 立即购买置灰
                button.setTitle("立即购买", for: .normal)
                button.setTitleColor(.color_text_icon_white_1, for: .normal)
                button.backgroundColor = .color_background_brand_tertiary_3
            case .CART_DISABLED:
                /// 加入购物车置灰
                button.setTitle("加入购物车", for: .normal)
                button.setTitleColor(.color_background_brand_tertiary_3, for: .normal)
                button.backgroundColor = .color_background_brand_tertiary_1
            }
            actionView.addSubview(button)
            button.snp.makeConstraints { make in
                if index == types.count - 1 {
                    make.right.equalToSuperview()
                }
                if let lastView = lastView {
                    make.left.equalTo(lastView.snp.right)
                    make.width.equalTo(lastView.snp.width)
                } else {
                    make.left.equalToSuperview()
                }
                make.top.bottom.equalToSuperview()
            }
            
            button.rx.tap
                .throttle(RxTimeInterval.milliseconds(500), latest: false, scheduler: MainScheduler.instance)
                .subscribe(onNext: { [weak self] _ in
                    self?.delegate?.buttonAction(buttonType: type)
                }).disposed(by: rx.disposeBag)
            lastView = button
        }
    }
    
    private lazy var collectView: SIGoodsDetailBottomToolButton = {
        let view = SIGoodsDetailBottomToolButton()
        view.titleLabel.text = "收藏"
        view.iconImageView.image = UIImage.kitIcon(.save_line).si.imageWithTintColor(color: .color_text_icon_black_1)
        view.rx.tap().throttle(RxTimeInterval.milliseconds(500), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            self.delegate?.collectProducts()
        }).disposed(by: self.rx.disposeBag)
        return view
    }()
    
    private lazy var imView: SIGoodsDetailBottomToolButton = {
        let view = SIGoodsDetailBottomToolButton()
        view.titleLabel.text = "客服"
        view.iconImageView.image = UIImage.kitIcon(.customer).si.imageWithTintColor(color: .color_text_icon_black_1)
        view.rx.tap().throttle(RxTimeInterval.milliseconds(500), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            self.delegate?.jumpToCustomerService()
        }).disposed(by: self.rx.disposeBag)
        return view
    }()
    
    private lazy var cartView: SIGoodsDetailBottomToolButton = {
        let view = SIGoodsDetailBottomToolButton()
        view.titleLabel.text = "购物车"
        view.iconImageView.image = UIImage.kitIcon(.shopping_cart).si.imageWithTintColor(color: .color_text_icon_black_1)
        view.rx.tap().throttle(RxTimeInterval.milliseconds(500), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            self.delegate?.jumpToShoppingCart()
        }).disposed(by: self.rx.disposeBag)
        return view
    }()
    
    private lazy var actionView: UIView = {
        var view = UIView()
        view.si.cornerRadius = SpacingMacro.radius_s
        return view
    }()
    
    private lazy var timeView: SIGoodsDetailBottomToolTimeView = {
        let view = SIGoodsDetailBottomToolTimeView()
        return view
    }()
    
    private lazy var lineView: UIView = {
        let view = UIView()
        view.backgroundColor = .color_line_gray_2
        return view
    }()
}

class SIGoodsDetailBottomToolButton: UIView {
    override init(frame: CGRect) {
        super.init(frame: frame)
        backgroundColor = .clear
        addSubviews([titleLabel, iconImageView, countLabel])
        iconImageView.snp.makeConstraints { make in
            make.top.equalToSuperview()
            make.size.equalTo(CGSizeMake(20, 20).sfit)
            make.centerX.equalTo(titleLabel.snp.centerX)
        }
        titleLabel.snp.makeConstraints { make in
            make.top.equalTo(iconImageView.snp.bottom).offset(SpacingMacro.spacing_xxxs)
            make.bottom.centerX.equalToSuperview()
        }
        countLabel.snp.makeConstraints { make in
            make.top.equalToSuperview().offset(-8.sfit)
            make.centerX.equalTo(iconImageView.snp.right)
            make.height.width.equalTo(ceil(16.sfit))
        }
        countLabel.isHidden = true
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    fileprivate lazy var titleLabel: UILabel = {
        let label = UILabel()
        label.textColor = .color_text_icon_black_3
        label.font = .font_label_05_400()
        return label
    }()
    
    fileprivate lazy var iconImageView: UIImageView = {
        let imageView = UIImageView()
        return imageView
    }()
    
    fileprivate lazy var countLabel = UILabel().then { label in
        label.backgroundColor = .color_background_brand_tertiary_6
        label.cornerRadius = ceil(16.sfit) / 2
        label.isHidden = true
        label.textColor = .color_text_icon_white_1
        label.layer.borderColor = UIColor.color_line_white.cgColor
        label.layer.borderWidth = 1
        label.font = .font_label_04_400()
        label.textAlignment = .center
    }
}

class SIGoodsDetailBottomToolTimeView: UIView {
    private var timer: Timer? // 倒计时计时器
    
    var timeEndBlock: Function?
    
    var model: SIGoodsDetailBottomModel = SIGoodsDetailBottomModel() {
        didSet {
            destroyTimer()
            showCountdown(true)
            if let onSaleInfo = model.onSaleInfo {
                textLabel.text = onSaleInfo.showText
                showCountdown(false)
                return
            }
            guard let presaleInfo = model.presaleInfo else { return }
            textLabel.text = presaleInfo.endShowText
            countdownLabel.text = "\(presaleInfo.startShowText)   倒计时"
            // 创建一个DateFormatter
            let timestamp = presaleInfo.startTime.dateTimeIOS15_4?.timeIntervalSince1970 ?? 0
            let nowTime = (QSign.shared.getSystemTimestamp() + QSign.shared.offsetTimestamp) / 1000.0
            let tempTime: Int64 = Int64(timestamp - nowTime)
            if tempTime <= 0 {
                showCountdown(false)
                textLabel.text = presaleInfo.endShowText
                return
            }
            timer = Timer(timeInterval: 1.0, target: self, selector: #selector(timerFired), userInfo: nil, repeats: true)
            if let timer = timer {
                RunLoop.current.add(timer, forMode: .common)
                timer.fire()
            }
        }
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        backgroundColor = .color_background_brand_tertiary_1
        
        addSubviews([textLabel, countdownContenView])
        
        textLabel.snp.makeConstraints { make in
            make.centerY.equalToSuperview()
            make.left.equalTo(SpacingMacro.spacing_m)
            make.right.equalTo(-SpacingMacro.spacing_m)
        }
        
        countdownContenView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        
        countdownContenView.addSubviews([countdownLabel, dayLabel, dayTitleLabel, hourLabel, hourColonLabel, minuteLabel, minuteColonLabel, secondLabel])
        
        countdownLabel.snp.makeConstraints { make in
            make.top.equalTo(SpacingMacro.spacing_xxs)
            make.bottom.equalTo(-SpacingMacro.spacing_xxs)
            make.height.equalTo(18.sfit)
            make.left.equalTo(SpacingMacro.spacing_m)
        }
        
        dayLabel.snp.makeConstraints { make in
            make.height.equalTo(18.sfit)
            make.left.equalTo(countdownLabel.snp.right).offset(SpacingMacro.spacing_xs)
            make.centerY.equalToSuperview()
            make.width.equalTo(20.sfit)
        }
        
        dayTitleLabel.snp.makeConstraints { make in
            make.centerY.equalTo(dayLabel)
            make.left.equalTo(dayLabel.snp.right).offset(6.sfit)
        }
        
        hourLabel.snp.makeConstraints { make in
            make.left.equalTo(dayTitleLabel.snp.right).offset(6.sfit)
            make.centerY.equalTo(dayLabel)
            make.width.equalTo(20.sfit)
            make.height.equalTo(18.sfit)
        }
        
        hourColonLabel.snp.makeConstraints { make in
            make.centerY.equalTo(dayLabel)
            make.left.equalTo(hourLabel.snp.right).offset(6.sfit)
        }
        
        minuteLabel.snp.makeConstraints { make in
            make.left.equalTo(hourColonLabel.snp.right).offset(6.sfit)
            make.centerY.equalTo(dayLabel)
            make.width.equalTo(20.sfit)
            make.height.equalTo(18.sfit)
        }
        
        minuteColonLabel.snp.makeConstraints { make in
            make.centerY.equalTo(dayLabel)
            make.left.equalTo(minuteLabel.snp.right).offset(6.sfit)
        }
        
        secondLabel.snp.makeConstraints { make in
            make.left.equalTo(minuteColonLabel.snp.right).offset(6.sfit)
            make.centerY.equalTo(dayLabel)
            make.width.equalTo(20.sfit)
            make.height.equalTo(18.sfit)
        }
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    private func destroyTimer() {
        timer?.invalidate()
        timer = nil
    }
    
    @objc func timerFired() {
        guard let presaleInfo = model.presaleInfo else { return }
        // 创建一个DateFormatter
        let timestamp = presaleInfo.startTime.dateTimeIOS15_4?.timeIntervalSince1970 ?? 0
        let nowTime = (QSign.shared.getSystemTimestamp() + QSign.shared.offsetTimestamp) / 1000.0
        var tempTime: Int64 = Int64(timestamp - nowTime)
        if tempTime <= 0 {
            // 倒计时结束
            destroyTimer()
            showCountdown(false)
            textLabel.text = presaleInfo.endShowText
            timeEndBlock?()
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
        
        if days > 0 {
            dayLabel.isHidden = false
            dayTitleLabel.isHidden = false
            hourLabel.snp.remakeConstraints { make in
                make.left.equalTo(dayTitleLabel.snp.right).offset(6.sfit)
                make.centerY.equalTo(dayLabel)
                make.width.equalTo(20.sfit)
                make.height.equalTo(18.sfit)
            }
        } else {
            dayLabel.isHidden = true
            dayTitleLabel.isHidden = true
            hourLabel.snp.remakeConstraints { make in
                make.height.equalTo(18.sfit)
                make.left.equalTo(countdownLabel.snp.right).offset(SpacingMacro.spacing_xs)
                make.centerY.equalToSuperview()
                make.width.equalTo(20.sfit)
            }
        }
        dayLabel.text = "\(days)"
        hourLabel.text = String(format: "%.2d", hour)
        minuteLabel.text = String(format: "%.2d", minute)
        secondLabel.text = String(format: "%.2d", second)
    }
    
    /// 是否显示倒计时
    private func showCountdown(_ show: Bool) {
        countdownContenView.isHidden = !show
        textLabel.isHidden = show
        if show {
            textLabel.snp.removeConstraints()
            countdownLabel.snp.remakeConstraints { make in
                make.top.equalTo(SpacingMacro.spacing_xxs)
                make.bottom.equalTo(-SpacingMacro.spacing_xxs)
                make.height.equalTo(18.sfit)
                make.left.equalTo(SpacingMacro.spacing_m)
            }
        } else {
            countdownLabel.snp.removeConstraints()
            textLabel.snp.remakeConstraints { make in
                make.top.equalTo(SpacingMacro.spacing_xxs)
                make.bottom.equalTo(-SpacingMacro.spacing_xxs)
                make.left.equalTo(SpacingMacro.spacing_m)
                make.right.equalTo(-SpacingMacro.spacing_m)
            }
        }
    }
    
    private lazy var textLabel: SILabel = {
        let label = SILabel.siLabel(.font_body_03_400(), textColor: .color_text_icon_brand_tertiary, text: "预售于xx月xx日 xx时xx分 结束")
        label.numberOfLines = 0
        return label
    }()
    
    private lazy var countdownContenView = UIView()
    
    private lazy var countdownLabel: SILabel = {
        let label = SILabel.siLabel(.font_label_03_400(), textColor: .color_text_icon_black_3, text: "10-10  20:00 开始预售   倒计时")
        return label
    }()
    
    private lazy var dayLabel = UILabel().then { label in
        label.font = .font_label_03_500()
        label.textColor = .color_text_icon_white_1
        label.textAlignment = .center
        label.backgroundColor = .color_background_brand_tertiary_6
        label.cornerRadius = 2.fit
    }
    
    private lazy var dayTitleLabel = UILabel().then { label in
        label.font = .font_label_05_400()
        label.textColor = .color_text_icon_black_4
        label.text = "天"
    }
    
    private lazy var hourLabel = UILabel().then { label in
        label.font = .font_label_03_500()
        label.textColor = .color_text_icon_white_1
        label.textAlignment = .center
        label.backgroundColor = .color_background_brand_tertiary_6
        label.cornerRadius = 2.fit
    }
    
    private lazy var hourColonLabel = UILabel().then { label in
        label.font = .font_label_05_400()
        label.textColor = .color_text_icon_black_4
        label.text = ":"
    }
    
    private lazy var minuteLabel = UILabel().then { label in
        label.font = .font_label_03_500()
        label.textColor = .color_text_icon_white_1
        label.textAlignment = .center
        label.backgroundColor = .color_background_brand_tertiary_6
        label.cornerRadius = 2.fit
    }
    
    private lazy var minuteColonLabel = UILabel().then { label in
        label.font = .font_label_05_400()
        label.textColor = .color_text_icon_black_4
        label.text = ":"
    }
    
    private lazy var secondLabel = UILabel().then { label in
        label.font = .font_label_03_500()
        label.textColor = .color_text_icon_white_1
        label.textAlignment = .center
        label.backgroundColor = .color_background_brand_tertiary_6
        label.cornerRadius = 2.fit
    }
}

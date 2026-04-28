//
//  DargLightAlertView.swift
//  SISYPHE
//
//  Created by awl on 2023/12/11.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QHeightStatus
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QNotification
import let SiSYPHEBase.QWidthScreen
import Kingfisher
import UIKit
import Lottie
import SiSYPHEUrlRoutes

enum DargLightType {
    ///未登录
    case nologin
    ///其他日期未登录
    case otherNologin
    ///未点亮
    case nolight
    ///已登录并点亮
    case light
    ///
    case otherLight
    ///查看
    case look

}

class DargLightAlertView: UIView, CAAnimationDelegate {

    var confirmClosure: (() -> Void)?

    lazy var contentView = UIView().then { (view) in
        view.backgroundColor = .clear
        view.cornerRadius = 12
    }
    
    lazy var contentBackIMG = UIImageView(image: R.image.calendar_light_bg()).then { imageView in
        imageView.isUserInteractionEnabled = true
    }

    lazy var topTitleLabel = UILabel.label(.xMedium(18), textColor: .white, text: "今日龙字已点亮")
    lazy var lightLabel = UILabel.label(.xRegular(14), textColor: UIColor.adapterColor("#FFFFFF", 0.65), text: "你是全国第8位点亮的书友")
    lazy var closeBtn = UIButton().then { btn in
        btn.setImage(R.image.calendar_light_close(), for: .normal)
        btn.addTarget(self, action: #selector(dismiss), for: .touchUpInside)
    }
    lazy var dragImageView = UIImageView().then { imageView in
        imageView.contentMode = .scaleAspectFit
    }
    
    lazy var animiDragImageView = UIImageView().then { imageView in
        imageView.contentMode = .scaleAspectFit
        imageView.layer.zPosition  = 1000
    }
    
    lazy var titleLabel = UILabel.label(UIFont.sBold(18), textColor: .x333333, text: "宋朝时期的").then { label in
        label.textAlignment = .center
    }
    
    lazy var subTitleLabel = UILabel.label(.xRegular(12), textColor: UIColor.adapterColor("#2E2825"), text: "秦汉时期的书法艺术中，对于“龙”字的书写和解读凸显了独特的美学观念和文化价值。").then { label in
        label.numberOfLines = 0
    }
    
    lazy var monthLabel = UILabel.label(UIFont.sRegular(16), textColor: .x333333, text: "11")
    lazy var dayLabel = UILabel.label(UIFont.sRegular(16), textColor: .x333333, text: "28")
    
    lazy var lineView = UIView().then { view in
        view.backgroundColor = UIColor.adapterColor("#B93A21")
    }
    
    lazy var weekDay = UILabel.label(UIFont.sBold(14), textColor: .x333333, text: "星期五")
    lazy var chinaDay = UILabel.label(UIFont.sRegular(10), textColor: .x333333, text: "农历十月十六日")
    
    lazy var holidayImageView = UIImageView(image: R.image.calendar_light_holiday()).then { imageView in
        imageView.addSubview(self.holidayLabel)
        self.holidayLabel.snp.makeConstraints { make in
            make.centerX.centerY.equalToSuperview()
        }
    }
    
    
    lazy var slgonImageView = UIImageView(image: R.image.calendar_light_slgon())
    
    lazy var holidayLabel = UILabel.label(.xSemibold(8), textColor: UIColor.white, text: "国庆")
    
    lazy var lightBtn = UIButton().then { btn in
       
        btn.addTarget(self, action: #selector(lightClick), for: .touchUpInside)
        btn.setTitle("查看全部点亮", for: .normal)
        btn.setTitleColor(.white, for: .normal)
        btn.titleLabel?.font = .xMedium(16)
        btn.backgroundColor = UIColor.clear
        btn.layer.cornerRadius = 20.0
        btn.layer.borderWidth = 1
        btn.layer.borderColor = UIColor.white.cgColor
    }
    
    
    let lottieView: LottieAnimationView = {
        let imageView = LottieAnimationView()
        imageView.animation = LottieAnimation.named("calendar_easter_egg")
        imageView.loopMode = .loop
        return imageView
    }()

    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()

        let tapGestureRecognizer = UITapGestureRecognizer(target: self, action: #selector(dismiss))
        tapGestureRecognizer.delegate = self
        self.addGestureRecognizer(tapGestureRecognizer)
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func viewLayout() {
        self.backgroundColor = .clear
        
        self.addSubview(lottieView)
        
        self.addSubview(self.contentView)
        
        
        
        lottieView.snp.makeConstraints { maker in
            maker.left.right.centerX.centerY.equalToSuperview()
            maker.height.equalTo(QWidthScreen * 2.165)
        }

        self.contentView.snp.makeConstraints { (maker) in

            maker.edges.equalToSuperview()
        }

        self.contentView.addSubviews([topTitleLabel, lightLabel, closeBtn, lightBtn, contentBackIMG])
        
        
        contentBackIMG.addSubviews([dragImageView, titleLabel, subTitleLabel, monthLabel, dayLabel, lineView,
                                    weekDay, chinaDay, holidayImageView, slgonImageView])
        
        var ratioHeight: CGFloat = QHeightScreen * 538 / 812
        
        ratioHeight = max(min(538, ratioHeight), 480)
        
        self.contentBackIMG.snp.makeConstraints { (maker) in
            maker.width.equalTo(335)
            maker.height.equalTo(ratioHeight)
            maker.centerX.equalToSuperview()
            maker.centerY.equalTo(contentView.snp.centerY).offset(-10)
            
        }
        
        lightLabel.snp.makeConstraints { make in
            make.bottom.equalTo(contentBackIMG.snp.top).offset(-24)
            make.centerX.equalTo(contentBackIMG)
        }
        
        topTitleLabel.snp.makeConstraints { make in
            make.bottom.equalTo(contentBackIMG.snp.top).offset(-46)
            make.centerX.equalTo(contentBackIMG)
        }
        
        closeBtn.snp.makeConstraints { make in
            
            if ratioHeight <= 500 {
                make.bottom.equalTo(contentBackIMG.snp.top).offset(-46)
            } else {
                make.bottom.equalTo(contentBackIMG.snp.top).offset(-56)
            }
            make.right.equalTo(contentBackIMG.snp.right)
            make.width.height.equalTo(24)
        }
        
        lightBtn.snp.makeConstraints { make in
            make.top.equalTo(contentBackIMG.snp.bottom).offset(40)
            make.height.equalTo(40)
            make.width.equalTo(155)
            make.centerX.equalToSuperview()
        }
        
        dragImageView.snp.makeConstraints { make in
            make.width.height.equalTo(220)
            make.top.equalTo(24)
            make.centerX.equalToSuperview()
            
        }
        
        titleLabel.snp.makeConstraints { make in
            if ratioHeight <= 500 {
                make.top.equalTo(dragImageView.snp.bottom).offset(0)
            } else {
                make.top.equalTo(dragImageView.snp.bottom).offset(40)
            }
            
            make.centerX.equalToSuperview()
            make.left.equalTo(28)
            make.right.equalTo(-28)
        }
        
        subTitleLabel.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalTo(titleLabel.snp.bottom).offset(16)
            make.left.right.equalTo(titleLabel)
        }
        
        dayLabel.snp.makeConstraints { make in
            make.bottom.equalTo(-34)
            make.left.equalTo(28)
            
        }
        
        monthLabel.snp.makeConstraints { make in
            make.centerX.equalTo(dayLabel)
            make.bottom.equalTo(dayLabel.snp.top).offset(4)
        }
        
        lineView.snp.makeConstraints { make in
            make.left.equalTo(dayLabel.snp.right).offset(5)
            make.height.equalTo(31)
            make.width.equalTo(1)
            make.bottom.equalTo(dayLabel).offset(-3)
        }
        
        chinaDay.snp.makeConstraints { make in
            make.left.equalTo(lineView.snp.right).offset(8)
            make.centerY.equalTo(dayLabel)
        }
        
        
        weekDay.snp.makeConstraints { make in
            make.left.equalTo(chinaDay)
            make.centerY.equalTo(monthLabel).offset(4)
        }
        
        holidayImageView.snp.makeConstraints { make in
            make.left.equalTo(weekDay.snp.right).offset(4)
            make.width.equalTo(24)
            make.height.equalTo(14)
            make.centerY.equalTo(weekDay)
        }
        
        slgonImageView.snp.makeConstraints { make in
            make.width.height.equalTo(40)
            make.right.equalTo(-28)
            make.bottom.equalTo(-32)
        }

    }
    
    @objc func dismiss() {
        lottieView.stop()
        self.confirmClosure?()
        UIView.animate(withDuration: 0.2) {
            self.contentView.transform = CGAffineTransform(scaleX: 0.1, y: 0.1)
            self.animiDragImageView.alpha = 0
            self.contentView.alpha = 0
            self.backgroundColor = .clear
        } completion: { (_) in
           
            self.removeFromSuperview()
        }
    }

    func confirm() {
        self.confirmClosure?()
    }
    
    func show(model: CalendarFindDragonModel, type: DargLightType, confirm: (() -> Void)? = nil) {

        if model.shengxiaoUrl.count > 0, let url = URL(string: model.shengxiaoUrl) {
            KingfisherManager.shared.retrieveImage(with: url) { result in
                
                switch result {
                case .success(let imageResult):
                    self.dragImageView.image = imageResult.image
                default:
                    
                    break
                }

                self.subShow(model: model, type: type, confirm: confirm)
            }
        } else {
            self.subShow(model: model, type: type, confirm: confirm)
        }

    }
    
    var model = CalendarFindDragonModel() {
        didSet {
            titleLabel.text = model.shengxiaoTitle
            subTitleLabel.text = model.shengxiaoDescription
            monthLabel.text = model.monthTime
            dayLabel.text = model.dayTime
            weekDay.text = model.weekTime
            chinaDay.text = model.lunarCalendar
            if model.holiday.count > 0 {
                holidayImageView.isHidden = false
                holidayLabel.text = model.holiday
            } else {
                holidayImageView.isHidden = true
            }
            
        }
    }
    
    var type = DargLightType.nologin {
        didSet {
            if type == .nologin {
                lightLabel.isHidden = true
                lightBtn.isHidden = false
                lightBtn.setTitle("立即登录", for: .normal)
                topTitleLabel.snp.remakeConstraints { make in
                    make.bottom.equalTo(contentBackIMG.snp.top).offset(-24)
                    make.centerX.equalTo(contentBackIMG)
                }
                animiDragImageView.alpha = 0.15
                topTitleLabel.text = "登录点亮今日龙字"
                
            }  else if type == .otherNologin {
                lightLabel.isHidden = true
                lightBtn.isHidden = false
                lightBtn.setTitle("立即登录", for: .normal)
                topTitleLabel.snp.remakeConstraints { make in
                    make.bottom.equalTo(contentBackIMG.snp.top).offset(-24)
                    make.centerX.equalTo(contentBackIMG)
                }
                animiDragImageView.alpha = 0.15
                topTitleLabel.text = "登录查看全部点亮龙字"
            }
            
            else if type == .nolight {
                lightLabel.isHidden = false
                lightBtn.isHidden = false
                lightBtn.setTitle("查看全部点亮", for: .normal)
                topTitleLabel.snp.remakeConstraints { make in
                    make.bottom.equalTo(contentBackIMG.snp.top).offset(-46)
                    make.centerX.equalTo(contentBackIMG)
                }
                animiDragImageView.alpha = 0.15
                topTitleLabel.text = "\(self.model.yearFormat)未点亮"
                lightLabel.text = "龙字错过点亮啦"
            } else if type == .light {
                lightLabel.isHidden = false
                lightBtn.isHidden = false
                lightBtn.setTitle("查看全部点亮", for: .normal)
                topTitleLabel.snp.remakeConstraints { make in
                    make.bottom.equalTo(contentBackIMG.snp.top).offset(-46)
                    make.centerX.equalTo(contentBackIMG)
                }
                topTitleLabel.text = "今日龙字已点亮"
                lightLabel.text = "你是全国第\(model.ranking)位点亮的书友"
                dragImageView.alpha = 1
            }  else if type == .otherLight  {
                lightLabel.isHidden = false
                lightBtn.isHidden = false
                lightBtn.setTitle("查看全部点亮", for: .normal)
                topTitleLabel.snp.remakeConstraints { make in
                    make.bottom.equalTo(contentBackIMG.snp.top).offset(-46)
                    make.centerX.equalTo(contentBackIMG)
                }
                topTitleLabel.text = "\(self.model.yearFormat)已点亮"
                lightLabel.text = "你是全国第\(model.ranking)位点亮的书友"
                animiDragImageView.alpha = 1
            } else if type == .look {
                lightLabel.isHidden = false
                lightBtn.isHidden = true
                topTitleLabel.snp.remakeConstraints { make in
                    make.bottom.equalTo(contentBackIMG.snp.top).offset(-46)
                    make.centerX.equalTo(contentBackIMG)
                }
                topTitleLabel.text = "\(self.model.yearFormat)已点亮"
                lightLabel.text = "你是全国第\(model.ranking)位点亮的书友"
                animiDragImageView.alpha = 1
            
                
                self.contentBackIMG.snp.updateConstraints { make in
                    make.centerY.equalTo(contentView.snp.centerY).offset(30)
                }
                
                closeBtn.snp.remakeConstraints { make in
                    
                    make.top.equalTo(QHeightStatus + 23)
                    make.right.equalTo(contentBackIMG.snp.right)
                    make.width.height.equalTo(24)
                }
                
            }
        }
    }
    let anitmationTime: CGFloat = 1.0
    func animateView(rect: CGRect) {
        let orginRect = model.orginRect
        // 创建贝塞尔曲线路径
        let bezierPath = UIBezierPath()
        let movePoint = CGPoint(x: orginRect.minX + orginRect.width / 2, y: orginRect.minY + orginRect.height / 2)
        bezierPath.move(to: movePoint)
        bezierPath.addQuadCurve(to: CGPoint(x: rect.origin.x + 110, y: rect.origin.y + 110),
                                controlPoint: movePoint)

        // 创建移动动画
        let moveAnimation = CAKeyframeAnimation(keyPath: "position")
        moveAnimation.path = bezierPath.cgPath
        moveAnimation.duration = anitmationTime

        // 创建缩放动画
        let scaleAnimation = CABasicAnimation(keyPath: "transform.scale")
        scaleAnimation.fromValue = 0.19
        scaleAnimation.toValue = 1.0
        scaleAnimation.duration = anitmationTime

        // 创建旋转动画
        let rotateAnimation = CABasicAnimation(keyPath: "transform.rotation.y")
        rotateAnimation.fromValue = 0
        rotateAnimation.toValue = CGFloat.pi * 2
        
 
        // 创建动画组合
        let animationGroup = CAAnimationGroup()
        animationGroup.animations = [moveAnimation, scaleAnimation, rotateAnimation]
        animationGroup.duration = anitmationTime
        animationGroup.delegate = self
        
        // 设置动画结束后保留最后一帧的状态
//        animationGroup.fillMode = .forwards
//        animationGroup.isRemovedOnCompletion = false

        // 将动画应用于视图
        self.animiDragImageView.layer.add(animationGroup, forKey: "groupAnimation")
    }
    
    
    func subShow(model: CalendarFindDragonModel, type: DargLightType, confirm: (() -> Void)? = nil) {
        self.confirmClosure = confirm
        self.model = model
        self.type = type
        self.bind()

        if let currentVC = self.si.getCurrentVC() {
            currentVC.view.addSubview(self)
        } else {
            guard let currentWindow = UIWindow.key else { return }
            currentWindow.addSubview(self)
        }
   
        self.snp.makeConstraints { (maker) in
            maker.edges.equalToSuperview()
        }
        
        if self.model.fromPage == .main {
            self.layoutIfNeeded()
            debugPrint("----\(self.dragImageView.frame)")
            let rect = self.dragImageView.convert(self.dragImageView.bounds, to: self)
            
            debugPrint("--转换后--\(rect)")
            self.contentView.alpha = 0
            dragImageView.alpha = 0
            
            // 创建一个视图并设置初始位置
            animiDragImageView.frame = CGRect(x: rect.minX, y: rect.minY, width: 220, height: 220)
            animiDragImageView.image = dragImageView.image
            self.addSubview(animiDragImageView)
            // 开始动画
            animateView(rect: rect)
            
    //        self.backgroundColor = UIColor.adapterColor("#000000", 0.0)
    //        UIView.animate(withDuration: 0.75) {
    //            self.backgroundColor = UIColor.adapterColor("#000000", 0.8)
    //        }
            
            self.contentView.alpha = 0
            
            let originY: CGFloat = self.contentView.centerY
            
            self.contentView.centerY = originY + 10
            self.backgroundColor = UIColor.adapterColor("#000000", 0.0)
            UIView.animate(withDuration: 0.375, delay: anitmationTime - 0.3, options: .curveLinear, animations: {
                self.contentView.alpha = 1
                self.contentView.centerY = originY
                self.backgroundColor = UIColor.adapterColor("#000000", 0.8)
            }) { _ in
               
            }
        } else {
            self.contentView.transform = CGAffineTransform(scaleX: 0.5, y: 0.5)
            UIView.animate(withDuration: 0.2,
                           delay: 0,
                           usingSpringWithDamping: 0.5,
                           initialSpringVelocity: 10,
                           options: .curveEaseOut) {
                self.backgroundColor = UIColor.adapterColor("#000000", 0.8)
                self.contentView.transform = .identity
            }
        }
        
        QNotification.addObserver(self, selector: #selector(loginSucess), name: SiSYPHEAuth.UserCenterNotificationKey.userLogin.name, object: nil)
        
    }
    
    // CAAnimationDelegate 方法 - 动画完成时调用
    func animationDidStop(_ anim: CAAnimation, finished flag: Bool) {
        if flag {
            ///添加呼吸效果
            self.setupBreathingAnimation()
            if self.animiDragImageView.alpha >= 1 {
                self.lottieView.play()
            }
        }
    }
    
    var viewModel = CalendarPlayViewModel()
    
    @objc func lightClick() {
        if self.type == .nologin || self.type == .otherNologin {
            QLink.linkLogin()
        } else  {
            self.dismiss()
            routeToURL(SiSYPHEURLPathMap.routeReadCalendarDragonWordAchievement.rawValue)
        }
    }
    
    func setupBreathingAnimation() {
        let breathingAnimation = CABasicAnimation(keyPath: "transform.scale")
        breathingAnimation.duration = 2.0 // 每个缩放周期的总时间
        breathingAnimation.autoreverses = true // 是否自动反向
        breathingAnimation.repeatCount = Float.greatestFiniteMagnitude // 无限循环
        
        // 初始缩放值
        breathingAnimation.fromValue = 1.0
        // 最终缩放值
        breathingAnimation.toValue = 0.9
        
        // 将动画添加到layer上
        lightBtn.layer.add(breathingAnimation, forKey: "breathingAnimation")
    }

    
    func bind() {

        self.viewModel.findDragonRealy.asDriver().skip(1).drive(onNext: { [weak self](resultModel) in
            guard let self = self else { return }
                resultModel.currentTime = self.model.currentTime
                resultModel.orginRect = self.model.orginRect
                resultModel.fromPage = self.model.fromPage
                self.model = resultModel
                self.type = .light

        }).disposed(by: rx.disposeBag)
    }
    
    ///登录成功后刷新
    @objc public func loginSucess() {
        
        viewModel.dragIsLitUp(calendarDate: model.currentTime) { [weak self] resultModel in
            guard let self = self else { return }
            
            if model.isToday && !resultModel.isLitUp {
                viewModel.litUpDragon()
            } else if resultModel.isLitUp {
                viewModel.findCalendarDragon(calendarDate: self.model.currentTime, sucess: nil)
            } else { //其他日期未点亮
                self.type = .nolight
            }

        }
        
    }

}


extension DargLightAlertView: UIGestureRecognizerDelegate {
    override func gestureRecognizerShouldBegin(_ gestureRecognizer: UIGestureRecognizer) -> Bool {
        let point = gestureRecognizer.location(in: self)
        return !self.contentView.frame.contains(point)
    }
}

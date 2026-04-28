//
//  CalendarCouponAlertView.swift
//  SISYPHE
//
//  Created by awl on 2023/11/30.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QHeightStatus
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QWidthScreen
import SiSYPHEUrlRoutes
import UIKit
import Lottie
import SiSYPHEUIKit

class CalendarCouponAlertView: UIView {
    
    lazy var backImageView: UIImageView = {
        let backImageView = UIImageView(image: R.image.calendar_alert_bg())
        backImageView.contentMode = .scaleToFill
        backImageView.isUserInteractionEnabled = true
        return backImageView
    }()
    
    lazy var sureButton = UIButton().then { button in
        button.cornerRadius = 22
        button.si.backgroundColor(.adapterColor("#FF6618"), for: .normal)
        button.titleLabel?.font = .font_title_04_500()
        button.setTitleColor(.white, for: .normal)
        button.setTitle("我知道了", for: .normal)
        button.si.addGradientColor(colors: [UIColor.adapterColor("#FF6618").cgColor, UIColor.adapterColor("#FF0402").cgColor], locations: [0, 1], start: CGPoint(x: 0, y: 0.5), end: CGPoint(x: 1, y: 0.5))
    }
    
    lazy var myScrollView: CalendarCouponContentView = {
        
        let scrolleView = CalendarCouponContentView()
        scrolleView.showsVerticalScrollIndicator = false
        scrolleView.showsHorizontalScrollIndicator = false
        scrolleView.isUserInteractionEnabled = true
        scrolleView.contentInsetAdjustmentBehavior = .never
        scrolleView.backgroundColor = UIColor.clear
        return scrolleView
    }()
    
    let centerView: LottieAnimationView = {
        let view = LottieAnimationView()
        LottieAnimation.loadedFrom(url: URL(string: "https://fts.sisyphe.cn/resources/lottie/calendar_easter_egg.json")!, closure:  { [weak view] animation in
            view?.animation = animation
        })
        view.loopMode = .loop
        return view
    }()
    
    var confirmClosure: (() -> Void)?
    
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
    
    override func layoutSubviews() {
        super.layoutSubviews()
        
    }
    
    lazy var titleLabel = UILabel.label(.xSemibold(18), textColor: UIColor.black, text: "西西弗优惠券").then { label in
        label.numberOfLines = 2
        label.textAlignment = .center
    }
    
    static let ratioWidth: CGFloat = 320

    func viewLayout() {
        self.backgroundColor = .clear

        self.addSubview(centerView)
        
        self.addSubview(self.backImageView)
        
        self.backImageView.addSubviews([titleLabel, myScrollView, sureButton])
        
        centerView.snp.makeConstraints { maker in
            maker.left.right.centerX.centerY.equalToSuperview()
            maker.height.equalTo(QWidthScreen * 2.165)
        }
        
        self.backImageView.snp.makeConstraints { (maker) in
            maker.centerY.equalToSuperview()
            maker.centerX.equalToSuperview()
        }
        
        titleLabel.snp.makeConstraints { make in
            make.top.equalTo(85)
            make.centerX.equalToSuperview()
            make.width.equalTo(CalendarCouponAlertView.ratioWidth - 16)
        }
        
        self.myScrollView.snp.makeConstraints { make in
            make.left.equalTo(10)
            make.width.equalTo(CalendarCouponAlertView.ratioWidth)
            make.right.equalTo(-10)
            make.top.equalTo(titleLabel.snp.bottom).offset(20)
            make.height.equalTo(myScrollView.elementH)
            make.bottom.equalTo(-88)
        }
        
        myScrollView.refreshBlock = {[weak self] in
            guard let self = self else {return}
            self.myScrollView.contentSize = CGSize(width: 0, height: myScrollView.contentHeight)
            self.myScrollView.snp.updateConstraints { make in
                make.height.equalTo(self.myScrollView.viewHeight)
            }
        }

//        self.leftButton.snp.makeConstraints { make in
//            make.right.equalTo(backImageView.snp.centerX).offset(-8)
//            make.width.equalTo(124)
//            make.bottom.equalToSuperview().offset(-24)
//            make.height.equalTo(44)
//        }
//        
//        self.rightButton.snp.makeConstraints { make in
//            make.left.equalTo(backImageView.snp.centerX).offset(8)
//            make.centerY.size.equalTo(self.leftButton)
//        }
        
        sureButton.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 240.sfit, height: 44.sfit))
            make.centerX.equalToSuperview()
            make.bottom.equalToSuperview().offset(-24)
        }
        
        sureButton.rx.tap.subscribe(onNext: {[weak self] in
            guard let self = self else { return }
            self.dismiss()
        }).disposed(by: self.rx.disposeBag)
        
//        rightButton.rx.tap.subscribe(onNext: {[weak self] in
//            guard let self = self else { return }
//            routeToURL(URLPathMap.routeNewCherishCalendarClaimRecordVC)
//            self.dismiss()
//            
//        }).disposed(by: self.rx.disposeBag)
        

    }
    

    
    @objc func dismiss() {

        centerView.stop()
        
        
        var time:CGFloat = 0.2
        if self.model.fromType == .main {
            time = 0.5
        } else {
            self.backgroundColor = UIColor.clear
        }
        
        UIView.animate(withDuration: time,
                       animations: {
                           
            
            if self.model.fromType == .drag {
                self.backImageView.transform = CGAffineTransform(scaleX: 0.1, y: 0.1)
                self.backImageView.alpha = 0
                self.backgroundColor = .clear
            } else {
                self.backImageView.transform = CGAffineTransform(scaleX: 0.00001, y: 0.00001)
                               // 将终点位置设置为屏幕顶部（状态栏的底部）
                self.backImageView.center = CGPoint(x: QWidthScreen - 110, y: QHeightStatus+(44-20)/2 + 12)
                
            }

                       }) { (_) in
            self.backgroundColor = UIColor(white: 0, alpha: 0.0)
            self.confirmClosure?()
            self.removeFromSuperview()
        }
    }
    
    var model = NCCouponModel()
    
    func show(model: NCCouponModel, confirm: (() -> Void)? = nil) {
        self.model = model
        self.confirmClosure = confirm
        titleLabel.text = model.prizeTitle
        myScrollView.layoutSubContent(model: model)
//        if model.rewardType == .activity && model.imageTextModel.handlyButtonText.count > 0 {
//            rightButton.setTitle(model.imageTextModel.handlyButtonText, for: .normal)
//        }

        if let currentVC = self.si.getCurrentVC() {
            currentVC.view.addSubview(self)
        } else {
            guard let currentWindow = UIWindow.key else { return }
            currentWindow.addSubview(self)
        }
   
        self.snp.makeConstraints { (maker) in
            maker.edges.equalToSuperview()
        }
        self.backImageView.transform = CGAffineTransform(scaleX: 0.5, y: 0.5)
        UIView.animate(withDuration: 0.2,
                       delay: 0,
                       usingSpringWithDamping: 0.5,
                       initialSpringVelocity: 10,
                       options: .curveEaseOut) {
            self.backgroundColor = UIColor(white: 0, alpha: 0.6)
            self.backImageView.transform = .identity
        }
        
        centerView.play()

    }
    

}

extension CalendarCouponAlertView: UIGestureRecognizerDelegate {
    override func gestureRecognizerShouldBegin(_ gestureRecognizer: UIGestureRecognizer) -> Bool {
        let point = gestureRecognizer.location(in: self)
        
        let diffFrame = CGRectMake(self.backImageView.x + 12 ,self.backImageView.y + 32, self.backImageView.width - 24, self.backImageView.height - 32)
        return !diffFrame.contains(point)
    }
}

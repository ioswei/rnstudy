//
//  LuanchAdvertisementView.swift
//  SISYPHE
//
//  Created by sy.best on 2023/7/10.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import class RxSwift.MainScheduler
import class RxSwift.Observable
import typealias RxSwift.RxTimeInterval
import protocol RxSwift.ReactiveCompatible
import typealias SiSYPHEBase.Function

import UIKit
import Then
import Kingfisher

/// 启动广告View
class LuanchAdvertisementView: UIView {
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        
        setupUI()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    var model = AdvertisementModel()
    // 回到主页
    var showHomeBlock: Function?
    // 跳转到广告详情页
    var showAdvertisementDetialBlock: ((AdvertisementModel) -> Void)?
    
    private let adImageView = UIImageView().then {
        $0.contentMode = .scaleAspectFill
    }
    private let skipBtn = UIButton().then {
        $0.cornerRadius = 15
        $0.backgroundColor = UIColor.xBlack(0.5)
        $0.titleLabel?.font = UIFont.xMedium(12)
        $0.setTitleColor(.white, for: .normal)
    }
    private let lookBtn = UIButton().then {
        $0.cornerRadius = 53.fit/2.0
        $0.backgroundColor = UIColor.adapterColor("#000000", 0.55)
        $0.titleLabel?.font = UIFont.xMedium(16.fit)
        $0.layer.borderColor = UIColor.white.cgColor
        $0.layer.borderWidth = 3.0.fit
        $0.setTitleColor(.white, for: .normal)
        $0.setImage(R.image.launch_arrow(), for: .normal)
    }
    
    func configue(model: AdvertisementModel) {
        self.model = model
        
        skipBtn.setTitle("3s 跳过", for: .normal)
        lookBtn.setTitle(model.buttonCopy, for: .normal)
        lookBtn.setAttributedTitle(model.buttonCopy.masString(masString: model.buttonCopy, span: 0.34.fit, color: .white, font: .xRegular(16.fit)),
                                   for: .normal)
        
        lookBtn.si.imagePosition(at: .right, space: 0)
        var imageEdgeInsets = lookBtn.imageEdgeInsets
        imageEdgeInsets.top = 1
        lookBtn.imageEdgeInsets = imageEdgeInsets
        
        if model.linkType == "NONE" {
            /// 后台配置无链接的请求，不显示按钮
            lookBtn.isHidden = true
        }
        adImageView.kf.setImage(with: URL(string: model.operationPositionPatternUrl))
        
        // 发送成功开始倒计时
        Observable<Int>.timer(RxTimeInterval.seconds(0), period: RxTimeInterval.seconds(1), scheduler: MainScheduler.instance)
            .map({ 3 - $0 })
            .filter({ $0 >= 0 })
            .subscribe(onNext: { [weak self] (second) in
                guard let self = self else { return }
                if second == 0 {
                    self.showHomeBlock?()
                } else {
                    self.skipBtn.setTitle("\(second)s 跳过", for: .normal)
                }
            }).disposed(by: self.rx.disposeBag)
        
        skipBtn.rx.tap().subscribe(onNext: { [weak self] in
            guard let self = self else { return }
            self.showHomeBlock?()
        }).disposed(by: rx.disposeBag)
        
        lookBtn.rx.tap().subscribe(onNext: { [weak self] in
            guard let self = self else { return }
            self.showAdvertisementDetialBlock?(self.model)
        }).disposed(by: rx.disposeBag)
    }
    
    func setupUI() {
        self.backgroundColor = UIColor.white
        
        self.addSubviews([adImageView, skipBtn, lookBtn])
        adImageView.snp.makeConstraints { make in
            make.left.right.top.bottom.equalTo(0)
        }
        
        skipBtn.snp.makeConstraints { make in
            make.width.equalTo(74)
            make.height.equalTo(30)
            make.top.equalTo(54)
            make.right.equalTo(-16)
        }
        
        lookBtn.snp.makeConstraints { make in
            make.left.equalTo(66)
            make.right.equalTo(-66)
            make.height.equalTo(53.fit)
            make.bottom.equalTo(-160.fit)
        }
    }
    
}

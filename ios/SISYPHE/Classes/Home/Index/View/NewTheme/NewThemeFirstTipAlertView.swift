//
//  NewThemeFirstTipAlertView.swift
//  SISYPHE
//
//  Created by 张传海 on 2023/6/12.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import class RxSwift.MainScheduler
import typealias RxSwift.RxTimeInterval
import protocol RxSwift.ReactiveCompatible
import typealias SiSYPHEBase.Function

import UIKit


class NewThemeFirstTipAlertView: UIView {

    /// 移除回调
    var dismissBlock: Function?
    
    lazy var backgroundCancelButton = UIButton().then { button in
        button.isUserInteractionEnabled = false
        button.rx.tap.subscribe(onNext: { [weak self] _ in
            self?.dismiss()
        }).disposed(by: self.rx.disposeBag)
    }
    
    private lazy var contentView = UIView().then { view in
        view.backgroundColor = .white
        view.cornerRadius = 12
        view.addSubviews([self.backImgView, self.titleLabel, self.messageLabel, self.sureButton])
    }
        
    private lazy var backImgView: UIImageView = {
        let imgView = UIImageView()
        imgView.image = R.image.new_theme_tip_bac()
        imgView.contentMode = .scaleAspectFill
        return imgView
    }()
    
    private lazy var titleLabel = UILabel().then { label in
        label.text = "西西弗主题选书"
        label.textAlignment = .center
        label.numberOfLines = 0
        label.font = .xMedium(16)
        label.setContentCompressionResistancePriority(.defaultLow, for: .vertical)
    }

    private lazy var messageLabel = UILabel().then { label in
        label.textAlignment = .center
        label.numberOfLines = 0
        label.font = .xRegular(14)
        label.textColor = .x666666
        label.setContentCompressionResistancePriority(.defaultLow, for: .vertical)
    }
    
    private lazy var messageSecondLabel = UILabel().then { label in
        label.text = "希望「主题选书」可以帮你轻松探索内心的阅读需求，让不同的你与心仪的书欣喜相遇。"
        label.numberOfLines = 0
        label.font = .xRegular(14)
        label.textColor = .x666666
        label.setContentCompressionResistancePriority(.defaultLow, for: .vertical)
    }
    
    private lazy var sureButton = NoHighlightButton().then { button in
        button.setTitle("现在去选", for: .normal)
        button.setTitleColor(.x046626, for: .normal)
        button.titleLabel?.font = .xMedium(14)
        button.si.viewRadius(19)
        button.si.boderColor(.x046626, boderWidth: 1)
        button.rx.tap().throttle(RxTimeInterval.microseconds(1000), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] _ in
            self?.dismiss()
        }).disposed(by: self.rx.disposeBag)
    }
    
    init() {
        super.init(frame: .zero)
        QData.cache.set(string: "1", forKey: QKeys.indexThemeNumber.rawValue)
        viewLayout()
        let att = "选书的过程\n也是发现自我的旅程\n六大主题，层层展开\n帮你探索丰富内心阅读需求\n发现适合你的好书"
        messageLabel.text = att
        messageLabel.si.lineHeight(22,.center)
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    private func viewLayout() {
        addSubview(backgroundCancelButton)
        backgroundCancelButton.snp.makeConstraints { maker in
            maker.edges.equalToSuperview()
        }

        addSubview(contentView)
        contentView.snp.makeConstraints { maker in
            maker.leading.equalToSuperview().offset(52.fit)
            maker.trailing.equalToSuperview().offset(-52.fit)
            maker.centerY.equalToSuperview()
        }
    }

    func show() {
        guard let window = UIWindow.key else { return }
        window.addSubview(self)
        remakeConstraints()
        snp.makeConstraints { maker in
            maker.edges.equalToSuperview()
        }
        contentView.transform = CGAffineTransform(scaleX: 0.5, y: 0.5)
        UIView.animate(withDuration: 0.15) {
            self.backgroundColor = .xBlack(0.7)
            self.contentView.transform = .identity
            self.contentView.alpha = 1
        }
    }

    private func remakeConstraints() {
        contentView.subviews.forEach({ $0.snp.removeConstraints() })
       
        contentView.sendSubviewToBack(backImgView)
        backImgView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        
        titleLabel.snp.makeConstraints { maker in
            maker.leading.equalToSuperview().offset(39.fit)
            maker.trailing.equalToSuperview().inset(39.fit)
            maker.top.equalToSuperview().offset(103)
        }
        
        messageLabel.snp.makeConstraints { maker in
            maker.leading.equalToSuperview().offset(39.fit)
            maker.trailing.equalToSuperview().inset(39.fit)
            maker.top.equalTo(self.titleLabel.snp.bottom).offset(20)
        }
        
//        messageSecondLabel.snp.makeConstraints { maker in
//            maker.leading.equalToSuperview().offset(39.fit)
//            maker.trailing.equalToSuperview().inset(39.fit)
//            maker.top.equalTo(self.messageLabel.snp.bottom).offset(4)
//        }
        
        sureButton.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.width.equalTo(180)
            make.height.equalTo(38)
            make.bottom.equalToSuperview().inset(64)
        }
        
    }
    
    @objc func dismiss() {
        UIView.animate(withDuration: 0.15) {
            self.backgroundColor = .clear
            self.contentView.transform = CGAffineTransform(scaleX: 0.1, y: 0.1)
            self.contentView.alpha = 0
        } completion: { _ in
            self.removeFromSuperview()
            self.dismissBlock?()
        }
    }
    
}

extension NewThemeFirstTipAlertView {
    class func exp_show() {
        DispatchQueue.main.async {
            let alertView = NewThemeFirstTipAlertView()
            alertView.show()
        }
    }
}

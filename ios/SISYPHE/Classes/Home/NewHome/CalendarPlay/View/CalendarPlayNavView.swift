//
//  CalendarPlayNavView.swift
//  SISYPHE
//
//  Created by awl on 2023/12/4.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import class RxSwift.MainScheduler
import typealias RxSwift.RxTimeInterval
import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QHeightStatus
import let SiSYPHEBase.QHeightScreen
import typealias SiSYPHEBase.Function
import let SiSYPHEBase.QWidthScreen
import let SiSYPHEBase.kMargin

import UIKit


class CalendarPlayNavView: UIView {

    static let height: CGFloat = QHeightStatus + 44
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
        self.bind()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    var backBlock: Function?
    var rightActionBlock: Function?
    var secondRightActionBlock: Function?
    
    func viewLayout() {
        self.backgroundColor = UIColor.adapterColor("#FFFFFF", 0.0)
//        self.titleLabel.textColor = UIColor.adapterColor("#000000", 0.0)
        self.addSubview(self.titleLabel)
        self.addSubview(self.leftButton)
        self.addSubview(self.rightButton)
        leftButton.snp.makeConstraints { (make) in
            make.left.equalTo(kMargin)
            make.top.equalTo(QHeightStatus+12)
            make.width.height.equalTo(20)
        }
        let titleLabelWidth = QWidthScreen-16*2-54*2
        titleLabel.snp.makeConstraints { (make) in
            make.centerX.equalToSuperview()
            make.centerY.equalTo(leftButton)
            make.width.equalTo(titleLabelWidth)
        }
        
        rightButton.snp.remakeConstraints { (make) in
            make.right.equalTo(-kMargin)
            make.centerY.equalTo(leftButton)
            make.width.equalTo(44)
            make.height.equalTo(44)
        }
        

    }
    
    
    func bind() {
        self.leftButton.rx.tap.throttle(RxTimeInterval.seconds(1), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] (_) in
            self?.backBlock?()
        }).disposed(by: self.rx.disposeBag)
        self.rightButton.rx.tap.throttle(RxTimeInterval.seconds(1), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] (_) in
            self?.rightActionBlock?()
        }).disposed(by: self.rx.disposeBag)


    }
    
    lazy var leftButton = UIButton().then { (button) in
        button.setImage(R.image.global_back()?.si.imageWithTintColor(color: .white), for: .normal)
        button.contentHorizontalAlignment = .left
    }
    
    lazy var titleLabel = UILabel().then { (titleLabel) in
        titleLabel.font = .xRegular(14)
        titleLabel.lineBreakMode = .byTruncatingTail
        titleLabel.textAlignment = .center
        titleLabel.textColor = .white
        titleLabel.isUserInteractionEnabled = false
    }
    
    lazy var rightButton = UIButton().then { (button) in
        button.setTitle("规则", for: .normal)
        button.setTitleColor(UIColor.white, for: .normal)
        button.titleLabel?.font = .xRegular(14)
        button.contentHorizontalAlignment = .right
    }
}

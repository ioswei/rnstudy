//
//  BlessShareTimerCoverView.swift
//  SISYPHE
//
//  Created by awl on 2022/7/21.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import class RxSwift.MainScheduler
import class RxSwift.Observable
import typealias RxSwift.RxTimeInterval
import protocol RxSwift.Disposable
import protocol RxSwift.ReactiveCompatible
import var SiSYPHEBase.NavBarHeight
import typealias SiSYPHEBase.Function

import UIKit
import SnapKit


class BlessShareTimerCoverView: UIView {

    let kTotalTime: Int = 8
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.backgroundColor = UIColor.adapterColor("#000000", 0.5)
        
        self.addSubviews([shareBtn,closeBtn,timerLabel])
        shareBtn.snp.makeConstraints { make in
            make.centerX.equalToSuperview().offset(-5)
            make.width.equalTo(251)
            make.height.equalTo(189)
            make.top.equalTo(NavBarHeight + 40 + 130)
        }
        
        closeBtn.snp.makeConstraints { make in
            make.width.equalTo(22)
            make.height.equalTo(38)
            make.right.equalTo(shareBtn).offset(-33)
            make.top.equalTo(shareBtn).offset(-21)
        }
        timerLabel.snp.makeConstraints { make in
            make.top.equalTo(shareBtn.snp.bottom).offset(2)
            make.centerX.equalToSuperview()
        }
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    lazy var timerLabel = UILabel.label(.xRegular(11), textColor: .white, text: "\(self.kTotalTime)s 后自动关闭")
    
    var timerDisposable: Disposable?

    let coverView = UIView().then { view in
        view.backgroundColor = UIColor.black
    }
    
    lazy var shareBtn = NoHighlightButton().then { btn in
        btn.setImage(R.image.ic_bless_timer_bg(), for: .normal)
        let firstLabel = UILabel.label(.xRegular(14), textColor: UIColor.adapterColor("#AF7D3D"), text: "生成卡片")
        firstLabel.textAlignment = .center
        let secondLabel = UILabel.label(.xRegular(14), textColor: UIColor.adapterColor("#AF7D3D"), text: "分享给好友")
        secondLabel.textAlignment = .center
        let imageArrow = UIImageView(image: EFIconFontSisypheTool.imageArrowRight(color: UIColor.adapterColor("#C19152"), size: 14))
        imageArrow.alpha = 0.8
        
        btn.addSubviews([firstLabel, secondLabel, imageArrow])
        secondLabel.snp.makeConstraints { make in
            make.centerY.equalToSuperview()
            make.centerX.equalToSuperview().offset(5)
        }
        firstLabel.snp.makeConstraints { make in
            make.bottom.equalTo(secondLabel.snp.top).offset(-2)
            make.centerX.equalTo(secondLabel)
        }
        imageArrow.snp.makeConstraints { make in
            make.top.equalTo(secondLabel.snp.bottom).offset(8)
            make.width.height.equalTo(14)
            make.centerX.equalTo(secondLabel)
        }
        
        btn.rx.tap.throttle(RxTimeInterval.seconds(1), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] (_) in
            guard let self = self else { return }
            self.shareClick()
        }).disposed(by: self.rx.disposeBag)
        
    }
    
    lazy var closeBtn = NoHighlightButton().then { btn in
        btn.setImage(R.image.ic_bless_timer_close(), for: .normal)
        btn.addTarget(self, action: #selector(closeClick), for: .touchUpInside)
    }
    
    var shareBlock: Function?
    var closeBlock: Function?

    
    @objc func shareClick() {
        self.shareBlock?()
    }
    
    @objc func closeClick() {
        self.closeBlock?()
    }
    
    func addTimerView() {
        self.timerDisposable?.dispose()
        let timer = Observable<Int>.timer(RxTimeInterval.seconds(0), period: RxTimeInterval.seconds(1), scheduler: MainScheduler.instance)
        self.timerDisposable = timer.subscribe(onNext: { [weak self] (passedSeconds) in
            guard let self = self else { return }
            let leftInterval = self.kTotalTime - passedSeconds
            if leftInterval > 0 {
                self.timerLabel.text = "\(leftInterval)s 后自动关闭"
            } else {
                self.closeBlock?()
                self.timerDisposable?.dispose()
            }
        })
    }
    
    deinit {
        self.timerDisposable?.dispose()
    }
}

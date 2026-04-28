//
//  MostDiscountCoverView.swift
//  SISYPHE
//
//  Created by awl on 2022/9/27.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//  最优优惠浮窗

import class RxSwift.MainScheduler
import class RxSwift.Observable
import typealias RxSwift.RxTimeInterval
import protocol RxSwift.Disposable
import protocol RxSwift.ReactiveCompatible
import typealias SiSYPHEBase.Function

import UIKit
import SnapKit


class MostDiscountCoverView: UIView {

    override init(frame: CGRect) {
        super.init(frame: frame)
        self.addSubviews([self.closeBtn, self.contentLabel, self.saveBtn])
        self.closeBtn.snp.remakeConstraints { make in
            make.width.height.equalTo(12)
            make.centerY.equalToSuperview()
            make.left.equalTo(10)
        }
        self.closeBtn.si.setEnlargeEdge(top: 5, bottom: 5, left: 5, right: 5)
        self.contentLabel.snp.makeConstraints { make in
            make.centerY.equalTo(closeBtn)
            make.left.equalTo(closeBtn.snp.right).offset(8)
        }
        self.saveBtn.snp.makeConstraints { make in
            make.right.equalTo(-8)
            make.size.equalTo(CGSize(width: 81, height: 22))
            make.centerY.equalTo(closeBtn)
        }
        self.saveBtn.si.setEnlargeEdge(top: 20, bottom: 20, left: 100, right: 20)
        
        self.backgroundColor = UIColor.adapterColor("#EDF3EF")
        self.cornerRadius = 4.0
        self.layer.borderWidth = 0.5
        self.layer.borderColor = UIColor.adapterColor("#046626", 0.5).cgColor
        
    }
    
    func updateSaveBtn(price: Double) {
        let discountString = "立省¥\(price.priceString)"
        self.saveBtn.setTitle(discountString, for: .normal)
        let discountWidth = discountString.si.widthForComment(font: .xRegular(11)) + 20
        self.saveBtn.snp.updateConstraints { make in
            make.width.equalTo(discountWidth)
        }
    }
    
    deinit {
        self.timerDisposable?.dispose()
    }

    
    lazy var closeBtn = NoHighlightButton().then { btn in
        btn.setImage(R.image.cart_bubble_close()?.si.imageWithTintColor(color: UIColor.adapterColor("#046626")), for: .normal)
        btn.addTarget(self, action: #selector(closeClick), for: .touchUpInside)
    }
    
    lazy var saveBtn = NoHighlightButton().then { btn in
        btn.contentHorizontalAlignment = .center
        btn.setTitleColor(.white, for: .normal)
        btn.titleLabel?.font = .xRegular(11)
        btn.setTitle("立省", for: .normal)
        btn.backgroundColor = UIColor.adapterColor("#046626")
        btn.cornerRadius = 11
        btn.rx.tap.throttle(RxTimeInterval.seconds(1), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] (_) in
            guard let self = self else { return }
            self.saveClick()
        }).disposed(by: self.rx.disposeBag)
        
    }
    
    var totalTime: Int = 5
    
    lazy var contentLabel = UILabel.label(.xRegular(12), textColor: .x046626, text: "已选商品有更优活动，一键享受最优")
    
    var closeBlock: Function?
    
    var saveBlock: Function?
    
    var timerDisposable: Disposable?
    
    @objc func closeClick() {
        self.closeBlock?()
    }
    
    func saveClick() {
        self.saveBlock?()
    }
    
    func addTimerView() {
        self.timerDisposable?.dispose()
        let timer = Observable<Int>.timer(RxTimeInterval.seconds(0), period: RxTimeInterval.seconds(1), scheduler: MainScheduler.instance)
        self.timerDisposable = timer.subscribe(onNext: { [weak self] (passedSeconds) in
            guard let self = self else { return }
            let lastIntervel = self.totalTime - passedSeconds
            if lastIntervel <= 0 {
                self.closeBlock?()
                self.timerDisposable?.dispose()
            }
        })
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

}

//
//  ApplyCountDownView.swift
//  SISYPHE
//
//  Created by Link on 2021/9/6.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.Disposable
import class RxSwift.MainScheduler
import class RxSwift.Observable
import typealias RxSwift.RxTimeInterval
import typealias SiSYPHEBase.Function

import UIKit

class ApplyCountDownView: UIView {
    private var timerDisposable: Disposable?
    
    var countDownTime: Int64? {
        didSet {
            recordTime = countDownTime
            refreshTimer()
        }
    }
    
    // 倒计时结束，开始报名开始
    var startApplyBlock: Function = {}
    
    // 倒计时结束前5分钟回调
    var fiveMinitesBeforStartingApplyBlock: Function = {}
    
    var recordTime: Int64? // 记录倒计时时间
    
    lazy var dayLabel = UILabel().then { label in
        label.textAlignment = .center
        label.textColor = .white
        label.font = .xMedium(12)
    }
    
    lazy var hourLabel = UILabel().then { label in
        label.textAlignment = .center
        label.textColor = .white
        label.font = .xMedium(12)
    }
    
    lazy var minuteLabel = UILabel().then { label in
        label.textAlignment = .center
        label.textColor = .white
        label.font = .xMedium(12)
    }
    
    lazy var secondLabel = UILabel().then { label in
        label.textAlignment = .center
        label.textColor = .white
        label.font = .xMedium(12)
    }
    
    /// 刷新计时器
    func refreshTimer() {
        timerDisposable?.dispose()
        let timer = Observable<Int>.timer(RxTimeInterval.seconds(0), period: RxTimeInterval.seconds(1), scheduler: MainScheduler.instance)
        timerDisposable = timer.subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            var tempTime = self.recordTime!
            
            // 天
            let day = tempTime / 86400
            tempTime = tempTime % 86400
            
            // 时
            let hour = tempTime / 3600
            tempTime = tempTime % 3600
            // 分
            let minute = tempTime / 60
            tempTime = tempTime % 60
            // 秒
            let second = tempTime
            
            self.dayLabel.text = String(format: "%02d", day)
            self.hourLabel.text = String(format: "%02d", hour)
            self.minuteLabel.text = String(format: "%02d", minute)
            self.secondLabel.text = String(format: "%02d", second)
            
            if self.recordTime == 0 { // 倒计时结束开始报名
                self.timerDisposable?.dispose()
                self.isHidden = true
                self.startApplyBlock()
            }
            
            if self.recordTime == 5 * 60 { // 倒计时5分钟
                self.fiveMinitesBeforStartingApplyBlock()
            }
            
            self.recordTime! -= 1
        })
    }
    
    deinit {
        self.timerDisposable?.dispose()
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        
        // 创建十分秒
        let labelArray = [dayLabel, hourLabel, minuteLabel, secondLabel]
        for i in 0 ... 3 {
            let backImageView = UIView()
            backImageView.backgroundColor = .color_background_brand_tertiary_6
            backImageView.cornerRadius = 2
            addSubview(backImageView)
            if i == 0 {
                backImageView.snp.makeConstraints { make in
                    make.left.equalTo(self)
                    make.centerY.equalTo(self)
                    make.width.equalTo(18)
                    make.height.equalTo(18)
                }
            } else {
                backImageView.snp.makeConstraints { make in
                    make.left.equalTo(self).offset(CGFloat(40 + 34 * (i - 1)))
                    make.centerY.equalTo(self)
                    make.width.equalTo(18)
                    make.height.equalTo(18)
                }
            }
            
            let label: UILabel = labelArray[i]
            label.text = "00"
            backImageView.addSubview(label)
            label.snp.makeConstraints { make in
                make.edges.equalTo(backImageView)
            }
            
            if i != 3 { // 分割点  “:”
                let divisionLabel = UILabel()
                divisionLabel.font = .xRegular(10)
                divisionLabel.textColor = .color_text_icon_black_4
                divisionLabel.text = i == 0 ? "天" : ":"
                divisionLabel.textAlignment = .center
                addSubview(divisionLabel)
                if i == 0 {
                    divisionLabel.snp.makeConstraints { make in
                        make.left.equalTo(backImageView.snp.right)
                        make.centerY.equalTo(backImageView)
                        make.width.equalTo(22)
                    }
                } else {
                    divisionLabel.snp.makeConstraints { make in
                        make.left.equalTo(backImageView.snp.right)
                        make.centerY.equalTo(backImageView)
                        make.width.equalTo(16)
                    }
                }
            }
        }
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}

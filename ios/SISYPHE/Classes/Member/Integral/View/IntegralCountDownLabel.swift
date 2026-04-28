//
//  IntegralCountDownLabel.swift
//  SISYPHE
//
//  Created by awl on 2023/3/14.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//


import typealias SiSYPHEBase.Function
import UIKit

import UIKit

class IntegralCountDownLabel: UILabel {
    var timer: Timer?
    var maxCount: Int = 0 {
        didSet {
            count = maxCount
            text = ""
            if maxCount == 3 {
                kTimeInterVal = 1
                kAnimationVal = 0.5
            } else if maxCount == 10 {
                 kTimeInterVal = 0.30
                 kAnimationVal = 0.30
            }
        }
    }
    var count: Int = 0
    override init(frame: CGRect) {
        super.init(frame: frame)
        font = UIFont.systemFont(ofSize: 40)
        textColor = UIColor.white
        textAlignment = NSTextAlignment.center
    }

    var block: Function?
    
    required init?(coder aDecoder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func startCount() {
        initTimer()
    }
    
    func initTimer() {
        timer = Timer.scheduledTimer(timeInterval: kTimeInterVal, target: WeakTimerDelegate(target: self), selector: #selector(countDown), userInfo: nil, repeats: true)
        timer?.fire()
    }
    
    var kTimeInterVal = 0.39
    var kAnimationVal = 0.39
    
    @objc func countDown() {
        if count > 0 {
            text = "\(maxCount + 1 - count)"
            let anima2 = CAKeyframeAnimation(keyPath: "transform.scale")
            let value1 = NSNumber(value: 0.7)
            let value2 = NSNumber(value: 1.0)
            let value3 = NSNumber(value: 1.2)
            let value4 = NSNumber(value: 1.0)
            anima2.values = [value1, value2, value3, value4]
            anima2.duration = kAnimationVal
            layer.add(anima2, forKey: "scalsTime")
            count -= 1
        } else {
            timer?.invalidate()
            self.layer.removeAllAnimations()
            self.block?()
        }
    }
}







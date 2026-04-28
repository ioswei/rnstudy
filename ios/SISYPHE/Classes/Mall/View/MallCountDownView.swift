//
//  MallCountDownView.swift
//  SISYPHE
//
//  Created by blank on 2023/12/6.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

/// 营销楼层倒计时控件、解决跳动问题
class MallCountDownView: UIView {
    override init(frame: CGRect) {
        super.init(frame: frame)
        viewLayout()
    }
    
    required init?(coder: NSCoder) {
        super.init(coder: coder)
        viewLayout()
    }
    
    func showData(day: String, hour: String, minute: String, second: String) {
        dayLabel.text = day
        hourLabel.text = hour
        minuteLabel.text = minute
        secondLabel.text = second
    }
    
    func viewLayout() {
        backgroundColor = .white
        si.viewRadius(2)
        addSubview(dayLabel)
        addSubview(hourLabel)
        addSubview(minuteLabel)
        addSubview(secondLabel)
        addSubview(leftSeparatorLabel)
        addSubview(rightSeparatorLabel)
        dayLabel.snp.makeConstraints { make in
            make.left.equalTo(5)
            make.top.bottom.equalToSuperview()
            make.height.equalTo(14.fit)
        }
        
        hourLabel.snp.makeConstraints { make in
            make.left.equalTo(dayLabel.snp.right)
            make.top.bottom.equalToSuperview()
            make.height.equalTo(14.fit)
            make.width.equalTo(15.fit)
        }
        
        leftSeparatorLabel.snp.makeConstraints { make in
            make.left.equalTo(hourLabel.snp.right)
            make.top.bottom.equalToSuperview()
            make.height.equalTo(14.fit)
        }
        
        minuteLabel.snp.makeConstraints { make in
            make.left.equalTo(leftSeparatorLabel.snp.right)
            make.top.bottom.equalToSuperview()
            make.height.equalTo(14.fit)
            make.width.equalTo(15.fit)
        }
        
        rightSeparatorLabel.snp.makeConstraints { make in
            make.left.equalTo(minuteLabel.snp.right)
            make.top.bottom.equalToSuperview()
            make.height.equalTo(14.fit)
        }
        
        secondLabel.snp.makeConstraints { make in
            make.left.equalTo(rightSeparatorLabel.snp.right)
            make.top.bottom.equalToSuperview()
            make.height.equalTo(14.fit)
            make.width.equalTo(15.fit)
            make.right.equalTo(-5)
        }
    }
    
    lazy var dayLabel: UILabel = {
        let label = UILabel()
        label.font = .xRegular(11.fit)
        label.textColor = .adapterColor("#C50000")
        label.text = ""
        label.textAlignment = .right
        return label
    }()
    
    lazy var hourLabel: UILabel = {
        let label = UILabel()
        label.font = .xRegular(11.fit)
        label.textColor = .adapterColor("#C50000")
        label.text = "00"
        label.textAlignment = .center
        return label
    }()
    
    lazy var minuteLabel: UILabel = {
        let label = UILabel()
        label.font = .xRegular(11.fit)
        label.textColor = .adapterColor("#C50000")
        label.text = "00"
        label.textAlignment = .center
        return label
    }()
    
    lazy var secondLabel: UILabel = {
        let label = UILabel()
        label.font = .xRegular(11.fit)
        label.textColor = .adapterColor("#C50000")
        label.text = "00"
        label.textAlignment = .center
        return label
    }()
    
    lazy var leftSeparatorLabel: UILabel = {
        let label = UILabel()
        label.font = .xRegular(11.fit)
        label.textColor = .adapterColor("#C50000")
        label.text = ":"
        return label
    }()
    
    lazy var rightSeparatorLabel: UILabel = {
        let label = UILabel()
        label.font = .xRegular(11.fit)
        label.textColor = .adapterColor("#C50000")
        label.text = ":"
        return label
    }()
}

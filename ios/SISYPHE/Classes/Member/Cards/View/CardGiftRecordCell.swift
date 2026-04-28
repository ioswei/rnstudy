//
//  CardGiftRecordCell.swift
//  SISYPHE
//
//  Created by 王科茗 on 2023/12/4.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//


import typealias SiSYPHEBase.Function
import UIKit

class CardGiftRecordCell: UITableViewCell {
    var cancelGiftBlock: Function?
    var operationBlock: Function?
    var timer: Timer?

    lazy var titleLabel = UILabel().then { label in
        label.qk.setProperty(font: .xMedium(14), title: "", fontColor: .x333333)
    }
    
    lazy var limitLabel = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(12), title: "", fontColor: .x999999)
    }
    
    lazy var timeLabel = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(12), title: "", fontColor: .x999999)
    }
    
    lazy var statusLabel = UILabel().then { label in
        label.qk.setProperty(font: .xSemibold(14), title: "", fontColor: .x999999)
    }
    
    lazy var resignLabel = UILabel().then { label in
        label.qk.setProperty(font: .xSemibold(12), title: "已注销", fontColor: .x333333)
        label.isHidden = true
    }
    
    lazy var cancleGiftButton = UIButton().then { (button) in
        button.qk.setProperty(font: .xRegular(12), title: "取消赠送", fontColor: .adapterColor("#2D2D2D"))
        button.borderWidth = 0.8
        button.borderColor = .adapterColor("#C3C3C3")
        button.cornerRadius = 14
        button.isHidden = true
        button.addTarget(self, action: #selector(cancleGiftClick), for: .touchUpInside)
    }
    
    lazy var operationButton = UIButton().then { (button) in
        button.qk.setProperty(font: .xRegular(12), title: "取消赠送", fontColor: .adapterColor("#2D2D2D"))
        button.borderWidth = 0.8
        button.borderColor = .adapterColor("#C3C3C3")
        button.cornerRadius = 14
        button.addTarget(self, action: #selector(operationClick), for: .touchUpInside)
    }
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        selectionStyle = .none
        backgroundColor = .white
        layoutUI()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    var model: CardGiftRecordModel = CardGiftRecordModel(){
        didSet {
            loadDateView()
        }
    }
    
    func loadDateView() {
        self.timer?.invalidate()
        self.timer = nil
        
        titleLabel.text = "赠送给：\(model.encryptPhone)"
        limitLabel.isHidden = !(model.dailyLimitAmount > 0)
        limitLabel.text = "每日限额：￥\(model.dailyLimitAmount)"
        self.operationButton.isHidden = false
        self.cancleGiftButton.isHidden = true
        self.resignLabel.isHidden = true
        switch model.status {
        case .receive:
            self.statusLabel.textColor = .x046626
            self.timeLabel.text = "领取时间：\(model.pickUpDateTime)"
            self.operationButton.setTitle("查看详情", for: .normal)
            if !model.isWriteOff {
                self.operationButton.isHidden = false
            } else {
                self.resignLabel.isHidden = false
                self.operationButton.isHidden = true
            }
        case .noReceive:
            self.cancleGiftButton.isHidden = false
            self.statusLabel.textColor = .xD7A462
            self.operationButton.setTitle("再次分享", for: .normal)
            self.timer = Timer(timeInterval: 1.0, target: self, selector: #selector(timerFired), userInfo: nil, repeats: true)
            if let timer = self.timer {
                RunLoop.current.add(timer, forMode: .common)
                timer.fire()
            }
        case .expired:
            self.statusLabel.textColor = .x999999
            self.operationButton.setTitle("重新赠送", for: .normal)          
            self.timeLabel.text = "过期时间：\(model.expireDateTime)"
        case .none:
            self.operationButton.isHidden = true
            self.statusLabel.textColor = .clear
            self.operationButton.setTitle("", for: .normal)
        }
        self.statusLabel.text = model.status.displayText()
    }
    
    @objc func cancleGiftClick() {
        self.cancelGiftBlock?()
    }
    
    @objc func operationClick() {
        self.operationBlock?()
    }
    
    @objc func timerFired() {
        let date = NSDate().timeIntervalSince1970
        var tempTime: Int64 = Int64(model.expirationTime - date)
        
        if tempTime <= 0 {
            model.status = .expired
            loadDateView()
            return
        }
        
        //小时计算
        // 时
        let hour = tempTime / 3600
        tempTime = tempTime % 3600
        // 分
        let minute = tempTime / 60
        tempTime = tempTime % 60
        // 秒
        let second = tempTime
        let hourString = String(format: "%.2d", hour)
        let minuteString = String(format: "%.2d", minute)
        let secondString = String(format: "%.2d", second)
        
        let text = "领取有效期：\(hourString) : \(minuteString) : \(secondString)"
        self.timeLabel.text = text
    }

    func layoutUI() {
        contentView.addSubviews([titleLabel,limitLabel,timeLabel,statusLabel,cancleGiftButton,operationButton,resignLabel])
        titleLabel.snp.makeConstraints { make in
            make.left.equalTo(16)
            make.top.equalTo(12)
            make.height.equalTo(14)
        }
        
        limitLabel.snp.makeConstraints { make in
            make.left.equalTo(16)
            make.top.equalTo(titleLabel.snp.bottom).offset(6)
            make.height.equalTo(14)
        }
        
        timeLabel.snp.makeConstraints { make in
            make.left.equalTo(16)
            make.top.equalTo(limitLabel.snp.bottom).offset(6)
            make.height.equalTo(14)
        }
        
        statusLabel.snp.makeConstraints { make in
            make.right.equalTo(-16)
            make.centerY.equalTo(titleLabel)
            make.height.equalTo(20)
        }
        
        operationButton.snp.makeConstraints { make in
            make.right.equalTo(-16)
            make.centerY.equalTo(timeLabel)
            make.size.equalTo(CGSize(width: 72, height: 28))
        }
        
        cancleGiftButton.snp.makeConstraints { make in
            make.right.equalTo(operationButton.snp.left).offset(-4)
            make.centerY.equalTo(timeLabel)
            make.size.equalTo(CGSize(width: 72, height: 28))
        }
        
        resignLabel.snp.makeConstraints { make in
            make.right.equalTo(-16)
            make.centerY.equalTo(timeLabel)
        }
        
        let lineView = UIView()
        lineView.backgroundColor = .xF0F0F0
        contentView.addSubview(lineView)
        lineView.snp.makeConstraints { make in
            make.left.equalTo(16)
            make.right.equalTo(-16)
            make.top.equalTo(timeLabel.snp.bottom).offset(13)
            make.height.equalTo(1)
            make.bottom.equalToSuperview()
        }
    }
}

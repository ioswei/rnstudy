//
//  CashierInfoView.swift
//  SISYPHE
//
//  Created by trimaximus on 2020/9/1.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class CashierInfoView: UIView {

    lazy var contentView = UIView().then {
        $0.backgroundColor = .white
    }

    lazy var priceLabel = UILabel().then {
        $0.font = .sBold32
        $0.textColor = .xC50000
        $0.textAlignment = .center
    }

    lazy var tipLabel = UILabel().then {
        $0.font = .xRegular(14)
        $0.textColor = .x7A7A7A
        $0.text = "支付剩余时间"
    }

    lazy var hoursLabel = UILabel().then {
        self.setupCountDownLabel($0)
    }
    
    lazy var minutesLabel = UILabel().then {
        self.setupCountDownLabel($0)
    }

    lazy var secondsLabel = UILabel().then {
        self.setupCountDownLabel($0)
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    func viewLayout() {
        self.backgroundColor = .xFAFAFA

        self.addSubview(self.contentView)
        self.contentView.snp.makeConstraints { (maker) in
            maker.leading.trailing.equalToSuperview()
            maker.top.equalToSuperview().offset(8)
            maker.bottom.equalToSuperview().offset(-8)
        }

        self.contentView.addSubview(self.priceLabel)
        self.priceLabel.snp.makeConstraints { (maker) in
            maker.centerX.equalToSuperview()
            maker.top.equalToSuperview().offset(20)
        }

        self.contentView.addSubview(self.tipLabel)
        self.tipLabel.snp.makeConstraints { (maker) in
            maker.centerX.equalToSuperview().offset(-52)
            maker.top.equalTo(self.priceLabel.snp.bottom).offset(12)
        }
        
        self.contentView.addSubview(self.hoursLabel)
        self.hoursLabel.snp.makeConstraints { (maker) in
            maker.size.equalTo(CGSize(width: 25, height: 22))
            maker.left.equalTo(self.tipLabel.snp.right).offset(6)
            maker.centerY.equalTo(self.tipLabel)
        }

        let colonLabel0 = UILabel()
        colonLabel0.backgroundColor = .clear
        colonLabel0.textColor = .black
        colonLabel0.font = .xRegular(14)
        colonLabel0.textAlignment = .center
        colonLabel0.text = ":"
        self.contentView.addSubview(colonLabel0)
        colonLabel0.snp.makeConstraints { (maker) in
            maker.centerY.equalTo(self.hoursLabel)
            maker.width.equalTo(4)
            maker.left.equalTo(self.hoursLabel.snp.right).offset(4)
        }

        self.contentView.addSubview(self.minutesLabel)
        self.minutesLabel.snp.makeConstraints { (maker) in
            maker.size.equalTo(CGSize(width: 25, height: 22))
            maker.left.equalTo(colonLabel0.snp.right).offset(4)
            maker.centerY.equalTo(self.tipLabel)
        }

        let colonLabel = UILabel()
        colonLabel.backgroundColor = .clear
        colonLabel.textColor = .black
        colonLabel.font = .xRegular(14)
        colonLabel.textAlignment = .center
        colonLabel.text = ":"
        self.contentView.addSubview(colonLabel)
        colonLabel.snp.makeConstraints { (maker) in
            maker.centerY.equalTo(self.minutesLabel)
            maker.width.equalTo(4)
            maker.left.equalTo(self.minutesLabel.snp.right).offset(4)
        }

        self.contentView.addSubview(self.secondsLabel)
        self.secondsLabel.snp.makeConstraints { (maker) in
            maker.centerY.equalTo(self.minutesLabel)
            maker.size.equalTo(CGSize(width: 25, height: 22))
            maker.left.equalTo(colonLabel.snp.right).offset(4)
        }
    }

    private func setupCountDownLabel(_ label: UILabel) {
        label.backgroundColor = UIColor(hex: 0xECECEC)
        label.textColor = .black
        label.font = .xRegular(14)
        label.textAlignment = .center
        label.cornerRadius = 2
    }

    func showCountDown(hour:String, minutes: String, seconds: String) {
        self.hoursLabel.text = hour
        self.minutesLabel.text = minutes
        self.secondsLabel.text = seconds
    }

}

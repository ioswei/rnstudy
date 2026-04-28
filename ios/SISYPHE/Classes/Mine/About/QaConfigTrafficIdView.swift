//
//  QaConfigTrafficIdView.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/5/28.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.kMargin
import UIKit

class QaConfigTrafficIdView: UIView {
    override func awakeFromNib() {
        super.awakeFromNib()
        // Initialization code
    }
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.addSubview(topLable)
        self.addSubview(textField)
        self.addSubview(btn)
        self.textField.text = QTools.shared.trafficId

        topLable.snp.makeConstraints { (make) in
            make.top.equalToSuperview().offset(10)
            make.left.equalTo(kMargin)
            make.right.equalTo(-kMargin)
            make.height.equalTo(30)
        }

        textField.snp.makeConstraints { (make) in
            make.top.equalTo(topLable.snp.bottom).offset(10)
            make.left.equalTo(topLable)
            make.right.equalTo(btn.snp.left).offset(-10)
            make.top.height.bottom.equalTo(btn)
        }

        btn.snp.makeConstraints { (make) in
            make.top.equalTo(textField.snp.top)
            make.right.equalTo(-16)
            make.height.equalTo(30)
            make.width.equalTo(50)
            make.bottom.equalToSuperview().offset(-10)
        }
    }

    required init?(coder: NSCoder) {
        super.init(coder: coder)
    }


    lazy var topLable = UILabel().then { (lable) in
        lable.text = "A/B测试配置Id(需重启)"
        lable.textColor = UIColor.black
        lable.font = .xRegular(13)
    }

    lazy var textField = UITextField().then { (x) in
        x.placeholder = "(在wiki文档上拷贝，wiki没有找张余要)"
        x.textColor = UIColor.black
        x.font = .xRegular(14)
        x.borderStyle = UITextField.BorderStyle.roundedRect
        x.layer.cornerRadius = 2.0
        x.layer.borderWidth = 0.5
        x.layer.borderColor = UIColor.red.cgColor
        x.isUserInteractionEnabled = true
    }

    lazy var btn = UIButton().then { (value) in
        value.layer.borderColor = UIColor.red.cgColor
        value.layer.borderWidth = 0.5
        value.setTitleColor(UIColor.red, for: .normal)
        value.titleLabel?.font = .xRegular(10)
        value.setTitle("确认新增", for: .normal)
        value.cornerRadius = 4.0
        value.rx.tap.bind { [weak self] in
            self?.textField.endEditing(true)
            UserDefaults.standard.set(self?.textField.text ?? "", forKey: "xxf_traffic_id")
            UserDefaults.standard.synchronize()
            DispatchQueue.main.asyncAfter(deadline: .now() + .seconds(1)) {
                exit(0)
            }
        }.disposed(by: rx.disposeBag)
    }
}

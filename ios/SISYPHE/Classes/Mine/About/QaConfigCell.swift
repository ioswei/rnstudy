//
//  QaConfigCell.swift
//  SISYPHE
//
//  Created by AWL on 2020/6/17.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import class SiSYPHEBase.DebugLogTool
import typealias SiSYPHEBase.Function
import typealias SiSYPHEBase.FunctionParam
import let SiSYPHEBase.kMargin
import UIKit

class QaConfigCell: UITableViewCell {
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)

        self.contentView.addSubview(topLabel)
        self.contentView.addSubview(buttonsView)
        self.contentView.addSubview(bottomLbl)
        self.contentView.addSubview(textField)
        self.contentView.addSubview(btn)

        topLabel.snp.makeConstraints { make in
            make.top.equalToSuperview()
            make.left.equalTo(kMargin)
            make.right.equalTo(-kMargin)
            make.height.equalTo(30)
        }
        buttonsView.snp.makeConstraints { make in
            make.top.equalTo(topLabel.snp.bottom)
            make.left.right.equalTo(topLabel)
            make.height.equalTo(30)
        }
        bottomLbl.snp.makeConstraints { make in
            make.left.right.height.equalTo(topLabel)
            make.top.equalTo(buttonsView.snp.bottom)
        }

        btn.snp.makeConstraints { make in
            make.top.equalTo(self.bottomLbl.snp.bottom)
            make.right.equalTo(self.bottomLbl)
            make.size.equalTo(CGSize(width: 50, height: 30))
            make.bottom.equalToSuperview()
        }

        textField.snp.makeConstraints { make in
            make.top.equalTo(bottomLbl.snp.bottom)
            make.left.equalTo(bottomLbl)
            make.right.equalTo(btn.snp.left).offset(-5)
            make.top.height.bottom.equalTo(btn)
        }

        self.setUpUI()
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    lazy var topLabel = UILabel().then { lable in
        lable.text = "切换环境(需重启)"
        lable.textColor = UIColor.black
        lable.font = .xRegular(13)
    }

    lazy var buttonsView = UIView()

    lazy var bottomLbl = UILabel().then { lable in
        lable.text = "自定义地址(需重启),请点击确认修改"
        lable.textColor = UIColor.black
        lable.font = .xRegular(13)
    }

    lazy var textField = UITextField().then { x in
        x.placeholder = "请确保当前环境在Develop在才生效"
        x.textColor = UIColor.black
        x.font = .xRegular(14)
        x.borderStyle = UITextField.BorderStyle.roundedRect
        x.layer.cornerRadius = 2.0
        x.layer.borderWidth = 0.5
        x.layer.borderColor = UIColor.red.cgColor
        x.isUserInteractionEnabled = true
        x.text =
            UserDefaults.standard.string(forKey: "environmentDeveopStr")
                ?? "https://mobile.uat.sisyphe.tech/"
    }

    lazy var btn = UIButton().then { value in
        value.layer.borderColor = UIColor.red.cgColor
        value.layer.borderWidth = 0.5
        value.setTitleColor(UIColor.red, for: .normal)
        value.titleLabel?.font = .xRegular(10)
        value.setTitle("确认修改", for: .normal)
        value.cornerRadius = 4.0
        value.rx.tap.bind { [weak self] in
            self?.textField.endEditing(true)
            if self?.textField.text?.count == 0 { return }
            self?.updateChangeEve(1) // 切换到dev
            UserDefaults.standard.set(self?.textField.text, forKey: "environmentDeveopStr")
            UserDefaults.standard.synchronize()
            QLoadActivity.share.loading()
            DispatchQueue.main.asyncAfter(deadline: .now() + .seconds(1)) {
                exit(0)
            }
        }.disposed(by: rx.disposeBag)
    }

    // block回调
    var resultBlock: Function?
    let buttonArray: [UIButton] = {
        let titles = ["Dev", "Test", "Large", "PreProd", "Product"]
        var array = [UIButton]()
        for (index, title) in titles.enumerated() {
            let button = UIButton()
            button.titleLabel?.font = .xRegular(12)
            button.setTitle(title, for: .normal)
            button.borderColor = .red
            button.borderWidth = 0.5
            button.setTitleColor(.black, for: .normal)
            button.setTitleColor(.red, for: .selected)
            button.tag = index + 1
            array.append(button)
        }
        return array
    }()

    func setUpUI() {
        self.buttonsView.addSubviews(self.buttonArray)
        self.buttonArray.forEach { button in
            button.addTarget(self, action: #selector(buttonClicked(sender:)), for: .touchUpInside)
            button.snp.makeConstraints { make in
                make.top.bottom.equalToSuperview()
            }
        }
        self.buttonArray.snp.distributeViewsAlong(axisType: .horizontal, fixedSpacing: 0)

        if QHostConfig.enviroment == 0 {
            #if DEBUG
                switch DebugSettings.shared.environment {
                case .development:
                    buttonArray[0].isSelected = true

                case .test:
                    buttonArray[1].isSelected = true

                case .preProduction:
                    buttonArray[2].isSelected = true

                case .production:
                    buttonArray[4].isSelected = true
                }
            #else
                buttonArray[4].isSelected = true
            #endif

        } else {
            self.buttonArray[QHostConfig.enviroment - 1].isSelected = true
        }
    }

    @objc func buttonClicked(sender: UIButton) {
        if sender.isSelected { return }

        for btn in buttonArray {
            if btn.tag == sender.tag {
                btn.isSelected = true
            } else {
                btn.isSelected = false
            }
        }
        UserDefaults.standard.set("", forKey: "environmentDeveopStr")
        self.updateChangeEve(sender.tag)
    }

    func updateChangeEve(_ tag: Int) { // 从1开始 1,2,3
        SiSYPHEAuth.logoutClearConfig()
        UserDefaults.standard.set(tag, forKey: "environment")
        UserDefaults.standard.synchronize()

        let defalutDict = UserDefaults.standard.dictionaryRepresentation()

        for key in defalutDict.keys {
            if key == "environment" {
                continue
            }
            UserDefaults.standard.removeObject(forKey: key)
            UserDefaults.standard.synchronize()
        }

        if let path = NSSearchPathForDirectoriesInDomains(.documentDirectory, .userDomainMask, true)
            .last {
            if let enumerator = FileManager.default.enumerator(atPath: path) {
                for fileName in enumerator {
                    do {
                        try FileManager.default.removeItem(
                            atPath: path.appendingPathComponent(fileName as? String ?? ""))
                    } catch {
                        DebugLogTool.sprint("删除错误")
                    }
                }
            }
        }
        self.resultBlock?()
    }
}

class QaConfigAdressTextFiledCell: UITableViewCell, UITextFieldDelegate {
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        contentView.addSubview(textField)
        contentView.addSubview(selectButton)
        selectButton.addTarget(self, action: #selector(selectButtonAction), for: .touchUpInside)
        textField.snp.makeConstraints { make in
            make.top.bottom.equalToSuperview()
            make.left.equalTo(16)
            make.right.equalTo(-90)
        }

        selectButton.snp.makeConstraints { make in
            make.top.bottom.equalToSuperview()
            make.left.equalTo(textField.snp.right).offset(5)
            make.right.equalTo(-5)
        }
    }

    var resultBlock: FunctionParam?
    var selectResultBlock: FunctionParam?

    @objc func selectButtonAction() {
        selectButton.isSelected = !selectButton.isSelected
        if selectResultBlock != nil {
            selectResultBlock!(selectButton.isSelected as Any)
        }
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    lazy var textField = UITextField().then { x in
        x.placeholder = "请输入本机地址："
        x.textColor = UIColor.black
        x.font = .xRegular(14)
        x.borderStyle = UITextField.BorderStyle.roundedRect
        x.layer.cornerRadius = 2.0
        x.layer.borderWidth = 0.5
        x.delegate = self
        x.layer.borderColor = UIColor.green.cgColor
    }

    lazy var selectButton = UIButton().then { x in
        x.backgroundColor = .gray
        x.titleLabel?.font = UIFont.systemFont(ofSize: 16)
        x.setTitleColor(.black, for: .normal)
        x.setTitle("已选中", for: .selected)
        x.setTitle("点我选中", for: .normal)
    }

    func textFieldDidEndEditing(_ textField: UITextField) {
        resultBlock?(textField.text as Any)
    }
}

//
//  SettingSwitchCell.swift
//  SISYPHE
//
//  Created by trimaximus on 2020/12/14.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class SettingSwitchCell: UITableViewCell {

    lazy var itemLabel = UILabel().then { (label) in
        label.font = .xRegular(14)
        label.textColor = .black
    }

    lazy var privacySwitch = UISwitch(frame: .zero).then { (control) in
        control.onTintColor = UIColor(hex: 0x046626)
        control.tintColor = UIColor(hex: 0xE9E9EB)
        control.addTarget(self, action: #selector(switchAction(_:)), for: .valueChanged)
    }

    lazy var separator = UIView().then { (view) in
        view.backgroundColor = .xF0F0F0
        view.isHidden = true
    }

    var switchClosure: ((SettingSwitchCell) -> Swift.Void)?

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.viewLayout()
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    func viewLayout() {
        self.selectionStyle = .none
        self.contentView.backgroundColor = .white
        self.contentView.addSubview(self.privacySwitch)
        self.privacySwitch.snp.makeConstraints { (maker) in
            maker.centerY.equalToSuperview()
            maker.trailing.equalToSuperview().offset(-16)
        }

        self.contentView.addSubview(self.itemLabel)
        self.itemLabel.snp.makeConstraints { (maker) in
            maker.centerY.equalToSuperview()
            maker.leading.equalToSuperview().offset(16) 
        }

        self.contentView.addSubview(self.separator)
        self.separator.snp.makeConstraints { (maker) in
            maker.leading.equalToSuperview().offset(16)
            maker.trailing.equalToSuperview().offset(-16)
            maker.bottom.equalToSuperview()
            maker.height.equalTo(0.5)
        }
    }

    @objc func switchAction(_ control: UISwitch) {
        self.switchClosure?(self)
        control.isUserInteractionEnabled = false
        DispatchQueue.main.asyncAfter(deadline: .now() + .milliseconds(300)) {
            control.isUserInteractionEnabled = true
        }
    }
}

class SettingSwitchSubtitleCell: SettingSwitchCell {

    let subtitleLabel = UILabel().then { label in
        label.font = .xRegular(10)
        label.textColor = .x7A7A7A
    }

    override func viewLayout() {
        super.viewLayout()
        self.itemLabel.snp.remakeConstraints { maker in
            maker.leading.equalToSuperview().offset(16)
            maker.top.equalToSuperview().offset(10)
        }
        self.contentView.addSubview(self.subtitleLabel)
        self.subtitleLabel.snp.makeConstraints { maker in
            maker.left.equalTo(self.itemLabel)
            maker.top.equalTo(self.itemLabel.snp.bottom).offset(2)
        }
    }
}

class SettingSwitchSubtitleButtonCell: SettingSwitchCell {

    let subtitleLabel = UILabel().then { label in
        label.font = .xRegular(10)
        label.textColor = .x7A7A7A
    }
    
    lazy var tempBtn: UIButton = {
        let btn = UIButton()
        btn.backgroundColor = .clear
        btn.addTarget(self, action: #selector(btnClick), for: .touchUpInside)
        return btn
    }()

    override func viewLayout() {
        super.viewLayout()
        self.itemLabel.snp.remakeConstraints { maker in
            maker.leading.equalToSuperview().offset(16)
            maker.top.equalToSuperview().offset(10)
        }
        self.contentView.addSubview(self.subtitleLabel)
        self.subtitleLabel.snp.makeConstraints { maker in
            maker.left.equalTo(self.itemLabel)
            maker.top.equalTo(self.itemLabel.snp.bottom).offset(2)
        }
        
        self.privacySwitch.addSubview(tempBtn)
        tempBtn.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
    }
    
    @objc func btnClick() {
        QToast(message: "未登录不支持个性化内容推荐，如需体验该服务，请登录APP")
    }
}

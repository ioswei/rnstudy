//
//  SettingDisclosureCell.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/3/30.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import SnapKit
import SwifterSwift
import Then


class SettingDisclosureCell: UITableViewCell {

    let seperator = UIView()

    let titleLabel = UILabel().then { (label) in
        label.font = .xRegular(14)
        label.textColor = .black
        label.textAlignment = .center
    }

    let descLabel = UILabel().then { (label) in
        label.font = .xRegular(12)
        label.textColor = .x999999
        label.textAlignment = .right
    }
    
    let disclosure = UIImageView(image: R.image.ic_setting_arrow())

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.selectionStyle = .none
        self.viewLayout()
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    func viewLayout() {
        self.seperator.backgroundColor = UIColor(hex: 0xF0F0F0)!
        self.contentView.addSubviews([self.titleLabel, self.disclosure, self.seperator, descLabel])
        self.titleLabel.snp.makeConstraints { (maker) in
            maker.leading.equalToSuperview().offset(16)
            maker.centerY.equalToSuperview()
        }

        self.disclosure.snp.makeConstraints { (maker) in
            maker.trailing.equalToSuperview().offset(-16)
            maker.centerY.equalToSuperview()
        }

        self.seperator.snp.makeConstraints { (maker) in
            maker.leading.equalToSuperview().offset(16)
            maker.trailing.equalToSuperview().offset(-16)
            maker.bottom.equalToSuperview()
            maker.height.equalTo(0.5)
        }
        
        descLabel.snp.makeConstraints { make in
            make.centerY.equalToSuperview()
            make.right.equalToSuperview().inset(30)
        }
        
    }

}

class SettingDisclosureSubtitleCell: SettingDisclosureCell {
    
    let subtitleLabel = UILabel().then { label in
        label.font = .xRegular(10)
        label.textColor = .x7A7A7A
    }
    let actionLabel = UILabel().then { label in
        label.font = .xRegular(14)
        label.textColor = .x333333
    }
    
    override func viewLayout() {
        super.viewLayout()
        self.titleLabel.snp.remakeConstraints { make in
            make.leading.equalToSuperview().offset(16)
            make.top.equalToSuperview().offset(10)
        }
        self.contentView.addSubviews([self.subtitleLabel, self.actionLabel])
        self.subtitleLabel.snp.makeConstraints { make in
            make.left.equalTo(self.titleLabel)
            make.top.equalTo(self.titleLabel.snp.bottom).offset(2)
        }
        self.actionLabel.snp.makeConstraints { make in
            make.centerY.equalTo(self.disclosure)
            make.right.equalTo(self.disclosure.snp.left).offset(-4)
        }
    }
    
}


class SettingPersionalDataSubtitleCell: SettingDisclosureCell {

    let subtitleLabel = UILabel().then { label in
        label.font = .xRegular(14)
        label.numberOfLines = 0
        label.textAlignment = .justified
        label.lineBreakMode = .byTruncatingTail
        label.textColor = .x333333
    }
    override func viewLayout() {
        super.viewLayout()
        self.titleLabel.numberOfLines = 2
        self.disclosure.isHidden = true
        self.titleLabel.snp.remakeConstraints { make in
            make.leading.equalToSuperview().offset(16)
            make.top.equalToSuperview().offset(19)
        }
        self.contentView.addSubview(self.subtitleLabel)
        self.subtitleLabel.snp.makeConstraints { make in
            make.left.equalTo(104)
            make.right.equalTo(-16)
            make.top.equalTo(19)
            make.bottom.equalTo(-19)
        }
    }
    var isDownLoad: Bool = false {
        didSet {
            self.titleLabel.snp.remakeConstraints { make in
                make.leading.equalToSuperview().offset(16)
                make.top.equalToSuperview().offset(10)
            }
            self.subtitleLabel.snp.remakeConstraints { make in
                make.left.equalTo(104)
                make.right.equalTo(-16)
                make.top.equalTo(10)
                make.bottom.equalTo(-10)
            }
        }
    }
}


class SettingPersonalDownloadTopCell: SettingDisclosureCell {
    override func viewLayout() {
        super.viewLayout()
        self.titleLabel.numberOfLines = 0
        self.disclosure.isHidden = true
        self.backgroundColor = UIColor(hex: 0xD7A462)!.withAlphaComponent(0.2)
        self.titleLabel.textColor = UIColor(hex: 0xD7A462)!
        self.titleLabel.font = .xRegular(14)
        self.titleLabel.text = "您的信息将生成为一张图片，支持保存至相册。如需复制您的具体信息，可在个人资料页、当前设备信息页长按进行复制。"
        self.titleLabel.si.lineHeight(20, .justified, lineBreakMode: .byTruncatingTail)
        self.titleLabel.snp.remakeConstraints { make in
            make.leading.equalToSuperview().offset(16)
            make.right.equalToSuperview().offset(-16)
            make.top.equalToSuperview().offset(12)
            make.bottom.equalTo(-12)
        }
    }
}

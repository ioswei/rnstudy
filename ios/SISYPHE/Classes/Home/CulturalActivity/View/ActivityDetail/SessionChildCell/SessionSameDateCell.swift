//
//  SessionSameDateCell.swift
//  SISYPHE
//
//  Created by awl on 2023/6/13.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import SiSYPHEUIKit
import UIKit

class SessionSameDateCell: UICollectionViewCell {
    var sessionModal: ActivitySessionModel = ActivitySessionModel() {
        didSet {
            if sessionModal.stationName.isEmpty {
                stationOrAddressNameLabel.text = sessionModal.addressDetail
            } else {
                stationOrAddressNameLabel.text = sessionModal.stationName
            }

            dateTimeLabel.text = sessionModal.dateTimeString

            // 设置样式
            self.stateLabel.isHidden = true
            if sessionModal.activityStatus == .end {
                self.stateLabel.isHidden = false
            }

            // 设置边框
            if sessionModal.isSelect {
                stationOrAddressNameLabel.textColor = .color_text_icon_brand_primary
                self.contentView.backgroundColor = .color_background_brand_primary_1
                self.contentView.layer.borderWidth = 1
                self.contentView.layer.borderColor = UIColor.color_line_brand_primary.cgColor
            } else {
                stationOrAddressNameLabel.textColor = .color_text_icon_black_1
                self.contentView.backgroundColor = .white
                self.contentView.layer.borderWidth = 1
                self.contentView.layer.borderColor = UIColor.color_line_gray_1.cgColor
            }
        }
    }

    lazy var stationOrAddressNameLabel = UILabel().then { label in
        label.font = .xMedium(14)
        label.textAlignment = .left
        label.textColor = .black
    }

    lazy var dateTimeLabel = UILabel().then { label in
        label.font = .xLight(10)
        label.textAlignment = .left
        label.textColor = .color_text_icon_black_4
    }

    lazy var stationNameLabel = UILabel().then { label in
        label.font = .xRegular(10)
        label.textAlignment = .center
        label.textColor = .x7A7A7A
    }

    lazy var stateLabel = UILabel().then { label in
        label.text = "已结束"
        label.font = .xRegular(10)
        label.textAlignment = .center
        label.textColor = .color_text_icon_black_4
        label.cornerRadius = 2.0
        label.backgroundColor = .color_background_gray_1
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        contentView.backgroundColor = UIColor.adapterColor("#F5F5F5")
        contentView.cornerRadius = 4.0
        layoutView()
    }

    func layoutView() {
        contentView.addSubview(stationOrAddressNameLabel)
        contentView.addSubview(dateTimeLabel)
        contentView.addSubview(stationNameLabel)
        addSubview(stateLabel)

        stationOrAddressNameLabel.snp.makeConstraints { make in
            make.top.equalTo(8)
            make.centerX.equalToSuperview()
            make.left.equalToSuperview().offset(SpacingMacro.spacing_xs)
            make.right.equalToSuperview().offset(-SpacingMacro.spacing_xs)
        }

        dateTimeLabel.snp.makeConstraints { make in
            make.top.equalTo(stationOrAddressNameLabel.snp.bottom).offset(2)
            make.left.equalToSuperview().offset(SpacingMacro.spacing_xs)
            make.right.equalToSuperview().offset(-SpacingMacro.spacing_xs)
        }

        stationNameLabel.snp.makeConstraints { make in
            make.top.equalTo(dateTimeLabel.snp.bottom).offset(4)
            make.left.right.centerX.equalTo(stationOrAddressNameLabel)
        }

        stateLabel.snp.makeConstraints { make in
            make.width.equalTo(34)
            make.height.equalTo(16)
            make.top.equalToSuperview().offset(-8)
            make.right.equalToSuperview()
        }
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}

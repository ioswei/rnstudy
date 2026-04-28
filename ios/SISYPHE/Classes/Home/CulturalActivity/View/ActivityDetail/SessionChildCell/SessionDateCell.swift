//
//  SessionDateCell.swift
//  SISYPHE
//
//  Created by awl on 2023/6/13.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import SiSYPHEUIKit
import UIKit

class SessionDateCell: UICollectionViewCell {
    var sessionModal: ActivitySessionModel = ActivitySessionModel() {
        didSet {
            if let dateString = sessionModal.activityStartTime.dateTimeIOS15_4?.si.stringIOS15_4(withFormat: "MM/dd") {
                cityAndDateLabel.text = sessionModal.areaCity + " · " + dateString
            } else {
                cityAndDateLabel.text = sessionModal.areaCity
            }
            adressLabel.text = sessionModal.stationName.count > 0 ? sessionModal.stationName : sessionModal.addressDetail

            self.stateLabel.isHidden = sessionModal.activityStatus != .end

            if sessionModal.isSelect {
                cityAndDateLabel.textColor = .color_text_icon_brand_primary
                self.contentView.backgroundColor = .color_background_brand_primary_1
                self.contentView.layer.borderWidth = 1
                self.contentView.layer.borderColor = UIColor.color_line_brand_primary.cgColor
            } else {
                cityAndDateLabel.textColor = .color_text_icon_black_1
                self.contentView.backgroundColor = .white
                self.contentView.layer.borderWidth = 1
                self.contentView.layer.borderColor = UIColor.color_line_gray_1.cgColor
            }
        }
    }

    lazy var cityAndDateLabel = UILabel().then { label in
        label.font = .xMedium(14)
        label.textAlignment = .left
        label.textColor = .black
    }

    lazy var adressLabel = UILabel().then { label in
        label.font = .xLight(10)
        label.textAlignment = .left
        label.textColor = .color_text_icon_black_4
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
        contentView.backgroundColor = .white
        contentView.cornerRadius = 4.0
        layoutView()
    }

    /// 动态调整城市与arrow间距，以及处理超长城市字段
    func setCityTitle(title: String) {
        var string: String = ""
        if title.count >= 4 { // 字符串大于3，用省略号
            // 截取字符串
            let index0 = title.index(title.startIndex, offsetBy: 0)
            let index3 = title.index(title.startIndex, offsetBy: 2)
            string = String(title[index0 ... index3])
            // 拼接省略号
            string.append("...")
        } else { // 字符串小于4拼接空格，以便于适应间距
            string = String(title)
            for _ in title.count ... 3 {
                string.append(" ")
            }
        }
        cityAndDateLabel.text = string
    }

    func layoutView() {
        contentView.addSubview(cityAndDateLabel)
        contentView.addSubview(adressLabel)
        addSubview(stateLabel)

        cityAndDateLabel.snp.makeConstraints { make in
            make.top.equalTo(8)
            make.centerX.equalToSuperview()
            make.left.equalTo(8)
            make.right.equalTo(-8)
        }

        adressLabel.snp.makeConstraints { make in
            make.top.equalTo(cityAndDateLabel.snp.bottom).offset(SpacingMacro.spacing_xxs)
            make.left.equalTo(cityAndDateLabel)
            make.right.equalTo(cityAndDateLabel)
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

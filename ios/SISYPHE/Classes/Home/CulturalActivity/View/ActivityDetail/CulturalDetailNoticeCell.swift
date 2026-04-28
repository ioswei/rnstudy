//
//  CulturalDetailNoticeCell.swift
//  SISYPHE
//
//  Created by Link on 2021/9/1.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import class SiSYPHEBase.BaseCell
import struct SiSYPHEUIKit.SpacingMacro
import UIKit

class CulturalDetailNoticeCell: BaseCell {
    var noticeLabel = UILabel().then { label in
        label.font = .xLight(14)
        label.textColor = .x333333
        label.numberOfLines = 0
//        label.text = "报名参与活动，活动当天按排序顺序核对报名信息【签名券】；先发【内场座位区-签名券】，领完即开始领取【站位区-签名券】，至书籍售罄为止。 \n\n文化活动用户协议信息请点击此处查看"
    }

    var titleLabel = UILabel().then { titleLabel in
        titleLabel.font = .sBold16
        titleLabel.textColor = .x333333
        titleLabel.text = "报名须知"
    }

    var agreementButton = UIButton().then { button in
        button.qk.setProperty(font: .xLight(14), title: "《文化活动用户协议信息》", fontColor: .color_text_icon_brand_primary)
    }

    override func mounted() {
        self.backgroundColor = .white
        Tracker.track(event: SysAnalyticsExposureName.xxfactivity_detail_explod_agreement.rawValue)
    }

    override func viewLayout() {
        backgroundColor = .color_background_gray_1
        let groupView = UIView()
        groupView.backgroundColor = .white
        groupView.layer.cornerRadius = 4
        groupView.clipsToBounds = true

        contentView.addSubview(groupView)
        groupView.snp.makeConstraints { make in
            make.top.equalToSuperview().offset(SpacingMacro.spacing_s)
            make.left.equalToSuperview().offset(SpacingMacro.spacing_s)
            make.right.equalToSuperview().offset(-SpacingMacro.spacing_s)
            make.bottom.equalToSuperview()
        }

        // 标题
        groupView.addSubview(titleLabel)
        titleLabel.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(SpacingMacro.spacing_s)
            make.top.equalToSuperview().offset(SpacingMacro.spacing_s)
        }

        groupView.addSubview(noticeLabel)
        noticeLabel.snp.makeConstraints { make in
            make.left.equalTo(17)
            make.top.equalToSuperview().offset(47)
            make.right.equalTo(contentView).offset(-15)
//            make.bottom.equalTo(contentView).offset(-22)
        }

        groupView.addSubview(agreementButton)
        agreementButton.snp.makeConstraints { make in
            make.left.equalTo(SpacingMacro.spacing_s)
            make.top.equalTo(noticeLabel.snp.bottom).offset(SpacingMacro.spacing_xs)
            make.height.equalTo(25)
            make.bottom.equalTo(contentView).offset(-SpacingMacro.spacing_s)
        }
    }
}

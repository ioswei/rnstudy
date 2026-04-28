//
//  CouponGiftRecordSharePopView.swift
//  SISYPHE
//
//  Created by blank on 2024/3/18.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class CouponGiftRecordSharePopView: QModalView {
    var shareModel: CouponGiftRecordModel = CouponGiftRecordModel()

    /// 分享
    var shareBlock: ((CouponGiftRecordModel) -> Void)?

    @objc func wxClickAction() {
        shareBlock?(shareModel)
        self.dismiss()
    }

    @objc func linkClickAction() {
        UIPasteboard.general.string = shareModel.shareLink
        QToast(message: "复制成功\n去发送给对方即可")
        self.dismiss()
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        backgroundColor = .xBlack(0.5)
        backViewHeight = 172
        titleLabel.isHidden = false
        titleLabel.qk.setProperty(font: .xRegular(14), title: "将优惠券赠送链接发送给好友", fontColor: .black)
        titleLabel.snp.remakeConstraints { maker in
            maker.leading.trailing.equalToSuperview()
            maker.top.equalTo(12)
            maker.height.equalTo(22)
        }

        let wxIconButton = ShareIconTitleView()
        wxIconButton.iconImageView.image = UIImage(named: "weChat")
        wxIconButton.textLabel.text = "微信好友"
        backView.addSubview(wxIconButton)
        wxIconButton.snp.makeConstraints { make in
            make.left.equalTo(101.fit)
            make.top.equalTo(50.fit)
            make.width.equalTo(54.fit)
            make.height.equalTo(80.fit)
        }
        wxIconButton.addTarget(self, action: #selector(wxClickAction), for: .touchUpInside)

        let linkButton = ShareIconTitleView()
        linkButton.iconImageView.image = UIImage(named: "shareLink")
        linkButton.textLabel.text = "复制链接"
        backView.addSubview(linkButton)
        linkButton.snp.makeConstraints { make in
            make.right.equalTo(-101.fit)
            make.top.equalTo(50.fit)
            make.width.equalTo(54.fit)
            make.height.equalTo(80.fit)
        }
        linkButton.addTarget(self, action: #selector(linkClickAction), for: .touchUpInside)
    }
}

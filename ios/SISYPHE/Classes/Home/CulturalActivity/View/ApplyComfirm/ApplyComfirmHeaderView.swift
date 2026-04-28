//
//  ApplyComfirmHeaderView.swift
//  SISYPHE
//
//  Created by Link on 2021/9/6.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

import typealias SiSYPHEBase.Function
import typealias SiSYPHEBase.FunctionParam
import let SiSYPHEBase.QWidthScreen
import struct SiSYPHEUIKit.SpacingMacro

class ApplyComfirmHeaderCell: UITableViewCell {
    /// 离活动地址的距离
    var distance: String?

    /// 基本信息
    var infoModal: CulturalActivityModal? {
        didSet {
            activityTitleLabel.text = infoModal?.activityName
            activityTitleLabel.sizeToFit()

            // 活动时间,格式2021.10.26（周六）14:30 - 16:30
            if let startTime = infoModal?.activityStartTime.dateTimeIOS15_4?.si.stringIOS15_4(
                withFormat: "yyyy.MM.dd（EE）HH:mm"),
                let endTime = infoModal?.activityEndTime.dateTimeIOS15_4?.si.stringIOS15_4(
                    withFormat: "HH:mm") {
                activityTimeLabel.text = startTime + " - " + endTime
            }

            if let distance = distance,
               let infoModal = infoModal {
                activityLocationLabel.text = "距您" + distance + " · " + infoModal.addressDetail
            } else {
                activityLocationLabel.text = infoModal?.addressDetail
            }

            noticeLabel.text = infoModal?.applyInstructions

            stationNameLabel.text = infoModal?.stationName

            if let stationName = infoModal?.stationName, stationName.count > 0 {
                stationNameLabel.isHidden = false
            } else {
                stationNameLabel.isHidden = true
            }

            layoutIfNeeded()
        }
    }

    /// 活动标题
    lazy var activityTitleLabel = UILabel().then { label in
        label.font = .sBold(20)
        label.textColor = .white
        label.numberOfLines = 2
    }

    /// 活动时间
    lazy var activityTimeLabel = UILabel().then { label in
        label.font = .xRegular(14)
        label.textColor = .white
    }

    lazy var stationNameLabel = UILabel().then { label in
        label.font = .xRegular(14)
        label.textColor = .color_text_icon_white_1
    }

    /// 活动地点
    lazy var activityLocationLabel = UILabel().then { label in
        label.font = .xRegular(14)
        label.textColor = .color_text_icon_white_3
        label.numberOfLines = 0
    }

    /// 顶部信息背景图
    lazy var topInfoBackImage = UIImageView().then { imageView in
        imageView.image = R.image.function_graph_bg()
        imageView.alpha = 0.03
    }

    lazy var noticeTitleLabel = UILabel().then { label in
        label.font = .xMedium(18)
        label.textColor = .color_text_icon_black_1
        label.text = "报名须知"
    }

    lazy var noticeLabel = UILabel().then { label in
        label.font = .xLight(14)
        label.textColor = .x333333
        label.numberOfLines = 0
        //        label.text = "报名参与活动，活动当天按排序顺序核对报名信息【签名券】；先发【内场座位区-签名券】，领完即开始领取【站位区-签名券】，至书籍售罄为止。"
    }

    lazy var agreementButton = UIButton().then { button in
        button.qk.setProperty(font: .xLight(14), title: "《文化活动用户协议信息》", fontColor: .color_text_icon_brand_primary)
    }

    let containerView = UIView()

    var topContentView = UIView()

    override var frame: CGRect {
        didSet {
            containerView.roundCorners([.topLeft, .topRight], radius: 8)
        }
    }

    func layoutView() {
        backgroundColor = .color_line_brand_primary
        contentView.addSubview(topInfoBackImage)
        contentView.addSubview(containerView)

        topInfoBackImage.snp.makeConstraints { make in
            make.top.left.right.equalToSuperview()
            make.bottom.equalTo(containerView.snp.top)
        }

        let stackView = UIStackView(arrangedSubviews: [stationNameLabel, activityLocationLabel], axis: .vertical, spacing: SpacingMacro.spacing_xxs, distribution: .fillProportionally)

        stationNameLabel.snp.makeConstraints { make in
            make.height.lessThanOrEqualTo(20)
        }

        activityLocationLabel.snp.makeConstraints { make in
            make.height.greaterThanOrEqualTo(18)
        }

        let topContentView = UIStackView(arrangedSubviews: [activityTitleLabel, activityTimeLabel, stackView], axis: .vertical, spacing: SpacingMacro.spacing_s)
        topContentView.distribution = .fillProportionally
        contentView.addSubview(topContentView)

        topContentView.snp.makeConstraints { make in
            make.top.equalToSuperview().offset((UIWindow.key?.safeAreaInsets.top ?? 0) + 44 + 16)
            make.left.equalToSuperview().offset(SpacingMacro.spacing_m)
            make.right.equalToSuperview().offset(-SpacingMacro.spacing_m)
            make.bottom.equalTo(containerView.snp.top).offset(-SpacingMacro.spacing_m)
        }

        activityTimeLabel.snp.makeConstraints { make in
            make.height.equalTo(20)
        }

        containerView.backgroundColor = .color_background_gray_1

        containerView.snp.makeConstraints { make in
            make.top.equalTo(topInfoBackImage.snp.bottom)
            make.height.greaterThanOrEqualTo(0)
            make.left.right.bottom.equalToSuperview()
        }

        // 报名须知标题
        containerView.addSubview(noticeTitleLabel)
        noticeTitleLabel.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(SpacingMacro.spacing_s)
            make.top.equalToSuperview().offset(SpacingMacro.spacing_m)
            make.height.equalTo(26)
        }

        containerView.addSubview(noticeLabel)
        noticeLabel.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(SpacingMacro.spacing_s)
            make.top.equalTo(noticeTitleLabel.snp.bottom).offset(SpacingMacro.spacing_xs)
            make.right.equalTo(self).offset(-SpacingMacro.spacing_m)
        }

        containerView.addSubview(agreementButton)
        agreementButton.snp.makeConstraints { make in
            make.left.equalTo(SpacingMacro.spacing_s)
            make.top.equalTo(noticeLabel.snp.bottom).offset(SpacingMacro.spacing_xs)
            make.height.equalTo(25)
            make.bottom.equalToSuperview()
        }

        agreementButton.rx.tap.subscribe(onNext: { _ in
            let vc = QWebVC()
            vc.urlString = QWebUrl.culturalActivitiesAgreement
            vc.naviTitle = "西西弗文化活动用户协议"
            QLink.link(vc, true)

            Tracker.track(event: SysAnalyticsCulturalActivitiesEventName.xxfactivity_detail_agreement.rawValue)
        }).disposed(by: rx.disposeBag)
    }

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        selectionStyle = .none
        layoutView()
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}

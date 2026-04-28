//
//  CulturalDetailInfoCell.swift
//  SISYPHE
//
//  Created by Link on 2021/9/1.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import class SiSYPHEBase.BaseCell
import let SiSYPHEBase.QWidthScreen
import SiSYPHEUIKit
import SwifterSwift
import UIKit

class CulturalDetailInfoCell: BaseCell {
    var infoModal: CulturalActivityModal? {
        didSet {
            if let infoModal = infoModal {
                // 活动时间
                let startDate = infoModal.activityStartTime.dateTimeIOS15_4
                if let year = startDate?.si.stringIOS15_4(
                    withFormat: "yyyy.MM.dd"),
                    let endTime = infoModal.activityEndTime.dateTimeIOS15_4?.si.stringIOS15_4(withFormat: "HH:mm"),
                    let startTime = startDate?.si.stringIOS15_4(withFormat: "HH:mm") {
                    let weekDay = "（\(infoModal.activityStartTime.weekDayStr)）"
                    activityTimeLabel.text = year + weekDay + startTime + " - " + endTime
                }
                stationNameLabel.text = infoModal.stationName
                stationNameLabel.isHidden = infoModal.stationName.isEmpty
                if let distance = distance {
                    activityLocationLabel.text = "距您" + distance + " · " + infoModal.addressDetail
                } else {
                    activityLocationLabel.text = infoModal.addressDetail
                }
                parentTableView?.beginUpdates()
                parentTableView?.endUpdates()
            }
        }
    }

    // 分割线
    lazy var lineView = UIView().then { line in
        line.backgroundColor = .xE6E6E6
    }

    // 导航点击事件按钮

    lazy var navigateButton: UIButton = {
        let button = UIButton()
        return button
    }()

    // 活动时间
    lazy var activityTimeLabel = UILabel().then { label in
        label.font = .xRegular(14.fit)
        label.textColor = .black
    }

    // 站点名称
    lazy var stationNameLabel = UILabel().then { label in
        label.font = .xRegular(14.fit)
        label.textColor = .black
        label.text = "重庆万象城店"
    }

    // 距离
    lazy var distanceLabel = UILabel().then { label in
        label.font = .xRegular(10)
        label.textColor = .color_text_icon_black_4
        label.text = "导航"
        label.textAlignment = .center
    }

    var distance: String? {
        didSet {
            if let distance = distance,
               let infoModal = infoModal {
                activityLocationLabel.text = "距您" + distance + " · " + infoModal.addressDetail
                parentTableView?.beginUpdates()
                parentTableView?.endUpdates()
            }
        }
    }

    lazy var navigateIcon = UIImageView(frame: CGRect(x: QWidthScreen - 55, y: 75, width: 32, height: 32))

    // 活动地点
    lazy var activityLocationLabel = UILabel().then { label in
        label.font = .xRegular(12)
        label.textColor = .color_text_icon_black_3
        label.numberOfLines = 0
    }

    override func layoutSubviews() {
        super.layoutSubviews()
        self.navigateButton.si.imagePosition(at: .top, space: 2)
    }

    override func mounted() {
        backgroundColor = .white
    }

    override func viewLayout() {
        backgroundColor = .color_background_gray_1
        let backgroundView = UIView()
        backgroundView.backgroundColor = .white

        backgroundView.clipsToBounds = true
        backgroundView.layer.cornerRadius = 4
        backgroundView.layer.maskedCorners = [.layerMaxXMaxYCorner, .layerMinXMaxYCorner]

        self.contentView.addSubview(backgroundView)
        backgroundView.snp.makeConstraints { make in
            make.top.equalToSuperview()
            make.left.equalToSuperview().offset(SpacingMacro.spacing_s)
            make.right.equalToSuperview().offset(-SpacingMacro.spacing_s)
            make.bottom.equalToSuperview()
        }

        let iconBgView = UIView()
        iconBgView.backgroundColor = .color_background_gray_1
        iconBgView.cornerRadius = 12
        contentView.addSubview(iconBgView)

        iconBgView.snp.makeConstraints { make in
            make.right.equalTo(contentView).offset(-SpacingMacro.spacing_s * 2)
            make.width.height.equalTo(24)
        }

        iconBgView.addSubview(navigateIcon)
        navigateIcon.image = .kitIcon(.navigation_line)
        navigateIcon.contentMode = .scaleAspectFit
        navigateIcon.snp.makeConstraints { make in
            make.center.equalToSuperview()
            make.width.height.equalTo(16)
        }

        let locationView = UIStackView(arrangedSubviews: [stationNameLabel, activityLocationLabel], axis: .vertical, spacing: SpacingMacro.spacing_xxxs)
        locationView.alignment = .fill

        let navigationView = UIStackView(arrangedSubviews: [iconBgView, distanceLabel], axis: .vertical, spacing: 2)
        navigationView.alignment = .fill

        let bottomContainerView = UIStackView(arrangedSubviews: [locationView, navigationView], axis: .horizontal, spacing: 16)
        bottomContainerView.alignment = .top  // 设置顶部对齐

        // 加载UI
        backgroundView.addSubviews([
            self.activityTimeLabel, bottomContainerView,
        ])

        activityTimeLabel.snp.makeConstraints { make in
            make.top.equalToSuperview()
            make.left.equalToSuperview().offset(SpacingMacro.spacing_s)
            make.height.equalTo(20)
            make.right.equalToSuperview().offset(-SpacingMacro.spacing_s)
        }

        bottomContainerView.snp.makeConstraints { make in
            make.top.equalTo(activityTimeLabel.snp.bottom).offset(SpacingMacro.spacing_s)
            make.left.equalToSuperview().offset(SpacingMacro.spacing_s)
            make.right.equalToSuperview().offset(-SpacingMacro.spacing_s)
            make.bottom.equalToSuperview().offset(-SpacingMacro.spacing_m)
        }
    }
}

extension UIView {
    func parentView<T: UIView>(of type: T.Type) -> T? {
        guard let view = superview else {
            return nil
        }
        return (view as? T) ?? view.parentView(of: T.self)
    }
}

extension UITableViewCell {
    weak var parentTableView: UITableView? {
        parentView(of: UITableView.self)
    }
}

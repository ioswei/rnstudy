//
//  IntegralOrderDetailLogisticsCell.swift
//  SISYPHE
//
//  Created by blank on 2024/7/29.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import SnapKit
import Then
import UIKit
import SiSYPHEUIKit

class IntegralOrderDetailLogisticsCell: UITableViewCell {
    var model: DeliveryDetailsRunningWaterDTO = DeliveryDetailsRunningWaterDTO() {
        didSet {
            timeLabel.text = model.time
//            timeLabel.text = model.time.dateTimeIOS15_4?.si.stringIOS15_4(withFormat: "yyyy年MM月dd日 HH:mm:ss")
            stateLabel.text = model.content

            if model.isLogisticsInfo == true { // 有物流
                stateIMG.image = R.image.ic_order_logistics()

            } else {
                if model.deliveryType == .TASK_CREATE_SUCCESS {
                    stateIMG.image = R.image.ic_order_logistics_delivery()

                } else if model.deliveryType == .STORED {
                    stateIMG.image = R.image.ic_order_logistics_delivery()

                } else if model.deliveryType == .INVALID_ING {
                    stateIMG.image = R.image.ic_order_logistics_create()
                } else if model.deliveryType == .INVALID_SUCCESS_USER || model.deliveryType == .INVALID_SUCCESS_SYSTEM {
                    stateIMG.image = R.image.ic_order_logistics_sucess()
                } else if model.deliveryType == .INVALID_FAIL {
                    stateIMG.image = R.image.ic_order_logistics_fail()
                } else if model.deliveryType == .CREATE_ORDER {
                    stateIMG.image = R.image.ic_order_logistics_create()
                }
            }
        }
    }

    let currentBGView = UIView().then { view in
        view.backgroundColor = .xF0F0F0
        view.cornerRadius = 32.sfit/2
    }

    let stateIMG = UIImageView(image: R.image.ic_order_logistics_delivery())

    let stateLabel = UILabel().then { label in
        label.font = .font_body_03_400()
        label.textColor = .color_text_icon_black_1
        label.text = ""
    }

    let timeLabel = UILabel().then { label in
        label.font = .font_body_03_400()
        label.textColor = .color_text_icon_black_4
        //        label.text = "2021-12-01 14:25:20"
        label.text = ""
    }

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        selectionStyle = .none

        let arrow = UIImageView(image: UIImage.kitIcon(.arrow_right))
        contentView.addSubviews([currentBGView, stateLabel,
                                 timeLabel, arrow])
        currentBGView.addSubview(stateIMG)

        currentBGView.snp.makeConstraints { make in
            make.left.equalTo(SpacingMacro.spacing_m)
            make.top.equalTo(14.sfit)
            make.bottom.equalTo(-14.sfit)
            make.width.height.equalTo(32.sfit)
        }

        stateIMG.snp.makeConstraints { make in
            make.center.equalToSuperview()
        }

        arrow.snp.makeConstraints { make in
            make.centerY.equalTo(currentBGView)
            make.right.equalToSuperview().offset(-SpacingMacro.spacing_m)
            make.width.height.equalTo(16.sfit)
        }

        stateLabel.snp.makeConstraints { make in
            make.top.equalTo(SpacingMacro.spacing_xs)
            make.left.equalTo(currentBGView.snp.right).offset(SpacingMacro.spacing_s)
            make.right.equalTo(arrow.snp.left).offset(-5)
            make.height.equalTo(22.sfit)
        }

        timeLabel.snp.makeConstraints { make in
            make.bottom.equalTo(-SpacingMacro.spacing_xs)
            make.left.right.equalTo(stateLabel)
            make.height.equalTo(18.sfit)
        }
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}

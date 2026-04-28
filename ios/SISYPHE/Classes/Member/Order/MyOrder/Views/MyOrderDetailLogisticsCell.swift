//
//  OrderDetailLogisticsCell.swift
//  SISYPHE
//
//  Created by AWL on 2021/11/23.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//  物流cell

import UIKit
import SnapKit
import Then
import let SiSYPHEBase.kMargin

class MyOrderDetailLogisticsCell: UITableViewCell {

    var model: DeliveryDetailsRunningWaterDTO = DeliveryDetailsRunningWaterDTO() {
        didSet {

            self.timeLabel.text = model.time.dateTimeIOS15_4?.si.stringIOS15_4(withFormat: "yyyy年MM月dd日 HH:mm:ss")
            self.stateLabel.text = model.content

            if model.isLogisticsInfo == true {//有物流
                self.stateIMG.image = R.image.ic_order_logistics()

            } else {

                if model.deliveryType == .TASK_CREATE_SUCCESS {
                    self.stateIMG.image = R.image.ic_order_logistics_delivery()

                } else if model.deliveryType == .STORED {
                    self.stateIMG.image = R.image.ic_order_logistics_delivery()

                } else if model.deliveryType == .INVALID_ING {
                    self.stateIMG.image = R.image.ic_order_logistics_create()
                } else if model.deliveryType == .INVALID_SUCCESS_USER || model.deliveryType == .INVALID_SUCCESS_SYSTEM {
                    self.stateIMG.image = R.image.ic_order_logistics_sucess()
                } else if model.deliveryType == .INVALID_FAIL {
                    self.stateIMG.image = R.image.ic_order_logistics_fail()
                } else if model.deliveryType == .CREATE_ORDER {
                    self.stateIMG.image = R.image.ic_order_logistics_create()
                }

            }
        }
    }

    let currentBGView = UIView().then { view in
        view.backgroundColor = .xF0F0F0
        view.cornerRadius = 17
    }

    let stateIMG = UIImageView(image: R.image.ic_order_logistics_delivery())

    let stateLabel = UILabel().then { label in
        label.font = .xRegular(14)
        label.textColor = .black
//        label.text = "下单成功"
        label.text = ""
    }

    let timeLabel = UILabel().then { label in
        label.font = .xRegular(12)
        label.textColor = .x7A7A7A
//        label.text = "2021-12-01 14:25:20"
        label.text = ""
    }

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.selectionStyle = .none

        let arrow = UIImageView(image: R.image.ic_more_gray())
        self.contentView.addSubviews([self.currentBGView ,self.stateLabel,
                                      self.timeLabel,arrow])
        self.currentBGView.addSubview(self.stateIMG)

        self.currentBGView.snp.makeConstraints { make in
            make.left.equalTo(kMargin)
            make.top.equalTo(15)
            make.bottom.equalTo(-15)
            make.width.height.equalTo(34)
        }

        stateIMG.snp.makeConstraints { make in
            make.center.equalToSuperview()
        }

        arrow.snp.makeConstraints { make in
            make.centerY.equalTo(currentBGView)
            make.right.equalToSuperview().offset(-16)
            make.width.height.equalTo(15)
        }

        stateLabel.snp.makeConstraints { make in
            make.top.equalTo(currentBGView).offset(-4)
            make.left.equalTo(currentBGView.snp.right).offset(8)
            make.right.equalTo(arrow.snp.left).offset(-5)

        }

        timeLabel.snp.makeConstraints { make in
            make.bottom.equalTo(currentBGView).offset(4)
            make.left.right.equalTo(stateLabel)
        }

    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }


}

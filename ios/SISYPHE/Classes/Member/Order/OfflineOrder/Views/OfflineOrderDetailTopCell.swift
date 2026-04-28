//
//  OfflineOrderDetailTopCell.swift
//  SISYPHE
//
//  Created by Link on 2023/2/24.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//


import var SiSYPHEBase.NavBarHeight
import UIKit

class OfflineOrderDetailTopCell: UITableViewCell {
    
    var model: OfflineOrderModel = OfflineOrderModel() {
        didSet {
            state(model)
        }
    }

    let titleLabel = UILabel().then { label in
        label.font = .xMedium(20)
        label.textColor = .white
        label.textAlignment = .left
    }

    let backGroundIMG = UIImageView().then { imageView in
        imageView.contentMode = .scaleAspectFill
        imageView.clipsToBounds = true
    }

    let detailLabel = UILabel().then { label in
        label.font = .xLight(12)
        label.textColor = .white
        label.textAlignment = .left
        label.numberOfLines = 0
    }

    func viewLayout() {
        selectionStyle = .none

        contentView.addSubview(backGroundIMG)
        contentView.addSubview(titleLabel)
        titleLabel.snp.makeConstraints { maker in
            maker.top.equalToSuperview().offset(NavBarHeight + 8)
            maker.height.equalTo(28)
            maker.leading.equalToSuperview().offset(16)
            maker.trailing.equalToSuperview().offset(-16)
        }
        contentView.addSubviews([detailLabel])
    }

    func state(_ order: OfflineOrderModel) {
        detailLabel.isHidden = false
        // 处理颜色
        if order.orderStatus == .WAIT_DELIVER {
            backGroundIMG.backgroundColor = .adapterColor("#B8892B")
//            backGroundIMG.image = R.image.ic_orderdetail_bg_yellow()
        } else {
            backGroundIMG.backgroundColor = .x046626
//            backGroundIMG.image = R.image.ic_orderdetail_bg_blue()
        }

        titleLabel.text = order.orderStatusMark
        detailLabel.text = order.orderStatusFinishedShowMark
        // 处理按钮
        switch order.orderStatus {
        case .WAIT_DELIVER: ////待发货
            detailLabel.snp.remakeConstraints { make in
                make.top.equalTo(titleLabel.snp.bottom).offset(12)
                make.left.right.equalTo(titleLabel)
                make.bottom.equalTo(-10)
            }
        case .TRADE_SUCCEED: /// 交易成功
            detailLabel.isHidden = false
            detailLabel.snp.remakeConstraints { make in
                make.top.equalTo(titleLabel.snp.bottom).offset(12)
                make.left.right.equalTo(titleLabel)
                make.bottom.equalTo(-18)
            }
        default:
            detailLabel.snp.remakeConstraints { make in
                make.top.equalTo(titleLabel.snp.bottom).offset(12)
                make.left.right.equalTo(titleLabel)
                make.bottom.equalTo(-10)
            }
        }
    }

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        selectionStyle = .none
        viewLayout()
    }

    override func layoutSubviews() {
        super.layoutSubviews()
        backGroundIMG.frame = contentView.frame
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}

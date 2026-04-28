//
//  CardDetailCell.swift
//  SISYPHE
//
//  Created by AWL on 2022/4/18.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import let SiSYPHEBase.kMargin
import SnapKit

class CardDetailCell: UITableViewCell {
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        backgroundColor = UIColor.clear
        self.selectionStyle = .none
        self.viewLayout()
    }
    
    func viewLayout() {
        contentView.addSubview(containerView)
        self.containerView.snp.makeConstraints { (maker) in
            maker.left.equalTo(kMargin)
            maker.right.equalTo(-kMargin)
            maker.top.equalToSuperview()
            maker.bottom.equalTo(-12)
        }
        containerView.addSubviews([titleLabel,descriptionLabel,timeLabel,changeMoneyLabel,remainMoneyLabel])
        titleLabel.snp.makeConstraints { make in
            make.left.equalTo(12)
            make.top.equalTo(12)
        }
        changeMoneyLabel.snp.makeConstraints { make in
            make.right.equalTo(-12)
            make.centerY.equalTo(titleLabel)
        }
        descriptionLabel.snp.makeConstraints { make in
            make.left.equalTo(titleLabel)
            make.top.equalTo(titleLabel.snp.bottom).offset(2)
            make.right.equalTo(changeMoneyLabel)
        }
        
        timeLabel.snp.makeConstraints { make in
            make.top.equalTo(descriptionLabel.snp.bottom).offset(4)
            make.left.equalTo(titleLabel)
            make.bottom.equalTo(-12)
        }
        remainMoneyLabel.snp.makeConstraints { make in
            make.right.equalTo(-9)
            make.centerY.equalTo(timeLabel)
        }
        
    }
    var model = CardDetailListModel() {
        didSet {
            
            if model.flowDirection == .FLOW_IN {
                changeMoneyLabel.textColor = UIColor.adapterColor("#048726")
            } else {
                changeMoneyLabel.textColor = .xE91331
            }
            titleLabel.text = model.titleName
            let symbolStr = model.flowDirection == .FLOW_IN ? "+ " : "- "
            changeMoneyLabel.text = symbolStr + model.amount.priceString
            remainMoneyLabel.text = "卡余额: " + model.balance.priceString + " 元"
            timeLabel.text = model.createTime
            let isExternalReasonDispaly = model.jobOperationType == .RECHARGE_ADJUSTMENT_INCREASED || model.jobOperationType == .RECHARGE_ADJUSTMENT_REDUCED || model.jobOperationType == .CONSUME_ADJUSTMENT_INCREASED || model.jobOperationType == .CONSUME_ADJUSTMENT_REDUCED
            if model.externalReasonStr.count > 0 && isExternalReasonDispaly {
                descriptionLabel.isHidden = false
                timeLabel.snp.remakeConstraints { make in
                    make.top.equalTo(descriptionLabel.snp.bottom).offset(4)
                    make.left.equalTo(titleLabel)
                    make.bottom.equalTo(-12)
                }
                descriptionLabel.text = "调整原因：" + model.externalReasonStr
            } else {
                descriptionLabel.isHidden = true
                timeLabel.snp.remakeConstraints { make in
                    make.top.equalTo(titleLabel.snp.bottom).offset(6)
                    make.left.equalTo(titleLabel)
                    make.bottom.equalTo(-12)
                }
            }
        }
    }
    
    // MARK: Properties
    lazy var containerView = UIView().then { (view) in
        view.backgroundColor = .white
        view.cornerRadius = 4
    }
    
    let titleLabel = UILabel().then { label in
        label.text = ""
        label.font = .xMedium(14)
        label.textColor = .x333333
        label.setContentHuggingPriority(.defaultHigh, for: .vertical)
        label.setContentHuggingPriority(.defaultHigh, for: .horizontal)
    }
    
    let descriptionLabel = UILabel().then { label in
        label.text = ""
        label.font = .xRegular(11)
        label.textColor = .x7A7A7A
        label.numberOfLines = 0
    }
    
    let timeLabel = UILabel().then { label in
        label.font = .xRegular(12)
        label.textColor = .x999999
        label.text = ""
    }
    
    let changeMoneyLabel = UILabel().then { label in
        label.text = ""
        label.font = .sBold(16)
        label.textColor = .xE91331
        label.setContentHuggingPriority(.defaultHigh, for: .horizontal)
    }
    
    let remainMoneyLabel = UILabel().then { label in
        label.font = .xRegular(12)
        label.textColor = .x999999
        label.text = ""
    }
    
}

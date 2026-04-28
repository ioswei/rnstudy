//
//  OfflineOrderPayInfoCell.swift
//  SISYPHE
//
//  Created by Link on 2023/2/27.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//
import let SiSYPHEBase.kMargin
import UIKit

class OfflineOrderPayInfoCell: UITableViewCell {

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        contentView.backgroundColor = .white
        selectionStyle = .none
        viewLayout()
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    var model: OfflinePayInfoModel = OfflinePayInfoModel() {
        didSet{
            titleLabel.text = model.name
            desLabel.text = model.cardCode
            let goodPriceStr = "¥ \(model.amount.priceString)"
            let attributedInfo = NSMutableAttributedString(string: goodPriceStr)
            let range = NSRange(location: 0, length: 1)
            attributedInfo.addAttribute(.font, value: UIFont.sMedium12, range: range)
            costLabel.attributedText = attributedInfo
        }
    }
    
    // MARK: - viewLayout
    func viewLayout() {
        contentView.addSubviews([titleLabel, desLabel, costLabel])
        
        titleLabel.snp.makeConstraints { maker in
            maker.left.equalTo(28)
            maker.top.equalTo(0)
            maker.bottom.equalTo(0)
            maker.height.equalTo(26).priority(.high)
        }
        
        desLabel.snp.makeConstraints { make in
            make.left.equalTo(titleLabel.snp.right).offset(12)
            make.centerY.equalTo(titleLabel)
        }
        
        costLabel.snp.makeConstraints { make in
            make.right.equalTo(-kMargin)
            make.centerY.equalTo(titleLabel)
        }
    }
    
    var isLast = false {
        didSet {
            if isLast {
                titleLabel.snp.updateConstraints { maker in
                    maker.bottom.equalTo(-12)
                }
            } else {
                titleLabel.snp.updateConstraints { maker in
                    maker.bottom.equalTo(0)
                }
            }
        }
    }
    
    lazy var titleLabel = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(14), title: "", fontColor: .x999999)
    }
    
    lazy var desLabel = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(14), title: "", fontColor: .x999999)
    }
    
    lazy var costLabel = UILabel().then { label in
        label.qk.setProperty(font: .sMedium14, title: "", fontColor: .x7A7A7A)
    }
}

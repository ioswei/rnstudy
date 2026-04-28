//
//  OfflineOrderCardCell.swift
//  SISYPHE
//
//  Created by Link on 2023/2/27.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class OfflineOrderCardCell: UITableViewCell {
    
    var model: OfflineCardModel = OfflineCardModel() {
        didSet {
            moneyLabel.attributedText = "¥\(model.amount.priceString)".masString(masString: "¥", color: .xC50000, font: .sBold(12))
            cardNoLabel.text = model.cardCode
            countLabel.text = "x\(model.num)"
        }
    }

    lazy var contentBackView = UIView().then { view in
        view.backgroundColor = .xF7F7F7
        view.cornerRadius = 4
    }
    
    lazy var moneyLabel = UILabel().then { label in
        label.qk.setProperty(font: .sBold(14), title: "", fontColor: .xC50000)
    }
    
    lazy var cardNoLabel = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(14), title: "", fontColor: .adapterColor("#1A1F1C"))
    }
    
    lazy var countLabel = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(14), title: "", fontColor: .adapterColor("#1A1F1C"))
    }
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        selectionStyle = .none
        viewLayout()
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    // MARK: - viewLayout

    func viewLayout() {
        contentView.addSubview(contentBackView)
        contentBackView.snp.makeConstraints { make in
            make.left.equalTo(16)
            make.top.equalToSuperview()
            make.right.equalTo(-16)
            make.bottom.equalTo(-8)
            make.height.equalTo(102)
        }
        
        let moneyTitleLabel = UILabel()
        moneyTitleLabel.qk.setProperty(font: .xMedium(13), title: "单卡充值金额", fontColor: .adapterColor("#1A1F1C"))
        contentBackView.addSubviews([moneyTitleLabel, moneyLabel])
        moneyTitleLabel.snp.makeConstraints { make in
            make.left.equalTo(12)
            make.top.equalTo(12)
            make.height.equalTo(22)
        }
        moneyLabel.snp.makeConstraints { make in
            make.right.equalTo(-12)
            make.centerY.equalTo(moneyTitleLabel)
        }
        
        let cardNoTitleLabel = UILabel()
        cardNoTitleLabel.qk.setProperty(font: .xMedium(13), title: "卡号", fontColor: .adapterColor("#1A1F1C"))
        contentBackView.addSubviews([cardNoTitleLabel, cardNoLabel])
        cardNoTitleLabel.snp.makeConstraints { make in
            make.left.equalTo(12)
            make.centerY.equalToSuperview()
            make.height.equalTo(22)
        }
        cardNoLabel.snp.makeConstraints { make in
            make.right.equalTo(-12)
            make.centerY.equalTo(cardNoTitleLabel)
        }
        
        let countTitleLabel = UILabel()
        countTitleLabel.qk.setProperty(font: .xMedium(13), title: "充值张数", fontColor: .adapterColor("#1A1F1C"))
        contentBackView.addSubviews([countTitleLabel, countLabel])
        countTitleLabel.snp.makeConstraints { make in
            make.left.equalTo(12)
            make.bottom.equalTo(-12)
            make.height.equalTo(22)
        }
        countLabel.snp.makeConstraints { make in
            make.right.equalTo(-12)
            make.centerY.equalTo(countTitleLabel)
        }
    }
}

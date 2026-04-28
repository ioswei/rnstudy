//
//  CardsNewListTotalAmountCell.swift
//  SISYPHE
//
//  Created by 王科茗 on 2023/12/5.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//
import let SiSYPHEBase.kMargin
import UIKit

class CardsNewListTotalAmountCell: UITableViewCell {

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.backgroundColor = UIColor.white
        self.selectionStyle = .none
        self.viewLayout()
    }

    func viewLayout() {
        contentView.clipsToBounds = false
        self.clipsToBounds = false
        contentView.addSubview(containerView)
        self.containerView.snp.makeConstraints { (maker) in
            maker.left.equalTo(kMargin)
            maker.right.equalTo(-kMargin)
            maker.top.equalTo(14)
            maker.height.equalTo(31)
            maker.bottom.equalToSuperview()
        }
        self.containerView.addSubviews([totalAmoutIcon,totalCountLabel,totalAmountLabel,familyCountIcon,familyCountLabel])
        totalAmoutIcon.snp.makeConstraints { make in
            make.left.equalTo(12)
            make.top.equalTo(9)
            make.width.height.equalTo(14)
        }
        totalCountLabel.snp.makeConstraints { make in
            make.left.equalTo(totalAmoutIcon.snp.right).offset(4)
            make.centerY.equalTo(totalAmoutIcon)
        }
        totalAmountLabel.snp.makeConstraints { make in
            make.left.equalTo(totalCountLabel.snp.right).offset(4)
            make.centerY.equalTo(totalAmoutIcon)
        }
        
        familyCountIcon.snp.makeConstraints { make in
            make.left.equalTo(12)
            make.top.equalTo(totalAmoutIcon.snp.bottom).offset(6)
            make.width.height.equalTo(14)
        }
        familyCountLabel.snp.makeConstraints { make in
            make.left.equalTo(familyCountIcon.snp.right).offset(4)
            make.centerY.equalTo(familyCountIcon)
        }
    }

    var cardType: CardType = .PREPAID_CARD {
        didSet {
        }
    }
    
    var model: CardBalanceModel = CardBalanceModel() {
        didSet {
            if cardType == .PREPAID_CARD {
                totalCountLabel.text = "阅读卡\(model.prepaidTotalQuantity)张"
                let totalAmountStr = String(format: "%.2f", model.prepaidCardTotalAmount)
                self.totalAmountLabel.attributedText = "总余额 \(totalAmountStr) 元".masString(masString: totalAmountStr, color: .x333333, font: .xMedium(12))
            } else {
                totalCountLabel.text = "礼品卡\(model.giftTotalQuantity)张"
                let totalAmountStr = String(format: "%.2f", model.giftCardTotalAmount)
                self.totalAmountLabel.attributedText = "总余额 \(totalAmountStr) 元".masString(masString: totalAmountStr, color: .x333333, font: .xMedium(12))
            }
            if model.familyTotalQuantity > 0 && cardType == .PREPAID_CARD {
                self.containerView.snp.updateConstraints { make in
                    make.height.equalTo(51)
                }
                familyCountIcon.isHidden = false
                familyCountLabel.isHidden = false
                familyCountLabel.text = "亲情卡\(model.familyTotalQuantity)张"
            } else {
                self.containerView.snp.updateConstraints { make in
                    make.height.equalTo(31)
                }
                familyCountIcon.isHidden = true
                familyCountLabel.isHidden = true
            }
        }
    }
    
    // MARK: Properties
    lazy var containerView = UIImageView().then { (view) in
        view.backgroundColor = .white
        view.layer.masksToBounds = false
        view.layer.shadowColor = UIColor.xBlack(0.06).cgColor
        view.layer.shadowOffset = CGSize(width: 2, height: 1)
        view.layer.shadowRadius = 5
        view.layer.shadowOpacity = 1.0
        view.layer.cornerRadius = 7
    }

    lazy var totalAmoutIcon = UIImageView().then { view in
        view.image = UIImage.init(named: "store_card_icon")
    }
    lazy var totalCountLabel = UILabel().then { label in
        label.font = .xMedium(12)
        label.textColor = .black
    }
    lazy var totalAmountLabel = UILabel().then { label in
        label.font = .xRegular(12)
        label.textColor = .x333333
    }

    lazy var familyCountIcon = UIImageView().then { view in
        view.image = UIImage.init(named: "family_card_icon")
    }
    lazy var familyCountLabel = UILabel().then { label in
        label.font = .xMedium(12)
        label.textColor = .black
    }
}

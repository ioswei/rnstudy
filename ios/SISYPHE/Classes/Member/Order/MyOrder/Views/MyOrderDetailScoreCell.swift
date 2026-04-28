//
//  MyOrderDetailColorCell.swift
//  SISYPHE
//
//  Created by AWL on 2020/7/10.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import let SiSYPHEBase.kMargin

class MyOrderDetailScoreCell: UITableViewCell {

    var model: OrderInfoModel = OrderInfoModel() {

        didSet {
            moneyLabel.text = "￥\(String(format: "%.2f", model.tradeAmount))"
            // 实际积分 有值展示 实际积分 无值 展示预计积分
            if let actualIntegral = model.actualIntegral {
                scoreLabel.text = " + \(actualIntegral)"
            } else {
                 scoreLabel.text = " + \(model.predictIntegral ?? "")"
            }
        }

    }

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        viewLayout()
     }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    // MARK: - viewLayout
     func viewLayout() {
         selectionStyle = .none

        contentView.addSubview(titleLabel)
        contentView.addSubview(iconView)
        contentView.addSubview(moneyLabel)
        contentView.addSubview(checkButton)
        contentView.addSubview(subLabel)
        contentView.addSubview(scoreLabel)

         titleLabel.snp.remakeConstraints { (make) in
            make.left.equalTo(kMargin)
             make.top.equalTo(kMargin)
            make.height.equalTo(22)
         }
        moneyLabel.snp.makeConstraints { (make) in
            make.left.equalTo(titleLabel.snp.right).offset(5)
            make.centerY.equalTo(titleLabel)
        }

        subLabel.snp.makeConstraints { (make) in
            make.right.equalTo(titleLabel)
            make.top.equalTo(titleLabel.snp.bottom).offset(8)
            make.height.equalTo(22)
            make.bottom.equalTo(-16)
        }

        iconView.snp.remakeConstraints { (make) in
            make.centerY.equalTo(subLabel)
            make.left.equalTo(titleLabel)

        }

        scoreLabel.snp.makeConstraints { (make) in
            make.left.equalTo(subLabel.snp.right).offset(2)
            make.height.centerY.equalTo(subLabel)
        }

         checkButton.snp.remakeConstraints { (make) in
             make.left.equalTo(iconView)
             make.right.equalTo(-kMargin)
            make.centerY.top.bottom.equalTo(scoreLabel)
         }

    }

    // MARK: - lazy propertiesQOrderDetailInfoCell
    lazy var titleLabel: UILabel = {
        let view = UILabel()
        view.font = .xRegular(14)
        view.textColor = UIColor.black
        view.text = "实际支付: "

        return view
    }()

    lazy var moneyLabel: UILabel = {
       let view = UILabel()
       view.font = .xRegular(14)
        view.textColor = .xE91331
        return view
    }()

    lazy var subLabel: UILabel = {
        let view = UILabel()
        view.font = .xRegular(14)
        view.textColor = UIColor.black
        view.text = "积  分: "
        return view
    }()

    lazy var scoreLabel: UILabel = {
        let view = UILabel()
        view.font = .xRegular(14)
        view.textColor = UIColor.adapterColor("#CF8F0F")
        return view
    }()

    lazy var iconView: UIImageView = {
        let view = UIImageView()
        view.contentMode = .scaleAspectFill
        view.clipsToBounds = true
        view.image = R.image.ic_order_integral()
        return view
    }()

    lazy var checkButton: UIButton = {
        let view = UIButton()
        view.addTarget(self, action: #selector(checkClick), for: .touchUpInside)
        return view
    }()

    @objc func checkClick() {
        QIntegralView().show()
    }

}

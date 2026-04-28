//
//  RecommendNoDataCell.swift
//  SISYPHE
//
//  Created by AWL on 2020/11/6.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//
import let SiSYPHEBase.kMargin
import UIKit

enum RecommendNoDataType: String {
    case shopCard//购物车
    case order//我的订单
}

class RecommendNoDataCell: UITableViewCell {

    override func awakeFromNib() {
        super.awakeFromNib()
        // Initialization code
    }

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        if let reuseIdentifier = reuseIdentifier {
            reuseId = reuseIdentifier
        }
        selectionStyle = .none
        viewLayout()
        backgroundColor = UIColor.clear
    }
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    var reuseId: String = RecommendNoDataType.shopCard.rawValue

    func viewLayout() {

        contentView.addSubview(topIMG)
        contentView.addSubview(titleLbl)

        if reuseId == RecommendNoDataType.shopCard.rawValue {
            topIMG.image = R.image.no_shopOrderList()
            titleLbl.text = "购物车是空的，再去逛逛吧"
        } else {
            topIMG.image = R.image.no_shopOrderList()
            titleLbl.text = "您还没有相关订单"
        }

        topIMG.snp.remakeConstraints { (make) in
            make.top.equalTo(50)
            make.centerX.equalToSuperview()
        }

        titleLbl.snp.remakeConstraints { (make) in
            make.top.equalTo(topIMG.snp.bottom).offset(kMargin)
            make.height.equalTo(22)
            make.centerX.equalToSuperview()
            make.bottom.equalTo(-60)
        }

    }

    lazy var titleLbl: UILabel = {
        let titleLbl = UILabel()
        titleLbl.textColor = UIColor.adapterColor("#000000", 0.25)
        titleLbl.font = .xLight(14)
        return titleLbl
    }()

    lazy var topIMG: UIImageView = UIImageView()

}

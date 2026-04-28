//
//  GoodsExplainCell.swift
//  SISYPHE
//
//  Created by awl on 2022/11/7.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import SnapKit
import class SiSYPHEBase.BaseCell
import let SiSYPHEBase.kMargin

class GoodsExplainCell: BaseCell {

    lazy var titleLabel: UILabel = {
       let lable = UILabel()

        lable.text = "·西西弗发货&售后"
        lable.font = .xRegular(14)
        lable.textColor = UIColor.black
        return lable

    }()
    
    lazy var contentLabel: UILabel = {
       let lable = UILabel()
        lable.text = "西西弗APP和西西弗书店官方商城小程序所有商品均由西西弗自有物流与连锁门店打包发货，请您放心购买"
        lable.font = .xRegular(12)
        lable.textColor = UIColor.x7A7A7A
        lable.numberOfLines = 0
        
        return lable
    }()
    
    override var model: Any? {
        didSet{
            guard let cellModel = model as? LifeGuardModel else { return }
            titleLabel.text = "·\(cellModel.title)"
            contentLabel.text = cellModel.content
            contentLabel.si.setLineHeight(5)
        }
    }
    
    override func mounted() {
        contentView.addSubviews([titleLabel, contentLabel])
        titleLabel.snp.makeConstraints { make in
            make.left.equalTo(kMargin)
            make.top.equalToSuperview()
            make.right.equalTo(-kMargin)
        }
        contentLabel.snp.makeConstraints { make in
            make.left.equalTo(23)
            make.top.equalTo(titleLabel.snp.bottom).offset(8)
            make.bottom.equalTo(-12)
            make.right.equalTo(-kMargin)
        }
    }
}

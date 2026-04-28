//
//  MyAfterOrderStatusCell.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/7/28.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//


import class SiSYPHEBase.BaseCell
import UIKit

class MyAfterOrderStatusCell: MyAfterOrderStatusBaseCell {
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    override func prepareForReuse() {
        super.prepareForReuse()
    }
    
    func setModelData(_ dataModel: OrderListDetailModel) {
        afterState(status: dataModel.orderStatusMark, statueDes: dataModel.orderStatusShowMark)
    }

}

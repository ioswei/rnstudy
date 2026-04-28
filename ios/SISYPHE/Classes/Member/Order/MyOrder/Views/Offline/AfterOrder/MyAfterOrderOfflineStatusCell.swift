//
//  MyAfterOrderOfflineStatusCell.swift
//  SISYPHE
//
//  Created by blank on 2023/2/24.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//


import class SiSYPHEBase.BaseCell
import UIKit

class MyAfterOrderOfflineStatusCell: MyAfterOrderStatusBaseCell {

    var model: MyAfterOrderOfflineModel =  MyAfterOrderOfflineModel() {
        didSet {
            afterState(status: model.orderStatusSuccessMark, statueDes: model.orderStatusSuccessShowMark)
        }
    }
    
    override func awakeFromNib() {
        super.awakeFromNib()
        // Initialization code
    }

    override func setSelected(_ selected: Bool, animated: Bool) {
        super.setSelected(selected, animated: animated)

        // Configure the view for the selected state
    }

    override func prepareForReuse() {
        super.prepareForReuse()
    }

}

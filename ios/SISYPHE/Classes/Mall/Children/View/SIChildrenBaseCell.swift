//
//  SIChildrenBaseCell.swift
//  SISYPHE
//
//  Created by blank on 2025/1/6.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//
import SiSYPHEBase
import UIKit

class SIChildrenBaseCell: BaseCell {

    /// 背景颜色
    open var bgColor: String = "" {
        didSet {
            contentView.backgroundColor = .adapterColor(bgColor)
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
    
    class func getHeight() -> CGFloat {
        return 291.sfit
    }
}

//
//  MallClassificationHeaderCell.swift
//  SISYPHE
//
//  Created by blank on 2023/11/10.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import class SiSYPHEBase.BaseCell
import UIKit

/// 分类头部
class MallClassificationHeaderCell: MallBaseCell {
    class func getCellHeight() -> CGFloat {
        return 20.0 + MallSectionTitleHeight
    }
    
    override func awakeFromNib() {
        super.awakeFromNib()
        // Initialization code
    }
    
    override func setSelected(_ selected: Bool, animated: Bool) {
        super.setSelected(selected, animated: animated)
        
        // Configure the view for the selected state
    }
    
    override func viewLayout() {
        super.viewLayout()
        contentView.addSubviews([titleLabel])
        titleLabel.snp.makeConstraints { make in
            make.left.equalTo(contentView.snp.left).offset(MallTitleEdgeSpacing)
            make.top.equalTo(20)
            make.bottom.equalTo(0)
            make.height.equalTo(MallSectionTitleHeight)
        }
    }
    
    lazy var titleLabel: UILabel = {
        let label = UILabel()
        label.font = MallSectionTitleFont
        label.textColor = MallSectionTitleColor
        label.text = "精选分类"
        return label
    }()
}

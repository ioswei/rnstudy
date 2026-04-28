//
//  SIHomeClassificationTitleCell.swift
//  SISYPHE
//
//  Created by blank on 2024/4/28.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import class SiSYPHEBase.BaseCell
import SiSYPHEUIKit
import UIKit

class SIHomeClassificationTitleCell: BaseCell {
    override func viewLayout() {
        contentView.addSubview(titleLabel)
        titleLabel.snp.makeConstraints { make in
            make.left.equalTo(SpacingMacro.spacing_m)
            make.bottom.equalTo(-SpacingMacro.spacing_s)
        }
    }

    override var model: Any? {
        didSet {
            titleLabel.text = model as? String ?? ""
        }
    }
    
    class func cellHeight() -> CGFloat {
        return UIFont.font_title_04_500().lineHeight + SpacingMacro.spacing_s
    }

    let titleLabel = SILabel.siContentVerticalLabel(.font_title_04_500(), textColor: .black, text: "分类畅销")
}

//
//  SIGoodsDetailBaseCell.swift
//  SISYPHE
//
//  Created by blank on 2024/10/15.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import class SiSYPHEBase.BaseCell
import SiSYPHEUIKit
import UIKit

class SIGoodsDetailBaseCell: BaseCell {
    
    var spuType: Int = 1
    
    override func viewLayout() {
        contentView.backgroundColor = .color_background_gray_1
        contentView.addSubview(containerView)
        containerView.snp.makeConstraints { make in
            make.top.equalToSuperview()
            make.left.equalTo(SpacingMacro.spacing_s)
            make.right.equalTo(-SpacingMacro.spacing_s)
            make.bottom.equalTo(-SpacingMacro.spacing_s)
        }
        containerView.si.cornerRadius = SpacingMacro.radius_s
    }
    
    lazy var containerView: UIView = {
        let view = UIView()
        view.backgroundColor = .white
        return view
    }()
    
    override func updateConstraints() {
        super.updateConstraints()
    }
}


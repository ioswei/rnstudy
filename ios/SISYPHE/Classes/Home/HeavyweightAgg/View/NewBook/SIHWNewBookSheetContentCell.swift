//
//  SIHWNewBookSheetContentCell.swift
//  SISYPHE
//
//  Created by 张传海 on 2024/6/13.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import SiSYPHEBase
import SiSYPHEUIKit

class SIHWNewBookSheetContentCell: BaseCell {
    
    /// 选中
    lazy var leftImgView = UIImageView(image: SIKitIcon(.left)).then { imgView in
        imgView.isHidden = true
    }
    
    lazy var titleLabel = SILabel().then { label in
        label.textColor = .color_text_icon_black_3
        label.font = .font_label_02_400()
        label.numberOfLines = 2
    }
    
    //MARK: - super funcs
    override func mounted() {
        
    }
    
    override func viewLayout() {
        contentView.addSubviews([titleLabel, leftImgView])
        leftImgView.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 12.sfit, height: 12.sfit))
            make.left.centerY.equalToSuperview()
        }
        
        titleLabel.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets(top: 0, left: 12.sfit + SpacingMacro.spacing_xxxs, bottom: 0, right: 0))
        }
    }
    
    override func bind() {
        
    }

    //MARK: - funcs
    func updateModel(_ category: Category) {
        titleLabel.text = category.categoryName
    }
    
    func setSelectedIndex(_ selected: Bool) {
        if selected {
            titleLabel.textColor = .color_text_icon_black_1
            titleLabel.font = .font_label_02_500()
        } else {
            titleLabel.textColor = .color_text_icon_black_3
            titleLabel.font = .font_label_02_400()
        }
        leftImgView.isHidden = !selected
    }
    
    class func cellHeight() -> CGFloat {
        return SpacingMacro.spacing_xl + UIFont.font_label_02_400().slineHeight
    }
    
}

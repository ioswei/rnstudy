//
//  NewMyThemeUpdateFooter.swift
//  SISYPHE
//
//  Created by 张传海 on 2023/5/26.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class NewMyThemeUpdateFooter: UICollectionReusableView {
        
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
    }

    required init?(coder: NSCoder) {
        super.init(coder: coder)
    }

    func viewLayout() {
        self.addSubview(self.titleLabel)
        self.titleLabel.snp.makeConstraints { (maker) in
            maker.center.equalToSuperview()
        }
        
        addSubview(leftImg)
        leftImg.snp.makeConstraints { make in
            make.right.equalTo(titleLabel.snp.left).offset(-12)
            make.centerY.equalTo(titleLabel)
        }
        
        addSubview(rightImg)
        rightImg.snp.makeConstraints { make in
            make.left.equalTo(titleLabel.snp.right).offset(12)
            make.centerY.equalTo(titleLabel)
        }
    }
    
    lazy var titleLabel = UILabel().then { (label) in
        label.font = .xRegular(14)
        label.textColor = .x7A7A7A
        label.textAlignment = .center
        label.text = "上次更新到这里"
    }
    
    lazy var leftImg = UIImageView().then { imgView in
        imgView.image = R.image.theme_line_left()
    }
    
    lazy var rightImg = UIImageView().then { imgView in
        imgView.image = R.image.theme_line_right()
    }
    
}

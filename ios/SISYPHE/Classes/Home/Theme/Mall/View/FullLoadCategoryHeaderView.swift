//
//  FullLoadCategoryHeaderView.swift
//  SISYPHE
//
//  Created by trimaximus on 2020/7/7.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//


import let SiSYPHEBase.QWidthScreen
import UIKit

class FullLoadCategoryHeaderView: UICollectionReusableView {
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
    }
    
    required init?(coder: NSCoder) {
        super.init(coder: coder)
        self.viewLayout()
    }
    
    func viewLayout() {
        self.addSubview(self.titleLabel)
        self.titleLabel.snp.makeConstraints { (maker) in
            maker.leading.equalTo(16)
            maker.right.equalTo(-16)
            maker.bottom.equalTo(-12)
        }
    }
    
    static let size = CGSize(width: QWidthScreen - 72, height: 58)
    lazy var titleLabel = UILabel().then { (label) in
        label.font = .sBold14
        label.textColor = .black
        label.text = "二级分类"
    }
    
    var insetsLeft: CGFloat = 16 {
        didSet {
            self.titleLabel.snp.updateConstraints { (maker) in
                maker.leading.equalToSuperview().offset(self.insetsLeft)
            }
        }
    }
}

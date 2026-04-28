//
//  StoreBookCaseExploreHeaderView.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/3/15.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class StoreBookCaseExploreHeaderView: UIView {
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
    }
    
    required init?(coder: NSCoder) {
        super.init(coder: coder)
        self.viewLayout()
    }
    
    func viewLayout() {
        self.backgroundColor = .clear
        self.addSubviews([leftView, rightView, self.iconImageView])
        self.iconImageView.addSubview(self.titleLabel)
        self.iconImageView.snp.makeConstraints { (maker) in
            maker.top.equalTo(38)
            maker.centerX.equalToSuperview()
            maker.height.equalTo(36)
            maker.width.equalTo(163)
            maker.bottom.equalTo(-42)
        }
        
        leftView.snp.makeConstraints { maker in
            maker.left.equalToSuperview()
            maker.height.equalTo(1)
            maker.bottom.equalTo(iconImageView)
            maker.right.equalTo(iconImageView.snp.left)
        }
        
        rightView.snp.makeConstraints { maker in
            maker.right.equalToSuperview()
            maker.height.equalTo(1)
            maker.top.equalTo(iconImageView)
            maker.left.equalTo(iconImageView.snp.right)
        }
        
        self.titleLabel.snp.makeConstraints { maker in
            maker.center.equalToSuperview()
        }
    }
    // MARK: Properties
    lazy var titleLabel = UILabel().then { (maker) in
        maker.textAlignment = .center
        maker.font = .xMedium(16)
        maker.textColor = .black
        maker.text = "更多分类"
    }
    
    lazy var iconImageView = UIImageView().then { (maker) in
        maker.contentMode = .scaleAspectFill
        maker.image = R.image.store_moreType_icon()
    }
    
    lazy var leftView = UIView().then { view in
        view.backgroundColor = UIColor.adapterColor("#FFDDB1")
    }
    
    lazy var rightView = UIView().then { view in
        view.backgroundColor = UIColor.adapterColor("#FFDDB1")
    }
}

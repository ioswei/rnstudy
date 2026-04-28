//
//  IndexThemeHeaderView.swift
//  SISYPHE
//
//  Created by awl on 2022/7/27.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.kMargin
import UIKit


class IndexThemeHeaderView: UIView {
    
    static let height: CGFloat = 131 + NavBarHeight
    
    required init?(coder: NSCoder) {
        super.init(coder: coder)
        self.clipsToBounds = true
        self.titleLabel.addShadow(ofColor: UIColor.adapterColor("#574A23", 0.2), radius: 8, offset: CGSize(width: 2, height: 4), opacity: 1)
        self.viewLayout()
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.clipsToBounds = true
        self.titleLabel.addShadow(ofColor: UIColor.adapterColor("#574A23", 0.2), radius: 8, offset: CGSize(width: 2, height: 4), opacity: 1)
        self.viewLayout()
        
    }
    
    private func viewLayout() {
        
        self.backgroundColor = .clear
        self.addSubviews([imageView, titleLabel, subTitleLabel])
        
        imageView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        
        titleLabel.snp.makeConstraints { make in
            make.top.equalTo(NavBarHeight+17)
            make.left.equalTo(kMargin)
        }
        
        subTitleLabel.snp.makeConstraints { make in
            make.left.equalTo(titleLabel)
            make.right.equalTo(-kMargin)
            make.top.equalTo(titleLabel.snp.bottom).offset(16)
        }
        
    }
    
    private lazy var imageView = UIImageView(image: R.image.index_theme_header_bg()).then { imageView in
        imageView.contentMode = .scaleAspectFill
    }
    
    private lazy var titleLabel = UILabel.label(.sBold(30), textColor: UIColor.adapterColor("#FFFFFF", 0.9), text: "主题选书")
    
    private lazy var subTitleLabel = UILabel.label(.xRegular(14.fit), textColor: UIColor.adapterColor("#FFFFFF", 0.9), text: "选书费神又费时？来试试主题选书，助你轻松探索内心阅读需求，与心仪之书喜相逢。").then { label in
        label.numberOfLines = 2
        label.si.lineHeight(20)
    }

}

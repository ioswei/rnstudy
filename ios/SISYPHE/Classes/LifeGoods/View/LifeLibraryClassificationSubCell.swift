//
//  LifeLibraryClassificationSubCell.swift
//  SISYPHE
//
//  Created by blank on 2023/4/13.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QWidthScreen
import UIKit
import let SiSYPHEBase.kMargin


class LifeLibraryClassificationSubCell: UICollectionViewCell {
    
    static let cellSize = CGSize(width: (QWidthScreen - 2*kMargin - 15*4)/5.0, height: (QWidthScreen - 2*kMargin - 15*4)/5.0 + 30 + kMargin)
    
    var data:LifeLibraryClassificationModel = LifeLibraryClassificationModel() {
        didSet {
            self.itmeImageView.si.loadImagePath(path: data.iconUrl)
            self.titleLabel.text = data.showName
        }
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        layoutUI()
    }
    
    required init?(coder: NSCoder) {
        super.init(coder: coder)
        layoutUI()
    }

    private func layoutUI() {
        self.backgroundColor = .white
        self.contentView.addSubview(itmeImageView)
        self.contentView.addSubview(titleLabel)

        itmeImageView.snp.makeConstraints { make in
            make.top.equalTo(kMargin)
            make.left.right.equalToSuperview()
            make.height.equalTo(self.contentView.snp.width)
        }
        
        titleLabel.snp.makeConstraints { make in
            make.top.equalTo(itmeImageView.snp.bottom).offset(10)
            make.left.right.equalToSuperview()
        }
    }
    
    
    private lazy var itmeImageView = UIImageView().then { imageView in
        imageView.backgroundColor = .white
    }
    
    private lazy var titleLabel = UILabel().then { label in
        label.text = "文具"
        label.textAlignment = .center
        label.textColor = .x333333
        label.font = .xRegular(13)
    }
    
}

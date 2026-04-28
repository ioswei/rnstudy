//
//  SSNBPlanItemCollectionViewCell.swift
//  SISYPHE
//
//  Created by 张传海 on 2023/2/3.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import SiSYPHEUIKit

class SSNBPlanItemCollectionViewCell: UICollectionViewCell {
    
    lazy var titleLbl = UILabel().then { label in
        label.text = "全部书单"
        label.textColor = .black
        label.font = UIFont.font_title_04_500()
        label.textAlignment = .center
    }
    
    lazy var descLbl = UILabel().then { label in
        label.text = "1800+书单在等你"
        label.textColor = .x7A7A7A
        label.font = UIFont.font_label_05_400()
        label.textAlignment = .center
    }
    
    lazy var mainView = UIView().then { view in
        view.backgroundColor = .white
//        view.si.viewRadius(4)
        view.si.addShadowRoundCorner(ofColor: .adapterColor("#C9C9C9"), radius: 6, corner: 4, offset: CGSizeMake(0, 1), opacity: 0.3)
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        initViews()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func initViews() {
        
        contentView.addSubview(mainView)
        mainView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets(top: 0, left: 0, bottom: 0, right: 0))
        }
        
        mainView.addSubviews([titleLbl,descLbl])
        titleLbl.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.top.equalToSuperview().offset(12)
            make.height.equalTo(14)
        }
        
        descLbl.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(12)
            make.right.equalToSuperview().inset(12)
            make.bottom.equalToSuperview().inset(12)
            make.height.equalTo(10)
        }
        
    }
    
}

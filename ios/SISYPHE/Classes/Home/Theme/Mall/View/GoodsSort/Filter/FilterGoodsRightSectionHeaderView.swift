//
//  FilterGoodsRightSectionHeaderView.swift
//  SISYPHE
//
//  Created by blank on 2023/3/2.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class FilterGoodsRightSectionHeaderView: UICollectionReusableView {
    override init(frame: CGRect) {
        super.init(frame: frame)
        viewLayout()
    }
    
    required init?(coder: NSCoder) {
        super.init(coder: coder)
        viewLayout()
    }

    func viewLayout() {
        
        self.backgroundColor = UIColor.adapterColor("#FFFFFF")
        self.addSubview(titleContentLabel)
        self.addSubview(openImageView)
        self.addSubview(openLabel)
        self.addSubview(openButton)
        
        titleContentLabel.snp.makeConstraints {make in
            make.left.equalTo(self).offset(16)
            make.centerY.equalTo(self)
        }
        
        openButton.snp.makeConstraints {make in
            make.right.equalTo(self)
            make.centerY.equalTo(self)
            make.size.equalTo(CGSize(width: 71, height: 19))
        }
        
        openImageView.snp.makeConstraints {make in
            make.right.equalTo(openButton)
            make.centerY.equalTo(openButton)
        }
        
        openLabel.snp.makeConstraints {make in
            make.right.equalTo(openImageView.snp.left).offset(5)
            make.centerY.equalTo(self)
        }
        
    }
    
    @objc func openAction(_ sender: UIButton) {
        
    }
    
    func hiddenOpenState(isHidden: Bool){
        openButton.isHidden = isHidden
        openLabel.isHidden = isHidden
        openImageView.isHidden = isHidden
    }
    
    func updateState(isOpen: Bool){
        openImageView = UIImageView(image: UIImage.init(named: !isOpen ? "filter_open" : "filter_fold"))
    }
    
    lazy var titleContentLabel = UILabel().then { label in
        label.font = .xRegular(12.fit)
        label.textColor = .black
        label.text = "品牌"
    }
    
    lazy var openImageView = UIImageView().then { imageView in
        imageView.image = UIImage.init(named: "filter_open")
    }
    
    lazy var openLabel = UILabel().then { label in
        label.font = .xRegular(12.fit)
        label.textColor = .black
        label.text = "展开"
    }
    
    private lazy var openButton = UIButton().then { button in
        button.addTarget(self, action: #selector(openAction(_:)), for: .touchUpInside)
    }
    
}

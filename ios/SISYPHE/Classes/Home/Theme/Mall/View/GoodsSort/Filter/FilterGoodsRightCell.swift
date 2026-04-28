//
//  FilterGoodsRightCell.swift
//  SISYPHE
//
//  Created by blank on 2023/3/2.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class FilterGoodsRightCell: UICollectionViewCell {
    override init(frame: CGRect) {
        super.init(frame: frame)
        viewLayout()
    }
    
    required init?(coder: NSCoder) {
        super.init(coder: coder)
        viewLayout()
    }

    func viewLayout() {
        
        contentView.backgroundColor = UIColor.adapterColor("#FFFFFF")
        contentView.addSubview(titleContentLabel)

        titleContentLabel.snp.makeConstraints {make in
            make.edges.equalTo(contentView)
        }
    }
    
    func updateState(isSelect: Bool){
        titleContentLabel.backgroundColor = isSelect ? UIColor.adapterColor("#F0F7F1") : .xF0F0F0
        titleContentLabel.textColor = isSelect ? UIColor.adapterColor("#046626") : .x7A7A7A
        titleContentLabel.layer.borderColor = isSelect ? UIColor.adapterColor("#046626").cgColor : UIColor.clear.cgColor
    }
    
    lazy var titleContentLabel = UILabel().then { label in
        label.font = .xRegular(11.fit)
        label.backgroundColor = .xF0F0F0
        label.textColor = .x7A7A7A
        label.text = "文创"
        label.textAlignment = .center
        label.cornerRadius = 14
        label.layer.borderWidth = 0.5
    }
}

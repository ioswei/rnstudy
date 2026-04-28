//
//  OrderSegmentedCell.swift
//  SISYPHE
//
//  Created by blank on 2023/4/3.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//


import class SiSYPHEBase.BaseCell
import UIKit
import JXSegmentedView

class OrderSegmentedDataSource: JXSegmentedTitleDataSource {
    //MARK: - JXSegmentedViewDataSource
    open override func registerCellClass(in segmentedView: JXSegmentedView) {
        segmentedView.collectionView.register(OrderSegmentedCell.self, forCellWithReuseIdentifier: "cell")
    }
}

class OrderSegmentedCell: JXSegmentedBaseCell {
    public let titleLabel = UILabel()
    public let bgView = UIView()

    open override func commonInit() {
        super.commonInit()
        contentView.addSubview(bgView)
        bgView.backgroundColor = .adapterColor("#F0F0F0")
        bgView.layer.cornerRadius = 14

        contentView.addSubview(titleLabel)
        titleLabel.textAlignment = .center
        titleLabel.textColor = .x7A7A7A
    }

    open override func layoutSubviews() {
        super.layoutSubviews()
        bgView.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.top.equalTo(12)
            make.bottom.equalTo(-12)
        }
        titleLabel.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets.zero)
        }
    }
    
    open override func reloadData(itemModel: JXSegmentedBaseItemModel, selectedType: JXSegmentedViewItemSelectedType) {
        super.reloadData(itemModel: itemModel, selectedType: selectedType )
        
        guard let myItemModel = itemModel as? JXSegmentedTitleItemModel else {
            return
        }
        titleLabel.text = myItemModel.title
        if myItemModel.isSelected {
            titleLabel.font = myItemModel.titleSelectedFont
            titleLabel.textColor = myItemModel.titleSelectedColor
            bgView.backgroundColor = .adapterColor("#EDF3EF")
        } else {
            titleLabel.font = myItemModel.titleNormalFont
            titleLabel.textColor = myItemModel.titleNormalColor
            bgView.backgroundColor = .adapterColor("#F0F0F0")
        }
    }
    
}

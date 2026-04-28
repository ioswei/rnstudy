//
//  MallEverybodyLookSegmentedCell.swift
//  SISYPHE
//
//  Created by blank on 2023/12/20.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import JXSegmentedView
import class SiSYPHEBase.BaseCell
import UIKit

class MallEverybodyLookTitleDataSource: JXSegmentedTitleDataSource {
    // MARK: - JXSegmentedViewDataSource
    
    override open func registerCellClass(in segmentedView: JXSegmentedView) {
        segmentedView.collectionView.register(MallEverybodyLookSegmentedCell.self, forCellWithReuseIdentifier: "cell")
    }
}

class MallEverybodyLookSegmentedCell: JXSegmentedBaseCell {
    public let titleLabel = UILabel()
    public let lineView = UIView()
    
    override open func commonInit() {
        super.commonInit()
        
        titleLabel.textAlignment = .center
        contentView.addSubview(titleLabel)
        
        lineView.isHidden = true
        lineView.backgroundColor = .white
        lineView.si.viewRadius(1)
        contentView.addSubview(lineView)
    }
    
    override open func layoutSubviews() {
        super.layoutSubviews()
        // 为什么使用`sizeThatFits`，而不用`sizeToFit`呢？在numberOfLines大于0的时候，cell进行重用的时候通过`sizeToFit`，label设置成错误的size。至于原因我用尽毕生所学，没有找到为什么。但是用`sizeThatFits`可以规避掉这个问题。
        let labelSize = titleLabel.sizeThatFits(contentView.bounds.size)
        titleLabel.frame = CGRect(x: 0, y: (contentView.height - labelSize.height) / 2, width: labelSize.width, height: labelSize.height)
        lineView.frame = CGRect(x: 0, y: contentView.bottom - 8, width: labelSize.width / 2, height: 2)
        titleLabel.centerX = contentView.centerX
        lineView.centerX = contentView.centerX
    }
    
    override open func reloadData(itemModel: JXSegmentedBaseItemModel, selectedType: JXSegmentedViewItemSelectedType) {
        super.reloadData(itemModel: itemModel, selectedType: selectedType)
        
        guard let myItemModel = itemModel as? JXSegmentedTitleItemModel else {
            return
        }
        
        titleLabel.numberOfLines = myItemModel.titleNumberOfLines
        if myItemModel.isSelected {
            titleLabel.font = myItemModel.titleSelectedFont
            titleLabel.textColor = myItemModel.titleSelectedColor
            lineView.isHidden = false
        } else {
            titleLabel.font = myItemModel.titleNormalFont
            titleLabel.textColor = myItemModel.titleNormalColor
            lineView.isHidden = true
        }
        titleLabel.text = myItemModel.title
    }
}

//
//  SSNewBookCategorysSegmentedCell.swift
//  SISYPHE
//
//  Created by blank on 2023/5/19.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//


import class SiSYPHEBase.BaseCell
import JXSegmentedView
import UIKit

class SSNewBookCategorysSegmentedDataSource: JXSegmentedTitleDataSource {
    // MARK: - JXSegmentedViewDataSource

    override open func registerCellClass(in segmentedView: JXSegmentedView) {
        segmentedView.collectionView.register(SSNewBookCategorysSegmentedCell.self, forCellWithReuseIdentifier: "cell")
    }
}

class SSNewBookCategorysSegmentedCell: JXSegmentedBaseCell {
    public let titleLabel = UILabel()
    public let bgView = UIView()

    override open func commonInit() {
        super.commonInit()
        contentView.addSubview(bgView)
        bgView.backgroundColor = .adapterColor("#F7F7F7")
        bgView.layer.cornerRadius = 16
        bgView.layer.borderColor = UIColor.x046626.cgColor
        bgView.layer.borderWidth = 0.5

        contentView.addSubview(titleLabel)
        titleLabel.textAlignment = .center
        titleLabel.textColor = .x7A7A7A
    }

    override open func layoutSubviews() {
        super.layoutSubviews()
        bgView.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.top.equalTo(12)
            make.bottom.equalTo(-8)
        }
        titleLabel.snp.makeConstraints { make in
            make.centerY.equalTo(bgView.snp.centerY)
            make.left.equalToSuperview().offset(12)
            make.right.equalToSuperview().offset(-12)
        }
        titleLabel.setContentHuggingPriority(.defaultHigh, for: .horizontal)
    }

    override open func reloadData(itemModel: JXSegmentedBaseItemModel, selectedType: JXSegmentedViewItemSelectedType) {
        super.reloadData(itemModel: itemModel, selectedType: selectedType)

        guard let myItemModel = itemModel as? JXSegmentedTitleItemModel else {
            return
        }
        titleLabel.text = myItemModel.title
        if myItemModel.isSelected {
            titleLabel.font = myItemModel.titleSelectedFont
            titleLabel.textColor = myItemModel.titleSelectedColor
            bgView.backgroundColor = .adapterColor("#ECF4F0")
            bgView.layer.borderColor = UIColor.x046626.cgColor
            bgView.layer.borderWidth = 0.5
        } else {
            titleLabel.font = myItemModel.titleNormalFont
            titleLabel.textColor = myItemModel.titleNormalColor
            bgView.backgroundColor = .xF0F0F0
            bgView.layer.borderColor = UIColor.clear.cgColor
            bgView.layer.borderWidth = 0.5
        }
    }
}

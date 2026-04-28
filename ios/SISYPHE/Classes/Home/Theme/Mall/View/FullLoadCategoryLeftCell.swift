//
//  FullLoadCategoryLeftCell.swift
//  SISYPHE
//
//  Created by trimaximus on 2020/7/7.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

import SnapKit
import Then

class FullLoadCategoryLeftCell: UICollectionViewCell {
    override init(frame: CGRect) {
        super.init(frame: frame)
        viewLayout()
    }

    required init?(coder: NSCoder) {
        super.init(coder: coder)
        viewLayout()
    }
    
    func viewLayout() {
        contentView.addSubview(titleLabel)
        titleLabel.snp.makeConstraints { maker in
            maker.trailing.equalToSuperview().offset(-6)
            maker.leading.equalToSuperview().offset(16)
            maker.centerY.equalToSuperview()
        }

        contentView.addSubview(indicator)
        indicator.snp.makeConstraints { maker in
            maker.top.equalTo(self.titleLabel).offset(9)
            maker.right.equalTo(self.titleLabel.snp.left).offset(-4)
            maker.width.height.equalTo(4)
        }

        contentView.addSubview(countView)
        countView.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(54)
            make.bottom.equalTo(self.titleLabel.snp.top).offset(2)
            make.height.equalTo(13)
        }

        isSkeletonable = true
        contentView.subviews.forEach { subview in
            subview.isSkeletonable = true
        }
    }

    override var isSelected: Bool {
        didSet {
            if toolBarStyle == .conventional || toolBarStyle == .travelCustom {
                if isSelected {
                    indicator.isHidden = false
                    indicator.backgroundColor = .x046626
                    titleLabel.textColor = .x046626
                    contentView.backgroundColor = .xFAFAFA
                } else {
                    indicator.isHidden = true
                    titleLabel.textColor = .black
                    contentView.backgroundColor = .clear
                }
            } else {
                if isSelected {
                    indicator.isHidden = false
                    indicator.backgroundColor = .xD7A462
                    titleLabel.textColor = .xD7A462
                    contentView.backgroundColor = .xFAFAFA
                } else {
                    indicator.isHidden = true
                    titleLabel.textColor = .black
                    contentView.backgroundColor = .clear
                }
            }
        }
    }

    var mallRankLfetCell: Bool = false
    var categoryName: String = "" {
        didSet {
            titleLabel.text = categoryName
            if toolBarStyle == .conventional || toolBarStyle == .travelCustom {
                var titleLabelWidth = min(categoryName.si.widthForComment(font: UIFont.sBold(14)), 60)
                if mallRankLfetCell {
                    titleLabelWidth = min(categoryName.si.widthForComment(font: UIFont.sBold(12)), 60)
                    indicator.snp.remakeConstraints { maker in
                        maker.top.equalTo(self.titleLabel).offset(7.5)
                        maker.right.equalTo(self.titleLabel.snp.left).offset(-4)
                        maker.width.height.equalTo(4)
                    }
                }
                titleLabel.snp.remakeConstraints { maker in
                    maker.width.equalTo(titleLabelWidth)
                    maker.center.equalToSuperview()
                }
                titleLabel.textAlignment = .center
            } else {
                titleLabel.textAlignment = .left
            }
        }
    }

    var count: Int = 0 {
        didSet {
            if count > 0 {
                countView.isHidden = false
                var countString: String
                if count > 999 {
                    countString = "+999+"
                } else {
                    countString = "+\(count)"
                }
                countLabel.text = countString

            } else {
                countView.isHidden = true
            }
        }
    }

    // MARK: Properties
    lazy var countView = UIView().then { view in
        view.backgroundColor = .xC50000
        view.cornerRadius = 2
        view.isHidden = true
        view.addSubview(countLabel)
        countLabel.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(4)
            make.right.equalToSuperview().offset(-4)
            make.top.bottom.equalToSuperview()
        }
    }
    
    lazy var countLabel = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(10), title: "+999+", fontColor: .white)
        label.textAlignment = .center
    }

    lazy var titleLabel = UILabel().then { label in
        label.text = "分类"
        label.textColor = .black
        label.textAlignment = .left
        label.numberOfLines = 2
        label.lineBreakMode = .byCharWrapping
        label.font = .sBold(14)
        label.lastLineFillPercent = 0
        label.skeletonLineSpacing = -20
        label.skeletonPaddingInsets = UIEdgeInsets(top: 0, left: 0, bottom: 0, right: 8)
    }

    lazy var indicator = UIView().then { view in
        view.backgroundColor = .x046626
        view.cornerRadius = 2
        view.isHidden = true
        view.isHiddenWhenSkeletonIsActive = true
    }

    /// 是否是问闻书店
    var toolBarStyle: StoreToolBarStyle = .conventional
}

//
//  ChildrenFullCategoryLeftCell.swift
//  SISYPHE
//
//  Created by sy.best on 2022/11/10.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import SnapKit
enum CategoryLeftCellStyle {
    case top, middle, bottom
}

class ChildrenFullCategoryLeftCell: UICollectionViewCell {
    override init(frame: CGRect) {
        super.init(frame: frame)
        viewLayout()
    }
    
    required init?(coder: NSCoder) {
        super.init(coder: coder)
        viewLayout()
    }
    
    override func layoutSubviews() {
        super.layoutSubviews()
        self.rightTagTopView.si.roundCorners([.bottomRight], radius: 12)
        self.rightTagBottomView.si.roundCorners([.topRight], radius: 12)
        self.rightTagOtherView.si.roundCorners([.topRight], radius: 12)
    }
    
    func viewLayout() {
        contentView.addSubview(titleLabel)
        titleLabel.snp.makeConstraints { maker in
            maker.trailing.equalToSuperview().offset(-10)
            maker.leading.equalToSuperview().offset(10)
            maker.centerY.equalToSuperview()
        }
        
        contentView.addSubview(indicator)
        indicator.snp.makeConstraints { maker in
            maker.centerY.left.equalToSuperview()
        }
        
        contentView.addSubview(rightTopView)
        rightTopView.snp.makeConstraints { make in
            make.right.equalToSuperview()
            make.bottom.equalTo(self.snp.top)
            make.height.width.equalTo(12)
        }
        
        contentView.addSubview(rightBottomView)
        rightBottomView.snp.makeConstraints { make in
            make.right.equalToSuperview()
            make.top.equalTo(self.snp.bottom)
            make.height.width.equalTo(12)
        }
        
        contentView.addSubview(rightOtherView)
        rightOtherView.snp.makeConstraints { make in
            make.right.equalToSuperview()
            make.top.equalTo(self.snp.top)
            make.height.width.equalTo(12)
        }
        
        isSkeletonable = true
        contentView.subviews.forEach { subview in
            subview.isSkeletonable = true
        }
    }
    
    override var isSelected: Bool {
        didSet {
            if isSelected {
                indicator.isHidden = false
                contentView.backgroundColor = .xFAFAFA
            } else {
                indicator.isHidden = true
                contentView.backgroundColor = UIColor(hex: 0xFFE8C4)
            }
        }
    }
    
    var categoryName: String = "" {
        didSet {
            self.layoutIfNeeded()
            self.titleLabel.text = categoryName
            self.rightOtherView.isHidden = true
            self.rightBottomView.isHidden = true
            self.rightTopView.isHidden = true
        }
    }
    var style: CategoryLeftCellStyle = .top
    // MARK: Properties
    lazy var titleLabel = UILabel().then { label in
        label.text = "分类"
        label.textColor = .black
        label.textAlignment = .center
        label.numberOfLines = 2
        label.lineBreakMode = .byCharWrapping
        label.font = .sBold(14)
        label.lastLineFillPercent = 0
        label.skeletonLineSpacing = -20
        label.skeletonPaddingInsets = UIEdgeInsets(top: 0, left: 0, bottom: 0, right: 8)
    }
    
    lazy var rightTopView = UIView().then { view in
        view.backgroundColor = .xFAFAFA
        view.addSubview(self.rightTagTopView)
        self.rightTagTopView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
    }
    
    lazy var rightBottomView = UIView().then { view in
        view.backgroundColor = .xFAFAFA
        view.addSubview(self.rightTagBottomView)
        self.rightTagBottomView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
    }
    
    lazy var rightOtherView = UIView().then { view in
        view.backgroundColor = .xFAFAFA
        view.addSubview(self.rightTagOtherView)
        self.rightTagOtherView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
    }
    
    lazy var rightTagTopView = UIView().then { view in
        view.backgroundColor = UIColor(hex: 0xFFE8C4)
    }
    
    lazy var rightTagBottomView = UIView().then { view in
        view.backgroundColor = UIColor(hex: 0xFFE8C4)
    }
    
    lazy var rightTagOtherView = UIView().then { view in
        view.backgroundColor = UIColor(hex: 0xFFE8C4)
    }
    
    lazy var indicator = UIImageView().then { view in
        view.image = R.image.children_category_selected()
    }
}


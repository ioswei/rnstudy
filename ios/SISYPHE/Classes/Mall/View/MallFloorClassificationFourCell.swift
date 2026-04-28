//
//  MallFloorClassificationFourCell.swift
//  SISYPHE
//
//  Created by blank on 2024/2/23.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import class SiSYPHEBase.BaseCell
import UIKit
import let SiSYPHEBase.QWidthScreen


// 分类楼层、无banner、有两级标题 文创
class MallFloorClassificationFourCell: MallFloorClassificationBaseCell {
    /// 除开滚动视图高度和顶部底部间距高度
    static let otherHeight: CGFloat = ceil(24.fit) + 16 + 1 + 12
    
    class func getCellHeight(_ model: MallCategoryFloorModel) -> CGFloat {
        var height = MallFloorClassificationFourCell.otherHeight + MallFloorClassificationListScrollViewView.getAllHeight(type: model.type)
        if model.categoryFloorStyleConfig.subName.isEmpty {
            height = height + 12.0
        } else {
            height = height + 8.0 + 8.0 + ceil(16.fit)
        }
        if model.categoryFloorStyleConfig.padding == .PADDING_BOTTOM || model.categoryFloorStyleConfig.padding == .PADDING_TOP {
            height = height + 6.0
        } else if model.categoryFloorStyleConfig.padding == .PADDING_TOP_BOTTOM {
            height = height + 12.0
        }
        return height
    }
    
    var dataModel: MallCategoryFloorModel = MallCategoryFloorModel() {
        didSet {
            let categoryConfig = dataModel.categoryFloorStyleConfig
            if categoryConfig.bgStyle == .BG_IMG {
                bgImaegView.si.loadImagePath(path: categoryConfig.bgStyleImg.resizeImage(QWidthScreen))
                bgImaegView.backgroundColor = .clear
            } else {
                bgImaegView.image = nil
                bgImaegView.backgroundColor = .adapterColor(categoryConfig.bgStyleColor)
            }
            titleLabel.text = categoryConfig.name
            titleLabel.textColor = .adapterColor(categoryConfig.titleColor)
            explainLabel.isHidden = categoryConfig.subName.isEmpty
            explainLabel.text = categoryConfig.subName
            explainLabel.textColor = .adapterColor(categoryConfig.titleColor, 0.85)
            arowImaegView.image = UIImage(named: "mall_floor_classificationarow")?.si.imageWithTintColor(color: .adapterColor(categoryConfig.titleColor))
            
            if explainLabel.isHidden {
                lineView.snp.remakeConstraints { make in
                    make.right.equalTo(-MallTitleEdgeSpacing)
                    make.left.equalTo(MallTitleEdgeSpacing)
                    make.top.equalTo(titleLabel.snp.bottom).offset(12)
                    make.height.equalTo(0.5)
                }
            } else {
                lineView.snp.remakeConstraints { make in
                    make.right.equalTo(-MallTitleEdgeSpacing)
                    make.left.equalTo(MallTitleEdgeSpacing)
                    make.top.equalTo(explainLabel.snp.bottom).offset(8)
                    make.height.equalTo(0.5)
                }
            }
            categoryListView.floorModel = dataModel
            // 更新分割线布局
            topLineView.snp.remakeConstraints { make in
                make.left.right.top.equalToSuperview()
                make.height.equalTo((categoryConfig.padding == .NO_PADDING || categoryConfig.padding == .PADDING_BOTTOM) ? 0 : 6)
            }
            
            bottomLineView.snp.remakeConstraints { make in
                make.left.right.bottom.equalToSuperview()
                make.top.equalTo(categoryListView.snp.bottom).offset(12)
                make.height.equalTo((categoryConfig.padding == .NO_PADDING || categoryConfig.padding == .PADDING_TOP) ? 0 : 6)
            }
            layoutIfNeeded()
        }
    }
    
    var jumpMoreClosure: (() -> Void)? {
        didSet {
            categoryListView.jumpMoreClosure = jumpMoreClosure
        }
    }
    
    override func awakeFromNib() {
        super.awakeFromNib()
        // Initialization code
    }
    
    override func setSelected(_ selected: Bool, animated: Bool) {
        super.setSelected(selected, animated: animated)
        
        // Configure the view for the selected state
    }
    
    override func viewLayout() {
        super.viewLayout()
        contentView.addSubviews([topLineView, bgImaegView, titleLabel, explainLabel, arowImaegView, lineView, categoryListView, bottomLineView])
        
        topLineView.snp.makeConstraints { make in
            make.left.right.top.equalToSuperview()
            make.height.equalTo(6)
        }
        
        bgImaegView.snp.makeConstraints { make in
            make.top.equalTo(topLineView.snp.bottom)
            make.bottom.equalTo(bottomLineView.snp.top)
            make.left.right.equalToSuperview()
        }
        
        titleLabel.snp.makeConstraints { make in
            make.top.equalTo(topLineView.snp.bottom).offset(16)
            make.left.equalTo(contentView.snp.left).offset(MallTitleEdgeSpacing)
            make.height.equalTo(ceil(24.fit))
        }
        
        arowImaegView.snp.makeConstraints { make in
            make.centerY.equalTo(titleLabel)
            make.left.equalTo(titleLabel.snp.right)
        }
        
        explainLabel.snp.makeConstraints { make in
            make.top.equalTo(titleLabel.snp.bottom).offset(8)
            make.left.equalTo(titleLabel)
            make.height.equalTo(ceil(16.fit))
        }
        
        lineView.snp.makeConstraints { make in
            make.right.equalTo(-MallTitleEdgeSpacing)
            make.left.equalTo(MallTitleEdgeSpacing)
            make.top.equalTo(explainLabel.snp.bottom).offset(8)
            make.height.equalTo(0.5)
        }
        
        categoryListView.snp.makeConstraints { make in
            make.right.left.equalToSuperview()
            make.top.equalTo(lineView.snp.bottom)
        }
        
        bottomLineView.snp.makeConstraints { make in
            make.left.right.bottom.equalToSuperview()
            make.top.equalTo(categoryListView.snp.bottom).offset(12)
            make.height.equalTo(6)
        }
    }
    
    override func layoutSubviews() {
        super.layoutSubviews()
    }
    
    lazy var categoryListView: MallFloorClassificationListScrollViewView = {
        let view = MallFloorClassificationListScrollViewView()
        return view
    }()
    
    lazy var explainLabel: UILabel = {
        let label = UILabel()
        label.font = .xRegular(12.fit)
        label.textColor = .xWhite(0.85)
        label.text = "给世界带来快乐和感动给世界带来给。"
        return label
    }()
}

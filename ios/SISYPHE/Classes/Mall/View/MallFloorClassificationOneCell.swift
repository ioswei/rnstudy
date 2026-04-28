//
//  MallFloorClassificationOneCell.swift
//  SISYPHE
//
//  Created by blank on 2023/11/13.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import class SiSYPHEBase.BaseCell
import UIKit
import let SiSYPHEBase.QWidthScreen

/// 分类楼层、无banner、有两级标题
class MallFloorClassificationOneCell: MallFloorClassificationBaseCell {
    /// 除开滚动视图高度和顶部底部间距高度
    static let otherHeight: CGFloat = ceil(24.fit) + 16 + 1 + 12 + 12
    
    class func getCellHeight(_ model: MallCategoryFloorModel) -> CGFloat {
        var height = MallFloorClassificationOneCell.otherHeight + MallFloorClassificationListScrollViewView.getAllHeight(type: model.type)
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
            arowImaegView.image = UIImage(named: "mall_floor_classificationarow")?.si.imageWithTintColor(color: .adapterColor(categoryConfig.titleColor))
            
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
        contentView.addSubviews([topLineView, bgImaegView, titleLabel, arowImaegView, lineView, categoryListView, bottomLineView])
        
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
            make.height.equalTo(ceil(ceil(24.fit)))
        }
        
        arowImaegView.snp.makeConstraints { make in
            make.centerY.equalTo(titleLabel)
            make.left.equalTo(titleLabel.snp.right)
        }
        
        lineView.snp.makeConstraints { make in
            make.right.equalTo(-MallTitleEdgeSpacing)
            make.left.equalTo(MallTitleEdgeSpacing)
            make.top.equalTo(titleLabel.snp.bottom).offset(12)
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
}

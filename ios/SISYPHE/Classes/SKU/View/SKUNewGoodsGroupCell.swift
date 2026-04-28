//
//  SKUNewGoodsGroupCell.swift
//  SISYPHE
//
//  Created by 张传海 on 2025/2/7.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import RxDataSources
import class SiSYPHEBase.BaseCollectionCell
import SiSYPHEUIKit
import let SiSYPHEBase.QWidthScreen

/// 选中代理
protocol SKUComboSelectedDelegate: AnyObject {
    
    /// 选中优惠组合
    /// - Parameter model: 组合模型
    func selectedGoodsGroup(_ model: SKUComModel)
    
    /// 取消选中
    func cancleSelectGoodsGroup()
    
}

extension SKUNewGoodsGroupCell: SKUComboSelectedDelegate {
    func selectedGoodsGroup(_ model: SKUComModel) {
        
    }
    
    func cancleSelectGoodsGroup() {
        
    }
    
}

class SKUNewGoodsGroupCell: BaseCollectionCell {
    static let cellWidth = QWidthScreen - SpacingMacro.spacing_xxl
    
    /// 操作delegate
    public weak var selectDelegate: SKUComboSelectedDelegate?
    
    lazy var backView = UIView().then { view in
        view.backgroundColor = .xFAFAFA
        view.cornerRadius = SpacingMacro.radius_s
    }
    
    var titleLabel = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(14.sfit), title: "优惠组合", fontColor: .black)
    }
    
    
    var groupGoodsList: [SKUComModel] = [SKUComModel]() {
        didSet{
            setupCell()
        }
    }
    
    var selectedCell: SKUPropertyButton?
    
    /// 选中组合
    var selectedGoodsItem: SKUComModel?
    
    private var cellArray = [SKUPropertyButton]()
    
    private func setupCell() {
        backView.removeSubviews()
        cellArray.removeAll()
        for (index, item) in self.groupGoodsList.enumerated() {
            let button = setupNameButton(title: item.comboName)
            button.frame = item.frame
            button.tag = index
            backView.addSubview(button)
            
            if item.salePropertyStatus == .SOLD_OUT {
                let statusLabel = UILabel().then { label in
                    label.backgroundColor = .xDFDFDF
                    label.textColor = .white
                    label.font = .sBold(10)
                    label.textAlignment = .center
                    label.text = "缺货"
                }
                backView.addSubview(statusLabel)
                statusLabel.frame = CGRect.init(x: button.right - 20, y: button.y - 8, width: 32, height: 14)
                statusLabel.si.roundCorners([.topLeft, .topRight, .bottomRight], radius: 6)
                button.statusLabel = statusLabel
                
                button.setTitleColor(.adapterColor("#CCCCCC"), for: .normal)
            } else {
                button.setTitleColor(.x7A7A7A, for: .normal)
            }
            
            if selectedGoodsItem == item {
                selectedCell = button
                button.isSelected = true
                button.borderColor = .x046626
                button.statusLabel.backgroundColor = .x046626
            }
       
            cellArray.append(button)
        }
    }
    
    @objc func selectedCellClick(button: SKUPropertyButton) {
        if selectedCell == button {
            selectDelegate?.cancleSelectGoodsGroup()
            return
        }
        
        selectedCell?.isSelected = false
        selectedCell?.borderColor = .clear
        selectedCell?.statusLabel.backgroundColor = .adapterColor("#F1F1F1")
        
        button.isSelected = true
        button.borderColor = .x046626
        button.statusLabel.backgroundColor = .x046626
        selectedCell = button
        
        let selectedItem = groupGoodsList[button.tag]
        selectedGoodsItem = selectedItem
        selectDelegate?.selectedGoodsGroup(selectedItem)
    }
    
    func deSelectedCell() {
        selectedCell?.isSelected = false
        selectedCell?.borderColor = .clear
        selectedCell?.statusLabel.backgroundColor = .adapterColor("#F1F1F1")
        selectedCell = nil
        selectedGoodsItem = nil
    }
    
    override func mounted() {
        contentView.clipsToBounds = true
    }
    
    override func viewLayout() {
        contentView.addSubviews([backView])
        backView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        
        contentView.addSubview(titleLabel)
        titleLabel.snp.makeConstraints { make in
            make.left.equalTo(backView).offset(SpacingMacro.spacing_m)
            make.top.equalTo(backView).offset(SpacingMacro.spacing_s)
            make.height.equalTo(22.sfit)
        }
    }
    
    private func setupNameButton(title: String) -> SKUPropertyButton {
        let nameButton = SKUPropertyButton().then { (button) in
            button.setTitle(title, for: .normal)
            button.addTarget(self, action: #selector(selectedCellClick), for: .touchUpInside)
        }
        return nameButton
    }
}

class SKUPropertyButton: NoHighlightButton {
    var statusLabel: UILabel = UILabel()
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        
        cornerRadius = SpacingMacro.radius_xs
        borderWidth = 1
        borderColor = .clear
        titleLabel?.font = .font_label_02_400()
        setTitleColor(.color_text_icon_black_1, for: .normal)
        setTitleColor(.x046626, for: .selected)
        setTitleColor(.color_text_icon_black_4, for: .disabled)
        si.backgroundColor(.color_background_gray_1, for: .normal)
        si.backgroundColor(UIColor(hex: 0xECF4F0), for: .selected)
        si.backgroundColor(.color_background_gray_1, for: .disabled)
        titleLabel?.lineBreakMode = .byTruncatingTail
        titleEdgeInsets = UIEdgeInsets.init(top: 0, left: 8, bottom: 0, right: 8)
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}

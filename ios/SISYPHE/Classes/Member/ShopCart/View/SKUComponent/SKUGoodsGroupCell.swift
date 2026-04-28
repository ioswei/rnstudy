//
//  SKUGoodsGroupCell.swift
//  SISYPHE
//
//  Created by Link on 2022/10/12.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//


import UIKit
import RxDataSources


class SKUGoodsGroupCell: UICollectionViewCell {
    var selectedGoodsGroupBlock: ((GroupGoodsModel) -> Void)?
    var cancleSelectGoodsGroupBlock: (() -> Void)? // 取消选中
    
    lazy var backView = UIView().then { view in
        view.backgroundColor = .xFAFAFA
        view.cornerRadius = 4
    }
    
    var titleLabel = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(14), title: "优惠组合", fontColor: .black)
    }
    
    
    var groupGoodsList: [GroupGoodsModel] = [GroupGoodsModel]() {
        didSet{
//            if groupGoodsList == oldValue {
//                return
//            }
            setupCell()
        }
    }
    
    var selectedCell:SKUPropertyButton?
    
    var selectedGoodsItem:GroupGoodsModel? /// 选中组合
    
    private var cellArray = [SKUPropertyButton]()
    
    private func setupCell() {
        backView.removeSubviews()
        cellArray.removeAll()
        for (index, item) in self.groupGoodsList.enumerated() {
            let button = setupNameButton(title: item.comboName)
            button.frame = item.frame
            button.tag = index
            backView.addSubview(button)
            
            if item.comboPreSaleControl == .STOCK_NOT_ENOUGH {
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
            }else{
                button.setTitleColor(.x7A7A7A, for: .normal)
            }
            if self.selectedGoodsItem == item {
                self.selectedCell = button
                button.isSelected = true
                button.borderColor = .x046626
                button.statusLabel.backgroundColor = .x046626
            }
       
            cellArray.append(button)
        }
    }
    
    @objc func selectedCellClick(button: SKUPropertyButton) {
        if self.selectedCell == button {
            self.cancleSelectGoodsGroupBlock?()
            return
        }
        
        self.selectedCell?.isSelected = false
        self.selectedCell?.borderColor = .clear
        self.selectedCell?.statusLabel.backgroundColor = .adapterColor("#F1F1F1")
        
        button.isSelected = true
        button.borderColor = .x046626
        button.statusLabel.backgroundColor = .x046626
        self.selectedCell = button
        
        let selectedItem = groupGoodsList[button.tag]
        self.selectedGoodsItem = selectedItem
        self.selectedGoodsGroupBlock?(selectedItem)
    }
    
    func deSelectedCell() {
        self.selectedCell?.isSelected = false
        self.selectedCell?.borderColor = .clear
        self.selectedCell?.statusLabel.backgroundColor = .adapterColor("#F1F1F1")
        self.selectedCell = nil
        self.selectedGoodsItem = nil
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        contentView.clipsToBounds = true
        layoutUI()
    }
    
    private func layoutUI() {
        contentView.addSubviews([backView])
        backView.snp.makeConstraints { make in
            make.left.equalTo(16)
            make.right.equalTo(-16)
            make.top.equalTo(24)
            make.bottom.equalTo(-12)
        }
        
        contentView.addSubview(titleLabel)
        titleLabel.snp.makeConstraints { make in
            make.left.equalTo(backView).offset(16)
            make.top.equalTo(backView).offset(12)
            make.height.equalTo(22)
        }
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    private func setupNameButton(title: String) -> SKUPropertyButton {
        let nameButton = SKUPropertyButton().then { (button) in
            button.setTitle(title, for: .normal)
            button.addTarget(self, action: #selector(selectedCellClick), for: .touchUpInside)
        }
        return nameButton
    }
}


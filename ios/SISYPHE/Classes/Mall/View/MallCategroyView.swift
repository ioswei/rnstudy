//
//  MallCategroyView.swift
//  SISYPHE
//
//  Created by 王科茗 on 2023/11/21.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QWidthScreen
import let SiSYPHEBase.kMargin
import UIKit

class MallCategroyView: UIScrollView {
    var choseCateAction: ((MallCategroyModel) -> Void)?
    
    lazy var selCategroy = MallCategroyModel()
    
    /// 组合数据（包含全部）
    lazy var dataArray = [MallCategroyModel]()
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        backgroundColor = .white
        showsHorizontalScrollIndicator = false
        clipsToBounds = true
    }
    
    var selButton: UIButton = UIButton()
    var allButton: [UIButton] = [UIButton]()
    
    // 配置选中分类
    func configSelectedCategroy(categroys: [MallCategroyModel], selCategroy: MallCategroyModel?) {
        let allCateItem = MallCategroyView.fetchAllCategory()
        if selCategroy == nil {
            self.selCategroy = allCateItem
        } else {
            self.selCategroy = selCategroy!
        }
        
        dataArray.removeAll()
        dataArray.append(allCateItem)
        dataArray.append(contentsOf: categroys)
        
        /// 包含刷新
        setupNormalButtonsUI()
    }
    
    @objc func clickCategray(button: UIButton) {
        if button == selButton {
            return
        }
        selButtonStatus(selBtn: button)
        choseCateAction?(dataArray[button.tag])
    }
    
    func selButtonStatus(selBtn: UIButton) {
        selButton.isSelected = false
        selButton.borderWidth = 0
        selButton.backgroundColor = .adapterColor("#F0F0F0")
        
        selBtn.isSelected = true
        selBtn.borderWidth = 0.5
        selBtn.backgroundColor = .adapterColor("#F0F7F1")
        selButton = selBtn
        if contentSize.width <= QWidthScreen {
            return
        }
        /// 新增滚动效果
        var offsetX = selBtn.centerX - QWidthScreen * 0.5
        if offsetX <= 0 {
            offsetX = 0
        } else if offsetX >= contentSize.width - QWidthScreen {
            offsetX = contentSize.width - QWidthScreen
        }
        setContentOffset(CGPoint(x: offsetX, y: 0), animated: true)
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    /// 获取全部数据
    static func fetchAllCategory() -> MallCategroyModel {
        let secondItem = MallCategroyModel()
        secondItem.categoryContentName = "全部"
        secondItem.categoryContentId = ""
        return secondItem
    }
    
    /// 初始化非文创UI
    func setupNormalButtonsUI() {
        allButton.removeAll()
        removeSubviews()
        
        let leftMargin: CGFloat = kMargin
        let rightMargin: CGFloat = kMargin
        let topMargin: CGFloat = 12
        let bottomMargin: CGFloat = 12
        let space: CGFloat = 12
        let height: CGFloat = 28
        var lastView: UIButton?
        var x: CGFloat = space
        var selectBtn: UIButton?
        
        let contentView: UIView = UIView()
        addSubview(contentView)
        contentView.snp.makeConstraints { make in
            make.left.top.bottom.right.equalTo(0)
            make.height.equalToSuperview()
        }
        
        for (index, cateItem) in dataArray.enumerated() {
            let titleWidth = NSString(string: cateItem.categoryContentName).boundingRect(
                with: CGSize(width: .greatestFiniteMagnitude, height: 28.0),
                options: [.usesFontLeading, .usesLineFragmentOrigin],
                attributes: [.font: UIFont.xRegular(14)],
                context: nil
            ).width
            let width = titleWidth + 24
            
            let cellButton = UIButton(frame: .zero)
            cellButton.qk.setProperty(font: .xRegular(14), title: cateItem.categoryContentName, fontColor: .adapterColor("#484848"))
            cellButton.backgroundColor = .adapterColor("#F0F0F0")
            cellButton.tag = index
            cellButton.addTarget(self, action: #selector(clickCategray), for: .touchUpInside)
            cellButton.cornerRadius = height * 0.5
            cellButton.borderWidth = 0
            cellButton.borderColor = .x046626
            cellButton.setTitleColor(.adapterColor("#046626"), for: .selected)
            
            if cateItem.categoryContentId == selCategroy.categoryContentId {
                selectBtn = cellButton
            }
            
            contentView.addSubview(cellButton)
            cellButton.snp.makeConstraints { make in
                make.top.equalTo(topMargin)
                make.bottom.equalTo(-bottomMargin)
                make.height.equalTo(height)
                make.width.equalTo(width)
                if index == 0 {
                    make.left.equalTo(leftMargin)
                } else {
                    if let lastView = lastView {
                        make.left.equalTo(lastView.snp.right).offset(space)
                    }
                }
                if index + 1 == dataArray.count {
                    make.right.equalTo(-rightMargin)
                }
            }
            lastView = cellButton
            x = x + width + space
            allButton.append(cellButton)
        }
        layoutIfNeeded()
        if let selectBtn = selectBtn {
            selButtonStatus(selBtn: selectBtn)
        }
    }
}

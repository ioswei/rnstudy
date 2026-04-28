//
//  FirstCategroyPopView.swift
//  SISYPHE
//
//  Created by Link on 2023/3/3.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//


import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QWidthScreen
import UIKit

class FirstCategroyPopView: CategrayBasePopView {
    var choseCateAction:((Category)->Void)?
    
    lazy var contentView = UIView().then { view in
        view.frame = CGRect(x: (QWidthScreen-325)*0.5, y: NavBarHeight-5, width: 325, height: 109)
        view.isUserInteractionEnabled = true
    }
    
    lazy var backImageView = UIImageView().then { imageView in
        imageView.image = R.image.first_level_pop()
        imageView.tag = 100
    }
    
    lazy var buttonContentView = UIView().then { view in}
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        addSubview(contentView)
        contentView.addSubview(backImageView)
        backImageView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        setupButtonsUI()
    }
    
    var selButton: UIButton = UIButton()
    var allButton: [UIButton] = [UIButton]()
    // 全部分类
    let allCategrayItem = Category.root.childList
    
//    // 选择分类
//    lazy var selectCategroy = Category() {
//        didSet{
//            
//        }
//    }
    
    // 配置选中分类
    func configSelectedCategroy(categroy: Category) {
        for (index, item) in self.allCategrayItem.enumerated() {
            if categroy.categoryCode == item.categoryCode {
                self.selButtonStatus(selBtn: allButton[index])
                break
            }
        }
    }
    
    @objc func clickCategray(button: UIButton) {
//        if button == self.selButton {
//            return
//        }
//        self.selectCategroy = allCategrayItem[button.tag]
        selButtonStatus(selBtn: button)
        self.choseCateAction?(allCategrayItem[button.tag])
        self.dismiss()
    }
    
    func selButtonStatus(selBtn: UIButton) {
        self.selButton.isSelected = false
        self.selButton.borderWidth = 0
        self.selButton.backgroundColor = .adapterColor("#F0F0F0")
        
        selBtn.isSelected = true
        selBtn.borderWidth = 0.5
        selBtn.backgroundColor = .adapterColor("#F0F7F1")
        self.selButton = selBtn
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    func setupButtonsUI() {
        for view in contentView.subviews {
            if view.tag != 100 {
                view.removeFromSuperview()
            }
        }
        var x:CGFloat = 16
        var y:CGFloat = 20
        let height:CGFloat = 28
        
        for (index, cateItem) in allCategrayItem.enumerated() {
            let titleWidth = NSString(string: cateItem.categoryName).boundingRect(
                with: CGSize(width: .greatestFiniteMagnitude, height: 28.0),
                options: [.usesFontLeading, .usesLineFragmentOrigin],
                attributes: [.font: UIFont.xRegular(14)],
                context: nil
            ).width
            let width = titleWidth+24
            let maxX = x + width
            if maxX > contentView.width - 16 {
                x = 16
                y = y + height + 12
            }
            let frame = CGRect(x: x, y: y, width: titleWidth+24, height: height)
            x = x + width + 8
            
            let cellButton = UIButton.init(frame: frame)
            cellButton.qk.setProperty(font: .xRegular(14), title: cateItem.categoryName, fontColor: .adapterColor("#484848"))
            cellButton.backgroundColor = .adapterColor("#F0F0F0")
            cellButton.tag = index
            cellButton.addTarget(self, action: #selector(clickCategray), for: .touchUpInside)
            cellButton.cornerRadius = height*0.5
            cellButton.borderWidth = 0
            cellButton.borderColor = .x046626
            cellButton.setTitleColor(.adapterColor("#046626"), for: .selected)
            
            contentView.addSubview(cellButton)
            if index == allCategrayItem.count - 1 {
                contentView.height = cellButton.bottom+21
            }
            allButton.append(cellButton)
        }
    }
}

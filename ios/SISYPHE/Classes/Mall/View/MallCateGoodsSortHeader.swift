//
//  MallCateGoodsSortHeader.swift
//  SISYPHE
//
//  Created by 王科茗 on 2023/11/21.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import typealias SiSYPHEBase.Function
import UIKit

enum CategroyListLayout: Int {
    case list = 0
    case cube
}

class MallCateGoodsSortHeader: UIView {
    var sortAction: ((MallSortType) -> Void)?
    var filterAction: Function?
    var layoutUIAction: ((CategroyListLayout) -> Void)?
    
    // 排序数组
    let sortArray = [MallSortType.normal, MallSortType.recent, MallSortType.sell]
    var buttonArray: [UIButton] = [UIButton]()
    var selButton: UIButton = UIButton()
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        viewLayout()
        bindActions()
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    override func layoutSubviews() {
        super.layoutSubviews()
    }
    
    func selSortArray(type: MallSortType) {
        switch type {
        case .normal:
            choseSortAction(sender: buttonArray[0])
        case .recent:
            choseSortAction(sender: buttonArray[1])
        case .sell:
            choseSortAction(sender: buttonArray[2])
        }
    }
    
    func viewLayout() {
        backgroundColor = .xFAFAFA
        isSkeletonable = true
        addSubviews([moreButton])
        moreButton.snp.makeConstraints { maker in
            maker.right.equalTo(-54)
            maker.height.equalTo(46)
            maker.top.equalTo(4)
        }
        
        for (index, item) in sortArray.enumerated() {
            let cell = UIButton(type: .custom)
            cell.qk.setProperty(font: .xRegular(14), title: item.sortName(), fontColor: .x7A7A7A)
            cell.setTitleColor(.adapterColor("#D7A462"), for: .selected)
            cell.tag = index
            cell.addTarget(self, action: #selector(clickSortAction), for: .touchUpInside)
            cell.frame = CGRect(x: 8 + 44.fit * CGFloat(index), y: 4, width: 44.fit, height: 46)
            if index == 0 {
                cell.isSelected = true
                selButton = cell
            }
            addSubview(cell)
            buttonArray.append(cell)
        }
        
        addSubview(layoutUIButton)
        layoutUIButton.snp.makeConstraints { make in
            make.right.equalTo(-16)
            make.height.width.equalTo(24)
            make.centerY.equalTo(self.moreButton)
        }
        layoutUIButton.si.setEnlargeEdge(top: 10, bottom: 10, left: 10, right: 10)
    }
    
    private func bindActions() {
        moreButton.addTarget(self, action: #selector(moreClick), for: .touchUpInside)
    }
    
    // 点击排序
    func choseSortAction(sender: UIButton) {
        if sender == selButton {
            return
        }
        sender.isSelected = true
        selButton.isSelected = false
        selButton = sender
    }
    
    // 点击排序
    @objc func clickSortAction(sender: UIButton) {
        if sender == selButton {
            return
        }
        sender.isSelected = true
        selButton.isSelected = false
        selButton = sender
        sortAction?(sortArray[sender.tag])
    }
    
    // 更多条件
    @objc func moreClick(sender: UIButton) {
        filterAction?()
    }
    
    // 切换布局事件
    @objc func changeLayoutAction(sender: UIButton) {
        sender.isSelected = !sender.isSelected
        if sender.isSelected {
            layoutUIAction?(CategroyListLayout.cube)
        } else {
            layoutUIAction?(CategroyListLayout.list)
        }
    }
    
    lazy var moreButton = self.createButton().then { button in
        button.setTitle("更多筛选", for: .normal)
    }
    
    lazy var layoutUIButton = NoHighlightButton(type: .custom).then { button in
        button.setImage(UIImage(named: "change_list_icon_cube"), for: .normal)
        button.setImage(UIImage(named: "change_list_icon_list"), for: .selected)
        button.addTarget(self, action: #selector(changeLayoutAction), for: .touchUpInside)
    }
    
    private func createButton() -> FilterButton {
        let button = FilterButton()
        button.adjustsImageWhenHighlighted = false
        button.setTitleColor(.x7A7A7A, for: .normal)
        button.setTitleColor(UIColor.xD7A462, for: .selected)
        button.titleLabel?.font = .xRegular(14)
        button.titleLabel?.lineBreakMode = .byTruncatingTail
        button.setImage(R.image.good_sort_arrow_down(), for: .normal)
        button.setImage(R.image.good_sort_arrow_down_hi(), for: .selected)
        return button
    }
}

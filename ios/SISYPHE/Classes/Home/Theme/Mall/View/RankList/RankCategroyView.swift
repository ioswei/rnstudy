//
//  RankCategroyView.swift
//  SISYPHE
//
//  Created by Link on 2023/3/14.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//


import let SiSYPHEBase.QWidthScreen
import UIKit

class RankCategroyView: UIView {
    // 点击分类回调
    var selCategroyIndex: ((Int) -> Void)?
    
    var selButton: UIButton = UIButton()
    lazy var allButton: [UIButton] = [UIButton]()
    
    var contentView = UIScrollView().then { scrollView in
        scrollView.showsHorizontalScrollIndicator = false
    }
    
    /// 分类名称
    var cateNames = [String]() {
        didSet{
            if oldValue == cateNames {
                return
            }
            setupButtonsUI()
        }
    }
    
    /// 选中一个分类
    func setupSelIndex(index: Int) {
        if allButton.count > index {
            let button = allButton[index]
            selButtonStatus(selBtn: button)
            let maxX = button.x + button.width
            if maxX > QWidthScreen - 6 {
                contentView.setContentOffset(CGPoint(x: maxX-QWidthScreen*0.5+button.width*0.5, y: 0), animated: false)
            } else {
                contentView.setContentOffset(CGPoint(x: 0, y: 0), animated: false)
            }
        }
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        addSubview(contentView)
        contentView.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.height.equalTo(50)
            make.centerY.equalToSuperview()
        }
        setupButtonsUI()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    @objc func clickCategray(sender: UIButton) {
        selButtonStatus(selBtn: sender)
        self.selCategroyIndex?(sender.tag)
    }

    func selButtonStatus(selBtn: UIButton) {
        selButton.isSelected = false
        selButton.borderWidth = 0
        selButton.backgroundColor = .adapterColor("#F0F0F0")
        selButton.titleLabel?.font = .xRegular(12)

        selBtn.isSelected = true
        selBtn.borderWidth = 0.5
        selBtn.backgroundColor = .adapterColor("#F0F7F1")
        selBtn.titleLabel?.font = .xMedium(12)
        selButton = selBtn
    }
    
    func setupButtonsUI() {
        contentView.removeSubviews()
        var x: CGFloat = 16
        let y: CGFloat = 11
        let height: CGFloat = 28

        let arr = cateNames

        for (index, cateItem) in arr.enumerated() {
            let titleWidth = NSString(string: cateItem).boundingRect(
                with: CGSize(width: .greatestFiniteMagnitude, height: height),
                options: [.usesFontLeading, .usesLineFragmentOrigin],
                attributes: [.font: UIFont.xRegular(12)],
                context: nil
            ).width
            let width = titleWidth + 24
            let frame = CGRect(x: x, y: y, width: width, height: height)
            x = x + width + 12

            let cellButton = UIButton(frame: frame)
            cellButton.qk.setProperty(font: .xRegular(12), title: cateItem, fontColor: .adapterColor("#000000"))
            cellButton.backgroundColor = .adapterColor("#F0F0F0")
            cellButton.tag = index
            cellButton.addTarget(self, action: #selector(clickCategray), for: .touchUpInside)
            cellButton.cornerRadius = height * 0.5
            cellButton.borderWidth = 0
            cellButton.borderColor = .x046626
            cellButton.setTitleColor(.adapterColor("#046626"), for: .selected)

            contentView.addSubview(cellButton)
            if index == arr.count - 1 {
                contentView.contentSize = CGSize(width: cellButton.right + 16, height: height)
            } else if index == 0 {
                selButtonStatus(selBtn: cellButton)
            }
            allButton.append(cellButton)
        }
    }
}

//
//  SSNewGoodsCategroyView.swift
//  SISYPHE
//
//  Created by blank on 2023/6/14.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//


import let SiSYPHEBase.QWidthScreen
import UIKit

class SSNewGoodsCategroyView: UIView {
    // 点击分类回调
    var selCategroyIndex: ((Int) -> Void)?

    var selButton: UIButton = UIButton()
    lazy var allButton: [UIButton] = [UIButton]()

    var contentView = UIScrollView().then { scrollView in
        scrollView.showsHorizontalScrollIndicator = false
    }

    /// 分类名称
    var cateNames = [SSNBookModel]() {
        didSet {
            if oldValue == cateNames {
                return
            }
            setupButtonsUI()
        }
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        addSubview(contentView)
        contentView.snp.makeConstraints { make in
            make.left.right.bottom.top.equalToSuperview()
            make.height.equalTo(32 + 12 + 12)
        }
        setupButtonsUI()
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    @objc func clickCategray(sender: UIButton) {
        selButtonStatus(selBtn: sender)
        selCategroyIndex?(sender.tag)
    }

    /// 选中一个分类
    func setupSelIndex(index: Int) {
        if allButton.count > index {
            let button = allButton[index]
            selButtonStatus(selBtn: button)
        }
    }
    
    func selButtonStatus(selBtn: UIButton) {
        selButton.isSelected = false
        selButton.borderWidth = 0
        selButton.backgroundColor = .xF0F0F0
        selButton.titleLabel?.font = .xRegular(14)

        selBtn.isSelected = true
        selBtn.borderWidth = 0.5
        selBtn.backgroundColor = .adapterColor("#ECF4F0")
        selBtn.titleLabel?.font = .xRegular(14)
        selButton = selBtn

        if contentView.contentSize.width <= QWidthScreen {
            return
        }
        var offsetX = selBtn.centerX - QWidthScreen * 0.5
        if offsetX <= 0 {
            offsetX = 0
        } else if offsetX >= contentView.contentSize.width - QWidthScreen {
            offsetX = contentView.contentSize.width - QWidthScreen
        }
        contentView.setContentOffset(CGPoint(x: offsetX, y: 0), animated: true)
    }

    func setupButtonsUI() {
        contentView.removeSubviews()
        let left: CGFloat = 16
        let right: CGFloat = 16
        let top: CGFloat = 12
        let bottom: CGFloat = 12
        let height: CGFloat = 32
        let space: CGFloat = 8
        var lastButton: UIButton?

        let arr = cateNames

        for (index, cateItem) in arr.enumerated() {
            let titleWidth = NSString(string: cateItem.name).boundingRect(
                with: CGSize(width: .greatestFiniteMagnitude, height: height),
                options: [.usesFontLeading, .usesLineFragmentOrigin],
                attributes: [.font: UIFont.xRegular(14)],
                context: nil
            ).width
            let width = titleWidth + 24

            let cellButton = UIButton(frame: .zero)
            cellButton.qk.setProperty(font: .xRegular(14), title: cateItem.name, fontColor: .adapterColor("#000000"))
            cellButton.backgroundColor = .adapterColor("#F0F0F0")
            cellButton.tag = index
            cellButton.addTarget(self, action: #selector(clickCategray), for: .touchUpInside)
            cellButton.cornerRadius = height * 0.5
            cellButton.borderWidth = 0
            cellButton.borderColor = .x046626
            cellButton.setTitleColor(.adapterColor("#046626"), for: .selected)

            contentView.addSubview(cellButton)

            cellButton.snp.makeConstraints { make in
                if let lastButton = lastButton {
                    make.left.equalTo(lastButton.snp.right).offset(space)
                } else {
                    make.left.equalToSuperview().offset(left)
                }
                make.top.equalTo(top)
                make.bottom.equalTo(-bottom)
                make.width.equalTo(width)
                make.height.equalTo(height)
                if index == arr.count - 1 {
                    make.right.equalToSuperview().offset(-right)
                }
            }
            lastButton = cellButton
            allButton.append(cellButton)
        }
        layoutIfNeeded()
    }
}

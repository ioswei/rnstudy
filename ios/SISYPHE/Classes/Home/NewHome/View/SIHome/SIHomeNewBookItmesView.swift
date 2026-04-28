//
//  SIHomeNewBookItmesView.swift
//  SISYPHE
//
//  Created by blank on 2024/4/29.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import SiSYPHEUIKit
import UIKit

/// 新书内部标签组
class SIHomeNewBookItmesView: UIView {
    static let lineHeight: CGFloat = 20.fit
    private var widthArray: [CGFloat] = []
    private var dataArray: [Any] = []

    /// 该控件显示的数量
    var displayQuantity = 0
    /// 按钮颜色
    var buttonColor: UIColor = .adapterColor("#FFFFFF", 0.7)

    var showWidth:CGFloat = 0.0
    var showHeight:CGFloat = 0.0

    override init(frame: CGRect) {
        super.init(frame: frame)
        viewLayout()
    }

    required init?(coder: NSCoder) {
        super.init(coder: coder)
        viewLayout()
    }

    func viewLayout() {
        backgroundColor = .clear
    }

    /// 重置数据
    /// - Parameter array: 数据
    func reoladData(with array: [Any]) {
        superview?.layoutIfNeeded()
        dataArray.removeAll()
        widthArray.removeAll()
        dataArray = array
        displayQuantity = 0
        subviews.forEach { button in
            if let button = button as? NoHighlightButton {
                button.removeFromSuperview()
            }
        }
        for index in 0 ..< dataArray.count {
            var string = ""
            if let model = dataArray[index] as? String {
                string = model
            } else if let model = dataArray[index] as? SIHomeCategoryLabelModel {
                string = model.categoryName
            }
            let width = string.si.widthForComment(font: UIFont.font_label_03_400()) + SpacingMacro.spacing_xs * 2
            widthArray.append(max(40.fit, width))
        }
        setUpMenuButton()
    }

    /// 展开按钮
    private func setUpMenuButton() {
        var lastButton: NoHighlightButton?
        let height = HomeNewBookItmesView.lineHeight
        let itmeSpace = SpacingMacro.spacing_xxs
        let lineSpace = SpacingMacro.spacing_xxs
        let maxEnd = showWidth
        var xEnd = 0.0
        var yEnd = 0.0

        for index in 0 ..< dataArray.count {
            let button = NoHighlightButton()
            //            button.addTarget(self, action: #selector(menuButtonAction(button:)), for: .touchUpInside)
            if let model = dataArray[index] as? String {
                // 出版社
                button.setTitle(model, for: .normal)
                button.setTitleColor(.color_line_white_1, for: .selected)
                button.setTitleColor(.color_line_white_1, for: .normal)
                button.backgroundColor = .adapterColor("#000000", 0.4)
            } else if let model = dataArray[index] as? SIHomeCategoryLabelModel {
                // 分类
                button.setTitle(model.categoryName, for: .normal)
                button.setTitleColor(UIColor.color_text_icon_black_2, for: .selected)
                button.setTitleColor(UIColor.color_text_icon_black_2, for: .normal)
                button.backgroundColor = buttonColor
            }
            button.titleLabel?.font = .font_label_03_400()
            button.si.viewRadius(4)
            button.tag = 100 + index
            addSubview(button)
            if let lastButton = lastButton, yEnd + lineSpace + height > showHeight && (xEnd + widthArray[index] > maxEnd) {
                // 需要换行
                // 换行已经超过显示的最高度
                lastButton.snp.makeConstraints { make in
                    make.bottom.equalToSuperview()
                }
//                let bottomConstraint = NSLayoutConstraint(item:lastButton, attribute: .bottom, relatedBy: .equal, toItem: self, attribute: .notAnAttribute, multiplier: 1.0, constant: 18)
//                lastButton.addConstraint(bottomConstraint)
                break
            } else {
                displayQuantity = displayQuantity + 1
                addButton()
            }

            func addButton() {
                button.snp.makeConstraints { make in
                    if let lastButton = lastButton {
                        if xEnd + widthArray[index] > maxEnd {
                            // 需要换行
                            make.left.equalToSuperview()
                            make.top.equalTo(lastButton.snp.bottom).offset(lineSpace)
                            xEnd = 0 // 重置x
                            yEnd = yEnd + lineSpace + height
                        } else {
                            make.left.equalTo(lastButton.snp.right).offset(itmeSpace)
                            make.top.equalTo(lastButton.snp.top)
                        }
                        if index == dataArray.count - 1 {
                            // 最后一个
                            make.bottom.equalToSuperview()
                        } 
                    } else {
                        // 第一个
                        make.left.top.equalToSuperview()
                        yEnd = height
                    }
                    make.width.equalTo(widthArray[index])
                    make.height.equalTo(height)
                }
                xEnd = widthArray[index] + xEnd + itmeSpace
                lastButton = button
            }
        }
    }
}

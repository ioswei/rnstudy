//
//  HomeNewBookItmesView.swift
//  SISYPHE
//
//  Created by blank on 2023/12/8.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

/// 新书内部标签组
class HomeNewBookItmesView: UIView {
    static let lineHeight: CGFloat = 19.fit
    private var widthArray: [CGFloat] = []
    private var dataArray: [String] = []

    /// 出版社品牌索引
    var publishCompanyIndex: Int?
    /// 该控件显示的数量
    var displayQuantity = 0
    /// 按钮颜色
    var buttonColor: UIColor = .adapterColor("#FFFFFF", 0.8)
    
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
    func reoladData(with array: [String]) {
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
            var width = dataArray[index].si.widthForComment(font: UIFont.xMedium(10.fit)) + 12
            if width < 52.fit {
                width = 52.fit
            }
            widthArray.append(max(24, width))
        }
        setUpMenuButton()
    }

    /// 展开按钮
    private func setUpMenuButton() {
        var lastButton: NoHighlightButton?
        let height = HomeNewBookItmesView.lineHeight
        let itmeSpace = 4.00
        let lineSpace = 8.00
        let maxEnd = frame.size.width
        var xEnd = 0.0
        var yEnd = 0.0

        for index in 0 ..< dataArray.count {
            let button = NoHighlightButton()
//            button.addTarget(self, action: #selector(menuButtonAction(button:)), for: .touchUpInside)
            button.setTitle(dataArray[index], for: .normal)
            if let publishCompanyIndex = publishCompanyIndex, index == publishCompanyIndex {
                // 出版社
                button.setTitleColor(.color_text_icon_white_1, for: .selected)
                button.setTitleColor(.color_text_icon_white_1, for: .normal)
                button.titleLabel?.font = .xRegular(10.fit)
                button.backgroundColor = .adapterColor("#000000", 0.8)
                button.si.viewRadius(2)
            } else {
                button.setTitleColor(.x333333, for: .selected)
                button.setTitleColor(.x333333, for: .normal)
                button.titleLabel?.font = .xRegular(10.fit)
                button.backgroundColor = buttonColor
                button.si.viewRadius(2)
            }
            button.tag = 100 + index
            addSubview(button)
            if let _ = lastButton, yEnd + lineSpace + height > frame.size.height && (xEnd + widthArray[index] > maxEnd) {
                // 需要换行
                // 换行已经超过显示的最高度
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

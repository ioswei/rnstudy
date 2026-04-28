//
//  WinWillThemeCell.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/5/24.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//


import let SiSYPHEBase.QWidthScreen
import UIKit
import SnapKit
import Then

class WinWillThemeCell: UITableViewCell {
    
    private static let buttonTag = 1000
    
    private static let contentWidth = QWidthScreen - 40
    private static let singleHeight = contentWidth * (104.0 / 335.0)
    private static let largeLength = (contentWidth - 20) * (195.0 / 315.0)
    private static let smallWidth = (contentWidth - 20) * (120.0 / 315.0)
    private static let smallHeight = largeLength * (104.0 / 195.0)
    
    class var height: CGFloat {
        return (self.singleHeight + self.largeLength + self.smallHeight) * 2 + 190
    }
    
    let titleView = WinWillDetailCellTitleView().then { view in
        let attributedText = NSAttributedString(string: "「主题探索」", attributes: [.kern: 3])
        view.titleLabel.attributedText = attributedText
    }
    
    private lazy var buttons = [UIButton]()
    
    var themeClosure: ((Int) -> Void)?
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.backgroundColor = .clear
        self.selectionStyle = .none
        self.contentView.addSubview(self.titleView)
        self.titleView.snp.makeConstraints { maker in
            maker.top.equalToSuperview().offset(16)
            maker.centerX.equalToSuperview()
        }
        self.assembleGridView()
    }
    
    func assembleGridView() {
        self.buttons.removeAll()
        let grid = UIView()
        grid.backgroundColor = .clear
        self.contentView.addSubview(grid)
        grid.snp.makeConstraints { maker in
            maker.top.equalTo(self.titleView.snp.bottom).offset(20)
            maker.leading.equalToSuperview().offset(20)
            maker.trailing.equalToSuperview().offset(-20)
            maker.bottom.equalToSuperview().offset(-16)
        }
        
        for index in 0 ..< 10 {
            let button = ThemeButton(direction: [0, 2, 3, 7, 8, 9].contains(index) ? .horizontal : .vertical)
            button.cornerRadius = 4
            button.tag = Self.buttonTag + index
            button.addTarget(self, action: #selector(themeButtonClicked(_:)), for: .touchUpInside)
            button.setBackgroundWinWillImage("winwill-theme-\(index)", for: .normal)
            grid.addSubview(button)
            self.buttons.append(button)
            self.makeButtonConstraints(at: index)
        }
    }
    
    func makeButtonConstraints(at index: Int) {
        let button = self.buttons[index]
        if index == 0 {
            button.snp.makeConstraints { maker in
                maker.leading.top.equalToSuperview()
                maker.width.equalTo(Self.contentWidth)
                maker.height.equalTo(Self.singleHeight)
            }
        } else {
            switch index {
            case 1:
                let preButton = self.buttons[0]
                button.snp.makeConstraints { maker in
                    maker.leading.equalToSuperview()
                    maker.top.equalTo(preButton.snp.bottom).offset(20)
                    maker.width.height.equalTo(Self.largeLength)
                }
            case 2:
                let preButton = self.buttons[1]
                button.snp.makeConstraints { maker in
                    maker.trailing.equalToSuperview()
                    maker.top.equalTo(preButton)
                    maker.width.equalTo(Self.smallWidth)
                    maker.height.equalTo(Self.smallHeight)
                }
            case 3:
                let preButton = self.buttons[1]
                button.snp.makeConstraints { maker in
                    maker.leading.equalToSuperview()
                    maker.top.equalTo(preButton.snp.bottom).offset(20)
                    maker.width.equalTo(Self.largeLength)
                    maker.height.equalTo(Self.smallHeight)
                }
            case 4:
                let preButton = self.buttons[3]
                button.snp.makeConstraints { maker in
                    maker.left.equalTo(preButton.snp.right).offset(20)
                    maker.bottom.equalTo(preButton)
                    maker.width.equalTo(Self.smallWidth)
                    maker.height.equalTo(Self.largeLength)
                }
            case 5:
                let preButton = self.buttons[3]
                button.snp.makeConstraints { maker in
                    maker.leading.equalToSuperview()
                    maker.top.equalTo(preButton.snp.bottom).offset(20)
                    maker.width.equalTo(Self.smallWidth)
                    maker.height.equalTo(Self.largeLength)
                }
            case 6:
                let preButton = self.buttons[5]
                button.snp.makeConstraints { maker in
                    maker.trailing.equalToSuperview()
                    maker.top.equalTo(preButton)
                    maker.width.height.equalTo(Self.largeLength)
                }
            case 7:
                let preButton = self.buttons[5]
                button.snp.makeConstraints { maker in
                    maker.leading.equalToSuperview()
                    maker.top.equalTo(preButton.snp.bottom).offset(20)
                    maker.width.equalTo(Self.smallWidth)
                    maker.height.equalTo(Self.smallHeight)
                }
            case 8:
                let preButton = self.buttons[7]
                button.snp.makeConstraints { maker in
                    maker.trailing.equalToSuperview()
                    maker.top.equalTo(preButton)
                    maker.width.equalTo(Self.largeLength)
                    maker.height.equalTo(Self.smallHeight)
                }
            case 9:
                button.snp.makeConstraints { maker in
                    maker.leading.bottom.equalToSuperview()
                    maker.width.equalTo(Self.contentWidth)
                    maker.height.equalTo(Self.singleHeight)
                }
            default:
                break
            }
        }
    }
    
    @objc func themeButtonClicked(_ sender: UIButton) {
        let index = sender.tag - Self.buttonTag
        self.themeClosure?(index)
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func config(_ items: [WinWillLayoutItemModel]) {
        guard items.count == 10 else { return }
        self.buttons.enumerated().forEach { (index, button) in
            button.setTitle(items[index].title, for: .normal)
        }
    }
}

internal class ThemeButton: UIButton {
    
    enum Direction {
        case horizontal
        case vertical
    }
    
    private let themeLabel = UILabel().then { label in
        label.font = .sBold(16)
        label.textColor = .white
        label.numberOfLines = 0
    }
    
    required init(direction: Direction) {
        super.init(frame: .zero)
        self.addSubview(self.themeLabel)
        self.themeLabel.snp.makeConstraints { maker in
            if direction == .horizontal {
                maker.leading.equalToSuperview().offset(13)
                maker.top.equalToSuperview().offset(8)
                maker.trailing.equalToSuperview().offset(-13)
            } else {
                maker.leading.equalToSuperview().offset(13)
                maker.top.equalToSuperview().offset(11)
                maker.bottom.lessThanOrEqualTo(-13)
                maker.width.equalTo(17)
            }
        }
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    override func setTitle(_ title: String?, for state: UIControl.State) {
        self.themeLabel.text = title
    }
    
}

//
//  SKUActionTypeButton.swift
//  SISYPHE
//
//  Created by 张传海 on 2023/1/12.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//


import typealias SiSYPHEBase.FunctionParam
import typealias SiSYPHEBase.Function
import UIKit
import SiSYPHEUIKit

class SKUActionTypeButton: UIButton {
    
    /// 替换title的回调
    var changeTitleBlock: FunctionParam?
    
    /// 老的背景色
    var oldBackgroundColor: UIImage?
    /// 老的状态
    var oldState: UIControl.State?
    
    /// SKU 类型
    var skuActionType: SKUComponent.ActionStyle = .cart
    
    lazy var normalTitleLabel: UILabel = {
        let label = UILabel()
        label.font = .font_label_02_500()
        label.textAlignment = .center
        label.textColor = .white
        return label
    }()
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        addSubview(normalTitleLabel)
        normalTitleLabel.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets(top: 0, left: 0, bottom: 0, right: 0))
        }
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    override func setTitle(_ title: String?, for state: UIControl.State) {
        normalTitleLabel.text = title
    }
    
    override func setTitleColor(_ color: UIColor?, for state: UIControl.State) {
        normalTitleLabel.textColor = color
    }
    
    /// 设置title
    /// - Parameters:
    ///   - title: 标题
    ///   - state: 状态
    func sku_setTitle(_ title: String?, for state: UIControl.State) {
//        setTitle(title, for: state)
        normalTitleLabel.text = title
        oldBackgroundColor = backgroundImage(for: self.state)
        oldState = self.state
        changeTitleBlock?(title as Any)
    }
    
    func sku_updatePrice(_ price: String?) {
        if var title = normalTitleLabel.text?.components(separatedBy: "¥").first, let calcPrice = price {
            let attr = NSMutableAttributedString(string: "\(title.trim()) ")
            attr.append(calcPrice.formatCurrency())
            normalTitleLabel.attributedText = attr
        } else {
            if let title = normalTitleLabel.text?.components(separatedBy: "¥").first {
                normalTitleLabel.text = title
            }
        }
    }
    
    /// 还原按钮到之前的背景色
    func restoreBackgroundColor() {
        setBackgroundImage(oldBackgroundColor, for: oldState ?? .normal)
    }
    
}


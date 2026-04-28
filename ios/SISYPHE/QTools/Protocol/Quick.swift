//
//  Quick.swift
//  SISYPHE
//
//  Created by Somer.King on 2021/8/31.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import SnapKit

protocol Quick {}

extension Quick {
    /// 快速设置UI控件协议
    /// - Parameters:
    ///   - font: 字体大小
    ///   - title: 文字
    ///   - fontColor: 文字颜色
    ///   - superView: 在哪个父View
    ///   - frame: UI控件frame，可以传空
    ///   - closure: UI控件snp约束，可以传空
    func setProperty(font: UIFont, title: String, fontColor: UIColor, superView: UIView? = nil, frame: CGRect = .zero, closure: ((_ make: ConstraintMaker) -> Void)? = nil) {}

//    /// 快速创建分割线
//    /// - Parameters:
//    ///   - lineColor:
//    ///   - superView: 分割线父控件
//    ///   - frame: UI控件frame，可以传空
//    ///   - closure: UI控件snp约束，可以传空
//    func setupLineView(lineColor: UIColor, superView: View, frame: CGRect = .zero, closure: ((_ make: ConstraintMaker) -> Void)? = nil) {}
}

struct QuickButtonComponent: Quick {
    var button: UIButton
    init(button: UIButton) {
        self.button = button
    }

    func setProperty(font: UIFont, title: String, fontColor: UIColor, superView: UIView? = nil, frame: CGRect = .zero, closure: ((_ make: ConstraintMaker) -> Void)? = nil) {
        if button.frame == .zero {
            button.frame = frame
        }
        button.setTitle(title, for: .normal)
        button.setTitleColor(fontColor, for: .normal)
        button.titleLabel?.font = font
        
        if superView != nil {
            superView!.addSubview(button)
        }
        

        if closure != nil {
            button.snp.makeConstraints(closure!)
        }
    }
}

struct QuickLabelComponent: Quick {
    var label: UILabel
    init(label: UILabel) {
        self.label = label
    }

    func setProperty(font: UIFont, title: String, fontColor: UIColor, superView: UIView? = nil, frame: CGRect = .zero, closure: ((_ make: ConstraintMaker) -> Void)? = nil) {
        if label.frame == .zero {
            label.frame = frame
        }
        label.text = title
        label.textColor = fontColor
        label.font = font
        
        if superView != nil {
            superView!.addSubview(label)
        }
        
        if closure != nil {
            label.snp.makeConstraints(closure!)
        }
    }
}

//struct QuickLineViewComponent: Quick {
//    var view: UIView
//    init(view: UIView) {
//        self.view = view
//    }
//
//    func setupLineView(lineColor: UIColor, superView: View, frame: CGRect = .zero, closure: ((_ make: ConstraintMaker) -> Void)? = nil) {
//        view.backgroundColor = lineColor
//        superView.addSubview(view)
//        view.frame = frame
//        if closure != nil {
//            view.snp.makeConstraints(closure!)
//        }
//    }
//}

extension UIButton {
    var qk: QuickButtonComponent {
        return QuickButtonComponent(button: self)
    }
}

extension UILabel {
    var qk: QuickLabelComponent {
        return QuickLabelComponent(label: self)
    }
}


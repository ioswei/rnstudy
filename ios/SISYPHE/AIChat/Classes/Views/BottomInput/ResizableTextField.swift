//
//  ResizableTextField.swift
//  SISYPHE
//
//  Created by LuoHuanyu on 2024/11/21.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import SwiftUI
import UIKit

struct ResizableTextField: UIViewRepresentable {
    @Binding var text: String
    @Binding var dynamicHeight: CGFloat
    @Binding var maxHeight: CGFloat
    @Binding var focued: Bool
    var placeholder: String
    
    var onSubmit: () -> Void = {}
    
    class Coordinator: NSObject, UITextViewDelegate {
        var parent: ResizableTextField
        var isBecomingOrResigningFirstResponder: Bool = false
        var onSubmit: () -> Void = {}
        
        init(parent: ResizableTextField) {
            self.parent = parent
        }
        
        func textViewDidChange(_ textView: UITextView) {
            parent.text = textView.text
            ResizableTextField.recalculateHeight(view: textView, result: &self.parent.dynamicHeight)
            DispatchQueue.main.async {
                if self.parent.dynamicHeight > self.parent.maxHeight {
                    textView.isScrollEnabled = true
                    textView.layoutIfNeeded()
                } else {
                    textView.isScrollEnabled = false
                    textView.layoutIfNeeded()
                }
            }
        }
        
        func textViewDidBeginEditing(_ textView: UITextView) {
            isBecomingOrResigningFirstResponder = true
            DispatchQueue.main.async {
                self.parent.focued = true
                self.isBecomingOrResigningFirstResponder = false
            }
        }
        
        func textViewDidEndEditing(_ textView: UITextView) {
            isBecomingOrResigningFirstResponder = true
            DispatchQueue.main.async {
                self.parent.focued = false
                self.isBecomingOrResigningFirstResponder = false
            }
        }
        
        func textView(_ textView: UITextView, shouldChangeTextIn range: NSRange, replacementText text: String) -> Bool {
            if text == "\n" { // 检测到 Return 键
                print("Return 键被按下")
                if !textView.text.isEmpty {
                    isBecomingOrResigningFirstResponder = true
                    DispatchQueue.main.async {
                        self.parent.focued = false
                        self.isBecomingOrResigningFirstResponder = false
                        self.onSubmit()
                    }
                }
                return false // 禁止换行
            }
            return true
        }
        
    }
    
    func makeCoordinator() -> Coordinator {
        return Coordinator(parent: self)
    }
    
    func makeUIView(context: Context) -> PlaceholderTextView {
        let textView = PlaceholderTextView()
        textView.delegate = context.coordinator
        context.coordinator.onSubmit = onSubmit
        textView.isScrollEnabled = false
        textView.font = UIFont.systemFont(ofSize: 16)
        textView.textColor = UIColor.black
        textView.backgroundColor = UIColor.clear
        textView.placeholder = placeholder
        textView.setContentCompressionResistancePriority(.defaultLow, for: .horizontal)
        textView.contentInset = .zero
        textView.textContainerInset = UIEdgeInsets(top: 12, left: 6, bottom: 12, right: 12)
        textView.textContainer.lineFragmentPadding = 0 //左右間距
        textView.returnKeyType = .send
        textView.tintColor = .color_background_brand_primary_6
        return textView
    }
    
    func updateUIView(_ uiView: PlaceholderTextView, context: Context) {
        uiView.text = text
        DispatchQueue.main.async {
            ResizableTextField.recalculateHeight(view: uiView, result: &dynamicHeight)
            if maxHeight < dynamicHeight {
                uiView.isScrollEnabled = true
                uiView.layoutIfNeeded()
            } else {
                uiView.isScrollEnabled = false
                uiView.layoutIfNeeded()
            }
        }
        uiView.placeholder = placeholder
        
        if context.coordinator.isBecomingOrResigningFirstResponder {
            return
        }
        
        if focued {
            DispatchQueue.main.async {
                uiView.becomeFirstResponder()
            }
        } else if !focued {
            DispatchQueue.main.async {
                uiView.resignFirstResponder()
            }
        }
    }
    
    static func recalculateHeight(view: UITextView, result: inout CGFloat) {
        let size = view.sizeThatFits(CGSize(width: view.bounds.width, height: CGFloat.greatestFiniteMagnitude))
        //        result =  size.height
        result =  size.height <= 48  ? 48 : size.height
    }
    
    class PlaceholderTextView: UITextView {
        //
        //        // 设置可触摸区域的增大倍数
        //           var touchAreaInsets = UIEdgeInsets(top: -40, left: 0, bottom: -40, right: 0)
        //
        // 占位符标签
        private let placeholderLabel: UILabel = .init()
        
        // 占位符文本
        var placeholder: String = "" {
            didSet {
                placeholderLabel.text = placeholder
            }
        }
        override var text: String! {
            didSet {
                placeholderLabel.isHidden = !text.isEmpty
            }
        }
        
        // 占位符颜色
        var placeholderColor: UIColor = .lightGray {
            didSet {
                placeholderLabel.textColor = placeholderColor
            }
        }
        
        override var font: UIFont? {
            didSet {
                placeholderLabel.font = font
            }
        }
        
        override init(frame: CGRect, textContainer: NSTextContainer?) {
            super.init(frame: frame, textContainer: textContainer)
            commonInit()
        }
        
        required init?(coder: NSCoder) {
            super.init(coder: coder)
            commonInit()
        }
        
        var isFirstLoad: Bool = true
        
        private func commonInit() {
            // 配置占位符标签
            placeholderLabel.textColor = placeholderColor
            placeholderLabel.numberOfLines = 1
            placeholderLabel.font = font
            addSubview(placeholderLabel)
            
            // 监听文本变化
            NotificationCenter.default.addObserver(
                self,
                selector: #selector(hidePlaceholder),
                name: UITextView.textDidBeginEditingNotification,
                object: self
            )
            
            NotificationCenter.default.addObserver(
                self,
                selector: #selector(showPlaceholder),
                name: UITextView.textDidEndEditingNotification,
                object: self
            )
        }
        
        override func layoutSubviews() {
            super.layoutSubviews()
            placeholderLabel.frame = bounds.insetBy(dx: 6, dy: 0)
            updateTextAlignment()
        }
        
        @objc
        private func hidePlaceholder() {
            placeholderLabel.isHidden = true
        }
        
        @objc
        private func showPlaceholder() {
            if text.isEmpty {
                placeholderLabel.isHidden = false
            }
        }
        
        deinit {
            NotificationCenter.default.removeObserver(self)
        }
        
        private func updateTextAlignment() {
            guard self.font != nil else { return }
            
            let textHeight = self.sizeThatFits(CGSize(width: self.bounds.width, height: CGFloat.greatestFiniteMagnitude)).height
            let totalHeight = self.bounds.height
            if textHeight < totalHeight {
                // **单行文本，居中显示**
                self.textContainerInset = UIEdgeInsets(top: 14, left: 6, bottom: 10, right: 12)
            } else {
                // **多行文本，从顶部开始**
                self.textContainerInset = UIEdgeInsets(top: 12, left: 6, bottom: 12, right: 12)
            }
        }
        //        // 重写 hitTest 方法来增大可触摸区域
        //           override func hitTest(_ point: CGPoint, with event: UIEvent?) -> UIView? {
        //               let increasedRect = self.bounds.inset(by: touchAreaInsets) // 增大触摸区域
        //               if increasedRect.contains(point) {
        //                   return super.hitTest(point, with: event) // 如果点击区域在增加后的范围内，则继续响应触摸
        //               }
        //               return nil // 否则返回 nil，不响应触摸
        //           }
    }
}


extension UITextView {
    var totalLineCount: Int {
        guard let font = self.font else { return 0 }
        
        let text = self.text as NSString
        let textSize = text.boundingRect(
            with: CGSize(width: self.bounds.width - self.textContainerInset.left - self.textContainerInset.right, height: CGFloat.greatestFiniteMagnitude),
            options: .usesLineFragmentOrigin,
            attributes: [.font: font],
            context: nil
        )
        return Int(ceil(textSize.height / font.lineHeight))
    }
}

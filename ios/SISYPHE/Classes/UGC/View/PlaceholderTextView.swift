//
//  PlaceholderTextView.swift
//  SISYPHE
//
//  Created by 张晨曦 on 2022/11/30.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class PlaceholderTextView: UITextView {
    
    public var maxCount = 2000 //最大长度
    static let defaultPlaceholderColor: UIColor = {
        let textField = UITextField.init()
        textField.placeholder = " "
        let color = textField.value(forKeyPath: "placeholderLabel.textColor") as! UIColor
        return color
    }()
    
    private var needsUpdateFont = false
    
    static let observingKeys = ["attributedText", "bounds", "font", "frame", "text", "textAlignment", "textContainerInset"]
    
    var placeholder: String = "" {
        didSet {
            self.placeHolderTextView.text = placeholder
            self.updatePlaceholderTextView()
        }
    }
    
    var attributedPlaceholder: NSAttributedString = NSAttributedString() {
        didSet {
            self.placeHolderTextView.attributedText = attributedPlaceholder
            self.updatePlaceholderTextView()
        }
    }
    
    var placeholderColor: UIColor {
        set {
            self.placeHolderTextView.textColor = newValue
        }
        get {
            return self.placeHolderTextView.textColor ?? PlaceholderTextView.defaultPlaceholderColor
        }
    }
    
    private lazy var placeHolderTextView: UITextView = {
        
        var onceCode: UITextView = {
            let temp = UITextView()
            temp.textColor = PlaceholderTextView.defaultPlaceholderColor
            temp.isUserInteractionEnabled = false
            self.needsUpdateFont = true
//            self.updatePlaceholderTextView()
            
//            self.needsUpdateFont = false
            
            NotificationCenter.default.addObserver(self, selector: #selector(updatePlaceholderTextView), name: UITextView.textDidChangeNotification, object: self)
            
            for key in PlaceholderTextView.observingKeys {
                self.addObserver(self, forKeyPath: key, options: NSKeyValueObservingOptions.new, context: nil)
            }
            
            return temp
        }()
        
      return onceCode
    }()
    
    private lazy var countLab: UILabel = {
        let temp = UILabel()
        temp.text = "0/\(maxCount)"
        temp.textAlignment = .right
        self.insertSubview(temp, at: 0)
       return temp
    }()
    
    override func observeValue(forKeyPath keyPath: String?, of object: Any?, change: [NSKeyValueChangeKey : Any]?, context: UnsafeMutableRawPointer?) {
        self.updatePlaceholderTextView()
    }
    
    @objc private func updatePlaceholderTextView() {
        let count = (self.text?.count ?? 0)
        if count != 0 {
            self.placeHolderTextView.removeFromSuperview()
            if count > maxCount {
                self.countLab.text = "\(maxCount)/\(maxCount)"
                //禁止输入
                let textVStr = self.text as NSString;
                let str = textVStr.substring(to: maxCount)
                self.text = str;
            } else {
                self.countLab.text = "\(count)/\(maxCount)"
                self.countLab.textColor = UIColor.lightGray
            }
        } else {
            self.insertSubview(placeHolderTextView, at: 0)
             self.countLab.text = "0/\(maxCount)"
        }
        
        if self.needsUpdateFont {
//            self.placeHolderTextView.font = self.font
            self.placeHolderTextView.font = .xRegular(14)
            self.needsUpdateFont = false
        }
        self.placeHolderTextView.textAlignment = self.textAlignment
        self.placeHolderTextView.backgroundColor = UIColor.clear
        self.placeHolderTextView.textContainer.exclusionPaths = self.textContainer.exclusionPaths
        self.placeHolderTextView.textContainerInset = self.textContainerInset
        self.placeHolderTextView.frame = CGRect.init(x: 0, y: 0, width: self.bounds.size.width, height: self.bounds.size.height-25)
//        self.countLab.frame = CGRect.init(x: self.bounds.size.width - 50, y: self.bounds.size.height-25, width: 50, height: 25)
    }
    
    deinit {
        NotificationCenter.default.removeObserver(self)
        PlaceholderTextView.observingKeys.forEach{ (key) in
            self.removeObserver(self, forKeyPath: key)
        }
    }
}

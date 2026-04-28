//
//  ReadDynamicPublishInputContentView.swift
//  SISYPHE
//
//  Created by sy.best on 2023/3/23.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//


import class RxRelay.BehaviorRelay
import class RxSwift.Observable
import let SiSYPHEBase.QWidthScreen


import UIKit
import RxCocoa

/// 发布阅读状态-选择图片View
class ReadDynamicPublishInputContentView: UIView {
    let contentObservable = BehaviorRelay<String>(value: "")
    
    private var Content_MaxCount = 800 {
        didSet {
            updateContentCount()
        }
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        
        updateContentCount()
        
        setUI()
    }

    private func setUI() {
        // TextView
        addSubview(contentTextView)
        contentTextView.snp.makeConstraints { make in
            make.left.equalTo(12)
            make.right.equalTo(-16)
            make.top.equalTo(10)
            make.bottom.equalToSuperview().offset(-30)
        }
        
        // CountLabel
        addSubview(contentCountLabel)
        contentCountLabel.snp.makeConstraints { make in
            make.right.equalTo(-16)
            make.top.equalTo(contentTextView.snp.bottom).offset(12)
            make.height.equalTo(20)
        }
    }
    
    // MARK: - 方法
    // 更新内容
    private func updateContentCount() {
        let len = contentTextView.text.utf16.count
        if len > Content_MaxCount {
            self.contentCountLabel.text = "\(Content_MaxCount)/\(Content_MaxCount)"
            contentTextView.text = String(contentTextView.text.prefix(Content_MaxCount))
        } else {
            self.contentCountLabel.text = "\(len)" + "/\(Content_MaxCount)"
        }
    }
    
    // 内容换行处理
    private static func dealContent(cotent content: String?) -> String {
        var result = content ?? ""
        if result.trim().count > 0 {
            do {
                let regexReturn = "\r\r+"
                let replacementReturn = "\r\r"
                let regexLine = "\n\n+"
                let replacementLine = "\n\n"
                
                let prefixReturn = "^\n+"
                let lastReturn = "$\n+"
                let whiteLine = ""
                
                // 处理 /r
                var RE = try NSRegularExpression(pattern: regexReturn, options: .caseInsensitive)
                result = RE.stringByReplacingMatches(in: result, options: .reportProgress, range: NSRange(location: 0, length: result.count), withTemplate: replacementReturn)
                // 处理 /n
                RE = try NSRegularExpression(pattern: regexLine, options: .caseInsensitive)
                result = RE.stringByReplacingMatches(in: result, options: .reportProgress, range: NSRange(location: 0, length: result.count), withTemplate: replacementLine)
                
                RE = try NSRegularExpression(pattern: prefixReturn, options: .caseInsensitive)
                result = RE.stringByReplacingMatches(in: result, options: .reportProgress, range: NSRange(location: 0, length: result.count), withTemplate: whiteLine)
                
                RE = try NSRegularExpression(pattern: lastReturn, options: .caseInsensitive)
                result = RE.stringByReplacingMatches(in: result, options: .reportProgress, range: NSRange(location: 0, length: result.count), withTemplate: whiteLine)
            } catch {
                
            }
        }
        return result
    }
    
    // MARK: - 控件
    private lazy var contentTextView: PlaceholderTextView = {
        let tv = PlaceholderTextView()
        tv.font = .xRegular(14)
        tv.textColor = .adapterColor("#000000")
        
        let p = NSMutableParagraphStyle.init()
        p.lineSpacing = (22 - UIFont.xRegular(14).lineHeight)
        let attributedStr = NSMutableAttributedString(string: "你有特别想要记录下的阅读时刻吗？分享一下吧...")
        attributedStr.addAttribute(.font, value: UIFont.xRegular(14), range: NSRange(location: 0, length: attributedStr.length))
        attributedStr.addAttribute(NSAttributedString.Key.paragraphStyle, value: p, range: NSMakeRange(0, attributedStr.length))
        
        tv.attributedPlaceholder = attributedStr
        tv.placeholderColor = .adapterColor("#B2B2B2")
        tv.inputAccessoryView = doneAccessoryView
        tv.translatesAutoresizingMaskIntoConstraints = false
        tv.delegate = self
        return tv
    }()
    
    private lazy var doneAccessoryView: DoneAccessoryView = {
        let view = DoneAccessoryView()
        view.backgroundColor = .adapterColor("#FFFFFF", 0.9)
        view.frame = CGRect(x: 0, y: 0, width: QWidthScreen, height: 46)
        view.doneBlock = { [weak self] in
            guard let self = self else {return}
            self.contentTextView.resignFirstResponder()
        }
        return view
    }()
    
    private let contentCountLabel: UILabel = {
        let label = UILabel()
        label.font = .xRegular(12)
        label.textColor = .xB2B2B2
        return label
    }()

}

extension ReadDynamicPublishInputContentView: UITextViewDelegate {
    
    func textViewDidChange(_ textView: UITextView) {
        updateContentCount()
        // 更新输入内容
        contentObservable.accept(ReadDynamicPublishInputContentView.dealContent(cotent: textView.text))
    }
    
    func textView(_ textView: UITextView, shouldChangeTextIn range: NSRange, replacementText text: String) -> Bool {
        if text == "" {
            return true
        }
        if textView.text.utf16.count >= Content_MaxCount {
            QToast(message: "输入内容过长")
            return false
        }
        if range.location >= Content_MaxCount || (range.location + text.utf16.count) > Content_MaxCount {
            QToast(message: "输入内容过长")
            return false
        }
        return true
    }

}

//
//  NewBookListEditHeaderView.swift
//  SISYPHE
//
//  Created by blank on 2023/3/23.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import typealias SiSYPHEBase.FunctionParam
import var SiSYPHEBase.NavBarHeight
import typealias SiSYPHEBase.Function
import let SiSYPHEBase.QWidthScreen
import let SiSYPHEBase.kMargin

import UIKit
import RxKeyboard
import IQKeyboardManagerSwift


class NewBookListEditHeaderView: UICollectionReusableView {
    
    var editChangeEndBlock:FunctionParam?

    private let Content_MaxCount = 800
    
//    // 内容换行处理
//    private let regexReturn = "\r\r+"
//    private let replacementReturn = "\r\r"
//    private let regexLine = "\n\n+"
//    private let replacementLine = "\n\n"
//    
//    private let prefixReturn = "^\n+"
//    private let lastReturn = "$\n+"
//    private let whiteLine = ""
    
    private static let textViewMinHeight:CGFloat = 62
    private static let otherHeight:CGFloat = 118
    
    static let defaultHeight:CGFloat = NewBookListEditHeaderView.textViewMinHeight + NewBookListEditHeaderView.otherHeight
    
    private var textViewHeight:CGFloat = NewBookListEditHeaderView.textViewMinHeight
    
    private var keyboardVisibleHeight:CGFloat =  0
    
    var contentString = "" {
        didSet {
            if self.textView.text != contentString {
                self.textView.text = contentString
            }
        }
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        layoutUI()
    }
    
    required init?(coder: NSCoder) {
        super.init(coder: coder)
        layoutUI()
    }
    
    private func layoutUI() {
        self.backgroundColor = .white
      
        self.addSubviews([topView, titleLabel, lineView, textView, contentCountLabel, bottomLineView])
        
        topView.snp.makeConstraints { make in
            make.top.left.right.equalTo(0)
            make.height.equalTo(8)
        }
        
        titleLabel.snp.makeConstraints { make in
            make.left.equalTo(kMargin)
            make.top.equalTo(topView.snp.bottom).offset(kMargin)
        }
        
        lineView.snp.makeConstraints { make in
            make.left.equalTo(kMargin)
            make.right.equalTo(-kMargin)
            make.height.equalTo(0.5)
            make.top.equalTo(titleLabel.snp.bottom).offset(kMargin)
        }
        
        textView.snp.makeConstraints { make in
            make.left.equalTo(kMargin)
            make.right.equalTo(-kMargin)
            make.height.equalTo(NewBookListEditHeaderView.textViewMinHeight)
            make.top.equalTo(lineView.snp.bottom).offset(kMargin)
        }
        
        contentCountLabel.snp.makeConstraints { make in
            make.right.equalTo(textView.snp.right)
            make.top.equalTo(textView.snp.bottom)
        }
        
        bottomLineView.snp.makeConstraints { make in
            make.left.equalTo(lineView)
            make.right.equalTo(lineView)
            make.height.equalTo(lineView)
            make.top.equalTo(contentCountLabel.snp.bottom).offset(8)
            make.bottom.equalTo(-10)
        }

        RxKeyboard.instance.visibleHeight
            .drive(onNext: { [weak self] keyboardVisibleHeight in
                guard let self = self else { return }
                if keyboardVisibleHeight == 0 {
                    if let scrollView = self.getScrollView() {
                        scrollView.contentOffset = CGPoint.zero
                        if scrollView.superview != nil {
                            scrollView.snp.remakeConstraints { make in
                                make.edges.equalTo(UIEdgeInsets(top: NavBarHeight, left: 0, bottom: 0, right: 0))
                            }
                            self.si.getCurrentVC()?.view.layoutIfNeeded()
                        }
                    }
                } else {
                    self.keyboardVisibleHeight = keyboardVisibleHeight
                    if let scrollView = self.getScrollView() {
                        if scrollView.superview != nil {
                            scrollView.snp.remakeConstraints { make in
                                make.edges.equalTo(UIEdgeInsets(top: NavBarHeight, left: 0, bottom: keyboardVisibleHeight, right: 0))
                            }
                            self.si.getCurrentVC()?.view.layoutIfNeeded()
                        }
                    }
                }
            }).disposed(by: self.rx.disposeBag)
    }

    private func updateContentCount() {
        if textView.text.utf16.count > Content_MaxCount {
            self.contentCountLabel.text = "\(Content_MaxCount)/\(Content_MaxCount)"
            textView.text = String(textView.text.prefix(Content_MaxCount))
            contentString = textView.text
        } else {
            let len = textView.text.utf16.count
            self.contentCountLabel.text = "\(len)" + "/\(Content_MaxCount)"
        }
    }

    private func getHeight() -> CGFloat {
        return self.textViewHeight + NewBookListEditHeaderView.otherHeight
    }

    lazy var topView = UIView().then { view in
        view.backgroundColor = .xFAFAFA
    }

    lazy var titleLabel = UILabel().then { label in
        label.text = "# 那些对你影响深远的书"
        label.textColor = .adapterColor("#674520")
        label.rx.tap().subscribe(onNext: {_ in
            QToast(message: "活动主题无法修改哦")
        }).disposed(by: self.rx.disposeBag)
        label.font = .xMedium(16)
    }

    lazy var lineView = UIView().then { view in
        view.backgroundColor = .xF0F0F0
    }

    lazy var textView = PlaceholderTextView().then { textView in
        textView.placeholder = "哪些书曾经影响了你呢？讲讲你与这些书的故事吧..."
        textView.placeholderColor = .adapterColor("#B2B2B2")
        textView.maxCount = 800
        textView.font = .xRegular(14)
        textView.inputAccessoryView = doneAccessoryView
        textView.translatesAutoresizingMaskIntoConstraints = false
        textView.delegate = self
        textView.isScrollEnabled = false
    }

    lazy var doneAccessoryView: DoneAccessoryView = {
        let view = DoneAccessoryView()
        view.backgroundColor = .adapterColor("#FFFFFF", 0.9)
        view.frame = CGRect(x: 0, y: 0, width: QWidthScreen, height: 46)
        view.doneBlock = { [weak self] in
            guard let self = self else { return }
            self.textView.resignFirstResponder()
        }
        return view
    }()

    lazy var bottomLineView = UIView().then { view in
        view.backgroundColor = .xF0F0F0
    }
    
    lazy var contentCountLabel: UILabel = {
        let label = UILabel()
        label.text = "0/800"
        label.font = .xRegular(12)
        label.textColor = .xB2B2B2
        return label
    }()
    
}

extension NewBookListEditHeaderView: UITextViewDelegate {
    
    func textViewDidBeginEditing(_ textView: UITextView) {
        let cursorRect = textView.caretRect(for: textView.selectedTextRange?.end ?? UITextPosition())
        self.moveScrollView(fromRect: cursorRect, fromView: textView)
    }
    
    func textViewDidChange(_ textView: UITextView) {
        guard var string = textView.text else { return }
        contentString = string
        if string.trim().count > 0 {
//            do {
//                var RE = try NSRegularExpression(pattern: regexReturn, options: .caseInsensitive)
//                contentString = RE.stringByReplacingMatches(in: contentString, options: .reportProgress, range: NSRange(location: 0, length: contentString.count), withTemplate: replacementReturn)
//                // 处理 /n
//                RE = try NSRegularExpression(pattern: regexLine, options: .caseInsensitive)
//                contentString = RE.stringByReplacingMatches(in: contentString, options: .reportProgress, range: NSRange(location: 0, length: contentString.count), withTemplate: replacementLine)
//
//                RE = try NSRegularExpression(pattern: prefixReturn, options: .caseInsensitive)
//                contentString = RE.stringByReplacingMatches(in: contentString, options: .reportProgress, range: NSRange(location: 0, length: contentString.count), withTemplate: whiteLine)
//
//                RE = try NSRegularExpression(pattern: lastReturn, options: .caseInsensitive)
//                contentString = RE.stringByReplacingMatches(in: contentString, options: .reportProgress, range: NSRange(location: 0, length: contentString.count), withTemplate: whiteLine)
//            } catch {
//
//            }
        } else {
        }
        
        self.updateContentCount()
        
        self.editChangeEndBlock?(contentString)
        let oldSize = textView.frame.size
        let presetSize = CGSize.init(width: textView.frame.size.width, height: CGFloat.greatestFiniteMagnitude)
        let size = textView.sizeThatFits(presetSize)
        if size.height == oldSize.height {
            return
        }
        if size.height > NewBookListEditHeaderView.textViewMinHeight {
            self.textViewHeight = size.height
        } else {
            self.textViewHeight = NewBookListEditHeaderView.textViewMinHeight
        }
        
        textView.snp.updateConstraints { make in
            make.height.equalTo(self.textViewHeight)
        }
        self.layoutIfNeeded()
        self.getScrollView()?.layoutIfNeeded()
        self.size = CGSize(width: self.size.width, height: self.getHeight())

        let len = textView.text.utf16.count
        if textView.selectedRange.location == len {//判断光标是否为最后
            self.moveScrollView(fromRect: textView.frame, fromView: self)
        }
        
    }
    
    func textViewDidChangeSelection(_ textView: UITextView) {
        let cursorRect = textView.caretRect(for: textView.selectedTextRange?.end ?? UITextPosition())
        self.moveScrollView(fromRect: cursorRect, fromView: textView)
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
    
    private func getScrollView() ->UIScrollView? {
        var view:UIView = self
        repeat {
            if let superview = view.superview {
                view = superview
            } else {
                return nil
            }
        } while ((view as? UIScrollView) == nil)

        if let scrollView = view as? UIScrollView {
            return scrollView
        }
        return nil
    }
    
    /// 移动列表scrollView，避免键盘遮挡输入文字
    /// - Parameters:
    ///   - fromRect: 来自的某个View的rect
    ///   - fromView: 来自的某个View
    private func moveScrollView(fromRect: CGRect,fromView: UIView) {
        var ract = fromRect
        if fromRect.minX.isInfinite {
            ract.origin.x = 0
        }
        if fromRect.minY.isInfinite {
            ract.origin.y = 0
        }
        let textViewFrameToWindow = fromView.convert(ract, to: self.window)
        let space:CGFloat = 44
        if textViewFrameToWindow.size.height + textViewFrameToWindow.origin.y + space > self.keyboardVisibleHeight  {
            if let scrollView = self.getScrollView() {
                guard let textViewFrameToscrollView = self.window?.convert(textViewFrameToWindow, to: scrollView) else { return }
                let y = max(0, textViewFrameToscrollView.origin.y + textViewFrameToscrollView.size.height + space - self.keyboardVisibleHeight)
                scrollView.contentOffset = CGPoint(x: scrollView.contentOffset.x, y: y)
            }
        }
    }
    
}

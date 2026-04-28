//
//  QGlobalCommentView.swift
//  SISYPHE
//
//  Created by BANYAN on 2019/11/22.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//

/**
 主题书单底部评论视图
 */

import class RxSwift.PublishSubject
import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QHeightScreen

import IQKeyboardManagerSwift
import RxKeyboard
import UIKit

class QGlobalCommentView: UIView {
    var isUGCComment = false
    let viewModel = QViewModel()
    var limitModel: CommentLimitModel = .init()
    var isTextViewBecomeResponder: Bool = false
    
    let regexReturn = "\r+"
    let replacementReturn = "\r"
    let regexLine = "\n+"
    let replacementLine = "\n"
    
    // MARK: - Lifecycle
    
    deinit {
        NotificationCenter.default.removeObserver(self)
    }
    
    var fetchKeyboardVisibleHeight: CGFloat = 0.0
    override func layoutSubviews() {
        super.layoutSubviews()
        layer.shadowPath = UIBezierPath(rect: bounds).cgPath
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        
        backgroundColor = .white
        addShadow(ofColor: UIColor.adapterColor("#979797").withAlphaComponent(0.2),
                  radius: 2, offset: CGSize(width: 1.0, height: 0.0), opacity: 0.5)
        // Layoute
        addSubview(iconCommentTextView)
        addSubview(commentPlaceHolderLable)
        addSubview(commentTextView)
        // self.addSubview(sendButton)
        RxKeyboard.instance.visibleHeight
            .drive(onNext: { [weak self] keyboardVisibleHeight in
                guard let self = self else { return }
                self.fetchKeyboardVisibleHeight = keyboardVisibleHeight
                if self.superview != nil {
                    self.updateSelfFrame()
                } else {
                    self.updateSubFrame()
                }
                if self.fetchKeyboardVisibleHeight > 0 {
                    self.coverView?.alpha = 1
                } else {
                    self.isTextViewBecomeResponder = false
                    self.coverView?.alpha = 0
                    if self.commentTextView.text.isEmpty {
                        self.clear()
                    }
                }
            }).disposed(by: rx.disposeBag)
    }
    
    required init?(coder aDecoder: NSCoder) {
        super.init(coder: aDecoder)
    }
    
    var coverView: UIView?
    
    // MARK: - Getter
    
    lazy var iconCommentTextView = UIImageView().then { maker in
        maker.image = R.image.comment_edit()
    }
    
    lazy var commentPlaceHolderLable = UILabel().then { maker in
        maker.text = R.string.localizable.commentPlaceholder()
        maker.textColor = .xBlack(0.25)
        maker.text = "说点什么吧..."
        maker.font = .xLight(14)
    }
    
    lazy var commentTextView = TextViewMaster().then { maker in
        maker.delegate = self
        maker.maxLength = 800
        maker.backgroundColor = .clear
        maker.textColor = .black
        maker.font = .xRegular(14)
        maker.tintColor = .black
        maker.returnKeyType = .send
        maker.autocorrectionType = .yes
        maker.inputAccessoryView = nil
    }
    
    /// 唤醒输入框
    public func active(_ placeHolder: String, _ commentCode: String) {
        self.commentCode = commentCode
        commentPlaceHolderLable.text = placeHolder
        commentTextView.becomeFirstResponder()
    }
    
    /// 清空输入框
    public func clear() {
        commentCode = "0"
        commentTextView.text = ""
        commentPlaceHolderLable.text = "说点什么吧..."
        commentTextView.resignFirstResponder()
        iconCommentTextView.isHidden = !commentTextView.text.isEmpty
        commentPlaceHolderLable.isHidden = !commentTextView.text.isEmpty
    }
    
    // MARK: - Properties
    
    public let kCommentViewHeight: CGFloat = 49 + QHeightBottom
    public var textSubject = PublishSubject<String>()
    public var textCommentSubject = PublishSubject<(String, String)>()
    public var commentCode = "0"
}

extension QGlobalCommentView: TextViewMasterDelegate {
    public func textView(_ textView: UITextView, shouldChangeTextIn range: NSRange, replacementText text: String) -> Bool {
        if text == "\n" {
            if AuthShield.behaviors.contains(.comment) {
                QToast(message: "当前账号已被禁用评论功能")
                return false
            }
            
            let content = "\(commentTextView.text ?? "")"
            var commentContent = content.trimmingCharacters(in: .whitespaces)
            //            commentContent = commentContent.replacingOccurrences(of: "\n", with: "")
            // 准备对象
            
            do {
                // 处理 /r
                var RE = try NSRegularExpression(pattern: regexReturn, options: .caseInsensitive)
                commentContent = RE.stringByReplacingMatches(in: commentContent, options: .reportProgress, range: NSRange(location: 0, length: commentContent.count), withTemplate: replacementReturn)
                // 处理 /n
                RE = try NSRegularExpression(pattern: regexLine, options: .caseInsensitive)
                commentContent = RE.stringByReplacingMatches(in: commentContent, options: .reportProgress, range: NSRange(location: 0, length: commentContent.count), withTemplate: replacementLine)
            } catch {}
            
            if commentContent.isEmpty {
                QToast(message: "不要为空哦~")
            } else {
                textSubject.onNext(commentContent)
                textCommentSubject.onNext((commentContent, commentCode))
            }
            return false
        }
        return true
    }
    
    func textViewShouldBeginEditing(_ textView: UITextView) -> Bool {
        if !SiSYPHEAuth.isSignIn {
            if !(object_getClass(si.getCurrentVC() ?? UIViewController()) == ExceptionSignOutController.self) {
                QLink.linkLogin()
            }
            return false
        }
        
        // 限制评论功能使用
        if !isTextViewBecomeResponder {
            viewModel.fetchContentLimit(type: 1) { [weak self] model in
                guard let self = self else { return }
                self.limitModel = model
                if self.limitModel.toggle {
                    QToast(message: self.limitModel.toast)
                    self.clear()
                } else {
                    if self.fetchKeyboardVisibleHeight <= 0 {
                        self.isTextViewBecomeResponder = true
                        self.commentTextView.becomeFirstResponder()
                    }
                }
            }
        }
        if limitModel.toggle {
            return false
        }
        
        return true
    }
    
    func textViewDidBeginEditing(_ textView: UITextView) {
        updateSelfFrame()
    }
    
    func textViewDidEndEditing(_ textView: UITextView) {
        updateSelfFrame()
    }
    
    func textViewDidChange(_ textView: UITextView) {
        iconCommentTextView.isHidden = !textView.text.isEmpty
        commentPlaceHolderLable.isHidden = !textView.text.isEmpty
        updateSelfFrame()
    }
    
    func updateSubFrame() {
        commentTextView.snp.remakeConstraints { maker in
            maker.top.equalToSuperview().offset(10)
            maker.left.equalToSuperview().offset(13)
            maker.right.equalToSuperview().offset(-16)
            maker.bottom.equalToSuperview().offset(-12 - (self.fetchKeyboardVisibleHeight > 0 ? 0 : QHeightBottom))
        }
        commentPlaceHolderLable.snp.remakeConstraints { maker in
            maker.top.equalTo(12)
            maker.right.equalToSuperview().offset(-100)
            maker.left.equalTo(42)
        }
        iconCommentTextView.snp.remakeConstraints { maker in
            maker.size.equalTo(CGSize(width: 20, height: 20))
            maker.centerY.equalTo(self.commentPlaceHolderLable.snp.centerY)
            maker.right.equalTo(self.commentPlaceHolderLable.snp.left).offset(-8)
        }
        UIView.animate(withDuration: 0.25, animations: {
            self.layoutIfNeeded()
        })
    }
    
    func updateSelfFrame() {
        let textHeight: CGFloat = commentTextView.contentSize.height - 14
        let lineNumber = Int(textHeight / commentTextView.font!.lineHeight)
        var tempLineNumber = lineNumber
        if tempLineNumber >= 3 {
            tempLineNumber = 3
        } else if tempLineNumber <= 1 {
            tempLineNumber = 1
        }
        tempLineNumber = (tempLineNumber - 1)
        let makerHeight = 49.0 + CGFloat(tempLineNumber) * 20.0
        if fetchKeyboardVisibleHeight > 0 {
            snp.updateConstraints { maker in
                maker.height.equalTo(makerHeight)
                maker.bottom.equalTo(-self.fetchKeyboardVisibleHeight)
            }
        } else {
            snp.updateConstraints { maker in
                maker.height.equalTo(makerHeight + QHeightBottom)
                maker.bottom.equalTo(-self.fetchKeyboardVisibleHeight)
            }
        }
        UIView.animate(withDuration: 0.25, animations: {
            self.superview?.layoutIfNeeded()
            if self.isUGCComment {
                if self.fetchKeyboardVisibleHeight < self.height {
                    self.alpha = 0
                } else {
                    self.alpha = (self.fetchKeyboardVisibleHeight - self.height) / 200
                }
            }
        })
        updateSubFrame()
    }
}

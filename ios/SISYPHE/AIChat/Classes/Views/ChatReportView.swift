//
//  ChatReportView.swift
//  SISYPHE
//
//  Created by blank on 2024/11/20.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import SiSYPHEUIKit
import let SiSYPHEBase.QWidthScreen
import func SiSYPHEBase.QSafeHeightBottom
import RxKeyboard

class ChatReportView: SIActionSheetView {
    private var keyboardHeight: CGFloat = 0
    private var selectBtn: UIButton?
    private let titleArray = ["淫秽色情", "营销广告", "恶意谩骂", "违法信息", "虚假谣言", "其他"]
    private var useContent = ""

    // 内容换行处理
    private let regexReturn = "\r\r+"
    private let replacementReturn = "\r\r"
    private let regexLine = "\n\n+"
    private let replacementLine = "\n\n"
    
    private let prefixReturn = "^\n+"
    private let lastReturn = "$\n+"
    private let whiteLine = ""
    var dismissBlock: (() -> Void)?
    
    override func viewLayout() {
        let navigationBar = SITopNavigationView()
        navigationBar.title = "举报"
        let right = UIButton(type: .custom)
        right.setImage(UIImage.kitIcon(.close_regular).withTintColor(.color_text_icon_black_1), for: .normal)
        
        
        // 添加右侧按钮
        navigationBar.addRightButton(barButton: right) {[weak self] in
            self?.dismiss()
        }
        
        contentView.addSubview(navigationBar)
        navigationBar.snp.makeConstraints { make in
            make.top.left.right.equalToSuperview()
            make.height.equalTo(SINavigationBar.height)
        }
        
        contentView.addSubview(actionView)
        actionView.snp.makeConstraints { make in
            make.top.equalTo(navigationBar.snp.bottom)
            make.left.right.equalToSuperview()
        }
        
        setUpActionView()
        
        contentView.addSubview(submiButton)
        submiButton.snp.makeConstraints { make in
            make.left.equalTo(SpacingMacro.spacing_m)
            make.right.equalTo(-SpacingMacro.spacing_m)
            make.top.equalTo(actionView.snp.bottom).offset(SpacingMacro.spacing_m)
            make.height.equalTo(40.sfit)
            make.bottom.equalTo(-QSafeHeightBottom())
        }
        
        otherView.isHidden = true
        contentView.addSubview(otherView)
        otherView.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.top.equalTo(actionView.snp.bottom).offset(SpacingMacro.spacing_m)
        }
        bindKeyboard()
    }
    
    private func bindKeyboard() {
        RxKeyboard.instance.visibleHeight
            .drive(onNext: { [weak self] keyboardVisibleHeight in
                guard let self = self else { return }
                self.keyboardHeight = keyboardVisibleHeight
                self.updateBottomLayout()
                
            }).disposed(by: self.rx.disposeBag)
    }
    
    private func setUpActionView() {
        selectBtn = nil
        actionView.removeSubviews()
        let columns = 3
        let itemW = (QWidthScreen-SpacingMacro.spacing_m*2.0-SpacingMacro.spacing_m*2)/3.0
        let itemH = 36.sfit
        if titleArray.count == 0 {
            return
        }
        var lastView:UIView?
        var topView:UIView?
        titleArray.enumerated().forEach { (index, string)  in
            let button = UIButton()
            button.setTitleColor(.color_text_icon_brand_primary, for: .selected)
            button.setTitleColor(.color_text_icon_black_1, for: .normal)
            button.titleLabel?.font = .font_label_02_400()
            button.layer.cornerRadius = .spacing_xxs
            button.layer.borderColor = UIColor.color_line_gray_2.cgColor
            button.layer.borderWidth = 1
            button.setTitle(string, for: .normal)
            button.tag = index + 100
            button.addTarget(
                self, action: #selector(actionButtonAction(sender:)), for: .touchUpInside)
            actionView.addSubview(button)
            button.snp.makeConstraints { make in
                if let lastView = lastView {
                    make.left.equalTo(lastView.snp.right).offset(SpacingMacro.spacing_m)
                } else {
                    make.left.equalTo(SpacingMacro.spacing_m)
                }
                if let topView = topView {
                    make.top.equalTo(topView.snp.bottom).offset(SpacingMacro.spacing_m)
                } else {
                    make.top.equalTo(SpacingMacro.spacing_m)
                }
                make.height.equalTo(itemH)
                make.width.equalTo(itemW)
                if index == titleArray.count - 1 {
                    make.bottom.equalToSuperview()
                }
            }
            if (index+1)%columns == 0 && index+1 >= columns{
                topView = button
                lastView = nil
            } else {
                lastView = button
            }
        }
    }
    
    private func updateBottomLayout() {
        guard let selectBtn = selectBtn else { return }
        if selectBtn.tag - 100 == titleArray.count - 1 {
            otherView.isHidden = false
            submiButton.snp.remakeConstraints { make in
                make.left.equalTo(SpacingMacro.spacing_m)
                make.right.equalTo(-SpacingMacro.spacing_m)
                make.top.equalTo(otherView.snp.bottom).offset(SpacingMacro.spacing_m)
                make.height.equalTo(40.sfit)
                make.bottom.equalTo(-QSafeHeightBottom()-keyboardHeight)
            }
        } else {
            otherView.isHidden = true
            submiButton.snp.remakeConstraints { make in
                make.left.equalTo(SpacingMacro.spacing_m)
                make.right.equalTo(-SpacingMacro.spacing_m)
                make.top.equalTo(actionView.snp.bottom).offset(SpacingMacro.spacing_m)
                make.height.equalTo(40.sfit)
                make.bottom.equalTo(-QSafeHeightBottom()-keyboardHeight)
            }
        }
    }
    
    @objc private func actionButtonAction(sender: UIButton) {
        selectBtn?.isSelected = false
        selectBtn?.layer.borderColor = UIColor.color_line_gray_2.cgColor
        sender.isSelected = true
        sender.layer.borderColor = UIColor.color_line_brand_primary.cgColor
        selectBtn = sender
        updateBottomLayout()
        if sender.tag - 100 != titleArray.count - 1 {
            submiButton.isEnabled = true
            endEditing(true)
        } else {
            submiButton.isEnabled = !textView.text.isEmpty
        }
    }
    
    @objc private  func submiButtonAction() {
        guard let selectBtn = selectBtn else { return }
        if selectBtn.tag - 100 == titleArray.count - 1 && textView.text.isEmpty {
            self.si.makeToast("请输入举报内容", .failure)
            return
        }
        self.si.makeToast("举报成功", .success)
        self.endEditing(true)
        self.dismiss()
    }
    
    private lazy var actionView: UIView = {
        let view = UIView()
        return view
    }()
    
    private lazy var otherView: UIView = {
        let view = UIView()
        view.addSubview(otherTitleLabel)
        otherTitleLabel.snp.makeConstraints { make in
            make.left.equalTo(SpacingMacro.spacing_m)
            make.top.equalToSuperview()
            make.height.equalTo(UIFont.font_label_02_400().slineHeight)
        }
        view.addSubview(textBgView)
        textBgView.snp.makeConstraints { make in
            make.left.equalTo(SpacingMacro.spacing_m)
            make.right.equalTo(-SpacingMacro.spacing_m)
            make.top.equalTo(otherTitleLabel.snp.bottom).offset(SpacingMacro.spacing_s)
            make.bottom.equalToSuperview()
            make.height.equalTo(112.sfit)
        }
        
        textBgView.addSubview(textView)
        textView.snp.makeConstraints { make in
            make.left.equalTo(SpacingMacro.spacing_s)
            make.right.equalTo(-SpacingMacro.spacing_s)
            make.top.equalTo(10.sfit)
            make.bottom.equalTo(-10.sfit)
        }
        return view
    }()
    
    private lazy var otherTitleLabel: UILabel = {
        let label = UILabel()
        label.text = "举报原因（选填）"
        label.textColor = .color_text_icon_black_2
        label.font = UIFont.font_label_02_400()
        return label
    }()
    
    private lazy var textBgView: UIView = {
        let view = UIView()
        view.layer.cornerRadius = .radius_s
        view.layer.borderWidth = 1
        view.layer.borderColor = UIColor.color_line_gray_2.cgColor
        return view
    }()
    
    private lazy var textView: PlaceholderTextView = {
        let tv = PlaceholderTextView()
        tv.font = .font_label_02_400()
        tv.textColor = .color_text_icon_black_2
        tv.placeholder = "请输入"
        tv.placeholderColor = .color_text_icon_black_5
        tv.translatesAutoresizingMaskIntoConstraints = false
        tv.delegate = self
        return tv
    }()
    
    private lazy var submiButton: SIBoxButton = {
        let sureButton = SIBoxButton(type: .solid, size: .L, block: true)
        sureButton.setTitle("提交", .normal, .center)
        sureButton.isEnabled = false
        sureButton.addTarget(self, action: #selector(submiButtonAction), for: .touchUpInside)
        return sureButton
    }()
    
    override func dismissCompletion() {
        dismissBlock?()
        self.endEditing(true)
        self.removeFromSuperview()
    }
    
    class func show() {
        let storeView = ChatReportView()
        storeView.show()
    }
    
}

extension ChatReportView: UITextViewDelegate {
    
    func textViewDidChange(_ textView: UITextView) {
        // 过滤高亮
        let markedTextRange = textView.markedTextRange
        if markedTextRange != nil {
            return
        }
        var str = textView.text
        useContent = str ?? ""
        if str?.trim().count ?? 0 > 0 {
            do {
                // 处理 /r
                var RE = try NSRegularExpression(pattern: regexReturn, options: .caseInsensitive)
                useContent = RE.stringByReplacingMatches(in: useContent, options: .reportProgress, range: NSRange(location: 0, length: useContent.count), withTemplate: replacementReturn)
                // 处理 /n
                RE = try NSRegularExpression(pattern: regexLine, options: .caseInsensitive)
                useContent = RE.stringByReplacingMatches(in: useContent, options: .reportProgress, range: NSRange(location: 0, length: useContent.count), withTemplate: replacementLine)
                
                RE = try NSRegularExpression(pattern: prefixReturn, options: .caseInsensitive)
                useContent = RE.stringByReplacingMatches(in: useContent, options: .reportProgress, range: NSRange(location: 0, length: useContent.count), withTemplate: whiteLine)
                
                RE = try NSRegularExpression(pattern: lastReturn, options: .caseInsensitive)
                useContent = RE.stringByReplacingMatches(in: useContent, options: .reportProgress, range: NSRange(location: 0, length: useContent.count), withTemplate: whiteLine)
            } catch {
                
            }
        }
        if let selectBtn = selectBtn, selectBtn.tag - 100 == titleArray.count - 1 {
            submiButton.isEnabled = !useContent.isEmpty
        }
    }
    
}

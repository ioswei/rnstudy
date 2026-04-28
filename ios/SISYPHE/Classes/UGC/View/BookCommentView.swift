//
//  BookCommentView.swift
//  SISYPHE
//
//  Created by Link on 2023/2/2.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//


import let SiSYPHEBase.QWidthScreen
import UIKit

@objc protocol BookCommentCellDelegate {
    @objc func decidePublishBtnState(canUse: Bool, title: String, content: String)
}

class BookCommentView: UIView {

    weak var delegate: BookCommentCellDelegate?
    
//    var titleCanUse = false
    var contentCanUse = false
    var useTitle = ""
    var useContent = ""
    
    var Title_MaxCount = 20
    var Content_MaxCount = 2000
    
    // 内容换行处理
    let regexReturn = "\r\r+"
    let replacementReturn = "\r\r"
    let regexLine = "\n\n+"
    let replacementLine = "\n\n"
    
    let prefixReturn = "^\n+"
    let lastReturn = "$\n+"
    let whiteLine = ""
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        addSubview(firstLineView)
        addSubview(titleTextField)
        addSubview(titleCountLabel)
        addSubview(secondLineView)
        addSubview(contentTextView)
        addSubview(contentCountLabel)
        
        setUI()
    }

    func setUI() {
        firstLineView.snp.makeConstraints { make in
            make.top.equalToSuperview()
            make.left.equalToSuperview().offset(16)
            make.right.equalToSuperview().offset(-16)
            make.height.equalTo(0.5)
        }
        
        titleTextField.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(16)
            make.right.equalToSuperview().offset(-40)
            make.top.equalTo(firstLineView.snp.bottom).offset(16)
            make.height.equalTo(23)
        }
        
        titleCountLabel.snp.makeConstraints { make in
            make.right.equalToSuperview().offset(-16)
            make.bottom.equalTo(secondLineView.snp.top).offset(-12)
        }
        
        secondLineView.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(16)
            make.right.equalToSuperview().offset(-16)
            make.top.equalTo(titleTextField.snp.bottom).offset(16.5)
            make.height.equalTo(0.5)
        }
        
        contentTextView.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(10)
            make.right.equalToSuperview().offset(-16)
            make.top.equalTo(secondLineView.snp.bottom).offset(16)
//            make.height.greaterThanOrEqualTo(70)
            make.bottom.equalToSuperview().offset(-30)
        }
        
        contentCountLabel.snp.makeConstraints { make in
            make.right.equalToSuperview().offset(-16)
            make.top.equalTo(contentTextView.snp.bottom).offset(12)
            make.bottom.equalToSuperview()
        }
    }
    
    // MARK: - 方法
    // 实时监听uitextfield字数变化
    @objc func changedTextField(_ textField: UITextField) {
        // 过滤高亮
        let markedTextRange = textField.markedTextRange
        if markedTextRange != nil {
            return
        }
        
        if let text = textField.text {
            updateTitleCount(text: text)
            // 传给vc,判断发布按钮状态
            var str = String(text.prefix(Title_MaxCount))
            if str.trim().count > 0 {
                useTitle = str
                changePublishBtnState()
            } else {
                useTitle = ""
                changePublishBtnState()
            }
        }
    }
    
    // 更新标题内容
    func updateTitleCount(text: String) {
        let len = text.utf16.count
        if len > Title_MaxCount {
            self.titleCountLabel.text = "20/20"
            titleTextField.text = String(text.prefix(Title_MaxCount))
        } else {
            self.titleCountLabel.text = "\(len)" + "/20"
        }
    }
    
    // 更新内容
    func updateContentCount() {
        let len = contentTextView.text.utf16.count
        if len > Content_MaxCount {
            self.contentCountLabel.text = "2000/2000"
            contentTextView.text = String(contentTextView.text.prefix(Content_MaxCount))
        } else {
            self.contentCountLabel.text = "\(len)" + "/2000"
        }
    }
    
    func changePublishBtnState() {
        if contentCanUse {
            delegate?.decidePublishBtnState(canUse: true, title: useTitle, content: useContent)
        } else {
            delegate?.decidePublishBtnState(canUse: false, title: useTitle, content: useContent)
        }
    }
    
    func setupData(title: String, content: String) {
        useTitle = title
        contentCanUse = !content.isEmpty
        useContent = content
        self.titleTextField.text = title
        self.contentTextView.text = content
        changePublishBtnState()
        updateTitleCount(text: title)
        updateContentCount()
    }
    
    // MARK: - 控件
    private let firstLineView: UIView = {
        let view = UIView()
        view.backgroundColor = .xF0F0F0
        return view
    }()
    
    lazy var titleTextField: UITextField = {
        let tf = UITextField()
        tf.font = .xRegular(15)
        tf.textColor = .x333333
        tf.returnKeyType = .done
        tf.addTarget(self, action: #selector(changedTextField(_:)), for: .editingChanged)
        tf.attributedPlaceholder = NSAttributedString.init(string:"填写标题更容易获赞哦", attributes: [.foregroundColor: UIColor.adapterColor("#C4C4C4")])
        tf.delegate = self
        return tf
    }()
    
    private let titleCountLabel: UILabel = {
        let label = UILabel()
        label.text = "0/20"
        label.font = .xRegular(12)
        label.textColor = .xB2B2B2
        return label
    }()
    
    private let secondLineView: UIView = {
        let view = UIView()
        view.backgroundColor = .xF0F0F0
        return view
    }()
    
    lazy var contentTextView: PlaceholderTextView = {
        let tv = PlaceholderTextView()
        tv.font = .xRegular(14)
        tv.textColor = .x333333
        
        let p = NSMutableParagraphStyle.init()
        p.lineSpacing = (22 - UIFont.xRegular(14).lineHeight)
        let attributedStr = NSMutableAttributedString(string: "发表你对这本书的思考吧\n真诚的内容会迎来更多回应哦")
        attributedStr.addAttribute(.font, value: UIFont.xRegular(14), range: NSRange(location: 0, length: attributedStr.length))
        attributedStr.addAttribute(NSAttributedString.Key.paragraphStyle, value: p, range: NSMakeRange(0, attributedStr.length))
        
        tv.attributedPlaceholder = attributedStr
        tv.placeholderColor = .adapterColor("#C4C4C4")
        tv.inputAccessoryView = doneAccessoryView
//        tv.isScrollEnabled = false
        tv.translatesAutoresizingMaskIntoConstraints = false
        tv.delegate = self
        return tv
    }()
    
    lazy var doneAccessoryView: DoneAccessoryView = {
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
        label.text = "0/2000"
        label.font = .xRegular(12)
        label.textColor = .xB2B2B2
        return label
    }()

}

extension BookCommentView: UITextFieldDelegate {
    
    func textFieldShouldReturn(_ textField: UITextField) -> Bool {
        textField.resignFirstResponder()
        return true
    }
    
}

extension BookCommentView: UITextViewDelegate {
    
    func textViewDidChange(_ textView: UITextView) {
        // 过滤高亮
        let markedTextRange = textView.markedTextRange
        if markedTextRange != nil {
            return
        }
        
        updateContentCount()
        
        // 传给vc,判断发布按钮状态
        var str = textView.text
        useContent = str ?? ""
        if str?.trim().count ?? 0 > 0 {
            contentCanUse = true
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
            changePublishBtnState()
        } else {
            contentCanUse = false
            changePublishBtnState()
        }
        
    }
    
}

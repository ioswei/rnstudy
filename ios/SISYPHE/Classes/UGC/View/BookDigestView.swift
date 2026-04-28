//
//  BookDigestView.swift
//  SISYPHE
//
//  Created by Link on 2023/2/2.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import class RxSwift.DisposeBag
import protocol RxSwift.ReactiveCompatible
import func SiSYPHEBase.QSafeHeightBottom
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QNotification
import let SiSYPHEBase.QWidthScreen
import SiSYPHEUrlRoutes

import UIKit
import IQKeyboardManagerSwift
import RxKeyboard
import SnapKit


protocol BookDigestCellDelegate: AnyObject {
    func decidePublishBtnState(canUse: Bool, title: String, content: String, pageNum: Int?)
}

class BookDigestView: UIView {
    var disposeBag = DisposeBag()
    
    weak var delegate: BookDigestCellDelegate?
    
    var updateContentSizeAction: ((CGFloat) -> Void)?
    
//    var digestCanUse = false
    var useDigest = ""
    var useContent = ""
    var usePageNum: Int?
    
    var Digest_MaxCount = 600
    var Content_MaxCount = 200
    
    // 键盘高度
    lazy var keyboardHeight: CGFloat = 0
    
    lazy var keyboardMaxHeight: CGFloat = 0 {
        didSet {
            let superViewY = self.superview?.y ?? 0
            let viewToTop = superViewY + self.y
//            digestMaxHeight = QHeightScreen - viewToTop - 9.5 - 60 - contentMaxHeight - QSafeHeightBottom() - 26
            digestMaxHeight = QHeightScreen - viewToTop - 9.5 - 60 - keyboardMaxHeight
//            contentMaxHeight = QHeightScreen - viewToTop - 9.5 - digestMaxHeight - 31 - 8.5 - 6 - 20 - QSafeHeightBottom() - 15
            scrollContentOffsetY = keyboardMaxHeight - (QHeightScreen - (viewToTop+minContentCountLabelBottom+15)) - QSafeHeightBottom()
            debugPrint("count:\(contentCountLabel.bottom) -- \(minContentCountLabelBottom)  scrollContentOffsetY:\(scrollContentOffsetY) \n")
        }
    }
    var digestMaxHeight: CGFloat = 0
    var digestMinHeight: CGFloat = 70
    
    var contentMaxHeight: CGFloat = 160
    var contentMinHeight: CGFloat = 84
    
    var minContentCountLabelBottom: CGFloat = 0
    // 键盘弹出展示完内容额外滚动区域
    var scrollContentOffsetY: CGFloat = 0
    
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
        addSubview(icon)
        addSubview(digestTextView)
        addSubview(pageNumBtn)
        addSubview(digestCountLabel)
        addSubview(secondLineView)
        addSubview(contentTextView)
        addSubview(contentCountLabel)
        addSubview(deletePage)
        addSubview(ocrButton)
        addSubview(ocrTitleLbl)
        
        setUI()
        bind()
        let indexNumber = QData.cache.string(forKey: QKeys.bookOcrFirstAlert.rawValue).int ?? 0
        if indexNumber != 1 {
            addSubview(ocrTipImgView)
            ocrTipImgView.snp.makeConstraints { make in
                make.left.equalToSuperview().offset(16)
                make.bottom.equalTo(ocrButton.snp.top).offset(-2)
                make.size.equalTo(CGSize(width: 93.fit, height: 25.fit))
            }
        }
        
        self.layoutIfNeeded()
        self.layoutSubviews()
        
        self.minContentCountLabelBottom = contentCountLabel.bottom
        self.deletePage.si.setEnlargeEdge(top: 10, bottom: 10, left: 10, right: 10)
        
    }

    func bind() {
        RxKeyboard.instance.visibleHeight
            .drive(onNext: { [weak self] keyboardVisibleHeight in
                guard let self = self else { return }
                self.keyboardHeight = keyboardVisibleHeight
                if keyboardVisibleHeight > 0.0 {
                    QData.cache.set(string:"\(keyboardVisibleHeight)", forKey: QKeys.ugcKeyboradValue.rawValue)
                    self.keyboardMaxHeight = keyboardVisibleHeight
                    self.updateSuperFrame()
                }else{
                    self.updateContentSizeAction?(0)
                    self.updateSuperFrame()
                }
                if self.customAccessoryView.superview != nil {
                    if keyboardVisibleHeight > 0.0 {
                        UIView.animate(withDuration: 0, animations: {
                            self.customAccessoryView.frame.origin.y = QHeightScreen - 46 - keyboardVisibleHeight
                        })
                    } else {
                        UIView.animate(withDuration: 0, animations: {
                            self.customAccessoryView.frame.origin.y = QHeightScreen
                       })
                    }
                }
            }).disposed(by: self.rx.disposeBag)
    }

    
    func setUI() {
        firstLineView.snp.makeConstraints { make in
            make.top.equalToSuperview()
            make.left.equalToSuperview().offset(16)
            make.right.equalToSuperview().offset(-16)
            make.height.equalTo(0.5)
        }
        
        icon.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(16)
            make.top.equalTo(firstLineView.snp.bottom).offset(24)
        }
        
        digestTextView.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(10)
            make.right.equalToSuperview().offset(-16)
            make.top.equalTo(icon.snp.bottom).offset(3)//以前是1
            make.height.equalTo(self.digestMinHeight)
        }
        
        pageNumBtn.snp.makeConstraints { make in
            make.right.equalToSuperview().inset(15)
            make.top.equalToSuperview().offset(12)
            make.width.equalTo(89)
            make.height.equalTo(26)
        }
        
        deletePage.snp.makeConstraints { make in
            make.right.equalTo(pageNumBtn.snp.left).offset(-6)
            make.centerY.equalTo(pageNumBtn)
            make.size.equalTo(CGSize(width: 16, height: 16))
        }
        
        digestCountLabel.snp.makeConstraints { make in
            make.right.equalToSuperview().offset(-16)
            make.bottom.equalTo(digestTextView.snp.bottom).offset(51)
        }
        
        secondLineView.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(16)
            make.right.equalToSuperview().offset(-16)
            make.height.equalTo(0.5)
            make.top.equalTo(digestCountLabel.snp.bottom).offset(15)
        }
        
        contentTextView.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(10)
            make.right.equalToSuperview().offset(-16)
            make.top.equalTo(secondLineView.snp.bottom).offset(6)
//            make.bottom.equalToSuperview().offset(-20)
            make.height.equalTo(self.contentMinHeight)
        }
        
        contentCountLabel.snp.makeConstraints { make in
            make.right.equalToSuperview().offset(-16)
            make.top.equalTo(contentTextView.snp.bottom).offset(8)
        }
        
        ocrButton.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(25)
            make.bottom.equalTo(secondLineView.snp.top).offset(-23)
            make.size.equalTo(CGSize(width: 32.fit, height: 20.fit))
        }
        
        ocrTitleLbl.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(16)
            make.top.equalTo(ocrButton.snp.bottom).offset(3)
        }
        
    }
    
    //MARK: - OCR
    @objc func ocrNotification(_ noti: NSNotification) {
        setupData(title: noti.object as? String ?? "", content: contentTextView.text, pageNum: usePageNum)
        //v1.11.0 3月7 雷登云 与 万人瑞确认，iOS无法只闪烁光标不弹起键盘，故改需求取消
//        DispatchQueue.main.async {
//            self.digestTextView.becomeFirstResponder()
//        }
        self.digestTextView.setContentOffset(CGPoint(x: 0, y: self.digestTextView.contentSize.height-self.digestTextView.height), animated: true)
    }
    
    // MARK: - 方法
    @objc func addPageNum() {
        if !customAccessoryView.leftTF.isFirstResponder {
            if self.digestTextView.isFirstResponder {
                self.digestTextView.resignFirstResponder()
            }
            if self.contentTextView.isFirstResponder {
                self.contentTextView.resignFirstResponder()
            }
            AppDelegate.instance.window?.addSubview(customAccessoryView)
            customAccessoryView.frame = CGRect(x: 0, y: QHeightScreen, width: QWidthScreen, height: 46)
            customAccessoryView.leftTF.becomeFirstResponder()
        }
    }
    
    @objc func deletePageNum() {
        self.closeWritePageNumView()
        self.pageNumBtn.setImage(R.image.add_pageNum(), for: .normal)
        self.pageNumBtn.setTitle(" 添加页码", for: .normal)
        self.pageNumBtn.setTitleColor(.adapterColor("#C4C4C4"), for: .normal)
        self.pageNumBtn.backgroundColor = .white
        self.pageNumBtn.layer.borderColor = UIColor.adapterColor("#C4C4C4").cgColor
        self.pageNumBtn.layer.borderWidth = 0.8
        self.pageNumBtn.layer.masksToBounds = true
        // 传值
        self.usePageNum = nil
        self.changePublishBtnState()
        self.deletePage.isHidden = true
        customAccessoryView.leftTF.text = ""
    }

    func changePublishBtnState() {
        if !useDigest.isEmpty {
            delegate?.decidePublishBtnState(canUse: true, title: useDigest, content: useContent, pageNum: usePageNum)
        } else {
            delegate?.decidePublishBtnState(canUse: false, title: useDigest, content: useContent, pageNum: usePageNum)
        }
    }
    func closeWritePageNumView() {
        self.customAccessoryView.resignFirstResponder()
        self.customAccessoryView.removeFromSuperview()
    }
    
    func setupData(title: String, content: String, pageNum: Int?) {
        digestTextView.text = title
        contentTextView.text = content
        
        self.superview?.layoutIfNeeded()
        self.layoutIfNeeded()

        if let page = pageNum {
            let backToStr = String(page)
            let str = " 第" + backToStr + "页"
            self.pageNumBtn.setImage(R.image.publish_editNum(), for: .normal)
            self.pageNumBtn.setTitle(str, for: .normal)
            self.pageNumBtn.setTitleColor(.x046626, for: .normal)
            self.pageNumBtn.backgroundColor = .adapterColor("#ECF4F0")
            self.pageNumBtn.layer.borderColor = UIColor.clear.cgColor
            self.pageNumBtn.layer.masksToBounds = true
            // 传值
            self.usePageNum = page
            self.changePublishBtnState()
            self.deletePage.isHidden = false
        }
        
//        if !title.isEmpty && !content.isEmpty {
//            digestCanUse = true
//        }else{
//            digestCanUse = false
//        }
        self.updateDigestCount()
        self.updateContentCount()
        //v1.11.0修改 OCR识别有可能直接超长 （复制情况？有可能）
        useDigest = digestTextView.text
        useContent = contentTextView.text
        changePublishBtnState()
        
        scrollContentOffsetY = 0
        contentMaxHeight = 160
        let superViewY = self.superview?.y ?? 0
        let viewToTop = superViewY + self.y
        digestMaxHeight = QHeightScreen - viewToTop - 9.5 - 60 - contentMaxHeight - QSafeHeightBottom() - 26
        updateTextFrame()
        UIView.animate(withDuration: 0.25) {
            self.layoutIfNeeded()
        }
        
//        updateSuperFrame()
//        if !title.isEmpty {
//            self.textViewDidChange(self.digestTextView)
//        }
//        if !content.isEmpty {
//            self.textViewDidChange(self.contentTextView)
//        }
    }
    
    func updateDigestCount() {
        if digestTextView.text.utf16.count > Digest_MaxCount {
            self.digestCountLabel.text = "600/600"
            digestTextView.text = String(digestTextView.text.prefix(Digest_MaxCount))
        } else {
            let len = digestTextView.text.utf16.count
            self.digestCountLabel.text = "\(len)" + "/600"
        }
    }
    
    func updateContentCount() {
        if contentTextView.text.utf16.count > Content_MaxCount {
            self.contentCountLabel.text = "200/200"
            contentTextView.text = String(contentTextView.text.prefix(Content_MaxCount))
        } else {
            let len = contentTextView.text.utf16.count
            self.contentCountLabel.text = "\(len)" + "/200"
        }
    }

    //MAKR: - 打开OCR
    @objc func openOCR() {
//        DispatchQueue.main.async {
//            UIWindow.key?.endEditing(true)
//        }
        ocrTipImgView.isHidden = true
//        routeToURL(SiSYPHEURLPathMap.routeExtractOcr.rawValue)
//        QData.cache.set(string: "1", forKey: QKeys.bookOcrFirstAlert.rawValue)
//        QLink.link(OCRController())
    }
    
    // MARK: - 控件
    lazy var ocrButton = NoHighlightButton().then { button in
        button.setImage(R.image.icon_ocr(), for: .normal)
        button.si.setEnlargeEdge(top: 8, bottom: 20, left: 10, right: 2)
        button.addTarget(self, action: #selector(openOCR), for: .touchUpInside)
    }
    
    lazy var ocrTitleLbl = UILabel().then { label in
        label.text = "文字识别"
        label.textColor = UIColor(0x4C4C4C)
        label.font = .xRegular(9.fit)
        label.si.lineHeight(13.fit)
    }
    
    lazy var ocrTipImgView = UIImageView().then { imgView in
        imgView.contentMode = .scaleAspectFill
        imgView.image = R.image.icon_ocr_tip()
    }
    
    private let firstLineView: UIView = {
        let view = UIView()
        view.backgroundColor = .xF0F0F0
        return view
    }()
    
    private let icon: UIImageView = {
        let imgView = UIImageView()
        imgView.image = R.image.book_digest_66_fillGray()
        return imgView
    }()
    
    lazy var digestTextView: PlaceholderTextView = {
        let tv = PlaceholderTextView()
        tv.font = .xRegular(14)
        tv.textColor = .x333333
        tv.placeholder = "点击此处添加书摘"
        tv.placeholderColor = .adapterColor("#C4C4C4")
        tv.inputAccessoryView = doneAccessoryView
//        tv.isScrollEnabled = false
        tv.translatesAutoresizingMaskIntoConstraints = false
        tv.delegate = self
        return tv
    }()
    
    lazy var customAccessoryView: CustomAccessoryView = {
        let view = CustomAccessoryView()
        view.leftTF.delegate = self
        view.backgroundColor = .adapterColor("#FFFFFF", 1)
        view.sureBlock = { [weak self] in
            guard let self = self else {return}
            self.closeWritePageNumView()
            var str = ""
            if let text = self.customAccessoryView.leftTF.text {
                if let textInt = Int(text), textInt > 0 {
                    let backToStr = String(textInt)
                    str = " 第" + backToStr + "页"
                    self.pageNumBtn.setImage(R.image.publish_editNum(), for: .normal)
                    self.pageNumBtn.setTitle(str, for: .normal)
                    self.pageNumBtn.setTitleColor(.x046626, for: .normal)
                    self.pageNumBtn.backgroundColor = .adapterColor("#ECF4F0")
                    self.pageNumBtn.layer.borderColor = UIColor.clear.cgColor
                    self.pageNumBtn.layer.masksToBounds = true
                    // 传值
                    self.usePageNum = textInt
                    self.changePublishBtnState()
                    self.deletePage.isHidden = false
                } else {
                    self.pageNumBtn.setImage(R.image.add_pageNum(), for: .normal)
                    self.pageNumBtn.setTitle(" 添加页码", for: .normal)
                    self.pageNumBtn.setTitleColor(.adapterColor("#C4C4C4"), for: .normal)
                    self.pageNumBtn.backgroundColor = .white
                    self.pageNumBtn.layer.borderColor = UIColor.adapterColor("#C4C4C4").cgColor
                    self.pageNumBtn.layer.borderWidth = 0.8
                    self.pageNumBtn.layer.masksToBounds = true
                    // 传值
                    self.usePageNum = nil
                    self.changePublishBtnState()
                    self.deletePage.isHidden = true
                }
            }
        }
        return view
    }()
    
    private lazy var pageNumBtn: UIButton = {
        let btn = UIButton()
        btn.setImage(R.image.add_pageNum(), for: .normal)
        btn.setTitle(" 添加页码", for: .normal)
        btn.setTitleColor(.adapterColor("#C4C4C4"), for: .normal)
        btn.titleLabel?.font = .xRegular(12)
        btn.backgroundColor = .white
        btn.layer.cornerRadius = 13
        btn.layer.borderWidth = 0.8
        btn.layer.borderColor = UIColor.adapterColor("#C4C4C4").cgColor
        btn.layer.masksToBounds = true
        btn.addTarget(self, action: #selector(addPageNum), for: .touchUpInside)
        return btn
    }()
    
    private lazy var deletePage: UIButton = {
        let btn = UIButton()
        btn.isHidden = true
        btn.cornerRadius = 8
        btn.backgroundColor = .xF0F0F0
        btn.setImage(UIImage.init(named: "ugc_page_close"), for: .normal)
        btn.addTarget(self, action: #selector(deletePageNum), for: .touchUpInside)
        return btn
    }()
    
    private let digestCountLabel: UILabel = {
        let label = UILabel()
        label.text = "0/600"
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
        tv.placeholder = "顺便分享一下你对书摘的想法吧"
        tv.placeholderColor = .adapterColor("#C4C4C4")
        tv.inputAccessoryView = doneAccessoryView
//        tv.isScrollEnabled = false
        tv.translatesAutoresizingMaskIntoConstraints = false
        tv.delegate = self
        return tv
    }()
    
    private let contentCountLabel: UILabel = {
        let label = UILabel()
        label.text = "0/200"
        label.font = .xRegular(12)
        label.textColor = .xB2B2B2
        return label
    }()
    
    lazy var doneAccessoryView: DoneAccessoryView = {
        let view = DoneAccessoryView()
        view.backgroundColor = .adapterColor("#FFFFFF", 0.9)
        view.frame = CGRect(x: 0, y: 0, width: QWidthScreen, height: 46)
        view.doneBlock = { [weak self] in
            guard let self = self else {return}
            if self.digestTextView.isFirstResponder {
                self.digestTextView.resignFirstResponder()
            }
            if self.contentTextView.isFirstResponder {
                self.contentTextView.resignFirstResponder()
            }
        }
        return view
    }()
    
    func updateSuperFrame() {
        if keyboardHeight == 0 { // 产品需求键盘收起最大高度变换
            scrollContentOffsetY = 0
            contentMaxHeight = 160
            let superViewY = self.superview?.y ?? 0
            let viewToTop = superViewY + self.y
            digestMaxHeight = QHeightScreen - viewToTop - 9.5 - 60 - contentMaxHeight - QSafeHeightBottom() - 26
            updateTextFrame()
            UIView.animate(withDuration: 0.25) {
                self.layoutIfNeeded()
            }
        }else{
            let offsetDigestH = digestTextView.height - self.digestMinHeight
            let offsetContentH = contentTextView.height - self.contentMinHeight
            self.updateContentSizeAction?(scrollContentOffsetY + offsetDigestH + offsetContentH)
        }
    }
    
    // 键盘变换后需要更新
    func updateTextFrame() {
        var updateDigestHeight = self.digestMinHeight
        var offsetMargin = self.digestMaxHeight - self.digestMinHeight
        if digestTextView.contentSize.height < self.digestMaxHeight {
            if digestTextView.contentSize.height > self.digestMinHeight {
                updateDigestHeight = digestTextView.contentSize.height
                offsetMargin = self.digestMaxHeight - updateDigestHeight
            }
        } else {
            updateDigestHeight = self.digestMaxHeight
            offsetMargin = 0
        }
        
        var updateContentHeight = self.contentMinHeight
        if contentTextView.contentSize.height < self.contentMaxHeight {
            if contentTextView.contentSize.height > self.contentMinHeight {
                updateContentHeight = contentTextView.contentSize.height
            }
        } else {
            if contentTextView.contentSize.height < offsetMargin + self.contentMaxHeight {
                updateContentHeight = contentTextView.contentSize.height
            }else{
                updateContentHeight = offsetMargin + self.contentMaxHeight
            }
        }
        
        digestTextView.snp.updateConstraints { make in
            make.height.equalTo(updateDigestHeight)
        }
        
        contentTextView.snp.updateConstraints { make in
            make.height.equalTo(updateContentHeight)
        }
    }
    
    func updateDigestTextFrame() {
        var updateHeight = self.digestMinHeight
        if digestTextView.contentSize.height < self.digestMaxHeight {
            if digestTextView.contentSize.height > self.digestMinHeight {
                updateHeight = digestTextView.contentSize.height
            }
        } else {
            updateHeight = self.digestMaxHeight
        }
        
        let offsetDigestH = updateHeight - self.digestMinHeight
        let offsetContentH = contentTextView.height - self.contentMinHeight
        
        self.updateContentSizeAction?(scrollContentOffsetY + offsetDigestH + offsetContentH)
        digestTextView.snp.updateConstraints { make in
            make.height.equalTo(updateHeight)
        }
    }
    
    func updateCotentTextFrame() {
        var updateHeight = self.contentMinHeight
        if contentTextView.contentSize.height < self.contentMaxHeight {
            if contentTextView.contentSize.height > self.contentMinHeight {
                updateHeight = contentTextView.contentSize.height
            }
        } else {
            updateHeight = self.contentMaxHeight
        }

        let offsetDigestH = self.digestTextView.height - self.digestMinHeight
        let offsetContentH = updateHeight - self.contentMinHeight
        
        self.updateContentSizeAction?(scrollContentOffsetY + offsetDigestH + offsetContentH)
        
        contentTextView.snp.updateConstraints { make in
            make.height.equalTo(updateHeight)
        }
    }
    
    deinit {
        self.closeWritePageNumView()
        QNotification.removeObserver(self)
    }
}

extension BookDigestView: UITextFieldDelegate {
    func textFieldDidBeginEditing(_ textField: UITextField) {
//        if let scrollView = self.superview as? UIScrollView{
//            if scrollView.contentSize.height > scrollView.height {
//                if self.firstResponder() == self.digestTextView {
//                    scrollView.setContentOffset(CGPoint(x: 0, y: self.y), animated: false)
//                }else{
//                    scrollView.setContentOffset(CGPoint(x: 0, y: scrollView.contentSize.height-scrollView.height), animated: false)
//                }
//            }
//        }
    }

    /// 只能输数字
    func textField(_ textField: UITextField, shouldChangeCharactersIn range: NSRange, replacementString string: String) -> Bool {
        if string == "" {
            return true
        }
        if range.location >= 4 {
            return false
        }
        
        let filterCharacter = CharacterSet(charactersIn: kNumberInputAllow)
        let filtered = string.components(separatedBy: filterCharacter).joined()
        return filtered == ""
    }
}

extension BookDigestView: UITextViewDelegate {
    func textViewDidBeginEditing(_ textView: UITextView) {
        self.closeWritePageNumView()
        if let scrollView = self.superview as? UIScrollView{
            // 第一次需要更新2个text的Frame
            keyboardMaxHeight = keyboardMaxHeight
            updateTextFrame()
            
            UIView.animate(withDuration: 0.25) {
                self.layoutIfNeeded()
            }
            
            let offsetDigestH = digestTextView.height - self.digestMinHeight
            let offsetContentH = contentTextView.height - self.contentMinHeight
            self.updateContentSizeAction?(scrollContentOffsetY + offsetDigestH + offsetContentH)
            
            // 滚动到数量位置
            DispatchQueue.main.asyncAfter(deadline: DispatchTime.now()+0.05) {//延时处理系统键盘弹出问题
                if scrollView.contentSize.height > scrollView.height {
                    if self.firstResponder() == self.digestTextView {
                        scrollView.setContentOffset(CGPoint(x: 0, y: 0), animated: true)
                    }else{
                        scrollView.setContentOffset(CGPoint(x: 0, y: scrollView.contentSize.height-scrollView.height + QSafeHeightBottom()), animated: true)
                    }
                }
            }
        }
    }
    
    func textViewDidChange(_ textView: UITextView) {
        // 过滤高亮
        let markedTextRange = textView.markedTextRange
        if markedTextRange != nil {
            return
        }
        if textView == digestTextView {
            // 更新viewFrame
            updateDigestTextFrame()
            self.layoutIfNeeded()
            
            self.updateDigestCount()
            // 传给vc,判断发布按钮状态
            var str = textView.text
            useDigest = str ?? ""
            if str?.trim().count ?? 0 > 0 {
//                digestCanUse = true
//                icon.image = R.image.book_digest_66_fillGray()
                do {
                    // 处理 /r
                    var RE = try NSRegularExpression(pattern: regexReturn, options: .caseInsensitive)
                    useDigest = RE.stringByReplacingMatches(in: useDigest, options: .reportProgress, range: NSRange(location: 0, length: useDigest.count), withTemplate: replacementReturn)
                    // 处理 /n
                    RE = try NSRegularExpression(pattern: regexLine, options: .caseInsensitive)
                    useDigest = RE.stringByReplacingMatches(in: useDigest, options: .reportProgress, range: NSRange(location: 0, length: useDigest.count), withTemplate: replacementLine)
                    
                    RE = try NSRegularExpression(pattern: prefixReturn, options: .caseInsensitive)
                    useDigest = RE.stringByReplacingMatches(in: useDigest, options: .reportProgress, range: NSRange(location: 0, length: useDigest.count), withTemplate: whiteLine)
                    
                    RE = try NSRegularExpression(pattern: lastReturn, options: .caseInsensitive)
                    useDigest = RE.stringByReplacingMatches(in: useDigest, options: .reportProgress, range: NSRange(location: 0, length: useDigest.count), withTemplate: whiteLine)
                } catch {
                    
                }
                changePublishBtnState()
            } else {
//                digestCanUse = false
//                icon.image = R.image.book_digest_66()
                changePublishBtnState()
            }
            
        } else {
            // 更新viewFrame
            updateCotentTextFrame()
            self.layoutIfNeeded()
            
            self.updateContentCount()
            // 可传可不传
            let str = textView.text
            useContent = str ?? ""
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
            if let scrollView = self.superview as? UIScrollView{
                scrollView.setContentOffset(CGPoint(x: 0, y: scrollView.contentSize.height-scrollView.height + QSafeHeightBottom()), animated: false)
            }
        }
    }
    
//    func textView(_ textView: UITextView, shouldChangeTextIn range: NSRange, replacementText text: String) -> Bool {
//        if text == "" {
//            return true
//        }
//        if textView == digestTextView {
//            if textView.text.utf16.count >= Digest_MaxCount {
//                QToast(message: "输入内容过长")
//                return false
//            }
//            if range.location >= Digest_MaxCount || (range.location + text.utf16.count) > Digest_MaxCount {
//                QToast(message: "输入内容过长")
//                return false
//            }
//        } else {
//            if textView.text.utf16.count >= Content_MaxCount {
//                QToast(message: "输入内容过长")
//                return false
//            }
//            if range.location >= Content_MaxCount || (range.location + text.utf16.count) > Content_MaxCount {
//                QToast(message: "输入内容过长")
//                return false
//            }
//        }
//        return true
//    }
}

//
//  CommonAlertView.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/4/7.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import RxKeyboard
import protocol RxSwift.ReactiveCompatible
import SnapKit
import Then
import UIKit

/// 分割线宽度
let kLineWith: CGFloat = 0.7
/// 分割线颜色
let kLineColor: UIColor = .xF0F0F0

enum CommonAlertViewType {
    case integral, other
}

class CommonAlertView: UIView {
    /** 例子1.只需要标题不需要信息,右边灰色按钮需要设置type .cancel
     let alertView = CommonAlertView(title: "是否保存此次修改的信息？", message: nil)
     let cancelAction = CommonAlertAction(title: "不保存",
                                          type: .cancel, handler: { [weak self] in
                                             self?.navigationController?.popViewController(animated: true)
                                          })
     let confirmAction = CommonAlertAction(title: "保存") { [weak self] in
         self?.viewModel.saveTap.onNext(())
     }
     alertView.actions = [cancelAction, confirmAction]
     alertView.show()

     例子2.只需要标题不需要信息
     let alertView = CommonAlertView(title: "是否保存此次修改的信息？", message: "修改后无法找回")
     let cancelAction = CommonAlertAction(title: "不保存",
                                          type: .cancel, handler: { [weak self] in
                                             self?.navigationController?.popViewController(animated: true)
                                          })
     let confirmAction = CommonAlertAction(title: "保存") { [weak self] in
         self?.viewModel.saveTap.onNext(())
     }
     alertView.actions = [cancelAction, confirmAction]
     alertView.show()
     */
    private var placeholder: String = ""

    var alertViewType: CommonAlertViewType = .other
    private static var titleAttributes: [NSAttributedString.Key: Any] {
        return [.font: UIFont.xRegular(16), .foregroundColor: UIColor.x333333, NSAttributedString.Key.kern: -0.38]
    }

    private static var messageAttributes: [NSAttributedString.Key: Any] {
        let paragraphStyle = NSMutableParagraphStyle()
        paragraphStyle.lineSpacing = 8
        return [.font: UIFont.xRegular(14),
                .foregroundColor: UIColor.x999999,
                .paragraphStyle: paragraphStyle]
    }

    lazy var backgroundCancelButton = UIButton().then { button in
        button.isUserInteractionEnabled = false
        button.rx.tap.subscribe(onNext: { [weak self] _ in
            self?.dismiss()
        }).disposed(by: self.rx.disposeBag)
    }

    private lazy var contentView = UIView().then { view in
        view.backgroundColor = .white
        view.cornerRadius = 12
        view.addSubviews([self.titleLabel, self.messageLabel, self.actionBar, self.iconImageView])
    }

    lazy var titleLabel = UILabel().then { label in
        label.textAlignment = .center
        label.numberOfLines = 0
        label.setContentCompressionResistancePriority(.defaultLow, for: .vertical)
    }

    private lazy var messageLabel = UILabel().then { label in
        label.textAlignment = .center
        label.numberOfLines = 0
        label.setContentCompressionResistancePriority(.defaultLow, for: .vertical)
    }

    lazy var iconImageView = UIImageView().then { imageView in
        imageView.isHidden = true
    }

    /// 内容输入框
    private lazy var inputTextView = UITextView().then { view in
        view.borderColor = .xC1C1C1
        view.borderWidth = kLineWith
        view.textContainerInset = UIEdgeInsets(top: 8, left: 7, bottom: 7, right: 7)
        view.cornerRadius = 2
        view.font = .xLight(14)
        view.backgroundColor = .clear
        view.textColor = .x7A7A7A
    }

    private lazy var actionBar = UIView().then { view in
        view.backgroundColor = .clear
    }

    lazy var actions = [CommonAlertAction]()

    var title: String? {
        didSet {
            if (oldValue == nil && title != nil) || (oldValue != nil && title == nil) {
                remakeConstraints()
            }
        }
    }

    var message: String? {
        didSet {
            if (oldValue == nil && message != nil) || (oldValue != nil && message == nil) {
                remakeConstraints()
            }
        }
    }

    var hightString: String? {
        didSet {
            if (oldValue == nil && hightString != nil) || (oldValue != nil && hightString == nil) {
                remakeConstraints()
            }
        }
    }

    var imageSize: CGSize = .init(width: 30, height: 30)

    var image: UIImage? {
        didSet {
            iconImageView.image = image
            iconImageView.isHidden = false
            remakeImageConstraints()
        }
    }

    var isInputText: Bool = false

    /// 输入框的占位文字
    var inputPlaceholder: String? {
        didSet {
            if (oldValue == nil && inputPlaceholder != nil) || (oldValue != nil && inputPlaceholder == nil) {
                remakeInputTextConstraints()
            }
        }
    }

    var titleAttributes: [NSAttributedString.Key: Any] = [.font: UIFont.xRegular(16),
                                                          .foregroundColor: UIColor.x333333]
    {
        didSet {
            guard let title = title, !title.isEmpty else { return }
            titleLabel.attributedText = NSAttributedString(string: title, attributes: titleAttributes)
        }
    }

    var messageAttributes: [NSAttributedString.Key: Any] = [.font: UIFont.xLight(14),
                                                            .foregroundColor: UIColor.x7A7A7A]
    {
        didSet {
            guard let message = message, !message.isEmpty else { return }
            messageLabel.attributedText = NSAttributedString(string: message, attributes: messageAttributes)
        }
    }

    /// 可选类型content
    var messageAttributedString: NSMutableAttributedString? {
        didSet {
            messageLabel.attributedText = messageAttributedString
        }
    }

    /// 标题顶部距离
    var topPadding: CGFloat = 32
    /// 标题与消息间距
    var titleMessageSpacing: CGFloat = 8
    /// 标题/消息与操作按钮距离
    var bottomPadding: CGFloat = 32
    /// 消息与标题和操作按钮距离（标题和消息都存在的情况下）
    var messagePadding: CGFloat = 24
    /// 通用间距
    var margin: CGFloat = 16

    /// 点击背景关闭弹窗，默认不就可以
    var clickOutsideClose: Bool = false

    init(title: String?, message: String?) {
        super.init(frame: .zero)
        self.title = title
        self.message = message
        viewLayout()
        isInputText = false
        let gestureRecognize = UITapGestureRecognizer(target: self, action: #selector(tapDismiss))
        gestureRecognize.delegate = self
        addGestureRecognizer(gestureRecognize)
    }

    // 文本框输入实例化
    init(title: String, inputTextPlaceholder: String = "") {
        super.init(frame: .zero)
        contentView.addSubview(inputTextView)
        viewLayout()
        self.title = title
        placeholder = inputTextPlaceholder
        inputPlaceholder = inputTextPlaceholder
        inputTextView.text = inputTextPlaceholder
        isInputText = true

        RxKeyboard.instance.visibleHeight
            .skip(1).drive(onNext: { [weak self] keyboardVisibleHeight in
                guard let self = self else { return }
                if keyboardVisibleHeight > 0 {
                    self.contentView.snp.updateConstraints { make in
                        make.centerY.equalToSuperview().offset(-200)
                    }
                } else {
                    self.contentView.snp.updateConstraints { make in
                        make.centerY.equalToSuperview()
                    }
                }
                UIView.animate(withDuration: 0.25, animations: {
                    self.contentView.superview?.layoutIfNeeded()
                })
            }).disposed(by: rx.disposeBag)
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    private func viewLayout() {
        addSubview(backgroundCancelButton)
        backgroundCancelButton.snp.makeConstraints { maker in
            maker.edges.equalToSuperview()
        }

        addSubview(contentView)
        contentView.snp.makeConstraints { maker in
            maker.leading.equalToSuperview().offset(52.fit)
            maker.trailing.equalToSuperview().offset(-52.fit)
            maker.centerY.equalToSuperview()
        }
    }

    func show() {
        guard let window = UIWindow.key else { return }
        window.addSubview(self)
        if image != nil {
            remakeImageConstraints()
        } else {
            if isInputText { // 如果是文本框
                remakeInputTextConstraints()
            } else {
                remakeConstraints()
            }
        }
        snp.makeConstraints { maker in
            maker.edges.equalToSuperview()
        }
        contentView.transform = CGAffineTransform(scaleX: 0.5, y: 0.5)
        UIView.animate(withDuration: 0.15) {
            self.backgroundColor = UIColor(white: 0, alpha: 0.4)
            self.contentView.transform = .identity
            self.contentView.alpha = 1
        }
    }

    private func remakeConstraints() {
        contentView.subviews.forEach { $0.snp.removeConstraints() }
        let hasTitle = !(title ?? "").isEmpty
        let hasMessage = !(message ?? "").isEmpty
        let hasHight = !(hightString ?? "").isEmpty

        actionBar.snp.makeConstraints { maker in
            maker.leading.trailing.bottom.equalToSuperview()
            maker.height.equalTo(45)
        }
        layoutActions()

        if hasTitle {
            titleLabel.attributedText = NSAttributedString(string: title ?? "", attributes: titleAttributes)
        }

        if hasHight && hasTitle {
            let font = UIFont.xRegular(14)
            titleLabel.font = font
            titleLabel.attributedText = title?.masString(masString: hightString ?? "", lineSpace: 22 - font.lineHeight, span: -0.34, color: .xC50000, font: .xRegular(14))
        }

        if hasMessage {
            messageLabel.attributedText = NSAttributedString(string: message ?? "", attributes: messageAttributes)
        }

        titleLabel.isHidden = !hasTitle
        messageLabel.isHidden = !hasMessage
        if hasTitle && !hasMessage {
            titleLabel.snp.makeConstraints { maker in
                maker.leading.equalToSuperview().offset(margin)
                maker.trailing.equalToSuperview().offset(-margin)
                maker.top.equalToSuperview().offset(self.topPadding)
                maker.bottom.equalTo(self.actionBar.snp.top).offset(-self.bottomPadding)
            }
        } else if !hasTitle && hasMessage {
            messageLabel.snp.makeConstraints { maker in
                maker.leading.equalToSuperview().offset(margin)
                maker.trailing.equalToSuperview().offset(-margin)
                maker.top.equalToSuperview().offset(self.topPadding)
                maker.bottom.equalTo(self.actionBar.snp.top).offset(-self.bottomPadding)
            }
        } else {
            titleLabel.snp.makeConstraints { maker in
                maker.leading.equalToSuperview().offset(margin)
                maker.trailing.equalToSuperview().offset(-margin)
                maker.top.equalToSuperview().offset(margin)
            }

            messageLabel.snp.makeConstraints { maker in
                maker.leading.equalToSuperview().offset(margin)
                maker.trailing.equalToSuperview().offset(-margin)
                maker.top.equalTo(self.titleLabel.snp.bottom).offset(self.messagePadding)
                maker.bottom.equalTo(self.actionBar.snp.top).offset(-self.messagePadding)
            }
        }
    }

    // 当有图片时
    private func remakeImageConstraints() {
        contentView.subviews.forEach { $0.snp.removeConstraints() }
        let hasTitle = !(title ?? "").isEmpty
        let hasMessage = !(message ?? "").isEmpty
        if !hasTitle && !hasMessage {
            fatalError("CommonAlertView UIAlertController must have a title or a message to display")
        }

        actionBar.snp.makeConstraints { maker in
            maker.leading.trailing.bottom.equalToSuperview()
            maker.height.equalTo(45)
        }
        layoutActions()

        if hasTitle {
            titleLabel.attributedText = NSAttributedString(string: title ?? "", attributes: titleAttributes)
        }

        if hasMessage {
            messageLabel.attributedText = NSAttributedString(string: message ?? "", attributes: messageAttributes)
        }

        titleLabel.isHidden = !hasTitle
        messageLabel.isHidden = !hasMessage

        iconImageView.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalToSuperview().offset(24)
            make.size.equalTo(imageSize)
        }

        if hasTitle && !hasMessage {
            titleLabel.snp.makeConstraints { maker in
                maker.leading.equalToSuperview().offset(margin)
                maker.trailing.equalToSuperview().offset(-margin)
                maker.top.equalTo(iconImageView.snp.bottom).offset(16)
                maker.bottom.equalTo(self.actionBar.snp.top).offset(-self.bottomPadding)
            }
        } else if !hasTitle && hasMessage {
            messageLabel.snp.makeConstraints { maker in
                maker.leading.equalToSuperview().offset(margin)
                maker.trailing.equalToSuperview().offset(-margin)
                maker.top.equalTo(iconImageView.snp.bottom).offset(16)
                maker.bottom.equalTo(self.actionBar.snp.top).offset(-self.bottomPadding)
            }
        } else {
            titleLabel.snp.makeConstraints { maker in
                maker.leading.equalToSuperview().offset(margin)
                maker.trailing.equalToSuperview().offset(-margin)
                maker.top.equalTo(iconImageView.snp.bottom).offset(16)
            }

            messageLabel.snp.makeConstraints { maker in
                maker.leading.equalToSuperview().offset(margin)
                maker.trailing.equalToSuperview().offset(-margin)
                maker.top.equalTo(self.titleLabel.snp.bottom).offset(12)
                maker.bottom.equalTo(self.actionBar.snp.top).offset(-self.messagePadding)
            }
        }
    }

    /// 当有InputView时的布局
    private func remakeInputTextConstraints() {
        contentView.subviews.forEach { $0.snp.removeConstraints() }

        actionBar.snp.makeConstraints { maker in
            maker.leading.trailing.bottom.equalToSuperview()
            maker.height.equalTo(45)
        }
        layoutActions()

        titleLabel.attributedText = NSAttributedString(string: title ?? "", attributes: titleAttributes)

        titleLabel.isHidden = false
        messageLabel.isHidden = true

        titleLabel.snp.makeConstraints { maker in
            maker.leading.equalToSuperview().offset(margin)
            maker.trailing.equalToSuperview().offset(-margin)
            maker.top.equalToSuperview().offset(margin)
        }

        inputTextView.snp.makeConstraints { maker in
            maker.leading.equalToSuperview().offset(20)
            maker.trailing.equalToSuperview().offset(-20)
            maker.height.equalTo(72)
            maker.top.equalTo(self.titleLabel.snp.bottom).offset(self.margin)
            maker.bottom.equalTo(self.actionBar.snp.top).offset(-self.margin)
        }

        // 实现placeholder
        inputTextView.rx.didBeginEditing.subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            if self.inputTextView.text == self.placeholder {
                self.inputTextView.text = ""
                self.inputTextView.textColor = .x333333
            }
        }).disposed(by: rx.disposeBag)

        inputTextView.rx.didEndEditing.subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            if self.inputTextView.text == "" {
                self.inputTextView.textColor = .x7A7A7A
                self.inputTextView.text = self.placeholder
            }
        }).disposed(by: rx.disposeBag)
    }

    private func layoutActions() {
        actionBar.subviews.forEach { $0.removeFromSuperview() }
        let lineView = UIView()
        lineView.backgroundColor = kLineColor
        actionBar.addSubview(lineView)
        lineView.snp.makeConstraints { maker in
            maker.leading.top.trailing.equalToSuperview()
            maker.height.equalTo(kLineWith)
        }
        actionBar.addSubviews(actions)
        for (index, action) in actions.enumerated() {
            action.addTarget(self, action: #selector(dismiss), for: .touchUpInside)
            action.snp.makeConstraints { maker in
                maker.top.bottom.equalToSuperview()
                if index == 0 {
                    maker.leading.equalToSuperview()
                } else {
                    let preAction = self.actions[index - 1]
                    let seperator = UIView()
                    seperator.backgroundColor = kLineColor
                    self.actionBar.addSubview(seperator)
                    seperator.snp.makeConstraints { maker in
                        maker.left.equalTo(preAction.snp.right)
                        maker.top.bottom.equalToSuperview()
                        maker.width.equalTo(kLineWith)
                    }
                    maker.left.equalTo(seperator.snp.right)
                    maker.width.equalTo(preAction)
                }
                if index == self.actions.count - 1 {
                    maker.trailing.equalToSuperview()
                }
            }
        }
    }

    /// 获取文本输入框的内容
    func getInputString() -> String {
        if inputTextView.text != placeholder {
            return inputTextView.text
        } else {
            return ""
        }
    }

    @objc private func tapDismiss() {
        if clickOutsideClose {
            dismiss()
        }
    }

    @objc func dismiss() {
        UIView.animate(withDuration: 0.15) {
            self.backgroundColor = .clear
            self.contentView.transform = CGAffineTransform(scaleX: 0.1, y: 0.1)
            self.contentView.alpha = 0
        } completion: { _ in
            self.removeFromSuperview()
        }
    }
}

extension CommonAlertView: UIGestureRecognizerDelegate {
    func gestureRecognizer(_ gestureRecognizer: UIGestureRecognizer, shouldReceive touch: UITouch) -> Bool {
        if touch.view == contentView {
            return false
        }
        return true
    }
}

/// 扩展快速创建方法
extension CommonAlertView {
    class func exp_show(_ title: String?, _ message: String?, _ cancel: String?, _ confirm: String?, _ clickOutsideClose: Bool = false, _ handler: ((_ confirm: Bool) -> Void)?) {
        DispatchQueue.main.async {
            let alertView = CommonAlertView(title: title, message: message)
            alertView.clickOutsideClose = clickOutsideClose
            var actions: [CommonAlertAction] = []
            if cancel != nil {
                let cancelAction = CommonAlertAction(title: cancel!, type: .cancel) {
                    if handler != nil {
                        handler!(false)
                    }
                }
                actions.append(cancelAction)
            }

            if confirm != nil {
                let confirmAction = CommonAlertAction(title: confirm!) {
                    if handler != nil {
                        handler!(true)
                    }
                }
                actions.append(confirmAction)
            }
            alertView.actions = actions
            alertView.show()
        }
    }

    class func exp_textFieldShow(_ title: String, _ message: String?, _ cancel: String?, _ confirm: String?, _ placeholder: String, _ handler: ((_ confirm: Bool, _ text: String?) -> Void)?) {
        let alertView = CommonAlertView(title: title, inputTextPlaceholder: placeholder)

        var actions: [CommonAlertAction] = []
        if cancel != nil {
            let cancelAction = CommonAlertAction(title: "取消", type: .cancel) {
                if handler != nil {
                    handler!(false, nil)
                }
            }
            actions.append(cancelAction)
        }
        if confirm != nil {
            let okAction = CommonAlertAction(title: "提交") {
                let textField = alertView.getInputString()
                if handler != nil {
                    handler!(true, textField)
                }
            }
            actions.append(okAction)
        }
        alertView.actions = actions
        alertView.show()
    }
}

// cancle 颜色固定
enum CommonAlertActionType {
    case normal, cancel
}

class CommonAlertAction: UIButton {
    private var actionClosure: (() -> Void)?

    /// 取消按钮样式
    private lazy var cancelAttributes: [NSAttributedString.Key: Any] = [.foregroundColor: UIColor.x999999, .font: UIFont.xRegular(14)]

    init(title: String, type: CommonAlertActionType = .normal,
         attributes: [NSAttributedString.Key: Any] = [.foregroundColor: UIColor(hex: 0x1B8649)!, .font: UIFont.xRegular(14)],
         handler: (() -> Void)? = nil)
    {
        super.init(frame: .zero)
        titleLabel?.font = .xRegular(14)
        actionClosure = handler
        // 取消样式，按钮title样式固定
        if type == .cancel {
            setAttributedTitle(NSAttributedString(string: title, attributes: cancelAttributes), for: .normal)
        } else {
            setAttributedTitle(NSAttributedString(string: title, attributes: attributes), for: .normal)
        }
        addTarget(self, action: #selector(actionHandler), for: .touchUpInside)
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    @objc private func actionHandler() {
        actionClosure?()
    }
}

//
//  QTextField.swift
//  SISYPHE
//
//  Created by 西西弗文化传播有限公司 on 2019/10/31.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.Disposable
import class RxSwift.Observable
import protocol RxSwift.ReactiveCompatible
import typealias SiSYPHEBase.Function
import let SiSYPHEBase.QWidthScreen

import UIKit

enum QTextFieldRight {
    case none, visiable
}

protocol ReturnKeyDelegate: NSObjectProtocol {
    func textFieldShouldEnableReturnKey(_ textField: UITextField) -> Bool
}

class QTextField: UITextField {
    public var lastNum: String = ""

    var isPhoneText = false {
        didSet {
            if isPhoneText && !oldValue {
                phoneDisposable = rx.text.subscribe(onNext: { [weak self] in
                    guard let self = self else { return }
                    guard var source = $0?.withoutNewLines, source.count > 0 else { return }
                    if !source.isDigits {
                        // 非数字字符串提取数字
                        source = source.components(separatedBy: CharacterSet.decimalDigits.inverted).joined()
                    }
                    if source.count > 3 {
                        // 空格补位
                        source.insert(" ", at: source.index(source.startIndex, offsetBy: 3))
                        if source.count > 8 {
                            source.insert(" ", at: source.index(source.startIndex, offsetBy: 8))
                        }
                    }
                    self.lastNum = source
                    self.text = source
                })
                phoneDisposable?.disposed(by: rx.disposeBag)
            } else {
                phoneDisposable?.dispose()
                phoneDisposable = nil
            }
        }
    }

    private var phoneDisposable: Disposable?

    var textInsets = UIEdgeInsets.zero
    var borderBottomInset = UIEdgeInsets.zero {
        willSet {
            bottomBorder.snp.remakeConstraints { make in
                make.left.equalTo(newValue.left)
                make.right.equalTo(-newValue.right)
                make.bottom.equalTo(-newValue.bottom)
                make.height.equalTo(self.bottomBorderHeight)
            }
        }
    }

    var bottomBorderHeight: CGFloat = 0.5 {
        willSet {
            bottomBorder.snp.updateConstraints { maker in
                maker.height.equalTo(newValue)
            }
        }
    }

    private var textFrame = CGRect.zero

    var rightInset = UIEdgeInsets.zero
    var leftInset = UIEdgeInsets.zero

    lazy var bottomBorder = UIView().then {
        $0.backgroundColor = .xF0F0F0
    }

    lazy var beginView = UILabel()

    lazy var visiButton = UIButton().then {
        $0.contentHorizontalAlignment = .right
    }

    /// 删除按钮点击回调
    var preDeleteAction: ((_ textField: QTextField) -> Swift.Void)?

    /// 聚焦回调 - 移除错误样式
    var focusAction: Function?

    /// 聚焦时的进度
    lazy var progressBorder = UIView().then {
        $0.backgroundColor = .x046626
    }

    /// 是否显示底部聚焦进度条动画
    var showPhoneAnimat: Bool = false
    /// 是否更改底部边框
    var showBottom: Bool = true

    weak var returnKeyDelegate: ReturnKeyDelegate?

    override var hasText: Bool {
        if let enable = returnKeyDelegate?.textFieldShouldEnableReturnKey(self) {
            return enable
        }
        return super.hasText
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        viewLayout()
        bind()
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    override func layoutSubviews() {
        super.layoutSubviews()
        textFrame = frame
        rightView?.frame = rightViewRect(forBounds: bounds)
    }

    override func textRect(forBounds bounds: CGRect) -> CGRect {
        var frame = super.textRect(forBounds: bounds)
        frame.origin.x = textInsets.left
        frame.origin.y = textInsets.top
        frame.size.width = textFrame.size.width - textInsets.left - textInsets.right

        return frame
    }

    override func editingRect(forBounds bounds: CGRect) -> CGRect {
        var frame = super.editingRect(forBounds: bounds)
        frame.origin.x = textInsets.left
        frame.origin.y = textInsets.top
        frame.size.width = textFrame.size.width - textInsets.left - textInsets.right

        return frame
    }

    override func rightViewRect(forBounds bounds: CGRect) -> CGRect {
        var frame = super.rightViewRect(forBounds: bounds)
        frame.origin.x = textFrame.size.width - visiButton.frame.size.width - rightInset.right
        frame.size.width = visiButton.frame.size.width
        return frame
    }

    override func leftViewRect(forBounds bounds: CGRect) -> CGRect {
        var frame = super.leftViewRect(forBounds: bounds)
        frame.origin.x = leftInset.left
        frame.size.width = beginView.frame.size.width
        return frame
    }

    override func placeholderRect(forBounds bounds: CGRect) -> CGRect {
        var rect = super.placeholderRect(forBounds: bounds)
        rect.origin.x = textInsets.left
        rect.origin.y = textInsets.top
        rect.size.width = textFrame.size.width - textInsets.left - textInsets.right
        rect.size.height = textFrame.height
        return rect
    }

    override func drawPlaceholder(in rect: CGRect) {
        var drawRect = rect
        drawRect.size.height = bounds.height
        super.drawPlaceholder(in: drawRect)
    }

    override func deleteBackward() {
        preDeleteAction?(self)
        super.deleteBackward()
    }

    // MARK: - viewLayout

    func viewLayout() {
        addSubview(bottomBorder)
        bottomBorder.snp.makeConstraints { make in
            make.left.equalTo(borderBottomInset.left)
            make.right.equalTo(borderBottomInset.right)
            make.bottom.equalTo(borderBottomInset.bottom)
            make.height.equalTo(self.bottomBorderHeight)
        }

        bottomBorder.addSubview(progressBorder)
        progressBorder.snp.makeConstraints { make in
            make.left.top.bottom.equalToSuperview()
            make.width.equalTo(0)
        }

        rightView = visiButton
        leftView = beginView
        autocapitalizationType = .none
        if #available(iOS 10.0, *) {
            textContentType = UITextContentType(rawValue: "")
        }
    }

    func bind() {
        /// 聚焦
        rx.controlEvent([.editingDidBegin])
            .asObservable()
            .subscribe(onNext: { [weak self] _ in
                guard let self = self else { return }
                self.focusAction?()
                self.focusUpdateProgressBorder()
            }).disposed(by: rx.disposeBag)

        /// 失焦
        rx.controlEvent([.editingDidEnd, .editingDidEndOnExit])
            .asObservable()
            .subscribe(onNext: { [weak self] _ in
                guard let self = self else { return }
                self.dismissFocusUpdateProgressBorder()
            }).disposed(by: rx.disposeBag)
    }

    /// 聚焦时选中 更改底部边框色
    func focusUpdateProgressBorder() {
        if showBottom {
            if showPhoneAnimat {
                let maxW = QWidthScreen - borderBottomInset.left - borderBottomInset.right - 80
                layoutIfNeeded()
                UIView.animate(withDuration: 0.2) {
                    self.progressBorder.snp.updateConstraints { make in
                        make.width.equalTo(maxW)
                    }
                    self.layoutIfNeeded()
                }
            } else {
                bottomBorder.backgroundColor = .x046626
            }
        }
    }

    /// 进度还原
    func dismissFocusUpdateProgressBorder() {
        if showBottom {
            if showPhoneAnimat {
                progressBorder.snp.updateConstraints { make in
                    make.width.equalTo(0)
                }
            } else {
                bottomBorder.backgroundColor = .xE6E6E6
            }
        }
    }
}

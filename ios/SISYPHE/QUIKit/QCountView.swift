//
//  QCountView.swift
//  SISYPHE
//
//  Created by liyuanbo on 2019/11/26.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//

import class RxSwift.MainScheduler
import class RxSwift.PublishSubject
import protocol RxSwift.ReactiveCompatible
import typealias RxSwift.RxTimeInterval
import typealias SiSYPHEBase.Function
import typealias SiSYPHEBase.FunctionParam
import SiSYPHEUIKit
import UIKit

/// 购物车， 营销换购，其他
enum QCountViewPage {
    case cart, swap, normal, sku
}

class QCountView: UIView {
    var reduceButtonImageNormal: UIImage = UIImage.kitIcon(.minus_circle_line).withTintColor(.color_text_icon_black_4) {
        didSet {
            reduceButton.setImage(reduceButtonImageNormal, for: .normal)
        }
    }
    
    var addCommand: Bool = true {
        didSet {
            increaseButton.setImage(!addCommand ? R.image.mall_swap_d() : R.image.mall_swap_a(), for: .normal)
        }
    }

    /// 增加
    var increaseNumberBlock: FunctionParam?
    /// 减少
    var reduceNumberBlock: FunctionParam?
    /// 是否自定义弹出Toast消息
    var customToastMessage = false
    var counterPage: QCountViewPage = .normal {
        didSet {
            if counterPage == .sku {
                increaseButton.setImage(R.image.minus_circle_a(), for: .normal)
                increaseButton.setImage(R.image.minus_circle_a_d(), for: .disabled)
                reduceButton.setImage(number > 1 ? R.image.minus_circle_r() : R.image.minus_circle_r_d(), for: .normal)
                reduceButton.setImage(R.image.minus_circle_r_d(), for: .disabled)
            } else {
                increaseButton.setImage(counterPage == .swap ? R.image.mall_swap_a() : UIImage.kitIcon(.plus_circle_filled).withTintColor(.color_text_icon_black_4), for: .normal)
                increaseButton.setImage(counterPage == .swap ? R.image.mall_swap_d() : UIImage.kitIcon(.plus_circle_filled).withTintColor(.color_text_icon_black_5), for: .disabled)
                reduceButton.setImage(UIImage.kitIcon(.minus_circle_line).withTintColor(.color_text_icon_black_4), for: .normal)
                reduceButton.setImage(UIImage.kitIcon(.minus_circle_line).withTintColor(.color_text_icon_black_5), for: .disabled)
                numberField.isUserInteractionEnabled = counterPage != .swap
            }
        }
    }
    
    var cartStockAmount: Int = 0 {
        didSet {
            if counterPage == .cart {
                updateIncreaseButtonStyle(isEnable: number < cartStockAmount)
            }
        }
    }

    var isSoldOut = false {
        didSet {
            isUserInteractionEnabled = !isSoldOut
        }
    }

    var isEnable = true {
        didSet {
            reduceButton.isEnabled = isEnable
            numberField.isUserInteractionEnabled = isEnable
            increaseButton.isEnabled = isEnable
        }
    }

    /// 最大上限
    var maxNumber = Int.max {
        didSet {
            debugPrint("$$$$:\(maxNumber)")
            maxNumber = min(maxNumber, 999)
            if counterPage == .swap {
                if number > maxNumber {
                    number = maxNumber
                }
            } else {
                if isSoldOut == true {
                    number = 0
                } else {
                    isEnable = maxNumber > 0
                    if number > maxNumber {
                        number = maxNumber
                    }
                    if counterPage != .cart {
                        updateIncreaseButtonStyle(isEnable: number < maxNumber)
                    }
                }
            }
        }
    }

    /// 当前数量
    var number = 1 {
        didSet {
            if counterPage == .swap {
                // 营销换购
                reduceButton.isHidden = number == 0
                numberField.isHidden = number == 0
                
                increaseButton.setImage(!addCommand ? R.image.mall_swap_d() : R.image.mall_swap_a(), for: .normal)
                
            } else {
                if isSoldOut == true {
                    number = 0
                } else {
                    isEnable = number > 0
                    if counterPage == .sku {
                        reduceButton.setImage(number > 1 ? R.image.minus_circle_r() : R.image.minus_circle_r_d(), for: .normal)
                    } else {
                        if number > 1 {
                            reduceButton.setImage(UIImage.kitIcon(.minus_circle_line).withTintColor(.color_text_icon_black_4), for: .normal)
                        } else {
                            reduceButton.setImage(UIImage.kitIcon(.minus_circle_line).withTintColor(.color_text_icon_black_5), for: .normal)
                        }
                    }
                    
                    if counterPage == .cart {
                        updateIncreaseButtonStyle(isEnable: number < cartStockAmount)
                    } else {
                        updateIncreaseButtonStyle(isEnable: number < maxNumber)
                    }
                }
            }
            countObject.onNext(number)
        }
    }
    
    let countObject = PublishSubject<Int>()
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        viewLayout()
        action()
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func updateIncreaseButtonStyle(isEnable: Bool) {
        if counterPage == .sku {
            increaseButton.setImage(!isEnable ? R.image.minus_circle_a_d() : R.image.minus_circle_a(), for: .normal)
        } else {
            if isEnable {
                increaseButton.setImage(UIImage.kitIcon(.plus_circle_filled).withTintColor(.color_text_icon_black_3), for: .normal)
            } else {
                increaseButton.setImage(UIImage.kitIcon(.plus_circle_filled).withTintColor(.color_text_icon_black_5), for: .normal)
            }
        }
        
    }

    // MARK: - action

    func action() {
        reduceButton.rx.tap
            .throttle(RxTimeInterval.milliseconds(500), scheduler: MainScheduler.instance)
            .subscribe(onNext: { [weak self] _ in
                guard let self = self else { return }
                let currentNumber = self.numberField.isFirstResponder ? (self.numberField.text?.int ?? 1) : self.number
                if currentNumber <= 1 {
                    if !self.customToastMessage {
                        QToast(message: R.string.localizable.cartMinTitle())
                        return
                    }
                }
                if self.counterPage == .cart {
                    self.number = max(1, min(self.cartStockAmount, currentNumber - 1))
                } else if self.counterPage == .swap {
                    // 营销换购
                    self.number = max(0, currentNumber - 1)
                } else {
                    self.number = max(1, currentNumber - 1)
                }
                self.reduceNumberBlock?(self.number)
            }).disposed(by: rx.disposeBag)

        increaseButton.rx.tap
            .throttle(RxTimeInterval.milliseconds(500), scheduler: MainScheduler.instance)
            .subscribe(onNext: { [weak self] _ in
                guard let self = self else { return }
                let increased = self.numberField.isFirstResponder ? (self.numberField.text?.int ?? 1) + 1 : self.number + 1
                /// 营销换购 根据安卓描述需求 达到最大值依然要进行请求
                if increased > self.maxNumber {
                    if self.counterPage == .cart {
                        if self.maxNumber > self.cartStockAmount {
                            // self.number = min(self.maxNumber, increased)
                            QToast(message: R.string.localizable.cartMaxTitle())
                            return
                        }
                    }
                    if !self.customToastMessage {
                        QToast(message: R.string.localizable.cartMaxTitle())
                        return
                    }
                }
                self.number = min(self.maxNumber, increased)
                self.increaseNumberBlock?(self.addCommand ? self.number : self.number + 1)
            }).disposed(by: rx.disposeBag)
        
        numberField.rx.controlProperty(editingEvents: .editingDidEnd, getter: { textField -> Int in
            guard var text = textField.text, text.count > 0 else { return 1 }
            if text.count > 10 {
                text = text.slice(from: 0, to: 10)
            }
            if !text.isDigits, text.count > 0 {
                text = String(text.prefix(text.count - 1))
            }
            
            if (text.int ?? 1) > self.maxNumber {
                if !self.customToastMessage {
                    QToast(message: R.string.localizable.cartMaxTitle())
                }
            }
            
            if (text.int ?? 1) == 0 {
                if !self.customToastMessage {
                    QToast(message: R.string.localizable.cartNoneZeroTitle())
                }
            }
            
            return min(max(1, text.int ?? 1), self.maxNumber)
        }, setter: { _, _ in
            
        }).bind(onNext: { num in
            self.number = num
        }).disposed(by: rx.disposeBag)
        
        countObject.map {
            if self.counterPage != .swap {
                self.reduceButton.isEnabled = $0 > 0
                self.increaseButton.isEnabled = $0 > 0
            }
            return "\($0)"
        }.bind(to: numberField.rx.text).disposed(by: rx.disposeBag)
    }
    
    // MARK: - viewLayout

    func viewLayout() {
        addSubview(increaseButton)
        addSubview(numberField)
        addSubview(reduceButton)
        makeConstraints()
    }
    
    // MARK: - makeConstraints

    func makeConstraints() {
        reduceButton.snp.makeConstraints { maker in
            maker.leading.top.bottom.equalToSuperview()
            maker.width.equalTo(reduceButton.snp.height)
        }
        
        increaseButton.snp.makeConstraints { maker in
            maker.top.trailing.bottom.equalToSuperview()
            maker.width.equalTo(reduceButton.snp.height)
        }
        
        numberField.snp.makeConstraints { maker in
            maker.top.bottom.equalToSuperview()
            maker.left.equalTo(self.reduceButton.snp.right)
            maker.right.equalTo(self.increaseButton.snp.left)
        }
    }
    
    override func point(inside point: CGPoint, with event: UIEvent?) -> Bool {
        let area = bounds.insetBy(dx: -20, dy: -20)
        return area.contains(point)
    }
    
    // MARK: Properties
    
    lazy var reduceButton = QButton().then { button in
        button.setImage(self.reduceButtonImageNormal, for: .normal)
        button.setImage(UIImage.kitIcon(.minus_circle_line).withTintColor(.color_text_icon_black_5), for: .disabled)
        button.outInset = UIEdgeInsets(top: -20, left: -20, bottom: 20, right: 0)
    }
    
    lazy var numberField = UITextField().then { textField in
        textField.font = .xRegular(14)
        textField.textColor = .black
        textField.textAlignment = .center
        textField.keyboardType = .numberPad
        textField.text = "1"
        textField.delegate = self
    }
    
    lazy var increaseButton = QButton().then { button in
        button.setImage(counterPage == .swap ? R.image.mall_swap_a() : UIImage.kitIcon(.plus_circle_filled).withTintColor(.color_text_icon_black_3), for: .normal)
        button.setImage(counterPage == .swap ? R.image.mall_swap_d() : UIImage.kitIcon(.plus_circle_filled).withTintColor(.color_text_icon_black_5), for: .disabled)
        button.outInset = UIEdgeInsets(top: -20, left: 0, bottom: 20, right: 20)
    }
}

extension QCountView: UITextFieldDelegate {
    func textField(_ textField: UITextField, shouldChangeCharactersIn range: NSRange, replacementString string: String) -> Bool {
        // 获取输入的文本，移除向输入框中粘贴文本时，系统自动加上的空格（iOS11上有该问题）
        let new = string.replacingOccurrences(of: " ", with: "")
        // 获取编辑前的文本
        var old = NSString(string: textField.text ?? "")
        // 获取编辑后的文本
        old = old.replacingCharacters(in: range, with: new) as NSString
        // 获取数字的字符集
        let number = CharacterSet(charactersIn: "0123456789")
        // 判断编辑后的文本是否全为数字
        if old.rangeOfCharacter(from: number.inverted).location == NSNotFound {
            // number.inverted表示除了number中包含的字符以外的其他全部字符
            // 如果old中不包含其他字符，则格式正确
            // 允许本次编辑
            textField.text = old as String
            // 移动光标的位置
            DispatchQueue.main.async {
                let beginning = textField.beginningOfDocument
                let position = textField.position(from: beginning, offset: range.location + new.count)!
                textField.selectedTextRange = textField.textRange(from: position, to: position)
            }
        }
        return false
    }
}

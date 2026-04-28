//
//  CulturalNoRealNameCell.swift
//  SISYPHE
//
//  Created by awl on 2023/8/31.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import Combine
import class RxSwift.MainScheduler
import protocol RxSwift.ReactiveCompatible
import typealias RxSwift.RxTimeInterval
import enum SiSYPHEBase.PFFont
import let SiSYPHEBase.QHeightScreen
import SiSYPHEUIKit
import SnapKit
import UIKit

class CulturalNoRealNameCell: UITableViewCell {
    static func cellHight(more: Bool) -> CGFloat {
        if more {
            return 238.0
        } else {
            return 180.0
        }
    }

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.selectionStyle = .none
        backgroundColor = .color_background_gray_1
        viewLayout()
        bind()
        self.clipsToBounds = true
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    func viewLayout() {
        addSubviews([tipTitleLabel, countDesLabel])
        tipTitleLabel.snp.makeConstraints { make in
            make.top.equalToSuperview().offset(SpacingMacro.spacing_xl)
            make.left.equalToSuperview().offset(SpacingMacro.spacing_s)
            make.height.equalTo(26)
        }

        countDesLabel.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(SpacingMacro.spacing_s)
            make.top.equalTo(tipTitleLabel.snp.bottom).offset(SpacingMacro.spacing_xxs)
            make.height.equalTo(18)
        }

        let groupView = UIView()
        groupView.backgroundColor = .white
        groupView.layer.cornerRadius = 4
        groupView.layer.masksToBounds = true

        contentView.addSubview(groupView)

        groupView.snp.makeConstraints { make in
            make.top.equalTo(countDesLabel.snp.bottom).offset(SpacingMacro.spacing_xs)
            make.left.equalTo(SpacingMacro.spacing_s)
            make.right.equalTo(-SpacingMacro.spacing_s)
            make.bottom.equalToSuperview()
        }

        groupView.addSubviews([nameField, phoneView, tipCountLabel, countView, countInfoLabel])

        nameField.snp.makeConstraints { make in
            make.top.equalToSuperview()
            make.left.equalTo(SpacingMacro.spacing_s)
            make.right.equalTo(-SpacingMacro.spacing_s)
            make.height.equalTo(48)
        }

        phoneView.snp.makeConstraints { make in
            make.top.equalTo(nameField.snp.bottom)
            make.height.left.right.equalTo(nameField)
            make.height.equalTo(48)
        }

        tipCountLabel.snp.makeConstraints { make in
            make.top.equalTo(phoneView.snp.bottom)
            make.height.equalTo(48)
            make.left.equalTo(tipTitleLabel).offset(SpacingMacro.spacing_s)
        }

        countView.numTextField.isEnabled = false
        countView.snp.makeConstraints { maker in
            maker.left.equalTo(tipCountLabel.snp.right).offset(SpacingMacro.spacing_m)
            maker.centerY.equalTo(tipCountLabel.snp.centerY)
            maker.height.equalTo(20)
        }

        countInfoLabel.snp.makeConstraints { make in
            make.top.equalTo(countView.snp.bottom).offset(4)
            make.left.equalTo(countView)
        }
    }

    var maxCount = 1 {
        didSet {
            self.countView.max = maxCount
            /// 本次活动最多可选择\(maxCount)位报名人人使用attributedstring，maxCount设置颜色为主题色
            let attString = NSMutableAttributedString(string: "本次活动最多可选择\(maxCount)位报名人")
            attString.addAttributes([NSAttributedString.Key.foregroundColor: UIColor.color_text_icon_black_1], range: NSRange(location: "本次活动最多可选择".count, length: "\(maxCount)".count))
            countDesLabel.attributedText = attString
        }
    }

    lazy var tipTitleLabel = UILabel().then { label in
        label.font = .xMedium(18)
        label.textColor = .color_text_icon_black_1
        label.text = "报名信息"
    }

    lazy var tipCountLabel = UILabel().then { label in
        label.font = .xRegular(14)
        label.textColor = .color_text_icon_black_2
        label.text = "报名人数"
    }

    lazy var countDesLabel = UILabel().then { label in
        label.font = .xRegular(12)
        label.textColor = .color_text_icon_black_4
        label.text = "本次活动最多可选择3位报名人"
    }

    lazy var countInfoLabel = UILabel().then { label in
        label.font = .xRegular(12)
        label.textColor = .color_text_icon_black_4
        label.text = "活动当日,入场时可兑换 1 张入场券"
    }

    lazy var phoneLbl = UILabel().then { rightLabel in
        rightLabel.textColor = .x333333
        rightLabel.font = .xRegular(14)
        rightLabel.text = SiSYPHEAuth.mobile
    }

    lazy var countView = SIStepperView().then { stepper in
        stepper.min = 0
        stepper.max = 10
    }

    let kTextFieldLeft: CGFloat = 63
    let kTitleTFLeft: CGFloat = 1
    lazy var phoneView = UIView().then { view in
        view.backgroundColor = UIColor.white
        var leftLabel = UILabel()
        leftLabel.textColor = .color_text_icon_black_2
        leftLabel.font = .xRegular(14)
        leftLabel.text = "手机号"

        view.addSubviews([leftLabel, phoneLbl])
        leftLabel.snp.makeConstraints { make in
            make.centerY.left.equalToSuperview()
        }
        phoneLbl.snp.makeConstraints { make in
            make.left.equalTo(kTextFieldLeft)
            make.centerY.equalToSuperview()
        }
    }

    lazy var nameField: QTextField = {
        let view = QTextField()
        view.placeholder = "请输入"
        view.setPlaceHolderTextColor(.xCCCCCC)
        view.textColor = .x333333
        view.font = .xRegular(14)
        view.bottomBorderHeight = 1.0
        view.keyboardType = .emailAddress
        view.autocorrectionType = .no
        view.returnKeyType = .next
        view.clearButtonMode = .whileEditing
        view.bottomBorder.backgroundColor = .xF0F0F0
        view.leftViewMode = .always
        view.textInsets.left = kTextFieldLeft
        view.textInsets.right = 20
        view.leftInset = UIEdgeInsets(top: 0, left: kTitleTFLeft, bottom: 0, right: 0)
        view.beginView.frame = CGRect(x: 0, y: 0, width: 120, height: 30)
        view.beginView.textColor = .color_text_icon_black_2
        view.beginView.font = PFFont.pingFangSCRegular.of(size: 14)
        view.beginView.text = "报名人"
        view.addTarget(self, action: #selector(changedTextField(_:)), for: .editingChanged)

        return view
    }()

    // MARK: - 方法

    // 实时监听uitextfield字数变化
    var Title_MaxCount = 15
    @objc func changedTextField(_ textField: UITextField) {
        // 过滤高亮
        let markedTextRange = textField.markedTextRange
        if markedTextRange != nil {
            return
        }

        if let text = textField.text {
            let len = text.utf16.count
            if len > Title_MaxCount {
                textField.text = String(text.prefix(Title_MaxCount))
            }
        }
    }

    private var cancellable: Cancellable?

    func bind() {
        cancellable = countView.numTextField.publisher(for: \.text).sink(receiveValue: { count in
            guard let count = count else { return }
            let attString = NSMutableAttributedString(string: "活动当日，入场时可兑换 \(count)张入场券")
            attString.addAttributes([NSAttributedString.Key.foregroundColor: UIColor.color_text_icon_black_1], range: NSRange(location: "活动当日，入场时可兑换 ".count, length: "\(count)".count))
            self.countInfoLabel.attributedText = attString
        })

//        self.countView.countObject.debounce(RxTimeInterval.milliseconds(100),
//                                            scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] count in
//            guard let self = self else { return }
//
//            let attString = NSMutableAttributedString(string: "活动当日，入场时可兑换 \(count)张入场券")
//            attString.addAttributes([NSAttributedString.Key.foregroundColor: UIColor.color_text_icon_black_1], range: NSRange(location: "活动当日，入场时可兑换 ".count, length: "\(count)".count))
//            self.countInfoLabel.attributedText = attString
//
//        }).disposed(by: self.rx.disposeBag)

//        self.emailField.rx.text.orEmpty.subscribe(onNext: { [weak self] (text) in
//            guard let self = self else { return }
//            if text.hasPrefix(" ") || (text.hasPrefix(" ") && text.hasSuffix(" ")) {
//                return
//            }
//            var content = text.trimmingCharacters(in: .whitespaces)
//            content = content.replacingOccurrences(of: "\n", with: "")
//            if content.count > 15 {
//                //长度不能超过15位
//                content = String(content.prefix(15))
//            }
//            if self.nameField.markedTextRange?.isEmpty ?? true {
//                self.nameField.text = content
//            }
//        }).disposed(by: self.rx.disposeBag)

//            NotificationCenter.default.rx.notification(UIResponder.keyboardWillChangeFrameNotification)
//                .take(until: self.rx.deallocated).subscribe { (notification) in
//                if let keyRect = (notification.element?.userInfo?[UIResponder.keyboardFrameEndUserInfoKey] as? NSValue)?.cgRectValue {
//                    var offsetY: CGFloat  = 0
//                    if keyRect.origin.y == QHeightScreen {
//                        offsetY = 0
//                    } else {
//                        offsetY = QHeightScreen * 0.25
//                    }
//                    self.personView.remakeBottomView(isEdit: keyRect.origin.y != QHeightScreen)
//                    self.enterpriseView.remakeBottomView(isEdit: keyRect.origin.y != QHeightScreen)
//
//                    self.backView.transform = CGAffineTransform(translationX: 0, y: -offsetY)
//
//                }
//            }.disposed(by: rx.disposeBag)
    }
}

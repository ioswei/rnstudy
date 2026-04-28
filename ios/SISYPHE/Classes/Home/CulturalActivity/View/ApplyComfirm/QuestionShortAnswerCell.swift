//
//  QuestionShortAnswerCell.swift
//  SISYPHE
//
//  Created by Somer.King on 2021/9/6.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import class RxSwift.DisposeBag
import protocol RxSwift.ReactiveCompatible
import struct SiSYPHEUIKit.SpacingMacro
import UIKit

class QuestionShortAnswerCell: UITableViewCell {
    private let placeholder: String = "输入文字"

    var disposeBag = DisposeBag()

    override func prepareForReuse() {
        super.prepareForReuse()
        disposeBag = DisposeBag()
        bind()
    }

    var isUpdatingModel = false

    var questionModal: QuestionModel? {
        didSet {
            if questionModal == oldValue {
                return
            }
            isUpdatingModel = true
            self.setupTitle(questionModal: questionModal!)
            if questionModal?.questionAnswer.count == 0 { // 没有填入简答内容的时候
                countLabel.text = "0/250"
                inputTextView.textColor = .x999999
                inputTextView.text = placeholder
            } else {
                self.countLabel.text = "\(questionModal?.questionAnswer.count ?? 0)/250"
                inputTextView.text = questionModal?.questionAnswer
                inputTextView.textColor = .x333333
            }
            isUpdatingModel = false
        }
    }

    override var frame: CGRect {
        didSet {
            if questionModal?.questionIndex == 0 {
                backView.configureTopCornerRadius(4)
            } else if questionModal?.isLastQuestion == true {
                backView.configureBottomCornerRadius(4)
            } else {
                backView.layer.mask = nil
            }
        }
    }

    // 分开设置，以至于可以换行不至于在序号下面
    lazy var sortNumberLabel = UILabel().then { label in
        label.font = .xRegular(14)
        label.textColor = .x333333
//        label.text = "3."
    }

    lazy var questionTitleLabel = UILabel().then { label in
        label.font = .xMedium(14)
        label.textColor = .black
        label.numberOfLines = 0
//        label.text = "《就喜欢你看不惯我又干不掉我》中，你最喜 欢的一句话是？"
    }

    // 背景View
    lazy var backView = UIView().then { view in
        view.backgroundColor = .white
    }

    lazy var inputTextView = UITextView().then { view in
        view.textContainerInset = UIEdgeInsets(top: 10, left: 13, bottom: 11, right: 14)
        view.cornerRadius = 4
        view.borderColor = .color_line_gray_2
        view.borderWidth = 1
        view.font = .xRegular(14)
        view.backgroundColor = .clear
        view.textColor = .x999999
        view.text = placeholder
    }

    lazy var countLabel = UILabel().then { countLabel in
        countLabel.textColor = .x999999
        countLabel.font = .xRegular(12)
        countLabel.text = "0/250"
    }

    /// 设置问题标题
    func setupTitle(questionModal: QuestionModel) {
        sortNumberLabel.text = String(format: "%d.", questionModal.questionIndex + 1)

        let attributeString = NSMutableAttributedString(string: questionModal.questionTitle)

        questionTitleLabel.attributedText = attributeString

        if questionModal.required {
            requiredImageView.isHidden = false
            requiredImageView.snp.updateConstraints { make in
                make.left.equalToSuperview().offset(SpacingMacro.spacing_s * 2)
                make.width.equalTo(9)
            }
        } else {
            requiredImageView.isHidden = true
            requiredImageView.snp.updateConstraints { make in
                make.left.equalToSuperview().offset(SpacingMacro.spacing_s)
                make.width.height.equalTo(0)
            }
        }
    }

    func bind() {
        // 实现placeholder
        inputTextView.rx.didBeginEditing.subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            if self.isUpdatingModel {
                return
            }
            if self.inputTextView.text == self.placeholder {
                self.inputTextView.text = ""
                self.inputTextView.textColor = .x333333
            }
        }).disposed(by: disposeBag)

        inputTextView.rx.didEndEditing.subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            if self.inputTextView.text != self.placeholder {
                self.questionModal?.questionAnswer = self.inputTextView.text
            } else {
                self.questionModal?.questionAnswer = ""
            }
            if self.inputTextView.text == "" {
                self.inputTextView.textColor = .x999999
                self.inputTextView.text = self.placeholder
            }
        }).disposed(by: disposeBag)

        // 判断文字字数
        inputTextView.rx.text.subscribe(onNext: { [weak self] text in
            guard let self = self else { return }
            guard let text = text else {
                self.countLabel.text = "0/250"
                self.inputTextView.text = self.placeholder
                return
            }
            if text == self.placeholder {
                self.countLabel.text = "0/250"
            } else {
                if text.count > 250 {
                    // 超过50个字截取字符串
                    let index0 = text.index(text.startIndex, offsetBy: 0)
                    let index249 = text.index(text.startIndex, offsetBy: 249)
                    self.inputTextView.text = String(text[index0 ... index249])
                    QToast(message: "字数超过限制")
                    self.countLabel.text = "250/250"
                    self.inputTextView.endEditing(true)
                } else {
                    self.countLabel.text = "\(text.count)/250"
                }
            }

            if self.inputTextView.text != self.placeholder {
                self.questionModal?.questionAnswer = self.inputTextView.text
            } else {
                self.questionModal?.questionAnswer = ""
            }
        }).disposed(by: disposeBag)
    }

    let requiredImageView = UIImageView(image: .init(named: "question_required"))

    func layoutView() {
        backgroundColor = .color_background_gray_1
        contentView.addSubview(backView)
        backView.snp.makeConstraints { make in
            make.left.equalTo(SpacingMacro.spacing_s)
            make.right.equalTo(-SpacingMacro.spacing_s)
            make.top.bottom.equalTo(contentView)
        }

        contentView.addSubview(requiredImageView)
        contentView.addSubview(sortNumberLabel)

        requiredImageView.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(SpacingMacro.spacing_s * 2)
            make.centerY.equalTo(sortNumberLabel)
            make.height.equalTo(9)
            make.width.equalTo(9)
        }

        sortNumberLabel.snp.makeConstraints { make in
            make.left.equalTo(requiredImageView.snp.right).offset(SpacingMacro.spacing_s)
            make.top.equalTo(contentView).offset(18)
        }

        contentView.addSubview(questionTitleLabel)
        questionTitleLabel.snp.makeConstraints { make in
            make.left.equalTo(sortNumberLabel.snp.right).offset(SpacingMacro.spacing_xs)
            make.top.equalTo(contentView).offset(18)
            make.right.equalTo(contentView).offset(-40)
        }

        contentView.addSubview(inputTextView)
        inputTextView.snp.makeConstraints { make in
            make.left.equalTo(contentView).offset(SpacingMacro.spacing_s * 2)
            make.right.equalTo(contentView).offset(-SpacingMacro.spacing_s * 2)
            make.top.equalTo(questionTitleLabel.snp.bottom).offset(12)
            make.height.equalTo(90)
        }

        contentView.addSubview(countLabel)
        countLabel.snp.makeConstraints { make in
            make.right.equalTo(inputTextView)
            make.top.equalTo(inputTextView.snp.bottom).offset(9)
            make.bottom.equalTo(contentView).offset(-9)
        }
    }

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        selectionStyle = .none
        layoutView()
        bind()
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    override func awakeFromNib() {
        super.awakeFromNib()
        // Initialization code
    }

    override func setSelected(_ selected: Bool, animated: Bool) {
        super.setSelected(selected, animated: animated)

        // Configure the view for the selected state
    }
}

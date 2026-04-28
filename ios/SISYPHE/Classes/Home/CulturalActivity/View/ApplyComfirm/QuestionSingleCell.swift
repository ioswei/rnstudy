//
//  QuestionSingleCell.swift
//  SISYPHE
//
//  Created by Somer.King on 2021/9/6.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import struct SiSYPHEUIKit.SpacingMacro
import UIKit

let issueHeight = 28

class QuestionSingleCell: UITableViewCell {
    var questionModal: QuestionModel? {
        didSet {
            if questionModal == oldValue {
                return
            }

            setupTitle(questionModal: questionModal!)
            setupQuestionCell(questionModal: questionModal!)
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

    /// 选中答案
    var selectedAnswerModal: AnswerModel?

    /// 当前选择button
    var selectedAnswerButton: UIButton?

    /// 问题cell 按钮
    var questionCellButtonArray: [UIButton] = []

    // 分开设置，以至于可以换行不至于在序号下面
    lazy var sortNumberLabel = UILabel().then { label in
        label.font = .xRegular(14)
        label.textColor = .black
    }

    lazy var questionTitleLabel = UILabel().then { label in
        label.font = .xMedium(14)
        label.textColor = .black
        label.numberOfLines = 0
    }

    /// 答案内容View
    lazy var questionContentView = UIView()

    /// 背景View
    lazy var backView = UIView().then { view in
        view.backgroundColor = .white
    }

    /// 设置问题标题
    func setupTitle(questionModal: QuestionModel) {
        sortNumberLabel.text = String(format: "%d.", questionModal.questionIndex + 1)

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

        questionTitleLabel.attributedText = NSMutableAttributedString(string: questionModal.questionTitle)
        questionTypeLabel.text = questionModal.questionType.description
    }

    /// 设置选择问题
    func setupQuestionCell(questionModal: QuestionModel) {
        questionContentView.removeSubviews()
        selectedAnswerModal = nil
        selectedAnswerButton = nil
        let array = questionModal.questionContentList
        for questionContent in questionModal.questionContentList {
            if questionModal.questionAnswer.contains(questionContent.contentItemId) {
                questionContent.isSelected = true
            }
        }

        var tempLabel: UILabel?
        for i in 0 ..< array.count {
            // 问题前面选择框
            let choseIcon = UIImageView()
            questionContentView.addSubview(choseIcon)
            if tempLabel == nil {
                choseIcon.snp.makeConstraints { make in
                    make.left.equalTo(questionContentView).offset(12)
                    make.top.equalTo(questionContentView).offset(7)
                    make.width.height.equalTo(14)
                }
            } else {
                choseIcon.snp.makeConstraints { make in
                    make.left.equalTo(questionContentView).offset(12)
                    make.top.equalTo(tempLabel!.snp.bottom).offset(14)
                    make.width.height.equalTo(14)
                }
            }

            let answerLable = UILabel()
            answerLable.qk.setProperty(font: .xRegular(14), title: array[i].contentItemValue, fontColor: .x333333)
            answerLable.numberOfLines = 0
            questionContentView.addSubview(answerLable)
            if i == array.count - 1 {
                answerLable.snp.makeConstraints { make in
                    make.top.equalTo(choseIcon).offset(-3.5)
                    make.left.equalTo(choseIcon.snp.right).offset(7)
                    make.right.equalTo(questionContentView).offset(-24)
                    make.bottom.equalTo(contentView).offset(-7)
                }
            } else {
                answerLable.snp.makeConstraints { make in
                    make.top.equalTo(choseIcon).offset(-3.5)
                    make.left.equalTo(choseIcon.snp.right).offset(7)
                    make.right.equalTo(questionContentView).offset(-24)
                }
            }

            tempLabel = answerLable

            let issueButton = AnswerButton()
            issueButton.choseIcon = choseIcon
            questionContentView.addSubview(issueButton)
            issueButton.snp.makeConstraints { make in
                make.left.equalTo(questionContentView).offset(12)
                make.top.equalTo(answerLable).offset(-7)
                make.bottom.equalTo(answerLable).offset(7)
                make.right.equalTo(questionContentView)
            }

            issueButton.tag = i
            issueButton.isSelected = array[i].isSelected
            if array[i].isSelected {
                selectedAnswerButton = issueButton
            }
            questionCellButtonArray.append(issueButton)
            issueButton.addTarget(self, action: #selector(selectedAnswer), for: .touchUpInside)
        }
    }

    // 点击单个cell
    @objc func selectedAnswer(button: UIButton) {
        if selectedAnswerButton == button {
            button.isSelected = !button.isSelected
            selectedAnswerModal?.isSelected = button.isSelected
            return
        }
        // 更改button选中状态
        button.isSelected = true
        selectedAnswerButton?.isSelected = false
        selectedAnswerButton = button

        // 修改模型选中状态
        selectedAnswerModal?.isSelected = false
        let selectedModal = questionModal?.questionContentList[button.tag]
        selectedModal?.isSelected = true
        selectedAnswerModal = selectedModal
    }

    let requiredImageView = UIImageView(image: .init(named: "question_required"))

    lazy var questionTypeLabel = UILabel().then { label in
        label.font = .xRegular(12)
        label.textColor = UIColor(red: 26, green: 26, blue: 26)
        label.cornerRadius = 2
        label.backgroundColor = UIColor(red: 245, green: 245, blue: 245)
        label.textAlignment = .center
    }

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
        contentView.addSubview(questionTypeLabel)

        requiredImageView.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(SpacingMacro.spacing_s * 2)
            make.centerY.equalTo(sortNumberLabel)
            make.height.equalTo(9)
            make.width.equalTo(9)
        }

        sortNumberLabel.snp.makeConstraints { make in
            make.left.equalTo(requiredImageView.snp.right).offset(SpacingMacro.spacing_xs)
            make.top.equalTo(contentView).offset(10)
        }

        questionTypeLabel.snp.makeConstraints { make in
            make.left.equalTo(sortNumberLabel.snp.right).offset(SpacingMacro.spacing_xs)
            make.centerY.equalTo(sortNumberLabel)
            make.height.equalTo(18)
            make.width.equalTo(32)
        }

        contentView.addSubview(questionTitleLabel)
        questionTitleLabel.snp.makeConstraints { make in
            make.left.equalTo(questionTypeLabel.snp.right).offset(SpacingMacro.spacing_xs)
            make.top.equalTo(contentView).offset(10)
            make.right.equalTo(contentView).offset(-40)
        }

        contentView.addSubview(questionContentView)
        questionContentView.snp.makeConstraints { make in
            make.top.equalTo(questionTitleLabel.snp.bottom).offset(8)
            make.left.equalTo(16)
            make.right.equalTo(-16)
            make.bottom.equalTo(contentView)
//            make.height.equalTo(0)
        }
    }

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        selectionStyle = .none
        layoutView()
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

extension UIView {
    func configureTopCornerRadius(_ radius: CGFloat) {
        let maskLayer = CAShapeLayer()
        maskLayer.path = UIBezierPath(roundedRect: bounds,
                                      byRoundingCorners: [.topLeft, .topRight],
                                      cornerRadii: CGSize(width: radius, height: radius)).cgPath
        layer.mask = maskLayer
    }

    func configureBottomCornerRadius(_ radius: CGFloat) {
        let maskLayer = CAShapeLayer()
        maskLayer.path = UIBezierPath(roundedRect: bounds,
                                      byRoundingCorners: [.bottomLeft, .bottomRight],
                                      cornerRadii: CGSize(width: radius, height: radius)).cgPath
        layer.mask = maskLayer
    }
}

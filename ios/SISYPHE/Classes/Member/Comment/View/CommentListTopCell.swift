//
//  CommentListTopCell.swift
//  SISYPHE
//
//  Created by AWL on 2020/9/17.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//


import class SiSYPHEBase.BaseCell
import typealias SiSYPHEBase.Function
import let SiSYPHEBase.kMargin
import UIKit

class CommentListTopCell: CommentBaseCell {
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        selectionStyle = .none
        viewLayout()
        backgroundColor = UIColor.clear
        let longPressGes = UILongPressGestureRecognizer(target: self, action: #selector(longPressGestureClick(recognizer:)))
        longPressGes.minimumPressDuration = 0.5
        contentView.addGestureRecognizer(longPressGes)
        moduleView.iconViewTap.require(toFail: longPressGes)
        
        let longPressContentGes = UILongPressGestureRecognizer(target: self, action: #selector(longPressGestureClick(recognizer:)))
        moduleView.contentLabel.addGestureRecognizer(longPressContentGes)
    }

    @objc func longPressGestureClick(recognizer: UILongPressGestureRecognizer) {
        if recognizer.state == .began {
            moduleView.moreButton.sendActions(for: .touchUpInside)
        }
    }

    /// 点击开更多按钮
    var showMoreBlock: Function? {
        didSet {
            moduleView.showMoreBlock = showMoreBlock
        }
    }

    /// 点击排序
    var sortBlock: ((CommentListNetType) -> Void)?

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    var model: (CommentListModel, String, CommentListType) = (CommentListModel(), "", .detail) {
        didSet {
            titleLbl.text = model.1
            if model.2 == .all { // 处理时间规则
                moduleView.timeLbl.text = QDate.timeTransRule(timeStamp: model.0.createTimeLong)
                defaultButton.isHidden = false
                newButton.isHidden = false
                lineView.isHidden = false
                titleLbl.snp.updateConstraints { make in
                    make.top.equalTo(16)
                }
            } else { // 处理成 年月日
                moduleView.timeLbl.text = QDate.timeTransYearFormat(timeStamp: model.0.createTimeLong)
                defaultButton.isHidden = true
                newButton.isHidden = true
                lineView.isHidden = true
                titleLbl.snp.updateConstraints { make in
                    make.top.equalTo(8)
                }
            }
            moduleView.type = model.2
            moduleView.model = model.0

            if moduleView.model.refType == .winWill {
                titleLbl.textColor = UIColor.adapterColor("#DFD3C3")
                countLabel.textColor = UIColor.adapterColor("#DFD3C3")
                defaultButton.setTitleColor(UIColor.adapterColor("#DFD3C3"), for: .selected)
                newButton.setTitleColor(UIColor.adapterColor("#DFD3C3"), for: .selected)
                defaultButton.setTitleColor(UIColor.adapterColor("#FFF8DD", 0.4), for: .normal)
                newButton.setTitleColor(UIColor.adapterColor("#FFF8DD", 0.4), for: .normal)
            }
        }
    }

    /// 设置count
    func setCommentCount(count: Int) {
        if count <= 0 {
            countLabel.text = ""
        } else {
            countLabel.text = "(\(count))"
        }
    }

    func viewLayout() {
        contentView.addSubview(moduleView)
        contentView.addSubview(titleLbl)
        contentView.addSubview(countLabel)
        contentView.addSubview(defaultButton)
        contentView.addSubview(newButton)

        titleLbl.snp.remakeConstraints { make in
            make.top.equalTo(16)
            make.left.equalTo(kMargin)
            make.height.equalTo(24)
        }

        countLabel.snp.remakeConstraints { make in
            make.centerY.equalTo(titleLbl)
            make.left.equalTo(titleLbl.snp.right).offset(4)
            make.height.equalTo(24)
        }

        moduleView.snp.makeConstraints { make in
            make.left.equalTo(kMargin)
            make.right.equalTo(-kMargin)
            make.top.equalTo(titleLbl.snp.bottom).offset(8)
            make.bottom.equalToSuperview()
        }

        newButton.snp.makeConstraints { make in
            make.right.equalToSuperview().offset(-6)
            make.width.equalTo(44)
            make.centerY.equalTo(titleLbl)
            make.height.equalTo(20)
        }

        defaultButton.snp.makeConstraints { make in
            make.right.equalToSuperview().offset(-50)
            make.width.equalTo(44)
            make.centerY.equalTo(titleLbl)
            make.height.equalTo(20)
        }

        lineView = UIView().then { lineView in
            lineView.backgroundColor = .adapterColor("#CCCCCC")
        }

        contentView.addSubview(lineView)
        lineView.snp.makeConstraints { make in
            make.left.equalTo(defaultButton.snp.right)
            make.width.equalTo(0.5)
            make.height.equalTo(13)
            make.centerY.equalTo(titleLbl)
        }
    }

    /// 点击事件
    @objc
    func sortButtonClick(button: UIButton) {
        if button == selectedButton {
            return
        }
        selectedButton?.isSelected = false
        button.isSelected = true
        selectedButton = button

        if sortBlock != nil {
            sortBlock!(CommentListNetType(rawValue: button.tag) ?? CommentListNetType.normal)
        }
    }

    lazy var titleLbl: UILabel = {
        let titleLbl = UILabel()
        titleLbl.textColor = UIColor.black
        titleLbl.font = .sBold16
        return titleLbl
    }()

    lazy var countLabel: UILabel = {
        let titleLbl = UILabel()
        titleLbl.textColor = UIColor.black
        titleLbl.font = .sBold12
        return titleLbl
    }()

    var selectedButton: UIButton?

    var lineView: UIView!
    /// 默认按钮
    lazy var defaultButton = UIButton().then { button in
        button.qk.setProperty(font: .xRegular(12), title: "默认", fontColor: .adapterColor("#999999"))
        button.setTitleColor(UIColor.black, for: .selected)
        button.isSelected = true
        button.addTarget(self, action: #selector(sortButtonClick), for: .touchUpInside)
        button.tag = CommentListNetType.normal.rawValue
        selectedButton = button
    }

    /// 最新按钮
    lazy var newButton = UIButton().then { button in
        button.qk.setProperty(font: .xRegular(12), title: "最新", fontColor: .adapterColor("#999999"))
        button.setTitleColor(UIColor.black, for: .selected)
        button.addTarget(self, action: #selector(sortButtonClick), for: .touchUpInside)
        button.tag = CommentListNetType.new.rawValue
    }
}

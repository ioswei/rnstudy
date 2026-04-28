//
//  CommentListCell.swift
//  SISYPHE
//
//  Created by AWL on 2020/9/16.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//  屏幕列表cell

import let SiSYPHEBase.kMargin
import protocol HandyJSON.HandyJSONEnum
import protocol HandyJSON.HandyJSON
import class SiSYPHEBase.BaseCell
import typealias SiSYPHEBase.Function
import UIKit
enum CommentListType: Int, HandyJSONEnum {
    /// 全部评论
    case all = 1
    /// 评论详情
    case detail = 2
}

class CommentListCell: CommentBaseCell {
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        viewLayout()
        backgroundColor = UIColor.clear
        let longPressGes = UILongPressGestureRecognizer(target: self, action: #selector(longPressGestureClick(recognizer:)))
        longPressGes.minimumPressDuration = 0.5
        contentView.addGestureRecognizer(longPressGes)
        moduleView.iconViewTap.require(toFail: longPressGes)
        
        let longPressContentGes = UILongPressGestureRecognizer(target: self, action: #selector(longPressGestureClick(recognizer:)))
        moduleView.contentLabel.addGestureRecognizer(longPressContentGes)
//        moduleView.nameLabelTap.require(toFail: longPressGes)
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

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    var model: (CommentListModel, CommentListType) = (CommentListModel(), .all) {
        didSet {
            if model.1 == .all { // 处理时间规则
                moduleView.timeLbl.text = QDate.timeTransRule(timeStamp: model.0.createTimeLong)
            } else if model.1 == .detail { // 处理成 年月日
                moduleView.timeLbl.text = QDate.timeTransYearFormat(timeStamp: model.0.createTimeLong)
            }
            moduleView.type = model.1
            moduleView.model = model.0
        }
    }

    func viewLayout() {
        selectionStyle = .none
        contentView.addSubview(moduleView)
        moduleView.snp.makeConstraints { make in
            make.left.equalTo(kMargin)
            make.right.equalTo(-kMargin)
            make.top.equalToSuperview()
            make.bottom.equalToSuperview()
        }
    }
}

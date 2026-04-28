//
//  MyOrderDetailNoteCell.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2022/4/2.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QWidthScreen
import UIKit


class MyOrderDetailNoteCell: UITableViewCell {

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.viewLayout()
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    var model: MyOrderModel = MyOrderModel() {
        didSet {
            self.desLabel.text = self.model.orderMainInfoDTO.memo
            self.updateLayout()
        }
    }

    func updateLayout() {
        let textStr = self.desLabel.text ?? ""
        let width = textStr.si.widthForComment(font: .xRegular(14), height: 14)
        let titleWidth = 56.0//方案1： "备注".si.widthForComment(font: .xRegular(14), height: 14) //方案2：  56
        if width > QWidthScreen - 32 - 16 - titleWidth {
            self.desLabel.si.lineHeight(22, .justified, lineBreakMode: .byTruncatingTail)
            self.titleLabel.snp.remakeConstraints { make in
                make.top.left.equalTo(16)
                make.width.equalTo(titleWidth)
                make.right.equalTo(-16)
            }
            self.desLabel.snp.remakeConstraints { make in
                make.left.right.equalTo(self.titleLabel)
                make.top.equalTo(self.titleLabel.snp.bottom).offset(4)
                make.bottom.equalTo(-16)
            }
        } else {
            self.titleLabel.snp.remakeConstraints { make in
                make.top.left.equalTo(16)
                make.width.equalTo(titleWidth)
                make.bottom.equalTo(-16)
            }
            self.desLabel.snp.remakeConstraints { make in
                make.right.equalTo(-16)
                make.left.equalTo(self.titleLabel.snp.right).offset(16)
                make.centerY.equalTo(self.titleLabel)
            }
        }
    }

    // MARK: - viewLayout
    func viewLayout() {
        self.selectionStyle = .none
        self.addSubview(self.titleLabel)
        self.addSubview(self.desLabel)
        self.addSubview(self.lineView)
        self.lineView.snp.makeConstraints { make in
            make.right.equalTo(-16)
            make.left.equalTo(16)
            make.height.equalTo(0.5)
            make.top.equalToSuperview()
        }
        self.titleLabel.snp.makeConstraints { make in
            make.top.left.equalTo(16)
            make.bottom.equalTo(-16)
        }
        self.desLabel.snp.makeConstraints { make in
            make.right.equalTo(-16)
            make.left.equalTo(self.titleLabel.snp.right).offset(16)
            make.centerY.equalTo(self.titleLabel)
        }
    }

    lazy var lineView: UIView = {
        let view = UIView()
        view.backgroundColor = .xF0F0F0
        return view
    }()

    lazy var titleLabel: UILabel = {
        let view = UILabel()
        view.font = .xRegular(14)
        view.textColor = UIColor.black
        view.textAlignment = .left
        view.numberOfLines = 0
        view.text = "备注"
        return view
    }()

    lazy var desLabel: UILabel = {
        let view = UILabel()
        view.font = .xRegular(14)
        view.textColor = .x7A7A7A
        view.numberOfLines = 0
        view.textAlignment = .right
        return view
    }()
}


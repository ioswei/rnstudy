//
//  QAfterTextViewCell.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2020/9/2.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import class SiSYPHEBase.BaseCell
import UIKit


class QAfterTextViewCell: BaseCell {

    // MARK: - viewLayout
    override func viewLayout() {
        contentView.addSubview(bgView)
        bgView.snp.makeConstraints { (make) in
            make.left.equalTo(16)
            make.right.equalTo(-16)
            make.top.equalTo(0)
            make.height.equalTo(130)
            make.bottom.equalTo(-33)
        }
        bgView.addSubview(textView)
        textView.snp.makeConstraints { (make) in
            make.top.left.equalTo(0)
            make.right.bottom.equalTo(-8)
        }
        contentView.addSubview(countLabel)
        countLabel.snp.makeConstraints { (make) in
            make.right.equalTo(-16)
            make.width.equalTo(100)
            make.bottom.equalTo(-16)
        }
    }
    // MARK: - lazy properties
    lazy var bgView: UIView = {
        let view = UIView()
        view.backgroundColor = .clear
        view.si.viewRadius(4)
        view.layer.borderWidth = 0.5
        view.layer.borderColor = UIColor.adapterColor("#CCCCCC").cgColor
        return view
    }()
    lazy var countLabel: UILabel = {
        let view = UILabel()
        view.font = .xLight(12)
        view.textAlignment = .right
        view.textColor = .x7A7A7A
        view.numberOfLines  = 1
        view.textAlignment = .right
        view.text = "0/100"
        return view
    }()
    lazy var textView: TextViewMaster = {
        let view = TextViewMaster()
        view.font = .xLight(14)
        view.textColor = .black
        view.backgroundColor = .clear
        view.placeHolderTopPadding = 0
        view.placeHolderColor = .xC1C1C1
        view.placeHolderFont = .xLight(14)
        view.placeHolder = "为尽快处理您的售后申请，请填写详细描述。"
        view.cornerRadius = 4
        view.textContainerInset = UIEdgeInsets(top: 10, left: 7, bottom: 16, right: 16)
        return view
    }()
}

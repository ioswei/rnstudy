//
//  SIGoodsDetailOtherCell.swift
//  SISYPHE
//
//  Created by blank on 2024/10/15.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//
import SiSYPHEUIKit
import UIKit

class SIGoodsDetailOtherCell: SIGoodsDetailBaseCell {
    
    class func cellHeight() -> CGFloat {
        return SpacingMacro.spacing_s + 13.sfit
    }
    
    override var model: Any? {
        didSet {
            if let model = model as? SIGoodsDetailPromiseModel {
                bgView.removeSubviews()
                var lastView: UIView?
                model.promiseInfoList.enumerated().forEach { index, itemModel in
                    let iconView = UIImageView()
                    iconView.image = itemModel.support ? UIImage.kitIcon(.check_cricle_line).withTintColor(.color_text_icon_black_3) : UIImage.kitIcon(.report_line).withTintColor(.color_text_icon_black_3)
                    bgView.addSubview(iconView)
                    iconView.snp.makeConstraints { make in
                        make.top.bottom.equalToSuperview()
                        make.size.equalTo(CGSize(width: 13, height: 13).sfit)
                        if let lastView = lastView {
                            make.left.equalTo(lastView.snp.right).offset(SpacingMacro.spacing_xxs)
                        } else {
                            make.left.equalToSuperview()
                        }
                    }
                    let label = SILabel.siLabel(.font_label_03_400(), textColor: .color_text_icon_black_3, text: itemModel.content)
                    label.text = itemModel.title
                    if index == model.promiseInfoList.count - 1  || model.promiseInfoList.count == 1 {
                        label.text = itemModel.title
                    } else {
                        label.text = "\(itemModel.title)·"
                    }
                    bgView.addSubview(label)
                    label.snp.makeConstraints { make in
                        make.left.equalTo(iconView.snp.right).offset(SpacingMacro.spacing_xxs)
                        make.centerY.equalToSuperview()
                        if index == model.promiseInfoList.count - 1 {
                            make.right.equalToSuperview()
                        }
                    }
                    lastView = label
                }
            }
        }
    }
    
    override func viewLayout() {
        super.viewLayout()
        containerView.backgroundColor = contentView.backgroundColor
        containerView.addSubview(bgView)
        bgView.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.bottom.equalToSuperview()
        }
    }
    
    private lazy var bgView: UIView = {
        let view = UIView()
        return view
    }()
}

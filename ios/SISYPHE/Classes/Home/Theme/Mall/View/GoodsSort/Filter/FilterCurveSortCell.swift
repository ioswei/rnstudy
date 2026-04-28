//
//  FilterCurveSortCell.swift
//  SISYPHE
//
//  Created by blank on 2023/3/3.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class FilterCurveSortCell: UITableViewCell {
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        selectionStyle = .none
        viewLayout()
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    func viewLayout() {
        contentView.addSubview(titleContentLabel)
        contentView.addSubview(selectImageView)
        titleContentLabel.snp.makeConstraints { make in
            make.center.equalTo(contentView)
            make.bottom.equalTo(contentView).offset(-6)
            make.top.equalTo(contentView).offset(6)
            make.left.greaterThanOrEqualTo(contentView).offset(22)
        }
        selectImageView.snp.makeConstraints { make in
            make.left.equalTo(titleContentLabel.snp.right).offset(3)
            make.right.lessThanOrEqualTo(contentView).offset(-7)
            make.centerY.equalTo(contentView)
            make.size.equalTo(CGSize(width: 9, height: 8))
        }
    }

    func updateState(isSelect: Bool) {
        titleContentLabel.textColor = isSelect ? .black : .x666666
        selectImageView.isHidden = isSelect ? false : true

//        titleContentLabel.snp.remakeConstraints {make in
//            make.centerY.equalTo(contentView)
//            make.left.equalTo(contentView).offset(16)
//            if !isSelect {
//                make.right.equalTo(contentView).offset(-16)
//            }
//        }
    }

    lazy var titleContentLabel = UILabel().then { label in
        label.font = .xRegular(12.fit)
        label.textColor = .x666666
        label.text = "价格由高到低"
        label.textAlignment = .center
        label.numberOfLines = 2
    }

    lazy var selectImageView = UIImageView().then { imageView in
        imageView.image = UIImage(named: "mall_filter_select")
    }
}

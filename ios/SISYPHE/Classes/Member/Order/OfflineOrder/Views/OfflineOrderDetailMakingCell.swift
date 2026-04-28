//
//  OfflineOrderDetailMakingCell.swift
//  SISYPHE
//
//  Created by Link on 2023/2/24.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class OfflineOrderDetailMakingCell: UITableViewCell {
    
    var model: OfflineOrderModel? {
        didSet {
            guard let model = model else { return }
            titleLabel.text = "取餐码：\(model.coffeeFetchNumber)"
        }
    }

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.viewLayout()
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    func viewLayout() {
        self.selectionStyle = .none
        self.contentView.addSubviews([self.titleLabel, self.bottomImageView])
        self.titleLabel.snp.makeConstraints { maker in
            maker.top.equalToSuperview().offset(14)
            maker.height.equalTo(30)
            maker.left.equalTo(16)
        }
        self.bottomImageView.snp.makeConstraints { maker in
            maker.top.equalTo(60)
            maker.bottom.left.right.equalToSuperview()
            maker.height.equalTo(2)
        }
    }

    let bottomImageView = UIImageView.init(image: R.image.ic_orderdetail_dottedline()).then { imageView in
        imageView.contentMode = .scaleAspectFill
    }

    let titleLabel = UILabel().then { label in
        label.font = .xSemibold(22)
        label.textColor = .black
        label.text = "取餐码：43"
    }
}


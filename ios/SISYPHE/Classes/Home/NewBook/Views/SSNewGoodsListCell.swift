//
//  SSNewGoodsListCell.swift
//  SISYPHE
//
//  Created by blank on 2023/6/14.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//


import typealias SiSYPHEBase.Function
import UIKit
import let SiSYPHEBase.kMargin

class SSNewGoodsListCell: UITableViewCell {
    var cartClosure: Function?

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        selectionStyle = .none
        viewLayout()
    }

    @available(*, unavailable)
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

    func viewLayout() {
        contentView.backgroundColor = .white
        containerView.cartClosure = { [weak self] in
            guard let self = self else { return }
            self.cartClosure?()
        }

        contentView.addSubview(containerView)
        containerView.snp.makeConstraints { maker in
            maker.left.equalToSuperview().offset(kMargin)
            maker.right.equalToSuperview().offset(-kMargin)
            maker.top.equalToSuperview().offset(10)
            maker.bottom.equalToSuperview().offset(-10)
        }

        isSkeletonable = true
        contentView.subviews.forEach { subview in
            subview.isSkeletonable = true
        }
    }

    lazy var containerView: GoodsListContainerView = {
        let view = GoodsListContainerView(frame: .zero)
        return view
    }()
}

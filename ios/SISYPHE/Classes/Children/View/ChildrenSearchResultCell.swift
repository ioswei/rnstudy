//
//  ChildrenSearchResultCell.swift
//  SISYPHE
//
//  Created by 张晨曦 on 2022/11/8.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//


import UIKit
import let SiSYPHEBase.QWidthScreen
import Foundation

class ChildrenSearchResultCell: UICollectionViewCell {
    
    var cartClosure: ((ChildrenSearchResultCell) -> Void)?
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func viewLayout() {
        //        self.contentView.cornerRadius = 8
        self.contentView.backgroundColor = .white
        self.goodsContainerView.cartClosure = { [weak self] in
            guard let self = self else { return }
            if QLink.hasJumpLogin() {
                self.cartClosure?(self)
            }
        }
        self.contentView.addSubview(self.goodsContainerView)
        self.goodsContainerView.snp.makeConstraints { (maker) in
            maker.leading.top.equalToSuperview().offset(12)
            maker.right.bottom.equalToSuperview().offset(-12)
            maker.width.equalTo(QWidthScreen-24)
        }
        self.isSkeletonable = true
        self.contentView.subviews.forEach { subview in
            subview.isSkeletonable = true
        }
    }
    
    @objc func cartButtonClicked() {
        self.cartClosure?(self)
    }
    
    func config(model: GoodsResultModel) {
        goodsContainerView.config(model: model)
    }
    
    // MARK: Properties
    
    /// 内容
    lazy var goodsContainerView = GoodsListContainerView().then { (view) in
        view.type = .children
        view.backgroundColor = .clear
    }
    
    class func cellSize() -> CGSize {
        return CGSize(width: QWidthScreen, height: 130)
    }
}


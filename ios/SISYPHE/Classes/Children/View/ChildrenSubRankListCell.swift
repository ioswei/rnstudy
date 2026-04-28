//
//  ChildrenSubRankListCell.swift
//  SISYPHE
//
//  Created by 张晨曦 on 2022/11/3.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class ChildrenSubRankListCell: UICollectionViewCell {
    var cartClosure: ((ChildrenSubRankListCell) -> Void)?
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        viewLayout()
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func viewLayout() {
        contentView.cornerRadius = 8
        contentView.backgroundColor = .white
        goodsContainerView.cartClosure = { [weak self] in
            guard let self = self else { return }
            if QLink.hasJumpLogin() {
                self.cartClosure?(self)
            }
        }
        contentView.addSubview(goodsContainerView)
        goodsContainerView.snp.makeConstraints { make in
            make.left.top.equalToSuperview().offset(12)
            make.right.equalToSuperview().offset(-12)
            make.bottom.equalTo(-12)
        }
        isSkeletonable = true
        contentView.subviews.forEach { subview in
            subview.isSkeletonable = true
        }
    }
    
    func config(model: GoodsResultModel) {
        goodsContainerView.isOperatorAdvertise = isOperatorAdvertise
        goodsContainerView.config(model: model)
    }
    
    // MARK: Properties
    
    var isOperatorAdvertise: Bool = false
    
    var hiddenActivityDisplayLableView: Bool = false {
        didSet {
            goodsContainerView.activityDisplayAndAdvanceLableView.isShowActivity = hiddenActivityDisplayLableView
            goodsContainerView.updateActivityDisplayAndAdvanceLableViewLayout()
        }
    }
    
    lazy var goodsContainerView = GoodsListContainerView().then { view in
        view.backgroundColor = .clear
        view.type = .children
    }
}

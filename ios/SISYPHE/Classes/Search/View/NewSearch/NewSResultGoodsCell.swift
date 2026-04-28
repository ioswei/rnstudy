//
//  NewSResultGoodsCell.swift
//  SISYPHE
//
//  Created by 张传海 on 2024/9/19.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
// 2.6.0 搜索的商品列表cell

import UIKit
import class SiSYPHEBase.BaseCell
import SiSYPHEBase
import SiSYPHEUIKit
import class RxSwift.MainScheduler
import class RxSwift.Observable
import typealias RxSwift.RxTimeInterval

protocol ShoppingCartAnimatedDelegate: AnyObject {
    ///加入购物车的动画
    func addShoppingCartAnimated(goodImgView: UIImageView)
}

class NewSResultGoodsCell: BaseCell {
    
    ///加入购物车的动画
    open weak var addDelegate: ShoppingCartAnimatedDelegate? {
        didSet{
            containerView.delegate = addDelegate
        }
    }
    
    /// 内容
    lazy var containerView = NewGoodsListContainerView().then { view in
        view.type = .search
    }
    
    override func viewLayout() {
        contentView.backgroundColor = .white
        contentView.addSubview(containerView)
        containerView.snp.makeConstraints { maker in
            maker.edges.equalTo(UIEdgeInsets(top: 0, left: SpacingMacro.spacing_s, bottom: SpacingMacro.spacing_m, right: SpacingMacro.spacing_s))
        }
        
    }
        
    /// 更新数据
    /// - Parameter model: 数据
    func config(model: NewSResultModel) {
        self.model = model
        containerView.config(model: model)
    }
    
    class func getCellHeight(model: NewSResultModel) -> CGFloat {
        let container = NewGoodsListContainerView()
        container.config(model: model)
        var cellHeight = SpacingMacro.spacing_m
        cellHeight += max(NewGoodsListContainerView.height(spuType: model.spuType), container.cellHeight)
        return cellHeight
    }
    
    deinit {
        DebugLogTool.sDebugPrint("cell释放：\(NSStringFromClass(Self.self))")
    }

}

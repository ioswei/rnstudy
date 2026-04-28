//
//  SIHomeBaseCell.swift
//  SISYPHE
//
//  Created by blank on 2024/5/8.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//


import class SiSYPHEBase.BaseCell
import UIKit

public class SIHomeBaseCell: UITableViewCell {
    
    var baseModel: CardModel?
    
    var indexPath: IndexPath?
    
    weak var baseDelegate: CardCellDelegate?
    
    func resolveDelgate<D: CardCellDelegate>() -> D? {
        baseDelegate as? D
    }
    
    override public init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        backgroundColor = UIColor.clear
        contentView.backgroundColor = UIColor.clear
        selectionStyle = .none
        mounted()
        viewLayout()
        bind()
    }
    
    required public init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    /// 一些业务
    open func mounted() {
        
    }
    
    ///约束
    open func viewLayout() {
        
    }
    
    /// 事件绑定
    open func bind() {
        
    }
    
    // 保存滚动位置
    open func saveScrollPosition(indexPath: IndexPath) -> (CGPoint, CGPoint) {
        return (CGPoint.zero, CGPoint.zero)
    }
    
    // 恢复滚动位置
    open func restoreScrollPosition(offsets: (CGPoint, CGPoint)) {
        
    }
}

public class CardCell<T: CardModel>: SIHomeBaseCell {
    
    var model: T?
    
    override var baseModel: (any CardModel)? {
        didSet {
            model = baseModel as? T
            if var model = model, model.isReset {
                resetView()
                model.isReset = false
            }
        }
    }
    
    open func resetView() {
        
    }
}

public class DelegateCardCell<T: CardModel>: SIHomeBaseCell {
    
    var model: T?
    
    override var baseModel: (any CardModel)? {
        didSet {
            model = baseModel as? T
        }
    }
    
}

public protocol CardCellDelegate: AnyObject {
    
    
}

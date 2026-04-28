//
//  SIHWNewBookSheetView.swift
//  SISYPHE
//
//  Created by 张传海 on 2024/6/13.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
// 精选新书 筛选

import UIKit
import SiSYPHEUIKit

///精选新书弹窗类型选择
protocol SIHWNewBookSheetSeletedProtocal: AnyObject {
    func bookSheetSeletedSucessed(_ secondCategroy: Category, _ threeCategroy: Category?)
    func bookSheetSeletedResetting()
    func bookSheetDismiss()
}

extension SIHWNewBookSheetSeletedProtocal {
    func bookSheetSeletedResetting() {}
    func bookSheetDismiss() {
        
    }
}

class SIHWNewBookSheetView: UIView {
    
    /// 选择代理
    weak var delegate: SIHWNewBookSheetSeletedProtocal?
    
    /// 内容
    lazy var contentView = SIHWNewBookSheetContentView().then { view in
        view.backgroundColor = .white
    }
    
    //MAKR: - init funs
    override init(frame: CGRect) {
        super.init(frame: frame)
        mounted()
        viewLayout()
        bind()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func mounted() {
        isHidden = true
        clipsToBounds = true
        backgroundColor = .xBlack(0)
    }
    
    func viewLayout() {
        addSubview(contentView)
        contentView.snp.makeConstraints { make in
            make.height.equalTo(SIHWNewBookSheetContentView.conetnetHeight())
            make.left.right.equalToSuperview()
            make.top.equalToSuperview().offset(-SIHWNewBookSheetContentView.conetnetHeight())
        }
    }
    
    func bind() {
        ///选择回调
        contentView.seletedComplete = { [weak self] categs in
            guard let `self` = self else { return }
            if let `delegate` = delegate {
                if let cate = categs {
                    delegate.bookSheetSeletedSucessed(cate.0, cate.1)
                } else {
                    delegate.bookSheetSeletedResetting()
                }
            }
            self.dismiss()
        }
    }
    
    //MARK: - 更新数据显示
    public func updateCategoryForFirstLevel(_ cateid: String) {
        if cateid.isEmpty {
           return
        }
        let secondCate = Category.loadCategory(code: cateid)
        contentView.updateCurrentFirstCategory(secondCate)
    }
    
    /// 刷新选中 二三级分类
    /// - Parameters:
    ///   - category: 二级分类
    ///   - threeCategory: 三级
    public func updateCategoryForSecondThree(_ category: Category, _ threeCategory: Category?) {
        contentView.updateCurrentSecondCategory(category)
        if let three = threeCategory {
            contentView.updateCurrentThreeCategory(three)
        }
    }
    
    //MARK: - 显示
    public func show() {
        isHidden = false
        layoutIfNeeded()
        UIView.animate(withDuration: 0.3) {
            self.contentView.snp.updateConstraints { make in
                make.top.equalToSuperview().offset(0)
            }
            self.backgroundColor = .xBlack(0.5)
            self.layoutIfNeeded()
        }
    }
    
    public func dismiss() {
        layoutIfNeeded()
        UIView.animate(withDuration: 0.3) {
            self.contentView.snp.updateConstraints { make in
                make.top.equalToSuperview().offset(-SIHWNewBookSheetContentView.conetnetHeight())
            }
            self.backgroundColor = .xBlack(0)
            self.layoutIfNeeded()
        } completion: { finish in
            self.removeFromSuperview()
            self.delegate?.bookSheetDismiss()
        }
    }
    
}


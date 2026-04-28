//
//  CardButtonsListSectionFooter.swift
//  SISYPHE
//
//  Created by 张传海 on 2023/2/22.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import class RxSwift.MainScheduler
import typealias RxSwift.RxTimeInterval
import protocol RxSwift.ReactiveCompatible
import typealias SiSYPHEBase.Function
import let SiSYPHEBase.kMargin
import UIKit


class CardButtonsListSectionFooter: UITableViewHeaderFooterView {
    
    /// 点击回调
    var clickBlock:Function?
    
    lazy var showBt = NoHighlightButton().then { button in
        button.qk.setProperty(font: .xRegular(12), title: "更多功能", fontColor: .x7A7A7A)
        button.setTitle("      收起", for: .selected)
        button.setImage(EFIconFontSisypheTool.imageIconFont(.iconArrowDown, 14, .adapterColor("#333333", 0.3)), for: .normal)
        button.setImage(EFIconFontSisypheTool.imageIconFont(.iconArrowUp, 14, .adapterColor("#333333", 0.3)), for: .selected)
        button.si.setEnlargeEdge(top: 8, bottom: 8, left: 20, right: 16)
        button.contentHorizontalAlignment = .right
    }
    
    override init(reuseIdentifier: String?) {
        super.init(reuseIdentifier: reuseIdentifier)
        initViews()
        bind()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func initViews() {
        contentView.addSubview(showBt)
        showBt.snp.makeConstraints { make in
            make.right.equalToSuperview().inset(kMargin)
            make.top.bottom.equalToSuperview()
        }
    }
    
    override func layoutSubviews() {
        super.layoutSubviews()
        showBt.si.imagePosition(at: .right, space: 6)
    }

    func bind() {
        showBt.rx.tap.throttle(RxTimeInterval.seconds(1), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] (_) in
            guard let `self` = self else { return }
            self.showBt.isSelected = !self.showBt.isSelected
            self.clickBlock?()
        }).disposed(by: self.rx.disposeBag)
    }
    
}

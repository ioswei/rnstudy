//
//  SIWSStronglyRecoTopView.swift
//  SISYPHE
//
//  Created by yh on 2025/4/10.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import SiSYPHEUIKit
import class RxSwift.MainScheduler
import class RxSwift.Observable
import typealias RxSwift.RxTimeInterval

protocol SIWSStronglyRecoTopViewDelegate: AnyObject {
    func searchGoodsTypeChange(_ type: String?, _ sort: String?)
}

class SIWSStronglyRecoTopView: UIView {
    
    public weak var delegate: SIWSStronglyRecoTopViewDelegate?
    
    ///筛选类型
    public var searchType: String = ""
    
    ///价格排序方向
    var sorted = "ASC"
    
    /// 默认
    lazy var newButton: NoHighlightButton = {
        let button = NoHighlightButton()
        button.setTitle("最新", for: .normal)
        button.setTitleColor(.color_text_icon_white_3, for: .normal)
        button.setTitleColor(.color_text_icon_white_1, for: .selected)
        button.titleLabel?.font = .font_label_02_400()
        button.isSelected = true
        return button
    }()
    
    /// 销量
    lazy var salesButton: NoHighlightButton = {
        let button = NoHighlightButton()
        button.setTitle("销量", for: .normal)
        button.setTitleColor(.color_text_icon_white_3, for: .normal)
        button.setTitleColor(.color_text_icon_white_1, for: .selected)
        button.titleLabel?.font = .font_label_02_400()
        return button
    }()
    
    /// 价格
    lazy var priceButton: SIWSPriceSortButton = {
        let button = SIWSPriceSortButton()
        button.title = "价格"
        button.titleNormalColor = .color_text_icon_white_3
        button.titleSelectColor = .color_text_icon_white_1
        button.imageNormalColor = .color_text_icon_white_3
        button.imageSelectColor = .color_text_icon_white_1
        return button
    }()

    
    override init(frame: CGRect) {
        super.init(frame: frame)
        backgroundColor = .clear
        viewLayout()
        bind()
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    

    override func layoutSubviews() {
        super.layoutSubviews()
//        priceButton.si.imagePosition(at: .right, space: SpacingMacro.spacing_xxxs)
    }
    
    func viewLayout() {
        addSubviews([newButton, salesButton, priceButton])
        newButton.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(SpacingMacro.spacing_m)
            make.centerY.equalToSuperview()
        }
        
        salesButton.snp.makeConstraints { make in
            make.left.equalTo(newButton.snp.right).offset(SpacingMacro.spacing_xl)
            make.centerY.equalToSuperview()
        }
        
        priceButton.snp.makeConstraints { make in
            make.left.equalTo(salesButton.snp.right).offset(SpacingMacro.spacing_xl)
            make.centerY.equalToSuperview()
        }
        
    }
    
    func bind() {
        
        ///默认
        newButton.rx.tap().throttle(RxTimeInterval.milliseconds(500), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] _ in
            guard let `self` = self, self.newButton.isSelected == false else { return }
            self.salesButton.isSelected = false
            self.togglePriceChooseStaute(false)
            self.newButton.isSelected = true
            self.delegate?.searchGoodsTypeChange("LATEST", "DESC")
            self.restPriceSelectedPic()
        }).disposed(by: rx.disposeBag)
        
        ///销量
        salesButton.rx.tap().throttle(RxTimeInterval.milliseconds(500), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] _ in
            guard let `self` = self, self.salesButton.isSelected == false else { return }
            self.newButton.isSelected = false
            self.togglePriceChooseStaute(false)
            self.salesButton.isSelected = true
            self.delegate?.searchGoodsTypeChange("TOTAL_SOLD_VOLUME", "DESC")
            self.restPriceSelectedPic()
        }).disposed(by: rx.disposeBag)
        
        ///价格
        priceButton.rx.tap().throttle(RxTimeInterval.milliseconds(500), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] _ in
            guard let `self` = self else { return }
            self.newButton.isSelected = false
            self.salesButton.isSelected = false
            self.togglePriceChooseStaute(true)
            self.delegate?.searchGoodsTypeChange("PRICE", self.sorted)
        }).disposed(by: rx.disposeBag)
        
    }
    
    ///价格按钮选中
    func togglePriceChooseStaute(_ selected: Bool) {
        if priceButton.state == .normal {
            priceButton.state = .up
            sorted = "ASC"
        } else if priceButton.state == .up {
            priceButton.state = .down
            sorted = "DESC"
        } else {
            priceButton.state = .up
            sorted = "ASC"
        }
//        if priceButton.isSelected && selected {
//            priceButton.setImage(sorted == "ASC" ? R.image.icon_sort_desc() : R.image.icon_sort_asc(), for: .selected)
//            sorted = sorted == "ASC" ? "DESC" : "ASC"
//        }
//        priceButton.isSelected = selected
    }
    
    ///重置价格排序图标
    func restPriceSelectedPic() {
        sorted = "ASC"
        priceButton.state = .normal
    }
  
}

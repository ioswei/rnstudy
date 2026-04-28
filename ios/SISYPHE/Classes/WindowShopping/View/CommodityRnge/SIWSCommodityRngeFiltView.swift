//
//  SIWSCommodityRngeFiltView.swift
//  SISYPHE
//
//  Created by yh on 2025/4/18.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import SiSYPHEUIKit
import class RxSwift.MainScheduler
import class RxSwift.Observable
import typealias RxSwift.RxTimeInterval

protocol SIWSCommodityRngeFiltViewDelegate: AnyObject {
    func searchGoodsTypeChange(_ type: String?, _ sort: String?)
}

class SIWSCommodityRngeFiltView: UIView {
    
    public weak var delegate: SIWSCommodityRngeFiltViewDelegate?
    
    ///筛选类型
    public var searchType: String = ""
    
    ///价格排序方向
    var sorted = "ASC"
    
    /// 默认
    lazy var defaultButton: NoHighlightButton = {
        let button = NoHighlightButton()
        button.setTitle("默认", for: .normal)
        button.setTitleColor(.color_text_icon_black_3, for: .normal)
        button.setTitleColor(.color_text_icon_brand_primary, for: .selected)
        button.titleLabel?.font = .font_label_02_400()
        button.isSelected = true
        return button
    }()
    
    /// 销量
    lazy var salesButton: NoHighlightButton = {
        let button = NoHighlightButton()
        button.setTitle("销量", for: .normal)
        button.setTitleColor(.color_text_icon_black_3, for: .normal)
        button.setTitleColor(.color_text_icon_brand_primary, for: .selected)
        button.titleLabel?.font = .font_label_02_400()
        return button
    }()
    
    /// 价格
    lazy var priceButton: NoHighlightButton = {
        let button = NoHighlightButton()
        button.setTitle("价格", for: .normal)
        button.setTitleColor(.color_text_icon_black_3, for: .normal)
        button.setTitleColor(.color_text_icon_brand_primary, for: .selected)
        button.titleLabel?.font = .font_label_02_400()
        button.setImage(R.image.icon_sort_default(), for: .normal)
        button.setImage(R.image.icon_sort_asc(), for: .selected)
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
        priceButton.si.imagePosition(at: .right, space: SpacingMacro.spacing_xxxs)
        si.roundCorners([.topLeft, .topRight], radius: SpacingMacro.radius_l)
    }
    
    func viewLayout() {
        backgroundColor = .white
        addSubviews([defaultButton, salesButton, priceButton])
        defaultButton.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(SpacingMacro.spacing_m)
            make.centerY.equalToSuperview()
        }
        
        salesButton.snp.makeConstraints { make in
            make.left.equalTo(defaultButton.snp.right).offset(SpacingMacro.spacing_xl)
            make.centerY.equalToSuperview()
        }
        
        priceButton.snp.makeConstraints { make in
            make.left.equalTo(salesButton.snp.right).offset(SpacingMacro.spacing_xl)
            make.centerY.equalToSuperview()
        }
        
    }
    
    func bind() {
        
        ///默认
        defaultButton.rx.tap().throttle(RxTimeInterval.milliseconds(500), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] _ in
            guard let `self` = self, self.defaultButton.isSelected == false else { return }
            self.salesButton.isSelected = false
            self.togglePriceChooseStaute(false)
            self.defaultButton.isSelected = true
            self.delegate?.searchGoodsTypeChange("LATEST", "DESC")
            self.restPriceSelectedPic()
        }).disposed(by: rx.disposeBag)
        
        ///销量
        salesButton.rx.tap().throttle(RxTimeInterval.milliseconds(500), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] _ in
            guard let `self` = self, self.salesButton.isSelected == false else { return }
            self.defaultButton.isSelected = false
            self.togglePriceChooseStaute(false)
            self.salesButton.isSelected = true
            self.delegate?.searchGoodsTypeChange("TOTAL_SOLD_VOLUME", "DESC")
            self.restPriceSelectedPic()
        }).disposed(by: rx.disposeBag)
        
        ///价格
        priceButton.rx.tap().throttle(RxTimeInterval.milliseconds(500), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] _ in
            guard let `self` = self else { return }
            self.defaultButton.isSelected = false
            self.salesButton.isSelected = false
            self.togglePriceChooseStaute(true)
            self.delegate?.searchGoodsTypeChange("PRICE", self.sorted)
        }).disposed(by: rx.disposeBag)
        
    }
    
    ///价格按钮选中
    func togglePriceChooseStaute(_ selected: Bool) {
        if priceButton.isSelected && selected {
            priceButton.setImage(sorted == "ASC" ? R.image.icon_sort_desc() : R.image.icon_sort_asc(), for: .selected)
            sorted = sorted == "ASC" ? "DESC" : "ASC"
        }
        priceButton.isSelected = selected
    }
    
    ///重置价格排序图标
    func restPriceSelectedPic() {
        sorted = "ASC"
        priceButton.setImage(R.image.icon_sort_asc(), for: .selected)
    }
  
}

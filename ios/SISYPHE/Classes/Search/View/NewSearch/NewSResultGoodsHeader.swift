//
//  NewSResultGoodsHeader.swift
//  SISYPHE
//
//  Created by 张传海 on 2024/9/19.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import SiSYPHEUIKit
import class RxSwift.MainScheduler
import class RxSwift.Observable
import typealias RxSwift.RxTimeInterval

protocol NewSResultGoodsHeaderDelegate: AnyObject {
    func searchGoodsTypeChange(_ type: String?, _ sort: String?)
}

class NewSResultGoodsHeader: UITableViewHeaderFooterView {
    
    public weak var weakDelegate: NewSResultScreenSheetDelegate?
    public weak var delegate: NewSResultGoodsHeaderDelegate?
    
    ///仅看有货
    public var onlyHasStock: Bool = true {
        didSet{
            toggleButtonSelected(onlyButton, onlyHasStock)
        }
    }
    
    ///筛选类型
    public var searchType: String = ""
    
    ///价格排序方向
    var sorted = "ASC"
    
    ///默认
    lazy var defaultButton: NoHighlightButton = {
        let button = NoHighlightButton()
        button.setTitle("默认", for: .normal)
        button.setTitleColor(.color_text_icon_black_3, for: .normal)
        button.setTitleColor(.color_text_icon_brand_primary, for: .selected)
        button.titleLabel?.font = .font_label_02_400()
        button.isSelected = true
        return button
    }()
    
    ///默认
    lazy var salesButton: NoHighlightButton = {
        let button = NoHighlightButton()
        button.setTitle("销量", for: .normal)
        button.setTitleColor(.color_text_icon_black_3, for: .normal)
        button.setTitleColor(.color_text_icon_brand_primary, for: .selected)
        button.titleLabel?.font = .font_label_02_400()
        return button
    }()
    
    ///价格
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
    
    ///仅看有货
    lazy var onlyButton: NoHighlightButton = {
        let button = NoHighlightButton()
        button.setTitle("仅看有货", for: .normal)
        button.setTitleColor(.color_text_icon_black_3, for: .normal)
        button.setTitleColor(.color_text_icon_brand_primary, for: .selected)
        button.titleLabel?.font = .font_label_03_400()
        button.backgroundColor = .color_background_brand_primary_1
        button.cornerRadius = SpacingMacro.radius_s
        return button
    }()
    
    ///筛选
    lazy var screenButton: NoHighlightButton = {
        let image = SIKitIcon(.fitter).kf.resize(to: .init(width: 16.sfit, height: 16.sfit), for: .aspectFit)
        let button = NoHighlightButton()
        button.setTitle("筛选", for: .normal)
        button.setTitleColor(.color_text_icon_black_3, for: .normal)
        button.setTitleColor(.color_text_icon_brand_primary, for: .selected)
        button.titleLabel?.font = .font_label_02_400()
        button.setImage(image, for: .normal)
        button.setImage(image.si.imageWithTintColor(color: .color_text_icon_brand_primary), for: .selected)
        button.isSelected = true
        return button
    }()
    
    override init(reuseIdentifier: String?) {
        super.init(reuseIdentifier: reuseIdentifier)
        contentView.backgroundColor = .white
        viewLayout()
        bind()
        toggleButtonSelected(onlyButton, true)
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    override func layoutSubviews() {
        super.layoutSubviews()
        priceButton.si.imagePosition(at: .right, space: SpacingMacro.spacing_xxxs)
        contentView.si.roundCorners([.topLeft, .topRight], radius: SpacingMacro.radius_l)
    }
    
    func viewLayout() {
        contentView.addSubviews([defaultButton, salesButton, priceButton, onlyButton, screenButton])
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
        
        screenButton.snp.makeConstraints { make in
            make.right.equalToSuperview().inset(SpacingMacro.spacing_m)
            make.centerY.equalToSuperview()
        }
        
        onlyButton.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 64.sfit, height: 24.sfit))
            make.centerY.equalToSuperview()
            make.right.equalTo(screenButton.snp.left).offset(-SpacingMacro.spacing_m)
        }
        
    }
    
    func bind() {
        
        ///默认
        defaultButton.rx.tap().throttle(RxTimeInterval.milliseconds(500), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] _ in
            guard let `self` = self, self.defaultButton.isSelected == false else { return }
            self.salesButton.isSelected = false
            self.togglePriceChooseStaute(false)
            self.defaultButton.isSelected = true
            self.delegate?.searchGoodsTypeChange(nil, nil)
            self.restPriceSelectedPic()
        }).disposed(by: rx.disposeBag)
        
        ///销量
        salesButton.rx.tap().throttle(RxTimeInterval.milliseconds(500), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] _ in
            guard let `self` = self, self.salesButton.isSelected == false else { return }
            self.defaultButton.isSelected = false
            self.togglePriceChooseStaute(false)
            self.salesButton.isSelected = true
            self.delegate?.searchGoodsTypeChange("SOLD_VOLUME", "DESC")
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
        
        ///筛选
        screenButton.rx.tap().throttle(RxTimeInterval.milliseconds(500), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] _ in
            guard let `self` = self else { return }
            let actionView = NewSResultScreenSheet()
            if let weakView = self.weakDelegate {
                actionView.delegate = weakView
            }
            actionView.setupScreenSelected(searchType, onlyHasStock)
            actionView.show()
        }).disposed(by: rx.disposeBag)
        
        ///仅看有货
        onlyButton.rx.tap().throttle(RxTimeInterval.milliseconds(500), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] _ in
            guard let `self` = self else { return }
            self.toggleButtonSelected(self.onlyButton)
            self.onlyHasStock = self.onlyButton.isSelected
            self.weakDelegate?.searchScreenSheet(searchType: self.searchType, only: self.onlyButton.isSelected)
            self.checkScreenButtonStatue()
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
    
    func toggleButtonSelected(_ button: UIButton, _ selected: Bool? = nil) {
        if let toggle = selected {
            button.isSelected = toggle
        } else {
            button.isSelected.toggle()
        }
        button.titleLabel?.font = button.isSelected ? .font_label_03_500() : .font_label_03_400()
        button.backgroundColor = button.isSelected ? .color_background_brand_primary_1 : .color_background_gray_2
    }
    
    ///检测筛选按钮选中状态
    func checkScreenButtonStatue() {
        screenButton.isSelected = onlyButton.isSelected || !searchType.isEmpty
    }
    
}

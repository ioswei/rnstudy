//
//  NewSResultScreenSheet.swift
//  SISYPHE
//
//  Created by 张传海 on 2024/9/20.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import SiSYPHEUIKit
import let SiSYPHEBase.QHeightBottom
import class RxSwift.MainScheduler
import typealias RxSwift.RxTimeInterval
import class RxSwift.DisposeBag

protocol NewSResultScreenSheetDelegate: AnyObject {
    func searchScreenSheet(searchType: String, only: Bool)
}

class NewSResultScreenSheet: SIActionSheetView {
    
    public weak var delegate: NewSResultScreenSheetDelegate?
    
    lazy var resetButton: SIOutlineButton = {
        let resetButton = SIOutlineButton(type: .color, size: .L, block: true)
        resetButton.setTitle("重置", .normal, .center)
        resetButton.addTarget(self, action: #selector(resertScreenButtonPressed), for: .touchUpInside)
        return resetButton
    }()
    
    lazy var sureButton: SIBoxButton = {
        let sureButton = SIBoxButton(type: .solid, size: .L, block: true)
        sureButton.setTitle("确定", .normal, .center)
        sureButton.addTarget(self, action: #selector(sureScreenButtonPressed), for: .touchUpInside)
        return sureButton
    }()
    
    lazy var categaryTitle: UILabel = {
        let titleLabel = UILabel(text: "类型")
        titleLabel.textColor = .color_text_icon_black_1
        titleLabel.font = .font_label_03_400()
        return titleLabel
    }()
    
    lazy var bookButton: NoHighlightButton = {
        let button = NoHighlightButton(type: .custom)
        button.setTitle("图书", for: .normal)
        button.setTitleColor(.color_text_icon_black_3, for: .normal)
        button.setTitleColor(.color_text_icon_brand_primary, for: .selected)
        button.titleLabel?.font = .font_label_02_400()
        button.backgroundColor = .color_background_gray_2
        button.cornerRadius = SpacingMacro.radius_s
        return button
    }()
    
    lazy var goodsButton: NoHighlightButton = {
        let button = NoHighlightButton(type: .custom)
        button.setTitle("文创", for: .normal)
        button.setTitleColor(.color_text_icon_black_3, for: .normal)
        button.setTitleColor(.color_text_icon_brand_primary, for: .selected)
        button.titleLabel?.font = .font_label_02_400()
        button.backgroundColor = .color_background_gray_2
        button.cornerRadius = SpacingMacro.radius_s
        return button
    }()
    
    lazy var otherTitle: UILabel = {
        let titleLabel = UILabel(text: "其他")
        titleLabel.textColor = .color_text_icon_black_1
        titleLabel.font = .font_label_03_400()
        return titleLabel
    }()
    
    lazy var onlyButton: NoHighlightButton = {
        let button = NoHighlightButton(type: .custom)
        button.setTitle("仅看有货", for: .normal)
        button.setTitleColor(.color_text_icon_black_3, for: .normal)
        button.setTitleColor(.color_text_icon_brand_primary, for: .selected)
        button.titleLabel?.font = .font_label_02_400()
        button.backgroundColor = .color_background_gray_2
        button.cornerRadius = SpacingMacro.radius_s
        return button
    }()
    
    override func viewLayout() {
        contentHeight = 251.sfit + QHeightBottom
        let navigationBar = SITopNavigationView()
        navigationBar.title = "筛选"
        
        let closeButton = UIButton(type: .custom)
        closeButton.setImage(SIKitIcon(.close_regular), for: .normal)
        navigationBar.addRightButton(barButton: closeButton) { [weak self] in
            guard let `self` = self else { return }
            self.dismissCompletion()
        }
        contentView.addSubview(navigationBar)
        navigationBar.snp.makeConstraints { make in
            make.top.left.right.equalToSuperview()
            make.height.equalTo(SINavigationBar.height)
        }
        
        contentView.addSubviews([categaryTitle, bookButton, goodsButton, otherTitle, onlyButton])
        categaryTitle.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(SpacingMacro.spacing_m)
            make.top.equalTo(navigationBar.snp.bottom)
            make.height.equalTo(18.sfit)
        }
        
        bookButton.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(SpacingMacro.spacing_m)
            make.size.equalTo(CGSize(width: 52.sfit, height: 28.sfit))
            make.top.equalTo(categaryTitle.snp.bottom).offset(SpacingMacro.spacing_xs)
        }
        
        goodsButton.snp.makeConstraints { make in
            make.left.equalTo(bookButton.snp.right).offset(SpacingMacro.spacing_s)
            make.size.equalTo(CGSize(width: 52.sfit, height: 28.sfit))
            make.top.equalTo(categaryTitle.snp.bottom).offset(SpacingMacro.spacing_xs)
        }
        
        otherTitle.snp.makeConstraints { make in
            make.top.equalTo(bookButton.snp.bottom).offset(SpacingMacro.spacing_xl)
            make.left.equalToSuperview().offset(SpacingMacro.spacing_m)
            make.height.equalTo(18.sfit)
        }
        
        onlyButton.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 80.sfit, height: 28.sfit))
            make.left.equalToSuperview().offset(SpacingMacro.spacing_m)
            make.top.equalTo(otherTitle.snp.bottom).offset(SpacingMacro.spacing_xs)
        }
        
        contentView.addSubview(resetButton)
        resetButton.snp.makeConstraints { make in
            make.height.equalTo(40.sfit)
            make.left.equalToSuperview().offset(SpacingMacro.spacing_m)
            make.bottom.equalToSuperview().offset(-QHeightBottom - SpacingMacro.spacing_s)
        }
        
        contentView.addSubview(sureButton)
        sureButton.snp.makeConstraints { make in
            make.height.width.equalTo(resetButton)
            make.centerY.equalTo(resetButton)
            make.left.equalTo(resetButton.snp.right).offset(SpacingMacro.spacing_s)
            make.right.equalToSuperview().offset(-SpacingMacro.spacing_m)
        }
        
    }
    
    override func bind() {
        ///图书
        bookButton.rx.tap().throttle(RxTimeInterval.milliseconds(500), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] _ in
            guard let `self` = self else { return }
            self.toggleButtonSelected(self.bookButton)
        }).disposed(by: rx.disposeBag)
        
        ///文创
        goodsButton.rx.tap().throttle(RxTimeInterval.milliseconds(500), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] _ in
            guard let `self` = self else { return }
            self.toggleButtonSelected(self.goodsButton)
        }).disposed(by: rx.disposeBag)
        
        ///仅看有货
        onlyButton.rx.tap().throttle(RxTimeInterval.milliseconds(500), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] _ in
            guard let `self` = self else { return }
            self.toggleButtonSelected(self.onlyButton)
        }).disposed(by: rx.disposeBag)
        
    }
    
    ///重置
    @objc func resertScreenButtonPressed() {
        toggleButtonSelected(bookButton, false)
        toggleButtonSelected(goodsButton, false)
        toggleButtonSelected(onlyButton, true)
    }
    
    ///确认
    @objc func sureScreenButtonPressed() {
        var searchType = ""
        if bookButton.isSelected && !goodsButton.isSelected {
            searchType = "2"
        } else if self.goodsButton.isSelected && !self.bookButton.isSelected {
            searchType = "5"
        } else if self.bookButton.isSelected && self.goodsButton.isSelected {
            searchType = "6"
        }
        self.delegate?.searchScreenSheet(searchType: searchType, only: self.onlyButton.isSelected)
        dismissCompletion()
    }
    
    func toggleButtonSelected(_ button: UIButton, _ selected: Bool? = nil) {
        if let toggle = selected {
            button.isSelected = toggle
        } else {
            button.isSelected.toggle()
        }
        button.titleLabel?.font = button.isSelected ? .font_label_02_500() : .font_label_02_400()
        button.backgroundColor = button.isSelected ? .color_background_brand_primary_1 : .color_background_gray_2
    }
    
    /// 给赋值
    /// - Parameters:
    ///   - searchType: 类型
    ///   - only: 仅看有货
    public func setupScreenSelected(_ searchType: String, _ only: Bool) {
        if searchType.isEmpty {
            ///两个都不选
            toggleButtonSelected(bookButton, false)
            toggleButtonSelected(goodsButton, false)
        } else if searchType == "2" {
            toggleButtonSelected(bookButton, true)
            toggleButtonSelected(goodsButton, false)
        } else if searchType == "5" {
            toggleButtonSelected(bookButton, false)
            toggleButtonSelected(goodsButton, true)
        } else if searchType == "6" {
            toggleButtonSelected(bookButton, true)
            toggleButtonSelected(goodsButton, true)
        }
        toggleButtonSelected(self.onlyButton, only)
    }
    
    override func dismissCompletion() {
        self.removeFromSuperview()
    }

}

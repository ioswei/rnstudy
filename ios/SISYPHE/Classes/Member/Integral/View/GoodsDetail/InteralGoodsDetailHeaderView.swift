//
//  InteralGoodsDetailHeaderView.swift
//  SISYPHE
//
//  Created by Link on 2021/10/21.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import protocol SiSYPHEUIKit.FSPagerViewDataSource
import class SiSYPHEUIKit.FSPagerViewCell
import protocol SiSYPHEUIKit.FSPagerViewDelegate
import let SiSYPHEBase.QWidthScreen
import UIKit
import SnapKit
import SwifterSwift
import Then
import class SiSYPHEUIKit.FSPagerView
import CoreMedia
import SiSYPHEUIKit

class InteralGoodsDetailHeaderView: UIView {

    var goodsModel: IntegralGoodsModel? {
        didSet {
            guard let model = self.goodsModel else { return }
            if let urlStringArray = model.productImgList, !urlStringArray.isEmpty {
                self.pageNumberLabel.text = "1/\(urlStringArray.count)"
                self.pageNumberLabel.isHidden = false
            } else {
                self.pageNumberLabel.isHidden = true
            }
            ///积分显示
            if let integral = model.stateInfoDTO?.needValue {
                let integralStr = integral.contains(".") ? String(format: "%.2f", integral.double() ?? 0) : integral
                countLabel.text = "\(integralStr)积分"
            }
            self.titleLabel.text = model.productName
            self.bannerView.reloadData()
        }
    }
    
    lazy var pageNumberLabel = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(12), title: "1/2", fontColor: .white)
        label.backgroundColor = .xBlack(0.3)
        label.cornerRadius = 12
        label.textAlignment = .center
    }

    lazy var bannerView = FSPagerView().then { pagerView in
        pagerView.isSkeletonable = true
        pagerView.removesInfiniteLoopForSingleItem = true
        pagerView.isInfinite = true
        pagerView.itemSize = CGSize(width: QWidthScreen, height: QWidthScreen)
        pagerView.register(FSPagerViewCell.self, forCellWithReuseIdentifier: FSPagerViewCell.description())
        pagerView.dataSource = self
        pagerView.delegate = self
    }
    
    ///积分数量
    lazy var countLabel = SILabel().then { label in
        label.text = ""
        label.textColor = .color_text_icon_brand_secondary
        label.font = .font_title_01_500()
    }
    
    lazy var titleLabel = UILabel().then { label in
        label.font = .font_title_03_500()
        label.textColor = .black
        label.text = "图书通用抵扣券20元"
        label.numberOfLines = 0
    }
    
    lazy var titleContentView = UIView().then { view in
        let separator = UIView()
        separator.backgroundColor = .xFAFAFA
        view.addSubviews([countLabel, titleLabel, separator])
        
        countLabel.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(SpacingMacro.spacing_m)
            make.top.equalToSuperview().offset(SpacingMacro.spacing_xs)
            make.height.equalTo(UIFont.font_title_01_500().slineHeight)
        }
        
        titleLabel.snp.makeConstraints { make in
            make.leading.equalToSuperview().offset(SpacingMacro.spacing_m)
            make.trailing.equalToSuperview().offset(-SpacingMacro.spacing_m).priority(.high)
            make.top.equalTo(countLabel.snp.bottom).offset(SpacingMacro.spacing_xxs)
        }
        
        separator.snp.makeConstraints { make in
            make.top.equalTo(titleLabel.snp.bottom).offset(SpacingMacro.spacing_xs)
            make.leading.trailing.bottom.equalToSuperview()
            make.height.equalTo(SpacingMacro.spacing_xs)
        }
    }
    
    lazy var introduceView = UIView().then { view in
        view.backgroundColor = .white
       
        let label = UILabel()
        label.font = .xMedium(16)
        label.textColor = UIColor(hex: 0x010101)
        label.text = "礼品介绍"
        view.addSubviews([label])
        label.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(SpacingMacro.spacing_m)
            make.top.equalToSuperview().offset(SpacingMacro.spacing_s)
            make.height.equalTo(UIFont.font_title_03_500().slineHeight)
        }
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.addSubviews([
            self.bannerView, self.titleContentView,
            self.pageNumberLabel, self.introduceView
        ])
        
        bannerView.snp.makeConstraints { make in
            make.leading.top.trailing.equalToSuperview()
            make.height.equalTo(bannerView.snp.width)
        }
        
        titleContentView.snp.makeConstraints { make in
            make.leading.trailing.equalToSuperview()
            make.top.equalTo(bannerView.snp.bottom)
            make.height.equalTo(90.sfit)
        }
        
        introduceView.snp.makeConstraints { make in
            make.leading.trailing.equalToSuperview()
            make.top.equalTo(titleContentView.snp.bottom)
            make.height.equalTo(46.sfit)
            make.bottom.equalToSuperview()
        }
        
        pageNumberLabel.snp.makeConstraints { make in
            make.trailing.equalToSuperview().offset(-16)
            make.bottom.equalTo(bannerView).offset(-16)
            make.size.equalTo(CGSize(width: 48, height: 24))
        }
        
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}

extension InteralGoodsDetailHeaderView: FSPagerViewDataSource, FSPagerViewDelegate {
    func numberOfItems(in pagerView: FSPagerView) -> Int {
        if let urlStrings = self.goodsModel?.productImgList {
            return max(1, urlStrings.count)
        }
        return 1
    }
    
    func pagerView(_ pagerView: FSPagerView, cellForItemAt index: Int) -> FSPagerViewCell {
        let cell = pagerView.dequeueReusableCell(withReuseIdentifier: FSPagerViewCell.description(), at: index)
        cell.imageView?.contentMode = .scaleAspectFill
        cell.imageView?.si.loadImagePath(path: self.goodsModel?.productImgList?[index], placeholder: R.image.pld_life_banner(), true)
        return cell
    }
    
    func pagerViewDidScroll(_ pagerView: FSPagerView) {
        if let count = self.goodsModel?.productImgList?.count {
            self.pageNumberLabel.text = "\(pagerView.currentIndex + 1)/\(count)"
        }
    }
}

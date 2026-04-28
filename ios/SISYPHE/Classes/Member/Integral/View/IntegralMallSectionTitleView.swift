//
//  IntegralMallSectionTitleView.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/9/29.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import typealias SiSYPHEBase.FunctionParam
import typealias SiSYPHEBase.Function
import let SiSYPHEBase.QWidthScreen
import UIKit
import SnapKit
import SwifterSwift
import Then
import JXSegmentedView
import SiSYPHEUIKit

class IntegralMallSectionTitleView: UICollectionReusableView {
    
    static let sizeOne = CGSize(width: QWidthScreen, height: 56.sfit)
    static let sizeTwo = CGSize(width: QWidthScreen, height: 72.sfit + 70.sfit)// 30 + 40
    
    var sortBlock: FunctionParam?
    var hasRepertoryBlock: ((Bool) -> Void)?
    var selectCategoryId: String = ""
    var selectCategoryIdBlock: ((String) -> Void)?
    var categorys: [IntegralGoodsCategory] = [IntegralGoodsCategory]() {
        didSet {
            var tempcategoryTitles = ["全部"]
            tempcategoryTitles.append(contentsOf: self.categorys.map({$0.categoryName}))
            self.categoryTitles = tempcategoryTitles
            self.resultTitles.titles = self.categoryTitles
            if let index = self.categorys.firstIndex(where: {$0.categoryCode == self.selectCategoryId}) {
                self.segmentedView.defaultSelectedIndex = index + 1
            } else {
                self.segmentedView.defaultSelectedIndex = 0
            }
            self.segmentedView.reloadData()
        }
    }
    
    var isBanner: Bool = false {
        didSet {
            self.subTitleLabel.isHidden = isBanner
            self.cartButton.isHidden = isBanner
            self.cartTitleLabel.isHidden = isBanner
        }
    }
    private var categoryTitles: [String] = ["全部"]
    
    let titleLabel = UILabel().then { label in
        label.font = .font_title_03_500()
        label.textColor = .color_text_icon_black_1
        label.isSkeletonable = true
        label.text = "　　　　"
        label.lastLineFillPercent = 100
        label.skeletonPaddingInsets = UIEdgeInsets(top: 0, left: -11, bottom: 0, right: 0)
    }

    let subTitleLabel = UILabel().then { label in
        label.font = .font_title_05_400()
        label.textColor = .color_text_icon_black_4
        label.text = "兑换商品数量有限，兑完即止"
        label.isSkeletonable = true
        label.isHiddenWhenSkeletonIsActive = true
    }
    
    ///兑换袋
    lazy var cartButton = NoHighlightButton().then { button in
        button.setTitleColor(.color_text_icon_black_3, for: .normal)
        button.titleLabel?.font = .font_label_03_400()
        button.setImage(SIKitIcon(.mall_bag), for: .normal)
        button.si.setEnlargeEdge(top: 8, bottom: 20, left: 8, right: 8)
        button.addTarget(self, action: #selector(openCreditsExhangeCart), for: .touchUpInside)
        button.addSubview(countView)
        countView.snp.makeConstraints { make in
            make.top.equalToSuperview().offset(-8.sfit)
            make.right.equalToSuperview().offset(8.sfit)
        }
    }
    
    lazy var cartTitleLabel = UILabel().then { label in
        label.font = .font_label_05_400()
        label.textColor = .color_text_icon_black_3
        label.text = "兑换袋"
        label.textAlignment = .center
    }
    
    lazy var countView = SIBadgeView(type: .num).then { view in
        view.isHidden = true
    }
    
    private let topView: UIView = {
        let view = UIView()
        return view
    }()
    
    let bottomView: UIView = {
        let view = UIView()
        return view
    }()
    
    let haveRepertory: UIButton = {
        let button = UIButton()
        button.qk.setProperty(font: .xRegular(11.fit), title: "仅看有货", fontColor: .adapterColor("#989898"))
        button.backgroundColor = .adapterColor("#FFFFFF")
        button.cornerRadius = 10.fit
        button.borderWidth = 0
        button.borderColor = .x046626
        button.setTitleColor(.x046626, for: .selected)
        button.isHidden = true
        return button
    }()
    
    let sortLabel: UILabel = {
        let label = UILabel()
        label.text = "默认排序"
        label.textColor = .color_text_icon_black_3
        label.font = .font_label_02_400()
        return label
    }()
    
    let icon: UIImageView = {
        let icon = UIImageView()
        icon.image = SIKitIcon(.down).si.imageWithTintColor(color: .color_text_icon_black_5)
        return icon
    }()
    
    // 排序按钮
    lazy var sortBtn: UIButton = {
        let btn = UIButton()
        btn.addTarget(self, action: #selector(sortEvents(_:)), for: .touchUpInside)
        return btn
    }()
    
    lazy var segmentedView: JXSegmentedView = {
        let view = JXSegmentedView()
        view.backgroundColor = .clear
        view.isHidden = true
        view.dataSource = self.resultTitles
        view.delegate = self
        view.contentEdgeInsetLeft = 0
        view.contentEdgeInsetRight = 0
        
        let indicator = JXSegmentedIndicatorLineView()
        indicator.verticalOffset = 12.fit
        indicator.indicatorHeight = 2.fit
        indicator.si.viewRadius(1.fit)
        indicator.indicatorColor = UIColor(hex: 0x048726)!
        view.indicators = [indicator]
        
        let lineView = UIView()
        lineView.backgroundColor = UIColor(hex: 0xE7E7E7)
        view.insertSubview(lineView, at: 0)
        lineView.snp.makeConstraints { make in
            make.right.equalTo(16.fit)
            make.left.equalTo(-16.fit)
            make.height.equalTo(0.5.fit)
            make.bottom.equalTo(-13.fit)
        }
        return view
    }()

    lazy var resultTitles: IntegralTypeTitleDataSource = {
        let titles = IntegralTypeTitleDataSource()
        titles.titles = self.categoryTitles
        titles.isItemSpacingAverageEnabled = false
        titles.isTitleZoomEnabled = false
        titles.titleNormalColor = .x7A7A7A
        titles.titleSelectedColor = .black
        titles.titleSelectedFont = .xMedium(14.fit)
        titles.titleNormalFont = .xRegular(14.fit)
        titles.itemWidthIncrement = 0
        titles.itemSpacing = 24.fit
        return titles
    }()

    
    @objc func sortEvents(_ btn: UIButton) {
        btn.isSelected = !btn.isSelected
        sortBlock?(btn)
    }
    
    @objc func choseRepertoryClick(sender: UIButton) {
        sender.isSelected = !sender.isSelected
        selButton(isSelected: sender.isSelected)
        hasRepertoryBlock?(sender.isSelected)
    }
    
    func selButton(isSelected: Bool) {
        if haveRepertory.isSelected != isSelected {
            haveRepertory.isSelected = isSelected
        }
        if isSelected {
            haveRepertory.backgroundColor = .adapterColor("#ECF4F0")
            haveRepertory.borderWidth = 1
        } else {
            haveRepertory.backgroundColor = .adapterColor("#FFFFFF")
            haveRepertory.borderWidth = 0
        }
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.isSkeletonable = true
        self.isUserInteractionEnabled = true
        
        self.addSubviews([topView,bottomView, segmentedView])
        topView.addSubviews([titleLabel, subTitleLabel, cartButton, cartTitleLabel])
        bottomView.addSubviews([haveRepertory, sortBtn])
        sortBtn.addSubviews([icon, sortLabel])
        
        haveRepertory.addTarget(self, action: #selector(choseRepertoryClick), for: .touchUpInside)
        
        topView.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.top.equalToSuperview().offset(SpacingMacro.spacing_m)
            make.height.equalTo(40.sfit)
        }
        
        segmentedView.snp.makeConstraints { make in
            make.right.equalToSuperview().offset(-16.sfit)
            make.left.equalToSuperview().offset(16.sfit)
            make.height.equalTo(40.sfit)
            make.bottom.equalTo(bottomView.snp.top)
        }

        bottomView.snp.makeConstraints { make in
            make.left.right.bottom.equalToSuperview()
            make.height.equalTo(30.sfit)
        }
        
        titleLabel.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(SpacingMacro.spacing_m)
            make.centerY.equalToSuperview()
        }
        
        subTitleLabel.snp.makeConstraints { make in
            make.left.equalTo(titleLabel.snp.right).offset(2.5.sfit)
            make.centerY.equalToSuperview()
        }
        
        haveRepertory.snp.makeConstraints { make in
            make.top.equalToSuperview()
            make.left.equalToSuperview().offset(16.fit)
            make.size.equalTo(CGSize(width: 66.fit, height: 20.fit))
        }
        haveRepertory.si.setEnlargeEdge(top: 8, bottom: 8, left: 8, right: 8)
                
        sortBtn.snp.makeConstraints { make in
            make.centerY.equalTo(haveRepertory)
            make.left.equalToSuperview().offset(SpacingMacro.spacing_m)
            make.width.equalTo(110.sfit)
            make.height.equalTo(20.sfit)
        }
        
        icon.snp.makeConstraints { make in
            make.centerY.equalToSuperview()
            make.left.equalTo(sortLabel.snp.right).offset(SpacingMacro.spacing_xxxs)
        }
        
        sortLabel.snp.makeConstraints { make in
            make.centerY.equalToSuperview()
            make.left.equalToSuperview()
        }

        cartButton.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 24.sfit, height: 24.sfit)) 
            make.top.equalToSuperview().offset(2.sfit)
            make.right.equalToSuperview().offset(-SpacingMacro.spacing_m - 6.sfit)
        }
        
        cartTitleLabel.snp.makeConstraints { make in
            make.width.equalTo(38.sfit)
            make.top.equalTo(cartButton.snp.bottom).offset(SpacingMacro.spacing_xxxs)
            make.centerX.equalTo(cartButton)
        }
        
        bind()
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func bind() {
        ///兑换袋数量
        SICEViewModel.share.goodsCount.asDriver().skip(1).drive(onNext: { [weak self] num in
            guard let self = self else { return }
            self.countView.updateText("\(num)")
            self.countView.isHidden = num < 1
        }).disposed(by: rx.disposeBag)
        SICEViewModel.share.fetchScreditsExchangeAllCount()
    }
    
    //MARK: - 兑换袋
    @objc func openCreditsExhangeCart() {
        let actionView = SICExchangeActionSheetView()
        actionView.totalCount = SICEViewModel.share.goodsCount.value
        actionView.show()
    }
    
}

extension IntegralMallSectionTitleView: JXSegmentedViewDelegate {
    func segmentedView(_ segmentedView: JXSegmentedView, didSelectedItemAt index: Int) {
        var tempCategoryId = ""
        if index > 0 {
            tempCategoryId = self.categorys[index-1].categoryCode
        }
        if tempCategoryId != self.selectCategoryId {
            self.selectCategoryIdBlock?(tempCategoryId)
        }
    }
}

class IntegralTypeTitleDataSource: JXSegmentedTitleDataSource {
    //MARK: - JXSegmentedViewDataSource
    open override func registerCellClass(in segmentedView: JXSegmentedView) {
        segmentedView.collectionView.register(IntegralTypeCell.self, forCellWithReuseIdentifier: "cell")
    }
}

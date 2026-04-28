//
//  QSearchView.swift
//  SISYPHE
//
//  Created by blank on 2023/4/28.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import protocol SiSYPHEUIKit.FSPagerViewDataSource
import class SiSYPHEUIKit.FSPagerViewCell
import protocol SiSYPHEUIKit.FSPagerViewDelegate
import class SiSYPHEUIKit.FSPagerView
import typealias SiSYPHEBase.Function
import let SiSYPHEBase.kMargin
import UIKit

class QSearchView: UIView {
    static let searchHeight: CGFloat = 32
    static let height: CGFloat = QSearchView.searchHeight + 12
    
    let otherWhiteColor = UIColor.white
    let otherGrayColor = UIColor.x999999
    private let searchWhiteColor = UIColor.adapterColor("#FFFFFF", 0.5)
    private let searchBlackColor = UIColor.adapterColor("#FFFFFF", 0.85)
    
    var searchLabelColor: UIColor = .x999999
    
    var searchAction: Function?
    var cartAction: Function?
    var scannerAction: Function?
    /// 搜索默认词移除
    var deletedAction: Function?
    var searchStringBlock: ((String) -> Void)?
    
    var themeColor: UIColor = .white {
        didSet {
            cartButton.setImage(themeColor == .white ? whiteCartIcon : blackCartIcon, for: .normal)
            iconView.image = themeColor == .white ? whiteSearchIcon : graySearchIcon
            searchLabelColor = themeColor == .white ? otherWhiteColor : otherGrayColor
            scannerButton.setImage(themeColor == .white ? whiteScannerIcon : grayScannerIcon, for: .normal)
        }
    }
    
    /// 购物车和搜索图片背景颜色
    var bgColor: UIColor = .white {
        didSet {
            backgroundColor = bgColor
            cartButton.backgroundColor = bgColor
            iconView.backgroundColor = bgColor
        }
    }
    
    /// 搜索框背景颜色
    var searchBgColor: UIColor = .adapterColor("#EEEEEEE") {
        didSet {
            searchButton.backgroundColor = searchBgColor
        }
    }
    
    var dataArray: [ShadingWordModel] = .init() {
        didSet {
            if oldValue == dataArray {
                return
            }
            marqueeView.reloadData()
        }
    }
    
    /// 设置边距
    var edges: UIEdgeInsets = .init(top: 0, left: kMargin, bottom: 12, right: kMargin) {
        didSet {
            if oldValue == edges {
                return
            }
            realoadSearchUI()
            raloadCartUI()
        }
    }
    
    /// 设置是否显示购物车
    var isShowCartButton: Bool = true {
        didSet {
            if oldValue == isShowCartButton {
                return
            }
            cartButton.isHidden = !isShowCartButton
            countLabel.isHidden = !isShowCartButton
            realoadSearchUI()
            raloadCartUI()
        }
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        setUpUI()
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    private func setUpUI() {
        backgroundColor = .white
        
        addSubview(searchBgView)
        searchBgView.addSubview(searchButton)
        searchBgView.addSubview(marqueeView)
        searchBgView.addSubview(scannerButton)
        
        addSubview(cartButton)
        addSubview(countLabel)
        
        realoadSearchUI()
        
        searchButton.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets.zero)
        }
        
        scannerButton.snp.makeConstraints { make in
            make.right.equalTo(searchButton).offset(-12)
            make.centerY.equalTo(searchButton)
            make.width.height.equalTo(20)
        }
        scannerButton.si.setEnlargeEdge(top: 10, bottom: 10, left: 16, right: 16)
        
        marqueeView.snp.makeConstraints { make in
            make.left.equalTo(iconView.snp.right).offset(4)
            make.centerY.height.equalTo(searchButton)
            make.right.equalTo(scannerButton.snp.left)
        }
        
        raloadCartUI()
    }
    
    private func raloadCartUI() {
        cartButton.snp.remakeConstraints { make in
            make.width.height.equalTo(24)
            make.trailing.equalToSuperview().offset(-edges.right).priority(.high)
            make.centerY.equalTo(self.searchBgView).offset(2)
            make.left.equalTo(self.searchBgView.snp.right).offset(kMargin)
        }
        
        countLabel.snp.remakeConstraints { maker in
            maker.width.height.equalTo(16)
            maker.centerY.equalTo(self.cartButton.snp.top)
            maker.left.equalTo(self.cartButton.snp.right).offset(-10).priority(.high)
            maker.trailing.lessThanOrEqualToSuperview().offset(-4)
        }
    }
    
    private func realoadSearchUI() {
        if isShowCartButton {
            searchBgView.snp.remakeConstraints { make in
                make.left.equalToSuperview().offset(edges.left)
                make.top.equalTo(edges.top)
                make.bottom.equalTo(-edges.bottom)
                make.height.equalTo(QSearchView.searchHeight)
            }
        } else {
            searchBgView.snp.remakeConstraints { make in
                make.left.equalToSuperview().offset(edges.left)
                make.right.equalToSuperview().offset(-edges.right)
                make.height.equalTo(QSearchView.searchHeight)
                make.top.equalTo(edges.top)
                make.bottom.equalTo(-edges.bottom)
            }
        }
    }
    
    func setCount(_ count: Int) {
        if count > 0 {
            countLabel.isHidden = false
            let countString = count > 99 ? "99+" : count.string
            countLabel.text = countString
            let labelWidth = countString.si.widthForComment(font: .xRegular(12))
            countLabel.snp.updateConstraints { maker in
                maker.width.equalTo(max(16, labelWidth + 8))
            }
        } else {
            countLabel.isHidden = true
        }
    }
    
    @objc private func searchButtonClicked() {
        searchAction?()
    }
    
    @objc private func cartButtonClicked() {
        cartAction?()
    }
    
    @objc private func scannerButtonClicked() {
        scannerAction?()
    }
    
    lazy var searchBgView = UIView().then { view in
        view.backgroundColor = UIColor.clear
    }
    
    lazy var searchButton = NoHighlightButton().then { button in
        button.cornerRadius = QSearchView.searchHeight/2
        button.backgroundColor = self.searchBgColor
        button.addShadow(
            ofColor: .xBlack(0.05), radius: QSearchView.searchHeight/2,
            offset: CGSize(width: 4, height: 3), opacity: 1
        )
        button.addTarget(self, action: #selector(searchButtonClicked), for: .touchUpInside)
        button.addSubviews([iconView])
        iconView.snp.makeConstraints { make in
            make.leading.equalToSuperview().offset(12)
            make.centerY.equalToSuperview()
            make.width.height.equalTo(20)
        }
    }
    
    lazy var iconView: UIImageView = {
        let imageView = UIImageView()
        imageView.contentMode = .center
        imageView.image = self.graySearchIcon
        return imageView
    }()
    
    lazy var marqueeView: FSPagerView = {
        let pagerView = FSPagerView()
        pagerView.automaticSlidingInterval = 3
        pagerView.scrollDirection = .vertical
        pagerView.isInfinite = !pagerView.isInfinite
        pagerView.removesInfiniteLoopForSingleItem = true
        pagerView.isScrollEnabled = false
        pagerView.register(SearchMarqueeCell.self, forCellWithReuseIdentifier: "SearchMarqueeCell")
        pagerView.delegate = self
        pagerView.dataSource = self
        pagerView.isUserInteractionEnabled = false
        pagerView.backgroundColor = .clear
        return pagerView
    }()
    
    lazy var scannerButton = NoHighlightButton().then { button in
        button.addTarget(self, action: #selector(scannerButtonClicked), for: .touchUpInside)
        let scannerIcon = R.image.home_scanner_icon()?.si.imageWithTintColor(color: UIColor.x999999)
        button.setImage(scannerIcon, for: .normal)
    }
    
    lazy var cartButton = NoHighlightButton().then { button in
        let cartIcon = ImageFromViewManager.instance.cartLargeBlack
        button.setImage(cartIcon, for: .normal)
        button.addTarget(self, action: #selector(cartButtonClicked), for: .touchUpInside)
    }
    
    lazy var countLabel = UILabel().then { label in
        label.backgroundColor = .xE91331
        label.cornerRadius = 8
        label.font = .xRegular(12)
        label.textColor = .white
        label.textAlignment = .center
        label.isHidden = true
    }
    
    lazy var graySearchIcon: UIImage = {
        let icon = R.image.home_icon_search()?.scaled(toWidth: 20)?.si.imageWithTintColor(color: otherGrayColor)
        return icon ?? UIImage()
    }()
    
    lazy var whiteSearchIcon: UIImage = {
        let icon = R.image.home_icon_search()?.scaled(toWidth: 20)?.si.imageWithTintColor(color: otherWhiteColor)
        return icon ?? UIImage()
    }()
    
    lazy var grayScannerIcon: UIImage = {
        let icon = R.image.home_scanner_icon()?.si.imageWithTintColor(color: otherGrayColor)
        return icon ?? UIImage()
    }()
    
    lazy var whiteScannerIcon: UIImage = {
        let icon = R.image.home_scanner_icon()?.si.imageWithTintColor(color: otherWhiteColor)
        return icon ?? UIImage()
    }()
    
    lazy var whiteCartIcon: UIImage = {
        let cartIcon = ImageFromViewManager.instance.cartLargeWhite
        return cartIcon
    }()
    
    lazy var blackCartIcon: UIImage = {
        let cartIcon = ImageFromViewManager.instance.cartLargeBlack
        return cartIcon
    }()
}

extension QSearchView: FSPagerViewDelegate, FSPagerViewDataSource {
    func numberOfItems(in pagerView: FSPagerView) -> Int {
        return dataArray.count
    }
    
    func pagerView(_ pagerView: FSPagerView, cellForItemAt index: Int) -> FSPagerViewCell {
        let cell = pagerView.dequeueReusableCell(withReuseIdentifier: "SearchMarqueeCell", at: index) as! SearchMarqueeCell
        cell.backgroundColor = .clear
        cell.contentView.backgroundColor = .clear
        cell.titleLabel.text = dataArray[index].shadingKey
        cell.titleLabel.textColor = searchLabelColor
        searchStringBlock?(dataArray[index].shadingKey)
        cell.isUserInteractionEnabled = false
        return cell
    }
    
    func pagerView(_ pagerView: FSPagerView, didEndDisplaying cell: FSPagerViewCell, forItemAt index: Int) {
        if index == 0 && dataArray.contains(where: { $0.shadingKey == "搜书名/搜作者/搜分类" || $0.shadingKey == "搜文创好物" }) {
            deletedAction?()
        }
    }
}

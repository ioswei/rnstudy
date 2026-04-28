//
//  NewSearchResultContentView.swift
//  SISYPHE
//
//  Created by 张传海 on 2024/9/19.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
// 2.6.0搜索结果列表

import UIKit
import SiSYPHEUIKit
import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.NavBarHeight
import SiSYPHEUrlRoutes
import class RxSwift.MainScheduler
import class RxSwift.Observable
import typealias RxSwift.RxTimeInterval

/// 广告  出版社等通用  商品
public enum SearchResultContentSection {
    case banner
    case common
    case goods
}

class NewSearchResultContentView: UIView {
    
    /// 是否显示回到顶部按钮的滚动距离
    let canScrolTop = 1450.sfit - QHeightScreen + NavBarHeight
    
    // 新的搜索模型
    var newSearchViewModel = NewSearchViewModel()
    
    /// 广告 出版社等结果
    var bestModel: NewBestMatchModel? {
        didSet{
            applySnapshot()
        }
    }
    
    /// banner
    var bannerModel: AdvertisementRespDTO?
    
    var commonList: [UUID] = [UUID]()
    
    /// 预定分组
    var sections: [SearchResultContentSection] = []
    
    /// 商品列表
    var goodsList: [NewSResultModel]? {
        didSet{
            applySnapshot()
        }
    }
    
    lazy var tableView: UITableView = {
        let table = UITableView(frame: .zero, style: .plain)
        table.delegate = self
        table.dataSource = self
        table.separatorStyle = .none
        table.showsVerticalScrollIndicator = false
        table.contentInsetAdjustmentBehavior = .never
        table.si.tableViewDefault()
        table.contentInset = UIEdgeInsets(top: 0, left: 0, bottom: QHeightBottom, right: 0)
        table.accessibilityValue = kContentListValue
        table.backgroundColor = .clear
        table.estimatedRowHeight = 0
        table.estimatedSectionFooterHeight = 0
        table.estimatedSectionHeaderHeight = 0
        table.register(cellWithClass: NewSResultCommonCell.self)
        table.register(cellWithClass: NewSResultBannerCell.self)
        table.register(cellWithClass: NewSResultGoodsCell.self)
        table.register(headerFooterViewClassWith: NewSResultGoodsHeader.self)
        if #available(iOS 15.0, *) {
            table.sectionHeaderTopPadding = 0
        }
        return table
    }()
    
    ///返回顶部
    lazy var goTopButton: NoHighlightButton = {
        let button = NoHighlightButton(type: .custom)
        button.setImage(SIKitIcon(.to_up), for: .normal)
        button.cornerRadius = 20.sfit
        button.borderColor = .color_line_gray_2
        button.borderWidth = 1
        button.backgroundColor = .color_background_white
        button.isHidden = true
        return button
    }()
    
    ///购物车按钮
    lazy var cartButton: NoHighlightButton = {
        let button = NoHighlightButton(type: .custom)
        button.setImage(SIKitIcon(.shopping_cart), for: .normal)
        button.cornerRadius = 20.sfit
        button.borderColor = .color_line_gray_2
        button.borderWidth = 1
        button.backgroundColor = .color_background_white
        return button
    }()
    
    ///购物车数量
    lazy var cartNum: SIBadgeView = {
        let badge = SIBadgeView(type: .num)
        badge.si.boderColor(.white, boderWidth: 2)
        badge.updateText("\(CartCountRefreshManager.instance.cartCountVariable.value)")
        return badge
    }()
    
    /// 商品列表点击加购 的商品图
    var cartAnimatedGoodImg: UIImage?
    /// 动画起始位置
    var cartAnimatedStartFrame: CGRect?
    /// 是否 展示加购动画
    var canUseAnimated = false
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        
        tableView.si.addInfiniteScrolling { [weak self] in
            guard let `self` = self else { return }
            self.newSearchViewModel.fetchSearhGoodsList(firstPage: false, searchKey: self.newSearchViewModel.keyword)
        }
        
        tableView.si.addPullToRefresh { [weak self] in
            guard let `self` = self else { return }
            self.newSearchViewModel.fetchCommonSearch(searchKey: self.newSearchViewModel.keyword)
        }
        
        tableView.emptyTapBlock = { [weak self] in
            guard let `self` = self else { return }
            self.newSearchViewModel.fetchCommonSearch(searchKey: self.newSearchViewModel.keyword)
        }
        
        viewLayout()
        bind()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func applySnapshot() {
        commonList.removeAll()
        sections.removeAll()
        ///是否显示空视图
        if let bestModel = self.bestModel {
            if !bestModel.advertisementRespDTO.advertisementImgUrl.isEmpty {
                ///有广告
                bannerModel = bestModel.advertisementRespDTO
                sections.append(.banner)
            }
            
            if let author = bestModel.author {
                ///作者
                commonList.append(author.uuid)
            }
            
            if let press = bestModel.press {
                ///出版社
                commonList.append(press.uuid)
            }
            
            if let featureModel = bestModel.featureModel {
                ///功能
                commonList.append(featureModel.uuid)
            }
            
            if !commonList.isEmpty {
                sections.append(.common)
            }
            
        }
        sections.append(.goods)
        tableView.si.reloadDataWithStyle()
        
    }
    
    func viewLayout() {
        addSubview(tableView)
        tableView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets(top: 8.sfit, left: 0, bottom: 0, right: 0))
        }
        
        addSubview(goTopButton)
        goTopButton.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 40.sfit, height: 40.sfit))
            make.right.equalToSuperview().offset(-SpacingMacro.spacing_xl)
            make.bottom.equalToSuperview().offset(-56.sfit - QHeightBottom)
        }
        
        addSubview(cartButton)
        cartButton.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 40.sfit, height: 40.sfit))
            make.right.equalToSuperview().offset(-SpacingMacro.spacing_xl)
            make.bottom.equalTo(goTopButton.snp.top).offset(-SpacingMacro.spacing_xl)
        }
        
        addSubview(cartNum)
        cartNum.snp.makeConstraints { make in
            make.top.equalTo(cartButton.snp.top).offset(-2.sfit)
            make.right.equalTo(cartButton.snp.right).offset(2.sfit)
        }
        
    }
    
    func bind() {
        goTopButton.rx.tap().throttle(RxTimeInterval.milliseconds(500), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] _ in
            guard let `self` = self else { return }
            self.tableView.scrollToTop()
        }).disposed(by: rx.disposeBag)
        
        ///跳转购物车
        cartButton.rx.tap().throttle(RxTimeInterval.milliseconds(500), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { _ in
            routeToURL(URLPathMap.routeOrderShoppingCart)
        }).disposed(by: rx.disposeBag)
        
        /// 购物车数量
        CartCountRefreshManager.instance.cartCountVariable.subscribe(onNext: { [weak self] count in
            guard let self = self else { return }
            self.cartNum.updateText("\(count)")
            self.cartNum.isHidden = count < 1
            self.addCartSucessAnimated()
        }).disposed(by: rx.disposeBag)
    }
    
    ///加入购物车的动画
    func addCartSucessAnimated() {
        if let image = cartAnimatedGoodImg, let startFrame = cartAnimatedStartFrame, canUseAnimated {
            guard let window = QMainWindow else { return }
            let endCenter = convert(cartButton.center, to: window)
            
            routeToURL(SiSYPHEURLPathMap.routeShoppingCardAnimActivity.rawValue, ["startX": startFrame.center.x, "startY": startFrame.center.y, "endX": endCenter.x, "endY": endCenter.y], context: image)
            
            // 动画完成后移除视图
            DispatchQueue.main.asyncAfter(deadline: .now() + 0.7) {
                let keyframeAnimation = CAKeyframeAnimation(keyPath: "transform.scale")
                keyframeAnimation.values = [1.0, 1.2, 1.0, 0.8, 1.0, 1.2, 1.0]
                keyframeAnimation.keyTimes = [0, 0.1, 0.2, 0.4, 0.6, 0.8, 1]
                keyframeAnimation.duration = 0.6
                keyframeAnimation.timingFunction = CAMediaTimingFunction(name: .easeInEaseOut)
                keyframeAnimation.fillMode = .forwards
                keyframeAnimation.isRemovedOnCompletion = false
                self.cartButton.layer.add(keyframeAnimation, forKey: nil)
            }
        }
        
    }
    
}

extension NewSearchResultContentView: UITableViewDelegate, UITableViewDataSource {
    
    func numberOfSections(in tableView: UITableView) -> Int {
        return sections.count
    }
    
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        
        switch sections[section] {
        case .banner:
            return 1
        case .common:
            return commonList.count
        default:
            return goodsList?.count ?? 0
        }
        
    }
    
    func tableView(_ tableView: UITableView, heightForRowAt indexPath: IndexPath) -> CGFloat {
        if sections[indexPath.section] == .common {
            if indexPath.row == commonList.count - 1 {
                return 48.sfit + SpacingMacro.spacing_s + SpacingMacro.spacing_s
            } else {
                return 48.sfit + SpacingMacro.spacing_s
            }
        } else if sections[indexPath.section] == .goods {
            if let goodModel = goodsList?[safe: indexPath.row] as? NewSResultModel {
                return NewSResultGoodsCell.getCellHeight(model: goodModel)
            }
            return UITableView.automaticDimension
        } else {
            return NewSResultBannerCell.itemHeight
        }
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        switch sections[indexPath.section] {
        case .banner:
            let cell = tableView.dequeueReusableCell(withClass: NewSResultBannerCell.self)
            cell.setupBannerModel(self.bannerModel)
            return cell
        case .common:
            let cell = tableView.dequeueReusableCell(withClass: NewSResultCommonCell.self)
            if indexPath.row == 0 && self.commonList.count == 1 {
                cell.remarkSnpContent(.only)
            } else if indexPath.row == 0 && self.commonList.count > 1 {
                cell.remarkSnpContent(.top)
            } else if indexPath.row == self.commonList.count - 1 {
                cell.remarkSnpContent(.bottom)
            } else {
                cell.remarkSnpContent(.none)
            }
            
            if let uuid = self.commonList[safe: indexPath.row] {
                if let author = self.bestModel?.author, uuid == author.uuid {
                    ///作者
                    cell.authorModel = author
                } else if let press = self.bestModel?.press, uuid == press.uuid {
                    ///出版社
                    cell.pressModel = press
                } else if let featureModel = self.bestModel?.featureModel, uuid == featureModel.uuid {
                    /// 功能
                    cell.featureModel = featureModel
                }
            }
            
            return cell
        default:
            let cell = tableView.dequeueReusableCell(withClass: NewSResultGoodsCell.self)
            if let goodModel = self.goodsList?[safe: indexPath.row] as? NewSResultModel {
                cell.config(model: goodModel)
            }
            cell.addDelegate = self
            return cell
        }
        
    }
    
    func tableView(_ tableView: UITableView, heightForHeaderInSection section: Int) -> CGFloat {
        return sections[section] == .goods ? 40.sfit : 0
    }
    
    func tableView(_ tableView: UITableView, viewForHeaderInSection section: Int) -> UIView? {
        if sections[section] == .goods {
            let header = tableView.dequeueReusableHeaderFooterView(withClass: NewSResultGoodsHeader.self)
            header.weakDelegate = self
            header.delegate = self
            header.onlyHasStock = newSearchViewModel.onlyHasStock
            header.searchType = newSearchViewModel.searchType
            return header
        }
        return nil
    }
    
    func tableView(_ tableView: UITableView, heightForFooterInSection section: Int) -> CGFloat {
        
        if sections[section] == .banner {
            return SpacingMacro.spacing_s
        }
        
        if sections[section] == .common {
            return SpacingMacro.spacing_s
        }
        
        return 0
        
    }
    
    func tableView(_ tableView: UITableView, viewForFooterInSection section: Int) -> UIView? {
        return nil
    }
    
    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        
        if sections[indexPath.section] == .common, let uuid = commonList[safe: indexPath.row] {
            ///其他
            
            if let author = bestModel?.author, author.uuid == uuid {
                ///作者
                routeToURL(SiSYPHEURLPathMap.routeAuthorDetail.rawValue, ["authorCode": author.authorCode])
            }
            
            if let press = bestModel?.press, press.uuid == uuid {
                ///出版社
                routeToURL(SiSYPHEURLPathMap.routeSearchPressProduct.rawValue, ["searchPressSearchName": press.pressSearchName, "searchPressSearchType": press.pressSearchType])
            }
            
            if let featureModel = bestModel?.featureModel, featureModel.uuid == uuid {
                ///功能
                QNewLinkType(rawValue: featureModel.skipPageCode.rawValue)?.linkJump(name: "", skipValue: "", subSkipValue: "", subSkipType: 0, pageName: "")
            }
            
        } else if sections[indexPath.section] == .goods {
            ///商品
            if let item = goodsList?[indexPath.row] {
                //TODO:
                let vcModel = GoodsLinkModel(spuType: item.spuType, spuCode: item.spuCode, sourcePage: "搜索结果页")
                QLink.linkGoodsVC(from: vcModel)
            }
        }
        
    }
    
    func scrollViewDidScroll(_ scrollView: UIScrollView) {
        let offsetY = scrollView.contentOffset.y
        goTopButton.isHidden = abs(offsetY) < canScrolTop
    }
    
}

//MARK: - 弹窗筛选
extension NewSearchResultContentView: NewSResultScreenSheetDelegate {
    func searchScreenSheet(searchType: String, only: Bool) {
        newSearchViewModel.searchType = searchType
        newSearchViewModel.onlyHasStock = only
        
        ///给节头赋值
        if let header = tableView.headerView(forSection: sections.count - 1) as? NewSResultGoodsHeader {
            header.onlyHasStock = only
            header.searchType = searchType
            header.checkScreenButtonStatue()
        }
        
        SILoading.loading(.white, .viewController)
        newSearchViewModel.fetchCommonSearch(searchKey: newSearchViewModel.keyword) {
            SILoading.dismiss(.viewController)
        }
    }
}

//MARK: - 排序筛选
extension NewSearchResultContentView: NewSResultGoodsHeaderDelegate {
    func searchGoodsTypeChange(_ type: String?, _ sort: String?) {
        if let field = type {
            newSearchViewModel.orderField = [field]
        } else {
            newSearchViewModel.orderField = nil
        }
        newSearchViewModel.orderDirection = sort
        SILoading.loading(.white, .viewController)
        newSearchViewModel.fetchCommonSearch(searchKey: newSearchViewModel.keyword) {
            SILoading.dismiss(.viewController)
        }
    }
    
}

//MARK: - 加入购物车
extension NewSearchResultContentView: ShoppingCartAnimatedDelegate {
    func addShoppingCartAnimated(goodImgView: UIImageView) {
        let image = goodImgView.image ?? R.image.store_goods_pld()
        cartAnimatedGoodImg = image
        guard let window = QMainWindow else { return }
        cartAnimatedStartFrame = goodImgView.convert(goodImgView.frame, to: window)
        if SiSYPHEAuth.isSignIn {
            canUseAnimated = true
        }
    }
    
    
}

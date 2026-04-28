//
//  NewTotalRankDetailVC.swift
//  SISYPHE
//
//  Created by blank on 2023/3/14.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QWidthScreen
import UIKit

/**
 热门关注详情：只有一级分类，不新增按钮
 新书畅销详情：只有一级分类，自己新增（全部）按钮，跳转进来定位到对应分类
 新书分类详情：进来时一级分类，需要拉去所有二级分类，自己新增（总榜）按钮，跳转到对应一级或者二级分类
 主题分类详情：无分类，有时间赛选
 年度榜单详情：进来时一级分类，跳转到对应二级分类
 */
class NewTotalRankDetailVC: SBaseViewController {
    private var canScroll: Bool = true {
        didSet {
            self.scrollView.showsVerticalScrollIndicator = self.canScroll ? true : false
        }
    }
    
    private var tableCanScroll: Bool = false {
        didSet {
            self.customTableView.showsVerticalScrollIndicator = self.tableCanScroll ? true : false
        }
    }
    
    private var filterSortSelectIndex = 0
    
    var timeType: RankDetailTimeType = RankDetailTimeType.day {
        didSet {
            viewModel.timeType = timeType
            if let index = self.rankDetailTimeArray.firstIndex(of: timeType) {
                filterSortSelectIndex = index
            }
            headerView.filterButton.setTitle(timeType.showStrig(), for: .normal)
        }
    }
    
    var type = NewTotalRankDetailType.category {
        didSet {
            self.viewModel.type = type
            self.headerView.type = type
        }
    }
    
    /// 分享模型
    lazy var shareModel = ShareModel()
    
    /// 导航栏
    var isWhite: Bool = true
    
    /// 分类code
    /// categoryCode（分类榜单详情头部、新书榜单详情头部）
    ///  rankType  热门关注排行榜类型,可用值:REAL,WEEK  （热门关注榜单详情头部）
    ///   subjectId 主题榜单ID
    ///   rankYearId 年度ID
    var code = "" {
        didSet {
            viewModel.code = self.code
        }
    }
    
    var fatherCode = "" {
        didSet {
            viewModel.fatherCode = fatherCode
        }
    }
    
    override func viewDidLoad() {
        super.viewDidLoad()
        
        //        // Do any additional setup after loading the view.
        self.setUpUI()
        self.bind()
    }
    
    // MARK: - setUpUI
    
    private func setUpUI() {
        self.view.addSubview(self.scrollView)
        self.view.bringSubviewToFront(customNavBarView)
        self.changeNavBar(isClear: true)
        
        self.containerView.addSubview(self.headerView)
        self.containerView.addSubview(self.customTableView)
        
        self.scrollView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets.zero)
        }
        
        self.headerView.snp.makeConstraints { make in
            make.top.left.right.equalTo(0)
        }
        
        self.customTableView.snp.makeConstraints { make in
            make.bottom.left.right.equalTo(0)
            make.top.equalTo(headerView.snp.bottom)
            make.height.equalTo(QHeightScreen - NavBarHeight - self.headerView.allFilterHeight)
        }
        
        self.scrollView.addSubview(self.containerView)
        
        self.containerView.snp.makeConstraints { make in
            make.top.right.bottom.left.equalTo(scrollView)
            make.width.equalTo(self.view)
        }
        self.view.emptyView.backButton.isHidden = false
        self.view.emptyTapBlock = {[weak self] in
            self?.viewModel.getCategoryDetailTop()
        }
        self.customTableView.emptyTapBlock  = {[weak self] in
            self?.viewModel.getCategoryDetail()
        }
    }
    
    /// 分享
    override func rightAction() {
        let model = self.viewModel.topModelRelay.value
        var subtitle = ""
        switch self.type {
        case .nowRank, .weekRank:
            subtitle = "精彩每日更新，西西弗书友的心选好书"
        case .category:
            subtitle = "精彩每日更新，西西弗书友的心选好书"
        case .newBook:
            subtitle = "精彩每日更新，西西弗书友的心选好书"
        case .year:
            subtitle = "一起看看西西弗读者在\(model.yearRank)年最青睐的图书吧"
        case .subject:
            subtitle = "精彩每日更新，西西弗书友的心选好书"
        default:
            subtitle = "精彩每日更新，西西弗书友的心选好书"
        }
        
        var h5Code = ""
        switch self.type {
        case .category:
            h5Code = self.fatherCode
            self.shareModel.childCode = self.viewModel.code
        case .year:
            h5Code = self.fatherCode
            self.shareModel.childCode = self.viewModel.code
        default:
            h5Code = self.code
        }
        
        self.shareModel.title = "\(model.name) TOP \(model.top)"
        self.shareModel.desc = subtitle
        self.shareModel.thumbImage = R.image.rank_detail_alerticon()
        self.shareModel.coverImage = self.headerView.imageUrl
        self.shareModel.shareUrl = "\(QHostConfig.webShareMainDomain)rank/detail.html?pageType=\(self.type.fetchH5ShareLink())&code=\(h5Code)"
        
        ImageShareActionView.initWithStyle(viewStyle: .activityListLinksShareChannal,
                                           show: true, actionEventBlock: nil,
                                           shareModel: self.shareModel,
                                           shareSuccessBlock: { [weak self] eventType, _, flag in
            if flag && eventType != .savePhotos {
                self?.view.makeToast("分享成功")
            }
        })
    }
    
    /// 改变导航栏
    private func changeNavBar(isClear: Bool) {
        if isClear {
            isWhite = true
            self.customNavBarView.backgroundColor = .clear
            customRightIcon = EFIconFontSisypheTool.imageShareBlackIcon().si.imageWithTintColor(color: UIColor.white)
            self.customNavBarView.leftButton.setImage(R.image.global_back(), for: .normal)
            self.customNavBarView.titleLabel.isHidden = true
        } else {
            isWhite = false
            self.customNavBarView.backgroundColor = .white
            customRightIcon = EFIconFontSisypheTool.imageShareBlackIcon()
            self.customNavBarView.leftButton.setImage(R.image.global_back()?.si.imageWithTintColor(color: .black), for: .normal)
            self.customNavBarView.titleLabel.isHidden = false
        }
        setNeedsStatusBarAppearanceUpdate()
    }
    
    override var preferredStatusBarStyle: UIStatusBarStyle {
        if isWhite {
            return .lightContent
        } else {
            return .default
        }
    }
    
    // MARK: - bind
    
    func bind() {
        self.viewModel.topModelRelay.skip(1).subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            let model = self.viewModel.topModelRelay.value
            self.headerView.model = (model, self.viewModel.selectCategoryModel.code)
            self.customTitle = "\(model.name) TOP \(model.top)"
            self.customTableView.snp.remakeConstraints { make in
                make.bottom.left.right.equalTo(0)
                make.top.equalTo(self.headerView.snp.bottom)
                make.height.equalTo(QHeightScreen - NavBarHeight - self.headerView.allFilterHeight)
            }
            self.scrollView.layoutIfNeeded()
            self.view.si.removeEmptyView()
        }).disposed(by: self.rx.disposeBag)
        
        self.viewModel.topResultObject.subscribe(onNext: { [weak self] action in
            guard let self = self else { return }
            switch action {
            case .lost:
                self.view.si.reloadEmptyView(.lost)
            case .failed:
                self.view.si.reloadEmptyView(.faild)
            default:
                break
            }
        }, onError: nil, onCompleted: nil, onDisposed: nil).disposed(by: rx.disposeBag)
        
        self.viewModel.dataListRelay.skip(1).subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            if self.viewModel.dataListRelay.value.count > 0 {
                self.headerView.imageUrl = self.viewModel.dataListRelay.value[0].appImgUrl ?? ""
            }
            self.customTableView.si.reloadData()
        }).disposed(by: self.rx.disposeBag)
        
        self.viewModel.resultObject.subscribe(onNext: { [weak self] action in
            guard let self = self else { return }
            self.scrollView.mj_header?.endRefreshing()
            switch action {
            case let .toast(message):
                QToast(message: message)
                if self.viewModel.dataListRelay.value.count == 0 {
                    self.customTableView.si.closeLoading(false)
                }
            case let .refresh(result):
                if let more = result as? Bool {
                    self.customTableView.si.closeLoading(more)
                }
            case .next:
                self.scrollView.scrollsToTop = true
            case .lost:
                self.customTableView.si.reloadData(.lost)
            case .failed:
                self.customTableView.si.reloadData(.faild)
            default:
                break
            }
        }, onError: nil, onCompleted: nil, onDisposed: nil).disposed(by: rx.disposeBag)
        
        self.viewModel.refreshStatus.asDriver().drive(onNext: { [weak self] status in
            switch status {
            case .noMoreData:
                self?.customTableView.si.closeLoading(true, false)
            case .endHeaderRefresh:
                self?.customTableView.mj_header?.endRefreshing()
            case .endFooterRefresh:
                self?.customTableView.mj_footer?.endRefreshing()
            default:
                self?.customTableView.mj_footer?.resetNoMoreData()
                break
            }
        }).disposed(by: self.rx.disposeBag)
        
        self.scrollView.si.addPullToRefresh { [weak self] in
            guard let self = self else { return }
            self.viewModel.getCategoryDetail()
        }
        self.customTableView.si.addInfiniteScrolling { [weak self] in
            guard let self = self else { return }
            self.viewModel.getCategoryDetail(true)
        }
        
        self.headerView.categroyBlock = { [weak self] index in
            guard let self = self else { return }
            self.viewModel.selectCategoryModel = self.viewModel.topModelRelay.value.categorys[index]
            self.customTableView.setContentOffset(CGPoint(x: 0, y: 1), animated: false)
            self.viewModel.loadChangeCategroyData()
        }
        
        self.headerView.filterBlock = { [weak self] sender in
            guard let self = self else { return }
            guard let sender = sender as? UIButton else { return }
            let rect = sender.superview?.convert(sender.frame, to: self.view) ?? .zero
            self.filterPopView.ponit = CGPoint(x: rect.minX + rect.width / 2, y: rect.minY + rect.height + 16)
            if let contentView = self.filterPopView.contentView as? FilterCurveDefaultSortView {
                contentView.selectIndex = self.filterSortSelectIndex
            }
            self.filterPopView.show()
        }
        
        if let contentView = self.filterPopView.contentView as? FilterCurveDefaultSortView {
            contentView.selectAccomplishBlock = { [weak self] index in
                guard let self = self else { return }
                self.filterPopView.dismiss()
                self.filterSortSelectIndex = index
                self.headerView.filterButton.setTitle(self.rankDetailTimeArray[index].showStrig(), for: .normal)
                self.viewModel.timeType = self.rankDetailTimeArray[index]
                self.customTableView.setContentOffset(CGPoint(x: 0, y: 1), animated: false)
                self.viewModel.getCategoryDetail()
            }
        }
        
        self.viewModel.getCategoryDetailTop()
    }
    
    // MARK: - other
    
    func showSKUSelectionView(model: GoodsResultModel) {
        //        if let lifeModel = model.lifeModel {
        //            SKUComponent.show(from: nil, lifeModel: lifeModel, actionStyle: .cart)
        //        } else {
        //            SKUComponent.show(from: nil, spuCode: model.spuCode, actionStyle: .cart, lifeModelLoaded: { loadLifeModel in
        //                model.lifeModel = loadLifeModel
        //            })
        //        }
        let snapshotModel = SKUInfoModel()
        snapshotModel.spuName = model.appShowName
        snapshotModel.imgUrl = model.appImgUrl ?? ""
        snapshotModel.salePrice = "\(model.salePrice)"
        snapshotModel.authorName = model.authorDisplayText
        snapshotModel.pressName = model.pressDisplayText
        snapshotModel.spuType = model.spuType
        SKUSheet.show(spuCode: model.spuCode,
                      usageChannel: .CART,
                      snapshotModel: snapshotModel)
    }
    
    // MARK: - lazy
    
    private lazy var viewModel: NewTotalRankDetailViewModel = {
        let viewModel = NewTotalRankDetailViewModel()
        return viewModel
    }()
    
    private lazy var customTableView: NewTotalRankDetailTableView = {
        let view = NewTotalRankDetailTableView(frame: .zero, style: .plain)
        view.si.tableViewDefault()
        view.separatorStyle = .none
        view.delegate = self
        view.dataSource = self
        view.backgroundColor = .xF7F7F7
        view.contentInset = UIEdgeInsets.zero
        view.tableFooterView = UIView(frame: CGRect(x: 0, y: 0, width: QWidthScreen, height: QHeightBottom))
        view.register(cellWithClass: RankDetailListCell.self)
        view.contentInsetAdjustmentBehavior = .never
        return view
    }()
    
    private lazy var scrollView: NewTotalRankDetailScrollView = {
        let scrollView = NewTotalRankDetailScrollView()
        scrollView.backgroundColor = .white
        scrollView.delegate = self
        scrollView.contentInsetAdjustmentBehavior = .never
        return scrollView
    }()
    
    private lazy var containerView: UIView = {
        let view = UIView()
        view.backgroundColor = .xF7F7F7
        return view
    }()
    
    private lazy var headerView: NewTotalRankDetailTopView = {
        let headerView = NewTotalRankDetailTopView(frame: .zero)
        return headerView
    }()
    
    private lazy var filterPopView: FilterCurveEaseInView = {
        let filterView = FilterCurveEaseInView()
        filterView.type = FilterCurveEaseInViewType.light
        let contentView = FilterCurveDefaultSortView(frame: .zero)
        filterView.contentView = contentView
        func showStrig(type: Any) -> String {
            guard let type = type as? RankDetailTimeType else { return "" }
            return type.showStrig()
        }
        contentView.model(from: rankDetailTimeArray, getContentString: showStrig)
        filterView.contentSize = CGSize(width: 100, height: CGFloat(rankDetailTimeArray.count * 29 + 20))
        return filterView
    }()
    
    private lazy var rankDetailTimeArray: [RankDetailTimeType] = {
        [RankDetailTimeType.day,
         RankDetailTimeType.week,
         RankDetailTimeType.month]
    }()
}

// MARK: - UITableViewDataSource, UITableViewDelegate

extension NewTotalRankDetailVC: UITableViewDataSource, UITableViewDelegate {
    func numberOfSections(in tableView: UITableView) -> Int {
        return 1
    }
    
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return viewModel.dataListRelay.value.count
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withClass: RankDetailListCell.self)
        if indexPath.row >= 3 {
            cell.tagImageView.image = nil
        } else {
            cell.tagImageView.image = UIImage(named: "rank_\(indexPath.row + 1)")
        }
        cell.model = viewModel.dataListRelay.value[indexPath.row]
        cell.addCartBlock = { [weak self] model in
            if let model = model as? GoodsResultModel {
                self?.showSKUSelectionView(model: model)
            }
        }
        /// 排行榜不显示运营标签
        cell.goodsContainerView.coverImageView.tagLabel.isHidden = true
        return cell
    }
    
    func tableView(_ tableView: UITableView, heightForHeaderInSection section: Int) -> CGFloat {
        if type == .category || type == .newBook {
            return 0.01
        } else {
            return 12
        }
    }
    
    func tableView(_ tableView: UITableView, viewForHeaderInSection section: Int) -> UIView? {
        return UIView()
    }
    
    func tableView(_ tableView: UITableView, heightForRowAt indexPath: IndexPath) -> CGFloat {
        return UITableView.automaticDimension
    }
    
    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        let goods = viewModel.dataListRelay.value[indexPath.row]
        let vcModel = GoodsLinkModel(spuType: goods.spuType, spuCode: goods.spuCode, sourcePage: "少儿馆")
        QLink.linkGoodsVC(from: vcModel)
    }
}

// MARK: - UIScrollViewDelegate

extension NewTotalRankDetailVC: UIScrollViewDelegate {
    func scrollViewDidScroll(_ scrollView: UIScrollView) {
        let topOffset = floatViewY()
        if scrollView == self.scrollView {
            if canScroll == false {
                // canScroll为false时，固定contentOffset，使其不滚动。
                if !(customTableView.contentSize.height <= QHeightScreen - NavBarHeight - headerView.allFilterHeight) {
                    scrollView.contentOffset = CGPoint(x: 0, y: topOffset)
                } else {
                    if scrollView.contentOffset.y < topOffset {
                        self.scrollView.showsVerticalScrollIndicator = true
                    }
                }
            } else if scrollView.contentOffset.y >= topOffset {
                scrollView.contentOffset = CGPoint(x: 0, y: topOffset)
                canScroll = false
                // 滑动到顶部，通知嵌套tableView改变tableCanScroll的状态
                tableCanScroll = true
            }
        } else {
            if tableCanScroll == false {
                scrollView.contentOffset = CGPoint.zero
            } else if scrollView.contentOffset.y <= 0 {
                tableCanScroll = false
                // 通知ScrollView改变CanScroll的状态
                canScroll = true
            }
        }
        if self.scrollView.contentOffset.y < topOffset {
            changeNavBar(isClear: true)
        } else {
            changeNavBar(isClear: false)
        }
    }
    
    /// 浮动视图y坐标
    private func floatViewY() -> CGFloat {
        var fy = NewTotalRankDetailTopView.bgImageViewHeight - NavBarHeight
        if fy < 0 {
            fy = 0
        }
        return CGFloat(fy)
    }
}

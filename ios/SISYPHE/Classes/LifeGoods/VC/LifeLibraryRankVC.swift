//
//  LifeLibraryRankVC.swift
//  SISYPHE
//
//  Created by Link on 2023/4/13.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QHeightBottom
import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QWidthScreen
import UIKit


class LifeLibraryRankVC: SBaseViewController {
    
    private var canScroll:Bool = true {
        didSet {
            //            self.changeNavBar(isClear: canScroll ? true : false)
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
    
    /// 分享模型
    lazy var shareModel = ShareModel()
    
    /// 导航栏
    var isWhite: Bool = true
    
    override func viewDidLoad() {
        super.viewDidLoad()
        self.setUpUI()
        self.bind()
    }
    
    // MARK: - setUpUI
    
    private func setUpUI() {
        customTitle = "西西弗文创榜 TOP 50"
        self.customNavBarView.rightButton.isEnabled = false
        view.backgroundColor = .xFAFAFA
        self.view.addSubview(self.scrollView)
        self.view.bringSubviewToFront(customNavBarView)
        self.changeNavBar(isClear: true)
        
        self.containerView.addSubview(self.headerView)
        self.containerView.addSubview(self.customTableView)
        
        self.scrollView.snp.makeConstraints { (make) in
            make.edges.equalTo(UIEdgeInsets.zero)
        }
        
        self.headerView.snp.makeConstraints { (make) in
            make.top.left.right.equalTo(0)
        }
        
        self.customTableView.snp.makeConstraints { (make) in
            make.bottom.left.right.equalTo(0)
            make.top.equalTo(headerView.snp.bottom)
            make.height.equalTo(QHeightScreen - NavBarHeight - self.headerView.allFilterHeight)
        }
        
        self.scrollView.addSubview(self.containerView)
        
        self.containerView.snp.makeConstraints { (make) in
            make.top.right.bottom.left.equalTo(scrollView)
            make.width.equalTo(self.view)
        }
    }
    
    /// 分享
    override func rightAction() {
        let model = self.viewModel.topInfoRelay.value
        self.shareModel.title = "\(model.name) TOP \(model.top)"
        self.shareModel.desc = "精彩每日更新，西西弗书友的心选好物"
        self.shareModel.thumbImage = R.image.rank_detail_alerticon()
        
        ImageShareActionView.initWithStyle(viewStyle: .activityListLinksShareChannal,
                                           show: true, actionEventBlock: nil,
                                           shareModel: self.shareModel,
                                           shareSuccessBlock: { [weak self] (eventType, _, flag) in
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
    
    //    override var preferredStatusBarStyle: UIStatusBarStyle {
    //        if isWhite {
    //            return .lightContent
    //        } else {
    //            return .default
    //        }
    //    }
    
    // MARK: - bind
    
    func bind() {
        self.viewModel.fetchShareInfo {[weak self] shareUrl in
            guard let self = self else { return }
            if let url = shareUrl {
                self.customNavBarView.rightButton.isEnabled = true
                self.shareModel.shareUrl = url
            }
        }
        
        self.viewModel.topInfoRelay.subscribe(onNext: { [weak self] model in
            guard let self = self else { return }
            self.headerView.model = model
            self.customTitle = "\(model.name) TOP \(model.top)"
        }).disposed(by: rx.disposeBag)
        
        self.viewModel.resultObject.subscribe(onNext: {[weak self] (action) in
            guard let self = self else { return }
            self.scrollView.mj_header?.endRefreshing()
            switch action {
            case .toast(let message):
                QToast(message: message)
                if self.viewModel.dataListRelay.value.count == 0 {
                    self.customTableView.si.closeLoading(false)
                }
            case .refresh(_):
                self.customTableView.reloadData()
                self.view.si.removeEmptyView()
            case .next:
                self.scrollView.scrollsToTop = true
            case .lost:
                if self.viewModel.dataListRelay.value.count == 0 {
                    self.view.si.reloadEmptyView(.faild)
                }
                self.view.si.reloadEmptyView(.lost)
            case .failed:
                if self.viewModel.dataListRelay.value.count == 0 {
                    self.view.si.reloadEmptyView(.faild)
                }
            default:
                break
            }
        }, onError: nil, onCompleted: nil, onDisposed: nil).disposed(by: rx.disposeBag)
        
        self.viewModel.refreshStatus.asDriver().drive(onNext: { [weak self] (status) in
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
        
        self.view.emptyView.backButton.isHidden = false
        self.view.emptyTapBlock = { [weak self] in
            guard let self = self else { return }
            self.viewModel.fetchRankList()
        }
        
        self.scrollView.si.addPullToRefresh {[weak self] in
            guard let self = self else { return }
            self.viewModel.fetchRankList()
        }
        self.customTableView.si.addInfiniteScrolling {[weak self] in
            guard let self = self else { return }
            self.viewModel.fetchRankList(true)
        }
        
        self.headerView.filterBlock = {[weak self] (sender) in
            guard let self = self else { return }
            guard let sender = sender as? UIButton else { return }
            let rect = sender.superview?.convert(sender.frame, to: self.view) ?? .zero
            self.filterPopView.ponit = CGPoint(x: rect.minX + rect.width/2, y: rect.minY + rect.height + 16)
            if let contentView = self.filterPopView.contentView as? FilterCurveDefaultSortView {
                contentView.selectIndex = self.filterSortSelectIndex
            }
            self.filterPopView.show()
        }
        
        if let contentView = self.filterPopView.contentView as? FilterCurveDefaultSortView {
            contentView.selectAccomplishBlock = {[weak self] (index)in
                guard let self = self else { return }
                self.filterPopView.dismiss()
                self.filterSortSelectIndex = index
                self.headerView.filterButton.setTitle(self.rankDetailTimeArray[index].showStrig(), for: .normal)
                self.viewModel.timeType = self.rankDetailTimeArray[index]
                self.customTableView.setContentOffset(CGPoint(x: 0, y: 1), animated: false)
                self.viewModel.fetchRankList()
            }
        }
        
        self.viewModel.fetchRankList()
        self.viewModel.fetchTopInfo()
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
    
    private lazy var viewModel: RankListViewModel = {
        let viewModel = RankListViewModel()
        return viewModel
    }()
    
    private lazy var customTableView: NewTotalRankDetailTableView = {
        let view = NewTotalRankDetailTableView(frame: .zero, style: .plain)
        view.si.tableViewDefault()
        view.separatorStyle = .none
        view.delegate = self
        view.dataSource = self
        view.backgroundColor = .clear
        view.contentInset = UIEdgeInsets.zero
        view.tableFooterView = UIView(frame: CGRect(x: 0, y: 0, width: QWidthScreen, height: QHeightBottom))
        view.register(cellWithClass: LifeRankGoodsCell.self)
        if #available(iOS 11.0, *) {
            view.contentInsetAdjustmentBehavior = .never
        }
        return view
    }()
    
    private lazy var scrollView: NewTotalRankDetailScrollView = {
        let scrollView = NewTotalRankDetailScrollView()
        scrollView.backgroundColor = .clear
        scrollView.delegate = self
        if #available(iOS 11.0, *){
            scrollView.contentInsetAdjustmentBehavior = .never
        } else {
            self.automaticallyAdjustsScrollViewInsets = false
        }
        return scrollView
    }()
    
    private lazy var containerView: UIView = {
        let view = UIView()
        view.backgroundColor = .xFAFAFA
        return view
    }()
    
    private lazy var headerView: LifeLibraryRankHeaderView = {
        let headerView = LifeLibraryRankHeaderView.init(frame: .zero)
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
        filterView.contentSize = CGSize(width: 100, height: CGFloat(rankDetailTimeArray.count*29+20))
        return filterView
    }()
    
    private lazy var rankDetailTimeArray:[RankDetailTimeType] = {
        return [RankDetailTimeType.day,
                RankDetailTimeType.week,
                RankDetailTimeType.month]
    }()
}

// MARK: - UITableViewDataSource, UITableViewDelegate

extension LifeLibraryRankVC: UITableViewDataSource, UITableViewDelegate {
    
    func numberOfSections(in tableView: UITableView) -> Int {
        return 1
    }
    
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return self.viewModel.dataListRelay.value.count
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withClass: LifeRankGoodsCell.self)
        if indexPath.row >= 3 {
            cell.tagImageView.image = nil
            if indexPath.row < 10 {
                cell.rankImageView.isHidden = false
                cell.rankTitleLabel.text = "\(indexPath.row+1)"
            }else{
                cell.rankImageView.isHidden = true
            }
        } else {
            cell.tagImageView.image = UIImage.init(named: "lift_rank_\(indexPath.row)")
            cell.rankImageView.isHidden = true
        }
        
        cell.model = self.viewModel.dataListRelay.value[indexPath.row]
        cell.addCartBlock = {[weak self] (model) in
            if let model = model as? GoodsResultModel {
                self?.showSKUSelectionView(model: model)
            }
        }
        /// 排行榜不显示运营标签
        cell.goodsContainerView.coverImageView.tagLabel.isHidden = true
        return cell
    }
    
    func tableView(_ tableView: UITableView, heightForHeaderInSection section: Int) -> CGFloat {
        return 0.01
    }
    
    func tableView(_ tableView: UITableView, viewForHeaderInSection section: Int) -> UIView? {
        return UIView()
    }
    
    func tableView(_ tableView: UITableView, heightForRowAt indexPath: IndexPath) -> CGFloat {
        return UITableView.automaticDimension
    }
    
    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        let goods = self.viewModel.dataListRelay.value[indexPath.row]
        let vcModel = GoodsLinkModel(spuType: goods.spuType, spuCode: goods.spuCode, sourcePage: "少儿馆")
        QLink.linkGoodsVC(from: vcModel)
    }
}

// MARK: - UIScrollViewDelegate

extension LifeLibraryRankVC: UIScrollViewDelegate {
    
    func scrollViewDidScroll(_ scrollView: UIScrollView) {
        let topOffset = floatViewY()
        if scrollView == self.scrollView {
            if self.canScroll == false {
                // canScroll为false时，固定contentOffset，使其不滚动。
                if !(self.customTableView.contentSize.height <= QHeightScreen - NavBarHeight - self.headerView.allFilterHeight) {
                    scrollView.contentOffset = CGPoint(x: 0, y: topOffset)
                } else {
                    if scrollView.contentOffset.y < topOffset {
                        self.scrollView.showsVerticalScrollIndicator = true
                    }
                }
            } else if scrollView.contentOffset.y >= topOffset {
                scrollView.contentOffset = CGPoint(x: 0, y: topOffset)
                self.canScroll = false
                // 滑动到顶部，通知嵌套tableView改变tableCanScroll的状态
                self.tableCanScroll = true
            }
        } else {
            if tableCanScroll == false {
                scrollView.contentOffset = CGPoint.zero
            } else if scrollView.contentOffset.y <= 0  {
                tableCanScroll = false
                // 通知ScrollView改变CanScroll的状态
                canScroll = true
            }
        }
        
        if self.scrollView.contentOffset.y < topOffset {
            self.changeNavBar(isClear: true)
        } else {
            self.changeNavBar(isClear: false)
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

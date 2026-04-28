//
//  SIWSDiscountsListVC.swift
//  SISYPHE
//
//  Created by yh on 2025/4/17.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import SiSYPHEUIKit
import JXSegmentedView
import let SiSYPHEBase.QNotification
import let SiSYPHEBase.QWidthScreen

class SIWSDiscountsListVC: SBaseViewController {
    
    private lazy var tableView: UITableView = {
        let view = UITableView(frame: .zero, style: .plain)
        view.si.tableViewDefault()
        view.separatorStyle = .none
        view.delegate = self
        view.dataSource = self
        view.backgroundColor = .clear
        view.register(cellWithClass: SIWSDiscountsListCell.self)
        if #available(iOS 11.0, *) {
            view.contentInsetAdjustmentBehavior = .never
        }
        return view
    }()
    
    private lazy var topTitles: SITextBlockSegmentedDataSource = {  //顶部标题栏数据源
        let title = SISegmentTool.generateTextBlockDarkDataSource(titleArray: [])
        title.backgroundNormalColor = UIColor.color_background_gray_1
        return title
    }()
    
    private lazy var segmentedView: JXSegmentedView = {  //线上顶部标题栏View
        let view = JXSegmentedView()
        view.backgroundColor = .clear
        view.contentEdgeInsetLeft = SISegmentTool.edgeMargin
        view.contentEdgeInsetRight = SISegmentTool.edgeMargin
        view.dataSource = self.topTitles
        view.delegate = self
        return view
    }()
    
    private lazy var rechargeView: UIScrollView = {
        let view = UIScrollView()
        view.showsVerticalScrollIndicator = false
        view.showsHorizontalScrollIndicator = false
        view.bounces = false
        return view
    }()
    
    private lazy var imageView: UIImageView = {
        let view = UIImageView()
        view.contentMode = .scaleAspectFill
        view.clipsToBounds = true
        return view
    }()
    
    /// 骨架屏
    private lazy var skeletonView: SISkeletonView = {
        let view = SISkeletonView()
        return view
    }()
    
    private var navView: SINavigationBarView?
    
    /// 定时器 Timer
    private var timer: DispatchSourceTimer?
    
    private var stationCode: String = ""
    
    let viewModel = SIWSDiscountsListViewModel()
    
    // MARK: - Lifecycle
    
    init(stationCode: String) {
        self.stationCode = stationCode
        viewModel.stationCode = stationCode
        super.init(nibName: nil, bundle: nil)
    }
    
    @MainActor required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    override func viewDidLoad() {
        super.viewDidLoad()
        view.backgroundColor = .white
        customNavBarView.isHidden = true
        viewLayout()
        bind()
    }
    
    override func viewWillAppear(_ animated: Bool) {
        super.viewWillAppear(animated)
        Tracker.track(properties: ["EventType": "View",
                                   "Page": "逛店本店优惠"])
    }
    
    // MARK: - ViewLayout
    
    private func viewLayout() {
        let navView = SINavigationBarView.add(self.view, "本店优惠")
        navView.leftButton.udpateButtonImage(UIImage.kitIcon(.arrow_left).si.imageWithTintColor(color: .color_text_icon_black_1))
        navView.navBar.titleColor = .color_text_icon_black_1
        self.navView = navView
        view.addSubview(segmentedView)
        segmentedView.snp.makeConstraints { make in
            make.top.equalTo(navView.snp.bottom).offset(SpacingMacro.spacing_s)
            make.left.right.equalToSuperview()
            make.height.equalTo(28.sfit)
        }
        
        view.addSubview(tableView)
        tableView.snp.makeConstraints { make in
            make.top.equalTo(segmentedView.snp.bottom).offset(SpacingMacro.spacing_m)
            make.left.right.bottom.equalToSuperview()
        }
        
        view.addSubview(rechargeView)
        rechargeView.snp.makeConstraints { make in
            make.top.equalTo(segmentedView.snp.bottom).offset(SpacingMacro.spacing_m)
            make.left.equalTo(SpacingMacro.spacing_s)
            make.right.equalTo(-SpacingMacro.spacing_s)
            make.bottom.equalToSuperview()
        }
        
        rechargeView.addSubview(imageView)
        let showWidth = QWidthScreen - SpacingMacro.spacing_s * 2.0 - 0.1
        imageView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
            make.width.equalTo(showWidth)
        }
        
        view.addSubview(skeletonView)
        skeletonView.snp.makeConstraints { make in
            make.top.equalTo(navView.snp.bottom)
            make.left.right.equalToSuperview()
        }
        
        tableView.isHidden = true
        rechargeView.isHidden = true
    }
    
    // MARK: - bind
    
    private func bind() {
        
        view.emptyTapBlock = { [weak self] in
            guard let self = self else { return }
            self.refresh()
        }
        
        tableView.emptyTapBlock = { [weak self] in
            guard let self = self else { return }
            self.refreshList()
        }
        
        tableView.si.addInfiniteScrolling(type: .green, footerType: .bottomTip, handler: {[weak self] in
            guard let self = self else { return }
            self.viewModel.getData()
        })
        
        tableView.si.addPullToRefresh(type: .green, handler: {[weak self] in
            guard let self = self else { return }
            self.refreshList()
        })
        
        viewModel.resultObject.subscribe(onNext: {[weak self] (action) in
            guard let self = self else { return }
            switch action {
            case .toast(let message):
                SIToast.makeToast(message, .failure)
            case .refresh(let refresh):
                self.tableView.isHidden = false
                self.rechargeView.isHidden = true
                if let refresh = refresh as? Bool, refresh == true {
                    self.tableView.setContentOffset(.zero, animated: false)
                }
                self.resume()
                self.skeletonView.isHidden = true
                self.tableView.si.reloadData(.empty)
            case .lost:
                self.tableView.isHidden = false
                self.rechargeView.isHidden = true
                self.skeletonView.isHidden = true
                self.tableView.si.reloadData(.lost)
            case .failed:
                self.tableView.isHidden = false
                self.rechargeView.isHidden = true
                self.skeletonView.isHidden = true
                self.tableView.si.reloadData(.faild)
            default:
                break
            }
        }, onError: nil, onCompleted: nil, onDisposed: nil).disposed(by: rx.disposeBag)
        
        viewModel.refreshStatus.asDriver().drive(onNext: { [weak self] status in
            guard let self = self else { return }
            self.view.si.dismissHud()
            switch status {
            case .endHeaderRefresh:
                self.tableView.si.closeLoading()
            case .endFooterRefresh:
                self.tableView.si.closeLoading()
            case .noMoreData:
                self.tableView.si.closeLoading(true, true)
            default:
                break
            }
        }).disposed(by: rx.disposeBag)
        
        ///  充值
        viewModel.imgUrlRelay.skip(1).subscribe(onNext: { [weak self] value in
            guard let `self` = self else { return }
            self.skeletonView.isHidden = true
            self.tableView.isHidden = true
            self.rechargeView.isHidden = false
            self.imageView.si.loadImagePath(path: value,
                                            type: .book,
                                            true,
                                            isAddPercentEncoding: true,
                                            .scaleAspectFill,
                                            imageCompleteBolck: { image in
                let showWidth = QWidthScreen - SpacingMacro.spacing_s * 2.0 - 0.1
                if let image = image {
                    self.imageView.snp.remakeConstraints { make in
                        make.edges.equalToSuperview()
                        make.width.equalTo(showWidth)
                        make.height.equalTo((image.size.height / image.size.width) * showWidth)
                    }
                } else {
                    self.imageView.snp.remakeConstraints { make in
                        make.edges.equalToSuperview()
                        make.width.equalTo(showWidth)
                        make.height.equalTo((SIImageType.book.placeholderImage.size.height / SIImageType.book.placeholderImage.size.width) * showWidth)
                    }
                }
            })
            
        }).disposed(by: rx.disposeBag)
        
        /// 骨架屏
        viewModel.skeletonRelay.skip(1).subscribe(onNext: { [weak self] state in
            guard let `self` = self else { return }
            self.view.si.removeEmptyView()
            if state == .netLost {
                self.view.si.reloadEmptyView(.lost)
            } else if state != .success {
                self.view.si.reloadEmptyView(.faild)
            }
            if let navView = navView {
                self.view.bringSubviewToFront(navView)
            }
        }).disposed(by: rx.disposeBag)
        
        /// hud
        viewModel.dissHudRelay.skip(1).subscribe(onNext: { [weak self] state in
            guard let `self` = self else { return }
            self.view.si.dismissHud()
        }).disposed(by: rx.disposeBag)
        
        /// 分类获取成功
        viewModel.categoryRelay.skip(1).subscribe(onNext: { [weak self] value in
            guard let `self` = self else { return }
            self.segmentedViewDidSelectTracker(self.segmentedView.selectedIndex, value[safe: self.segmentedView.selectedIndex])
            self.refreshCategory()
        }).disposed(by: rx.disposeBag)
        refresh(false)
    }
    
    // MARK: - Method
    
    override func baseLoginSucessDataRefresh() {
        super.baseLoginSucessDataRefresh()
        refreshList()
    }
    
    private func segmentedViewDidSelectTracker(_ index: Int, _ model: SIWSDiscountsCategoryModel?) {
        if let model = model, viewModel.categoryModel?.marketingCategory != model.marketingCategory {
            Tracker.track(properties: ["EventType": "Click",
                                       "Page": "逛店本店优惠",
                                       "Component": "逛店本店优惠—分类栏",
                                       "SortNo": index + 1,
                                       "EntityName": viewModel.categoryRelay.value[index].marketingCategoryName])
        }
    }
    
    /// 分类数据刷新
    private func refreshCategory() {
        let value = viewModel.categoryRelay.value
        topTitles.titles = value.map { $0.marketingCategoryName }
        var index = 0
        if let categoryModel = viewModel.categoryModel {
            index = value.firstIndex(of: categoryModel) ?? 0
        }
        segmentedView.defaultSelectedIndex = index
        segmentedView.reloadData()
    }
    
    /// 刷新所有
    private func refresh(_ showHud: Bool = true) {
        if showHud {
            view.si.addHud()
        }
        viewModel.getCategory()
    }
    
    /// 刷新列表数据
    private func refreshList() {
        view.si.addHud()
        viewModel.getData(true)
    }
    
    // MARK: - Timer
    
    /// 启用定时器
    private func resume() {
        stop()
        if viewModel.dataArray.count == 0 {
            return
        }
        createTimer()
    }
    
    /// 停止定时器
    private func stop() {
        if timer != nil {
            timer?.cancel()
            timer = nil
        }
    }
    
    /// 创建定时器
    private func createTimer() {
        // 设置定时器
        timer = DispatchSource.makeTimerSource(flags: .init(rawValue: 0), queue: DispatchQueue.global())
        timer?.schedule(wallDeadline: .now(), repeating: DispatchTimeInterval.seconds(1))
        timer?.setEventHandler { [weak self] in
            guard let self = self else { return }
            self.calculateCurrentDate()
        }
        timer?.resume()
    }
    
    /// 定时器计时事件
    private func calculateCurrentDate() {
        if viewModel.dataArray.count > 0 {
            for index in 0 ..< viewModel.dataArray.count {
                if let model = viewModel.dataArray[safe: index] {
                    model.countdown()
                    QNotification.post(name: QNotificationKey.storeShoppingActivityCountdownRefresh.name, object: nil)
                }
            }
        }
    }
    
    // MARK: - deinit
    
    deinit {
        stop()
        QNotification.removeObserver(self)
    }
}

// MARK: - UITableViewDelegate, UITableViewDataSource

extension SIWSDiscountsListVC: UITableViewDelegate, UITableViewDataSource {
    
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return viewModel.dataArray.count
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withClass: SIWSDiscountsListCell.self)
        cell.marketingCategory = viewModel.categoryModel?.marketingCategory ?? .BOOK
        cell.model = viewModel.dataArray[safe: indexPath.row]
        cell.delegate = self
        return cell
    }
    
    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        guard let model = viewModel.dataArray[safe: indexPath.row] else { return }
        Tracker.track(properties: ["EventType": "Click",
                                   "Page": "逛店本店优惠",
                                   "Component": "逛店本店优惠—活动列表卡片",
                                   "SortNo": indexPath.row + 1,
                                   "EntityType": "营销活动",
                                   "EntityName": model.activityName,
                                   "EntityCode": model.activityCode])
        let sheetView = SIWSDiscountsSheetView()
        sheetView.activityType = .CONDITION
        sheetView.model = model
        sheetView.stationCode = self.stationCode
        sheetView.show(self.view)
    }
}

// MARK: - JXSegmentedViewDelegate

extension SIWSDiscountsListVC: JXSegmentedViewDelegate {
    
    func segmentedView(_ segmentedView: JXSegmentedView, didSelectedItemAt index: Int) {
        if viewModel.categoryModel?.marketingCategory == viewModel.categoryRelay.value[index].marketingCategory {
            return
        }
        segmentedViewDidSelectTracker(index, viewModel.categoryRelay.value[index])
        viewModel.categoryModel = viewModel.categoryRelay.value[index]
        if viewModel.categoryModel?.marketingCategory == .RECHARGE_DISCOUNT {
            view.si.addHud()
            viewModel.rechargeDiscountQuery()
        } else {
            refreshList()
        }
    }
    
}

// MARK: - SIWSGoodsInfoActivityCellDelegate

extension SIWSDiscountsListVC: SIWSDiscountsListCellDelegate {
    
    /// 查看范围
    /// - Parameter model: 活动信息
    func viewRange(_ model: SIWSGoodsInfoDiscountsModel) {
        Tracker.track(properties: ["EventType": "Click",
                                   "Page": "逛店本店优惠",
                                   "Component": "逛店本店优惠—活动商品范围"])
        let vc = SIWSCommodityRngeVC()
        vc.discountsModel = model
        vc.stationCode = self.stationCode
        QLink.link(vc)
    }
    
}

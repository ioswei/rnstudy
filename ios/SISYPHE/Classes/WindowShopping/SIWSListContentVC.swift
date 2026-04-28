//
//  SIWSListContentVC.swift
//  SISYPHE
//
//  Created by yh on 2025/4/15.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import SiSYPHEUIKit
import JXSegmentedView
import protocol SiSYPHEBase.BaseCellDelegate
import class SiSYPHEBase.SIRefreshFooter

class SIWSListContentVC: SBaseViewController {
    
    var type: SIWSListType = .exclusive {
        didSet {
            if oldValue == type {
                return
            }
        }
    }
    
    private lazy var maskView: UIView = {
        let view = UIView()
        view.backgroundColor = .clear
//        view.backgroundColor = UIColor.black.withAlphaComponent(0.5)
//        view.si.addCoverBlur(.dark, 0.9)
        return view
    }()
    
    private lazy var editClassificationButton: UIButton = {
        let button = UIButton()
        button.backgroundColor = .clear
        button.setImage(UIImage.kitIcon(.hamburger).si.imageWithTintColor(color: .color_text_icon_white_2), for: .normal)
        button.addTarget(self, action: #selector(editClassificationAction), for: .touchUpInside)
        button.layer.shadowColor = UIColor(red: 0, green: 0, blue: 0, alpha: 0.2).cgColor
        button.layer.shadowOpacity = 1
        button.layer.shadowRadius = 8
        button.layer.shadowOffset = CGSize(width: -4, height: 0)
        return button
    }()
    
    private lazy var tableView: UITableView = {
        let view = UITableView(frame: .zero, style: .plain)
        view.si.tableViewDefault()
        view.separatorStyle = .none
        view.delegate = self
        view.dataSource = self
        view.backgroundColor = .clear
        view.register(cellWithClass: SIWSBaseListCell.self)
        if #available(iOS 11.0, *) {
            view.contentInsetAdjustmentBehavior = .never
        }
        return view
    }()
    
    private lazy var topTitles: SITextBlockSegmentedDataSource = {  //顶部标题栏数据源
        let title = SISegmentTool.generateTextBlockDarkDataSource(titleArray: [])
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
    
    private lazy var topView: SIWSStronglyRecoTopView = {
        let view = SIWSStronglyRecoTopView()
        view.delegate = self
        return view
    }()
    
    private lazy var keyPromotionSheetView: SIWSKeyPromotionSheetView = {
        let view = SIWSKeyPromotionSheetView()
        return view
    }()
    
    /// 骨架屏
    private lazy var skeletonView: SIWSListSkeletonView = {
        let view = SIWSListSkeletonView(frame: .zero, image: UIImage.init(named: "ws_list_skeleton"))
        return view
    }()
    
    var stationCode: String = ""

    let viewModel = SIWSListViewModel()
    
    // MARK: - Lifecycle
    
    override func viewDidLoad() {
        super.viewDidLoad()
        view.backgroundColor = .clear
        customNavBarView.isHidden = true
        viewLayout()
        bind()
        updateShowEitClassificationButton()
    }
    
    // MARK: - ViewLayout
    
    private func viewLayout() {
        view.addSubview(segmentedView)
        segmentedView.snp.makeConstraints { make in
            make.top.equalTo(SpacingMacro.spacing_xs)
            make.left.right.equalToSuperview()
            make.height.equalTo(28.sfit)
        }
        
        view.addSubview(maskView)
        maskView.snp.makeConstraints { make in
            make.top.height.equalTo(segmentedView)
            make.right.equalToSuperview()
            make.width.equalTo(48.sfit)
        }
        
        view.addSubview(editClassificationButton)
        editClassificationButton.snp.makeConstraints { make in
            make.top.height.equalTo(segmentedView)
            make.right.equalToSuperview()
            make.width.equalTo(48.sfit)
        }
        
        view.addSubview(topView)
        topView.snp.makeConstraints { make in
            make.top.equalTo(segmentedView.snp.bottom)
            make.left.right.equalToSuperview()
            make.height.equalTo(40.sfit)
        }
        
        view.addSubview(tableView)
        tableView.snp.makeConstraints { make in
            make.top.equalTo(topView.snp.bottom)
            make.left.right.bottom.equalToSuperview()
        }
        
        view.addSubview(skeletonView)
        skeletonView.snp.makeConstraints { make in
            make.top.equalTo(topView.snp.bottom)
            make.left.equalTo(SpacingMacro.spacing_s)
            make.right.equalTo(-SpacingMacro.spacing_s)
        }
        
        updateShowEitClassificationButton()
    }
    
    // MARK: - bind
    
    private func bind() {
        
        SIWindowShoppingManager.instance.collectRelay.skip(1).subscribe(onNext: { [weak self] value in
            guard let `self` = self, let value = value else { return }
            for (index, item) in self.viewModel.dataArray.enumerated() {
                if item.spuCode == value.spuCode && self.stationCode == value.staionCode {
                    item.collected = value.collect
                    self.tableView.reloadRows(at: [IndexPath(row: index, section: 0)], with: .none)
                }
            }
        }).disposed(by: rx.disposeBag)
        
        /// 排序分类
        keyPromotionSheetView.competeBlock = {[weak self] value in
            guard let self = self else { return }
            let array = self.viewModel.categoryRelay.value.filter({ !$0.categoryCode.isEmpty })
            if value == array {
                return
            }
            self.view.si.addHud()
            if let allModel = self.viewModel.categoryRelay.value.filter({ $0.categoryCode.isEmpty }).first {
                var categoryArray = [SIWSCategoryModel]()
                categoryArray.append(allModel)
                categoryArray.append(contentsOf: value)
                self.viewModel.categoryRelay.accept(categoryArray)
            }
            self.viewModel.categorySortSave()
            self.refreshCategory()
        }
        
        view.emptyTapBlock = { [weak self] in
            guard let self = self else { return }
            self.refresh()
        }
        
        tableView.emptyTapBlock = { [weak self] in
            guard let self = self else { return }
            self.refreshList()
        }
        
        tableView.si.addInfiniteScrolling(type: .white, footerType: .bottomTip, handler: {[weak self] in
            guard let self = self else { return }
            self.viewModel.getData()
        })
        
        if let footer = tableView.mj_footer as? SIRefreshFooter {
            footer.leftLineView.backgroundColor = .color_text_icon_white_3
            footer.rightLineView.backgroundColor = .color_text_icon_white_3
            footer.bottomTipLabel.textColor = .color_text_icon_white_3
        }
        
        tableView.si.addPullToRefresh(type: .white, handler: {[weak self] in
            guard let self = self else { return }
            self.refreshList()
        })
        
        viewModel.resultObject.subscribe(onNext: {[weak self] (action) in
            guard let self = self else { return }
            switch action {
            case .toast(let message):
                SIToast.makeToast(message, .failure)
            case .refresh(let refresh):
                if let refresh = refresh as? Bool, refresh == true {
                    self.tableView.setContentOffset(.zero, animated: false)
                }
                self.skeletonView.isHidden = true
                self.tableView.si.reloadData(.empty)
            case .lost:
                self.skeletonView.isHidden = true
                self.tableView.si.reloadData(.lost)
            case .failed:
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
        
        /// 骨架屏
        viewModel.skeletonRelay.skip(1).subscribe(onNext: { [weak self] state in
            guard let `self` = self else { return }
            self.view.si.removeEmptyView()
            if state == .netLost {
                self.view.si.reloadEmptyView(.lost)
            } else if state != .success {
                self.view.si.reloadEmptyView(.faild)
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
            self.segmentedViewDidSelectTracker(self.segmentedView.selectedIndex,
                                               self.viewModel.categoryRelay.value[safe: self.segmentedView.selectedIndex])
            self.updateShowEitClassificationButton()
            self.refreshCategory()
        }).disposed(by: rx.disposeBag)
        
        viewModel.type = type
        viewModel.stationCode = stationCode
        refresh(false)
    }
    
    // MARK: - Method
    
    override func baseLoginSucessDataRefresh() {
        super.baseLoginSucessDataRefresh()
        updateShowEitClassificationButton()
        refresh()
    }
   
    private func segmentedViewDidSelectTracker(_ index: Int, _ model: SIWSCategoryModel?) {
        if let model = model, viewModel.categoryModel?.categoryCode != model.categoryCode {
            Tracker.track(properties: ["EventType": "Click",
                                       "Page": type == .exclusive ? "逛店独家专享页" : "逛店主推商品页",
                                       "Component": type == .exclusive ? "逛店独家专享页—分类栏" : "逛店主推商品页—分类栏",
                                       "SortNo": index,
                                       "EntityName": model.categoryName])
        }
    }
    
    /// 更新显示排序按钮
    private func updateShowEitClassificationButton() {
        if !SiSYPHEAuth.isSignIn || viewModel.categoryRelay.value.filter({ !$0.categoryCode.isEmpty }).count == 0 {
            segmentedView.snp.remakeConstraints { make in
                make.top.equalTo(SpacingMacro.spacing_xs)
                make.left.right.equalToSuperview()
                make.height.equalTo(28.sfit)
            }
            segmentedView.contentEdgeInsetRight = SISegmentTool.edgeMargin
            maskView.isHidden = true
            editClassificationButton.isHidden = true
            return
        }
        if type == .exclusive {
            segmentedView.contentEdgeInsetRight = SISegmentTool.edgeMargin
            editClassificationButton.isHidden = true
            maskView.isHidden = true
            segmentedView.snp.remakeConstraints { make in
                make.top.equalTo(SpacingMacro.spacing_xs)
                make.left.right.equalToSuperview()
                make.height.equalTo(28.sfit)
            }
        } else {
            segmentedView.contentEdgeInsetRight = 0
            editClassificationButton.isHidden = false
            maskView.isHidden = false
            segmentedView.snp.remakeConstraints { make in
                make.top.equalTo(SpacingMacro.spacing_xs)
                make.left.equalToSuperview()
                make.right.equalTo(editClassificationButton.snp.left)
                make.height.equalTo(28.sfit)
            }
        }
    }
    
    /// 刷新所有
    private func refresh(_ showHud: Bool = true) {
        if showHud {
            view.si.addHud()
        }
        segmentedView.defaultSelectedIndex = 0
        viewModel.getCategory()
    }
    
    /// 刷新列表数据
    private func refreshList() {
        view.si.addHud()
        viewModel.getData(true)
    }
    
    /// 分类数据刷新
    private func refreshCategory() {
        let value = viewModel.categoryRelay.value
        topTitles.titles = value.map { $0.categoryName }
        var index = 0
        if let categoryModel = viewModel.categoryModel {
            index = value.firstIndex(of: categoryModel) ?? 0
        }
        segmentedView.defaultSelectedIndex = index
        segmentedView.reloadData()
    }
    
    // MARK: - Action
    
    /// 编辑分类排序
    @objc private func editClassificationAction() {
        self.keyPromotionSheetView.data = viewModel.categoryRelay.value.filter({ !$0.categoryCode.isEmpty })
        self.keyPromotionSheetView.show()
    }
}

// MARK: - UITableViewDelegate, UITableViewDataSource

extension SIWSListContentVC: UITableViewDelegate, UITableViewDataSource {
    
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return viewModel.dataArray.count
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withClass: SIWSBaseListCell.self)
        cell.model = (viewModel.dataArray[safe: indexPath.row], stationCode)
        cell.delegate = self
        return cell
    }
    
    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        guard let model = viewModel.dataArray[safe: indexPath.row] else { return }
        Tracker.track(properties: ["EventType": "Click",
                                   "Page": type == .exclusive ? "逛店独家专享页" : "逛店主推商品页",
                                   "Component": type == .exclusive ? "逛店独家专享页—商品列表卡片" : "逛店主推商品页—商品列表卡片",
                                   "SortNo": indexPath.row + 1,
                                   "EntityType": "商品SPU",
                                   "EntityName": model.title,
                                   "EntityCode": model.spuCode,
                                   "JumpType": "商品SPU",
                                   "JumpName": model.title,
                                   "JumpCode": model.spuCode])
        let vc = SIWSStronglyGoodsInfoVC()
        vc.spuCode = model.spuCode
        vc.stationCode = stationCode
        vc.sourcePage = type == .mainlyPromote ? "主推商品" : "独家推荐"
        vc.sourceComponent = type == .mainlyPromote ? "逛店主推商品页—商品列表卡片" : "逛店独家专享页—商品列表卡片"
        QLink.link(vc)
    }
}

// MARK: - JXSegmentedListContainerViewListDelegate

extension SIWSListContentVC: JXSegmentedListContainerViewListDelegate {
    func listView() -> UIView {
        return self.view
    }
}

// MARK: - JXSegmentedViewDelegate

extension SIWSListContentVC: JXSegmentedViewDelegate {
    
    func segmentedView(_ segmentedView: JXSegmentedView, didSelectedItemAt index: Int) {
        if viewModel.categoryModel?.categoryCode == viewModel.categoryRelay.value[index].categoryCode {
            return
        }
        segmentedViewDidSelectTracker(index, viewModel.categoryRelay.value[index])
        viewModel.categoryModel = viewModel.categoryRelay.value[index]
        refreshList()
    }
    
}

// MARK: - SIWSStronglyRecoTopViewDelegate 顶部条件筛选

extension SIWSListContentVC: SIWSStronglyRecoTopViewDelegate {
    
    func searchGoodsTypeChange(_ type: String?, _ sort: String?) {
        viewModel.orderField = type
        viewModel.orderDirection = sort
        refreshList()
    }
}

// MARK: - BaseCellProtocol cell

extension SIWSListContentVC: BaseCellDelegate {
    
    func action(model: Any?) {
        guard let model = model as? SIWSGoodsListModel else { return }
        if !SiSYPHEAuth.isSignIn {
            QLink.linkLogin(from: self)
            return
        }
//        self.view.si.addHud()
        SIWindowShoppingManager.collect(model.spuCode, model.collected, stationCode) { _ in
//            guard let self = self else { return }
//            self.view.si.dismissHud()
        }
    }
}

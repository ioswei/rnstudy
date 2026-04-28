//
//  GoodsCollectionVC.swift
//  SISYPHE
//
//  Created by trimaximus on 2020/12/21.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QNotification
import typealias SiSYPHEBase.Function
import JXSegmentedView
import UIKit


class GoodsCollectionVC: SBaseViewController {
    
    private var needRefresh: Bool = false
        
    var userCode: String? {
        didSet {
            self.viewModel.userCode = self.userCode
        }
    }
    
    lazy var goodsTableView = UITableView(frame: .zero, style: .plain).then { tableView in
        tableView.si.tableViewDefault()
        tableView.separatorStyle = .none
        tableView.backgroundColor = .xFAFAFA
        tableView.contentInset = UIEdgeInsets(top: 8, left: 0, bottom: QHeightBottom, right: 0)
        tableView.rowHeight = UITableView.automaticDimension
        tableView.dataSource = self
        tableView.delegate = self
        tableView.register(cellWithClass: QMineCollectionProductCell.self)
        tableView.accessibilityValue = kContentListValue
    }
    
    let viewModel = GoodsCollectionViewModel()
    
    override func viewDidLoad() {
        super.viewDidLoad()
        viewLayout()
        bind()
        NotificationCenter.default.addObserver(self,
                                               selector: #selector(updateGoodsList(_:)),
                                               name: QNotificationKey.collectionGoodsEvent.name,
                                               object: nil)
    }
    
    override func viewWillAppear(_ animated: Bool) {
        super.viewWillAppear(animated)
        if needRefresh {
            var indexArray = [IndexPath]()
            var itemArray = [GoodsResultModel]()
            for index in 0 ..< viewModel.goodsList.count {
                let item = viewModel.goodsList[index]
                if item.isCollection == true {
                    itemArray.append(item)
                } else {
                    indexArray.append(IndexPath(row: index, section: 0))
                }
            }
            viewModel.goodsList = itemArray
            if indexArray.count != 0 {
                goodsTableView.deleteRows(at: indexArray, with: .automatic)
            }
            
            needRefresh = false
        }
    }
    
    private func viewLayout() {
        isHiddenCustomNavBarView = true
        view.addSubview(goodsTableView)
        goodsTableView.snp.makeConstraints { maker in
            maker.edges.equalToSuperview()
        }
    }
    
    private func bind() {
        SIWindowShoppingManager.instance.collectRelay.skip(1).subscribe(onNext: { [weak self] value in
            guard let `self` = self, let value = value else { return }
            for item in self.viewModel.goodsList {
                if item.spuCode == value.spuCode && item.stationCode == value.staionCode {
                    item.isCollection = value.collect
                    self.needRefresh = true
                }
            }
        }).disposed(by: rx.disposeBag)
        
        goodsTableView.si.addPullToRefresh { [weak self] in
            self?.viewModel.loadCollectedGoodsList(refresh: true, showsLoading: false)
        }
        
        goodsTableView.si.addInfiniteScrolling { [weak self] in
            self?.viewModel.loadCollectedGoodsList()
        }
        
        goodsTableView.emptyView.emptyTapBlock = { [weak self] in
            self?.viewModel.loadCollectedGoodsList(refresh: true, showsLoading: true)
        }
        
        viewModel.resultObject.subscribe(onNext: { [weak self] action in
            guard let self = self else { return }
            switch action {
            case let .next(sender):
                let allow = (sender as? Bool) ?? true
                self.goodsTableView.accessibilityValue = allow ? kContentListValue : kPersonPageAuthValue
                self.goodsTableView.si.reloadDataWithStyle()
            case .failed:
                self.goodsTableView.si.reloadDataWithStyle(.faild)
            default:
                break
            }
        }).disposed(by: rx.disposeBag)
        
        viewModel.refreshObject.subscribe(onNext: { [weak self] index in
            guard let self = self, let row = index as? Int else { return }
            self.viewModel.goodsList.remove(at: row)
            self.goodsTableView.deleteRows(at: [IndexPath(row: row, section: 0)], with: .automatic)
            if self.viewModel.goodsList.count <= 0 {
                self.viewModel.loadCollectedGoodsList(refresh: true, showsLoading: false)
            }
        }).disposed(by: rx.disposeBag)
        
        viewModel.refreshStatus.asDriver().drive(onNext: { [weak self] status in
            guard let self = self else { return }
            switch status {
            case .endHeaderRefresh:
                self.goodsTableView.si.closeLoading()
            case .endFooterRefresh:
                self.goodsTableView.si.closeLoading()
            case .noMoreData:
                self.goodsTableView.si.closeLoading(true, false)
            default:
                break
            }
        }).disposed(by: rx.disposeBag)
        
        refresh()
    }
    
    private func refresh() {
        viewModel.loadCollectedGoodsList(refresh: true, showsLoading: true)
    }
    
    @objc private func updateGoodsList(_ notification: Notification) {
        guard let object = notification.object as? [String: Any] else {
            return
        }
        let spuCode = object["spuCode"] as? String
        let isCollection = object["isCollection"] as? Bool
        
        for item in viewModel.goodsList {
            if item.spuCode == spuCode {
                item.isCollection = isCollection ?? true
            }
        }
        needRefresh = true
    }
    
    private func showSKUSelectionView(_ model: GoodsResultModel) {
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
}

extension GoodsCollectionVC: UITableViewDataSource, UITableViewDelegate {
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return viewModel.goodsList.count
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withClass: QMineCollectionProductCell.self, for: indexPath)
        let model = viewModel.goodsList[indexPath.row]
        cell.userCode = self.userCode
        cell.config(model: model)
        cell.addCartFunction = { [weak self] goodsModel in
            if let goods = goodsModel as? GoodsResultModel {
                self?.showSKUSelectionView(goods)
            }
        }
        return cell
    }
    
    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        let model = viewModel.goodsList[indexPath.row]
        if let stationCode = model.stationCode, !stationCode.isEmpty {
            let vc = SIWSStronglyGoodsInfoVC()
            vc.stationCode = stationCode
            vc.spuCode = model.spuCode
            vc.sourcePage = "我的收藏"
            QLink.link(vc)
        } else {
            let vcModel = GoodsLinkModel(spuType: model.spuType, spuCode: model.spuCode, sourcePage: "我的收藏页")
            QLink.linkGoodsVC(from: vcModel)
        }
    }
    
    func tableView(_ tableView: UITableView, canEditRowAt indexPath: IndexPath) -> Bool {
        if let code = userCode, !code.isEmpty {
            return code == (SiSYPHEAuth.userModel?.userCode ?? "")
        }
        return true
    }
    
    func tableView(_ tableView: UITableView, commit editingStyle: UITableViewCell.EditingStyle, forRowAt indexPath: IndexPath) {
        if editingStyle == .delete {
            let model = viewModel.goodsList[indexPath.row]
            if let stationCode = model.stationCode, !stationCode.isEmpty {
                viewModel.deleteWSGoods(at: indexPath.row)
            } else {
                viewModel.deleteGoods(at: indexPath.row)
            }
        }
    }
    
    func tableView(_ tableView: UITableView, trailingSwipeActionsConfigurationForRowAt indexPath: IndexPath) -> UISwipeActionsConfiguration? {
        let action = UIContextualAction(style: .normal, title: "取消\n收藏") {
            action, view, completionHandler in
            tableView.dataSource?.tableView?(tableView, commit: .delete, forRowAt: indexPath)
        }
        action.backgroundColor = .xE91331
        let configuration = UISwipeActionsConfiguration(actions: [action])
        return configuration
    }
    
    func tableView(_ tableView: UITableView, willDisplay cell: UITableViewCell, forRowAt indexPath: IndexPath) {
        // 曝光埋点
        let model = viewModel.goodsList[indexPath.row]
        let parameters: [String: Any] = ["index": indexPath.row, "spuCode": model.spuCode]
        Tracker.track(event: SysAnalyticsExposureName.explodCollectionGoodsList.rawValue, properties: parameters)
    }
}

extension GoodsCollectionVC: JXSegmentedListContainerViewListDelegate {
    func listView() -> UIView {
        return view
    }
}

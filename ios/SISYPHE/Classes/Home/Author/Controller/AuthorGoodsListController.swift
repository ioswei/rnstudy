//
//  AuthorGoodsListController.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/9/3.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import class RxRelay.BehaviorRelay
import class RxSwift.Observable
import protocol RxSwift.ReactiveCompatible
import protocol SiSYPHEBase.BaseCellDelegate
import var SiSYPHEBase.NavBarHeight
import class SiSYPHEBase.BaseCell
import let SiSYPHEBase.QNotification

import UIKit



class AuthorGoodsListController: SBaseViewController {
    var authorModel: AuthorModel?
    private let viewModel: AuthorViewModel = AuthorViewModel()
    private let sortGoodsType = BehaviorRelay<SortType>(value: .normal)
    override func viewDidLoad() {
        super.viewDidLoad()
        self.viewLayout()
        self.bind()
        self.fetchData()
    }
    // MARK: -   func
    func viewLayout() {
        self.customNavBarView.setCartCount(CartCountRefreshManager.instance.cartCountVariable.value)
        self.pageViewName = "作者商品列表页"
        self.view.backgroundColor = .xFAFAFA
        self.view.addSubview(self.headerView)
        self.headerView.snp.makeConstraints { (maker) in
            maker.top.equalTo(NavBarHeight)
            maker.left.right.equalToSuperview()
            maker.height.equalTo(52)
        }
        self.headerView.addSubview(self.sortView)
        self.sortView.snp.remakeConstraints { (maker) in
            maker.edges.equalToSuperview()
        }
        self.view.addSubview(self.tableView)
        self.tableView.snp.makeConstraints { (maker) in
            maker.leading.trailing.bottom.equalToSuperview()
            maker.top.equalTo(self.headerView.snp.bottom)
            maker.width.equalToSuperview()
        }
        self.customTitle = "\(self.authorModel?.authorName ?? "")的作品"
        self.customNavBarView.barRightStyle = .iconCart
    }
    
    func bind() {
        self.viewModel.dataGoodsListVariable.asDriver().drive(onNext: { [weak self](_) in
            guard let self = self else { return }
            self.tableView.si.reloadDataWithStyle()
        }).disposed(by: rx.disposeBag)
        
        self.tableView.si.addPullToRefresh { [weak self] in
            guard let self = self else { return }
            self.fetchData()
        }
        self.tableView.si.addInfiniteScrolling { [weak self] in
            guard let self = self else { return }
            self.fetchData(isRefresh: false)
        }
        
        self.viewModel.refreshStatus.asObservable().subscribe(
            onNext: { [weak self] (status) in
                switch status {
                case .endHeaderRefresh:
                    self?.tableView.si.closeLoading()
                    self?.tableView.si.closeLoading(false, false)
                    self?.tableViewFooterView.isHidden = true
                    DispatchQueue.main.async {
                        self?.tableView.safeScrollToRow(at: IndexPath.init(item: 0, section: 0), at: .top, animated: false)
                    }
                case .endFooterRefresh:
                    self?.tableView.si.closeLoading()
                case .noMoreData:
                    self?.tableView.si.closeLoading(true, false)
                    self?.tableViewFooterView.isHidden = false
                default:
                    break
                }}).disposed(by: rx.disposeBag)
        
        //        self.viewModel.resultObject.subscribe(onNext: { [weak self] (action) in
        //            guard let self = self else { return }
        //            switch action {
        //            case .refresh(let sender):
        //                if let count = sender as? Int {
        //                    self.customNavBarView.setCartCount(count)
        //                }
        //            default:
        //                break
        //            }
        //        }).disposed(by: self.rx.disposeBag)
        
        CartCountRefreshManager.instance.cartCountVariable.subscribe(onNext: { [weak self] count in
            guard let self = self else { return }
            self.customNavBarView.setCartCount(count)
        }).disposed(by: self.rx.disposeBag)
        
        self.sortView.sortType.asObservable().bind(to: self.sortGoodsType).disposed(by: self.rx.disposeBag)
        self.sortGoodsType.skip(1).subscribe(onNext: { [weak self] _ in
            self?.fetchData()
        }).disposed(by: self.rx.disposeBag)
        
        //        QNotification.addObserver(forName: QNotificationKey.cartFresh.name, object: nil,queue: OperationQueue.main) { [weak self] _ in
        //            self?.viewModel.fetchShoppingCartSum()
        //        }
    }
    
    func fetchData(isRefresh: Bool = true) {
        self.viewModel.fetchAuthorByGoods(authorCode: self.authorModel?.authorCode ?? "",
                                          firstPage: isRefresh,
                                          sortType: self.sortGoodsType.value)
    }
    
    override func rightAction() {
        if QLink.hasJumpLogin() {
            self.navigationController?.pushViewController(CartVC(), animated: true)
        }
    }
    
    // MARK: -   lazy var
    lazy var headerView = UIView().then { (view) in
        view.backgroundColor = .xFAFAFA
    }
    lazy var sortView = ResultGoodsSortView()
    lazy var tableViewFooterView: UIView = {
        let footerView = UIView.tableViewFooterView()
        footerView.isHidden = true
        return footerView
    }()
    lazy var tableView = UITableView().then { (tableView) in
        tableView.si.tableViewDefault()
        tableView.separatorStyle = .none
        tableView.backgroundColor = .xFAFAFA
        tableView.accessibilityValue = kContentListValue
        tableView.register(cellWithClass: AuthorGoodsCell.self)
        tableView.si.addDelegate(self)
        tableView.tableFooterView = self.tableViewFooterView
    }
}

extension AuthorGoodsListController: UITableViewDataSource, UITableViewDelegate {
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return self.viewModel.dataGoodsListVariable.value.list?.count ?? 0
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withClass: AuthorGoodsCell.self)
        cell.isDetail = false
        cell.delegate = self
        guard let model = self.viewModel.dataGoodsListVariable.value.list?[indexPath.row] else { return cell}
        cell.authorCode = self.authorModel?.authorCode ?? ""
        cell.model = model
        return cell
    }
    
    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        guard let goodsModel = self.viewModel.dataGoodsListVariable.value.list?[indexPath.row] else { return }
        
        
        let vcModel = GoodsLinkModel(spuType: goodsModel.spuType, spuCode: goodsModel.spuCode, sourcePage: "作者商品列表页")
        QLink.linkGoodsVC(from: vcModel)
        
    }
}

extension AuthorGoodsListController: BaseCellDelegate {
    func action(model: Any?) {
        if let goodsModel = model as? AuthorGoodsModel {
            if QLink.hasJumpLogin() {
                self.showSKUSelectionView(model: goodsModel)
            }
            
            if let firstIndex = self.viewModel.dataGoodsListVariable.value.list?.firstIndex(of: goodsModel) {
                let params = ["index": "\(firstIndex)", "spuCode": goodsModel.spuCode]
                Tracker.track(event: SysAnalyticsCulturalActivitiesEventName.xxwriter_detail_goods_cart.rawValue, properties: params)
            }
        }
    }
    
    private func showSKUSelectionView(model: AuthorGoodsModel) {
        if model.spuStatus == 1 {
            QToast(message: "商品已下架")
            return
        }
        //        if let lifeModel = model.lifeModel {
        //            SKUComponent.show(from: nil, lifeModel: lifeModel, actionStyle: .cart)
        //        } else {
        //            SKUComponent.show(from: nil, spuCode: model.spuCode, actionStyle: .cart, lifeModelLoaded: { loadLifeModel in
        //                model.lifeModel = loadLifeModel
        //            })
        //        }
        let snapshotModel = SKUInfoModel()
        snapshotModel.spuName = model.spuName
        snapshotModel.imgUrl = model.appImgUrl ?? ""
        snapshotModel.salePrice = "\(model.price)"
        snapshotModel.authorName = model.authorName
        snapshotModel.pressName = model.pressName ?? ""
        snapshotModel.spuType = model.spuType
        SKUSheet.show(spuCode: model.spuCode,
                      usageChannel: .CART,
                      snapshotModel: snapshotModel)
    }
}

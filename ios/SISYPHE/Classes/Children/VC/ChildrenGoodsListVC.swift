//
//  ChildrenGoodsListVC.swift
//  SISYPHE
//
//  Created by sy.best on 2022/11/7.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import class RxSwift.Observable
import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QNotification
import let SiSYPHEBase.QWidthScreen
import SiSYPHEUrlRoutes
import UIKit
import SnapKit



class ChildrenGoodsListVC: SBaseViewController {
    var ageTagCode: String = ""
    var categoryCode:String = ""
    var floorTitle:String = ""
    var viewModel = ChildrenViewModel()
    var isOpen = false // 是否展开
    var categoryList: [ChildrenCategoryModel] = [ChildrenCategoryModel]() {
        didSet {
            let group = DispatchGroup()
            self.categoryList.forEach { model in
                group.enter()
                self.viewModel.queryChildrenTopicTag(ageTagCode: self.ageTagCode,
                                                     childTopicCategoryCode: model.categoryCode) { (list) in
                    model.childList = list
                    group.leave()
                }
            }
            group.notify(queue: DispatchQueue.main, execute: { [weak self] in
                guard let self = self else { return  }
                self.childrenSelectMenu.categroyHandyTuple = (self.categoryList, self.categoryCode)
                self.selectedThemeButton.title = self.childrenSelectMenu.fetchContentTitle()
                self.customNavBarView.title = self.floorTitle.isEmpty ?  self.childrenSelectMenu.lastTitle : self.floorTitle
            })
        }
    }
    override func viewDidLoad() {
        super.viewDidLoad()
        self.viewLayout()
        self.bind()
    }
    
    override func rightAction() {
        routeToURL(URLPathMap.routeOrderShoppingCart)
    }
    
    func viewLayout() {
        self.view.backgroundColor = .xFAFAFA
        self.customNavBarView.barRightStyle = .iconCart
        self.customNavBarView.setCartCount(CartCountRefreshManager.instance.cartCountVariable.value)
        var selectedThemeHeight: CGFloat = 30
        if !floorTitle.isEmpty {
            selectedThemeHeight = 0
            self.selectedThemeButton.isHidden = true
        }
        self.view.addSubviews([self.selectedThemeButton, self.childrenSelectMenu, self.headerView])
        self.selectedThemeButton.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.top.equalTo(customNavBarView.snp.bottom)
            make.height.equalTo(selectedThemeHeight)
        }
        self.childrenSelectMenu.frame = CGRect(x: 0, y: customNavBarView.bottom + selectedThemeHeight, width: QWidthScreen, height: kTableMenuHeight)
        self.childrenSelectMenu.alpha = 0
        
        self.headerView.snp.makeConstraints { (maker) in
            maker.top.equalTo(self.childrenSelectMenu.top)
            maker.leading.trailing.equalToSuperview()
            maker.height.equalTo(50)
        }
        
        self.headerView.addSubview(self.sortView)
        self.sortView.snp.makeConstraints { (maker) in
            maker.edges.equalToSuperview()
        }
        
        self.view.addSubview(self.customTableView)
        self.customTableView.snp.makeConstraints { (maker) in
            maker.leading.trailing.bottom.equalToSuperview()
            maker.top.equalTo(self.headerView.snp.bottom)
            maker.width.equalToSuperview()
        }
        
        if self.isOpen {
            self.selectedThemeButton.isSelected = true
            self.childrenSelectMenu.showTable(false)
            self.updateLayout(animation: false)
        }
    }
    
    func bind() {
        self.viewModel.childTopicTagCode = self.categoryCode
        self.viewModel.ageTagCode = self.ageTagCode
        self.viewModel.queryChildrenCategory { [weak self] (list) in
            self?.categoryList = list
        }
        self.selectedThemeButton.rx.tap.subscribe(onNext: { [weak self] in
            guard let self = self else { return }
            self.selectedThemeButton.isSelected = !self.selectedThemeButton.isSelected
            if self.selectedThemeButton.isSelected {
                self.show()
            } else {
                self.dissmiss()
            }
        }).disposed(by: rx.disposeBag)
        
        self.childrenSelectMenu.selectedBlcok = {[weak self] categoryModel in
            guard let self = self else { return }
            self.selectedThemeButton.title = self.childrenSelectMenu.fetchContentTitle()
            self.viewModel.childTopicTagCode = categoryModel.categoryCode
            self.customNavBarView.title = self.floorTitle.isEmpty ?  self.childrenSelectMenu.lastTitle : self.floorTitle
            self.viewModel.loadGoodsList(refresh: true)
        }
        
        self.viewModel.goodsListVariable.asDriver().drive(onNext: { [weak self](model) in
            guard let self = self else { return }
            DispatchQueue.main.async {
                self.customTableView.si.reloadDataWithStyle()
                DispatchQueue.main.async {
                    if model.pageNum == 1 {
                        self.customTableView.safeScrollToRow(at: IndexPath.init(item: 0, section: 0), at: .top, animated: false)
                    }
                }
            }
        }).disposed(by: rx.disposeBag)
        
        self.customTableView.si.addInfiniteScrolling { [weak self] in
            self?.viewModel.loadGoodsList(refresh: false)
        }
        
        self.customTableView.si.addPullToRefresh { [weak self] in
            self?.viewModel.loadGoodsList(refresh: true)
        }
        
        self.viewModel.refreshStatus.asDriver().drive(onNext: { [weak self] status in
            switch status {
            case .endHeaderRefresh:
                self?.customTableView.mj_header?.endRefreshing()
                self?.customTableView.mj_footer?.resetNoMoreData()
            case .endFooterRefresh:
                DispatchQueue.main.asyncAfter(deadline: .now()+0.04) {
                    self?.customTableView.mj_footer?.endRefreshing()
                }
            case .noMoreData:
                self?.customTableView.mj_footer?.endRefreshingWithNoMoreData()
            default:
                break
            }
        }).disposed(by: self.rx.disposeBag)
        
        CartCountRefreshManager.instance.cartCountVariable.subscribe(onNext: { [weak self] count in
            guard let self = self else { return }
            self.customNavBarView.setCartCount(count)
        }).disposed(by: self.rx.disposeBag)
        
        self.sortView.sortType.asObservable().bind(to: self.viewModel.sortType).disposed(by: self.rx.disposeBag)
        self.viewModel.sortType.asObservable().subscribe(onNext: { (_) in
            self.viewModel.loadGoodsList(refresh: true)
        }).disposed(by: self.rx.disposeBag)
        
        self.viewModel.toastObject.subscribe(onNext: { (msg) in
            QToast(message: msg)
        }).disposed(by: self.rx.disposeBag)
        
    }
    
    func showSKUSelectionView(at indexPath: IndexPath) {
        guard let model = self.viewModel.goodsListVariable.value.list?[indexPath.item] else {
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
    
    @objc func dissmissMenu() {
        if self.selectedThemeButton.isSelected {
            self.selectedThemeButton.isSelected = false
            self.dissmiss()
        }
    }
    
    func show() {
        self.childrenSelectMenu.showTable()
        self.updateLayout()
    }
    
    func dissmiss() {
        self.childrenSelectMenu.dismissTable()
        self.updateLayout()
    }
    
    func updateLayout(animation: Bool = true) {
        self.headerView.snp.updateConstraints { make in
            make.top.equalTo(self.childrenSelectMenu.bottom)
        }
        UIView.animate(withDuration: (animation ? 0.25: 0)) {
            self.view.layoutIfNeeded()
        }
    }
    
    lazy var headerView = UIView().then { (view) in
        view.backgroundColor = .xFAFAFA
    }
    
    // MARK: Properties
    lazy var sortView = ResultGoodsSortView()
    lazy var selectedThemeButton = SelectedThemeButton().then { view in
        view.isChildCategory = true
        view.backgroundColor = .white
    }
    lazy var childrenSelectMenu = ChildrenSelectMenu()
    lazy var customTableView: UITableView = {
        let tableView = UITableView()
        tableView.delegate = self
        tableView.dataSource = self
        tableView.separatorStyle = .none
        tableView.si.tableViewDefault(true)
        tableView.backgroundColor = .clear
        tableView.showsVerticalScrollIndicator = false
        tableView.register(cellWithClass: ChildrenGoodsCell.self)
        tableView.estimatedRowHeight = 135
        tableView.accessibilityValue = kContentListValue
        tableView.empty_verticalOffset = -10
        tableView.backgroundColor = .xFAFAFA
        return tableView
    }()
    
}
extension ChildrenGoodsListVC: UITableViewDelegate,UITableViewDataSource {
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return self.viewModel.goodsListVariable.value.list?.count ?? 0
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withClass: ChildrenGoodsCell.self)
        if let model = self.viewModel.goodsListVariable.value.list?[indexPath.item] {
            cell.model = model
            cell.cartClosure = { [weak self] actionCell in
                if QLink.hasJumpLogin() {
                    guard let `self` = self,
                          let actionIndexPath = self.customTableView.indexPath(
                            for: actionCell
                          )
                    else { return }
                    self.showSKUSelectionView(at: actionIndexPath)
                }
            }
        }
        return cell
    }
    
    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        guard let item = self.viewModel.goodsListVariable.value.list?[indexPath.item] else { return }
        let model = GoodsLinkModel(spuType: item.spuType, spuCode: item.spuCode)
        
        QLink.linkGoodsVC(from: model)
    }
    
    func scrollViewDidScroll(_ scrollView: UIScrollView) {
        if self.selectedThemeButton.isSelected {
            self.selectedThemeButton.isSelected = false
            self.dissmiss()
        }
    }
}

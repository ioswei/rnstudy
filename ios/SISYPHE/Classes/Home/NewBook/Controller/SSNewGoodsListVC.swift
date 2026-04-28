//
//  SSNewGoodsListVC.swift
//  SISYPHE
//
//  Created by blank on 2023/6/14.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QHeightScreen
import UIKit


class SSNewGoodsListVC: SBaseViewController {
    fileprivate var viewModel: SSNewGoodsListViewModel = SSNewGoodsListViewModel()
    
    var categorys: [SSNBookModel] = []
    
    var categoryType: SSNewGoodsRootVCType = SSNewGoodsRootVCType.book {
        didSet {
            viewModel.categoryType = categoryType
            switch categoryType {
            case .book:
                customTitle = "图书人气新品"
            case .lifeGoods:
                customTitle = "文创人气新品"
            case .children:
                customTitle = "少儿人气新品"
            }
        }
    }
    
    var frontCategoryCode = "" {
        didSet {
            viewModel.frontCategoryCode = frontCategoryCode
        }
    }
    
    var selectIndex = 0
    
    override func viewDidLoad() {
        super.viewDidLoad()
        
        // Do any additional setup after loading the view.
        setupUI()
        bind()
    }
    
    private func setupUI() {
        view.backgroundColor = .white
        customNavBarView.barRightStyle = .iconCart
        customNavBarView.backgroundColor = .clear
        customNavBarView.setCartCount(CartCountRefreshManager.instance.cartCountVariable.value)
        
        view.addSubview(topView)
        view.addSubview(customTableView)
        
        topView.snp.makeConstraints { make in
            make.top.equalTo(customNavBarView.snp.bottom)
            make.left.right.equalToSuperview()
        }
        
        customTableView.snp.makeConstraints { make in
            make.top.equalTo(topView.snp.bottom)
            make.left.right.bottom.equalToSuperview()
        }
        
        topView.cateNames = categorys
        topView.setupSelIndex(index: selectIndex)
        
        topView.selCategroyIndex = { [weak self] index in
            guard let self = self else { return }
            self.selectIndex = index
            self.viewModel.frontCategoryCode = self.categorys[index].frontCategoryCode
            self.viewModel.loadList()
        }
        customTableView.si.addPullToRefresh { [weak self] in
            guard let self = self else { return }
            self.viewModel.loadList()
        }
        customTableView.si.addInfiniteScrolling { [weak self] in
            guard let self = self else { return }
            self.viewModel.loadList(true)
        }
    }
    
    private func bind() {
        
        CartCountRefreshManager.instance.cartCountVariable.subscribe(onNext: { [weak self] count in
            guard let self = self else { return }
            self.customNavBarView.setCartCount(count)
        }).disposed(by: self.rx.disposeBag)
        
        viewModel.dataList.asDriver().skip(1).drive(onNext: { [weak self] _ in
            guard let self = self else { return }
            self.customTableView.si.reloadDataWithStyle()
        }).disposed(by: rx.disposeBag)
        
        viewModel.resultObject.subscribe(onNext: { [weak self] action in
            self?.customTableView.mj_header?.endRefreshing()
            switch action {
            case let .toast(message):
                QToast(message: message)
                if self?.viewModel.dataList.value.count == 0 {
                    self?.customTableView.si.closeLoading(false)
                }
            case let .refresh(result):
                if let more = result as? Bool {
                    self?.customTableView.si.closeLoading(more)
                } else {
                    self?.viewModel.loadList()
                }
            case .next:
                self?.scrollToTop()
            default:
                break
            }
        }, onError: nil, onCompleted: nil, onDisposed: nil).disposed(by: rx.disposeBag)
        
        viewModel.refreshStatus.asDriver().drive(onNext: { [weak self] status in
            switch status {
            case .noMoreData:
                self?.customTableView.mj_footer?.endRefreshingWithNoMoreData()
            case .endHeaderRefresh:
                self?.customTableView.mj_header?.endRefreshing()
            case .endFooterRefresh:
                self?.customTableView.mj_footer?.endRefreshing()
            default:
                self?.customTableView.mj_footer?.resetNoMoreData()
                break
            }
        }).disposed(by: rx.disposeBag)
        viewModel.loadList()
    }
    
    fileprivate func scrollToTop() {
        customTableView.safeScrollToRow(at: IndexPath(row: 0, section: 0), at: .top, animated: false)
    }
    
    fileprivate func showSKUSelectionView(at indexPath: IndexPath) {
        let model = viewModel.dataList.value[indexPath.item]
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
    
    private lazy var topView: SSNewGoodsCategroyView = {
        let view = SSNewGoodsCategroyView(frame: .zero)
        return view
    }()
    
    private lazy var customTableView: UITableView = {
        let view = UITableView(frame: .zero, style: .plain)
        view.si.tableViewDefault()
        view.separatorStyle = .none
        view.delegate = self
        view.dataSource = self
        view.backgroundColor = .white
        view.contentInset = UIEdgeInsets(top: 2, left: 0, bottom: QHeightBottom, right: 0)
        view.register(cellWithClass: SSNewGoodsListCell.self)
        view.accessibilityValue = kContentListValue
        return view
    }()
}

// MARK: - UITableViewDataSource, UITableViewDelegate

extension SSNewGoodsListVC: UITableViewDataSource, UITableViewDelegate {
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return viewModel.dataList.value.count
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withClass: SSNewGoodsListCell.self)
        cell.containerView.config(model: viewModel.dataList.value[indexPath.row])
        cell.cartClosure = { [weak self] in
            guard let self = self else { return }
            if !SiSYPHEAuth.isSignIn {
                QLink.linkLogin()
                return
            }
            self.showSKUSelectionView(at: indexPath)
        }
        return cell
    }
    
    //
    //    func tableView(_ tableView: UITableView, heightForHeaderInSection section: Int) -> CGFloat {
    //
    //    }
    //
    //    func tableView(_ tableView: UITableView, viewForHeaderInSection section: Int) -> UIView? {
    //
    //    }
    //
    //    func tableView(_ tableView: UITableView, heightForFooterInSection section: Int) -> CGFloat {
    //
    //    }
    //
    //    func tableView(_ tableView: UITableView, viewForFooterInSection section: Int) -> UIView? {
    //
    //    }
    
    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        let item = viewModel.dataList.value[indexPath.row]
        let vcModel = GoodsLinkModel(spuType: item.spuType, spuCode: item.spuCode, sourcePage: "首页新品速递")
        QLink.linkGoodsVC(from: vcModel)
    }
}

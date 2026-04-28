//
//  MyAfterOrderOfflineListVC.swift
//  SISYPHE
//
//  Created by blank on 2023/2/24.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QHeightBottom
import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QNotification
import let SiSYPHEBase.QWidthScreen
import Differentiator
import UIKit
import JXSegmentedView


/// 线下售后列表
class MyAfterOrderOfflineListVC: SBaseViewController {
    
    var orderCode = "" {
        didSet {
            self.viewModel.orderCode = orderCode
        }
    }
    
    override func viewDidLoad() {
        super.viewDidLoad()

        // Do any additional setup after loading the view.
        setUpUI()
        bind()
        QNotification.addObserver(self, selector: #selector(refresh), name: QNotificationKey.afterOfflineOperationRefresh.name, object: nil)
    }
    
    private func setUpUI() {
        self.isHiddenCustomNavBarView = self.orderCode.isEmpty ? true : false
        self.customTitle = "退换/售后"
        self.view.addSubview(self.customTableView)
        self.customTableView.snp.makeConstraints { (make) in
            make.edges.equalTo(UIEdgeInsets(top: !self.orderCode.isEmpty ? NavBarHeight : 0, left: 0, bottom: 0, right: 0))
        }
        
        self.customTableView.si.addPullToRefresh {[weak self] in
            guard let self = self else { return }
            self.viewModel.loadAfterOrderOfflineList()
        }
        self.customTableView.si.addInfiniteScrolling {[weak self] in
            guard let self = self else { return }
            self.viewModel.loadAfterOrderOfflineList(true)
        }
        self.customTableView.emptyTapBlock = {[weak self] in
            guard let self = self else { return }
            self.viewModel.loadAfterOrderOfflineList()
        }
   }

    private func bind() {
        self.viewModel.dataList.asDriver().skip(1).drive(onNext: { [weak self](_) in
            guard let self = self else { return }
            self.customTableView.si.reloadData(.empty, R.image.no_shopOrderList(), "您还没有相关订单")
        }).disposed(by: rx.disposeBag)
                
        self.viewModel.resultObject.subscribe(onNext: {[weak self] (action) in
            self?.customTableView.mj_header?.endRefreshing()
            switch action {
            case .toast(let message):
                QToast(message: message)
                if self?.viewModel.dataList.value.count == 0 {
                    self?.customTableView.si.closeLoading(false)
                }
            case .refresh(let result):
                if let more = result as? Bool {
                    self?.customTableView.si.closeLoading(more)
                } else {
                    self?.viewModel.loadAfterOrderOfflineList()
                }
            case .next:
                self?.scrollToOrderTop()
            case .failed:
                self?.customTableView.si.reloadData(.faild)
            case .lost:
                self?.customTableView.si.reloadData(.lost)
            default:
                break
            }
        }, onError: nil, onCompleted: nil, onDisposed: nil).disposed(by: rx.disposeBag)
        
        self.viewModel.refreshStatus.asDriver().drive(onNext: { [weak self] (status) in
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
        }).disposed(by: self.rx.disposeBag)
        
        self.viewModel.loadAfterOrderOfflineList()
   }
    
    @objc func refresh() {
        
    }
    
    deinit {
        QNotification.removeObserver(self)
    }
    
    // MARK: - private func

    private func scrollToOrderTop() {
        customTableView.safeScrollToRow(at: IndexPath(row: 0, section: 0), at: .top, animated: false)
    }
    
    // MARK: - lazy

    private lazy var viewModel: MyAfterOrderOfflineListViewModel = {
        let viewModel = MyAfterOrderOfflineListViewModel()
         return viewModel
    }()
    
     private lazy var customTableView: UITableView = {
         let view = UITableView(frame: .zero, style: .grouped)
         view.si.tableViewDefault()
         view.separatorStyle = .none
         view.delegate = self
         view.dataSource = self
         view.backgroundColor = .xFAFAFA
         view.contentInset = UIEdgeInsets.zero
         view.tableFooterView = UIView(frame: CGRect(x: 0, y: 0, width: QWidthScreen, height: QHeightBottom))
         
         view.register(cellWithClass: MyAfterOrderOfflineNoCell.self)
         view.register(cellWithClass: MyAfterOrderOfflineStatusCell.self)
         view.register(cellWithClass: MyAfterOrderOfflinePriceCell.self)
         view.register(cellWithClass: MyAfterOrderOfflineMainCell.self)
         view.register(cellWithClass: QAfterDetailSegmentTitleCell.self)
         
          return view
     }()

}

extension MyAfterOrderOfflineListVC: UITableViewDataSource, UITableViewDelegate {
    
    func numberOfSections(in tableView: UITableView) -> Int {
        return self.viewModel.dataList.value.count
    }
    
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        let sectionModel = self.viewModel.dataList.value[section]
        return sectionModel.items.count
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let sectionModel = self.viewModel.dataList.value[indexPath.section]
        let rowOfSectionModel = sectionModel.items[indexPath.row] as! SectionModel<MyAfterOrderOfflineListCellType, Any>
        let rowModel = rowOfSectionModel.items.first
        
        switch rowOfSectionModel.model {
        case .number:
            let cell = tableView.dequeueReusableCell(withClass: MyAfterOrderOfflineNoCell.self)
            cell.model = sectionModel.model
            return cell
        case .goods:
            let cell = tableView.dequeueReusableCell(withClass: MyAfterOrderOfflineMainCell.self)
            cell.model = rowModel as? OfflineGoodsModel ?? OfflineGoodsModel()
            cell.priceLabel.isHidden = false
            return cell
        case .price:
            let cell = tableView.dequeueReusableCell(withClass: MyAfterOrderOfflinePriceCell.self)
            cell.model = sectionModel.model
            return cell
        case .mark:
            let cell = tableView.dequeueReusableCell(withClass: MyAfterOrderOfflineStatusCell.self)
            cell.model = sectionModel.model
            return cell
        case .additiona:
            let cell = tableView.dequeueReusableCell(withClass: MyAfterOrderOfflineMainCell.self)
            cell.model = rowModel as? OfflineGoodsModel ?? OfflineGoodsModel()
            cell.priceLabel.isHidden = false
            return cell
        case .gifs:
            let cell = tableView.dequeueReusableCell(withClass: MyAfterOrderOfflineMainCell.self)
            cell.model = rowModel as? OfflineGoodsModel ?? OfflineGoodsModel()
            cell.priceLabel.isHidden = true
            return cell
        case .askCard:
            let cell = tableView.dequeueReusableCell(withClass: MyAfterOrderOfflineMainCell.self)
            cell.carModel = rowModel as? OfflineCardModel ?? OfflineCardModel()
            cell.priceLabel.isHidden = false
            return cell
        case .gifsHeader,
                .additionaHeader:
            let cell = tableView.dequeueReusableCell(withClass: QAfterDetailSegmentTitleCell.self)
            cell.gifts = 1
            cell.tipsLabel.text = rowOfSectionModel.model == MyAfterOrderOfflineListCellType.gifsHeader ? "赠品" : "附加商品"
            return cell
        }
       
    }
    
    func tableView(_ tableView: UITableView, heightForRowAt indexPath: IndexPath) -> CGFloat {
        return UITableView.automaticDimension
    }

    func tableView(_ tableView: UITableView, heightForHeaderInSection section: Int) -> CGFloat {
        return 8
    }

    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        let sectionModel = self.viewModel.dataList.value[indexPath.section]
        let detailVC = OfflineAfterDetailVC()
        detailVC.afterSaleOrderCode = sectionModel.model.afterSaleOrderCode
        QLink.link(detailVC)
    }
}

extension MyAfterOrderOfflineListVC: JXSegmentedListContainerViewListDelegate {

    func listView() -> UIView {
        return view
    }

}

//
//  MyOrderSearchResultVC.swift
//  SISYPHE
//
//  Created by AWL on 2020/9/1.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import class RxSwift.Observable
import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QHeightZero
import let SiSYPHEBase.QHeightScreen
import Differentiator

import RxDataSources
import UIKit
import JXSegmentedView
import SiSYPHEUrlRoutes

class MyOrderSearchResultVC: SBaseViewController {

    let viewModel = MyOrderViewModel()

    // MARK: - 生命周期方法
    override func viewDidLoad() {
        super.viewDidLoad()
        self.viewLayout()
        self.bindViewModel()

    }

    func viewLayout() {
        self.view.backgroundColor = .white
        self.view.addSubview(self.titleView)
        self.isHiddenCustomNavBarView = true

        self.view.addSubview(customTableView)
        self.customTableView.snp.makeConstraints { (make) in
            make.edges.equalToSuperview()
        }
        self.customTableView.emptyTapBlock = {[weak self] in
            self?.refresh()
        }
    }

    // MARK: - BindViewModel
    func bindViewModel() {
        customTableView.register(cellWithClass: MyOrderCollectListCell.self)
        customTableView.register(cellWithClass: MyOrderListSingleCell.self)
        customTableView.register(cellWithClass: MyOrderToolCell.self)

        let dataSource = RxTableViewSectionedReloadDataSource<SectionModel<String, OrderListModel>>(configureCell: {[weak self] (_, tableView, path, model) -> UITableViewCell in
            let row = path.row

            if row == 1 {
                let cell = tableView.dequeueReusableCell(withClass: MyOrderToolCell.self)
                cell.selectionStyle = .none
                cell.model = model
                cell.tapHandler = { result in
                    if let params = result as? MyActionModel {
                        self?.viewModel.action(params)
                    }
                }
                return cell
            }

            if  model.orderListInfoV2DTO.count == 1 {

                let cell = tableView.dequeueReusableCell(withClass: MyOrderListSingleCell.self)

                let subModel = model.orderListInfoV2DTO.first!
                if subModel.skuType == 1 || subModel.skuType == 4{//图书
                    cell.style = .book
                } else {
                    cell.style = .life
                }
                cell.setModelData(subModel, model.orderMainInfoDTO.tradeAmount.priceString, model.orderMainInfoDTO.sysOrderStatus, model.orderMainInfoDTO.orderCode, model.orderMainInfoDTO.orderStatusMark)
                return cell

            } else {
                //我的订单
                let cell = tableView.dequeueReusableCell(withClass: MyOrderCollectListCell.self)
                cell.model = model
                cell.tapHandler = {
                    self?.nextVC(model)
                }
                return cell
            }

        })

        viewModel.dataList.bind(to: customTableView.rx.items(dataSource: dataSource)).disposed(by: rx.disposeBag)
        Observable.zip(customTableView.rx.itemSelected, customTableView.rx.modelSelected(OrderListModel.self))
            .bind {  [weak self] _, model in
                self?.nextVC(model)
            }.disposed(by: rx.disposeBag)

        self.customTableView.si.addPullToRefresh {[weak self] in
            guard let self = self else { return }
            self.viewModel.orderSearchList(self.keywords)
        }
        self.customTableView.si.addInfiniteScrolling {[weak self] in
            guard let self = self else { return }
            self.viewModel.orderSearchList(self.keywords, true)
        }

        viewModel.resultObject.subscribe(onNext: {[weak self] (action) in
            self?.customTableView.si.closeLoading()
            switch action {
            case .toast(let message):
                QToast(message: message)
            case .refresh(let result):
                if let more = result as? Bool {
                    self?.customTableView.si.closeLoading(more)
                } else {
                    self?.refresh()
                }
                self?.customTableView.si.reloadData(.empty, R.image.no_shopOrderList(), "您还没有相关订单")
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
            case .endHeaderRefresh:
                self?.customTableView.mj_header?.endRefreshing()
            case .endFooterRefresh:
                self?.customTableView.mj_footer?.endRefreshing()
            default:
                break
            }
        }).disposed(by: self.rx.disposeBag)

    }

    @objc func refresh() {
        self.viewModel.orderSearchList(self.keywords)
    }

    func nextVC(_ model: OrderListModel) {
        routeToURL(SiSYPHEURLPathMap.routeOnlineOrderDetail.rawValue, ["orderNo": model.orderMainInfoDTO.orderCode])
    }
    
    // MARK: - lazy 属性
    var keywords = "" {
        didSet {
            SearchHistoryKit.sharedOrder.addSearchHistoryItemToList(searchHistory: keywords)
            self.refresh()
        }
    }

    lazy var titleView = UIView().then { (view) in
        view.backgroundColor = .white
    }

    lazy var cancelButton = UIButton().then { (button) in
        button.setImage(EFIconFontSisypheTool.imageBackColor(.black), for: .normal)
        button.rx.tap.subscribe(onNext: { (_) in
            QLink.dismiss()
        }).disposed(by: self.rx.disposeBag)
    }

    lazy var customTableView: UITableView = {
        let view = UITableView(frame: .zero, style: .grouped)
        view.si.tableViewDefault()
        view.separatorStyle = .none
        view.si.bottomView()
        view.si.headerView()
        view.delegate = self
        view.backgroundColor = .xFAFAFA
        return view
    }()
}

extension MyOrderSearchResultVC: UITableViewDelegate {

    func tableView(_ tableView: UITableView, heightForHeaderInSection section: Int) -> CGFloat {
        return QHeightZero
    }

    func tableView(_ tableView: UITableView, heightForFooterInSection section: Int) -> CGFloat {
        return 8
    }

}

extension MyOrderSearchResultVC: JXSegmentedListContainerViewListDelegate {

    func listView() -> UIView {
        return view
    }

}

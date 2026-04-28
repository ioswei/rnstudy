//
//  VSHomeSearchResultListVC.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/3/15.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import class RxSwift.Observable
import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QHeightZero
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QWidthScreen

import UIKit
import JXSegmentedView


class VSHomeSearchResultListVC: SBaseViewController {
    
    var source: VSSearchSource = .search
    
    override func viewDidLoad() {
        super.viewDidLoad()
        self.viewLayout()
        self.bind()
    }
    
    func viewLayout() {
        self.isHiddenCustomNavBarView = true
        self.view.addSubview(self.customTableView)
        self.customTableView.snp.makeConstraints { (maker) in
            maker.edges.equalToSuperview()
        }
    }
    
    func bind() {
        self.customTableView.si.addInfiniteScrolling { [weak self] in
            guard let self = self else { return }
            self.viewModel.searchStoreList(firstPage: false,
                                           showsLoading: false)
        }
        
        self.customTableView.si.addPullToRefresh { [weak self] in
            guard let self = self else { return }
            self.viewModel.searchStoreList(firstPage: true,
                                           showsLoading: false)
        }
        
        self.customTableView.mj_footer?.isHidden = true
        self.viewModel.refreshStatus.asObservable().subscribe(onNext: { [weak self] (status) in
            guard let self = self else { return }
            
            switch status {
            case .endHeaderRefresh:
                self.customTableView.si.closeLoading()
                self.customTableView.si.closeLoading()
                self.customTableView.setContentOffset(CGPoint.init(x: 0, y: 0), animated: false)
            case .endFooterRefresh:
                self.customTableView.si.closeLoading()
            case .noMoreData:
                self.customTableView.si.closeLoading(true, false)
            default:
                break
            }
        }).disposed(by: self.rx.disposeBag)
        
        
        viewModel.dataStoreListVariable.asDriver().drive(onNext: { [weak self](model) in
            guard let self = self else { return }
            self.customTableView.si.reloadDataWithStyle(.empty, "暂未找到门店信息，请先看看别的吧")
        }).disposed(by: self.rx.disposeBag)
        
        
        NetwrokMonitor.shared.status.skip(1).bind { [weak self] (status) in
            guard let self = self else { return }
            let goodsListCount  = self.viewModel.dataStoreListVariable.value.list?.count ?? 0
            
            if let keyword = self.viewModel.keyword, status == .reachable && goodsListCount <= 0 {
                self.updateSearchData(key: keyword)
            }
        }.disposed(by: self.rx.disposeBag)
        
    }
    
    lazy var customTableView: UITableView = {
        let tableView = UITableView(frame: CGRect(x: 0.0, y: 0, width: QWidthScreen, height: QHeightScreen), style: .grouped)
        tableView.delegate = self
        tableView.dataSource = self
        tableView.separatorStyle = .none
        tableView.si.tableViewDefault()
        tableView.backgroundColor = .clear
        tableView.showsVerticalScrollIndicator = false
        tableView.register(cellWithClass: VStoreHomeCell.self)
        tableView.accessibilityValue = kStoreListValue
        tableView.contentInset = UIEdgeInsets.zero
        //        tableView.emptyMessage = "暂未找到门店信息，请先看看别的吧"
        tableView.empty_verticalOffset = -50
        
        return tableView
    }()
    
    // MARK: - Setter
    var viewModel: VSHomeSearchViewModel = VSHomeSearchViewModel()
    
    func updateSearchData(key: String) {
        self.viewModel.keyword = key
        self.viewModel.searchStoreList(firstPage: true,
                                       showsLoading: false)
    }
    
}

extension VSHomeSearchResultListVC: UITableViewDelegate, UITableViewDataSource {
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return self.viewModel.dataStoreListVariable.value.list?.count ?? 0
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withClass: VStoreHomeCell.self)
        if let storeModelArray = self.viewModel.dataStoreListVariable.value.list {
            cell.modelTuple = (storeModelArray[indexPath.row],.recommend,indexPath.row)
        }
        cell.source = self.source
        return cell
    }
    
    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        guard let storeModel = self.viewModel.dataStoreListVariable.value.list?[indexPath.item] else { return }
        if self.source == .search {
            if storeModel.errStation {
                let noOpenStoreVC = VirtualStoreNoOpenViewController()
                self.navigationController?.pushViewController(noOpenStoreVC)
            } else {
                if storeModel.mirrorType == .winWill {
                    QLink.linkWinWill(from: self, stationCode: storeModel.stationCode)
                } else {
                    let storeDetailVC = VSStoreVC()
                    storeDetailVC.stationType = storeModel.stationType
                    storeDetailVC.toolBarStyle = storeModel.mirrorType == .travelCustom ? .travelCustom : .conventional
                    storeDetailVC.stationCode = storeModel.stationCode
                    self.navigationController?.pushViewController(storeDetailVC)
                }
            }
        } else {
            let navigationModalView = NavigationModalView()
            navigationModalView.show(with: storeModel)
        }
    }
    
    func tableView(_ tableView: UITableView, heightForHeaderInSection section: Int) -> CGFloat {
        if section == 0 {
            return 12
        }
        return QHeightZero
    }
    
    func tableView(_ tableView: UITableView, heightForFooterInSection section: Int) -> CGFloat {
        
        return QHeightZero
    }
    
}

extension VSHomeSearchResultListVC: JXSegmentedListContainerViewListDelegate {
    func listView() -> UIView {
        return self.view
    }
}

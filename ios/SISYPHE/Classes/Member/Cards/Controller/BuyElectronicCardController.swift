//
//  BuyElectronicCardController.swift
//  SISYPHE
//
//  Created by sy.best on 2022/6/21.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import protocol SiSYPHEBase.BaseCellDelegate
import func SiSYPHEBase.QSafeHeightBottom
import class SiSYPHEBase.BaseCell

import GKPageScrollView
import RxCocoa
import SnapKit
import UIKit


class BuyElectronicCardController: SBaseViewController {
    let viewModel = ElectronicCardViewModel()
    lazy var cardSkeletionView = BuyElectronicCardSkeletionView().then { view in
        view.isHidden = true
    }
    
    lazy var tableView = UITableView().then { tableView in
        tableView.si.tableViewDefault()
        tableView.separatorStyle = .none
        tableView.backgroundColor = .xF5F5F5
        //        tableView.emptyMessage = "暂无卡片～"
        tableView.accessibilityValue = kCardsListValue
        tableView.register(cellWithClass: ElectronicCardCell.self)
        tableView.contentInset = UIEdgeInsets.init(top: 0, left: 0, bottom: (QSafeHeightBottom()+16), right: 0)
        tableView.dataSource = self
        tableView.delegate = self
    }
    
    lazy var blurBackgroundView = UIImageView(ossImageName: "eCard_bg").then { view in
        let backgroundTopImageView = UIImageView(ossImageName: "ecard_bg_top")
        view.addSubview(backgroundTopImageView)
        backgroundTopImageView.snp.makeConstraints { make in
            make.left.right.top.equalToSuperview()
        }
        view.isHidden = true
    }
    
    override func viewDidLoad() {
        super.viewDidLoad()
        self.customTitle = "已购电子卡"
        self.pageViewName = self.customTitle
        self.customNavBarView.backgroundColor = .xFAFAFA
        self.view.backgroundColor = .xFAFAFA
        self.view.insertSubview(self.blurBackgroundView, belowSubview: self.customNavBarView)
        self.view.addSubview(self.tableView)
        self.view.addSubview(self.cardSkeletionView)
        self.blurBackgroundView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        self.tableView.snp.makeConstraints { maker in
            maker.left.right.bottom.equalToSuperview()
            maker.top.equalTo(self.customNavBarView.snp.bottom)
        }
        self.cardSkeletionView.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.bottom.equalTo(-(QSafeHeightBottom()+16))
            make.top.equalTo(self.customNavBarView.snp.bottom)
        }
        self.bind()
    }
    
    override func baseLoginSucessDataRefresh() {
        self.viewModel.queryCardList(refresh: true)
    }
    
    func bind() {
        self.tableView.si.addPullToRefresh { [weak self] in
            self?.viewModel.queryCardList(refresh: true)
        }
        self.tableView.si.addInfiniteScrolling { [weak self] in
            self?.viewModel.queryCardList()
        }
        self.viewModel.resultObject.subscribe(onNext: { [weak self] action in
            guard let self = self else { return }
            switch action {
            case .refresh:
                self.cardSkeletionView.isHidden = true
                if self.viewModel.electronicCardListModel.isEmpty {
                    self.blurBackgroundView.isHidden = true
                    self.customNavBarView.backgroundColor = .white
                    self.tableView.backgroundColor = .xF5F5F5
                    self.view.backgroundColor = .xF5F5F5
                } else {
                    self.blurBackgroundView.isHidden = false
                    self.customNavBarView.backgroundColor = .clear
                    self.tableView.backgroundColor = .clear
                    self.view.backgroundColor = .white
                }
                self.tableView.si.reloadDataWithStyle(.empty, "暂无卡片～")
            default:
                break
            }
        }).disposed(by: self.rx.disposeBag)
        self.viewModel.refreshStatus.asDriver().drive(onNext: { [weak self] status in
            guard let self = self else { return }
            switch status {
            case .endHeaderRefresh:
                self.tableView.mj_header?.endRefreshing()
                self.tableView.mj_footer?.resetNoMoreData()
            case .endFooterRefresh:
                self.tableView.mj_footer?.endRefreshing()
            case .noMoreData:
                self.tableView.mj_footer?.endRefreshingWithNoMoreData()
            default:
                break
            }
        }).disposed(by: self.rx.disposeBag)
        
        self.cardSkeletionView.isHidden = false
        
        self.viewModel.queryCardList(refresh: true)
    }
}

extension BuyElectronicCardController: UITableViewDataSource, UITableViewDelegate {
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return self.viewModel.electronicCardListModel.count
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withClass: ElectronicCardCell.self)
        cell.delegate = self
        cell.cardListModel = self.viewModel.electronicCardListModel[indexPath.row]
        return cell
    }
}

extension BuyElectronicCardController: BaseCellDelegate {
    func actionCell(cell: Any?, model: Any?) {
        if let cell = cell as? ElectronicCardCell,
           let actionType = model as? Int,
           let indexPath = self.tableView.indexPath(for: cell){
            let cardListModel = self.viewModel.electronicCardListModel[indexPath.row]
            if actionType == 1 {
                ExchangeCodeAlert().alertBindConfirm(certificateCode: cardListModel.certificateCode) {
                    self.viewModel.queryCardList(refresh: true)
                }
            } else {
                self.viewModel.queryElectronicsCardCode(certificateCode: cardListModel.certificateCode)
            }
        }
    }
}


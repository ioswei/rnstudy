//
//  CardOperationRecordsController.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2022/4/7.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import class RxSwift.Observable
import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QWidthScreen

import UIKit
import SnapKit


class CardOperationRecordsController: SBaseViewController {
    lazy var viewModel = CardOperationRecordsViewModel()
    lazy var listArray = [CardOperationRecordsModel]()
    lazy var tableView = UITableView().then { tableView in
        tableView.si.tableViewDefault()
        //        tableView.emptyMessage = "暂无操作记录"
        tableView.backgroundColor = .white
        tableView.separatorStyle = .none
        tableView.showsVerticalScrollIndicator = false
        tableView.register(cellWithClass: CardOperationRecordsCell.self)
        tableView.dataSource = self
        tableView.tableHeaderView = self.headerView
        tableView.contentInset = UIEdgeInsets.init(top: 0, left: 0, bottom: QHeightBottom, right: 0)
        tableView.accessibilityValue = kContentListValue
        tableView.delegate = self
    }
    
    lazy var headerView = CardOperationRecordsCell(frame: CGRect.init(x: 0, y: 0, width: QWidthScreen, height: 56)).then { headerCell in
        headerCell.seperator.isHidden = true
        headerCell.titleLabel.text = "操作类型"
        headerCell.describeLabel.text = "操作时间"
        headerCell.titleLabel.textColor = .x7A7A7A
        headerCell.describeLabel.textColor = .x7A7A7A
        headerCell.describeLabel.font = .xRegular(14)
        headerCell.backgroundColor = .xFAFAFA
        headerCell.isHidden = true
    }
    
    override func viewDidLoad() {
        super.viewDidLoad()
        self.customTitle = "操作记录查询"
        self.view.addSubview(self.tableView)
        self.tableView.snp.makeConstraints { make in
            make.leading.trailing.bottom.equalToSuperview()
            make.top.equalTo(self.customNavBarView.snp.bottom)
        }
        self.bind()
    }
    
    override func baseLoginSucessDataRefresh() {
        self.viewModel.fetchOperationRecords()
    }
    
    func bind() {
        self.viewModel.refreshStatus.asObservable().subscribe(onNext: { [weak self] (status) in
            guard let self = self else { return }
            switch status {
            case .endFooterRefresh:
                self.tableView.si.closeLoading()
            case .noMoreData:
                self.tableView.si.closeLoading(true)
            default:
                break
            }
        }).disposed(by: self.rx.disposeBag)
        
        self.tableView.si.addInfiniteScrolling { [weak self] in
            guard let self = self else { return }
            self.viewModel.fetchOperationRecords(firstPage: false)
        }
        
        self.viewModel.operationRecordsRelay.asDriver().skip(1).drive(onNext: { [weak self] modelArray in
            guard let self = self else { return }
            self.listArray = modelArray
            self.headerView.isHidden = modelArray.count == 0
            self.tableView.si.reloadDataWithStyle(.empty, "暂无操作记录")
        }).disposed(by: self.rx.disposeBag)
        
        self.baseLoginSucessDataRefresh()
    }
    
    override func viewDidLayoutSubviews() {
        super.viewDidLayoutSubviews()
        headerView.frame = CGRect.init(x: 0, y: 0, width: QWidthScreen, height: 56)
    }
}

extension CardOperationRecordsController: UITableViewDataSource, UITableViewDelegate {
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return listArray.count
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withClass: CardOperationRecordsCell.self)
        let operationRecordsModel = listArray[indexPath.row]
        cell.seperator.isHidden = (indexPath.row == listArray.count - 1)
        if operationRecordsModel.certificateOperationType == .MODIFY_SUB_ACCOUNT_LIMIT {
            cell.titleLabel.text = operationRecordsModel.memo
        } else {
            cell.titleLabel.text = operationRecordsModel.certificateOperationType.dispalyName
        }
        cell.describeLabel.text = operationRecordsModel.createTime
        return cell                                  
    }
    
    func tableView(_ tableView: UITableView, heightForRowAt indexPath: IndexPath) -> CGFloat {
        return 64
    }
}


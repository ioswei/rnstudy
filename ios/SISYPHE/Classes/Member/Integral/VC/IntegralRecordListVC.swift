//
//  IntegralRecordListVC.swift
//  SISYPHE
//
//  Created by alw on 2023/3/16.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//  中奖记录

import class RxSwift.Observable
import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QHeightScreen

import UIKit


class IntegralRecordListVC: SBaseViewController {

    override func viewDidLoad() {
        super.viewDidLoad()
        self.view.backgroundColor = UIColor.xFAFAFA
        
        self.customTitle = "我的中奖记录"
        self.customRightIcon = EFIconFontSisypheTool.imageIMIcon()
        self.customNavBarView.rightButtonHidden = false

        self.view.addSubviews([self.customTableView])

        NotificationCenter.default.addObserver(self, selector: #selector(refreshAddressNoti(notification:)), name: NSNotification.Name(rawValue: QAddressListVC.RefreshIntegralPopViewAddressNotification), object: nil)
        
        setUI()
        bind()
    }
    

    private let viewModel = IntegralActivityViewModel()

    // 数据源
    private var dataArr = [WinListModel]()

    func setUI() {

        self.customTableView.snp.makeConstraints { make in
            make.leading.trailing.bottom.equalToSuperview()
            make.top.equalTo(self.customNavBarView.snp.bottom)
        }

    }

    func bind() {
        
        self.customTableView.si.addInfiniteScrolling { [weak self] in
            guard let self = self else { return }
            self.viewModel.queryMyWinRecordList(firstPage: false)
        }
        
        self.customTableView.si.addPullToRefresh { [weak self] in
            guard let self = self else { return }
            self.viewModel.queryMyWinRecordList(firstPage: true)
        }
        
        self.viewModel.recordModelRelay.asDriver().skip(1).drive(onNext: { [weak self](resultModel) in
            guard let self = self else { return }

            for (index, model) in self.dataArr.enumerated() {
                if model.activityId == resultModel.activityId {
                    self.dataArr[index] = resultModel
                }
            }
            self.customTableView.si.reloadDataWithStyle(.empty, "当前暂无中奖记录")


        }).disposed(by: self.rx.disposeBag)
        
        
        self.viewModel.queryMyWinRecordRelay.subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            self.dataArr = self.viewModel.queryMyWinRecordRelay.value
            self.customTableView.si.reloadDataWithStyle(.empty, "当前暂无中奖记录")

        }).disposed(by: self.rx.disposeBag)
        
        
        self.viewModel.refreshStatus.asObservable().subscribe(onNext: { [weak self] (status) in
            guard let self = self else { return }
            switch status {
            case .endHeaderRefresh:
                self.customTableView.si.closeLoading()
            case .endFooterRefresh:
                self.customTableView.si.closeLoading()
            case .noMoreData:
                self.customTableView.si.closeLoading(true)
            default:
                break
            }
        }).disposed(by: self.rx.disposeBag)
        
        self.viewModel.queryMyWinRecordList(firstPage: true)
    }

    // MARK: 通知
    @objc func refreshAddressNoti(notification: Notification) {
        if let activityID = notification.object as? String, activityID.count > 0 {
            self.viewModel.findRecord(activityID: activityID)
        }

    }

    deinit {
        NotificationCenter.default.removeObserver(self)
    }


    // MARK: 控件

    lazy var customTableView: UITableView = {
        let view = UITableView(frame: .zero, style: .grouped)
        view.si.tableViewDefault(false)
        view.backgroundColor = UIColor.xFAFAFA
        view.separatorStyle = .none
        view.contentInset = UIEdgeInsets(top: 0, left: 0,
                                         bottom: QHeightBottom, right: 0)
        view.accessibilityValue = kContentListValue
        view.register(cellWithClass: IntegralRecordVirtualCell.self)
        view.register(cellWithClass: IntegralRecordEntityCell.self)
        view.delegate = self
        view.dataSource = self
        return view
    }()
    
    
    override func rightAction() {
        if QLink.hasJumpLogin() {
            SobotKit.openChat()
        }
        Tracker.track(event: SysAnalyticsNewAccountEventName.clickAccountCenterCustomer.rawValue)
    }

}

extension IntegralRecordListVC: UITableViewDataSource, UITableViewDelegate {

    func numberOfSections(in tableView: UITableView) -> Int {
        return dataArr.count
    }

    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return 1
    }

    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let type = dataArr[indexPath.section].prizeType
        if let value = type["value"] as? String {
            if value == "REAL" || value == "CUSTOM" {
                let cell = tableView.dequeueReusableCell(withClass: IntegralRecordEntityCell.self)
                // 赋值
                cell.config(dataArr[indexPath.section])
                return cell
            } else {
                let cell = tableView.dequeueReusableCell(withClass: IntegralRecordVirtualCell.self)
                cell.config(dataArr[indexPath.section])
                return cell
            }
        }
        return UITableViewCell()
    }


    func tableView(_ tableView: UITableView, viewForHeaderInSection section: Int) -> UIView? {
        return UIView()
    }

    func tableView(_ tableView: UITableView, heightForHeaderInSection section: Int) -> CGFloat {
        if section == 0 {
            return 8
        }
        return 0.01
    }

    func tableView(_ tableView: UITableView, viewForFooterInSection section: Int) -> UIView? {
        return UIView()
    }

    func tableView(_ tableView: UITableView, heightForFooterInSection section: Int) -> CGFloat {
        return 8
    }

}

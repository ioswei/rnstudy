//
//  NCCalendarClaimRecordVC.swift
//  SISYPHE
//
//  Created by sy.best on 2023/12/5.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
// 阅历玩法 领取记录


import let SiSYPHEBase.QHeightBottom
import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QWidthScreen
import SiSYPHEUrlRoutes
import UIKit

class NCCalendarClaimRecordVC: SBaseViewController {
    
    /// 请求数据
    lazy var viewModel = CherishCalendarViewModel()
    /// 数据
    var dataDic: [String: [NCCClaimRecordModel]] = [:]
    
    lazy var customTableView: UITableView = {
        let view = UITableView(frame: .zero, style: .plain)
        view.si.tableViewDefault()
        view.separatorStyle = .none
        view.delegate = self
        view.dataSource = self
        view.backgroundColor = .white
        view.contentInset = UIEdgeInsets.zero
        view.tableFooterView = UIView(frame: CGRect(x: 0, y: 0, width: QWidthScreen, height: QHeightBottom))
        view.accessibilityValue = kCalendarRecordValue
        view.register(cellWithClass: NCCClaimRecordTableViewCell.self)
        view.register(headerFooterViewClassWith: NCCClaimRecordSectionHeader.self)
        return view
    }()
    
    override func viewDidLoad() {
        super.viewDidLoad()
        customTitle = "领取记录"
        viewLayout()
        bind()
        
        customTableView.si.addPullToRefresh { [weak self] in
            guard let self = self else { return }
            viewModel.fetchCalendarClaimRecordsList(refrsh: true)
        }
        
        customTableView.si.addInfiniteScrolling { [weak self] in
            guard let self = self else { return }
            viewModel.fetchCalendarClaimRecordsList(refrsh: false)
        }
        
    }
    
    private func viewLayout() {
        view.addSubview(customTableView)
        customTableView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets(top: NavBarHeight, left: 0, bottom: 0, right: 0))
        }
    }
    
    private func bind() {
        
        viewModel.refreshStatus.asDriver().drive(onNext: { [weak self] status in
            guard let `self` = self else { return }
            switch status {
            case .endHeaderRefresh:
                self.customTableView.si.closeLoading()
            case .endFooterRefresh:
                self.customTableView.si.closeLoading()
            case .noMoreData:
                self.customTableView.si.closeLoading()
                self.customTableView.si.closeLoading(true)
            default:
                break
            }
        }).disposed(by: rx.disposeBag)
        
        /// 获取数据
        viewModel.calendarRecords.asDriver().drive(onNext: { [weak self](articleList) in
            guard let `self` = self else { return }
            self.resertDataSource()
            self.customTableView.si.reloadData()
        }).disposed(by: rx.disposeBag)
        viewModel.fetchCalendarClaimRecordsList(refrsh: true)
        
    }
    
    func resertDataSource() {
        dataDic.removeAll()
        for entity in viewModel.calendarRecords.value {
            let month = entity.monthStr
            if var record = dataDic[month] {
                record.append(entity)
                dataDic[month] = record
            } else {
                dataDic[month] = [entity]
            }
        }
    }
    
}

extension NCCalendarClaimRecordVC: UITableViewDelegate, UITableViewDataSource {
    
    func numberOfSections(in tableView: UITableView) -> Int {
        return dataDic.keys.sorted().count
    }
    
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        let sortedKeys = dataDic.keys.sorted(by:>)
        let key = sortedKeys[section]
        if let value = dataDic[key] {
            return value.count
        }
        return 0
    }
    
    func tableView(_ tableView: UITableView, heightForHeaderInSection section: Int) -> CGFloat {
        return 32.0
    }
    
    func tableView(_ tableView: UITableView, heightForRowAt indexPath: IndexPath) -> CGFloat {
        return 80.0
    }
    
    func tableView(_ tableView: UITableView, viewForHeaderInSection section: Int) -> UIView? {
        let header = tableView.dequeueReusableHeaderFooterView(withClass: NCCClaimRecordSectionHeader.self)
        let sortedKeys = dataDic.keys.sorted(by:>)
        let key = sortedKeys[section]
        header.titleLabel.text = key
        return header
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withClass: NCCClaimRecordTableViewCell.self)
        let sortedKeys = dataDic.keys.sorted(by:>)
        let key = sortedKeys[indexPath.section]
        if let value = dataDic[key] {
            cell.updateDataModel(model: value[indexPath.row])
            cell.updateLineSnp(last: indexPath.row == (value.count - 1))
        }
        return cell
    }
    
    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        let sortedKeys = dataDic.keys.sorted(by:>)
        let key = sortedKeys[indexPath.section]
        if let value = dataDic[key] {
            let model = value[indexPath.row]
            if model.receiveType == "1" {
                ///积分明细
                routeToURL(SiSYPHEURLPathMap.routeMyIntergralDetailVC.rawValue)
            } else if model.receiveType == "2" {
                ///优惠券列表
                routeToURL(SiSYPHEURLPathMap.routeUserCouponList.rawValue)
            } else {
                QNewLinkType(rawValue: model.linkType)?.linkJump(name: model.skipName, skipValue: model.skipValue, subSkipValue: model.subSkipValue , subSkipType: model.subSkipType, pageName: "福利领取记录")
            }
        }
    }
    
}

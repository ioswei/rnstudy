//
//  IntegralListVC.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/9/26.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QHeightScreen

import UIKit
import Then
import RxCocoa
import SnapKit
import MJRefresh
import GKPageScrollView
import SiSYPHEUIKit

/// 积分列表类型
enum IntegralListType: Int {
    /// 全部
    case all = 0
    /// 获取
    case gain = 1
    /// 消耗
    case consume = 2
    /// 过期
    case expire = 3

    var description: String {
        switch self {
        case .all:
            return "全部"
        case .gain:
            return "获取"
        case .consume:
            return "消耗"
        case .expire:
            return "过期"
        }
    }

}

class IntegralListVC: SBaseViewController {
    var year: Int? {
        didSet {
            self.viewModel.year = year
            self.viewModel.fetchIntegralDynamicList(refresh: true)
        }
    }

    lazy var tableView = UITableView().then { tableView in
        tableView.si.tableViewDefault()
        tableView.separatorStyle = .none
        tableView.contentInset = UIEdgeInsets(top: 0, left: 0,
                                              bottom: QHeightBottom, right: 0)
        
//        tableView.emptyMessage = "暂无积分明细记录"
        tableView.accessibilityValue = kIntegralValue
        tableView.register(cellWithClass: IntegralDetailItemCell.self)
        tableView.dataSource = self
        tableView.delegate = self
        tableView.backgroundColor = .clear
        tableView.cornerRadius = SpacingMacro.radius_s
    }

    lazy var gainStateView = IntegralGainStateView().then { view in
        view.stateChangeClosure = { [weak self] status in
            self?.viewModel.gainStatus = status
            if status == .already {
                Tracker.track(event: SysAnalyticsCulturalActivitiesEventName.xxfrewardpoints_record_got.rawValue)
                Tracker.track(event: SysAnalyticsExposureName.xxfrewardpoints_record_explod_got.rawValue)
            } else {
                Tracker.track(event: SysAnalyticsCulturalActivitiesEventName.xxfrewardpoints_record_wait.rawValue)
                Tracker.track(event: SysAnalyticsExposureName.xxfrewardpoints_record_explod_wait.rawValue)
            }
        }
        view.backgroundColor = .clear
    }

    var listType = IntegralListType.all {
        didSet {
            self.viewModel.listType = self.listType
        }
    }

    private var scrollClosure: ((UIScrollView) -> Void)?
    
    let viewModel = IntegralListViewModel()

    override func viewDidLoad() {
        super.viewDidLoad()
        view.backgroundColor = .color_background_gray_1
        self.view.addSubview(self.tableView)
        if self.listType == .gain {
            self.view.addSubview(self.gainStateView)
            self.gainStateView.snp.makeConstraints { maker in
                maker.leading.top.trailing.equalToSuperview()
                maker.height.equalTo(40.sfit)
            }
            self.tableView.snp.makeConstraints { maker in
                maker.left.equalToSuperview().offset(SpacingMacro.spacing_s)
                maker.right.equalToSuperview().inset(SpacingMacro.spacing_s)
                maker.bottom.equalToSuperview()
                maker.top.equalTo(self.gainStateView.snp.bottom)
            }
        } else {
            self.tableView.snp.makeConstraints { maker in
                maker.edges.equalTo(UIEdgeInsets.init(top: SpacingMacro.spacing_s, left: SpacingMacro.spacing_s, bottom: 0, right: SpacingMacro.spacing_s))
            }
        }
        self.bind()
    }
    
    func bind() {
        self.tableView.si.addPullToRefresh { [weak self] in
            self?.viewModel.fetchIntegralDynamicList(refresh: true)
        }
        self.tableView.si.addInfiniteScrolling { [weak self] in
            self?.viewModel.fetchIntegralDynamicList()
        }
        self.tableView.emptyTapBlock = {[weak self] in
            self?.viewModel.fetchIntegralDynamicList(refresh: true)
        }
        self.viewModel.resultObject.subscribe(onNext: { [weak self] action in
            guard let self = self else { return }
            switch action {
            case .refresh:
                self.tableView.si.reloadData(.empty, R.image.no_integral(), "暂无积分明细记录")
            case .lost:
                self.tableView.si.reloadData(.lost)
            case .failed:
                self.tableView.si.reloadData(.faild)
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
        
        self.viewModel.fetchIntegralDynamicList(refresh: true, showsLoading: true)
    }
}

extension IntegralListVC: UITableViewDataSource, UITableViewDelegate {
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return self.viewModel.integralList.count
    }

    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withClass: IntegralDetailItemCell.self)
        let dynamicModel = self.viewModel.integralList[indexPath.row]
        cell.config(dynamicModel)
        cell.isFirstOne = indexPath.row == 0
        cell.isLastOne = indexPath.row == viewModel.integralList.count - 1
        return cell
    }

    func scrollViewDidScroll(_ scrollView: UIScrollView) {
        self.scrollClosure?(scrollView)
    }
}

extension IntegralListVC: GKPageListViewDelegate {

    func listView() -> UIView {
        return self.view
    }

    func listScrollView() -> UIScrollView {
        return self.tableView
    }

    func listViewDidScroll(callBack: @escaping (UIScrollView) -> ()) {
        self.scrollClosure = callBack
    }
}


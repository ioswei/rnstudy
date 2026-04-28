//
//  CityCulturalActivityVC.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/11/3.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import class RxSwift.Observable
import var SiSYPHEBase.NavBarHeight

import UIKit
import JXSegmentedView
import RxCocoa
import SnapKit
import SwifterSwift
import Then


class CityCulturalActivityVC: SBaseViewController {
    private let viewModel = CulturalActivitiesListViewModel()
    lazy var shareModel = ShareModel()
    var selectCityName: String = "全国"
    override func viewDidLoad() {
        super.viewDidLoad()
        self.pageViewName = "单城市活动页"
        self.customNavBarView.rightButton.setImage(EFIconFontSisypheTool.imageShareBlackIcon(), for: .normal)
        self.customTitle = "\(self.selectCityName) 文化活动"
        self.view.backgroundColor = .white
        self.view.addSubview(tableView)
        self.tableView.snp.makeConstraints { make in
            make.left.bottom.right.equalToSuperview()
            make.top.equalToSuperview().offset(NavBarHeight)
        }
        self.bind()
    }

    override func rightAction() {
        self.shareModel.title = "\(self.selectCityName)文化活动预告"
        self.shareModel.desc = "点击查看\(self.selectCityName)最近三个月的精彩文化活动"
        self.shareModel.thumbImage = R.image.share_activityiesList()
        self.shareModel.shareUrl = QWebUrl.activityCityShareUrl + "?cityName=\(self.selectCityName)"
        self.shareModel.cityName = self.selectCityName
        ImageShareActionView.initWithStyle(viewStyle: .activityCityPageLinkShareChannel,
                                           show: true, actionEventBlock: nil,
                                           shareModel: self.shareModel,
                                           shareSuccessBlock: { [weak self] (eventType, _, flag) in
            if flag && eventType != .savePhotos {
                self?.view.makeToast("分享成功")
            }
        })
    }

    func bind() {
        self.tableView.si.addPullToRefresh { [weak self] in
            guard let self = self else { return }
            self.viewModel.fetchCulturalActivitiesList(firstPage: true, activityTime: nil, cityName: self.selectCityName)
        }
        self.tableView.si.addInfiniteScrolling { [weak self] in
            guard let self = self else { return }
            self.viewModel.fetchCulturalActivitiesList(firstPage: false, activityTime: nil, cityName: self.selectCityName)
        }
        self.viewModel.dataActivitiesListVariable.asDriver().skip(1).drive(onNext: { [weak self](model) in
            guard let self = self else { return }
            DispatchQueue.main.async {
                self.tableView.si.reloadDataWithStyle(.empty, "该城市暂无文化活动")
                DispatchQueue.main.async {
                    self.exposureEvent()
                }
            }
        }).disposed(by: rx.disposeBag)
        self.viewModel.refreshStatus.asObservable().subscribe(
            onNext: { [weak self] (status) in
                guard let self = self else { return }
                DispatchQueue.main.asyncAfter(deadline: .now()+0.15) {
                    switch status {
                    case .endHeaderRefresh:
                        self.tableView.si.closeLoading()
                        self.tableView.si.closeLoading(false, false)
                    case .endFooterRefresh:
                        self.tableView.si.closeLoading()
                    case .noMoreData:
                        self.tableView.si.closeLoading(true, false)
                    default:
                        break
                    }
                }
            }).disposed(by: rx.disposeBag)
        self.viewModel.fetchCulturalActivitiesList(firstPage: true, activityTime: nil, cityName: self.selectCityName)
    }

    lazy var tableView = UITableView().then { tableView in
        tableView.separatorStyle = .none
        tableView.delegate = self
        tableView.dataSource = self
        tableView.rowHeight = UITableView.automaticDimension
        tableView.contentInset = UIEdgeInsets(top: 11, left: 0, bottom: 0, right: 0)
        tableView.showsVerticalScrollIndicator = false
        tableView.showsHorizontalScrollIndicator = false
        tableView.register(cellWithClass: CityCulturalCell.self)
        tableView.si.tableViewDefault()
        tableView.accessibilityValue = kContentListValue
//        tableView.emptyMessage = "该城市暂无文化活动"
        tableView.backgroundColor = .xFAFAFA
    }
}

extension CityCulturalActivityVC: UITableViewDelegate, UITableViewDataSource {
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return self.viewModel.dataActivitiesListVariable.value.list?.count ?? 0
    }

    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withClass: CityCulturalCell.self)
        if let model = self.viewModel.dataActivitiesListVariable.value.list?[indexPath.row] {
            cell.myActivityModal = model
        }
        return cell
    }

    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        if let model = self.viewModel.dataActivitiesListVariable.value.list?[indexPath.row] {
            let activityVc = CulturalActivityDetailVC()
            activityVc.activityId = model.activityId
            self.navigationController?.pushViewController(activityVc)

            let params = ["index": "\(indexPath.row)", "activityId": model.activityId]
            Tracker.track(event: SysAnalyticsCulturalActivitiesEventName.xxfactivity_city_card.rawValue, properties: params)
        }
    }

    func scrollViewWillBeginDragging(_ scrollView: UIScrollView) {
        self.exposureEvent()
    }

    func exposureEvent() {
        for cell in self.tableView.visibleCells {
            if  let indexPath = self.tableView.indexPath(for: cell),
                let activityModel = self.viewModel.dataActivitiesListVariable.value.list?[indexPath.row] {
                let params = ["index": "\(indexPath.row)", "activityId": activityModel.activityId]
                Tracker.track(event: SysAnalyticsExposureName.xxfactivity_city_explod_card.rawValue, properties: params)
            }
        }
    }
}

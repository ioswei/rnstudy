//
// FindCulturalVC.swift
//  SISYPHE
////  Created by awl on 2023/9/22.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import class RxSwift.Observable
import protocol RxSwift.ReactiveCompatible
import var SiSYPHEBase.NavBarHeight
import enum SiSYPHEBase.PFFont
import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QWidthScreen
import SiSYPHEUIKit

import AMapLocationKit
import AMapSearchKit
import MAMapKit
import UIKit
import Combine

class FindAllCulturalVC: SBaseViewController {
    
    private let viewModel = CulturalActivitiesListViewModel()
    
    private var selectCityName: String = "全国"
    
    /// 站点信息
    var stationCode: String?
    
    /// 定位状态
    private var status: LocationManager.Status?
    
    private var locationSub: Cancellable?
    
    override func viewDidLoad() {
        super.viewDidLoad()
        title = "文化活动"
        viewLayout()
        bind()
    }
    
    override func viewDidLayoutSubviews() {
        super.viewDidLayoutSubviews()
        
        cityButton.si.imagePosition(at: .left, space: SpacingMacro.spacing_xxs)
        calendarButton.si.imagePosition(at: .left, space: SpacingMacro.spacing_xxs)
        
        tableView.emptyDataSetView { [weak self] emptyDataSetView in
            guard let self = self else { return }
            self.allCityButton.removeFromSuperview()
            if let view = emptyDataSetView.subviews.first {
                if view.frame.maxY > 0 {
                    emptyDataSetView.addSubview(self.allCityButton)
                    self.allCityButton.frame = CGRect(x: (QWidthScreen - 96) / 2.0, y: view.frame.maxY + 28, width: 96, height: 32)
                } else {
                    DispatchQueue.main.asyncAfter(deadline: .now() + 0.25) {
                        emptyDataSetView.addSubview(self.allCityButton)
                        self.allCityButton.frame = CGRect(x: (QWidthScreen - 96) / 2.0, y: view.frame.maxY + 28, width: 96, height: 32)
                    }
                }
            }
        }
    }
    
    private func viewLayout() {
        view.backgroundColor = .white
        view.addSubview(tableView)
        tableView.snp.makeConstraints { maker in
            maker.left.right.bottom.equalToSuperview()
            maker.top.equalTo(NavBarHeight)
        }
        
        if stationCode != nil {
            customNavBarView.addSubviews([cityButton, calendarButton])
            calendarButton.snp.makeConstraints { make in
                make.centerY.equalTo(customNavBarView.titleLabel)
                make.right.equalToSuperview().offset(-SpacingMacro.spacing_m)
            }
        } else {
            customNavBarView.addSubviews([cityButton, calendarButton])
            cityButton.snp.makeConstraints { make in
                make.centerY.equalTo(customNavBarView.titleLabel)
                make.right.equalToSuperview().offset(-SpacingMacro.spacing_m)
            }
            calendarButton.snp.makeConstraints { make in
                make.centerY.equalTo(cityButton)
                make.right.equalTo(cityButton.snp.left).offset(-SpacingMacro.spacing_m)
            }
        }
        
        tableView.emptyTapBlock = { [weak self] in
            guard let self = self else { return }
            self.fetchData()
        }
    }
    
    private func bind() {
        viewModel.stationCode = stationCode
        NetwrokMonitor.shared.status.bind { [weak self] status in
            guard let self = self else { return }
            if status != .reachable && self.viewModel.dataActivitiesListVariable.value.list?.count ?? 0 <= 0 {
                self.tableView.si.reloadDataWithStyle(.lost, nil)
                self.allCityButton.isHidden = true
                self.tableView.emptyDataSetView { emptyDataSetView in
                    emptyDataSetView.isHidden = false
                }
            }
        }.disposed(by: self.rx.disposeBag)
        
        tableView.si.addPullToRefresh { [weak self] in
            guard let self = self else { return }
            self.fetchData()
        }
        
        tableView.si.addInfiniteScrolling { [weak self] in
            guard let self = self else { return }
            self.fetchData(isRefresh: false)
        }
        
        viewModel.dataActivitiesListVariable.asDriver().skip(1).drive(onNext: { [weak self] _ in
            guard let self = self else { return }
            // 1. 筛选出不是第一个，并且 `activityStatus == 3` 的模型数组
            let list = self.viewModel.dataActivitiesListVariable.value.list
            //            if list?.first?.activityStatus != 3 {
            //                let filteredIndices = list?.filter { $0.activityStatus == 3 }
            //                filteredIndices?.first?.showTopOverTitle = true
            //            }
            let dataSourceCount = list?.count ?? 0
            self.allCityButton.isHidden = dataSourceCount > 0
            self.updateCity(name: self.selectCityName)
            self.tableView.si.reloadData(.empty, nil, "当前暂无文化活动")
            DispatchQueue.main.asyncAfter(deadline: .now() + 0.2) { [weak self] in
                guard let self = self else { return }
                self.tableView.si.reloadData(.empty, nil, "当前暂无文化活动")
            }
        }).disposed(by: rx.disposeBag)
        
        viewModel.refreshStatus.asObservable().subscribe(
            onNext: { [weak self] status in
                guard let self = self else { return }
                DispatchQueue.main.asyncAfter(deadline: .now() + 0.15) {
                    self.tableViewFooterView.isHidden = true
                    switch status {
                    case .endHeaderRefresh:
                        self.tableView.si.closeLoading()
                        self.tableView.si.closeLoading(false, false)
                    case .endFooterRefresh:
                        self.tableView.hideSkeleton()
                        self.tableView.si.closeLoading()
                    case .noMoreData:
                        let count = self.viewModel.dataActivitiesListVariable.value.list?.count ?? 0
                        if count > 0 {
                            self.tableViewFooterView.isHidden = false
                        }
                        self.tableView.si.closeLoading(true, false)
                    default:
                        break
                    }
                }
            }).disposed(by: rx.disposeBag)
        
        locationSub = LocationManager.instance.$status.sink(receiveValue: { [weak self] status in
            guard let self = self else { return }
            switch status {
            case .notDetermined, .locating:
                break
            case .located:
                /// 如果用户主动选择过城市，不再使用定位城市
                if self.userHasSelectedCity {
                    return
                }
                let cityName = LocationManager.instance.currentCity.replacingOccurrences(of: "市", with: "")
                if cityName == self.selectCityName {
                    return
                }
                self.selectCityName = cityName
                self.updateCity(name: self.selectCityName)
                self.fetchData()
            case .failed, .unauthorized:
                if self.selectCityName == "全国" && self.status != nil {
                    return
                }
                self.selectCityName = "全国"
                self.updateCity(name: self.selectCityName)
                self.fetchData()
            }
            self.status = status
        })
        
        LocationManager.instance.start()
    }
    
    // MARK: - Action
    
    ///选择城市
    @objc private func cityButtonClick() {
        
        //        guard let self = self else { return }
        let cityVC = SwitchCityVC()
        cityVC.pageViewType = .culturalActivities
        cityVC.citySelectClosure = { [weak self] model in
            guard let self = self else { return }
            self.userHasSelectedCity = true
            let newSelectCityName = model.cityAddressName.replacingOccurrences(of: "市", with: "")
            if newSelectCityName != self.selectCityName {
                self.selectCityName = newSelectCityName
                DispatchQueue.main.asyncAfter(deadline: .now() + 0.05) {
                    self.fetchData(isRefresh: true)
                }
            }
        }
        self.navigationController?.pushViewController(cityVC)
        Tracker.track(event: SysAnalyticsCulturalActivitiesEventName.xxfactivity_list_channel_city.rawValue)
    }
    
    /// 切换日期
    @objc private func calendarButtonClick() {
        let calendarCulturalActivityVC = CalendarCulturalActivityVC()
        calendarCulturalActivityVC.selectCityName = self.selectCityName
        self.navigationController?.pushViewController(calendarCulturalActivityVC)
        Tracker.track(event: SysAnalyticsCulturalActivitiesEventName.xxfactivity_list_channel_calendar.rawValue)
    }
    
    ///更新显示
    private func updateCity(name: String) {
        var tempStoreName = name
        if tempStoreName.count > 4 {
            tempStoreName = tempStoreName.prefix(3) + "..."
        }
        cityButton.setTitle(tempStoreName, for: .normal)
    }
    
    private func fetchData(isRefresh: Bool = true) {
        /// 聚焦ViewModel
        viewModel.fetchCulturalActivitiesList(firstPage: isRefresh,
                                              activityTime: nil,
                                              cityName: selectCityName,
                                              listPage: .focus)
    }
    
    //MARK: - lazy
    
    lazy var allCityButton: UIButton = {
        let button = UIButton()
        button.isHidden = true
        button.setTitle("查看全国", for: .normal)
        let color = UIColor.black
        button.setTitleColor(color, for: .normal)
        button.titleLabel?.font = .xRegular(14)
        button.si.viewRadius(4)
        button.layer.borderColor = color.cgColor
        button.layer.borderWidth = 0.5
        button.rx.tap.subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            self.selectCityName = "全国"
            DispatchQueue.main.asyncAfter(deadline: .now() + 0.05) {
                self.fetchData(isRefresh: true)
            }
        }).disposed(by: self.rx.disposeBag)
        return button
    }()
    
    private var userHasSelectedCity: Bool = false
    
    lazy var tableViewFooterView: UIView = {
        let view = UIView(frame: CGRect(x: 0, y: 0, width: QWidthScreen, height: 51))
        view.backgroundColor = .clear
        let lable = UILabel().then { label in
            label.text = "- 到底了 -"
            label.textColor = .x7A7A7A
            label.font = PFFont.pingFangSCRegular.of(size: 12)
            view.addSubview(label)
            label.snp.makeConstraints { make in
                make.top.equalTo(18)
                make.centerX.equalToSuperview()
            }
        }
        view.isHidden = true
        return view
    }()
    
    lazy var tableView: UITableView = {
        let tableView = UITableView(frame: .zero, style: .grouped)
        tableView.tableFooterView = self.tableViewFooterView
        tableView.separatorStyle = .none
        tableView.delegate = self
        tableView.dataSource = self
        tableView.rowHeight = UITableView.automaticDimension
        tableView.contentInset = UIEdgeInsets(top: 0, left: 0, bottom: QHeightBottom, right: 0)
        tableView.showsVerticalScrollIndicator = false
        tableView.showsHorizontalScrollIndicator = false
        tableView.register(cellWithClass: FindAllCulturalCell.self)
        tableView.register(cellWithClass: SIFindAllCulturalNoDataCell.self)
        tableView.register(headerFooterViewClassWith: SIFindAllCulturalHeader.self)
        tableView.si.tableViewDefault()
        tableView.accessibilityValue = kFocusContentListValue
        tableView.backgroundColor = .white
        return tableView
    }()
    
    private lazy var cityButton = UIButton().then { button in
        button.backgroundColor = UIColor.clear
        button.setImage(SIKitIcon(.local_circular).si.scaled(toWidth: 16.sfit), for: .normal)
        button.setTitle("全国", for: .normal)
        button.setTitleColor(.color_text_icon_black_1, for: .normal)
        button.titleLabel?.font = .font_label_02_400()
        button.addTarget(self, action: #selector(cityButtonClick), for: .touchUpInside)
    }
    
    private lazy var calendarButton = UIButton().then { button in
        button.backgroundColor = UIColor.clear
        button.setImage(SIKitIcon(.local_circular), for: .normal)
        button.setTitle("日历", for: .normal)
        button.setTitleColor(.color_text_icon_black_1, for: .normal)
        button.titleLabel?.font = .font_label_02_400()
        button.setImage(SIKitIcon(.calendar).si.scaled(toWidth: 16.sfit), for: .normal)
        button.addTarget(self, action: #selector(calendarButtonClick), for: .touchUpInside)
    }
    
}

// MARK: - UITableViewDelegate, UITableViewDataSource

extension FindAllCulturalVC: UITableViewDelegate, UITableViewDataSource {
    
    func numberOfSections(in tableView: UITableView) -> Int {
        return 3
    }
    
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        if section == 0 {
            if stationCode == nil {
                return viewModel.currentStation.count
            } else {
                return viewModel.currentStation.count == 0 ? 1 : viewModel.currentStation.count
            }
        } else if section == 1 {
            return viewModel.normalActivities.count
        } else {
            return viewModel.previousActivities.count
        }
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        if indexPath.section == 0 {
            if viewModel.currentStation.count == 0 {
                let cell = tableView.dequeueReusableCell(withClass: SIFindAllCulturalNoDataCell.self)
                return cell
            }
            let cell = tableView.dequeueReusableCell(withClass: FindAllCulturalCell.self)
            cell.myActivityModal = viewModel.currentStation[indexPath.item]
            cell.contentView.backgroundColor = .color_background_gray_1
            return cell
        } else if indexPath.section == 1 {
            let cell = tableView.dequeueReusableCell(withClass: FindAllCulturalCell.self)
            cell.myActivityModal = viewModel.normalActivities[indexPath.item]
            cell.contentView.backgroundColor = .white
            return cell
        } else {
            let cell = tableView.dequeueReusableCell(withClass: FindAllCulturalCell.self)
            cell.myActivityModal = viewModel.previousActivities[indexPath.item]
            cell.contentView.backgroundColor = .white
            return cell
        }
    }
    
    func tableView(_ tableView: UITableView, heightForRowAt indexPath: IndexPath) -> CGFloat {
        if indexPath.section == 0 {
            if viewModel.currentStation.count == 0 {
                return 390.sfit
            }
            return UITableView.automaticDimension
        } else if indexPath.section == 1 {
            return UITableView.automaticDimension
        } else {
            return UITableView.automaticDimension
        }
    }
    
    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        let activityDetailVC = CulturalActivityDetailVC()
        if indexPath.section == 0 {
            if viewModel.currentStation.count == 0 {
                return
            }
            activityDetailVC.activityId = viewModel.currentStation[indexPath.item].activityId
        } else if indexPath.section == 1 {
            activityDetailVC.activityId = viewModel.normalActivities[indexPath.item].activityId
        } else {
            activityDetailVC.activityId = viewModel.previousActivities[indexPath.item].activityId
        }
        navigationController?.pushViewController(activityDetailVC)
    }
    
    func tableView(_ tableView: UITableView, heightForHeaderInSection section: Int) -> CGFloat {
        if section == 0 {
            if stationCode == nil {
                return CGFloat.leastNonzeroMagnitude
            } else {
                return viewModel.currentStation.count == 0 ? CGFloat.leastNonzeroMagnitude : SIFindAllCulturalHeader.height() + 4.sfit
            }
        } else if section == 1 {
            if stationCode == nil || viewModel.normalActivities.count == 0 {
                return CGFloat.leastNonzeroMagnitude
            } else {
                return SIFindAllCulturalHeader.height()
            }
        } else {
            if stationCode == nil {
                return (viewModel.normalActivities.count == 0 || viewModel.previousActivities.count == 0) ? CGFloat.leastNonzeroMagnitude : SIFindAllCulturalHeader.height()
            }
            return viewModel.previousActivities.count == 0  ? CGFloat.leastNonzeroMagnitude : SIFindAllCulturalHeader.height()
        }
    }
    
    func tableView(_ tableView: UITableView, viewForHeaderInSection section: Int) -> UIView? {
        if section == 0 {
            if stationCode == nil {
                return nil
            } else {
                let header = tableView.dequeueReusableHeaderFooterView(withClass: SIFindAllCulturalHeader.self)
                // 当前门店
                header.titleLabel.text = "本店活动"
                header.addRoundedCorners = false
                header.containerView.backgroundColor = .color_background_gray_1
                return header
            }
        } else if section == 1 {
            if stationCode == nil || viewModel.normalActivities.count == 0 {
                return nil
            } else {
                let header = tableView.dequeueReusableHeaderFooterView(withClass: SIFindAllCulturalHeader.self)
                header.titleLabel.text = "同城活动"
                header.addRoundedCorners = true
                header.containerView.backgroundColor = .white
                return header
            }
        } else {
            let header = tableView.dequeueReusableHeaderFooterView(withClass: SIFindAllCulturalHeader.self)
            // 往期
            header.titleLabel.text = stationCode == nil ? "往期活动" : "同城往期活动"
            header.addRoundedCorners = false
            header.containerView.backgroundColor = .white
            if stationCode == nil {
                return (viewModel.normalActivities.count == 0 || viewModel.previousActivities.count == 0) ? nil : header
            }
            return viewModel.previousActivities.count == 0  ? nil : header
        }
    }
    
    func tableView(_ tableView: UITableView, viewForFooterInSection section: Int) -> UIView? {
        return nil
    }
    
    func tableView(_ tableView: UITableView, heightForFooterInSection section: Int) -> CGFloat {
        return CGFloat.leastNonzeroMagnitude
    }
}

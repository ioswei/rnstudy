//
//  CalendarCulturalActivityVC.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/11/3.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import class RxSwift.Observable
import let SiSYPHEBase.QHeightBottom
import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QWidthScreen
import SiSYPHEUIKit

import UIKit
import FSCalendar
import class SiSYPHEOCLegacy.FSCalendarActivityCell

class CalendarCulturalActivityVC: SBaseViewController {
    var selectCityName: String = "全国"
    private var activityTime: String?
    fileprivate let gregorian: NSCalendar! = NSCalendar(calendarIdentifier:NSCalendar.Identifier.gregorian)
    private let viewModel = CulturalActivitiesListViewModel()
    override func viewDidLoad() {
        super.viewDidLoad()
        self.pageViewName = "文化活动日历页"
        self.customTitle = "\(self.selectCityName) \(Date().month)月 文化活动"
        self.view.backgroundColor = .white
        self.view.addSubview(self.tableView)
        self.tableView.snp.makeConstraints { (maker) in
            maker.top.equalToSuperview().offset(NavBarHeight)
            maker.leading.trailing.bottom.equalToSuperview()
        }
        self.bind()
        calendar.select(Date())
    }
    override func leftAction() {
        super.leftAction()
        Tracker.track(event: SysAnalyticsCulturalActivitiesEventName.xxfactivity_calendar_back.rawValue)
    }
    func bind() {
        self.tableView.si.addPullToRefresh { [weak self] in
            guard let self = self else { return }
            self.viewModel.fetchCulturalActivitiesList(firstPage: true, activityTime: self.activityTime, cityName: self.selectCityName)
        }
        self.tableView.si.addInfiniteScrolling { [weak self] in
            guard let self = self else { return }
            self.viewModel.fetchCulturalActivitiesList(firstPage: false, activityTime: self.activityTime, cityName: self.selectCityName)
        }
        self.viewModel.dataActivitiesListVariable.asDriver().skip(1).drive(onNext: { [weak self](model) in
            guard let self = self else { return }
            DispatchQueue.main.async {
                self.tableView.si.reloadDataWithStyle(.empty, "当日暂无文化活动")
                DispatchQueue.main.async {
                    self.exposureEvent()
                }
            }
        }).disposed(by: rx.disposeBag)
        self.viewModel.dataActivitiesListCalendarVariable.asDriver().skip(1).drive(onNext: { [weak self](model) in
            guard let self = self else { return }
            self.calendar.reloadData()
            self.tableView.si.reloadDataWithStyle(.empty, "当日暂无文化活动")
            Tracker.track(event: SysAnalyticsExposureName.xxfactivity_calendar_explod_date.rawValue)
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
        self.activityTime = Date().si.stringIOS15_4(withFormat: "yyyy-MM-dd") + " 00:00:00"
        self.viewModel.fetchActivitiesListCalendar(cityName: self.selectCityName)
        self.viewModel.fetchCulturalActivitiesList(firstPage: true, activityTime: self.activityTime, cityName: self.selectCityName)
    }

    lazy var calendar = FSCalendar().then {  calendar in
        calendar.backgroundColor = .white
        calendar.appearance.weekdayFont = .font_label_03_400()
        calendar.appearance.weekdayTextColor = .color_text_icon_black_3
        calendar.appearance.titleWeekendColor = .color_text_icon_black_3
        calendar.headerHeight = 0.0
        calendar.appearance.titleFont = .font_label_02_500()
        calendar.appearance.selectionColor = UIColor(hex: 0x206D36)!
        calendar.appearance.titleTodayColor = .color_text_icon_brand_primary
//        calendar.appearance.titleTodayColor = .xD7A462
        calendar.appearance.todayColor = UIColor.clear
        calendar.appearance.subtitleDefaultColor = UIColor(hex: 0xc1c1c1)!
//        calendar.appearance.todaySelectionColor = .color_text_icon_brand_primary
        calendar.appearance.todaySelectionColor = UIColor(hex: 0x206D36)!
        calendar.appearance.titlePlaceholderColor = UIColor(hex: 0xc4c4c4)!
        calendar.placeholderType = .none
        calendar.appearance.eventDefaultColor = .color_text_icon_brand_primary
        calendar.appearance.eventSelectionColor = UIColor.white
        calendar.appearance.eventOffset = CGPoint.init(x: 0, y: -2.5.fit)
        calendar.delegate = self
        calendar.dataSource = self
        let weekTitles = ["日", "一", "二", "三", "四", "五", "六"]
        for (index, label) in calendar.calendarWeekdayView.weekdayLabels.enumerated() {
            label.text = weekTitles[index]
        }
        calendar.register(FSCalendarActivityCell.self, forCellReuseIdentifier: "FSCalendarActivityCell")
        calendar.frame = CGRect.init(x: 0, y: 25, width: QWidthScreen, height: 223.fit)
    }

    lazy var tableViewHeaderView = UIView().then { (contentView) in
        contentView.backgroundColor = .white
        contentView.frame = CGRect.init(x: 0, y: 0, width: QWidthScreen, height: 25+223.fit)
        contentView.addSubview(self.calendar)
        let lineView = UIView()
        lineView.backgroundColor = .color_line_gray_2
        contentView.addSubview(lineView)
        lineView.snp.makeConstraints { make in
            make.left.equalTo(SpacingMacro.spacing_m)
            make.right.equalTo(-SpacingMacro.spacing_m)
            make.height.equalTo(1)
            make.bottom.equalToSuperview()
        }
    }

    lazy var tableView = UITableView().then { (tableView) in
        tableView.si.tableViewDefault(true)
        tableView.separatorStyle = .none
        tableView.accessibilityValue = kContentListValue
        tableView.register(cellWithClass: FindAllCulturalCell.self)
        tableView.backgroundColor = .white
        tableView.si.addDelegate(self)
        tableView.empty_verticalOffset = 80
//        tableView.emptyMessage = "当日暂无文化活动"
        tableView.tableHeaderView = self.tableViewHeaderView
        tableView.contentInset = UIEdgeInsets(top: 0, left: 0, bottom: QHeightBottom, right: 0)
        tableView.isSkeletonable = true
        tableView.emptyView.backgroundColor = .white
    }
}

extension CalendarCulturalActivityVC: FSCalendarDelegate, FSCalendarDataSource {
    func calendar(_ calendar: FSCalendar, cellFor date: Date, at position: FSCalendarMonthPosition) -> FSCalendarCell {
        return calendar.dequeueReusableCell(withIdentifier: "FSCalendarActivityCell", for: date, at: position)
    }

    func calendar(_ calendar: FSCalendar, didSelect date: Date, at monthPosition: FSCalendarMonthPosition) {
        let tempActivityTime = date.si.stringIOS15_4(withFormat: "yyyy-MM-dd HH:mm:ss")
        if tempActivityTime != self.activityTime {
            self.activityTime = tempActivityTime
            self.viewModel.fetchCulturalActivitiesList(firstPage: true, activityTime: self.activityTime, cityName: self.selectCityName)
            Tracker.track(event: SysAnalyticsCulturalActivitiesEventName.xxfactivity_calendar_date.rawValue)
        }
    }

    func  calendarCurrentPageDidChange(_ calendar: FSCalendar) {
        self.customTitle = "\(self.selectCityName) \(calendar.currentPage.month)月 文化活动"
    }

    func calendar(_ calendar: FSCalendar, titleFor date: Date) -> String? {
        return self.gregorian.isDateInToday(date) ? "今" : nil
    }

    func calendar(_ calendar: FSCalendar, numberOfEventsFor date: Date) -> Int {
        for dateStr in self.viewModel.dataActivitiesListCalendarVariable.value {
            if self.gregorian.isDate(dateStr.date!, inSameDayAs: date) {
                return 1
            }
        }
        return 0
    }

    func maximumDate(for calendar: FSCalendar) -> Date {
        let calendar = NSCalendar.current
        var maxDate = calendar.date(byAdding: .month, value: 3, to: Date())!
        maxDate.day = calendar.numberOfDaysInMonth(for: maxDate)
        return maxDate
    }

    func minimumDate(for calendar: FSCalendar) -> Date {
        return calendar.today!
    }
}

extension CalendarCulturalActivityVC: UITableViewDataSource, UITableViewDelegate {
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return self.viewModel.dataActivitiesListVariable.value.list?.count ?? 0
    }
    

    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withClass: FindAllCulturalCell.self)
        if let model = self.viewModel.dataActivitiesListVariable.value.list?[indexPath.row] {
            cell.myActivityModal = model
        }
        cell.updateTopSpace(indexPath.row == 0 ? SpacingMacro.spacing_m : 0)
        return cell
    }

    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        if let model = self.viewModel.dataActivitiesListVariable.value.list?[indexPath.row] {
            let activityVc = CulturalActivityDetailVC()
            activityVc.activityId = model.activityId
            self.navigationController?.pushViewController(activityVc)

            let params = ["index": "\(indexPath.row)", "activityId": model.activityId]
            Tracker.track(event: SysAnalyticsCulturalActivitiesEventName.xxfactivity_calendar_card.rawValue, properties: params)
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
                Tracker.track(event: SysAnalyticsExposureName.xxfactivity_calendar_explod_card.rawValue, properties: params)
            }
        }
    }
}



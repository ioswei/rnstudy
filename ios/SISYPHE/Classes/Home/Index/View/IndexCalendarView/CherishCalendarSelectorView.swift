//
//  CherishCalendarSelectorView.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/12/28.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import class SiSYPHEOCLegacy.FSCalendarActivityCell
import class RxSwift.MainScheduler
import typealias RxSwift.RxTimeInterval
import protocol RxSwift.ReactiveCompatible
import enum SiSYPHEBase.VerticalAlignment
import class SiSYPHEBase.SISLabel
import let SiSYPHEBase.QHeightStatus
import let SiSYPHEBase.QHeightScreen
import typealias SiSYPHEBase.Function

import UIKit
import RxCocoa
import SnapKit
import SwifterSwift
import FSCalendar


class CherishCalendarSelectorView: UIView {
    static let calendarSelectorViewHeight: CGFloat = QHeightStatus+274.fit+24
    private var activityTime: String = ""
    fileprivate let gregorian: NSCalendar! = NSCalendar(calendarIdentifier:NSCalendar.Identifier.gregorian)
    private let viewModel = CherishCalendarViewModel()
    private var specialDayList: [FocusConfigSpecialDayCalendarModel] = [FocusConfigSpecialDayCalendarModel]()
    let dateWithFormat = "yyyy-MM-dd"
    let minDateStr = "2023-01-01"
    var dissBlock: Function?
    var selectDateBlock: ((Date) ->Void)?
    var selectDate: Date? {
        didSet {
            if let selectDate = selectDate {
                self.calendar.select(selectDate)
                if selectDate.month == Date().month {
                    self.calendar.reloadData() //今天选中显示 '号数'，未选中显示'今'
                }
            }
        }
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
        self.bind()
        self.calendar.select(QSign.shared.getSystemTime())
        self.titleLabel.text = "\(self.calendar.currentPage.year)年\(self.calendar.currentPage.month)月"
        self.fetchSpecialDayData(date: QSign.shared.getSystemTime())
    }

    func fetchSpecialDayData(date: Date) {
        var dateStrs = [String]()
        let calendarCurrent = NSCalendar.current
        for index in 1 ... calendarCurrent.numberOfDaysInMonth(for: date) {
            let dayStr = (index >= 10 ? "\(index)" : "0\(index)")
            let monthStr = (date.month >= 10 ? "\(date.month)" : "0\(date.month)")
            let dateStr = "\(date.year)-\(monthStr)-\(dayStr)"
            dateStrs.append(dateStr)
        }
        self.viewModel.fetchSpecialDayDateList(dateStrs: dateStrs) { [weak self] list in
            guard let self = self else { return }
            self.specialDayList = list
            DispatchQueue.main.async {
                self.calendar.reloadData()
            }
        }

        let maxDate = QSign.shared.getSystemTime()
        if date.year == maxDate.year && date.month == maxDate.month {
            self.rightActionButton.isHidden = true
        } else {
            self.rightActionButton.isHidden = false
        }

        if let minDate = self.minDateStr.date(withFormat: self.dateWithFormat) {
            if date.year == minDate.year && date.month == minDate.month {
                self.leftActionButton.isHidden = true
            } else {
                self.leftActionButton.isHidden = false
            }
        }
    }

    required init?(coder aDecoder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    func bind() {
        self.backgoundView.rx.tapGesture().when(.recognized).subscribe(onNext: {[weak self] _ in
            guard let self = self else { return }
            self.diss()
        }).disposed(by: self.rx.disposeBag)
        self.leftActionButton.rx.tap
            .throttle(RxTimeInterval.milliseconds(500), latest: false, scheduler: MainScheduler.instance)
            .subscribe(onNext: { [weak self] (_) in
                guard let self = self else { return }
                if let previousMonth =  self.gregorian.date(byAdding: NSCalendar.Unit.month, value: -1, to: self.calendar.currentPage) {
                    self.calendar.setCurrentPage(previousMonth, animated: true)
                }
            }).disposed(by: self.rx.disposeBag)
        self.rightActionButton.rx.tap
            .throttle(RxTimeInterval.milliseconds(500), latest: false, scheduler: MainScheduler.instance)
            .subscribe(onNext: { [weak self] (_) in
                guard let self = self else { return }
                if let nextMonthDate = self.gregorian.date(byAdding: NSCalendar.Unit.month, value: 1, to: self.calendar.currentPage) {
                    self.calendar.setCurrentPage(nextMonthDate, animated: true)
                }
            }).disposed(by: self.rx.disposeBag)
    }

    func show() {
        self.isHidden = false
        self.backgoundImageView.snp.updateConstraints { make in
            make.top.equalTo(0)
        }
        UIView.animate(withDuration: 0.2) {
            self.backgroundColor = UIColor.black.withAlphaComponent(0.3)
        }
        UIView.animate(withDuration: 0.5) {
            self.superview?.layoutIfNeeded()
        }
    }

    func diss() {
        self.dissBlock?()
        self.backgoundImageView.snp.updateConstraints { make in
            make.top.equalTo(-CherishCalendarSelectorView.calendarSelectorViewHeight)
        }
        UIView.animate(withDuration: 0.2) {
            self.backgroundColor = UIColor.black.withAlphaComponent(0)
        }
        UIView.animate(withDuration: 0.3) {
            self.superview?.layoutIfNeeded()
        } completion: { _ in
            self.isHidden = true
        }
    }

    func viewLayout() {
        self.isHidden = true
        self.addSubview(self.backgoundImageView)
        self.backgoundImageView.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.top.equalTo(-CherishCalendarSelectorView.calendarSelectorViewHeight)
            make.height.equalTo(CherishCalendarSelectorView.calendarSelectorViewHeight)
        }

        self.backgoundImageView.addSubview(self.titleLabel)
        self.titleLabel.snp.makeConstraints { make in
            make.top.equalTo(QHeightStatus+12)
            make.centerX.equalToSuperview()
            make.right.equalTo(-100)
            make.left.equalTo(100)
            make.height.equalTo(24)
        }

        self.backgoundImageView.addSubview(self.leftActionButton)
        self.leftActionButton.snp.makeConstraints { (maker) in
            maker.left.equalTo(16)
            maker.centerY.equalTo(self.titleLabel)
            maker.width.height.equalTo(16)
        }
        self.leftActionButton.si.setEnlargeEdge(top: 10, bottom: 10, left: 5, right: 16)


        self.backgoundImageView.addSubview(self.rightActionButton)
        self.rightActionButton.snp.makeConstraints { (maker) in
            maker.right.equalTo(-16)
            maker.centerY.equalTo(self.titleLabel)
            maker.width.height.equalTo(16)
        }
        self.rightActionButton.si.setEnlargeEdge(top: 10, bottom: 10, left: 5, right: 16)

        self.backgoundImageView.addSubview(self.calendar)
        self.calendar.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.top.equalTo(self.titleLabel.snp.bottom).offset(20)
            make.bottom.equalTo(-24)
        }

        self.addSubview(self.backgoundView)
        self.backgoundView.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.top.equalTo(self.backgoundImageView.snp.bottom).offset(-24)
            make.bottom.equalToSuperview()
        }
    }

    lazy var calendar = FSCalendar().then {  calendar in
        calendar.backgroundColor = .clear
        calendar.appearance.weekdayFont = .xLight(12).fit
        calendar.appearance.weekdayTextColor = .black
        calendar.appearance.titleWeekendColor = .black
        calendar.headerHeight = 0.0
        calendar.appearance.titleFont = .xMedium(14).fit
        calendar.appearance.selectionColor = UIColor(hex: 0x046626)!
        calendar.appearance.titleTodayColor = .xD7A462
        calendar.appearance.todayColor = UIColor.clear
        calendar.appearance.subtitleDefaultColor = UIColor(hex: 0xc1c1c1)!
        calendar.appearance.todaySelectionColor = UIColor(hex: 0x046626)!
        calendar.appearance.titlePlaceholderColor = UIColor(hex: 0x999999)!
        calendar.placeholderType = .none
        calendar.appearance.eventDefaultColor = UIColor.xD7A462
        calendar.appearance.eventSelectionColor = UIColor.white
        calendar.appearance.eventOffset = CGPoint.init(x: 0, y: -2.5.fit)
        calendar.delegate = self
        calendar.dataSource = self
        calendar.register(FSCalendarActivityCell.self, forCellReuseIdentifier: "FSCalendarActivityCell")
    }
    
    lazy var backgoundImageView: UIImageView = {
        let backgoundImageView = UIImageView()
//        backgoundImageView.image = R.image.cherish_calendar_bg()
        backgoundImageView.contentMode = .scaleAspectFill
        backgoundImageView.isUserInteractionEnabled = true
        backgoundImageView.si.viewRadius(8)
        backgoundImageView.backgroundColor = .white
        return backgoundImageView
    }()

    lazy var backgoundView: UIView = {
        let backgoundView = UIView()
        return backgoundView
    }()

    lazy var titleLabel: SISLabel = {
        let titleLabel = SISLabel()
        titleLabel.font = .xMedium(16)
        titleLabel.verticalAlignment = .VerticalAlignmentMiddle
        titleLabel.textAlignment = .center
        titleLabel.backgroundColor = .clear
        titleLabel.textColor = UIColor.black
        return titleLabel
    }()

    lazy var leftActionButton:  UIButton = {
        let leftActionButton = UIButton()
        leftActionButton.setImage(R.image.calendarSelector_leftIcon(), for: .normal)
        return leftActionButton
    }()

    lazy var rightActionButton:  UIButton = {
        let rightActionButton = UIButton()
        rightActionButton.setImage(R.image.calendarSelector_rightIcon(), for: .normal)
        return rightActionButton
    }()
}


extension CherishCalendarSelectorView: FSCalendarDelegate, FSCalendarDataSource {
    func calendar(_ calendar: FSCalendar, cellFor date: Date, at position: FSCalendarMonthPosition) -> FSCalendarCell {
        return calendar.dequeueReusableCell(withIdentifier: "FSCalendarActivityCell", for: date, at: position)
    }

    func calendar(_ calendar: FSCalendar, didSelect date: Date, at monthPosition: FSCalendarMonthPosition) {
        let tempActivityTime = date.si.stringIOS15_4(withFormat: self.dateWithFormat)
        self.activityTime = tempActivityTime
        self.selectDateBlock?(date)
        self.diss()
    }

    func  calendarCurrentPageDidChange(_ calendar: FSCalendar) {
        self.titleLabel.text = "\(calendar.currentPage.year)年\(calendar.currentPage.month)月"
        self.fetchSpecialDayData(date: calendar.currentPage)
    }

    func calendar(_ calendar: FSCalendar, titleFor date: Date) -> String? {
        if self.gregorian.isDate(self.selectDate ?? Date(), inSameDayAs: date) {
            return nil
        } else {
            return self.gregorian.isDateInToday(date) ? "今" : nil
        }
    }

    func calendar(_ calendar: FSCalendar, numberOfEventsFor date: Date) -> Int {
        for model in self.specialDayList.filter({$0.whetherThereIsSpecialDay == true }) {
            if self.gregorian.isDate(model.date, inSameDayAs: date) {
                return 1
            }
        }
        return 0
    }

    func maximumDate(for calendar: FSCalendar) -> Date {
        return QSign.shared.getSystemTime()
    }

    func minimumDate(for calendar: FSCalendar) -> Date {
        return  self.minDateStr.date(withFormat: self.dateWithFormat) ?? QSign.shared.getSystemTime()
    }
}

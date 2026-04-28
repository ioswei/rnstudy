//
//  BrowseGoodsHistoryVC.swift
//  SISYPHE
//
//  Created by Link on 2022/5/9.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import class SiSYPHEOCLegacy.FSCalendarActivityCell
import protocol RxSwift.ReactiveCompatible
import enum SiSYPHEBase.PFFont
import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QWidthScreen
import UIKit
import FSCalendar
import MJRefresh
import SwiftUI
import SnapKit


class BrowseGoodsHistoryVC: SBaseViewController {
    let kCalendarTopHeight: CGFloat = 68
    let kCalendarBottomHeight: CGFloat = 34
    let kCalendarHeight: CGFloat = 205.fit
    let kCalendarFoldHeight: CGFloat = 69.fit
    let kGoodsCellWidth: CGFloat = (QWidthScreen-16*2-28*2)/3
    
    let viewModel = GoodsHistoryViewModel()
    
    lazy var topTitleView = HistoryTopCalendarView()
    
    lazy var bottomFoldView = UIView().then { view in
        view.backgroundColor = .white
        let topView = UIView().then { topView in
            topView.backgroundColor = .xFAFAFA
        }
        view.addSubview(topView)
        topView.snp.makeConstraints { make in
            make.top.left.right.equalToSuperview()
            make.height.equalTo(kCalendarBottomHeight-15)
        }
        view.addSubview(foldButton)
        foldButton.snp.makeConstraints { make in
            make.right.equalToSuperview().offset(-16)
            make.bottom.equalToSuperview()
            make.height.width.equalTo(30)
        }
    }
    
    lazy var foldButton = NoHighlightButton().then { button in
        button.backgroundColor = .xF0F0F0
        button.cornerRadius = 15
        button.setImage(EFIconFontSisypheTool.imageIconFont(.iconArrowUp, 16, .adapterColor("#999999")), for: .normal)
        button.setImage(EFIconFontSisypheTool.imageIconFont(.iconArrowDown, 16, .adapterColor("#999999")), for: .selected)
        button.borderColor = UIColor.adapterColor("#C1C1C1")
        button.borderWidth = 0.5
    }
    
    private var historyTime: String?
    fileprivate let gregorian: NSCalendar! = NSCalendar(calendarIdentifier:NSCalendar.Identifier.gregorian)
    
    /// 最小date
    var minDate: Date {
        let calendar = NSCalendar.current
        let date = calendar.date(byAdding: .day, value: -30, to: Date())!
        return date
    }
    
    lazy var calendar = FSCalendar().then {  calendar in
        calendar.backgroundColor = .xFAFAFA
        calendar.appearance.weekdayFont = .xRegular(12).fit
        calendar.appearance.weekdayTextColor = .black
        calendar.appearance.titleWeekendColor = .black
        calendar.headerHeight = 0.0
        calendar.appearance.titleFont = .xMedium(14).fit
        calendar.appearance.selectionColor = UIColor(hex: 0x206D36)!
        calendar.appearance.titleTodayColor = .xD7A462
        calendar.appearance.todayColor = UIColor.clear
        calendar.appearance.subtitleDefaultColor = UIColor(hex: 0xc1c1c1)!
        calendar.appearance.todaySelectionColor = UIColor(hex: 0x206D36)!
        calendar.appearance.titlePlaceholderColor = UIColor(hex: 0xc4c4c4)!
        calendar.placeholderType = .none
        calendar.appearance.eventDefaultColor = UIColor(hex: 0xc1c1c1)!
        calendar.appearance.eventSelectionColor = UIColor.white
        calendar.appearance.eventOffset = CGPoint.init(x: 0, y: -1.fit)
        calendar.delegate = self
        calendar.dataSource = self
        calendar.register(FSCalendarActivityCell.self, forCellReuseIdentifier: "FSCalendarActivityCell")
        calendar.frame = CGRect.init(x: 0, y: kCalendarTopHeight, width: QWidthScreen, height: kCalendarHeight)
    }

    lazy var topCalendarModuleView = UIView().then { (contentView) in
        contentView.addSubview(topTitleView)
        topTitleView.snp.makeConstraints { make in
            make.left.top.right.equalToSuperview()
            make.height.equalTo(68)
        }
        contentView.backgroundColor = .xFAFAFA
        contentView.frame = CGRect.init(x: 0, y: NavBarHeight, width: QWidthScreen, height: kCalendarTopHeight+kCalendarHeight+kCalendarBottomHeight)
        contentView.addSubview(self.calendar)
        
        contentView.addSubview(bottomFoldView)
        bottomFoldView.snp.makeConstraints { make in
            make.height.equalTo(kCalendarBottomHeight)
            make.bottom.left.right.equalToSuperview()
        }
    }
    
    lazy var collectionView: UICollectionView = {
        let layout = UICollectionViewFlowLayout()
        layout.minimumLineSpacing = 22
        layout.minimumInteritemSpacing = 28
        
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.addEmptyDataSet(collectionView)
        collectionView.backgroundColor = .clear
        collectionView.alwaysBounceVertical = true
        collectionView.showsVerticalScrollIndicator = false
        collectionView.contentInsetAdjustmentBehavior = .never
        collectionView.contentInset = UIEdgeInsets(top: 0, left: 0,
                                                   bottom: 10 , right: 0)
        collectionView.register(cellWithClass: MallGoodsCell.self)
        collectionView.register(supplementaryViewOfKind: UICollectionView.elementKindSectionHeader,
                                withClass: HistoryGoodsHeaderTitleView.self)
        collectionView.dataSource = self
        collectionView.delegate = self
        return collectionView
    }()
    
    lazy var collectionFooterView: UIView = {
        let view = UIView(frame: CGRect(x: 0, y: 0, width: QWidthScreen-32, height: 50))
        view.backgroundColor = .white
        let lable = UILabel().then { (label) in
            label.text = "到底了，仅展示近30天的足迹哦"
            label.textColor = .x999999
            label.font = PFFont.pingFangSCRegular.of(size: 12)
            view.addSubview(label)
            label.snp.makeConstraints { (make) in
                make.top.equalToSuperview().offset(20)
                make.centerX.equalToSuperview()
            }
        }
        
        let leftLine = UIView()
        view.addSubview(leftLine)
        leftLine.snp.makeConstraints { make in
            make.right.equalTo(lable.snp.left).offset(-8)
            make.centerY.equalTo(lable)
            make.height.equalTo(0.5)
            make.width.equalTo(64)
        }
        leftLine.layoutIfNeeded()
        leftLine.si.addGradientColor(colors: [UIColor.adapterColor("#C5C5C5", 0.6).cgColor,UIColor.x7A7A7A.cgColor], locations: [0,1], start: CGPoint(x: 0, y: 0), end: CGPoint(x: 1, y: 0))
        
        let rightLine = UIView()
        view.addSubview(rightLine)
        rightLine.snp.makeConstraints { make in
            make.left.equalTo(lable.snp.right).offset(8)
            make.centerY.equalTo(lable)
            make.height.equalTo(0.5)
            make.width.equalTo(64)
        }
        rightLine.layoutIfNeeded()
        rightLine.si.addGradientColor(colors: [UIColor.x7A7A7A.cgColor,UIColor.adapterColor("#C5C5C5", 0.6).cgColor], locations: [0,1], start: CGPoint(x: 0, y: 0), end: CGPoint(x: 1, y: 0))
        
        view.isHidden = true
        return view
    }()
    
    override func viewDidLoad() {
        super.viewDidLoad()
       
        self.pageViewName = "浏览历史页"
        self.customTitle = "浏览历史"
        self.view.backgroundColor = .white
        self.viewModel.queryMyFootprintTime()
        layoutUI()
        bind()
        
        calendar.select(Date())
        fetchSpecialDayData(date: calendar.currentPage)
        self.topTitleView.titleLabel.text = "\(calendar.currentPage.year)年\(calendar.currentPage.month)月"
        
        DispatchQueue.main.asyncAfter(deadline: DispatchTime.now()+0.05) { [weak self] in
            guard let self = self else { return }
            self.foldButton.isSelected = true
            self.foldCalendarView(isFold: self.foldButton.isSelected)
        }
    }
    
    func bind() {
        viewModel.timeListRelay.skip(1).subscribe(onNext: { [weak self] model in
            guard let self = self else { return }
            self.customTitle = "浏览历史（\(model.totalNumber)）"
//            if let selectDay = model.timeList.first {
//                let formatter = DateFormatter()
//                formatter.timeZone = TimeZone.current
//                formatter.dateFormat = "yyyy-MM-dd"
//                formatter.locale = Locale.init(identifier: "zh_Hans_CN")
//                formatter.calendar = Calendar.init(identifier: .iso8601)
//                self.calendar.select(formatter.date(from: selectDay))
//            }
//            self.calendar.reloadData()
//            self.collectionView.reloadData()
        }).disposed(by: rx.disposeBag)
        
        viewModel.goodsListRelay.skip(1).subscribe(onNext: { [weak self] model in
            guard let self = self else { return }
            self.collectionView.si.reloadData(.empty)
        }).disposed(by: rx.disposeBag)
        

        viewModel.resultObject.subscribe(onNext: { [weak self] action in
            guard let self = self else { return }
            switch action {
            case .lost:
                self.collectionView.si.reloadData(.lost)
            case .failed:
                self.collectionView.si.reloadData(.faild)
            default:
                break
            }
        }).disposed(by: self.rx.disposeBag)

        collectionView.emptyView.backgroundColor = collectionView.backgroundColor
        collectionView.emptyTapBlock = {[weak self] in
            guard let self = self else { return }
            self.refresh()
        }
        
        collectionView.si.addPullToRefresh { [weak self] in
            guard let self = self else { return }
            self.refresh()
        }
        
        collectionView.si.addInfiniteScrolling { [weak self] in
            guard let self = self else { return }
            self.viewModel.historyQuery(createTime: self.historyTime)
        }
        collectionView.mj_footer?.addSubview(collectionFooterView)
        
        viewModel.refreshStatus.asDriver().drive(onNext: { [weak self] (status) in
            self?.collectionFooterView.isHidden = true
            switch status {
            case .endHeaderRefresh:
                self?.collectionView.mj_header?.endRefreshing()
            case .endFooterRefresh:
                self?.collectionView.mj_footer?.endRefreshing()
            case .noMoreData:
                if self?.viewModel.groupGoodsArray.count ?? 0 > 0 {
                    self?.collectionView.si.closeLoading(true, true)
                    self?.collectionFooterView.isHidden = false
                }
            default:
                break
            }
        }).disposed(by: self.rx.disposeBag)
        
        topTitleView.leftButton.rx.tap.subscribe(onNext: { [weak self] in
            guard let self = self else { return }
            let calendar = NSCalendar.current
            let currentPage = calendar.date(byAdding: .month, value: -1, to: self.calendar.currentPage)!
            self.calendar.setCurrentPage(currentPage, animated: true)
            self.fetchSpecialDayData(date: currentPage)
        }).disposed(by: rx.disposeBag)
        
        topTitleView.rightButton.rx.tap.subscribe(onNext: { [weak self] in
            guard let self = self else { return }
            let calendar = NSCalendar.current
            let currentPage = calendar.date(byAdding: .month, value: 1, to: self.calendar.currentPage)!
            self.calendar.setCurrentPage(currentPage, animated: true)
            self.fetchSpecialDayData(date: currentPage)
        }).disposed(by: rx.disposeBag)
        
        foldButton.rx.tap.subscribe(onNext: { [weak self] in
            guard let self = self else { return }
            self.foldButton.isSelected = !self.foldButton.isSelected
            self.foldCalendarView(isFold: self.foldButton.isSelected)
        }).disposed(by: rx.disposeBag)
        
        viewModel.historyQuery(createTime: self.historyTime, showsLoading: true)
    }
    
    func layoutUI() {
        view.addSubview(topCalendarModuleView)
        view.addSubview(collectionView)
        collectionView.frame = CGRect(x: 16, y: topCalendarModuleView.bottom, width: QWidthScreen-32, height: QHeightScreen-topCalendarModuleView.bottom)
    }
    
    private func refresh() {
        self.historyTime = nil
        self.calendar.select(Date())
        self.viewModel.queryMyFootprintTime()
        self.viewModel.historyQuery(createTime: self.historyTime, isFirst: true)
    }
    
    func foldCalendarView(isFold: Bool) {
        if isFold { // 收起
            self.topCalendarModuleView.height = self.kCalendarFoldHeight+self.kCalendarBottomHeight+24.0
            self.calendar.scope = .week
            self.calendar.frame = CGRect(x: 0, y: 24, width: QWidthScreen, height: self.kCalendarFoldHeight)
            self.topTitleView.isHidden = true
            self.collectionView.frame = CGRect(x: 16, y: self.topCalendarModuleView.bottom, width: QWidthScreen-32, height: QHeightScreen-self.topCalendarModuleView.bottom)
        }else{ // 展开
            self.topCalendarModuleView.height = self.kCalendarHeight+self.kCalendarBottomHeight+self.kCalendarTopHeight
            self.calendar.scope = .month
            self.calendar.frame = CGRect(x: 0, y: self.kCalendarTopHeight, width: QWidthScreen, height: self.kCalendarHeight)
            self.topTitleView.isHidden = false
            self.collectionView.frame = CGRect(x: 16, y: self.topCalendarModuleView.bottom, width: QWidthScreen-32, height: QHeightScreen-self.topCalendarModuleView.bottom)
        }
    }
    
    override func leftAction() {
        super.leftAction()
    }
    
    func fetchSpecialDayData(date: Date) {
        let maxDate = calendar.today!
        self.topTitleView.rightButton.isEnabled = !(date.year == maxDate.year && date.month == maxDate.month)
        self.topTitleView.leftButton.isEnabled = !(date.year == minDate.year && date.month == minDate.month)
    }

}

extension BrowseGoodsHistoryVC: UICollectionViewDataSource, UICollectionViewDelegateFlowLayout {

    func numberOfSections(in collectionView: UICollectionView) -> Int {
        return self.viewModel.groupGoodsArray.count
    }

    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        return self.viewModel.groupGoodsArray[section].goods.count
    }

    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        let cell = collectionView.dequeueReusableCell(withClass: MallGoodsCell.self, for: indexPath)
        let goods = self.viewModel.groupGoodsArray[indexPath.section].goods[indexPath.row]
        cell.config(model: goods)
        cell.coverImageView.enableFindSimilarBooksGesture(cell)
        return cell

    }

    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout,
                        sizeForItemAt indexPath: IndexPath) -> CGSize {
        return MallGoodsCell.cellSize(model: self.viewModel.groupGoodsArray[indexPath.section].goods[indexPath.row])
    }

    func collectionView(_ collectionView: UICollectionView,
                        viewForSupplementaryElementOfKind kind: String,
                        at indexPath: IndexPath) -> UICollectionReusableView {
        if kind == UICollectionView.elementKindSectionHeader {
            let header = collectionView.dequeueReusableSupplementaryView(ofKind: kind,
                                                                         withClass: HistoryGoodsHeaderTitleView.self,
                                                                         for: indexPath)
            let timeDay: String = self.viewModel.groupGoodsArray[indexPath.section].createDay
            let formatter = DateFormatter()
            formatter.timeZone = TimeZone.current
            formatter.dateFormat = "yyyy-MM-dd"
            formatter.locale = Locale.init(identifier: "zh_Hans_CN")
            formatter.calendar = Calendar.init(identifier: .iso8601)
            let date = formatter.date(from: timeDay) ?? Date()
            header.titleLabel.text = "\(date.month)月\(date.day)日"
            return header
        }
        return UICollectionReusableView()
    }

    func collectionView(_ collectionView: UICollectionView,
                        layout collectionViewLayout: UICollectionViewLayout,
                        referenceSizeForHeaderInSection section: Int) -> CGSize {
        return CGSize(width: QWidthScreen, height: 56)
    }

    func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        let goods = self.viewModel.groupGoodsArray[indexPath.section].goods[indexPath.row]
        
        let vcModel = GoodsLinkModel(spuType: goods.spuType, spuCode: goods.spuCode, sourcePage: "浏览历史页")
        QLink.linkGoodsVC(from: vcModel)
        
    }
}

extension BrowseGoodsHistoryVC: FSCalendarDelegate, FSCalendarDataSource {
    func calendar(_ calendar: FSCalendar, cellFor date: Date, at position: FSCalendarMonthPosition) -> FSCalendarCell {
        return calendar.dequeueReusableCell(withIdentifier: "FSCalendarActivityCell", for: date, at: position)
    }

    func calendar(_ calendar: FSCalendar, didSelect date: Date, at monthPosition: FSCalendarMonthPosition) {
        let tempHistroyTime = date.si.stringIOS15_4(withFormat: "yyyy-MM-dd")
        if tempHistroyTime != self.historyTime {
            self.historyTime = tempHistroyTime
            collectionView.setContentOffset(CGPoint(x: 0, y: 0), animated: false)
            viewModel.historyQuery(createTime: self.historyTime, showsLoading: true, isFirst: true)
        }
    }
    
    func calendar(_ calendar: FSCalendar, shouldSelect date: Date, at monthPosition: FSCalendarMonthPosition) -> Bool {
        for dateStr in self.viewModel.timeListRelay.value.timeList {
            if self.gregorian.isDate(dateStr.date!, inSameDayAs: date) {
                return true
            }
        }
        QToast(message: "这一天没有足迹哦")
        return false
    }

    func  calendarCurrentPageDidChange(_ calendar: FSCalendar) {
        fetchSpecialDayData(date: calendar.currentPage)
        self.topTitleView.titleLabel.text = "\(calendar.currentPage.year)年\(calendar.currentPage.month)月"
    }

    func calendar(_ calendar: FSCalendar, titleFor date: Date) -> String? {
        return self.gregorian.isDateInToday(date) ? "今" : nil
    }

    func calendar(_ calendar: FSCalendar, numberOfEventsFor date: Date) -> Int {
        for dateStr in self.viewModel.timeListRelay.value.timeList {
            if self.gregorian.isDate(dateStr.date!, inSameDayAs: date) {
                return 1
            }
        }
        return 0
    }

    func maximumDate(for calendar: FSCalendar) -> Date {
        return calendar.today!
    }

    func minimumDate(for calendar: FSCalendar) -> Date {
        return self.minDate
    }
}



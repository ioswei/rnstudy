//
//  SIHWCalendarContentView.swift
//  SISYPHE
//
//  Created by 张传海 on 2024/6/12.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import Foundation
import SiSYPHEBase
import SiSYPHEUIKit

///节尾宽度
fileprivate let calendarFooterWidth = QWidthScreen - SpacingMacro.spacing_m * 2.0

/// 日期
struct CalendarDate: Hashable {
    var date: Date
    var isHidden: Bool = false
    let id: UUID
    
    init(date: Date) {
        self.id = UUID()
        self.date = date
    }
    
    func hash(into hasher: inout Hasher) {
        hasher.combine(id)
    }
    
    static func ==(lhs: CalendarDate, rhs: CalendarDate) -> Bool {
        return lhs.id == rhs.id
    }
}

extension Date {
    func startOfMonth() -> Date {
        let calendar = Calendar.current
        let components = calendar.dateComponents([.year, .month], from: self)
        return calendar.date(from: components)!
    }
    
    func endOfMonth() -> Date {
        let calendar = Calendar.current
        let components = DateComponents(month: 1, day: -1)
        return calendar.date(byAdding: components, to: self.startOfMonth())!
    }
    
    func daysInMonth() -> [Date] {
        var dates = [Date]()
        var date = self.startOfMonth()
        let endDate = self.endOfMonth()
        
        while date <= endDate {
            dates.append(date)
            date = Calendar.current.date(byAdding: .day, value: 1, to: date)!
        }
        return dates
    }
}

class SIHWCalendarContentView: UIView {
    
    /// 当前传入
    var currentDate: Date?
    /// 当前传入
    var currentDateStr: String?
    
    /// 点击回调
    var selectedItemBlock: ((SIHWCalendarListItemModel) -> Void)?
    
    /// 周
    let weeksName = ["一", "二", "三", "四", "五", "六", "日"]
    
    /// 周视图
    lazy var weekHeader = UIStackView().then { view in
        view.axis = .horizontal
        view.distribution = .equalSpacing
    }
    
    lazy var layout: UICollectionViewFlowLayout = {
        let layout = UICollectionViewFlowLayout()
        layout.minimumInteritemSpacing = SpacingMacro.spacing_xs
        layout.minimumLineSpacing = SpacingMacro.spacing_xs * 2.0
        layout.sectionInset = UIEdgeInsets(top: 0, left: SpacingMacro.spacing_m, bottom: 0, right: SpacingMacro.spacing_m)
        layout.sectionHeadersPinToVisibleBounds = true
        return layout
    }()
    
    lazy var collectionView: UICollectionView = {
        let view = UICollectionView(frame: .zero, collectionViewLayout: self.layout)
        view.delegate = self
        view.backgroundColor = .white
        view.showsVerticalScrollIndicator = false
        view.register(cellWithClass: SIHWCalendarCollectionCell.self)
        view.register(supplementaryViewOfKind: UICollectionView.elementKindSectionHeader, withClass: SIHWCalendarCollectionHeader.self)
        view.register(supplementaryViewOfKind: UICollectionView.elementKindSectionFooter, withClass: SIHWCalendarCollectionFooter.self)
        return view
    }()
    
    /// 加载状态
    private var isLoadingData = false
    
    /// 日历列表数据
    private var dataSourceDate = [[CalendarDate]]()
    
    var viewModel = SIHeavyweightListViewModel()
    
    /// 快照
    var snapshot = NSDiffableDataSourceSnapshot<String, CalendarDate>()
    var dataSource: UICollectionViewDiffableDataSource<String, CalendarDate>!
    
    //MARK: - init funcs
    override init(frame: CGRect) {
        super.init(frame: frame)
        mounted()
        viewLayout()
        bind()
        configureDataSource()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func mounted() {
        weeksName.forEach({
            let weekLabel = UILabel(text: $0)
            weekLabel.textColor = .color_text_icon_black_3
            weekLabel.font = .font_label_05_500()
            weekLabel.textAlignment = .center
            weekHeader.addArrangedSubview(weekLabel)
            weekLabel.snp.makeConstraints { make in
                make.size.equalTo(CGSize(width: 38.sfit, height: weekLabel.lineHeight))
            }
        })
    }
    
    func viewLayout() {
        addSubviews([weekHeader, collectionView])
        weekHeader.snp.makeConstraints { make in
            make.top.equalToSuperview()
            make.height.equalTo(30.sfit)
            make.left.equalToSuperview().offset(SpacingMacro.spacing_m)
            make.right.equalToSuperview().inset(SpacingMacro.spacing_m)
        }
        
        collectionView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets(top: 30.sfit, left: 0, bottom: 0, right: 0))
        }
        
    }
    
    func bind() {
        ///获取数据
        viewModel.refreshObject.subscribe(onNext: { [weak self] calendarData in
            guard let `self` = self else { return }
            if self.viewModel.calendarMax == nil {
                ///第一次获取日历区间
                // 加载当前月份数据
                self.loadInitialData()
                
            }
            if let max = (calendarData as? SIHWCalendarModel)?.maxDate, let min = (calendarData as? SIHWCalendarModel)?.minDate {
                self.viewModel.calendarMax = max
                self.viewModel.calendarMin = min
            }
            if let calendarModel = calendarData as? SIHWCalendarModel, let key = calendarModel.list.first?.releaseDate.slicing(from: 0, length: 6) {
                self.snapshot.reloadSections([key])
                self.collectionView.reloadData()
            }
        }).disposed(by: rx.disposeBag)
        
    }
    
    /// 设置起始月份
    public func setupCurrentDate(_ date: String) {
        let dateFormatter = DateFormatter()
        dateFormatter.dateFormat = "yyyyMMdd"
        dateFormatter.locale = Locale(identifier: "en_US_POSIX")
        dateFormatter.timeZone = TimeZone(secondsFromGMT: 0) // 根据需要设置时区
        var string = date
        if string.hasSuffix("99") && string.count > 2 {
            string =  String(string.dropLast(2)) + "01"
        }
        if let dateMat = dateFormatter.date(from: string) {
            // 初始化日历
            let calendar = Calendar.current
            if date.hasSuffix("99") {
                currentDate = calendar.date(from: calendar.dateComponents([.year, .month], from: dateMat))!
            } else {
                currentDate = dateMat
            }
        }
        
        currentDateStr = date
        viewModel.fetchCalendarData(currentDate?.string(withFormat: "yyyyMM") ?? Date().string(withFormat: "yyyyMM"))
    }
    
    //MARK: - datas
    // 加载当前月份数据
    private func loadInitialData() {
        if let current = currentDate {
            let currentMonth = current.startOfMonth()
            let newDates = currentMonth.daysInMonth().map { CalendarDate(date: $0) }
            let newInsert = self.insertBeforHidden(newDates)
            dataSourceDate.append(newInsert)
            
            // 初始化数据快照
            snapshot.deleteAllItems()
            if let key = newInsert.first?.date.string(withFormat: "yyyyMM"), !snapshot.sectionIdentifiers.contains([key]) {
                self.snapshot.appendSections([key])
                self.snapshot.appendItems(newInsert, toSection: key)
            }
            dataSource.apply(snapshot, animatingDifferences: false)
            
            /// 加载之后
            loadMoreData(1) {
                ///如果当前已经是最大日期
                self.loadMoreData(-1)
            }
            
        }
    }
    
    // 加载更多数据（前/后一个月）-1前 1后
    @objc private func loadMoreData(_ go: Int, _ apply: Bool = true, _ compelet: (() -> Void)? = nil) {
        guard !isLoadingData else { return }
        isLoadingData = true
        
        // 模拟加载前一个月的数据
        DispatchQueue.main.async {
            if let firstDate = self.dataSourceDate.first?.first?.date, let lastDate = self.dataSourceDate.last?.first?.date {
                // 获取当前 contentOffset
                let currentOffset = self.collectionView.contentOffset
                
                let previousMonth = Calendar.current.date(byAdding: .month, value: go, to: go < 0 ? firstDate : lastDate)!
                /// 判断是否超过日期限制
                if !self.checkDateLimit(previousMonth) {
                    self.isLoadingData = false
                    compelet?()
                    return
                }
                
                let newDates = previousMonth.daysInMonth().map { CalendarDate(date: $0) }
                let newInsert = self.insertBeforHidden(newDates)
                
                // 更新数据快照
                if let key = newInsert.first?.date.string(withFormat: "yyyyMM"), !self.snapshot.sectionIdentifiers.contains([key]) {
                    if go < 0 {
                        self.snapshot.insertSections([key], beforeSection: firstDate.string(withFormat: "yyyyMM"))
                    } else {
                        self.snapshot.appendSections([key])
                    }
                    self.snapshot.appendItems(newInsert, toSection: key)
                }
                
                if go < 0 {
                    ///之前
                    self.dataSourceDate.insert(newInsert, at: 0)
                } else {
                    self.dataSourceDate.append(newInsert)
                }
                
                self.dataSource.apply(self.snapshot, animatingDifferences: false)
                if go < 0 {
                    ///添加偏移高度
                    let newContentHeight = self.planInsertFirstSectionHeight(newInsert.count)
                    self.collectionView.contentOffset = CGPoint(x: currentOffset.x, y: currentOffset.y + newContentHeight)
                    self.collectionView.reloadData()
                }
                self.isLoadingData = false
            }
            
        }
    }
    
    /// 单元配置
    func configureDataSource() {
        ///cell
        dataSource = UICollectionViewDiffableDataSource<String, CalendarDate>(collectionView: collectionView) { (collectionView, indexPath, item) -> UICollectionViewCell? in
            let cell = collectionView.dequeueReusableCell(withClass: SIHWCalendarCollectionCell.self, for: indexPath)
            
            let cellDate = item.date
            let isSameDay = Calendar.current.isDate(cellDate, inSameDayAs: QSign.shared.getSystemTime())
            cell.setDate("\(isSameDay ? "今" : "\(cellDate.day)")")
            
            let dateDayFormatter = DateFormatter()
            dateDayFormatter.dateFormat = "yyyyMMdd"
            let day = dateDayFormatter.string(from: cellDate)
            let month = day.slicing(from: 0, length: 6) ?? ""
            let models = self.viewModel.calendarMap[month]?.list as? [SIHWCalendarListItemModel]
            let model = models?.first(where: { $0.releaseDate == day })
            cell.setModel(model)
            ///每行的分割线
            if cellDate.weekday == 1 {
                cell.addBottomLine()
            } else {
                cell.removeBottomLine()
            }
            cell.isHidden = item.isHidden
            ///当前是否传入日期
            if let dateStr = self.currentDateStr, dateStr.hasSuffix("99") {
                cell.setSelectedDate(false)
            } else {
                cell.setSelectedDate(Calendar.current.isDate(self.currentDate ?? Date(), inSameDayAs: cellDate))
            }
            return cell
        }
        
        ///节头
        dataSource.supplementaryViewProvider = { (collectionView, kind, indexPath) -> UICollectionReusableView? in
            if kind == UICollectionView.elementKindSectionHeader {
                let header = collectionView.dequeueReusableSupplementaryView(ofKind: kind, withClass: SIHWCalendarCollectionHeader.self, for: indexPath)
                header.updateDate(self.dataSourceDate[indexPath.section].first?.date)
                return header
            } else if kind == UICollectionView.elementKindSectionFooter {
                ///节尾
                let footer = collectionView.dequeueReusableSupplementaryView(ofKind: kind, withClass: SIHWCalendarCollectionFooter.self, for: indexPath)
                
                let date = self.dataSourceDate[indexPath.section].first?.date
                let key = date?.string(withFormat: "yyyyMM") ?? ""
                let models = self.viewModel.calendarMap[key]?.moreList as? [SIHWCalendarListItemModel] ?? []
                footer.updateModels(models)
                footer.updateTitle(date)
                footer.tapItemBlock = { [weak self] item in
                    guard let `self` = self else { return }
                    ///敬请期待 的点击
                    self.selectedItemBlock?(item)
                }
                return footer
            }
            return nil
        }
        
    }
    
    /// 给当前月前面插入占位 空日期
    /// - Parameter newDates: 月天
    /// - Returns: 新组
    func insertBeforHidden(_ newDates: [CalendarDate]) -> [CalendarDate] {
        var news = newDates
        if let first = newDates.first {
            ///获取1号是星期几
            var weekday = first.date.weekday
            weekday = weekday == 1 ? 6 : weekday - 2
            for _ in 0..<weekday {
                ///插入站位日期
                var hiddenDate = CalendarDate(date: Date())
                hiddenDate.date = first.date
                hiddenDate.isHidden = true
                news.insert(hiddenDate, at: 0)
            }
        }
        return news
    }
    
    /// 检查日期是否在范围内
    /// - Parameter date: 日期
    func checkDateLimit(_ date: Date) -> Bool {
        guard let current = date.string(withFormat: "yyyyMM").int else { return false }
        guard let max = viewModel.calendarMax?.slicing(from: 0, length: 6)?.int else { return true }
        guard let min = viewModel.calendarMin?.slicing(from: 0, length: 6)?.int else {
            return current <= max
        }
        if current <= max && current >= min {
            return true
        } else {
            return false
        }
    }
    
    /// 计算新增月份高度
    /// - Parameter count: 天数
    /// - Returns: 高度
    func planInsertFirstSectionHeight(_ count: Int) -> CGFloat {
        let sections = (count / 7 + (count % 7 > 0 ? 1 : 0)).cgFloat
        let itemsHeight = SIHWCalendarCollectionCell.cellSize().height * sections
        let itemsSpacings = SpacingMacro.spacing_m * (sections - 1)
        return SIHWCalendarCollectionHeader.headerHeight() + SIHWCalendarCollectionFooter.footerMinHeight() + itemsHeight + itemsSpacings
    }
    
}

//MARK: - <UICollectionViewDelegateFlowLayout, UIScrollViewDelegate>
extension SIHWCalendarContentView: UICollectionViewDelegateFlowLayout, UIScrollViewDelegate {
    
    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, referenceSizeForHeaderInSection section: Int) -> CGSize {
        return CGSize(width: QWidthScreen - SpacingMacro.spacing_m * 2.0, height: SIHWCalendarCollectionHeader.headerHeight())
    }
    
    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, referenceSizeForFooterInSection section: Int) -> CGSize {
        ///节尾 敬请期待高度
        let key = self.dataSourceDate[section].first?.date.string(withFormat: "yyyyMM") ?? ""
        let models = self.viewModel.calendarMap[key]?.moreList as? [SIHWCalendarListItemModel]
        
        return models?.isEmpty ?? true ? CGSize(width: calendarFooterWidth, height: SIHWCalendarCollectionFooter.footerMinHeight()) : CGSize(width: calendarFooterWidth, height: SIHWCalendarCollectionFooter.footerHeight(models?.count ?? 1))
    }
    
    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, sizeForItemAt indexPath: IndexPath) -> CGSize {
        return SIHWCalendarCollectionCell.cellSize()
    }
    
    func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        ///日历列表点击
        if let cell = collectionView.cellForItem(at: indexPath) as? SIHWCalendarCollectionCell, let model = cell.model as? SIHWCalendarListItemModel {
            selectedItemBlock?(model)
        } else {
            si.makeToast("今天没有重磅发布哦～", .prompt)
        }
    }
    
    // 滚动到顶部时触发加载更多
    func scrollViewDidScroll(_ scrollView: UIScrollView) {
        ///前一个月
        if scrollView.contentOffset.y < 500 && !isLoadingData {
            loadMoreData(-1)
        }
        ///后一个月
        if scrollView.contentOffset.y + 500 > scrollView.contentSize.height && !isLoadingData {
            loadMoreData(1)
        }
    }
    
    func scrollViewDidEndDecelerating(_ scrollView: UIScrollView) {
        fetchVisibleCalendarDate()
    }
    
    func scrollViewDidEndDragging(_ scrollView: UIScrollView, willDecelerate decelerate: Bool) {
        if !decelerate {
            fetchVisibleCalendarDate()
        }
    }
    
    func fetchVisibleCalendarDate() {
        if let indexPath = collectionView.indexPathsForVisibleItems.first {
            ///加载当前屏幕内第一月数据
            if let month = dataSourceDate[indexPath.section].first?.date.string(withFormat: "yyyyMM") {
                viewModel.fetchCalendarData(month)
            }
            ///加载相邻后一月数据
            if let month = dataSourceDate[safe:indexPath.section + 1]?.first?.date.string(withFormat: "yyyyMM") {
                viewModel.fetchCalendarData(month)
            }
        }
    }
    
    /// 状态栏点击返回到顶部
    func scrollViewShouldScrollToTop(_ scrollView: UIScrollView) -> Bool {
        return false
    }
}

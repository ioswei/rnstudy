//
//  IndexCulturalActivityViewController.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/11/2.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import class RxSwift.Observable
import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QHeightTabbar
import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QHeight
import let SiSYPHEBase.QNotification
import let SiSYPHEBase.QWidthScreen
import RxSwift
import UIKit
import JXSegmentedView
import RxCocoa
import SnapKit
import SwifterSwift
import Then
import SiSYPHEBase

class IndexCulturalActivityViewController: FocusBaseVC {
    private let viewModel = CulturalActivitiesListViewModel()
    private var selectCityName: String = "全国"
    override func viewDidLoad() {
        super.viewDidLoad()
        self.pageViewName = "文化活动频道页"
        self.isHiddenCustomNavBarView = true
        self.viewLayout()
        self.bind()
    }

    override func viewDidLayoutSubviews() {
        super.viewDidLayoutSubviews()
        self.collectionView.emptyDataSetView { [weak self] (emptyDataSetView) in
            guard let self = self else { return }
            self.allCityButton.removeFromSuperview()
            if let view = emptyDataSetView.subviews.first {
                if view.frame.maxY > 0 {
                    emptyDataSetView.addSubview(self.allCityButton)
                    self.allCityButton.frame = CGRect.init(x: (QWidthScreen-96)/2.0, y: view.frame.maxY + 28, width: 96, height: 32)
                } else {
                    DispatchQueue.main.asyncAfter(deadline: .now()+0.25) {
                        emptyDataSetView.addSubview(self.allCityButton)
                        self.allCityButton.frame = CGRect.init(x: (QWidthScreen-96)/2.0, y: view.frame.maxY + 28, width: 96, height: 32)
                    }
                }
            }
        }
    }

    func viewLayout() {
        self.view.backgroundColor = .clear
        self.view.addSubview(self.collectionView)
        self.collectionView.snp.makeConstraints { (maker) in
            maker.leading.trailing.bottom.equalToSuperview()
            maker.top.equalTo(FocusHeaderSearchView.height)
        }
        self.collectionView.showSkeleton(usingColor: UIColor(hex: 0xf2f2f2)!, transition: .none)
    }

    func bind() {
        FocusViewModel.shared.focusConfigModelVariable.asDriver().skip(0).drive(onNext: { [weak self](_) in
            let color = UIColor.black
            self?.allCityButton.setTitleColor(color, for: .normal)
            self?.allCityButton.layer.borderColor = color.cgColor
        }).disposed(by: rx.disposeBag)
        NetwrokMonitor.shared.status.bind { [weak self] (status) in
            guard let self = self else { return }
            if status != .reachable && self.viewModel.dataActivitiesListVariable.value.list?.count ?? 0 <= 0 {
//                self.collectionView.emptyState = (.lost, { () in })
                self.collectionView.si.reloadDataWithStyle(.lost, nil)
                self.allCityButton.isHidden = true
                self.collectionView.emptyDataSetView { (emptyDataSetView) in
                    emptyDataSetView.isHidden = false
                }
            }
        }.disposed(by: self.rx.disposeBag)

        self.collectionView.si.addPullToRefresh { [weak self] in
            guard let self = self else { return }
            self.fetchData()
        }
        self.collectionView.si.addInfiniteScrolling { [weak self] in
            guard let self = self else { return }
            self.fetchData(isRefresh: false)
        }
        self.viewModel.dataActivitiesListVariable.asDriver().skip(1).drive(onNext: { [weak self](model) in
            guard let self = self else { return }
            let dataSourceCount = self.viewModel.dataActivitiesListVariable.value.list?.count ?? 0
            self.allCityButton.isHidden = dataSourceCount > 0
            DispatchQueue.main.async {
                self.collectionView.si.reloadDataWithStyle(.empty, "当前暂无文化活动")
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
                        self.collectionView.hideSkeleton()
                        self.collectionView.si.closeLoading()
                        self.collectionView.si.closeLoading(false, false)
                    case .endFooterRefresh:
                        self.collectionView.hideSkeleton()
                        self.collectionView.si.closeLoading()
                    case .noMoreData:
                        self.collectionView.si.closeLoading(true, false)
                    default:
                        break
                    }
                }
            }).disposed(by: rx.disposeBag)
        self.fetchData()
    }

    func fetchData(isRefresh: Bool = true) {
        /// 聚焦ViewModel
        self.viewModel.fetchCulturalActivitiesList(firstPage: isRefresh,
                                                   activityTime: nil,
                                                   cityName: self.selectCityName,
                                                   listPage: .focus)
    }

    func scrollViewRestoration(animated: Bool = true) {
        self.collectionView.safeScrollToItem(at: IndexPath(row: 0, section: 0), at: .bottom, animated: animated)
    }

    lazy var collectionView: UICollectionView = {
        let layout = WaterfallMutiSectionFlowLayout()
        layout.delegate = self

        let collectionView = UICollectionView(frame: self.view.bounds, collectionViewLayout: layout)
        collectionView.alwaysBounceVertical = true
        collectionView.showsVerticalScrollIndicator = false
        collectionView.register(cellWithClass: IndexCulturalActivityCell.self)
        collectionView.register(cellWithClass: IndexCulturalActivitySkeletonCell.self)
        collectionView.register(supplementaryViewOfKind: UICollectionView.elementKindSectionHeader, withClass: IndexCulturalActivityCityHeaderView.self)
        collectionView.register(supplementaryViewOfKind: UICollectionView.elementKindSectionFooter, withClass: UICollectionReusableView.self)
        collectionView.dataSource = self
        collectionView.delegate = self
        collectionView.si.collectionViewDefault()
        collectionView.backgroundColor = .clear
        collectionView.accessibilityValue = kFocusContentListValue
//        collectionView.emptyMessage = "当前暂无文化活动"
        collectionView.isSkeletonable = true
        collectionView.contentInset = UIEdgeInsets.init(top: 0, left: 0, bottom: QHeightBottom+QHeightTabbar+12, right: 0)
        collectionView.emptyDataSetView { (emptyDataSetView) in
            emptyDataSetView.frame = CGRect.init(x: 0, y: 69, width: QWidthScreen, height: QHeightScreen-69)
            emptyDataSetView.isHidden = true
        }
        collectionView.backgroundColor = .xFAFAFA
        return collectionView
    }()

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
        button.rx.tap.subscribe(onNext: { [weak self] (_) in
            guard let self = self else { return }
            self.selectCityName = "全国"
            DispatchQueue.main.asyncAfter(deadline: .now() + 0.05) {
                self.fetchData(isRefresh: true)
            }
        }).disposed(by: self.rx.disposeBag)
        return button
    }()

    deinit {
        QNotification.removeObserver(self)
    }
}

extension IndexCulturalActivityViewController: UICollectionViewDataSource, UICollectionViewDelegateFlowLayout {
    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        return self.viewModel.dataActivitiesListVariable.value.list?.count ?? 0
    }

    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        let cell = collectionView.dequeueReusableCell(withClass: IndexCulturalActivityCell.self, for: indexPath)
        if let activityModel = self.viewModel.dataActivitiesListVariable.value.list?[indexPath.item] {
            cell.config(model: activityModel)
        }
        cell.selectCityBlock = { [weak self] (cityName) in
            guard let self = self else { return }
            let cityCulturalActivityVC = CityCulturalActivityVC()
            cityCulturalActivityVC.selectCityName = cityName
            self.navigationController?.pushViewController(cityCulturalActivityVC)
        }
        return cell
    }

    func collectionView(_ collectionView: UICollectionView, viewForSupplementaryElementOfKind kind: String, at indexPath: IndexPath) -> UICollectionReusableView {
        if kind == UICollectionView.elementKindSectionHeader {
            let header = collectionView.dequeueReusableSupplementaryView(ofKind: kind, withClass: IndexCulturalActivityCityHeaderView.self, for: indexPath)
            header.updateCity(name: self.selectCityName)
            header.cityActionBlock = { [weak self] in
                guard let self = self else { return }
                let cityVC = SwitchCityVC()
                cityVC.pageViewType = .culturalActivities
                cityVC.citySelectClosure = {[weak self] (model) in
                    guard let self = self else { return }
                    let newSelectCityName = model.cityAddressName.replacingOccurrences(of: "市", with: "")
                    if newSelectCityName != self.selectCityName {
                        self.selectCityName = newSelectCityName
                        DispatchQueue.main.asyncAfter(deadline: .now() + 0.05) {
                            self.fetchData(isRefresh: true)
                        }
                    }
                }
                self.navigationController?.pushViewController(cityVC)
                QAnalytics.eventAnalytics(click: SysAnalyticsCulturalActivitiesEventName.xxfactivity_list_channel_city)
            }
            header.calendarActionBlock = { [weak self] in
                guard let self = self else { return }
                let calendarCulturalActivityVC = CalendarCulturalActivityVC()
                calendarCulturalActivityVC.selectCityName = self.selectCityName
                self.navigationController?.pushViewController(calendarCulturalActivityVC)
                QAnalytics.eventAnalytics(click: SysAnalyticsCulturalActivitiesEventName.xxfactivity_list_channel_calendar)
            }
            return header
        } else {
            let footer = collectionView.dequeueReusableSupplementaryView(ofKind: kind, withClass: UICollectionReusableView.self, for: indexPath)
            return footer
        }
    }

    func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        if !collectionView.sk.isSkeletonActive {
            if let activityModel = self.viewModel.dataActivitiesListVariable.value.list?[indexPath.item] {
                let activityDetailVC = CulturalActivityDetailVC()
                activityDetailVC.activityId = activityModel.activityId
                self.navigationController?.pushViewController(activityDetailVC)

                let params = ["index": "\(indexPath.item)", "activityId": activityModel.activityId]
                QAnalytics.eventAnalytics(click: SysAnalyticsCulturalActivitiesEventName.xxfactivity_list_channel_card, params)
            }
        }
    }

    func scrollViewWillBeginDragging(_ scrollView: UIScrollView) {
        self.exposureEvent()
    }

    func exposureEvent() {
        for cell in self.collectionView.visibleCells {
            if  let indexPath = self.collectionView.indexPath(for: cell) {
                if indexPath.item < self.viewModel.dataActivitiesListVariable.value.list?.count ?? 0  {
                    let activityModel = self.viewModel.dataActivitiesListVariable.value.list?[indexPath.item]
                    let params = ["index": "\(indexPath.item)", "activityId": activityModel?.activityId ?? ""]
                    QAnalytics.eventAnalytics(click: SysAnalyticsExposureName.xxfactivity_list_channel_explod_card, params)
                }
            }
        }
    }
    
    func scrollViewDidScroll(_ scrollView: UIScrollView) {
        self.sub_scrollViewDidScroll(scrollView)
    }
}

extension IndexCulturalActivityViewController: WaterfallMutiSectionDelegate {
    func referenceSizeForHeader(collectionView collection: UICollectionView, layout: WaterfallMutiSectionFlowLayout, section: Int) -> CGSize {
        return IndexCulturalActivityCityHeaderView.size
    }

    func heightForRowAtIndexPath(collectionView collection: UICollectionView, layout: WaterfallMutiSectionFlowLayout, indexPath: IndexPath, itemWidth: CGFloat) -> CGFloat {
        if collection.sk.isSkeletonActive {
            return IndexCulturalActivitySkeletonCell.cellSize(type: indexPath.item).height
        }
        if let activityModel = self.viewModel.dataActivitiesListVariable.value.list?[indexPath.item] {
            return IndexCulturalActivityCell.cellSize(model: activityModel).height
        }
        return 0
    }

    func columnNumber(collectionView collection: UICollectionView, layout: WaterfallMutiSectionFlowLayout, section: Int) -> Int {
        return 2
    }

    func lineSpacing(collectionView collection: UICollectionView, layout: WaterfallMutiSectionFlowLayout, section: Int) -> CGFloat {
        return 12
    }

    func interitemSpacing(collectionView collection: UICollectionView, layout: WaterfallMutiSectionFlowLayout, section: Int) -> CGFloat {
        return 7
    }

    func insetForSection(collectionView collection: UICollectionView, layout: WaterfallMutiSectionFlowLayout, section: Int) -> UIEdgeInsets {
        return UIEdgeInsets.init(top: 0, left: 16, bottom: QHeightTabbar+QHeightBottom + 20, right: 16)
    }
}

extension IndexCulturalActivityViewController: SkeletonCollectionViewDataSource {
    func collectionSkeletonView(_ skeletonView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        return 6
    }

    func collectionSkeletonView(_ skeletonView: UICollectionView, cellIdentifierForItemAt indexPath: IndexPath) -> ReusableCellIdentifier {
        return String(describing: IndexCulturalActivitySkeletonCell.self)
    }

    func collectionSkeletonView(_ skeletonView: UICollectionView, supplementaryViewIdentifierOfKind: String, at indexPath: IndexPath) -> ReusableCellIdentifier? {
        if supplementaryViewIdentifierOfKind == UICollectionView.elementKindSectionHeader {
            return String(describing: IndexCulturalActivityCityHeaderView.self)
        }
        return String(describing: UICollectionReusableView.self)
    }

    func collectionSkeletonView(_ skeletonView: UICollectionView, skeletonCellForItemAt indexPath: IndexPath) -> UICollectionViewCell? {
        let cell =  skeletonView.dequeueReusableCell(withClass: IndexCulturalActivitySkeletonCell.self, for: indexPath)
        cell.updateLayout(type: indexPath.item)
        cell.cityMarkImageView.isHidden = !(indexPath.item == 1)
        cell.cityButton.isHidden = !(indexPath.item == 1)
        return cell
    }
}

extension IndexCulturalActivityViewController: JXSegmentedListContainerViewListDelegate {
    func listView() -> UIView {
        return self.view
    }
}

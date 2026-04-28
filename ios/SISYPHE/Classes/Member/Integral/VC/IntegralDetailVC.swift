//
//  IntegralDetailVC.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/9/26.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QWidthScreen

import UIKit
import RxCocoa
import GKPageScrollView
import JXSegmentedView
import SiSYPHEUIKit
import Then

class IntegralDetailVC: SBaseViewController {

    lazy var pageScrollView = GKPageScrollView(delegate: self).then { scrollView in
        scrollView.backgroundColor = .xFAFAFA
        scrollView.mainTableView.backgroundColor = .xFAFAFA
        scrollView.isLazyLoadList = true
        scrollView.ceilPointHeight = 0
        scrollView.isAllowListRefresh = true
    }

    let headerView = IntegralDetailHeaderView()

    private let dataSource = JXSegmentedTitleDataSource()
    private let listTypes: [IntegralListType] = [.all, .gain, .consume, .expire]
    
    lazy var segmentedView = JXSegmentedView().then { segmentedView in
        segmentedView.frame = CGRect(x: SpacingMacro.spacing_m, y: 32.sfit, width: QWidthScreen - SpacingMacro.spacing_m * 2.0, height: 40.sfit)
        dataSource.titles = self.listTypes.map({ $0.description })
        dataSource.titleNormalColor = .x7A7A7A
        dataSource.titleSelectedColor = .black
        dataSource.titleSelectedFont = .font_label_01_500()
        dataSource.titleNormalFont = .font_label_01_400()
        dataSource.itemWidth = (QWidthScreen - SpacingMacro.spacing_m * 2.0) / 4
        dataSource.itemSpacing = 0
        dataSource.reloadData(selectedIndex: 0)
        segmentedView.dataSource = dataSource
        segmentedView.delegate = self
        let indicator = JXSegmentedIndicatorLineView()
        indicator.verticalOffset = 8.sfit
        indicator.indicatorWidth = 12.sfit
        indicator.indicatorHeight = 2
        indicator.cornerRadius = 1
        indicator.indicatorColor = UIColor.color_line_brand_primary
        segmentedView.indicators = [indicator]
        segmentedView.contentScrollView = self.pageScrollView.listContainerView.scrollView
    }
    
    var currentYear = Calendar.current.component(.year, from: Date())
    
    lazy var choseDateButton = SITextButton(size: .M).then { button in
        button.setImage(SIKitIcon(.fitter), .normal)
        button.setTitle("年份筛选：\(currentYear)", .normal, .center)
        button.setColor(.color_text_icon_brand_primary, .normal)
        button.addTarget(self, action: #selector(choseDateClick), for: .touchUpInside)
    }
    
    lazy var datePickerPop = IntegralYearPicker().then { pickerPop in
        pickerPop.resultClosure = { [weak self] year in
            guard let self = self else { return }
            self.choseDateButton.setTitle("年份筛选：\(year)", .normal, .center)
            self.currentYear = year
            for type in self.listTypes {
                let vc = self.childList[type]
                vc?.year = year
            }
        }
    }
    
    lazy var contView = UIView()

    lazy var childList = [IntegralListType: IntegralListVC]()
    
    let viewModel = IntegralDetailViewModel()
    
    override func viewDidLoad() {
        super.viewDidLoad()
        self.pageViewName = "积分明细"
        self.customTitle = "积分明细"
        self.customRightTitle = "规则说明"
        self.view.backgroundColor = .xFAFAFA
        self.view.addSubview(self.pageScrollView)
        self.pageScrollView.snp.makeConstraints { maker in
            maker.leading.trailing.bottom.equalToSuperview()
            maker.top.equalTo(self.customNavBarView.snp.bottom)
        }
        self.pageScrollView.reloadData()
        self.bind()
        contView.frame = CGRect(x: 0, y: 0, width: QWidthScreen, height: 72.sfit)
        contView.addSubview(segmentedView)
        contView.addSubview(choseDateButton)
        choseDateButton.snp.makeConstraints { make in
            make.right.equalToSuperview().offset(-SpacingMacro.spacing_m)
            make.top.equalToSuperview().offset(SpacingMacro.spacing_xs)
        }
        
    }
    
    func bind() {
        self.viewModel.statisticsRelay.subscribe(onNext: { [weak self] model in
            guard let self = self else { return }
            self.headerView.config(model)
        }).disposed(by: self.rx.disposeBag)
        
        self.viewModel.fetchIntegralStatistics()
    }
    
    override func rightAction() {
        let webVC = QWebVC()
        webVC.naviTitle = "积分规则说明"
        webVC.urlString = QWebUrl.integralRule
        self.navigationController?.pushViewController(webVC, animated: true)
    }
    
    @objc func choseDateClick() {
        datePickerPop.show()
    }
}

extension IntegralDetailVC: JXSegmentedViewDelegate {
    func segmentedView(_ segmentedView: JXSegmentedView, didClickSelectedItemAt index: Int) {
        switch index {
        case 0:
            Tracker.track(event: SysAnalyticsCulturalActivitiesEventName.xxfrewardpoints_record_all.rawValue)
            Tracker.track(event: SysAnalyticsExposureName.xxfrewardpoints_record_explod_all.rawValue)
        case 1:
            Tracker.track(event: SysAnalyticsCulturalActivitiesEventName.xxfrewardpoints_record_get.rawValue)
            Tracker.track(event: SysAnalyticsExposureName.xxfrewardpoints_record_explod_got.rawValue)
        case 2:
            Tracker.track(event: SysAnalyticsCulturalActivitiesEventName.xxfrewardpoints_record_use.rawValue)
            Tracker.track(event: SysAnalyticsExposureName.xxfrewardpoints_record_explod_use.rawValue)
        case 3:
            Tracker.track(event: SysAnalyticsCulturalActivitiesEventName.xxfrewardpoints_record_expire.rawValue)
            Tracker.track(event: SysAnalyticsExposureName.xxfrewardpoints_record_explod_expire.rawValue)
        default:
            break
        }
        pageScrollView.listContainerView.didClickSelectedItem(at: index)
    }
}

extension IntegralDetailVC: GKPageScrollViewDelegate {
    func headerView(in pageScrollView: GKPageScrollView) -> UIView {
        return self.headerView
    }

    func segmentedView(in pageScrollView: GKPageScrollView) -> UIView {
        return contView
    }

    func numberOfLists(in pageScrollView: GKPageScrollView) -> Int {
        return self.listTypes.count
    }

    func pageScrollView(_ pageScrollView: GKPageScrollView,
                        initListAtIndex index: Int) -> GKPageListViewDelegate {
        let type = self.listTypes[index]
        if let listVC = self.childList[type] {
            return listVC
        }
        let listVC = IntegralListVC()
        listVC.listType = type
        listVC.year = self.currentYear
        listVC.customNavBarView.isHidden = true
        self.childList[type] = listVC
        return listVC
    }
}

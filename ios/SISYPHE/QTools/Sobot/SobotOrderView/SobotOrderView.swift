//
//  SobotOrderView.swift
//  SISYPHE
//
//  Created by trimaximus on 2020/11/9.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QWidthScreen
import UIKit
import JXSegmentedView

enum SobotOrderViewType: Int {
    case online = 1 // 线上
    case Offline = 2 // 线下
    case integral = 3 // 积分

    var showName: String {
        switch self {
        case .online:
            return "线上订单"
        case .Offline:
            return "线下订单"
        case .integral:
            return "积分订单"
        }
    }
}

class SobotOrderView: QModalView {

    let viewModel = SobotOrderViewModel()

    var selectOrderClosure: ((OrderListModel) -> Swift.Void)?
    var selectOfflineOrderClosure: ((MyOrderOfflineModel) -> Swift.Void)?
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        backgroundColor = .xBlack(0.3)
        backViewHeight = QHeightScreen * (582.0 / 812.0)
    }

    override func viewLayout() {
        super.viewLayout()
        titleLabel.text = "请选择您要咨询的订单"
        titleLabel.font = .xMedium(16)
        titleLabel.textColor = .black
        titleLabel.snp.updateConstraints { make in
            make.top.equalTo(24)
            make.height.equalTo(20)
        }
        
        lineView.isHidden = true
        
        backView.addSubview(rootTypeSegmentedView)
        backView.addSubview(topLineView)
        backView.addSubview(rootListContainerView)
        
        rootTypeSegmentedView.listContainer = rootListContainerView
        rootTypeSegmentedView.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.top.equalTo(self.titleLabel.snp.bottom).offset(14)
            make.height.equalTo(44)
        }
        
        topLineView.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.top.equalTo(self.rootTypeSegmentedView.snp.bottom)
            make.height.equalTo(8)
        }
        
        rootListContainerView.snp.makeConstraints { make in
            make.bottom.left.right.equalToSuperview()
            make.top.equalTo(self.topLineView.snp.bottom)
        }
    }

    // MARK: - Lazy

    private lazy var topLineView = UIView().then { view in
        view.backgroundColor = .xFAFAFA
    }
    
    /// 顶部的segmente
    fileprivate lazy var rootTypeSegmentedView: JXSegmentedView = {
        let view = JXSegmentedView()
        view.backgroundColor = .white
        view.contentEdgeInsetLeft = 16
        view.contentEdgeInsetRight = 16
        let indicator = JXSegmentedIndicatorLineView()
        indicator.verticalOffset = 0
        indicator.indicatorHeight = 2
        indicator.si.viewRadius(1)
        indicator.indicatorColor = .adapterColor("#046626")
        view.backgroundColor = .white
        view.indicators = [indicator]
        view.dataSource = self.rootTopTitles
        view.delegate = self
        view.clipsToBounds = false
        view.layer.masksToBounds = false
        return view
    }()
    
    fileprivate lazy var rootListContainerView: JXSegmentedListContainerView = { // 框架内容页
        let view = JXSegmentedListContainerView(dataSource: self)
        return view
    }()

    fileprivate lazy var rootTopArray: [SobotOrderViewType] = {
        let array = [SobotOrderViewType.online, SobotOrderViewType.Offline]
//        let array = [SobotOrderViewType.online, SobotOrderViewType.Offline, SobotOrderViewType.integral]
        return array
    }()

    fileprivate lazy var rootTopTitles: JXSegmentedTitleDataSource = { // 顶部标题栏数据源
        let title = JXSegmentedTitleDataSource()
        title.titles = self.rootTopArray.map { $0.showName }
        title.isItemSpacingAverageEnabled = false
        title.isTitleZoomEnabled = false
        title.titleNormalColor = .x7A7A7A
        title.titleSelectedColor = .black
        title.titleSelectedFont = .xMedium(16)
        title.titleNormalFont = .xRegular(16)
        title.itemWidth = (QWidthScreen - 16 * 2) / CGFloat(title.titles.count)
        title.itemWidthIncrement = 0
        title.itemSpacing = 0
        return title
    }()
    
    fileprivate lazy var viewControllers: [SobotOrderListVC] = {
        var array = [SobotOrderListVC]()
        rootTopArray.forEach { type in
            let vc = SobotOrderListVC.init()
            vc.type = type
            vc.selectOrderClosure = {[weak self] (model) in
                guard let self = self else { return }
                self.selectOrderClosure?(model)
                self.dismiss()
            }
            vc.selectOfflineOrderClosure = {[weak self] (model) in
                guard let self = self else { return }
                self.selectOfflineOrderClosure?(model)
                self.dismiss()
            }
            vc.closeClosure = {[weak self] in
                guard let self = self else { return }
                self.dismiss()
            }
            array.append(vc)
        }
        return array
    }()
    
}

extension SobotOrderView: JXSegmentedViewDelegate {
    func segmentedView(_ segmentedView: JXSegmentedView, didSelectedItemAt index: Int) {
        self.scrollView = self.viewControllers[index].orderTableView
    }
}

extension SobotOrderView: JXSegmentedListContainerViewDataSource {
    func numberOfLists(in listContainerView: JXSegmentedListContainerView) -> Int {
        return rootTopTitles.titles.count
    }

    func listContainerView(_ listContainerView: JXSegmentedListContainerView, initListAt index: Int) -> JXSegmentedListContainerViewListDelegate {
        return self.viewControllers[index]
    }
}

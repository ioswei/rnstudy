//
//  MyAfterOrderManagerVC.swift
//  SISYPHE
//
//  Created by AWL on 2020/12/22.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//


import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QWidthScreen
import UIKit
import JXSegmentedView

let kSegmentedMargin: CGFloat = 16
let kSegmentedHeight: CGFloat = 52

class MyAfterOrderManagerVC: SBaseViewController {
    
    private var _type: MyOrderManagerType?
    
    var type: MyOrderManagerType {
        get {
            return _type ?? .online
        }
        set {
            if newValue != _type {
                self.rootTypeSegmentedView.selectItemAt(index: newValue == .offline ? 1 : 0)
            }
            _type = newValue
        }
    }
    
    var index: Int = 0

    override func viewDidLoad() {
        super.viewDidLoad()
        self.viewLayout()
        // Do any additional setup after loading the view.
    }
    
    // MARK: - viewLayout
    func viewLayout() {
        self.view.backgroundColor = .xFAFAFA
        self.customTitle = "退换/售后"
        self.view.addSubview(self.rootTypeSegmentedView)
        self.view.addSubview(self.rootListContainerView)

        self.rootTypeSegmentedView.listContainer = self.rootListContainerView
        self.rootTypeSegmentedView.snp.makeConstraints { (make) in
            make.left.right.equalToSuperview()
            make.top.equalTo(NavBarHeight)
            make.height.equalTo(kSegmentedHeight)
        }
                
        self.rootListContainerView.snp.makeConstraints { (make) in
            make.bottom.left.right.equalToSuperview()
            make.top.equalTo(self.rootTypeSegmentedView.snp.bottom)
        }

    }

    // MARK: - lazy properties
    
    /// 顶部的segmente
    fileprivate lazy var rootTypeSegmentedView: JXSegmentedView = {
        let view = JXSegmentedView()
        view.backgroundColor = .white
        view.contentEdgeInsetLeft = kSegmentedMargin
        view.contentEdgeInsetRight = kSegmentedMargin
        let indicator = JXSegmentedIndicatorLineView()
        indicator.verticalOffset = 0
        indicator.indicatorHeight = 2
        indicator.si.viewRadius(1)
        indicator.indicatorColor = .x048726
//        indicator.indicatorWidth = 65
        view.backgroundColor = .white
        view.indicators = [indicator]
        view.dataSource = self.rootTopTitles
//        view.delegate = self
        view.clipsToBounds = false
        view.layer.masksToBounds = false
        return view
    }()
    
    fileprivate lazy var rootListContainerView: JXSegmentedListContainerView = {  //框架内容页
        let view = JXSegmentedListContainerView(dataSource: self)
        return view
    }()

    fileprivate lazy var rootTopTitles: JXSegmentedTitleDataSource = {  //顶部标题栏数据源
        let title = JXSegmentedTitleDataSource()
        title.titles = ["线上订单", "线下订单"]
        title.isItemSpacingAverageEnabled = false
        title.isTitleZoomEnabled = false
        title.titleNormalColor = .x7A7A7A
        title.titleSelectedColor = .black
        title.titleSelectedFont = .xMedium(14)
        title.titleNormalFont = .xRegular(14)
        title.itemWidth = (QWidthScreen - kSegmentedMargin * 2) / CGFloat(title.titles.count)
        title.itemWidthIncrement = 0
        title.itemSpacing = 0
        return title
    }()

    /// 线上订单
    fileprivate lazy var orderOnlineVC = MyAfterOrderOnlineListVC().then { controller in
        controller.index = self.index
    }
    
    /// 线下订单
    fileprivate lazy var orderOfflineVC = MyAfterOrderOfflineListVC().then { controller in

    }
}

extension MyAfterOrderManagerVC: JXSegmentedListContainerViewDataSource {

    func numberOfLists(in listContainerView: JXSegmentedListContainerView) -> Int {
        return self.rootTopTitles.titles.count
    }

    func listContainerView(_ listContainerView: JXSegmentedListContainerView, initListAt index: Int) -> JXSegmentedListContainerViewListDelegate {
        if index == 0 {
            return self.orderOnlineVC
        } else {
            return self.orderOfflineVC
        }
    }

}

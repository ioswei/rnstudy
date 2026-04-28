//
//  MyAfterOrderOnlineListVC.swift
//  SISYPHE
//
//  Created by blank on 2023/5/18.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//


import let SiSYPHEBase.QWidthScreen
import UIKit
import JXSegmentedView

class MyAfterOrderOnlineListVC: SBaseViewController {
    
    var index: Int = 0

    override func viewDidLoad() {
        super.viewDidLoad()
        self.viewLayout()
        // Do any additional setup after loading the view.
    }
    
    // MARK: - viewLayout
    func viewLayout() {
        self.view.backgroundColor = .xFAFAFA
        
        self.view.addSubview(self.topBgView)
        self.view.addSubview(self.listContainerView)
        self.view.addSubview(self.topView)

        self.topBgView.snp.makeConstraints { (make) in
            make.top.left.right.equalToSuperview()
            make.height.equalTo(kSegmentedHeight)
        }
        
        self.topView.listContainer = listContainerView
        self.topView.snp.makeConstraints { (make) in
            make.left.equalTo(topBgView)
            make.right.equalTo(topBgView)
            make.top.equalTo(topBgView)
            make.height.equalTo(topBgView)
        }
                
        self.listContainerView.snp.makeConstraints { (make) in
            make.bottom.left.right.equalToSuperview()
            make.top.equalTo(self.topView.snp.bottom)
        }
        self.view.layoutIfNeeded()
        if self.index != 0 {
            self.topView.selectItemAt(index: self.index)
        }
    }

    // MARK: - lazy properties
    
    fileprivate lazy var topBgView: UIView = {
        let bgView = UIView()
        bgView.backgroundColor = .xFAFAFA
        return bgView
    }()
    
    fileprivate lazy var topView: JXSegmentedView = {//顶部标题栏View
        let view = JXSegmentedView()
        view.backgroundColor = .white
        view.contentEdgeInsetLeft = 32
        view.contentEdgeInsetRight = QWidthScreen - 128 - 72
        let indicator = JXSegmentedIndicatorLineView()
        indicator.verticalOffset = 0
        indicator.indicatorHeight = 0
        indicator.indicatorColor = .clear
        view.backgroundColor = .xFAFAFA
        view.indicators = [indicator]
        view.dataSource = self.topTitles
        view.clipsToBounds = false
        view.layer.masksToBounds = false
        
        return view
    }()

    fileprivate lazy var topTitles: OrderSegmentedDataSource = {//顶部标题栏数据源
        let title = OrderSegmentedDataSource()
        title.titles = ["售后中", "售后完成"]
        title.isItemSpacingAverageEnabled = true
        title.isTitleZoomEnabled = false
        title.titleNormalColor = UIColor.adapterColor("#7A7A7A")
        title.titleSelectedColor = UIColor.adapterColor("#046626")
        title.titleNormalFont = .xRegular(12)
        title.titleSelectedFont = .xRegular(12)
        title.itemWidth = 72
        title.itemSpacing = 24
        return title
    }()
    
    fileprivate lazy var listContainerView: JXSegmentedListContainerView = {//框架内容页
        let view = JXSegmentedListContainerView(dataSource: self)
        view.scrollView.isScrollEnabled = false
        return view
    }()
}

extension MyAfterOrderOnlineListVC: JXSegmentedListContainerViewDataSource {

    func numberOfLists(in listContainerView: JXSegmentedListContainerView) -> Int {
        return self.topTitles.titles.count
    }

    func listContainerView(_ listContainerView: JXSegmentedListContainerView, initListAt index: Int) -> JXSegmentedListContainerViewListDelegate {
        let afterVC = MyAfterOrderListVC()
        afterVC.type = QAfterOrderState(rawValue: index+2)!
        return afterVC
    }

}

extension MyAfterOrderOnlineListVC: JXSegmentedListContainerViewListDelegate {

    func listView() -> UIView {
        return view
    }

}

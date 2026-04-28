//
//  SIChildrenListCell.swift
//  SISYPHE
//
//  Created by blank on 2025/1/6.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import JXSegmentedView
import let SiSYPHEBase.QWidthScreen
import SiSYPHEUIKit

class SIChildrenListCell: SIChildrenBaseCell {
    
    var mianScrollCanScrollBlock:((Bool) -> Void)?
    var currentControllerBlock:((SIChildListVC) -> Void)?
    var currentIndexBlock:((Int) -> Void)?
        
    /// 点击选中回调
    var didClickSelectedBlock:(() -> Void)?
    
    static let topHeight = ceil(SpacingMacro.spacing_xs)
    static let segmentedHeight = ceil(40.sfit)

    override func mounted() {
        clipsToBounds = true
        self.contentView.addSubview(listContainerView)
        self.contentView.addSubview(roundedCornersView)
        self.contentView.addSubview(segmentedView)

        roundedCornersView.snp.makeConstraints { make in
            make.top.left.right.equalToSuperview()
            make.bottom.equalTo(segmentedView.snp.bottom)
        }
        
        segmentedView.snp.makeConstraints { (make) in
            make.left.right.equalToSuperview()
            make.top.equalTo(Self.topHeight)
            make.height.equalTo(Self.segmentedHeight)
        }
        
        listContainerView.snp.makeConstraints { (make) in
            make.bottom.left.right.equalToSuperview()
            make.top.equalTo(segmentedView.snp.bottom)
            make.height.equalTo(SIChildListVC.contentHieght)
        }
        roundedCornersView.cornerRadius = SpacingMacro.radius_l
    }
    
    func showData(data: [SIChildrenCategoryListModel], currentController: SIChildListVC?, currentIndex: Int) {
        if self.currentController == currentController {
            return
        }
        self.data = data
        self.detailVCArray.removeAll()
        self.currentController = currentController
        if let currentController = currentController {
            self.detailVCArray.append(currentController)
        }
        self.topTitles.titles = data.map({ $0.categoryName })
        if self.segmentedView.selectedIndex != currentIndex {
            self.segmentedView.defaultSelectedIndex = currentIndex
        }
        self.segmentedView.reloadData()
        self.listContainerView.reloadData()
    }
    
    fileprivate func getVC(index: Int) -> SIChildListVC? {
        let array = self.detailVCArray.filter({
            ($0.itemModel?.categoryCode == self.data[index].categoryCode)
        })
        if array.count > 0 {
            return array[0]
        }
        return nil
    }
    
    fileprivate func addVC(index: Int) -> SIChildListVC {
        let vc = SIChildListVC()
        vc.itemModel = self.data[index]
        self.detailVCArray.append(vc)
        return vc
    }
    
    private lazy var roundedCornersView: UIView = {
        let view = UIView()
        view.backgroundColor = .color_background_gray_2
        return view
    }()
    
    lazy var segmentedView: JXSegmentedView = {  //线上顶部标题栏View
        let view = JXSegmentedView()
        view.backgroundColor = .color_background_gray_2
        view.contentEdgeInsetLeft = SpacingMacro.spacing_s
        view.contentEdgeInsetRight = SpacingMacro.spacing_s
        
        var indicator = JXSegmentedIndicatorLineView()
        indicator.verticalOffset = 4
        indicator.indicatorHeight = 2
        indicator.indicatorColor = UIColor.color_line_brand_primary
        indicator.si.cornerRadius = 1.0
        indicator.indicatorWidth = 12.sfit
        view.indicators = [indicator]
        
        view.dataSource = self.topTitles
        view.delegate = self
        view.listContainer = self.listContainerView
        return view
    }()
    
    private lazy var listContainerView: JXSegmentedListContainerView = {  //框架内容页
        let view = JXSegmentedListContainerView(dataSource: self, type: .collectionView)
        return view
    }()
    
    private lazy var topTitles: SIFontScalingTitleDataSource = { // 顶部标题栏数据源
        let dataSource = SIFontScalingTitleDataSource()
        dataSource.isTitleColorGradientEnabled = true
        dataSource.isSelectedAnimable = true
        dataSource.isItemSpacingAverageEnabled = false
        dataSource.isTitleZoomEnabled = true
        dataSource.isTitleStrokeWidthEnabled = true
        dataSource.isItemWidthZoomEnabled = true
        dataSource.titleSelectedZoomScale = 1.2222
        dataSource.itemWidthSelectedZoomScale = dataSource.titleSelectedZoomScale
        dataSource.titleNormalColor = UIColor.color_text_icon_black_3
        dataSource.titleSelectedColor = UIColor.color_text_icon_black_1
        dataSource.titleNormalFont = UIFont.font_label_01_400()
        dataSource.titleSelectedFont = UIFont.font_title_01_500()
        dataSource.titles = []
        dataSource.itemSpacing = SISegmentTool.edgeMargin
        return dataSource
    }()
    
    var detailVCArray:[SIChildListVC] = [SIChildListVC]()
    
    private var _currentController: SIChildListVC?
    var currentController: SIChildListVC? {
        get {
            return _currentController
        }
        set {
            if newValue != _currentController {
                _currentController = newValue
                if let vc = newValue {
                    self.detailVCArray.append(vc)
                }
                return
            }
        }
    }
    
    private var data:[SIChildrenCategoryListModel] = [SIChildrenCategoryListModel]()
    
}

extension SIChildrenListCell: JXSegmentedViewDelegate {
    
    func segmentedView(_ segmentedView: JXSegmentedView, didClickSelectedItemAt index: Int) {
        self.didClickSelectedBlock?()
    }
    
    func segmentedView(_ segmentedView: JXSegmentedView, didSelectedItemAt index: Int) {
        guard let currentController = self.currentController else { return }
        let oldCurrentController = currentController
        if let vc = self.getVC(index: index) {//segmente滑动时，如果说切换到一半，也会调用此方法，未了避免滑动到一半时，但是又没有达到滑动条件，导致置顶
            if vc == self.currentController {
                return
            }
            self.currentController = vc
        } else {
            self.currentController = self.addVC(index: index)
        }
        self.mianScrollCanScrollBlock?(true)
        oldCurrentController.collectionView.contentOffset = CGPoint.zero
        oldCurrentController.collectionCanScroll = false
        self.currentControllerBlock?(self.currentController ?? SIChildListVC())
        self.currentIndexBlock?(index)
        Tracker.track(properties: ["EventType": "Click", "Page": "童书馆", "Component": "童书馆_分类栏", "SortNo": "\(index + 1)", "EntityName": topTitles.titles[index]])
    }
}

extension SIChildrenListCell: JXSegmentedListContainerViewDataSource {

    func numberOfLists(in listContainerView: JXSegmentedListContainerView) -> Int {
        return self.data.count
    }

    func listContainerView(_ listContainerView: JXSegmentedListContainerView, initListAt index: Int)
    -> JXSegmentedListContainerViewListDelegate
    {
        if let vc = self.getVC(index: index) {
            return vc
        }
        
        return self.addVC(index: index)
    }

}

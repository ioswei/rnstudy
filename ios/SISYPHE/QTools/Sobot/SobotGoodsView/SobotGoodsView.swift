//
//  SobotGoodsView.swift
//  SISYPHE
//
//  Created by trimaximus on 2020/11/9.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QWidthScreen
import UIKit
import JXSegmentedView

class SobotGoodsView: QModalView {

    lazy var segmentedView = JXSegmentedView().then { (view) in
        view.backgroundColor = .white
        let shadowLine = UIView()
        shadowLine.backgroundColor = .xF0F0F0
        view.addSubview(shadowLine)
        shadowLine.snp.makeConstraints { (maker) in
            maker.leading.trailing.bottom.equalToSuperview()
            maker.height.equalTo(0.5)
        }
        let indicator = JXSegmentedIndicatorLineView()
        indicator.verticalOffset = 0
        indicator.indicatorWidth = QWidthScreen * 0.5 - 32
        indicator.indicatorHeight = 2
        indicator.cornerRadius = 1
        indicator.indicatorColor = UIColor(hex: 0x048726)!
        view.contentEdgeInsetLeft = 0
        view.contentEdgeInsetRight = 0
        view.indicators = [indicator]
        view.dataSource = self.dataSource
        view.delegate = self
        view.listContainer = self.listContainerView
    }

    lazy var dataSource: JXSegmentedTitleDataSource = {
        let dataSource = JXSegmentedTitleDataSource()
        dataSource.titles = ["购物车", "收藏夹"]
        dataSource.titleNormalFont = .xRegular(16)
        dataSource.titleSelectedFont = .xMedium(16)
        dataSource.titleNormalColor = .x7A7A7A
        dataSource.titleSelectedColor = .black
        dataSource.isItemSpacingAverageEnabled = true
        dataSource.itemWidth = QWidthScreen * 0.5
        dataSource.itemSpacing = 0
        return dataSource
    }()

    private lazy var topLineView = UIView().then { view in
        view.backgroundColor = .xFAFAFA
    }
    
    lazy var listContainerView = JXSegmentedListContainerView(dataSource: self)

    lazy var cartView = SobotCartGoodsView().then { (view) in
        view.selectCartItemClosure = { (model) in
            self.selectCartItemClosure?(model)
            self.dismiss()
        }
    }
    
    lazy var collectedView = SobotCollectedGoodsView().then { (view) in
        view.selectCollectedGoodsClosure = { (model) in
            self.selectCollectedGoodsClosure?(model)
            self.dismiss()
        }
    }

    var selectCartItemClosure:((CartItemModel) -> Swift.Void)?
    var selectCollectedGoodsClosure:((GoodsResultModel) -> Swift.Void)?

    override init(frame: CGRect) {
        super.init(frame: frame)
        self.backgroundColor = .xBlack(0.3)
        self.backViewHeight = QHeightScreen * (582.0 / 812.0)
    }

    override func viewLayout() {
        super.viewLayout()
        self.titleLabel.text = "请选择您要咨询的商品"
        self.titleLabel.font = .xMedium(16)
        self.titleLabel.snp.updateConstraints { (maker) in
            maker.height.equalTo(22)
        }

        self.backView.addSubview(self.segmentedView)
        self.segmentedView.snp.makeConstraints { (maker) in
            maker.leading.trailing.equalToSuperview()
            maker.top.equalTo(self.titleLabel.snp.bottom).offset(12)
            maker.height.equalTo(46)
        }
        
        self.backView.addSubview(self.topLineView)
        self.topLineView.snp.makeConstraints { (maker) in
            maker.left.right.equalToSuperview()
            maker.top.equalTo(self.segmentedView.snp.bottom)
            maker.height.equalTo(8)
        }
        
        self.backView.addSubview(self.listContainerView)
        self.listContainerView.snp.makeConstraints { (maker) in
            maker.leading.trailing.bottom.equalToSuperview()
            maker.top.equalTo(self.topLineView.snp.bottom)
        }
    }
}

extension SobotGoodsView: JXSegmentedListContainerViewDataSource, JXSegmentedViewDelegate {
    
    func numberOfLists(in listContainerView: JXSegmentedListContainerView) -> Int {
        return 2
    }

    func listContainerView(_ listContainerView: JXSegmentedListContainerView, initListAt index: Int) -> JXSegmentedListContainerViewListDelegate {
        if index == 0 {
            self.scrollView = self.cartView.goodsTableView
            return self.cartView
        } else {
            return self.collectedView
        }
    }

    func segmentedView(_ segmentedView: JXSegmentedView, didSelectedItemAt index: Int) {
        self.scrollView = index == 0 ? self.cartView.goodsTableView : self.collectedView.goodsTableView
    }

}

//
//  ChildrenSubRankVC.swift
//  SISYPHE
//
//  Created by 张晨曦 on 2022/11/3.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//  热门排行榜-子页


import let SiSYPHEBase.QHeightStatus
import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QHeightScreen
import UIKit
import JXSegmentedView

class ChildrenSubRankVC: UIViewController {
    
    var subTitles = [String]()
    var rankTypeArr = [String]()
    var selectIndex = 0
    // 入参
    var rankTypeEnum = ""
    var isFirstRequest = true
    
    override func viewDidLoad() {
        super.viewDidLoad()
        
        view.backgroundColor = .white
        view.addSubview(backBtn)
        view.addSubview(topTitleLabel)
        view.addSubview(segmentedView)
        view.addSubview(containerView)
        
        setUI()
        
        topTitleLabel.text = subTitles[selectIndex]
    }
    
    func setUI() {
        
        backBtn.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(16)
            make.top.equalToSuperview().offset(12 + QHeightStatus)
        }
        
        topTitleLabel.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalToSuperview().offset(10 + QHeightStatus)
        }
        
        segmentedView.snp.makeConstraints { (maker) in
            maker.leading.trailing.equalToSuperview()
            maker.top.equalTo(NavBarHeight)
            maker.height.equalTo(50)
        }
        
        containerView.snp.makeConstraints { (maker) in
            maker.leading.trailing.bottom.equalToSuperview()
            maker.top.equalTo(segmentedView.snp.bottom)
        }
    }
    
    // MARK: 控件
    private lazy var backBtn: UIButton = {
        let button = UIButton()
        button.setImage(R.image.children_rank_back(), for: .normal)
        button.addTarget(self, action: #selector(backEvents), for: .touchUpInside)
        return button
    }()
    
    private let topTitleLabel: UILabel = {
        let label = UILabel()
        label.font = .xRegular(18)
        label.textColor = .black
        return label
    }()
    
    lazy var segmentedView: JXSegmentedView = {
        let view = JXSegmentedView()
        view.backgroundColor = .white
        view.dataSource = self.dataSource
        view.delegate = self
        view.contentEdgeInsetLeft = 16
        view.contentEdgeInsetRight = 16
        view.defaultSelectedIndex = self.selectIndex
        view.isContentScrollViewClickTransitionAnimationEnabled = false
        view.listContainer = self.containerView
        return view
    }()
    
    lazy var dataSource: ChildrenSubRankTypeTitleDataSource = {
        let titles = ChildrenSubRankTypeTitleDataSource()
        titles.titles = subTitles
        titles.isItemSpacingAverageEnabled = false
        titles.isTitleZoomEnabled = false
        titles.titleNormalColor = .x333333
        titles.titleSelectedColor = .adapterColor("#9A5913")
        titles.titleSelectedFont = .xMedium(12)
        titles.titleNormalFont = .xRegular(12)
        titles.itemWidthIncrement = 24
        titles.itemSpacing = 12
        return titles
    }()
    
    lazy var containerView = JXSegmentedListContainerView(dataSource: self).then { (view) in
        view.backgroundColor = UIColor(hex: 0xFAFAFA)
    }
    
    @objc func backEvents() {
        self.navigationController?.popViewController()
    }
}

extension ChildrenSubRankVC: JXSegmentedViewDelegate {
    func segmentedView(_ segmentedView: JXSegmentedView, didSelectedItemAt index: Int) {
        
        let viewController = containerView.validListDict[index]
        if let viewController = viewController as? ChildrenSubRankListVC {
            viewController.refresh()
        }
    }
}


extension ChildrenSubRankVC: JXSegmentedListContainerViewDataSource {
    
    func numberOfLists(in listContainerView: JXSegmentedListContainerView) -> Int {
        return self.dataSource.titles.count
    }
    
    func listContainerView(_ listContainerView: JXSegmentedListContainerView, initListAt index: Int) -> JXSegmentedListContainerViewListDelegate {
        
        let title = subTitles[index]
        topTitleLabel.text = title
        
        let rankListVC = ChildrenSubRankListVC()
        let rankType = rankTypeArr[index]
        rankListVC.viewModel.rankTypeEnum = rankType
        
        if isFirstRequest {
            isFirstRequest = false
            rankListVC.refresh()
        }
        
        return rankListVC
    }
}

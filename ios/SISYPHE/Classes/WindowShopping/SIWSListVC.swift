//
//  SIWSListVC.swift
//  SISYPHE
//
//  Created by yh on 2025/4/15.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import SiSYPHEUIKit
import JXSegmentedView
import let SiSYPHEBase.QWidthScreen

enum SIWSListType {
    /// 独家专享
    case exclusive
    /// 主推
    case mainlyPromote
}

/// 独家筛选类型,
enum SIWSExclusiveType: String {
    case All
    case EXCLUSIVE_CHANNEL
    case TWINSTONE
    
    var title: String {
        switch self {
        case .All:
            return "全部"
        case .EXCLUSIVE_CHANNEL:
            return "独家渠道"
        case .TWINSTONE:
            return "推石定制"
        }
    }
    
    static func getType(with index: Int) -> SIWSExclusiveType? {
        switch index {
        case 0:
            return SIWSExclusiveType.All
        case 1:
            return SIWSExclusiveType.TWINSTONE
        case 2:
            return SIWSExclusiveType.EXCLUSIVE_CHANNEL
        default:
            return nil
        }
    }
    
}

/// 主推筛选类型
enum SIWSMainPromotedType: String {
    case NEW
    case SELL_WELL
    var title: String {
        switch self {
        case .NEW:
            return "新品上架"
        case .SELL_WELL:
            return "门店畅销"
        }
    }
    
    static func getType(with index: Int) -> SIWSMainPromotedType? {
        switch index {
        case 0:
            return SIWSMainPromotedType.NEW
        case 1:
            return SIWSMainPromotedType.SELL_WELL
        default:
            return nil
        }
    }
}

class SIWSListVC: SBaseViewController {
    
    private lazy var segmentedView = JXSegmentedView().then { (view) in
        view.backgroundColor = .clear
        view.contentEdgeInsetLeft = SISegmentTool.edgeMargin
        view.contentEdgeInsetRight = SISegmentTool.edgeMargin
        var indicator = JXSegmentedIndicatorLineView()
        indicator.verticalOffset = 4
        indicator.indicatorHeight = 2
        indicator.indicatorColor = UIColor.color_line_brand_primary
        indicator.si.cornerRadius = 1.0
        indicator.indicatorWidth = 12
        view.indicators = [indicator]
        view.dataSource = self.dataSource
        view.delegate = self
        view.listContainer = self.listContainerView
    }

    private lazy var dataSource: JXSegmentedTitleDataSource = {
        let dataSource = SISegmentTool.generateSegmentDataSource(type: .lineAverage, titleArray: [])
        dataSource.titleNormalColor = .color_text_icon_white_3
        dataSource.titleSelectedColor = .color_text_icon_white_1
        return dataSource
    }()
    
    private lazy var listContainerView = JXSegmentedListContainerView(dataSource: self)

    private var stationCode: String = ""

    private var type: SIWSListType = .exclusive

    // MARK: - Lifecycle

    init(type: SIWSListType, stationCode: String) {
        self.stationCode = stationCode
        self.type = type
        super.init(nibName: nil, bundle: nil)
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    override func viewDidLoad() {
        super.viewDidLoad()
        view.backgroundColor = .clear
        customNavBarView.isHidden = true
        viewLayout()
        dataSource.titles = type == .exclusive ? [SIWSExclusiveType.All.title, SIWSExclusiveType.TWINSTONE.title, SIWSExclusiveType.EXCLUSIVE_CHANNEL.title] : [SIWSMainPromotedType.NEW.title, SIWSMainPromotedType.SELL_WELL.title]
        dataSource.itemWidth = (UIScreen.main.bounds.width - SISegmentTool.edgeMargin * 2) / CGFloat(dataSource.titles.count)
        listContainerView.reloadData()
    }
    
    override func viewWillAppear(_ animated: Bool) {
        super.viewWillAppear(animated)
        Tracker.track(properties: ["EventType": "View",
                                   "Page": type == .exclusive ? "逛店独家专享页" : "逛店主推商品页"])
    }
    
    // MARK: - ViewLayout
    
    private func viewLayout() {
        let navView = SINavigationBarView.add(self.view, type == .exclusive ? "独家专享" : "主推商品")
        navView.leftButton.udpateButtonImage(UIImage.kitIcon(.arrow_left).si.imageWithTintColor(color: .color_text_icon_white_1))
        navView.navBar.titleColor = .color_text_icon_white_1
        view.addSubviews([segmentedView,
                          listContainerView])
        segmentedView.snp.makeConstraints { make in
            make.top.equalTo(navView.snp.bottom)
            make.left.right.equalToSuperview()
            make.height.equalTo(40.sfit)
        }
        listContainerView.snp.makeConstraints { make in
            make.top.equalTo(segmentedView.snp.bottom)
            make.left.right.bottom.equalToSuperview()
        }
    }
    
    override var preferredStatusBarStyle: UIStatusBarStyle {
        return .lightContent
    }
}

extension SIWSListVC: JXSegmentedListContainerViewDataSource, JXSegmentedViewDelegate {
    
    func numberOfLists(in listContainerView: JXSegmentedListContainerView) -> Int {
        return dataSource.titles.count
    }

    func listContainerView(_ listContainerView: JXSegmentedListContainerView, initListAt index: Int) -> JXSegmentedListContainerViewListDelegate {
        let vc = SIWSListContentVC()
        if let type = SIWSExclusiveType.getType(with: index), self.type == .exclusive {
            vc.viewModel.exclusiveType = type
        } else if let type = SIWSMainPromotedType.getType(with: index), self.type == .mainlyPromote {
            vc.viewModel.mainPromotedType = type
        }
        vc.stationCode = stationCode
        vc.type = type
        return vc
    }

    func segmentedView(_ segmentedView: JXSegmentedView, didSelectedItemAt index: Int) {
       
    }

}

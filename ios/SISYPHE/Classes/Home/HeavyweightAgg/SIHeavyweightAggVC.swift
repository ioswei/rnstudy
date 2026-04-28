//
//  SIHeavyweightAggVC.swift
//  SISYPHE
//
//  Created by blank on 2024/5/28.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//
import JXSegmentedView
import SiSYPHEBase
import SiSYPHEUIKit
import UIKit

/// 重磅聚合页面
class SIHeavyweightAggVC: SBaseViewController {
    
    var selectIndex: Int? {
        didSet {
            if let selectIndex = selectIndex {
                segmentedView.defaultSelectedIndex = selectIndex
                showSubscriptionView(selectIndex == 0)
            }
        }
    }
    
    /// 卡片类型
    var cardType: SIHomeCardTypeEnum? {
        didSet {
            if let cardType = cardType {
                showSubscriptionView(false)
                if cardType.isExquisite {
                    segmentedView.defaultSelectedIndex = 4
                } else if cardType.isSoonUp {
                    segmentedView.defaultSelectedIndex = 5
                } else if cardType.isExclusive {
                    segmentedView.defaultSelectedIndex = 3
                } else if cardType.isHightPopularity {
                    segmentedView.defaultSelectedIndex = 2
                }
            } else {
                let index = selectIndex ?? 0
                showSubscriptionView(index == 0)
                segmentedView.defaultSelectedIndex = index
            }
        }
    }
    
    override func viewDidLoad() {
        super.viewDidLoad()
        // Do any additional setup after loading the view.
        viewLayout()
    }
    
    // MARK: - ViewLayout
    
    private func viewLayout() {
        view.backgroundColor = .white
        customNavBarView.isHidden = true
        view.addSubview(navigationBarView)
        let leftButton = SIBarButton(image: UIImage.kitIcon(.arrow_left))
        navigationBarView.addLeftButton(barButton: leftButton) { [weak self] in
            guard let self = self else { return }
            self.leftAction()
        }
        navigationBarView.snp.makeConstraints { make in
            make.top.equalTo(QHeightStatus)
            make.left.right.equalToSuperview()
            make.height.equalTo(SINavigationBar.height)
        }
        navigationBarView.addSubview(segmentedView)
        navigationBarView.addSubview(subscriptionBgView)
        navigationBarView.addSubview(subscriptionLabel)
        navigationBarView.addSubview(subscriptionImageView)
        navigationBarView.addSubview(subscriptionButton)
        segmentedView.snp.makeConstraints { make in
            make.left.equalTo(leftButton.snp.right).offset(SpacingMacro.spacing_s)
            make.centerY.equalToSuperview()
            make.height.equalTo(40.sfit)
            make.right.equalToSuperview()
        }
        
        subscriptionBgView.snp.makeConstraints { make in
            make.right.equalToSuperview()
            make.centerY.equalToSuperview()
            make.left.equalTo(subscriptionLabel.snp.left).offset(-SpacingMacro.spacing_s)
            make.height.equalTo(segmentedView.snp.height)
        }
        
        subscriptionButton.snp.makeConstraints { make in
            make.right.equalTo(-SpacingMacro.spacing_m)
            make.centerY.equalToSuperview()
            make.size.equalTo(CGSize(width: 36.sfit, height: 36.sfit))
        }
        subscriptionImageView.snp.makeConstraints { make in
            make.top.centerX.equalTo(subscriptionButton)
        }
        subscriptionLabel.snp.makeConstraints { make in
            make.bottom.centerX.equalTo(subscriptionButton)
        }
        view.addSubview(containerView)
        containerView.snp.makeConstraints { maker in
            maker.leading.trailing.bottom.equalToSuperview()
            maker.top.equalTo(self.navigationBarView.snp.bottom)
        }
    }
    
    /// 订阅
    @objc private func subscriptionAction() {
        if SiSYPHEAuth.isSignIn {
            let toolsVC = ActivitiesToolsVC()
            toolsVC.pageType = .saleCalendarMine
            QLink.link(toolsVC)
        } else {
            QLink.linkLogin(from: self)
        }
    }
    
    private func showSubscriptionView(_ show: Bool) {
        subscriptionButton.isHidden = !show
        subscriptionBgView.isHidden = !show
        subscriptionLabel.isHidden = !show
        subscriptionImageView.isHidden = !show
    }
    
    // MARK: - lazy
    
    private lazy var navigationBarView: SINavigationBar = {
        let view = SINavigationBar(frame: .zero)
        view.backgroundColor = .white
        return view
    }()
    
    fileprivate lazy var segmentViewTitles: SIFontScalingTitleDataSource = {
        let dataSource = SIFontScalingTitleDataSource()
        dataSource.titles = ["重磅", "高值珍藏", "超高人气", "独家专享", "精选新书", "即将上架"]
        dataSource.itemSpacing = SpacingMacro.spacing_m
        dataSource.isTitleColorGradientEnabled = true
        dataSource.isSelectedAnimable = true
        dataSource.isItemSpacingAverageEnabled = false
        dataSource.isTitleZoomEnabled = true
        dataSource.isTitleStrokeWidthEnabled = true
        dataSource.isItemWidthZoomEnabled = true
        dataSource.titleSelectedZoomScale = 1.2222
        dataSource.itemWidthSelectedZoomScale = dataSource.titleSelectedZoomScale
        dataSource.titleSelectedColor = UIColor.color_text_icon_black_1
        dataSource.titleNormalColor = UIColor.color_text_icon_black_3
        dataSource.titleNormalFont = .font_label_01_400()
        dataSource.titleSelectedFont = .font_title_01_500()
        return dataSource
    }()
    
    private lazy var segmentedView: JXSegmentedView = { // 线上顶部标题栏View
        let view = JXSegmentedView()
        view.backgroundColor = .white
        view.contentEdgeInsetLeft = 0
        view.contentEdgeInsetRight = SpacingMacro.spacing_m
        view.dataSource = self.segmentViewTitles
        view.delegate = self
        view.listContainer = self.containerView
        let indicator = JXSegmentedIndicatorLineView()
        indicator.verticalOffset = 4
        indicator.indicatorHeight = 2
        indicator.si.viewRadius(1)
        indicator.indicatorColor = .color_line_brand_primary
        indicator.indicatorWidth = 12
        view.backgroundColor = .white
        view.indicators = [indicator]
        return view
    }()
    
    private lazy var containerView = JXSegmentedListContainerView(dataSource: self).then { view in
        view.backgroundColor = .white
    }
    
    private lazy var subscriptionButton: NoHighlightButton = {
        let button = NoHighlightButton(frame: .zero)
        button.addTarget(self, action: #selector(subscriptionAction), for: .touchUpInside)
        return button
    }()
    
    private lazy var subscriptionBgView: UIView = {
        let view = UIView()
        view.backgroundColor = .white
        return view
    }()
    
    private lazy var subscriptionLabel: SILabel = {
        let label = SILabel.siLabel(.font_label_06_400(), textColor: .color_text_icon_black_3, text: "我的订阅")
        return label
    }()
    
    private lazy var subscriptionImageView: UIImageView = {
        let imageView = UIImageView(image: UIImage.kitIcon(.activitiestime).withTintColor(UIColor.color_text_icon_black_3))
        return imageView
    }()
}

extension SIHeavyweightAggVC: JXSegmentedViewDelegate {
    func segmentedView(_ segmentedView: JXSegmentedView, didSelectedItemAt index: Int) {
        showSubscriptionView(index == 0)
        feedBackAweak()
    }
}

extension SIHeavyweightAggVC: JXSegmentedListContainerViewDataSource {
    func numberOfLists(in listContainerView: JXSegmentedListContainerView) -> Int {
        return segmentViewTitles.titles.count
    }
    
    func listContainerView(_ listContainerView: JXSegmentedListContainerView, initListAt index: Int) -> JXSegmentedListContainerViewListDelegate {
        if index == 0 {
            return SIHeavyweightListVC()
        } else if index == 1 {
            return SIHighValueCollectiblesVC()
        } else {
            let vc = SIKeyNewBookListVC()
            vc.type = SIKeyNewBookListType.init(rawValue: index - 2) ?? .exclusive
            if let cardType = cardType {
                if cardType == .EXQUISITE_SMALL_CARD || cardType == .EXQUISITE_BANNER || cardType == .SOON_UP_SMALL_CARD || cardType == .SOON_UP_BANNER {
                    vc.isEdit = true
                }
            }
            return vc
        }
    }
}

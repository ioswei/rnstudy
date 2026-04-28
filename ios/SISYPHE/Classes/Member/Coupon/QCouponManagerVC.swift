//
//  QCouponManagerVC.swift
//  SISYPHE
//
//  Created by 西西弗文化传播有限公司 on 2019/11/29.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//

import JXSegmentedView
import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QWidthScreen
import SiSYPHEUrlRoutes
import UIKit

class QCouponManagerVC: SBaseViewController {
    let viewModel = CouponViewModel()

    lazy var popView = CouponPopView().then { view in
        view.clickPopBlock = { [weak self] type in
            guard let self = self else { return }
            switch type {
            case .changeCode:
                routeToURL(SiSYPHEURLPathMap.routeUserExchangeCoupon.rawValue)
                Tracker.track(event: QBuryPoint.MyCouponPageRedeemButtonClick, properties: nil)
            case .coupon:
                routeToURL(SiSYPHEURLPathMap.routeUserCouponGive.rawValue)
            case .giftRecord:
                routeToURL(URLPathMap.routeCouponGiftRecordVC)
            }
        }
    }

    override func viewDidLoad() {
        super.viewDidLoad()
       
        viewLayout()
        bind()
    }

    override func viewWillAppear(_ animated: Bool) {
        super.viewWillAppear(animated)
    }

    override func rightAction() {
        popView.showPop()
    }

    func viewLayout() {
        view.backgroundColor = .xFAFAFA
        customRightTitle = "兑换" // "规则说明"
        customNavBarView.rightButton.qk.setProperty(font: .xRegular(16), title: "兑换/赠送", fontColor: .x046626)
        customTitle = R.string.localizable.couponNavigationTitle()

        view.addSubview(bannerView)
        bannerView.snp.makeConstraints { make in
            make.left.right.equalTo(0)
            make.top.equalTo(NavBarHeight)
            make.height.equalTo(0)
        }

        let listContainerView = JXSegmentedListContainerView(dataSource: self)
        view.addSubview(listContainerView)
        view.addSubview(topView)
        listContainerView.snp.makeConstraints { make in
            make.top.equalTo(self.topView.snp.bottom)
            make.leading.trailing.bottom.equalToSuperview()
        }
        topView.snp.makeConstraints { make in
            make.top.equalTo(self.bannerView.snp.bottom)
            make.leading.trailing.equalToSuperview()
            make.height.equalTo(44)
        }
        topView.listContainer = listContainerView
    }

    func bind() {
        viewModel.resultObject.subscribe(onNext: { [weak self] action in
            guard let self = self else { return }
            switch action {
            case .refresh:
                let couponCount = self.viewModel.couponCount
                self.topTitles.titles = ["未使用(\(couponCount.unused))",
                                         "已使用(\(couponCount.used))",
                                         "已过期(\(couponCount.expired))"]
                self.topView.reloadData()
            default:
                break
            }
        }).disposed(by: rx.disposeBag)
        viewModel.bannerListRelay.skip(1).subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            self.bannerView.snp.remakeConstraints { make in
                make.left.right.equalTo(0)
                make.top.equalTo(NavBarHeight)
                make.height.equalTo(self.viewModel.bannerListRelay.value.count > 0 ? QBannerHeight + 4 : 0)
            }
            self.view.layoutIfNeeded()
            self.bannerView.model = self.viewModel.bannerListRelay.value
        }).disposed(by: rx.disposeBag)

        viewModel.getBannerRequest()
        viewModel.loadCouponCount()
    }

    private func skipBanner(at banner: Banner?, index: Int = 1) {
        if let banner = banner {
            skipBanner(banner: banner, pageName: "我的券包")

            Tracker.track(
                event: QBuryPoint.MyCouponPageBannerCardClick,
                properties: [
                    "DisplaySortNo": "\(index + 1)",
                    "JumpType": banner.linkType.rawValue,
                    "JumpCode": banner.skipValue,
                    "JumpName": banner.skipName
                ]
            )
        }
    }

    // MARK: - lazy properties

    private lazy var bannerView: QBannerView = {
        let view = QBannerView(frame: .zero)
        view.edges = UIEdgeInsets(top: 4, left: 16, bottom: 0, right: 16)
        view.didSelect = { [weak self] params in
            if let index = params as? Int {
                self?.skipBanner(at: self?.viewModel.bannerListRelay.value[index], index: index)
            }
        }
        return view
    }()

    lazy var topView: JXSegmentedView = {
        let view = JXSegmentedView()
        view.contentEdgeInsetLeft = kSegmentedMargin
        view.contentEdgeInsetRight = kSegmentedMargin
        let indicator = JXSegmentedIndicatorLineView()
        indicator.verticalOffset = 0
        indicator.indicatorHeight = 2
        indicator.cornerRadius = 1
        indicator.indicatorColor = UIColor(hex: 0x048726)!
        view.indicators = [indicator]
        view.dataSource = self.topTitles
        view.backgroundColor = .white
        return view
    }()

    lazy var topTitles: JXSegmentedTitleDataSource = {
        let title = JXSegmentedTitleDataSource()
        title.titles = ["未使用(0)", "已使用(0)", "已过期(0)"]
        title.isItemSpacingAverageEnabled = false
        title.isTitleZoomEnabled = false
        title.titleNormalColor = .x7A7A7A
        title.titleSelectedColor = .black
        title.titleSelectedFont = .xSemibold(16)
        title.titleNormalFont = .xRegular(16)
        title.itemWidth = (QWidthScreen - kSegmentedMargin * 2) / CGFloat(title.titles.count)
        title.itemWidthIncrement = 0
        title.itemSpacing = 0
        return title
    }()
}

extension QCouponManagerVC: JXSegmentedListContainerViewDataSource {
    func numberOfLists(in listContainerView: JXSegmentedListContainerView) -> Int {
        return topTitles.titles.count
    }

    func listContainerView(_ listContainerView: JXSegmentedListContainerView, initListAt index: Int) -> JXSegmentedListContainerViewListDelegate {
        let couponViewController = QCouponVC()
        if index == 0 {
            couponViewController.type = .nomarl
        } else if index == 1 {
            couponViewController.type = .used
        } else {
            couponViewController.type = .over
        }
        return couponViewController
    }
}

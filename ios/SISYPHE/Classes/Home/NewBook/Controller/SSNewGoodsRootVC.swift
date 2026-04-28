//
//  SSNewGoodsRootVC.swift
//  SISYPHE
//
//  Created by blank on 2023/5/19.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//


import class RxSwift.MainScheduler
import typealias RxSwift.RxTimeInterval
import protocol RxSwift.ReactiveCompatible
import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QNotification
import let SiSYPHEBase.QWidthScreen

import JXSegmentedView
import UIKit
import SiSYPHEUIKit

enum SSNewGoodsRootVCType: Int {
    case book = 1 // 书
    case lifeGoods = 2 // 文创
    case children = 3 // 少儿

    var showName: String {
        switch self {
        case .book:
            return "图书新品"
        case .lifeGoods:
            return "文创新品"
        case .children:
            return "少儿新品"
        }
    }

    /// 缩放比
    var ratio: CGFloat {
        switch self {
        case .book:
            return 120.0 / 96.0
        case .lifeGoods:
            return 130.0 / 110.0
        case .children:
            return 120.0 / 100.0
        }
    }

    /// 高：宽比
    var aspectRatio: CGFloat {
        switch self {
        case .book:
            return 144.0 / 96.0
        case .lifeGoods:
            return 1.0
        case .children:
            return 118.0 / 100.0
        }
    }
}

class SSNewGoodsRootVC: SBaseViewController {
    static let newBookRootVCTopHeight: CGFloat = 37 + 1 + NavBarHeight

    ///当前默认显示
    public var defaultCurrent: Int = 0 {
        didSet{
            rootTypeSegmentedView.defaultSelectedIndex = defaultCurrent
        }
    }
    
    /// 分享model
    fileprivate var shareModel: ShareModel = ShareModel()

    override func viewDidLoad() {
        super.viewDidLoad()
      
        initViews()
        
        CartCountRefreshManager.instance.cartCountVariable.subscribe(onNext: { [weak self] count in
            guard let self = self else { return }
            self.customNavBarView.setCartCount(count)
        }).disposed(by: self.rx.disposeBag)
        
    }

    // MARK: - initViews

    private func initViews() {
        view.backgroundColor = .white
        customNavBarView.barRightStyle = .iconCart
        customNavBarView.backgroundColor = .clear
        customNavBarView.setCartCount(CartCountRefreshManager.instance.cartCountVariable.value)
        customTitle = "新品速递"

        customNavBarView.addSubview(shareBtn)
        shareBtn.snp.makeConstraints { make in
            make.centerY.equalTo(customNavBarView.rightButton)
            make.right.equalToSuperview().inset(56)
            make.width.height.equalTo(24)
        }

        view.addSubview(rootTypeSegmentedView)
        view.addSubview(lineView)
        view.addSubview(rootListContainerView)

        rootTypeSegmentedView.listContainer = rootListContainerView
        rootTypeSegmentedView.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.top.equalTo(NavBarHeight)
            make.height.equalTo(37)
        }

        lineView.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.top.equalTo(self.rootTypeSegmentedView.snp.bottom)
            make.height.equalTo(1)
        }

        rootListContainerView.snp.makeConstraints { make in
            make.bottom.left.right.equalToSuperview()
            make.top.equalTo(self.lineView.snp.bottom)
        }
    }

    // MARK: - Action

    override func rightAction() {
        if QLink.hasJumpLogin() {
            navigationController?.pushViewController(CartVC(), animated: true)
        }
    }

    // 分享
    @objc func rightShareClick() {
        shareModel.shareUrl = QWebUrl.newBookShareUrl
        shareModel.title = "西西弗新品速递"
        shareModel.urlTitle = "西西弗新品速递"
        shareModel.sinaTitle = "西西弗新品速递"
        shareModel.inAppTitle = "西西弗新品速递"
        shareModel.inAppDes = "西西弗新品速递，及时了解最新好书"
        shareModel.desc = "西西弗新品速递，及时了解最新好书"
        shareModel.thumbImage = R.image.ic_newShare_alert()
        ImageShareActionView.initWithStyle(viewStyle: .newBookShareChannal, show: true, actionEventBlock: nil, shareModel: shareModel, shareSuccessBlock: { eventType, _, flag in
            if flag && eventType != .savePhotos {
                SIToast.makeToast("分享成功")
            }
        })
    }

    // MARK: - Lazy

    /// 分享
    fileprivate lazy var shareBtn = UIButton(type: .custom).then { btn in
        btn.setImage(EFIconFontSisypheTool.imageShareBlackIcon(), for: .normal)
        btn.rx.tap.throttle(RxTimeInterval.seconds(1), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            self.rightShareClick()
        }).disposed(by: rx.disposeBag)
    }

    /// 顶部的segmente
    fileprivate lazy var rootTypeSegmentedView: JXSegmentedView = {
        let view = JXSegmentedView()
        view.backgroundColor = .white
        view.contentEdgeInsetLeft = 25
        view.contentEdgeInsetRight = 25
        let indicator = JXSegmentedIndicatorLineView()
        indicator.verticalOffset = 0
        indicator.indicatorHeight = 2
        indicator.si.viewRadius(2)
        indicator.indicatorColor = .adapterColor("#046626")
//        indicator.indicatorWidth = 65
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
        view.scrollView.isScrollEnabled = false
        return view
    }()

    fileprivate lazy var rootTopArray: [SSNewGoodsRootVCType] = {
        let array = [SSNewGoodsRootVCType.book, SSNewGoodsRootVCType.children, SSNewGoodsRootVCType.lifeGoods]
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
        title.itemWidth = (QWidthScreen - 25 * 2) / CGFloat(title.titles.count)
        title.itemWidthIncrement = 0
        title.itemSpacing = 0
        return title
    }()

    fileprivate lazy var lineView = UIView().then { view in
        view.backgroundColor = .xF0F0F0
    }

    fileprivate lazy var shareKit = ImageViewShareKit().then { kit in
        kit.shareViewStyle = .goodsCardShareChannal
    }

    deinit {
        QNotification.removeObserver(self)
    }
}

extension SSNewGoodsRootVC: JXSegmentedViewDelegate {
    func segmentedView(_ segmentedView: JXSegmentedView, didSelectedItemAt index: Int) {
    }
}

extension SSNewGoodsRootVC: JXSegmentedListContainerViewDataSource {
    func numberOfLists(in listContainerView: JXSegmentedListContainerView) -> Int {
        return rootTopTitles.titles.count
    }

    func listContainerView(_ listContainerView: JXSegmentedListContainerView, initListAt index: Int) -> JXSegmentedListContainerViewListDelegate {
        let viewController = rootListContainerView.validListDict[index]
        if let viewController = viewController as? SSNewGoodsContentVC {
            viewController.type = rootTopArray[index]
            return viewController
        } else {
            let viewController = SSNewGoodsContentVC()
            viewController.type = rootTopArray[index]
            return viewController
        }
    }
}

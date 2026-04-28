//
//  SCLikeCommentMeVC.swift
//  SISYPHE
//
//  Created by sy.best on 2023/9/25.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import JXSegmentedView
import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QNotification
import let SiSYPHEBase.QWidthScreen
import UIKit

/// 我的书摘书评 选择类型
enum SCLCMeManagerType: Int {
    /// 点赞
    case like = 0
    /// 评论
    case comment = 1
}

class SCLikeCommentMeVC: SBaseViewController {
    private var _type: SCLCMeManagerType?

    var type: SCLCMeManagerType {
        get {
            if _type == nil {
            }
            return _type ?? .like
        }
        set {
            if newValue != _type {
                self.rootTypeSegmentedView.defaultSelectedIndex = newValue == .comment ? 1 : 0
            }
            _type = newValue
        }
    }

    /// 线上订单选择index
    var index: Int = 0

    // MARK: - Life cycle

    override func viewDidLoad() {
        super.viewDidLoad()
        pageViewName = "点赞评论"
        viewLayout()
    }

    override var preferredStatusBarStyle: UIStatusBarStyle {
        return .default
    }

    override func viewWillAppear(_ animated: Bool) {
        super.viewWillAppear(animated)
    }

    override func willMove(toParent parent: UIViewController?) {
        super.willMove(toParent: parent)
        if parent == nil {
        }
    }

    deinit {
        QNotification.removeObserver(self)
    }

    // MARK: - viewLayout

    func viewLayout() {
        customNavBarView.barCentreStyle = .text
        customNavBarView.title = "点赞评论"

        view.backgroundColor = .xFAFAFA

        view.addSubview(rootTypeSegmentedView)
        view.addSubview(rootListContainerView)

        rootTypeSegmentedView.listContainer = rootListContainerView
        rootTypeSegmentedView.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.top.equalTo(NavBarHeight)
            make.height.equalTo(kSegmentedHeight)
        }

        rootListContainerView.snp.makeConstraints { make in
            make.bottom.left.right.equalToSuperview()
            make.top.equalTo(self.rootTypeSegmentedView.snp.bottom)
        }

        rootTypeSegmentedView.addSubview(bottomLine)
        bottomLine.snp.makeConstraints { make in
            make.left.bottom.right.equalToSuperview()
            make.height.equalTo(1)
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
        indicator.verticalOffset = 1
        indicator.indicatorHeight = 2
        indicator.si.viewRadius(1)
        indicator.indicatorColor = .x048726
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

    fileprivate lazy var rootTopTitles: JXSegmentedTitleDataSource = { // 顶部标题栏数据源
        let title = JXSegmentedTitleDataSource()
        title.titles = ["点赞", "评论"]
        title.isItemSpacingAverageEnabled = false
        title.isTitleZoomEnabled = false
        title.titleNormalColor = .x7A7A7A
        title.titleSelectedColor = .black
        title.titleSelectedFont = .xMedium(16)
        title.titleNormalFont = .xRegular(16)
        title.itemWidth = (QWidthScreen - kSegmentedMargin * 2) / CGFloat(title.titles.count)
        title.itemWidthIncrement = 0
        title.itemSpacing = 0
        return title
    }()

    /// 点赞
    fileprivate var thumbsController = PersonalLikeCommentVC().then { controller in
        controller.userCode = SiSYPHEAuth.userModel?.userCode
    }
    
//    fileprivate lazy var thumbsController = PersonalLikeManagerVC().then { controller in
//        controller.userCode = SiSYPHEAuth.userModel?.userCode
//        controller.index = 0
//        controller.twoStyle = true
//    }

    /// 评论
    fileprivate lazy var commentController = PersonalCommentVC().then { _ in
    }

    /// 底部分割线
    private lazy var bottomLine = UIView().then { view in
        view.backgroundColor = .xF0F0F0
    }
}

extension SCLikeCommentMeVC: JXSegmentedViewDelegate {
    func segmentedView(_ segmentedView: JXSegmentedView, didSelectedItemAt index: Int) {
    }
}

extension SCLikeCommentMeVC: JXSegmentedListContainerViewDataSource {
    func numberOfLists(in listContainerView: JXSegmentedListContainerView) -> Int {
        return rootTopTitles.titles.count
    }

    func listContainerView(_ listContainerView: JXSegmentedListContainerView, initListAt index: Int)
        -> JXSegmentedListContainerViewListDelegate {
        if index == 0 {
            return thumbsController
        } else {
            return commentController
        }
    }
}

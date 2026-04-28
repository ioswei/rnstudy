//
//  MessageCommentController.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2020/12/22.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//


import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QWidthScreen
import UIKit
import JXSegmentedView

class MessageCommentController: SBaseViewController {
    let messageViewModel: MessageVModel = MessageVModel()
    var isTopAllReadMsg: Bool = false
    override func viewDidLoad() {
        super.viewDidLoad()
        self.viewLayout()
        self.bindViewModel()
    }

    // MARK: - viewLayout
    func viewLayout() {
        self.view.backgroundColor = .xFAFAFA
        self.customTitle = "评论与赞"
        let listContainerView = JXSegmentedListContainerView(dataSource: self)
        listContainerView.scrollView.isScrollEnabled = false
        self.view.addSubview(listContainerView)
        self.view.addSubview(self.topView)
        listContainerView.snp.makeConstraints { (make) in
            make.bottom.left.right.equalToSuperview()
            make.top.equalTo(topView.snp.bottom)
        }
        self.topView.listContainer = listContainerView
        self.topView.snp.makeConstraints { (make) in
            make.leading.trailing.equalToSuperview()
            make.top.equalTo(NavBarHeight)
            make.height.equalTo(44)
        }

        self.topView.addSubview(segmentView)
        self.segmentView.snp.makeConstraints { (make) in
            make.edges.equalToSuperview()
        }
    }
    // MARK: - bindViewModel
    func bindViewModel() {
        self.segmentView.functionBlock = { [weak self] (params) in
            guard let self = self else { return }
            if let selectIndex = params as? Int {
                self.topView.selectItemAt(index: selectIndex)

                if selectIndex == 0 {
                    Tracker.track(event: SysAnalyticMessageEventName.clickMessagetabBarComment.rawValue)
                } else {
                    Tracker.track(event: SysAnalyticMessageEventName.clickMessagetabBarLike.rawValue)
                }
            }
        }
        self.messageViewModel.resultObject.subscribe(onNext: { [weak self](action) in
            guard let self = self else { return }
            self.segmentView.commentCount = self.messageViewModel.fetchQueryMessageCuont(tagList: [.commentMy])
            self.segmentView.thumbsUpCount = self.messageViewModel.fetchQueryMessageCuont(tagList: [.thubmsUpMy])
            switch action {
            case .toast(let message):
                QToast(message: message)
            case .next(let result):
                if let mesageType = result as? MessageCenterResponNextEventType,
                   mesageType == .readMessage {
                    self.viewWillAppear(true)
                    if self.isTopAllReadMsg == true {
                        self.messageThumbsController.refreshAllMessageBlock?()
                        self.messageCommentController.refreshAllMessageBlock?()
                        self.isTopAllReadMsg = false
                    } else {
                        self.messageThumbsController.refreshAllMessageBlock?()
                    }
                }
            default:
                break
            }
        }, onError: nil, onCompleted: nil, onDisposed: nil).disposed(by: rx.disposeBag)
    }

    // MARK: - lazy properties
    lazy var topView: JXSegmentedView = {
        let view = JXSegmentedView()
        let indicator = JXSegmentedIndicatorLineView()

        view.indicators = [indicator]
        view.dataSource = self.topTitles
        view.contentEdgeInsetLeft = kSegmentedMargin
        view.contentEdgeInsetRight = kSegmentedMargin
        view.backgroundColor = .white
        view.delegate = self
        view.clipsToBounds = false
        view.layer.masksToBounds = false
        return view
    }()
    ///真实的JXSegmentedView
    lazy var segmentView: MessageCommentSegmentView = {
        let view = MessageCommentSegmentView()
        view.selectIndex = 0
        return view
    }()

    lazy var topTitles: JXSegmentedTitleDataSource = {
        let title = JXSegmentedTitleDataSource()
        title.titles = ["评论我的", "点赞我的"]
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

    let messageCommentController = MessageCommentVC()
    let messageThumbsController = MessageThumbsUpController()
    // MARK: - system
    override func viewWillAppear(_ animated: Bool) {
        super.viewWillAppear(animated)
       
        self.messageViewModel.queryMsgCount([MessageType.commentMy.rawValue, MessageType.thubmsUpMy.rawValue])
    }

    override func willMove(toParent parent: UIViewController?) {
        super.willMove(toParent: parent)
    }
}

extension MessageCommentController: JXSegmentedListContainerViewListDelegate, JXSegmentedListContainerViewDataSource {
    func listView() -> UIView {
        return UITableView()
    }

    func numberOfLists(in listContainerView: JXSegmentedListContainerView) -> Int {
        return self.topTitles.dataSource.count
    }

    func listContainerView(_ listContainerView: JXSegmentedListContainerView, initListAt index: Int) -> JXSegmentedListContainerViewListDelegate {
        if index == 0 {
            return self.messageCommentController
        } else {
            return self.messageThumbsController
        }
    }
}

extension MessageCommentController: JXSegmentedViewDelegate {
    func segmentedView(_ segmentedView: JXSegmentedView, didSelectedItemAt index: Int) {
        self.segmentView.selectIndex = index
    }
}


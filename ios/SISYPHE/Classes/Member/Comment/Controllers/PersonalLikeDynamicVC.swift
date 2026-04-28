//
//  PersonalLikeDynamicVC.swift
//  SISYPHE
//
//  Created by 何文学 on 2022/11/26.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QHeightScreen
import SiSYPHEUrlRoutes

import Kingfisher
import UIKit
import SnapKit
import RxCocoa
import JXSegmentedView
import SiSYPHEUIKit

class PersonalLikeDynamicVC: SBaseViewController {
    lazy var dynamicTableView = UITableView(frame: .zero, style: .plain).then { tableView in
        tableView.si.tableViewDefault()
        tableView.backgroundColor = .xFAFAFA
        tableView.separatorInset = .zero
        tableView.separatorColor = .clear
        tableView.contentInset = UIEdgeInsets(top: 0, left: 0, bottom: QHeightBottom, right: 0)
        tableView.tableFooterView = UIView()
        tableView.register(cellWithClass: MyBookCommentThumbCell.self)
        tableView.register(cellWithClass: MyBookDigestThumbCell.self)
        tableView.dataSource = self
        tableView.delegate = self
        tableView.accessibilityValue = kContentListValue
    }

    private let viewModel = PersonalLikeDynamicViewModel()
    
    var userCode: String? {
        didSet {
            self.viewModel.userCode = self.userCode
        }
    }
    
    var shareKit: ImageViewShareKit?
    
    override func viewDidLoad() {
        super.viewDidLoad()
        pageViewName = "点赞我的动态页面"
        viewLayout()
        bind()
    }
    
    func viewLayout() {
        isHiddenCustomNavBarView = true
        view.addSubview(dynamicTableView)
        dynamicTableView.snp.makeConstraints { maker in
            maker.edges.equalToSuperview()
        }
    }
    
    func bind() {
        dynamicTableView.si.addPullToRefresh { [weak self] in
            guard let self = self else { return }
            self.viewModel.loadPraisedDynamicList(refresh: true)
        }
        dynamicTableView.si.addInfiniteScrolling { [weak self] in
            guard let self = self else { return }
            self.viewModel.loadPraisedDynamicList()
        }
        
        viewModel.resultObject.subscribe(onNext: { [weak self] action in
            guard let self = self else { return }
            switch action {
            case let .next(sender):
                let allow = (sender as? Bool) ?? true
                self.dynamicTableView.accessibilityValue = allow ? kContentListValue : kPersonPageAuthValue
                self.dynamicTableView.si.reloadDataWithStyle()
            case let .refresh(index):
                if let row = index as? Int {
                    self.dynamicTableView.deleteRows(at: [IndexPath(row: row, section: 0)], with: .automatic)
                }
            default:
                break
            }
        }).disposed(by: rx.disposeBag)
        
        viewModel.refreshObject.subscribe(onNext: { [weak self] sender in
            guard let self = self else { return }
            if let index = sender as? Int {
                let indexPath = IndexPath(row: index, section: 0)
                self.dynamicTableView.reloadRows(at: [indexPath], with: .none)
            }
        }).disposed(by: rx.disposeBag)
        
        viewModel.refreshStatus.asDriver().drive(onNext: { [weak self] status in
            guard let self = self else { return }
            switch status {
            case .endHeaderRefresh:
                self.dynamicTableView.si.closeLoading()
            case .endFooterRefresh:
                self.dynamicTableView.si.closeLoading()
            case .noMoreData:
                self.dynamicTableView.si.closeLoading(true, false)
            default:
                break
            }
        }).disposed(by: rx.disposeBag)
        
        viewModel.loadPraisedDynamicList(refresh: true, showsLoading: true)
    }
    
    func showMoreView(at index: Int) {
        let commentModel = viewModel.reviewList[index]
        var moreArray: [CommentsMoreType] = [CommentsMoreType]()
        if commentModel.examineState == .success {
            moreArray.insert(.commentsMoreShare, at: 0)
        }
        moreArray.append(commentModel.reviewUser.userCode == SiSYPHEAuth.userModel?.userCode ? .commentsMoreDelete : .commentsMoreReport)
        //v1.12.0 增加视频  只有分享
        if commentModel.reviewType == .video {
            moreArray.removeAll()
            commentModel.shareModel.title = commentModel.reviewVideo.videoTitle
            commentModel.shareModel.desc = commentModel.reviewVideo.videoDescribe
            commentModel.shareModel.duration = QTools.dealDurationTime(time: commentModel.reviewVideo.videoDuration)
            commentModel.shareModel.coverImage = commentModel.reviewVideo.videoImgUrl
            commentModel.shareModel.shareUrl = commentModel.reviewVideo.shareUrl
            if let imageUrl = URL(string: commentModel.reviewVideo.videoImgUrl) {
                KingfisherManager.shared.retrieveImage(with: imageUrl) { result in
                    switch result {
                    case let .success(imageResult):
                        commentModel.shareModel.thumbImage = imageResult.image
                        commentModel.shareModel.videoImage = imageResult.image
                    default:
                        break
                    }
                }
            }
            moreArray.append(.commentsMoreShare)
        }
        
        QCommentMoreView.sharedInstance.contentsMoreTypes = moreArray
        QCommentMoreView.sharedInstance.show()
        QCommentMoreView.sharedInstance.resultBlock = { [weak self] model in
            guard let self = self else { return }
            let reviewId = commentModel.reviewType == .excerpt ? commentModel.reviewAbstract.reviewId : commentModel.reviewComment.reviewId
            if let reportModel = model as? MyAfterRefundtypeModel {
                // 举报
                if reportModel.editStatus == 0 {
                    self.viewModel.reportReview(code: reviewId,
                                                tipoffCode: reportModel.code,
                                                reason: reportModel.content)
                } else {
                    CommonAlertView.exp_textFieldShow(reportModel.content,
                                                      nil,
                                                      "取消",
                                                      "提交",
                                                      "举报原因(选填)", { [weak self] comfirm, text in
                        if comfirm {
                            self?.viewModel.reportReview(code: reviewId,
                                                         tipoffCode: reportModel.code,
                                                         reason: "\(reportModel.content):\(text ?? "")")
                        }
                        
                    })
                }
            } else if let moreModel = model as? QCommtentMoreModel {
                switch moreModel.type {
                case .commentsMoreDelete:
                    CommonAlertView.exp_show("是否删除该内容？", nil, "取消", "删除") { (cancel) -> Void in
                        if cancel {
                            self.viewModel.removeReview(code: reviewId, at: index)
                        }
                    }
                case .commentsMoreShare:
                    
                    let shareKit = ImageViewShareKit().then { kit in
                        kit.shareViewStyle = .ugcBookCardShareChannal
                    }
                    
                    self.shareKit = shareKit
                    ImageShareActionView.initWithStyle(viewStyle: .ugcBookShareChannal, show: true, actionEventBlock: { [weak self] (eventType, _) in
                        guard let self = self else { return }
                        if eventType == .makerPosterType {
                            shareKit.shareModel = commentModel.shareModel
                            if commentModel.reviewType == .review {
                                shareKit.showCardType(cardType: .bookComment)
                            } else if commentModel.reviewType == .excerpt {
                                shareKit.showCardType(cardType: .bookDigest)
                            } else if commentModel.reviewType == .video {
                                shareKit.showCardType(cardType: .video)
                            }
                            shareKit.shareSuccessBlock = { [weak self] (eventType, _, flag) in
                                guard let self = self else { return }
                                if flag && eventType != .savePhotos {
                                    SIToast.makeToast("分享成功")
                                }
                            }
                        }
                    }, shareModel: commentModel.shareModel, shareSuccessBlock: { [weak self] (eventType, _, flag) in
                        guard let self = self else { return }
                        if flag && eventType != .savePhotos {
                            SIToast.makeToast("分享成功")
                        }
                    })
                default:
                    break
                }
            }
        }
    }
}

extension PersonalLikeDynamicVC: UITableViewDataSource, UITableViewDelegate {
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return viewModel.reviewList.count
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let model = viewModel.reviewList[indexPath.row]
        var cell = MyDynamicThumbCell()
        if model.reviewType == .review {
            cell = tableView.dequeueReusableCell(withClass: MyBookCommentThumbCell.self)
            if let cell = cell as? MyBookCommentThumbCell {
                cell.separator.isHidden = viewModel.reviewList.count - 1 == indexPath.row
            }
        } else {
            cell = tableView.dequeueReusableCell(withClass: MyBookDigestThumbCell.self)
            if let cell = cell as? MyBookDigestThumbCell {
                cell.separator.isHidden = viewModel.reviewList.count - 1 == indexPath.row
            }
        }
        cell.commentModel = model
        cell.commentType = .personalThumb
        cell.detailAcionBlack = { [weak self] clickCell in
            if let likeClickCell = clickCell as? MyDynamicThumbCell {
                if let clickIndexPath = self?.dynamicTableView.indexPath(for: likeClickCell) {
                    self?.tableView(tableView, didSelectRowAt: clickIndexPath)
                }
            }
        }
        cell.thumbActionBlock = { [weak self] clickCell in
            ///v1.12.0 在客人态 主页时 取消点赞 
            if let likeClickCell = clickCell as? MyDynamicThumbCell {
                if likeClickCell.commentModel?.reviewType == .video {
                    if let videoCell = likeClickCell as? MyBookDigestThumbCell, let clickIndexPath = self?.dynamicTableView.indexPath(for: likeClickCell) {
                        self?.viewModel.deleteVideo(at: clickIndexPath.row, selected: videoCell.selectedLike)
                    }
                } else {
                    if let clickIndexPath = self?.dynamicTableView.indexPath(for: likeClickCell) {
                        self?.viewModel.commentThumbUp(at: clickIndexPath.row)
                    }
                }
                
            }
        }
        cell.moreActionBlock = { [weak self] clickCell in
            if let moreClickCell = clickCell as? MyDynamicThumbCell {
                if let clickIndexPath = self?.dynamicTableView.indexPath(for: moreClickCell) {
                    self?.showMoreView(at: clickIndexPath.row)
                }
            }
        }
        
        return cell
    }
    
    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        let likeModel = viewModel.reviewList[indexPath.row]
        //v1.12.0 增加视频
        if likeModel.reviewType == .video {
            let vc = VideoDetailVC()
            vc.videoId = likeModel.reviewVideo.videoId
            QLink.link(vc)
        } else {
            if likeModel.reviewType == .review {
                routeToURL(SiSYPHEURLPathMap.routeReadBookExtract.rawValue, ["categoryId": likeModel.reviewComment.reviewId, "refType": 8])
            } else {
                routeToURL(SiSYPHEURLPathMap.routeReadBookExtract.rawValue, ["categoryId": likeModel.reviewAbstract.reviewId, "refType": 9])
            }
//            let vc = ReviewDetailVC()
//            if likeModel.reviewType == .review {
//                vc.refTuple = (likeModel.reviewComment.reviewId, 8)
//            } else {
//                vc.refTuple = (likeModel.reviewAbstract.reviewId, 9)
//            }
//            QLink.link(vc)
        }
        
    }
}

extension PersonalLikeDynamicVC: JXSegmentedListContainerViewListDelegate {
    func listView() -> UIView {
        return view
    }
}

//
//  PersonalLikeCommentVC.swift
//  SISYPHE
//
//  Created by trimaximus on 2020/12/15.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QHeightScreen
import SiSYPHEUrlRoutes

import JXSegmentedView
import UIKit


class PersonalLikeCommentVC: SBaseViewController {
    lazy var commentTableView = UITableView(frame: .zero, style: .plain).then { tableView in
        tableView.si.tableViewDefault()
        tableView.backgroundColor = .xFAFAFA
        tableView.separatorInset = .zero
        tableView.separatorColor = .clear
        tableView.contentInset = UIEdgeInsets(top: 0, left: 0, bottom: QHeightBottom, right: 0)
        tableView.tableFooterView = UIView()
        tableView.register(cellWithClass: MyCommentCell.self)
        tableView.dataSource = self
        tableView.delegate = self
    }

    let viewModel = PersonalLikeCommentViewModel()

    var userCode: String? {
        didSet {
            self.viewModel.userCode = self.userCode
        }
    }

    override func viewDidLoad() {
        super.viewDidLoad()
        pageViewName = "点赞我的评论页"
        viewLayout()
        bind()
    }

    func viewLayout() {
        isHiddenCustomNavBarView = true
        view.addSubview(commentTableView)
        commentTableView.snp.makeConstraints { maker in
            maker.edges.equalToSuperview()
        }
        commentTableView.emptyTapBlock = {[weak self] in
            guard let self = self else { return }
            self.viewModel.loadPraisedCommentList(refresh: true, showsLoading: true)
        }
    }

    func bind() {
        commentTableView.si.addPullToRefresh { [weak self] in
            guard let self = self else { return }
            self.viewModel.loadPraisedCommentList(refresh: true)
        }
        commentTableView.si.addInfiniteScrolling { [weak self] in
            guard let self = self else { return }
            self.viewModel.loadPraisedCommentList()
        }

        viewModel.resultObject.subscribe(onNext: { [weak self] action in
            guard let self = self else { return }
            switch action {
            case let .next(_):
                self.commentTableView.si.reloadData(.empty)
            case let .refresh(index):
                if let row = index as? Int {
                    self.commentTableView.deleteRows(at: [IndexPath(row: row, section: 0)], with: .automatic)
                }
            case .lost:
                self.commentTableView.si.reloadData(.lost)
            case .failed:
                self.commentTableView.si.reloadData(.faild)
            default:
                break
            }
        }).disposed(by: rx.disposeBag)

        viewModel.refreshObject.subscribe(onNext: { [weak self] sender in
            guard let self = self else { return }
            if let index = sender as? Int {
                let indexPath = IndexPath(row: index, section: 0)
                self.commentTableView.reloadRows(at: [indexPath], with: .none)
            }
        }).disposed(by: rx.disposeBag)

        viewModel.refreshStatus.asDriver().drive(onNext: { [weak self] status in
            guard let self = self else { return }
            switch status {
            case .endHeaderRefresh:
                self.commentTableView.si.closeLoading()
            case .endFooterRefresh:
                self.commentTableView.si.closeLoading()
            case .noMoreData:
                self.commentTableView.si.closeLoading(true, false)
            default:
                break
            }
        }).disposed(by: rx.disposeBag)

        viewModel.loadPraisedCommentList(refresh: true, showsLoading: true)
    }

    func showMoreView(at index: Int) {
        let commentModel = viewModel.commentList[index]
        var moreArray: [CommentsMoreType] = [.commentsMoreCopy]
        moreArray.append(commentModel.userCode == SiSYPHEAuth.userModel?.userCode ? .commentsMoreDelete : .commentsMoreReport)
        if commentModel.appCommentMainDTO.refId != nil {
            if commentModel.appCommentMainDTO.review != nil {
                if commentModel.appCommentMainDTO.show {
                    moreArray.insert(.commentsMoreShare, at: 0)
                }
            } else {
                moreArray.insert(.commentsMoreShare, at: 0)
            }
        }
        QCommentMoreView.sharedInstance.contentsMoreTypes = moreArray
        QCommentMoreView.sharedInstance.show()
        QCommentMoreView.sharedInstance.resultBlock = { [weak self] model in
            guard let self = self else { return }
            if let reportModel = model as? MyAfterRefundtypeModel {
                // 举报
                if reportModel.editStatus == 0 {
                    self.viewModel.reportComment(code: commentModel.commentCode,
                                                 tipoffCode: reportModel.code,
                                                 reason: reportModel.content)
                } else {
                    CommonAlertView.exp_textFieldShow(reportModel.content,
                                                      nil,
                                                      "取消",
                                                      "提交",
                                                      "举报原因(选填)", { [weak self] comfirm, text in
                                                          if comfirm {
                                                              self?.viewModel.reportComment(code: commentModel.commentCode,
                                                                                            tipoffCode: reportModel.code,
                                                                                            reason: "\(reportModel.content):\(text ?? "")")
                                                          }

                                                      })
                }
            } else if let moreModel = model as? QCommtentMoreModel {
                switch moreModel.type {
                case .commentsMoreCopy:
                    if commentModel.content.count > 0 {
                        UIPasteboard.general.string = commentModel.content
                        QToast(message: "已复制")
                    }
                case .commentsMoreDelete:
                    CommonAlertView.exp_show("是否删除该内容？", nil, "取消", "删除") { (cancel) -> Void in
                        if cancel {
                            self.viewModel.deleteComment(code: commentModel.commentCode, at: index)
                        }
                    }
                case .commentsMoreShare:
                    //v1.12.0 视频合并进入动态 增加对应判断
                    if commentModel.appCommentMainDTO.review != nil && commentModel.refType != .video {
                        let shareView = UGCCommendShareKit()
                        shareView.singleShareViewLayout()
                        shareView.appCommentMainDTO = commentModel.appCommentMainDTO
                        shareView.shareModel = commentModel
                        DispatchQueue.main.asyncAfter(deadline: .now() + .milliseconds(10)) {
                            shareView.shotImageView.image = shareView.contentView.screenshot
                        }
                        UIWindow.key?.addSubview(shareView)
                        shareView.show()
                    } else {
                        let shareView = SingleCommentShareKit()
                        shareView.singleShareViewLayout()
                        shareView.appCommentMainDTO = commentModel.appCommentMainDTO
                        shareView.shareModel = commentModel
                        DispatchQueue.main.asyncAfter(deadline: .now() + .milliseconds(10)) {
                            shareView.shotImageView.image = shareView.contentView.screenshot
                        }
                        UIWindow.key?.addSubview(shareView)
                        shareView.show()
                    }
                default:
                    break
                }
            }
        }
    }
}

extension PersonalLikeCommentVC: UITableViewDataSource, UITableViewDelegate {
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return viewModel.commentList.count
    }

    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withClass: MyCommentCell.self)
        cell.separator.isHidden = (viewModel.commentList.count - 1 == indexPath.row)
        let model = viewModel.commentList[indexPath.row]
        cell.openActionBlock = {
//            tableView.reloadRows(at: [indexPath], with: .automatic)
            tableView.reloadData()
        }
        
        cell.commentModel = model
        cell.commentType = .personalThumb
        cell.thumbActionBlock = { [weak self] clickCell in
            if let likeClickCell = clickCell as? MyCommentCell {
                if let clickIndexPath = self?.commentTableView.indexPath(for: likeClickCell) {
                    self?.viewModel.commentThumbUp(at: clickIndexPath.row)
                }
            }
        }
        cell.moreActionBlock = { [weak self] clickCell in
            if let moreClickCell = clickCell as? MyCommentCell {
                if let clickIndexPath = self?.commentTableView.indexPath(for: moreClickCell) {
                    self?.showMoreView(at: clickIndexPath.row)
                }
            }
        }

        cell.parentClickBlock = { [weak self] in
            if let review = model.appCommentMainDTO.review, model.parentCode == "0" {
                //v1.12.0 增加返回review字段 3为视频
                if review.reviewType == .video {
                    let detailVC = VideoDetailVC()
                    detailVC.videoId = review.reviewVideo.videoId
                    self?.navigationController?.pushViewController(detailVC, animated: true)
                } else {
                    //帖子详情
                    if review.reviewType == .review {
                        routeToURL(SiSYPHEURLPathMap.routeReadBookExtract.rawValue, ["categoryId": review.reviewComment.reviewId, "refType": 8])
                    } else {
                        routeToURL(SiSYPHEURLPathMap.routeReadBookExtract.rawValue, ["categoryId": review.reviewAbstract.reviewId, "refType": 9])
                    }
//                    let vc = ReviewDetailVC()
//                    if review.reviewType == .review {
//                        vc.refTuple = (review.reviewComment.reviewId, 8)
//                    } else {
//                        vc.refTuple = (review.reviewAbstract.reviewId, 9)
//                    }
//                    QLink.link(vc)
                }
            } else {
                let parentItem = model.parentDTO
                if parentItem.refType == .blockbuster {
                    /// 重磅发售
                    let toolsVC = ActivitiesToolsVC()
                    toolsVC.pageType = .blockbusterDetail
                    toolsVC.activityToolsId = parentItem.refId
                    toolsVC.commentCode = parentItem.commentCode
                    QLink.link(toolsVC)
                } else {
                    let commentDetailVC = CommentDetailVC()
                    commentDetailVC.refType = parentItem.refType
                    commentDetailVC.commentCode = parentItem.commentCode
                    self?.navigationController?.pushViewController(commentDetailVC, animated: true)
                }
            }
        }
        return cell
    }

    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        let model = viewModel.commentList[indexPath.row]
        if model.refType == .blockbuster {
            /// 重磅发售
            let toolsVC = ActivitiesToolsVC.blockbusterDetailVC(model.refId ?? "")
            toolsVC.commentCode = model.commentCode
            QLink.link(toolsVC)
        } else {
            let commentDetailVC = CommentDetailVC()
            commentDetailVC.refType = model.refType
            commentDetailVC.commentCode = model.commentCode
            navigationController?.pushViewController(commentDetailVC, animated: true)
        }
    }
}

extension PersonalLikeCommentVC: JXSegmentedListContainerViewListDelegate {
    func listView() -> UIView {
        return view
    }
}

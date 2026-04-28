//
//  AllCommentShareVC.swift
//  SISYPHE
//
//  Created by 我心永恒 on 2020/9/18.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import class RxRelay.BehaviorRelay
import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QHeightStatus
import class SiSYPHEBase.DebugLogTool
import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QiPhoneX
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QNotification
import let SiSYPHEBase.kMargin
import UIKit



class AllCommentShareVC: SBaseViewController {
    override func viewDidLoad() {
        super.viewDidLoad()
        viewLayout()
        shareCloseImageViewClick()
        QNotification.addObserver(self, selector: #selector(closeVC), name: NSNotification.Name(rawValue: "closeShareVC"), object: nil)
        tableView.frame.size = tableView.contentSize
    }

    override func viewWillAppear(_ animated: Bool) {
        super.viewWillAppear(animated)
        show()
    }

    var commentList = [CommentListModel]()

    // MARK: - viewLayout

    func viewLayout() {
        isHiddenCustomNavBarView = true
        view.backgroundColor = .clear
        tableView.backgroundColor = .clear
        view.addSubview(bgImageView)
        view.addSubview(tableView)
        view.addSubview(shareCloseImageView)
        view.addSubview(titleLabel)
        view.addSubview(shareBottomView)
        view.bringSubviewToFront(shareBottomView)
        shareBottomView.snp.makeConstraints { maker in
            maker.left.right.bottom.equalToSuperview()
            maker.height.equalTo(146 + (QiPhoneX ? 8 : 0))
        }
        tableView.snp.makeConstraints {
            $0.top.equalToSuperview().offset(NavBarHeight + ImageViewShareKit.kScroNavMargin)
            $0.left.equalTo(0)
            $0.right.equalTo(0)
            $0.bottom.equalTo(0)
        }
        shareCloseImageView.snp.makeConstraints { (make) in
            make.right.equalTo(-kMargin)
            make.top.equalTo(QHeightStatus + ImageViewShareKit.kCloseMargin)
            make.width.height.equalTo(20)
        }
        
        titleLabel.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.centerY.equalTo(shareCloseImageView)
        }

        bgImageView.snp.makeConstraints {
            $0.edges.equalToSuperview()
        }
        
        blurView.snp.makeConstraints { make in
            make.edges.equalTo(bgImageView)
        }

        tableView.alwaysBounceHorizontal = false
        if #available(iOS 11.0, *) {
            tableView.contentInsetAdjustmentBehavior = .never
        } else {
            // Fallback on earlier versions
        }

        if let subjectModel = mainInfo, subjectModel.refType == .shareWinWill {
            tableView.backgroundColor = UIColor.clear
        }
    }

    override func viewDidLayoutSubviews() {
        super.viewDidLayoutSubviews()
        tableView.frame.size = tableView.contentSize
        tableView.contentInset = UIEdgeInsets(top: 0, left: 0, bottom: tableView.contentSize.height + 146 + (QiPhoneX ? 8 : 0) + 44 + (NavBarHeight + ImageViewShareKit.kScroNavMargin) - QHeightScreen, right: 0)
    }

    // MARK: - Getter

    lazy var tableView: UITableView = {
        let tableV = UITableView(frame: .zero, style: .grouped)
        tableV.register(cellWithClass: CommentShareCell.self)
        tableV.register(cellWithClass: CommentShareTopCell.self)
        tableV.register(cellWithClass: CommentShareSubCell.self)
        tableV.register(cellWithClass: CommentShareMarginCell.self)

        tableV.delegate = self
        tableV.dataSource = self
        tableV.separatorStyle = .none
        tableV.si.tableViewDefault()
        tableV.tableHeaderView = headerView
        return tableV
    }()

    lazy var headerView: CommentShareHeaderView = { // 头部view
        let topView = CommentShareHeaderView(frame: CGRect(x: 0, y: 0, width: self.view.width, height: 154))
        return topView
    }()

    lazy var footerView = CommentShareFooterView()

    lazy var shareCloseImageView = UIImageView().then {
        $0.image = R.image.shareClose()
        $0.contentMode = .scaleAspectFit
        $0.clipsToBounds = true
    }
    
    lazy var titleLabel = UILabel.label(.xRegular(16), textColor: .white, text: "生成分享海报")

    lazy var shareBottomView = ShareBottomView()

    lazy var bgImageView = UIImageView().then {
        $0.contentMode = .scaleAspectFill
        $0.image = R.image.lib_read_calendar_bg()
        $0.addSubview(blurView)
//        if let subjectModel = self.mainInfo, subjectModel.refType == .article || subjectModel.refType == .goods || subjectModel.refType == .activity || subjectModel.refType == .author {
//
//        }
    }

    var blurView: UIVisualEffectView = UIVisualEffectView(effect: UIBlurEffect(style: .light)).then { view in
        view.clipsToBounds = true
        view.isHidden = true
    }

    // MARK: - Properties

    var commentListModel = CommentShareViewModel().then {
        $0.isShare = true
    }

    var totalVariable = BehaviorRelay<Int>(value: 0) // 热门
    var mainInfo: CommentSubjectModel? {
        didSet {
            if let tempMainInfo = mainInfo {
//                tempMainInfo.refType = .shareWinWill //测试数据

                if tempMainInfo.refType == .winWill {
                    tempMainInfo.refType = .shareWinWill
                }

                footerView.model = tempMainInfo
                if tempMainInfo.refType != .calendar {
                    blurView.isHidden = false
                    if tempMainInfo.refType == .article {
                        let imageUrlString = tempMainInfo.articleShowImgDTO?.showListImg?.first
                        bgImageView.si.loadImagePath(path: imageUrlString, placeholder: R.image.lib_read_calendar_bg(), true)
                        if imageUrlString?.count ?? 0 <= 0 {
                            blurView.isHidden = true
                        }
                    } else if tempMainInfo.refType == .goods || tempMainInfo.refType == .activity || tempMainInfo.refType == .author {
                        let imageUrlString = tempMainInfo.goodsImg
                        bgImageView.si.loadImagePath(path: imageUrlString, placeholder: R.image.lib_read_calendar_bg(), true)
                        if imageUrlString.count <= 0 {
                            blurView.isHidden = true
                        }
                    } else if tempMainInfo.refType == .shareWinWill {
                        bgImageView.image = R.image.share_winwill_blur_bg()
                    }

                } else {
                    blurView.isHidden = true
                }
                headerView.mainInfoModel = tempMainInfo
                tableView.tableHeaderView = headerView
            }
        }
    }

    var passTuple: (refId: String, refType: Int)?
    var captureLongImage: UIImage?
    var refType: CommentRefType = .article

    var refTuple: (String, Int)? {
        didSet {
            if let refTuple = refTuple {
                refType = CommentRefType(rawValue: refTuple.1) ?? .article
                commentListModel.getCommentList(refTuple.0, refTuple.1, .normal, false)
                bind()
            }
        }
    }

    // MARK: - xbind

    func bind() {
        
        commentListModel.commentListVariable.asDriver().skip(1).drive(onNext: { [weak self] _ in
            guard let self = self else { return }
            self.commentList = self.commentListModel.commentList
            self.tableView.reloadData()
            self.tableView.layoutIfNeeded()

            // 防止机器慢的卡顿
            DispatchQueue.main.asyncAfter(deadline: .now() + 0.5) {
                self.getContentImageView()
            }
        }).disposed(by: rx.disposeBag)
    }

    // MARK: - private Methon

    @objc func closeVC() {
        UIView.animate(withDuration: 0.5, animations: {
            self.shareCloseImageView.transform = CGAffineTransform(translationX: 0, y: QHeightScreen)
            self.titleLabel.transform = CGAffineTransform(translationX: 0, y: QHeightScreen)
            self.tableView.transform = CGAffineTransform(translationX: 0, y: QHeightScreen)
        }, completion: { _ in
            self.view.removeFromSuperview()
        })
    }

    func show() {
        shareCloseImageView.transform = CGAffineTransform(translationX: 0, y: QHeightScreen)
        titleLabel.transform = CGAffineTransform(translationX: 0, y: QHeightScreen)
        tableView.transform = CGAffineTransform(translationX: 0, y: QHeightScreen)
        UIView.animate(withDuration: 0.5, animations: {
            self.shareCloseImageView.transform = CGAffineTransform.identity
            self.titleLabel.transform = CGAffineTransform.identity
            self.tableView.transform = CGAffineTransform.identity
        })
        shareBottomView.show(captureLongImage: captureLongImage)
    }

    private func shareCloseImageViewClick() {
        shareCloseImageView.rx.tap().subscribe(onNext: {
            UIView.animate(withDuration: 0.5, animations: {
                self.shareCloseImageView.transform = CGAffineTransform(translationX: 0, y: QHeightScreen)
                self.titleLabel.transform = CGAffineTransform(translationX: 0, y: QHeightScreen)
                self.tableView.transform = CGAffineTransform(translationX: 0, y: QHeightScreen)
                self.shareBottomView.close(withDuration: 0.0, isPass: true)
            }, completion: { _ in
                self.view.removeFromSuperview()
            })
        }).disposed(by: rx.disposeBag)
    }

    private func getContentImageView() {
        guard let tempImg = tableView.captureLongImage else {
            return
        }

        var bottomImg: UIImage!
        var topImg: UIImage = R.image.share_top_pld()!
        if mainInfo?.refType == .calendar || mainInfo?.refType == .video {
            bottomImg = R.image.lib_read_calendar_bg()!
        } else {
            bottomImg = imageFormView(view: bgImageView)
        }
        if mainInfo?.refType == .shareWinWill {
            topImg = R.image.share_top_pld_winwill()!
        }
        let resultImage = addThreeImage(bottomImage: bottomImg, addImageTwo: tempImg, topImage: topImg)
        shareBottomView.captureLongImage = resultImage
        DebugLogTool.sprint("保存长图")
    }
}

extension AllCommentShareVC: UITableViewDelegate, UITableViewDataSource {
    func numberOfSections(in tableView: UITableView) -> Int {
        return 1
    }

    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return commentList.count+1
    }

    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        if indexPath.row == commentList.count{
            let cell = tableView.dequeueReusableCell(withClass: CommentShareMarginCell.self)
            cell.isUserInteractionEnabled = false
            cell.backgroundColor = UIColor.clear
            if refType == .winWill || refType == .shareWinWill {
                cell.sysBackView.backgroundColor = UIColor.init(patternImage: R.image.share_winwill_bg()!)
            }
            return cell
        }
        if indexPath.row == 0 {
            let commentTopCell = tableView.dequeueReusableCell(withClass: CommentShareTopCell.self)
            commentTopCell.totalVariable.accept(totalVariable.value)
            if commentList.count > 0 {
                commentTopCell.model = (commentList[indexPath.row], "", .all)
            }
            commentTopCell.titleLbl.text = "共\(totalVariable.value)条精彩" + QTools.getCommentTitleName(refType)
            return commentTopCell
        } else {
            let listModel = commentList[indexPath.row]
            if listModel.parentCode != "0" { // 子评论
                let commentCell = tableView.dequeueReusableCell(withClass: CommentShareSubCell.self)
                if commentList.count > 0 {
//                    commentCell.moduleView.levelType = .shareTwo
                    commentCell.commentListModel = (commentList[indexPath.row], indexPath)
                    let preModel = commentList[indexPath.row-1]
                    commentCell.moduleView.isFirstSubComment = preModel.parentCode == "0"
                    if indexPath.row < commentList.count-1 {
                        let afterModel = commentList[indexPath.row+1]
                        commentCell.moduleView.isLastSubComment = afterModel.parentCode == "0"
                    }
                }
                return commentCell
            } else { // 父评论
                let commentCell = tableView.dequeueReusableCell(withClass: CommentShareCell.self)
                if commentList.count > 0 {
                    commentCell.commentListModel = (commentList[indexPath.row], indexPath)
                }
                return commentCell
            }
        }
    }

    func tableView(_ tableView: UITableView, heightForFooterInSection section: Int) -> CGFloat {
        if commentList.count == 1 {
            return QiPhoneX ? (199 - 25) : 130
        }
        tableView.isUserInteractionEnabled = true
        return section == 0 ? (ShareKitQrCodeView.height) : 0
    }

    func tableView(_ tableView: UITableView, heightForHeaderInSection section: Int) -> CGFloat {
        return 0
    }

    func tableView(_ tableView: UITableView, viewForHeaderInSection section: Int) -> UIView? {
        return nil
    }

    func tableView(_ tableView: UITableView, viewForFooterInSection section: Int) -> UIView? {
        return section == 0 ? footerView : nil
    }
}

extension AllCommentShareVC: UIScrollViewDelegate {
    func scrollViewDidScroll(_ scrollView: UIScrollView) {
        if tableView.contentOffset.y <= 0 {
            tableView.contentOffset.y = 0
        }
    }
}

extension AllCommentShareVC {
    func addThreeImage(bottomImage: UIImage, addImageTwo: UIImage, topImage: UIImage) -> UIImage {
        let bottomImg = addImageTwo.cgImage
        let width = bottomImg!.width + 32
        let height = bottomImg!.height + 111 * 2 + 20 * 2
        UIGraphicsBeginImageContext(CGSize(width: width, height: height))
        bottomImage.draw(in: CGRect(x: 0, y: 0, width: width, height: height))
        addImageTwo.draw(in: CGRect(x: 16, y: 111 * 2, width: bottomImg!.width, height: bottomImg!.height))
        topImage.draw(in: CGRect(x: (width - 79 * 2) / 2, y: 46 * 2, width: 79 * 2, height: 45 * 2))
        let resultImage = UIGraphicsGetImageFromCurrentImageContext()
        UIGraphicsEndImageContext()
        return resultImage!
    }

    func imageFormView(view: UIImageView) -> UIImage {
        let vVIewSize = CGSize(width: view.width, height: view.height)

        UIGraphicsBeginImageContextWithOptions(vVIewSize, false, 0.0)

        view.drawHierarchy(in: CGRect(x: 0, y: 0, width: vVIewSize.width, height: vVIewSize.height), afterScreenUpdates: true)

        let bottomImage = UIGraphicsGetImageFromCurrentImageContext()

        UIGraphicsEndImageContext()

        return bottomImage ?? view.image!
    }
}

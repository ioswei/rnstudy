//
//  VideoDetailVC.swift
//  SISYPHE
//
//  Created by 张晨曦 on 2022/8/22.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import func SiSYPHEBase.QSafeHeightTop
import func SiSYPHEBase.QSafeHeightBottom
import class SiSYPHEBase.DebugLogTool
import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QWidthScreen
import UIKit


class VideoDetailVC: UIViewController {
    // 视频播放时进入后台，要暂停播放
    static let EnterBackgroundWhenVideoIsPlayingNotification = "EnterBackgroundWhenVideoIsPlayingNotification"
    // 入参
    var videoId = ""
    // 查询视频热数据-视频播放次数时的参数
    var videoIdArr = [String]()
    // 模型
    let viewModel = VideoDetailViewModel()
    var model = VideoDetailModel()
    // 数据源
    var dataSource = [[Any]]()
    // 高度计算
    let bottomHeight = QSafeHeightBottom() > 0 ? 88 : 54
    let videoHeight = 210 * QWidthScreen / 375
    
    private lazy var shareKit = ImageViewShareKit().then { kit in
        kit.shareViewStyle = .videoCardShareChannel
    }
    
    override var preferredStatusBarStyle: UIStatusBarStyle {
        return .lightContent
    }
    
    // 是否全屏
    var isFullscreen: Bool = false
    // 评论模块动态行高
    var rowHeightArr = [Int]()
    // 第一个cell行高
    var firstCellHeight = 0
    
    override func viewDidLoad() {
        super.viewDidLoad()
        
        view.addSubview(videoView)
        view.addSubview(backBtn)
        view.addSubview(shareBtn)
        view.addSubview(tableView)
        view.addSubview(bottomView)
        view.addSubview(blankView)
        
        setUI()
        bind()
        
        NotificationCenter.default.addObserver(self, selector: #selector(dealVideoPlayStatusNoti), name: NSNotification.Name(rawValue: VideoDetailVC.EnterBackgroundWhenVideoIsPlayingNotification), object: nil)
    }
    
    @objc func dealVideoPlayStatusNoti() {
        if self.videoView.playerView.isPlaying {
            self.videoView.playerView.pause(allowAutoPlay: false)
        }
    }
    
    deinit {
        NotificationCenter.default.removeObserver(self)
    }
    
    override func viewWillAppear(_ animated: Bool) {
        super.viewWillAppear(animated)
        // 查询各个视频播放次数
        self.viewModel.queryVideoHotData(videoId: self.videoIdArr)
    }
    
    override func viewWillDisappear(_ animated: Bool) {
        super.viewWillDisappear(animated)
        
        if self.videoView.playerView.isPlaying {
            self.videoView.playerView.pause(allowAutoPlay: false)
        }
    }
    
    private func bind() {
        // 刷新视频播放次数
        self.viewModel.videoHotDataRelay.subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            UIView.performWithoutAnimation {
                let hotModel = self.viewModel.videoHotDataRelay.value
                for hotItem in hotModel {
                    if hotItem.videoId == self.model.videoBaseFrontDTO.videoId {
                        self.model.videoBaseFrontDTO.playCount = hotItem.viewNum
                    }
                    if let videoModel = self.model.moreVideoBaseFrontDTOS.first(where: {$0.videoId == hotItem.videoId}) {
                        videoModel.playCount = hotItem.viewNum
                    }
                }
                self.tableView.reloadData()
            }
        }).disposed(by: self.rx.disposeBag)
        
        // 视频详情页主要数据
        self.viewModel.videoDetailRelay.subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            self.dataSource.removeAll()
            self.videoIdArr.removeAll()
            UIView.performWithoutAnimation {
                let model = self.viewModel.videoDetailRelay.value
                self.model = model
                // 第一个
                self.dataSource.append([model.videoBaseFrontDTO])
                self.calculateFirstCellHeight(data: model.videoBaseFrontDTO)
                self.videoIdArr.append(model.videoBaseFrontDTO.videoId)
                // 人物
                if model.videoRelatedPersonFrontDTO.count > 0 {
                    self.dataSource.append(model.videoRelatedPersonFrontDTO)
                } else {
                    // 空的占位
                    self.dataSource.append([""])
                }
                // 相关好物
                if model.goodsSearchResponseDTO.count > 0 {
                    self.dataSource.append(model.goodsSearchResponseDTO)
                } else {
                    // 空的占位
                    self.dataSource.append([""])
                }
                // 评论
                if model.appCommentListV2DTOS.count > 0 {
                    self.dataSource.append(model.appCommentListV2DTOS)
                    self.calculateCommentRowHeight(list: model.appCommentListV2DTOS)
                } else {
                    // 空的占位
                    self.dataSource.append([""])
                }
                // 更多推荐 - 视频
                if model.moreVideoBaseFrontDTOS.count > 0 {
                    self.dataSource.append(model.moreVideoBaseFrontDTOS)
                    for item in model.moreVideoBaseFrontDTOS {
                        self.videoIdArr.append(item.videoId)
                    }
                } else {
                    // 空的占位
                    self.dataSource.append([""])
                }
                // 更多推荐 - 文章
                if model.moreArticleRecommends.count > 0 {
                    self.dataSource.append(model.moreArticleRecommends)
                } else {
                    // 空的占位
                    self.dataSource.append([""])
                }
                
                if model.videoBaseFrontDTO.status == 5 { // 已下架
                    self.bottomView.isHidden = true
                    self.tableView.isHidden = true
                    self.blankView.isHidden = false
                    self.defaultLabel.text = "该视频已被下架，先看看别的吧"
                } else if model.videoBaseFrontDTO.status == 6 { // 已删除
                    self.bottomView.isHidden = true
                    self.tableView.isHidden = true
                    self.blankView.isHidden = false
                    self.defaultLabel.text = "该视频已被删除，先看看别的吧"
                } else { // 都正常显示
                    self.bottomView.isHidden = false
                    self.tableView.isHidden = false
                    self.blankView.isHidden = true
                    // 底部view
                    self.bottomView.model = model
                    self.bottomView.isShowBuyButton.accept(model.goodsSearchResponseDTO.count != 0)
                    self.bottomView.buyView.isHidden = model.goodsSearchResponseDTO.count == 0
                    // 视频
                    self.videoView.videoUrl = model.videoBaseFrontDTO.videoUrl
                    self.videoView.imageView.si.loadImagePath(path: model.videoBaseFrontDTO.videoImgUrl, placeholder: R.image.video_Placeholder(), true)
                    self.videoView.playBtnClick()
                    // 界面刷新
                    self.tableView.reloadData()
                }
            }
        }).disposed(by: self.rx.disposeBag)
        
        self.viewModel.queryVideoContentDetail(videoId: self.videoId)
        
        // 底部view
        bottomView.buyView.clickBlock = { [weak self] (flag) in
            guard let self = self else { return }
            if !SiSYPHEAuth.isSignIn {
                QLink.linkLogin()
                return
            }
            self.getBookList()
        }
    }
    
    // 获取一键加购列表数据
    private func getBookList() {
        var arr = [String]()
        for item in self.model.goodsSearchResponseDTO {
            arr.append(item.spuCode)
        }
        QNetworking.request(ArticleApi.getBookList(params: ["spuList": arr]).mapi) { (model) in
            if model.code == .success {
                if let tempModel = model.transform(type: ArticleGoodsModel.self, data: model.data as? [Any]) {
                    self.buyView.show()
                    self.buyView.articleId = self.model.videoBaseFrontDTO.videoId
                    self.buyView.list = tempModel
                }
            } else {
                QToast(message: model.message ?? "获取一键加购列表失败")
            }
        }
    }
    
    // 计算第一个cell高度
    private func calculateFirstCellHeight(data: VideoBaseInfo) {
        let titleAttrStr = NSAttributedString.init(string: data.videoTitle, attributes: [.font: UIFont.sBold(20)])
        let x = titleAttrStr.si.calculateLines(QWidthScreen - 32)
        let contentAttrStr = NSAttributedString.init(string: data.videoDescribe, attributes: [.font: UIFont.xLight(14)])
        let y = contentAttrStr.si.calculateLines(QWidthScreen - 32)
        //52为视频号信息
        let height = x * 22 + y * 20 + 70 + 52
        firstCellHeight = height
    }
    
    // 计算每个评论高度
    private func calculateCommentRowHeight(list: [CommentList]) {
        for item in list {
            let attrStr = NSAttributedString.init(string: item.content, attributes: [.font: UIFont.xLight(14)])
            let x = attrStr.si.calculateLines(QWidthScreen - 76) // 计算行数
            var height = 0
            if x > 5 {
                height = 5 * 20 + 90
            } else {
                height = x * 20 + 90
            }
            rowHeightArr.append(height)
        }
    }
    
    private func setUI() {
        view.backgroundColor = .black
        videoView.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.top.equalToSuperview().offset(QSafeHeightTop())
            make.height.equalTo(videoHeight)
        }
        
        videoView.imageView.snp.remakeConstraints { make in
            make.edges.equalTo(videoView)
        }
        
        backBtn.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(16)
            make.top.equalToSuperview().offset(10 + QSafeHeightTop())
            make.width.height.equalTo(20)
        }
        backBtn.si.setEnlargeEdge(top: 10, bottom: 10, left: 10, right: 10)
        
        shareBtn.snp.makeConstraints { make in
            make.right.equalToSuperview().offset(-16)
            make.top.equalToSuperview().offset(10 + QSafeHeightTop())
            make.width.height.equalTo(24)
        }
        
        bottomView.snp.makeConstraints { make in
            make.left.right.bottom.equalToSuperview()
            make.height.equalTo(bottomHeight)
        }
        
        tableView.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.top.equalTo(videoView.snp.bottom)
            make.bottom.equalTo(bottomView.snp.top)
        }
        
        blankView.snp.makeConstraints { make in
            make.left.right.bottom.equalToSuperview()
            make.top.equalTo(videoView.snp.bottom)
        }
    }
    
    private lazy var videoView: VideoContentView = {
        let view = VideoContentView()
        view.imageView.contentMode = .top
        view.imageView.clipsToBounds = true
        view.playerView.delegate = self
        view.playBtn.setImage(R.image.pub_video_play(), for: .normal)
        return view
    }()
    
    private lazy var tableView: UITableView = {
        tableView = UITableView.init(frame: .zero, style: .grouped)
        tableView.si.tableViewDefault(false)
        tableView.separatorStyle = .none
        tableView.backgroundColor = .xFAFAFA
        tableView.contentInset = UIEdgeInsets.zero
        tableView.register(cellWithClass: VideoDetailPlayVideoCell.self)
        tableView.register(cellWithClass: VideoDetailPersonCell.self)
        tableView.register(cellWithClass: VideoDetailRelatedGoodsCell.self)
        tableView.register(cellWithClass: VideoDetailCommentCell.self)
        tableView.register(cellWithClass: VideoDetailBlankCommentCell.self)
        tableView.register(cellWithClass: VideoDetailVideoCell.self)
        tableView.register(cellWithClass: VideoDetailArticalCell.self)
        tableView.register(headerFooterViewClassWith: VideoDetailHeaderView.self)
        tableView.register(headerFooterViewClassWith: VideoDetailFooterView.self)
        tableView.dataSource = self
        tableView.delegate = self
        return tableView
    }()
    let kTableViewFooterH: CGFloat = 76
    private lazy var tableViewFooterView: UIView = {
        let view = UIView(frame: CGRect(x: 0, y: 0, width: self.view.width, height: self.kTableViewFooterH))
        view.backgroundColor = .xFAFAFA
        let lable = UILabel().then { (lable) in
            lable.text = "- 到底了 -"
            lable.textColor = UIColor.adapterColor("#B2B2B2")
            lable.font = .xRegular(12)
            lable.textAlignment = .center
            view.addSubview(lable)
            lable.snp.makeConstraints { (make) in
                make.top.equalTo(28)
                make.width.equalTo(83)
                make.height.equalTo(20)
                make.centerX.equalToSuperview()
            }
        }
        return view
    }()
    
    // 空view
    private lazy var blankView = UIView().then { view in
        view.frame = CGRect(
            x: 0.0, y: NavBarHeight, width: QWidthScreen, height: QHeightScreen - NavBarHeight)
        view.backgroundColor = .xFAFAFA
        self.view.addSubview(view)
        
        let imageView = UIImageView()
        imageView.image = R.image.no_delete()
        view.addSubview(imageView)
        imageView.snp.makeConstraints { make in
            make.centerX.equalTo(view)
            make.width.height.equalTo(130)
            make.centerY.equalTo(view).offset(-85)
        }
        view.addSubview(defaultLabel)
        defaultLabel.snp.makeConstraints { make in
            make.centerX.equalTo(view)
            make.top.equalTo(imageView.snp.bottom).offset(18)
        }
        view.isHidden = true
    }
    
    private lazy var defaultLabel: UILabel = {
        let label = UILabel()
        label.qk.setProperty(font: .xLight(14), title: "该视频已被删除，先看看别的吧", fontColor: .xBlack(0.25))
        return label
    }()
    
    private lazy var bottomView: VideoDetailNewBottomView = {
        let view = VideoDetailNewBottomView(frame: .zero, viewModel: viewModel)
        return view
    }()
    
    private lazy var backBtn: UIButton = {
        let btn = UIButton()
        btn.setBackgroundImage(R.image.videoDetail_back(), for: .normal)
        btn.addTarget(self, action: #selector(backEvents), for: .touchUpInside)
        return btn
    }()
    
    private lazy var shareBtn: UIButton = {
        let btn = UIButton()
        btn.setBackgroundImage(R.image.videoDetail_share(), for: .normal)
        btn.addTarget(self, action: #selector(shareEvents), for: .touchUpInside)
        return btn
    }()
    
    // 一键购买弹窗
    private lazy var buyView: ArticleBuyView = {
        let view = ArticleBuyView()
        view.cartReply.skip(1).subscribe(onNext: { (_) in
            //            if SiSYPHEAuth.isSignIn {
            //                CartCountRefreshManager.instance.fetchShoppingCartSum()
            //            }
        }).disposed(by: rx.disposeBag)
        return view
    }()
    
    //MARK: 点击事件
    @objc func backEvents() {
        if isFullscreen {
            self.videoView.playerCustomView.fullscreenButton.sendActions(for: .touchUpInside)
        } else {
            self.navigationController?.popViewController()
        }
    }
    
    @objc func shareEvents() {
        let shareModel = self.viewModel.videoShareRelay.value
        ImageShareActionView.initWithStyle(
            viewStyle: .videoLinkShareChannel,
            show: true,
            actionEventBlock: { [weak self] eventType, _ in
                guard let self = self else { return }
                if eventType == .makerPosterType {
                    self.shareKit.shareModel = shareModel
                    self.shareKit.showCardType(cardType: .video)
                    //v1.13.0 暂停视频
                    self.dealVideoPlayStatusNoti()
                }
                
            }, shareModel: shareModel,
            shareSuccessBlock: { [weak self] eventType, _, flag in
                if flag && eventType != .savePhotos {
                    self?.view.makeToast("分享成功")
                }
            })
    }
    
    // 相关好物cell-点击 购买按钮
    private func showSKUSelectionView(at indexPath: IndexPath) {
        let cellViewModel = model.goodsSearchResponseDTO[indexPath.row]
        //        if let lifeModel = cellViewModel.lifeModel {
        //            SKUComponent.show(from: nil, lifeModel: lifeModel, actionStyle: .cart)
        //        } else {
        //            SKUComponent.show(from: nil, spuCode: cellViewModel.spuCode, actionStyle: .cart, lifeModelLoaded: { loadLifeModel in
        //                cellViewModel.lifeModel = loadLifeModel
        //            })
        //        }
        //
        let snapshotModel = SKUInfoModel()
        snapshotModel.spuName = cellViewModel.appShowName
        snapshotModel.imgUrl = cellViewModel.appImgUrl
        snapshotModel.salePrice = "\(cellViewModel.salePrice)"
        snapshotModel.authorName = cellViewModel.authorDisplayText
        snapshotModel.pressName = cellViewModel.pressName
        snapshotModel.spuType = cellViewModel.spuType
        SKUSheet.show(spuCode: cellViewModel.spuCode,
                      usageChannel: .CART,
                      snapshotModel: snapshotModel)
    }
    
}

extension VideoDetailVC: UITableViewDelegate, UITableViewDataSource {
    
    func numberOfSections(in tableView: UITableView) -> Int {
        return self.dataSource.count
    }
    
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return self.dataSource[section].count
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        if indexPath.section == 0 {
            let cell = tableView.dequeueReusableCell(withClass: VideoDetailPlayVideoCell.self)
            cell.configData(model: model.videoBaseFrontDTO)
            cell.configUserData(model: model.pushUser)
            return cell
        } else if indexPath.section == 1 {
            if model.videoRelatedPersonFrontDTO.count > 0 {
                let cell = tableView.dequeueReusableCell(withClass: VideoDetailPersonCell.self)
                cell.configData(model: model.videoRelatedPersonFrontDTO[indexPath.row])
                return cell
            }
            return UITableViewCell()
        } else if indexPath.section == 2 {
            if model.goodsSearchResponseDTO.count > 0 {
                let cell = tableView.dequeueReusableCell(withClass: VideoDetailRelatedGoodsCell.self)
                cell.configData(model: model.goodsSearchResponseDTO[indexPath.row])
                cell.cartButton.rx.tap.subscribe(onNext: { [weak self] (_) in
                    if !SiSYPHEAuth.isSignIn {
                        QLink.linkLogin()
                        return
                    }
                    self?.showSKUSelectionView(at: indexPath)
                }).disposed(by: cell.disposeBag)
                return cell
            }
            return UITableViewCell()
        } else if indexPath.section == 3 {
            if model.appCommentListV2DTOS.count > 0 {
                let cell = tableView.dequeueReusableCell(withClass: VideoDetailCommentCell.self)
                cell.configData(model: model.appCommentListV2DTOS[indexPath.row])
                if indexPath.row == model.appCommentListV2DTOS.count - 1 {
                    cell.lineView.isHidden = true
                } else {
                    cell.lineView.isHidden = false
                }
                return cell
            } else {
                let cell = tableView.dequeueReusableCell(withClass: VideoDetailBlankCommentCell.self)
                return cell
            }
        } else if indexPath.section == 4 {
            if model.moreVideoBaseFrontDTOS.count > 0 {
                let cell = tableView.dequeueReusableCell(withClass: VideoDetailVideoCell.self)
                cell.configData(model: model.moreVideoBaseFrontDTOS[indexPath.row])
                return cell
            }
            return UITableViewCell()
        } else {
            if model.moreArticleRecommends.count > 0 {
                let cell = tableView.dequeueReusableCell(withClass: VideoDetailArticalCell.self)
                cell.configData(model: model.moreArticleRecommends[indexPath.row])
                return cell
            }
            return UITableViewCell()
        }
    }
    
    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        if indexPath.section == 2 { // 相关好物-商品详情
            if self.model.goodsSearchResponseDTO.count > 0 {
                let goodsModel = self.model.goodsSearchResponseDTO[indexPath.row]
                let vcModel = GoodsLinkModel(spuType: goodsModel.spuType, spuCode: goodsModel.spuCode, sourcePage: "视频详情页")
                QLink.linkGoodsVC(from: vcModel)
            }
        } else if indexPath.section == 3 { // 评论
            if self.model.appCommentListV2DTOS.count > 0 {
                let listVC = CommentListVC()
                listVC.refTuple = (self.model.videoBaseFrontDTO.videoId, CommentRefType.video.rawValue)
                QLink.link(listVC)
            }
        } else if indexPath.section == 4 { // 更多推荐 - 视频
            if self.model.moreVideoBaseFrontDTOS.count > 0 {
                let videoVc = VideoDetailVC()
                let videoModel = self.model.moreVideoBaseFrontDTOS[indexPath.row]
                videoVc.videoId = videoModel.videoId
                QLink.link(videoVc)
            }
        } else if indexPath.section == 5 { // 更多推荐 - 文章
            if self.model.moreArticleRecommends.count > 0 {
                let articleVc = ArticleDetailVC()
                articleVc.OriginPage_Pvar = "视频详情页"
                let articleModel = self.model.moreArticleRecommends[indexPath.row]
                articleVc.articleId = articleModel.articleId
                QLink.link(articleVc)
            }
        }
    }
    
    func tableView(_ tableView: UITableView, heightForRowAt indexPath: IndexPath) -> CGFloat {
        if indexPath.section == 0 {
            return CGFloat(firstCellHeight)
        } else if indexPath.section == 1 {
            return CGFloat(model.videoRelatedPersonFrontDTO.count > 0 ? Double(VideoDetailPersonCell.cellHeight) : 0.01)
        } else if indexPath.section == 2 {
            if model.goodsSearchResponseDTO.count > 0 {
                let good = model.goodsSearchResponseDTO[indexPath.row]
                if good.spuType == 3 {
                    return CGFloat(VideoDetailRelatedGoodsCell.cellHeight - 41)
                } else {
                    return CGFloat(VideoDetailRelatedGoodsCell.cellHeight)
                }
            }else {
                return 0.01
            }
        } else if indexPath.section == 3 {
            if model.appCommentListV2DTOS.count > 0 {
                return CGFloat(rowHeightArr[indexPath.row])
            } else {
                return CGFloat(VideoDetailBlankCommentCell.cellHeight)
            }
        } else if indexPath.section == 4 {
            return CGFloat(model.moreVideoBaseFrontDTOS.count > 0 ? Double(VideoDetailVideoCell.cellHeight) : 0.01)
        } else {
            return CGFloat(model.moreArticleRecommends.count > 0 ? Double(VideoDetailArticalCell.cellHeight) : 0.01)
        }
    }
    
    func tableView(_ tableView: UITableView, viewForHeaderInSection section: Int) -> UIView? {
        let view = tableView.dequeueReusableHeaderFooterView(withClass: VideoDetailHeaderView.self)
        if section == 0 {
            return UIView()
        } else if section == 1 {
            if model.videoRelatedPersonFrontDTO.count > 0 {
                view.isHidden = false
                
                view.topView.isHidden = false
                view.bottomView.isHidden = true
                view.lineView.isHidden = true
                view.titleLabel.text = "人物"
                view.greenTagView.isHidden = false
                view.titleLabel.snp.remakeConstraints { make in
                    make.left.equalTo(view.greenTagView.snp.right).offset(6)
                    make.centerY.equalToSuperview()
                }
                view.moreBtn.isHidden = true
                view.addToCartBtn.isHidden = true
            } else {
                view.isHidden = true
            }
        } else if section == 2 {
            if model.goodsSearchResponseDTO.count > 0 {
                view.isHidden = false
                
                view.topView.isHidden = false
                view.bottomView.isHidden = true
                view.lineView.isHidden = true
                view.titleLabel.text = "相关好物"
                view.greenTagView.isHidden = false
                view.titleLabel.snp.remakeConstraints { make in
                    make.left.equalTo(view.greenTagView.snp.right).offset(6)
                    make.centerY.equalToSuperview()
                }
                view.moreBtn.isHidden = true
                view.addToCartBtn.isHidden = false
                // 一键购买
                view.buyBlock = { [weak self] in
                    guard let self = self else { return }
                    if QLink.hasJumpLogin() {
                        self.getBookList()
                    }
                }
            } else {
                view.isHidden = true
            }
        } else if section == 3 {
            view.isHidden = false
            
            view.topView.isHidden = false
            view.bottomView.isHidden = true
            view.lineView.isHidden = true
            view.greenTagView.isHidden = true
            view.titleLabel.snp.remakeConstraints { make in
                make.left.equalToSuperview().offset(16)
                make.centerY.equalToSuperview()
            }
            view.moreBtn.isHidden = false
            view.addToCartBtn.isHidden = true
            
            if self.model.commentNum > 0 {
                view.moreBtn.isHidden = false
                let leftText = "评论 "
                var rightText = String(self.model.commentNum)
                if self.model.commentNum > 1000 {
                    rightText = "999+"
                }
                let attributedName = NSMutableAttributedString(string: "\(leftText)\(rightText)")
                let attributes: [NSAttributedString.Key: Any] = [.foregroundColor: UIColor.black,
                                                                 .font: UIFont.xRegular(12)]
                attributedName.addAttributes(attributes, range: NSRange(location: leftText.count,
                                                                        length: rightText.count))
                view.titleLabel.attributedText = attributedName
            } else {
                view.titleLabel.text = "评论"
                view.moreBtn.isHidden = true
            }
            // 传值
            view.videoId = model.videoBaseFrontDTO.videoId
        } else if section == 4 {
            if model.moreVideoBaseFrontDTOS.count > 0 {
                view.isHidden = false
                
                view.topView.isHidden = false
                view.bottomView.isHidden = false
                view.lineView.isHidden = true
                view.greenTagView.isHidden = true
                view.titleLabel.text = "更多推荐"
                view.titleLabel.snp.remakeConstraints { make in
                    make.left.equalToSuperview().offset(16)
                    make.centerY.equalToSuperview()
                }
                view.subTitleLabel.text = "视频"
                view.moreBtn.isHidden = true
                view.addToCartBtn.isHidden = true
            } else {
                view.isHidden = true
            }
            
        } else {
            if model.moreArticleRecommends.count > 0 {
                view.isHidden = false
                
                view.topView.isHidden = true
                view.lineView.isHidden = false
                view.bottomView.isHidden = false
                view.subTitleLabel.text = "文章"
            } else {
                view.isHidden = true
            }
        }
        return view
    }
    
    func tableView(_ tableView: UITableView, heightForHeaderInSection section: Int) -> CGFloat {
        if section == 0 {
            return 0.01
        } else if section == 1 {
            return model.videoRelatedPersonFrontDTO.count > 0 ? 50 : 0.01
        } else if section == 2 {
            return model.goodsSearchResponseDTO.count > 0 ? 50 : 0.01
        } else if section == 4 {
            return model.moreVideoBaseFrontDTOS.count > 0 ? 90 : 0.01
        } else if section == 5 {
            return model.moreArticleRecommends.count > 0 ? 50 : 0.01
        }
        return 50 // 评论
    }
    
    func tableView(_ tableView: UITableView, viewForFooterInSection section: Int) -> UIView? {
        if section == 5 {
            return tableViewFooterView
        } else if section == 4 {
            let view = UIView()
            view.backgroundColor = .white
            return view
        } else if section == 1 {
            let view = tableView.dequeueReusableHeaderFooterView(withClass: VideoDetailFooterView.self)
            view.sectionView.isHidden = true
            view.lineView.isHidden = false
            return view
        } else if section == 2 {
            let view = tableView.dequeueReusableHeaderFooterView(withClass: VideoDetailFooterView.self)
            view.sectionView.isHidden = false
            view.lineView.isHidden = true
            return view
        }
        return UIView()
    }
    
    func tableView(_ tableView: UITableView, heightForFooterInSection section: Int) -> CGFloat {
        if section == 1 {
            return model.videoRelatedPersonFrontDTO.count > 0 ? 20 : 0.01
        } else if section == 2 {
            return model.goodsSearchResponseDTO.count > 0 ? 20 : 0.01
        } else if section == 4 {
            return model.moreVideoBaseFrontDTOS.count > 0 ? 15 : 0.01
        } else if section == 5 {
            return self.kTableViewFooterH
        }
        return 8
    }
}

extension VideoDetailVC: BMPlayerDelegate {
    
    func bmPlayer(player: BMPlayer, playerOrientChanged isFullscreen: Bool) {
        self.isFullscreen = isFullscreen
        if isFullscreen {
            
            self.shareBtn.isHidden = true
            self.bottomView.isHidden = true
            self.tableView.isHidden = true
            
            backBtn.snp.remakeConstraints { make in
                make.left.equalToSuperview().offset(66)
                make.top.equalToSuperview().offset(30)
                make.width.height.equalTo(20)
            }
            videoView.snp.remakeConstraints { make in
                make.edges.equalToSuperview()
            }
        } else {
            self.shareBtn.isHidden = false
            self.bottomView.isHidden = false
            self.tableView.isHidden = false
            
            backBtn.snp.remakeConstraints { make in
                make.left.equalToSuperview().offset(16)
                make.top.equalToSuperview().offset(10 + QSafeHeightTop())
                make.width.height.equalTo(20)
            }
            videoView.snp.remakeConstraints { make in
                make.left.right.equalToSuperview()
                make.top.equalToSuperview().offset(QSafeHeightTop())
                make.height.equalTo(videoHeight)
            }
        }
    }
    
    // Call back when playing state changed, use to detect is playing or not
    func bmPlayer(player: BMPlayer, playerIsPlaying playing: Bool) {
        DebugLogTool.sprint("| BMPlayerDelegate | playerIsPlaying | playing - \(playing)")
    }
    
    // Call back when playing state changed, use to detect specefic state like buffering, bufferfinished
    func bmPlayer(player: BMPlayer, playerStateDidChange state: BMPlayerState) {
        DebugLogTool.sprint("| BMPlayerDelegate | playerStateDidChange | state - \(state)")
    }
    
    // Call back when play time change
    func bmPlayer(player: BMPlayer, playTimeDidChange currentTime: TimeInterval, totalTime: TimeInterval) {
        //        print("| BMPlayerDelegate | playTimeDidChange | \(currentTime) of \(totalTime)")
    }
    
    // Call back when the video loaded duration changed
    func bmPlayer(player: BMPlayer, loadedTimeDidChange loadedDuration: TimeInterval, totalDuration: TimeInterval) {
        //        print("| BMPlayerDelegate | loadedTimeDidChange | \(loadedDuration) of \(totalDuration)")
    }
    
}

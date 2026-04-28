//
//  AuthorDetailController.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/9/1.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import protocol SiSYPHEBase.BaseCellDelegate
import let SiSYPHEBase.QHeightStatus
import class SiSYPHEBase.BaseViewModel
import var SiSYPHEBase.NavBarHeight
import class SiSYPHEBase.BaseCell
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QNotification
import UIKit
import SiSYPHEUIKit

class AuthorDetailController: SBaseViewController {
    private var canScroll: Bool = true
    private var complete: Bool = false
    private var extensionCell = AuthorExtensionCell()
    private var introductionCell = AuthorIntroductionCell()
    private var maxIntroductionHeight: CGFloat = 607 - 44 + QHeightStatus
    private var minIntroductionHeight: CGFloat = 454 - 44 + QHeightStatus
    private var completeScrollHeight: CGFloat = 0.0
    private let authorViewModel = AuthorViewModel()
    private var shareModel: ShareModel?
    var authorCode: String = ""
    var isFirstIn = true
    
    override func viewWillAppear(_ animated: Bool) {
        super.viewWillAppear(animated)
        if let authorModel = self.authorViewModel.authorModel, authorModel.authorStatus == 0 , self.isFirstIn == false {
            self.authorViewModel.fetchAuthorCommentNumber(authorCode: authorModel.authorCode, refresh: true) {
                guard 0 < self.tableView.numberOfRows(inSection: 0) else { return }
                self.tableView.reloadRows(at: [IndexPath.init(row: 0, section: 0)], with: .none)
            }
        }else{
            self.isFirstIn = false
        }
    }
    
    override func viewDidLoad() {
        super.viewDidLoad()
        self.viewLayout()
        self.bind()
        self.pageViewName = "作者详情页"
    }
    
    override var preferredStatusBarStyle: UIStatusBarStyle {
        if self.authorViewModel.fetchAuthorInfoFailure ||
            self.authorViewModel.authorModel == nil ||
            self.authorViewModel.authorModel?.authorStatus == 1 {
            return .default
        }
        return .lightContent
    }
    
    override func leftAction() {
        super.leftAction()
        if let authorModel = self.authorViewModel.authorModel {
            let params = ["authorCode": authorModel.authorCode, "authorName": authorModel.authorName]
            Tracker.track(event: SysAnalyticsCulturalActivitiesEventName.xxwriter_detail_back.rawValue, properties: params)
        }
    }
    
    override func rightAction() {
        if let shareModel = self.authorViewModel.shareModel {
            ImageShareActionView.initWithStyle(viewStyle: .authorLinkShareChannel, show: true, actionEventBlock: nil, shareModel: shareModel, shareSuccessBlock: { [weak self] (eventType, _, flag) in
                if flag && eventType != .savePhotos {
                    SIToast.makeToast("分享成功")
                }
            })
            
            if let authorModel = self.authorViewModel.authorModel {
                let params = ["authorCode": authorModel.authorCode, "authorName": authorModel.authorName]
                Tracker.track(event: SysAnalyticsCulturalActivitiesEventName.xxwriter_detail_share.rawValue, properties: params)
            }
        } else {
            SIToast.makeToast("获取作者信息失败", .failure)
        }
    }
    
    func viewLayout() {
        self.view.backgroundColor = .white
        self.customNavBarView.addSubview(self.authorNameView)
        self.customNavBarView.rightIcon = EFIconFontSisypheTool.imageShareWhiteIcon()
        self.customNavBarView.tintColor = .white
        self.customNavBarView.backgroundColor = .clear
        self.authorNameView.snp.makeConstraints { maker in
            maker.left.equalTo(50)
            maker.right.equalTo(-50)
            maker.top.equalTo(QHeightStatus)
            maker.height.equalTo(44)
        }
        self.view.insertSubview(self.tableView, belowSubview: self.customNavBarView)
        self.tableView.snp.makeConstraints { (maker) in
            maker.edges.equalToSuperview()
        }
        self.view.addSubview(self.coverView)
        self.coverView.snp.makeConstraints { maker in
            maker.top.equalTo(NavBarHeight)
            maker.left.right.bottom.equalToSuperview()
        }
        self.coverView.emptyTapBlock = {[weak self] () in
            guard let self = self else { return }
            self.loadData()
        }
    }
    
    // MARK: - Private Methods
    private func bind() {
        QNotification.addObserver(self,
                                  selector: #selector(authorExtensionCellscrollLeveTopAction),
                                  name: NSNotification.Name(rawValue: AuthorExtensionCell.authorScrollNoticeName),
                                  object: nil)
        self.loadData()
    }
    
    private func loadData() {
        self.authorViewModel.loadAuthorInfo(authorCode: self.authorCode) { [weak self] in
            guard let self = self else { return }
            if let authorModel = self.authorViewModel.authorModel, authorModel.authorStatus == 0 {
                self.authorNameView.authorNameLabel.text = self.authorViewModel.authorModel?.authorName
                self.coverView.isHidden = true
                self.customNavBarView.tintColor = .white
                
                let introductionViewModel = BaseViewModel()
                introductionViewModel.cellIdentifier = String(describing: AuthorIntroductionCell.self)
                self.dataSource.append(introductionViewModel)
                
                let extensionViewModel = BaseViewModel()
                extensionViewModel.cellIdentifier = String(describing: AuthorExtensionCell.self)
                self.dataSource.append(extensionViewModel)
                self.tableView.reloadData()
                Tracker.track(event: SysAnalyticsExposureName.xxwriter_detail_explod_writer.rawValue, properties: ["authorCode": authorModel.authorCode])
            } else {
                self.customNavBarView.tintColor = .black
                self.coverView.isHidden = false
                self.coverView.emptyTitle = self.authorViewModel.fetchAuthorInfoFailure ? nil : "暂无此作者信息"
                self.coverView.emptyState = self.authorViewModel.fetchAuthorInfoFailure ? .faild : .empty
            }
            self.setNeedsStatusBarAppearanceUpdate()
        }
    }
    
    @objc private func authorExtensionCellscrollLeveTopAction() {
        self.canScroll = true
        self.extensionCell.cellCanScroll = false
    }
    
    // MARK: Properties
    lazy var coverView = UIScrollView().then { (scrollView) in
        scrollView.backgroundColor = .white
        scrollView.accessibilityValue = kContentListValue
        //        scrollView.emptyMessage = "暂无此作者信息"
        scrollView.addEmptyDataSet(scrollView)
    }
    lazy var tableView: AuthorDetailBaseTablView = {
        let tableView = AuthorDetailBaseTablView(frame: CGRect.zero, style: .plain)
        tableView.register(cellWithClass: AuthorIntroductionCell.self)
        tableView.register(cellWithClass: AuthorExtensionCell.self)
        tableView.si.addDelegate(self)
        tableView.separatorStyle = .none
        tableView.showsVerticalScrollIndicator = false
        tableView.showsHorizontalScrollIndicator = false
        tableView.bounces = false
        tableView.backgroundColor = .white
        if #available(iOS 11.0, *) {
            tableView.contentInsetAdjustmentBehavior = .never
        }
        return tableView
    }()
    
    lazy var authorNameView: AuthorNameView = AuthorNameView().then { view in
        view.alpha = 0
    }
    
    lazy var dataSource: [BaseViewModel] = {
        var  dataSource = [BaseViewModel]()
        return dataSource
    }()
    
    deinit {
        QNotification.removeObserver(self)
    }
}

extension AuthorDetailController: UITableViewDelegate, UITableViewDataSource {
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return self.dataSource.count
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let viewModel = self.dataSource[indexPath.row]
        let cell = tableView.dequeueReusableCell(withIdentifier: viewModel.cellIdentifier, for: indexPath) as? BaseCell ?? BaseCell()
        cell.delegate = self
        cell.model = self.authorViewModel
        if viewModel.cellIdentifier == String(describing: AuthorExtensionCell.self) {
            self.extensionCell = cell as! AuthorExtensionCell
        } else if viewModel.cellIdentifier == String(describing: AuthorIntroductionCell.self){
            self.introductionCell = cell as! AuthorIntroductionCell
        }
        return cell
    }
    
    func tableView(_ tableView: UITableView, heightForRowAt indexPath: IndexPath) -> CGFloat {
        let viewModel = self.dataSource[indexPath.row]
        if viewModel.cellIdentifier == String(describing: AuthorIntroductionCell.self) {
            if self.complete {
                return max(self.maxIntroductionHeight - self.completeScrollHeight, self.minIntroductionHeight)
            } else {
                return self.minIntroductionHeight
            }
        } else {
            return UITableView.automaticDimension
        }
    }
    
    func scrollViewDidScroll(_ scrollView: UIScrollView) {
        let offsetY = scrollView.contentOffset.y
        if self.complete && offsetY > 0 {
            self.action()
            //            if self.maxIntroductionHeight - offsetY >  self.minIntroductionHeight {
            //                self.tableView.beginUpdates()
            //                self.completeScrollHeight = offsetY
            //                self.tableView.endUpdates()
            //            } else {
            //                self.action()
            //            }
        }
        let indexPath = IndexPath(row: 1, section: 0)
        let scrollHeight = self.tableView.rectForRow(at: indexPath).origin.y - NavBarHeight
        let authorNameViewAlpha = offsetY / (scrollHeight - QHeightStatus)
        if scrollView.contentOffset.y >= scrollHeight {
            self.introductionCell.customContentView.alpha = 0
            self.authorNameView.alpha = 1
            self.introductionCell.updateCompleteButtonStatus(isHidden: true)
            scrollView.contentOffset = CGPoint(x: 0, y: scrollHeight)
            if self.canScroll {
                self.canScroll = false
                self.extensionCell.cellCanScroll = true
            }
        } else {
            if !self.canScroll && self.extensionCell.tableView.contentSize.height > QHeightScreen - NavBarHeight {
                scrollView.contentOffset = CGPoint(x: 0, y: scrollHeight)
                self.authorNameView.alpha = 1
                self.introductionCell.updateCompleteButtonStatus(isHidden: true)
            } else {
                self.authorNameView.alpha =  authorNameViewAlpha < 0.7 ? 0 : authorNameViewAlpha
                if offsetY - scrollHeight + QHeightStatus >= 0 {
                    self.introductionCell.updateCompleteButtonStatus(isHidden: true)
                } else {
                    self.introductionCell.updateCompleteButtonStatus(isHidden: false)
                }
            }
        }
        self.introductionCell.customContentView.alpha = 1 - authorNameViewAlpha
    }
}

extension AuthorDetailController: BaseCellDelegate {
    func commentAction() {
        let commentVC = CommentListVC()
        commentVC.refTuple = (self.authorCode, CommentRefType.author.rawValue)
        QLink.link(commentVC)
    }
    
    func action(model: Any?) {
        if let authorModel = model as? AuthorModel {
            let goodsListVC = AuthorGoodsListController()
            goodsListVC.authorModel = authorModel
            self.navigationController?.pushViewController(goodsListVC)
            
            Tracker.track(event: SysAnalyticsCulturalActivitiesEventName.xxwriter_detail_all_goods.rawValue)
        } else if let goodsModel = model as? AuthorGoodsModel {
            if QLink.hasJumpLogin() {
                self.showSKUSelectionView(model: goodsModel)
            }
        }
    }
    
    func actionCell(cell: Any?, model: Any?) {
        if let goodsModel = model as? AuthorGoodsModel {
            
            
            let vcModel = GoodsLinkModel(spuType: goodsModel.spuType, spuCode: goodsModel.spuCode, sourcePage: "作者页")
            QLink.linkGoodsVC(from: vcModel)
            
        } else if let articleModel = model as? ArticleListModel {
            let articleDetailVC = ArticleDetailVC()
            articleDetailVC.OriginPage_Pvar = "作者页"
            articleDetailVC.model = articleModel
            self.navigationController?.pushViewController(articleDetailVC)
        }
    }
    
    func action() {
        let offsetY = self.tableView.contentOffset.y
        if offsetY > 0 && !self.complete {
            self.scrollExpand(true)
            
        } else {
            self.scrollExpand()
        }
    }
    
    func scrollExpand(_ resetOffset:Bool = false) {
        self.complete = !self.complete
        self.tableView.isScrollEnabled = !self.complete
        self.introductionCell.expand = self.complete
        self.introductionCell.tableView.isUserInteractionEnabled = self.complete
        if self.complete {
            self.completeScrollHeight = 0.0
        }
        if resetOffset  {
            self.tableView.setContentOffset(CGPoint.init(x: 0, y: 0), animated: false)
        }
        self.tableView.beginUpdates()
        self.tableView.endUpdates()
        self.scrollEffects()
    }
    
    func scrollEffects() {
        let offsetY = self.tableView.contentOffset.y
        if offsetY != 0 {
            let indexPath = IndexPath(row: 1, section: 0)
            let scrollHeight = self.tableView.rectForRow(at: indexPath).origin.y - NavBarHeight
            
            let authorNameViewAlpha = offsetY / (scrollHeight - 44)
            self.authorNameView.alpha = authorNameViewAlpha < 0.7 ? 0 : authorNameViewAlpha
            self.introductionCell.customContentView.alpha = 1 - authorNameViewAlpha
        } else {
            self.authorNameView.alpha = 0
            self.introductionCell.customContentView.alpha = 1
        }
        
        UIView.animate(withDuration: 0.3) {
            self.introductionCell.blackMaskView.backgroundColor = (self.complete ? .black.withAlphaComponent(0.75) : .black.withAlphaComponent(0.6))
            self.introductionCell.completeButton.transform =  self.complete ? CGAffineTransform.init(rotationAngle: CGFloat(Double.pi)) : .identity
        }
    }
    
    private func showSKUSelectionView(model: AuthorGoodsModel) {
        if model.spuStatus == 1 {
            QToast(message: "商品已下架")
            return
        }
        //        if let lifeModel = model.lifeModel {
        //            SKUComponent.show(from: nil, lifeModel: lifeModel, actionStyle: .cart)
        //        } else {
        //            SKUComponent.show(from: nil, spuCode: model.spuCode, actionStyle: .cart, lifeModelLoaded: { loadLifeModel in
        //                model.lifeModel = loadLifeModel
        //            })
        //        }
        let snapshotModel = SKUInfoModel()
        snapshotModel.spuName = model.spuName
        snapshotModel.imgUrl = model.appImgUrl ?? ""
        snapshotModel.salePrice = "\(model.price)"
        snapshotModel.authorName = model.authorName
        snapshotModel.pressName = model.pressName ?? ""
        snapshotModel.spuType = model.spuType
        SKUSheet.show(spuCode: model.spuCode,
                      usageChannel: .CART)
        let params = ["spuCode": model.spuCode]
        Tracker.track(event: SysAnalyticsCulturalActivitiesEventName.xxwriter_detail_cart.rawValue, properties: params)
    }
}


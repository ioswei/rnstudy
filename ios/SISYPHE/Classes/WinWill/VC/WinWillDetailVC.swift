//
//  WinWillDetailVC.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/5/21.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//


import class RxRelay.BehaviorRelay
import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QHeightNavigation
import let SiSYPHEBase.QHeightStatus
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QWidthScreen


import UIKit
import RxCocoa
import SnapKit
import SwifterSwift
import Then
// import GrowingAutoTrackKit

class WinWillDetailVC: SBaseViewController {
    
    /// 试一试的弹窗
    lazy var tipView = SSFindFookTipsView().then { view in
        view.frame = CGRect(x: 50, y: StoreItemCell.cellSize.height + WinWillHeaderView.frame.height - 8 , width: QWidthScreen-56, height: 46)
    }
    
    lazy var headerView = WinWillHeaderView(frame: WinWillHeaderView.frame)
    var toolBarStyle: StoreToolBarStyle = .conventional
    lazy var tableView = UITableView().then { tableView in
        tableView.tableHeaderView = self.headerView
        tableView.backgroundColor = .black
        tableView.separatorStyle = .none
        if #available(iOS 11.0, *) {
            tableView.contentInsetAdjustmentBehavior = .never
        }
        UIColor.getWinwillPatternImage("winwill-detail-background") { [weak tableView] color in
            tableView?.backgroundColor = color
        }
        tableView.showsVerticalScrollIndicator = false
        tableView.showsHorizontalScrollIndicator = false
        tableView.register(cellWithClass: WinWillTopCell.self)
        tableView.register(cellWithClass: WinWillBannerCell.self)
        tableView.register(cellWithClass: WinWillStoreActivityBannerCell.self)
        tableView.register(cellWithClass: WinWillThemeCell.self)
        tableView.register(cellWithClass: WinWillQuestionCell.self)
        tableView.register(cellWithClass: WinWillFeatureCell.self)
        tableView.register(cellWithClass: WinWillAboutCell.self)
    }
    
    let viewModel = WinWillDetailViewModel()
    
    lazy var translationAlpha = BehaviorRelay<CGFloat>(value: 0)
    
    var shareModel = ShareModel()
    private lazy var shareKit = ImageViewShareKit().then { kit in
        kit.shareViewStyle = .winwillCardShareChannel
    }
    
    var stationCode = "" {
        didSet {
            self.viewModel.stationCode = self.stationCode
        }
    }
    
    /// 打开VC的时候是否滚动到活动Banner
    var scrollerToActivityBanner = true
    
    deinit {
        self.tableView.removeObserver(self, forKeyPath: "contentOffset")
    }
    
    override func viewDidLoad() {
        super.viewDidLoad()
        self.isHiddenCustomNavBarView = true
        self.view.backgroundColor = .black
        self.view.addSubview(self.tableView)
        self.tableView.snp.makeConstraints { maker in
            maker.edges.equalToSuperview()
        }
        self.tableView.dataSource = self
        self.tableView.delegate = self
        self.bind()
        self.tableView.addObserver(self, forKeyPath: "contentOffset", options: [.new], context: nil)
        if let parent = self.parent as? VSStoreVC {
            parent.navBarView.backgroundColor = .clear
        }
        
        //TODO: 测试-第一次门店找书引导弹窗
        let indexNumber = QData.cache.string(forKey: QKeys.willFindAlertValue.rawValue).int ?? 0
        if indexNumber != 1 {
            showTips()
        }
        
    }
    
    var isburied = false
    
    override func viewDidAppear(_ animated: Bool) {
        super.viewDidAppear(animated)
        
        if isburied == false {
            isburied = true
        }
    }
    
    override func viewWillAppear(_ animated: Bool) {
        super.viewWillAppear(animated)
        let questionCode = self.viewModel.questionCode
        self.viewModel.questionCode = ""
        if !questionCode.isEmpty {
            WinWillQuestionViewModel.instance.fetchCurrentQuestion(code: questionCode)
        } else {
            let question = WinWillQuestionViewModel.instance
                .currentQuestionRelay.value
            if question.id.isEmpty {
                WinWillQuestionViewModel.instance.fetchCurrentQuestion(
                    code: WinWillQuestionViewModel.instance.questionListRelay.value.first?.code ?? "0")
            } else {
                WinWillQuestionViewModel.instance.fetchQuestionCommentTotalCount(questionId: question.id)
                self.tableView.reloadData()
            }
        }
    }
    
    func bind() {
        self.viewModel.storeInfo.skip(1).subscribe(onNext: { [weak self] info in
            self?.shareModel = info.getShareModel()
            self?.headerView.storeInfo = info
            self?.tableView.reloadData()
            self?.tipView.storeInfo = info
        }).disposed(by: self.rx.disposeBag)
        
        self.viewModel.layout.skip(1).subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            self.tableView.reloadData()
        }).disposed(by: self.rx.disposeBag)
        
        self.viewModel.banners.skip(1).subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            self.tableView.reloadData()
        }).disposed(by: self.rx.disposeBag)
        
        self.viewModel.storeActivityBanners.skip(1).subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            self.tableView.reloadData()
            
            if self.scrollerToActivityBanner && self.viewModel.storeActivityBanners.value.count > 0 {
                DispatchQueue.main.asyncAfter(deadline: .now() + 0.5) {
                    let indexPath = IndexPath(row: 2, section: 0)
                    if self.tableView.isValidIndexPath(indexPath) {
                        self.tableView.scrollToRow(at: indexPath, at: .middle, animated: true)
                    }
                }
            }
            
        }).disposed(by: self.rx.disposeBag)
        
        self.viewModel.resultObject.subscribe(onNext: { [weak self] action in
            guard let self = self else { return }
            switch action {
            case .refresh:
                let indexPath = IndexPath(row: 4, section: 0)
                self.tableView.reloadRows(at: [indexPath], with: .none)
            default:
                break
            }
        }).disposed(by: self.rx.disposeBag)
        
        WinWillQuestionViewModel.instance
            .currentQuestionRelay.skip(1)
            .subscribe(onNext: { [weak self] question in
                guard let self = self else { return }
                let questionCode = self.viewModel.questionCode
                self.viewModel.questionCode = ""
                if !questionCode.isEmpty {
                    WinWillQuestionViewModel.instance.fetchCurrentQuestion(code: questionCode)
                } else {
                    if question.id.isEmpty {
                        WinWillQuestionViewModel.instance.fetchCurrentQuestion(
                            code: WinWillQuestionViewModel.instance.questionListRelay.value.first?.code ?? "0")
                    } else {
                        WinWillQuestionViewModel.instance.fetchQuestionCommentTotalCount(
                            questionId: question.id)
                        self.tableView.reloadData()
                    }
                }
            }).disposed(by: self.rx.disposeBag)
        
        WinWillQuestionViewModel.instance
            .currentCommentCount.skip(1)
            .subscribe(onNext: { [weak self] count in
                guard let self = self else { return }
                self.tableView.reloadData()
            }).disposed(by: self.rx.disposeBag)
        
        self.viewModel.loadWinWillInfo()
        self.viewModel.loadLyout()
        self.viewModel.loadBannerList()
        self.viewModel.loadStoreActivityBannerList()
        self.viewModel.loadCategories()
        self.viewModel.loadFeatureInfo()
    }
    
    func shareAction() {
        let shareURLString = self.viewModel.storeInfo.value.shareUrl
        let questionCode = WinWillQuestionViewModel.instance.currentQuestionRelay.value.code
        self.shareModel.questionCode = questionCode
        self.shareModel.shareUrl = shareURLString + "&questionCode=\(questionCode)"
        self.shareModel.thumbImage = R.image.winwillShareIm()
        ImageShareActionView.initWithStyle(
            viewStyle: .winwillLinkShareChannel,
            show: true,
            actionEventBlock: { [weak self] (eventType, _) in
                if eventType != .makerPosterType { return }
                self?.shareKit.shareModel = self?.shareModel
                self?.shareKit.showCardType(cardType: .winwill)
            }, shareModel: self.shareModel,
            shareSuccessBlock: { [weak self] (eventType, _, flag) in
                if flag && eventType != .savePhotos {
                    self?.view.makeToast("分享成功")
                }
            })
    }
    
    override func observeValue(
        forKeyPath keyPath: String?, of object: Any?,
        change: [NSKeyValueChangeKey : Any]?, context: UnsafeMutableRawPointer?) {
            if (object as? UITableView) == self.tableView && keyPath == "contentOffset" {
                guard let offset = (change?[.newKey] as? CGPoint) else { return }
                self.headerView.updateOffset(offset)
                let threshold = WinWillHeaderView.height - QHeightStatus - QHeightNavigation
                let translate = min(threshold, max(0, offset.y))
                let percent = translate / threshold / 0.618
                self.translationAlpha.accept(percent)
            }
        }
    
    func storeNavigationBar() {
        self.translationAlpha.accept(self.translationAlpha.value)
    }
    
    //展示提示(第一次门店找书)
    func showTips() {
        self.tableView.addSubview(tipView)
        tipView.show()
    }
}

extension WinWillDetailVC: UITableViewDataSource, UITableViewDelegate {
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return 7
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        switch indexPath.row {
        case 0:
            let cell = tableView.dequeueReusableCell(withClass: WinWillTopCell.self)
            cell.model = self.viewModel.layout.value
            cell.jumpClosure = { [weak self] item in
                guard let self = self else { return }
                
                let model = KingKongLinkModel()
                model.itemModel = item
                model.shopModel = self.viewModel.storeInfo.value
                model.storeStyle = .concept
                QLink.linkStoreKingKong(from: model)
                
            }
            return cell
        case 1:
            let cell = tableView.dequeueReusableCell(withClass: WinWillBannerCell.self)
            cell.config(self.viewModel.banners.value)
            cell.jumpClosure = { [weak self] index in
                guard let self = self else { return }
                let banner = self.viewModel.banners.value[index]
                self.skipBanner(banner: banner, pageName: "镜像店概念店店铺页")
                let clickParams = ["index": index] as [String: Any]
                Tracker.track(event: SysAnalyticsWinWillEventName.xxfmirrorstore_details_banner.rawValue, properties: clickParams)
            }
            return cell
        case 2:
            let cell = tableView.dequeueReusableCell(withClass: WinWillStoreActivityBannerCell.self)
            cell.config(self.viewModel.storeActivityBanners.value)
            cell.jumpClosure = { [weak self] index in
                guard let self = self else { return }
                let banner = self.viewModel.storeActivityBanners.value[index]
                self.skipBanner(banner: banner, pageName: "镜像店概念店店铺页")
                let clickParams = ["index": index] as [String: Any]
                Tracker.track(event: SysAnalyticsWinWillEventName.xxfmirrorstore_details_banner.rawValue, properties: clickParams)
            }
            return cell
        case 3:
            let cell = tableView.dequeueReusableCell(withClass: WinWillThemeCell.self)
            cell.config(self.viewModel.layout.value.categoryItems)
            cell.themeClosure = { [weak self] index in
                guard let self = self, self.viewModel.layout.value.categoryItems.count > index else {
                    return
                }
                let layout = self.viewModel.layout.value.categoryItems[index]
                let category = self.viewModel.categoryList.first(where: {
                    $0.categoryCode == layout.refCode
                })
                let themeVC = WinWillThemeVC()
                themeVC.viewModel.category = category
                themeVC.viewModel.stationCode = self.viewModel.stationCode
                themeVC.pageTitle = layout.title
                themeVC.index = index
                self.navigationController?.pushViewController(themeVC, animated: true)
                
                let clickParams = ["index": index] as [String: Any]
                Tracker.track(event: SysAnalyticsWinWillEventName.xxfmirrorstore_details_theme.rawValue, properties: clickParams)
            }
            return cell
        case 4:
            let cell = tableView.dequeueReusableCell(withClass: WinWillQuestionCell.self)
            cell.config(WinWillQuestionViewModel.instance.currentQuestionRelay.value)
            cell.setCommentCount(WinWillQuestionViewModel.instance.currentCommentCount.value)
            return cell
            
        case 5:
            let cell = tableView.dequeueReusableCell(withClass: WinWillFeatureCell.self)
            cell.saleList = self.viewModel.saleList
            cell.singleList = self.viewModel.singleList
            cell.recommendList = self.viewModel.recommendList
            cell.reloadData()
            cell.groupSelectClosure = { [weak self] type, groupRow in
                guard let self = self else { return }
                let featureVC = WinWillFeatureVC()
                featureVC.viewModel.stationCode = self.viewModel.stationCode
                featureVC.viewModel.type = type
                self.navigationController?.pushViewController(featureVC, animated: true)
                
                let params = ["cardIndex": "\(groupRow)",
                              "areaCode": "\(type.rawValue)"]
                Tracker.track(event: SysAnalyticsVirtualStoreDetailsEventName.xxfmirrorstore_details_prefecture_card.rawValue, properties: params)
                Tracker.track(event: SysAnalyticsVirtualStoreDetailsEventName.xxfmirrorstore_details_prefecture_card_more.rawValue, properties: params)
            }
            cell.itemSelectClosure = { [weak self] type, row, groupRow in
                guard let self = self else { return }
                var goods: GoodsResultModel?
                switch type {
                case .sale:
                    goods = self.viewModel.saleList[row]
                case .single:
                    goods = self.viewModel.singleList[row]
                case .recommend:
                    goods = self.viewModel.recommendList[row]
                }
                guard let model = goods else { return }
                
                
                let vcModel = GoodsLinkModel(spuType: model.spuType, spuCode: model.spuCode, sourcePage: "镜像店概念店店铺页",stationCode: ShareData.instance.stationCode)
                QLink.linkGoodsVC(from: vcModel)
                
            }
            return cell
        default:
            let cell = tableView.dequeueReusableCell(withClass: WinWillAboutCell.self)
            cell.anchorClosure = { [weak self] anchor in
                guard let self = self else { return }
                let introduceVC = WinWillIntroduceVC()
                introduceVC.shareModel = self.shareModel
                introduceVC.storeInfo = self.viewModel.storeInfo.value
                introduceVC.anchorPoint = anchor
                self.navigationController?.pushViewController(introduceVC, animated: true)
            }
            return cell
        }
    }
    
    func tableView(_ tableView: UITableView, heightForRowAt indexPath: IndexPath) -> CGFloat {
        switch indexPath.row {
        case 0:
            return WinWillTopCell.height
        case 1:
            return self.viewModel.banners.value.count > 0 ? WinWillBannerCell.height : 0
        case 2:
            return self.viewModel.storeActivityBanners.value.count > 0 ? WinWillStoreActivityBannerCell.ActivityBannerHeight : 0
        case 3:
            return WinWillThemeCell.height
        case 4:
            return WinWillQuestionCell.height
        case 5:
            return WinWillFeatureCell.cellHeight(isEmpty: self.viewModel.featureIsEmpty)
        default:
            return WinWillAboutCell.height
        }
    }
    
    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        switch indexPath.row {
        case 4:
            let detailVC = WinWillQuestionDetailVC()
            self.navigationController?.pushViewController(detailVC, animated: true)
            Tracker.track(event: SysAnalyticsWinWillEventName.xxfmirrorstore_details_question.rawValue)
        case 6:
            let introduceVC = WinWillIntroduceVC()
            introduceVC.shareModel = self.shareModel
            introduceVC.storeInfo = self.viewModel.storeInfo.value
            self.navigationController?.pushViewController(introduceVC, animated: true)
        default:
            break
        }
    }
    
    func scrollViewDidEndDragging(_ scrollView: UIScrollView, willDecelerate decelerate: Bool) {
        if decelerate == false {
            self.scrollViewDidEndDecelerating(scrollView)
        }
    }
    
    func scrollViewDidEndDecelerating(_ scrollView: UIScrollView) {
        let visibleCells = self.tableView.visibleCells
        if visibleCells.contains(where: { $0.isKind(of: WinWillQuestionCell.self) }) {
            let clickParams = ["questionId": WinWillQuestionViewModel.instance.currentQuestionRelay.value.id]
            Tracker.track(event: SysAnalyticsWinWillEventName.xxfwwmirrorstore_details_explod_question.rawValue, properties: clickParams)
        }
    }
}

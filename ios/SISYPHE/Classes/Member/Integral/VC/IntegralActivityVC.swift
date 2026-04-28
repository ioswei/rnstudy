//
//  IntegralActivityVC.swift
//  SISYPHE
//
//  Created by 张晨曦 on 2022/7/15.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//  积分抽奖活动主页

import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QiPhoneX
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QNotification
import let SiSYPHEBase.QWidthScreen
import UIKit
import Kingfisher
import SiSYPHEUIKit

class IntegralActivityVC: SBaseViewController {
    // 入参
    var activityId: String = ""
    // 纵向轮播图数量
    var recordVerticalListCount = 0
    // VM
    let viewModel = IntegralActivityViewModel()
        
    lazy var tableView = UITableView().then { tableView in
        tableView.si.tableViewDefault()
        tableView.separatorStyle = .none
        tableView.backgroundColor = .clear
        tableView.contentInset = UIEdgeInsets(top: 0, left: 0,
                                              bottom: QHeightBottom, right: 0)
        tableView.accessibilityValue = kIntegralValue
        tableView.register(cellWithClass: IntegralActivityTopTimeCell.self)
        tableView.register(cellWithClass: IntegralActivityLotteryDrawCell.self)
        tableView.register(cellWithClass: IntegralActivityRecommendForYouCell.self)
        tableView.dataSource = self
        tableView.delegate = self
    }
    
    private let bottomView: IntegralActivityBottomView = {
        let view = IntegralActivityBottomView()
        // 加个分享链接
//        view.shareBlock = { [weak self] in
//            self?.share(shareUrl: nil)
//        }
        return view
    }()
    
    override func viewDidLoad() {
        super.viewDidLoad()
        self.title = "积分抽奖活动"
        self.customRightTitle = "中奖记录"
        self.customNavBarView.backgroundColor = .clear
        // 设置背景图片
        
        UIColor.getOSSPatternImage("integralActivityBigBg") { [weak self] color in
            guard let `self` = self else { return }
            self.view.backgroundColor = color
        }
        
        view.addSubview(tableView)
        tableView.snp.makeConstraints { make in
            make.left.right.bottom.equalToSuperview()
            make.top.equalToSuperview().offset((QiPhoneX ? 88.fit : 64.fit))
        }
        view.addSubview(bottomView)
        bottomView.snp.makeConstraints { make in
            make.left.right.bottom.equalToSuperview()
            make.height.equalTo((QiPhoneX ? 101.fit : 87.fit))
        }
        // 数据绑定
        self.bind()
        
        //中奖书签点击去查看按钮
        QNotification.addObserver(self, selector: #selector(allResultListV), name: QNotificationKey.IntegralActivityMoreLucky.name, object: nil)
        
    }
    
    @objc func allResultListV() {
        self.rightAction()
    }
    
    override func rightAction() { // 查询 我的中奖记录
        // 活动状态传值

        let recordVC = IntegralRecordListVC()
        QLink.link(recordVC)
//        if let value = model.base?.activityStatus["value"] as? String , let activityId = model.base?.activityId {
//
//        }
    }
    
    private func bind() {
        self.bottomView.shareBlock = { [weak self] in
            self?.share()
        }

        self.viewModel.integralActivityMainRelay.subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            
            if let sharePicturesUrl = self.viewModel.integralActivityMainRelay.value.base?.sharePicturesUrl,
               !sharePicturesUrl.isEmpty,
               let url = URL(string: sharePicturesUrl) {
                // 下载分享图
                KingfisherManager.shared.retrieveImage(with: url, completionHandler: nil)
            }
            
            
            UIView.performWithoutAnimation {
                let model = self.viewModel.integralActivityMainRelay.value
                self.title = model.base?.name
                self.tableView.si.reloadDataWithStyle()
            }
        }).disposed(by: self.rx.disposeBag)
        // 已上架的积分抽奖活动列表--- 这个接口要先调，才能调后面接口
        self.viewModel.queryPublishedIntegralActivityList()
        // 积分抽奖活动详细信息
        self.viewModel.queryIntegralActivityDetailInfo(activityId: activityId)
        
        self.viewModel.queryWinRecordCarouselRelay.subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            self.recordVerticalListCount = self.viewModel.queryWinRecordCarouselRelay.value.count
            UIView.performWithoutAnimation {
                self.tableView.si.reloadDataWithStyle()
            }
        }).disposed(by: self.rx.disposeBag)
        // 当前积分抽奖活动的中奖记录轮播列表
        self.viewModel.queryWinRecordCarouselList(activityId: activityId)
        
    }
    
    private func share() {
        let shareModel = ShareModel()
        var title = ""
        var desc = ""
       
        var sharePicturesUrl = ""
        if let baseModel = self.viewModel.integralActivityMainRelay.value.base {
            title = baseModel.shareMainTitle
            desc = baseModel.shareSubtitles
            sharePicturesUrl = baseModel.sharePicturesUrl
        }
        
        shareModel.title =  !title.isEmpty ? title : "积分抽奖活动上线！奖品丰厚，快来看看你的运气吧！"
        shareModel.urlTitle = !title.isEmpty ? title : "积分抽奖活动上线！奖品丰厚，快来看看你的运气吧！"
        shareModel.desc = !desc.isEmpty ? desc : "西西弗APP专属，点击立即参与活动"
        shareModel.inAppTitle = !title.isEmpty ? title : "积分抽奖活动上线！奖品丰厚！"
        shareModel.inAppDes = !desc.isEmpty ? desc : "点击立即参与活动"
        shareModel.activityId = self.activityId
        shareModel.shareUrl = QWebUrl.integralActivityUrl + "?activityId=\(shareModel.activityId)"
        
        if !sharePicturesUrl.isEmpty, let url = URL(string: sharePicturesUrl) {
            shareModel.integralImgUrl = sharePicturesUrl
            KingfisherManager.shared.retrieveImage(with: url) { [weak self] result in
                                switch result {
                                case .success(let imageResult):
                                    self?.shareWithImage(shareModel: shareModel, image: imageResult.image)
                                default:
                                    self?.shareWithImage(shareModel: shareModel, image: R.image.simAlertIntegral())
                                    break
                                }
                            }
        } else {
            self.shareWithImage(shareModel: shareModel, image: R.image.simAlertIntegral())
        }
    }
    
    func shareWithImage(shareModel: ShareModel, image: UIImage?) {
        shareModel.thumbImage = image
        ImageShareActionView.initWithStyle(viewStyle: .integralActivityLinkShareChannel,
                                           show: true,
                                           actionEventBlock: nil,
                                           shareModel: shareModel,
                                           shareSuccessBlock: { (eventType, _, flag) in
            if flag && eventType != .savePhotos {
                SIToast.makeToast("分享成功")
            }
        })
    }
    
    deinit {
        QNotification.removeObserver(self)
    }
}

extension IntegralActivityVC: UITableViewDelegate, UITableViewDataSource {
    
    func numberOfSections(in tableView: UITableView) -> Int {
        return viewModel.bannerListCount > 0 ? 3 : 2
    }
    
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return 1
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        if indexPath.section == 0 {
            let cell = tableView.dequeueReusableCell(withClass: IntegralActivityTopTimeCell.self)
            cell.config(self.viewModel.integralActivityMainRelay.value)
            return cell
        } else if indexPath.section == 1 {
            let cell = tableView.dequeueReusableCell(withClass: IntegralActivityLotteryDrawCell.self)
            cell.activityId = self.activityId
            cell.configMain(self.viewModel.integralActivityMainRelay.value)
            cell.configRecordList(self.viewModel.queryWinRecordCarouselRelay.value)
            return cell
        } else {
            let cell = tableView.dequeueReusableCell(withClass: IntegralActivityRecommendForYouCell.self)
            cell.config(self.viewModel.integralActivityMainRelay.value)
            return cell
        }
    }
    
    func tableView(_ tableView: UITableView, heightForRowAt indexPath: IndexPath) -> CGFloat {
        if indexPath.section == 0 {
            return 60
        } else if indexPath.section == 1 {
            if viewModel.prizeListCount <= 3  {
                return recordVerticalListCount > 0 ? IntegralActivityLotteryDrawCell.prizeCollectionViewHeight3 + 390.fit : IntegralActivityLotteryDrawCell.prizeCollectionViewHeight3 + 325.fit
            } else if viewModel.prizeListCount > 3 && viewModel.prizeListCount <= 6 {
                return recordVerticalListCount > 0 ? IntegralActivityLotteryDrawCell.prizeCollectionViewHeight6 + 390.fit :
                    IntegralActivityLotteryDrawCell.prizeCollectionViewHeight6 + 335.fit
            } else {
                return recordVerticalListCount > 0 ? IntegralActivityLotteryDrawCell.prizeCollectionViewHeight7 + 405.fit :
                    IntegralActivityLotteryDrawCell.prizeCollectionViewHeight7 + 335.fit
            }
        } else {
            if viewModel.bannerListCount == 1 {
                return 174
            } else if viewModel.bannerListCount == 2 {
                if QWidthScreen == 390 {  // 13/13pro
                    return 260
                } else if QWidthScreen == 375 { // 13mini/8
                    return 250
                } else if QWidthScreen == 414 { // 11proMax / 8p
                    return 280
                } else if QWidthScreen == 320 { // se
                    return 230
                }
                return 290  // 428 - 13proMax
            } else {
                return 0.01
            }
        }
    }
    
    func tableView(_ tableView: UITableView, heightForFooterInSection section: Int) -> CGFloat {
        if section == 1 {
            if viewModel.bannerListCount > 0 {
                return 20
            }
            return 100
        } else if section == 2 {
            return 100
        }
        return 0.01
    }
    
    func tableView(_ tableView: UITableView, viewForFooterInSection section: Int) -> UIView? {
        return UIView()
    }
}

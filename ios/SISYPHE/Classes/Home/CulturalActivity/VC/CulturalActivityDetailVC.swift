//
//  CulturalActivityDetailVC.swift
//  SISYPHE
//
//  Created by Link on 2021/8/31.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import SiSYPHEUrlRoutes
import UIKit

import protocol RxSwift.Disposable
import protocol RxSwift.ReactiveCompatible
import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QNotification
import let SiSYPHEBase.QWidthScreen
import let SiSYPHEBase.QiPhoneX
import struct SiSYPHEUIKit.SpacingMacro
import class SiSYPHEUIKit.SIDialog
import class SiSYPHEUIKit.SiDialogAction
import Combine

class CulturalActivityDetailVC: SBaseViewController {
    
    private lazy var shareKit = ImageViewShareKit().then { kit in
        kit.shareViewStyle = .activityCardShareChannel
    }
    
    private var culturalDetailSkeleton = CulturalDetailSkeletonCell.init(
        style: UITableViewCell.CellStyle.default, reuseIdentifier: "CulturalDetailSkeletonCell")
    
    private lazy var fakeNavView = CulturalActivityNavView(
        frame: CGRect(x: 0, y: 0, width: QWidthScreen, height: CulturalActivityNavView.height)
    ).then { view in
        view.backBlock = { [weak self] in
            guard let self = self else { return }
            self.navigationController?.popViewController(animated: true)
        }
        
        view.rightActionBlock = { [weak self] in
            guard let self = self else { return }
            //分享
            self.clickShare()
        }
        
    }
    
    private let kHeaderImageH: CGFloat = 9 * QWidthScreen / 16
    /// 头部图片
    private lazy var headerImageView: UIImageView = {
        let headerIMG = UIImageView()
        headerIMG.frame = CGRect(x: 0, y: 0, width: QWidthScreen, height: self.kHeaderImageH)
        headerIMG.backgroundColor = .adapterColor("#D0D0D0")
        let coverImage = UIImageView(image: R.image.cultural_top_cover())
        headerIMG.addSubview(coverImage)
        coverImage.snp.makeConstraints { make in
            make.top.left.right.equalToSuperview()
            make.height.equalTo(44)
        }
        
        return headerIMG
        
    }()
    
    private lazy var tableView: UITableView = {
        let tableView = UITableView(
            frame: CGRect(
                x: 0.0, y: 0, width: QWidthScreen,
                height: QHeightScreen - footerView.dispayHeight), style: .plain)
        tableView.delegate = self
        tableView.dataSource = self
        tableView.separatorStyle = .none
        tableView.showsVerticalScrollIndicator = false
        tableView.register(cellWithClass: CulturalDetailInfoCell.self)
        tableView.register(cellWithClass: CulturalDetailSessionCell.self)
        tableView.register(cellWithClass: CulturalDetailAuthorCell.self)
        tableView.register(cellWithClass: CulturalDetailProductCell.self)
        tableView.register(cellWithClass: CulturaDetailWebCell.self)
        tableView.register(cellWithClass: CulturalDetailNoticeCell.self)
        tableView.register(cellWithClass: CulturalDetailTitleCell.self)
        tableView.register(cellWithClass: CulturalDetailCommentCell.self)
        tableView.register(cellWithClass: CulturalDetailAdvertiseCell.self)
        tableView.register(cellWithClass: CulActivityReviewPicsCell.self)
        tableView.si.tableViewDefault(false)
        tableView.accessibilityValue = kContentListValue
        //        tableView.estimatedRowHeight = 480
        tableView.backgroundColor = .xFAFAFA
        tableView.contentInset = UIEdgeInsets(top: 0, left: 0, bottom: .spacing_s, right: 0)
        return tableView
    }()
    
    private lazy var footerView = CulturalDetailFooterView().then { footerView in
        var footerHeight: CGFloat = 104
        if QiPhoneX {
            footerHeight = 125
        }
        
        footerView.frame = CGRect(
            x: 0, y: view.height - footerHeight, width: QWidthScreen, height: footerHeight)
    }
    
    private lazy var activityDeleteFootView = UIView().then { footView in
        var footerHeight: CGFloat = 40
        if QiPhoneX {
            footerHeight = 55
        }
        footView.frame = CGRect(
            x: 0, y: view.height - footerHeight, width: QWidthScreen, height: footerHeight)
        footView.backgroundColor = .adapterColor("#FCF4F4")
        let deleteLabel = UILabel(frame: CGRect(x: 0, y: 0, width: QWidthScreen, height: 40))
        deleteLabel.qk.setProperty(
            font: .xRegular(12), title: "该活动已下架", fontColor: .adapterColor("#E91331"))
        deleteLabel.textAlignment = .center
        footView.addSubview(deleteLabel)
    }
    
    private lazy var deleteActivityView = UIView().then { view in
        view.frame = CGRect(
            x: 0.0, y: NavBarHeight, width: QWidthScreen, height: QHeightScreen - NavBarHeight)
        view.backgroundColor = .xFAFAFA
        self.view.addSubview(view)
        
        let imageView = UIImageView()
        imageView.image = R.image.cultural_activity_delete()
        view.addSubview(imageView)
        imageView.snp.makeConstraints { make in
            make.centerX.equalTo(view)
            make.width.height.equalTo(130)
            make.centerY.equalTo(view).offset(-85)
        }
        
        let titleLabel = UILabel()
        titleLabel.qk.setProperty(font: .xLight(14), title: "该活动已被删除，先看看别的吧", fontColor: .xBlack(0.25))
        view.addSubview(titleLabel)
        titleLabel.snp.makeConstraints { make in
            make.centerX.equalTo(view)
            make.top.equalTo(imageView.snp.bottom).offset(18)
        }
    }
    
    /// 地址,距离cell
    private var adressInfoCell: CulturalDetailInfoCell?
    
    private var h5WebCell: CulturaDetailWebCell?
    
    private var timerDisposable: Disposable?
    
    /// 是否扫码跳转
    public var isTakeSweep = false
    
    private var locationSub: Cancellable?
    
    /// 是否请求定位接口标识
    private var isGetDistanceFlag = true
    
    /// 距离
    private var distance: String?
    
    /// 当场活动id
    var activityId: String = ""
    
    private let viewModal = CulturalActivityDetailViewModel()
    
    /// 第一次进入控制器
    private var isFirstInPage = true
    
    /// 门店
    private let storeViewModel = StoreListViewModel()
    
    // MARK: - Life cycle
    
    override func viewDidLoad() {
        super.viewDidLoad()
        self.customNavBarView.isHidden = true
        pageViewName = "文化活动详情页"
        viewLayout()
        bind()
        refreshDetailData()
        
        QNotification.addObserver(
            self,
            selector: #selector(applyChange(_:)),
            name: QNotificationKey.activityApplyChange.name,
            object: nil)
        QNotification.addObserver(
            self,
            selector: #selector(activityRefresh),
            name: QNotificationKey.activityRefresh.name,
            object: nil)
        QNotification.addObserver(
            self,
            selector: #selector(activityRefresh),
            name: SiSYPHEAuth.UserCenterNotificationKey.userLogin.name,
            object: nil)
    }
    
    override func viewWillAppear(_ animated: Bool) {
        super.viewWillAppear(animated)
        if isFirstInPage {
            isFirstInPage = false
        } else {
            viewModal.commentNet(activityId)
        }
    }
    
    // APP重新启动调用方法
    override func checkDismissTime() {
        
        viewModal.fetchCulturalActivitySystemTimeDetail(activityId: activityId) {[weak self] systemTime in
            guard let self = self, let cultrualDetailModel = self.viewModal.cultrualDetailRelay.value, let culturalActivityDynModel = self.viewModal.culturalActivityDynRelay.value else { return }
            cultrualDetailModel.baseInfo.currentSystemTime = systemTime
            if !culturalActivityDynModel.userBehaviorInfo.applied && culturalActivityDynModel.activityDynInfo.applyStatus == .notStart {
                self.footerView.updateData(cultrualDetailModel.baseInfo,
                                           culturalActivityDynModel)
            }
        }
    }
    
    /// 登录成功后刷新页面
    override func baseLoginSucessDataRefresh() {
        self.viewModal.getCulturalActivitiesDetailDynInfo(activityId: self.activityId).subscribe(onNext: { _ in
        }).disposed(by: self.rx.disposeBag)
    }
    
    override func leftAction() {
        super.leftAction()
        Tracker.track(event: SysAnalyticsCulturalActivitiesEventName.xxfactivity_detail_back.rawValue)
    }
    
    // MARK: - viewLayout
    
    private func viewLayout() {
        view.addSubview(tableView)
        tableView.tableHeaderView = headerImageView
        view.backgroundColor = .white
        view.addSubview(fakeNavView)
    }
    
    // MARK: - bind
    
    private func bind() {
        
        view.emptyTapBlock = { [weak self] in
            guard let self = self else { return }
            self.refreshDetailData()
        }
        
        //        viewModal.cultrualDetailRelay.skip(1).subscribe(onNext: { [weak self] model in
        //            guard let self = self else { return }
        //            self.reloadData()
        //        }).disposed(by: rx.disposeBag)
        
        viewModal.loadAllDataRelay.skip(1).subscribe(onNext: { [weak self] resp in
            guard let self = self else { return }
            self.updateNav()
            self.hideSkeletonView()
            if resp == .netLost {
                self.view.si.reloadEmptyView(.lost)
                self.view.bringSubviewToFront(self.fakeNavView)
            } else if resp == .success {
                self.reloadData()
                self.reloadActivityDynModelData()
                self.view.si.removeEmptyView()
            } else {
                self.view.si.reloadEmptyView(.faild)
                self.view.bringSubviewToFront(self.fakeNavView)
            }
        }).disposed(by: rx.disposeBag)
        
        viewModal.culturalShareRelay.subscribe(onNext: { _ in
            //            guard let self = self else { return }
            //            self.fakeNavView.shareButton.isEnabled = shareModel?.activityImage != nil
        }).disposed(by: rx.disposeBag)
        
        viewModal.culturalActivityDynRelay.skip(1).subscribe(onNext: { [weak self] resp in
            guard let self = self else { return }
            self.reloadActivityDynModelData()
        }).disposed(by: rx.disposeBag)
        
        //        viewModal.isCollection.skip(1).subscribe(onNext: { [weak self] model in
        //            guard let self = self else { return }
        //            self.fakeNavView.isCollection = model
        //        }).disposed(by: rx.disposeBag)
        //
        //        viewModal.isApplied.skip(1).subscribe(onNext: { [weak self] model in
        //            guard let self = self else { return }
        //            if self.viewModal.cultrualDetailRelay.value.baseInfo.applyStatus == .start {
        //                self.footerView.dateTitleLabel.isHidden = false
        //                self.footerView.dateLabel.isHidden = false
        //            }
        //            self.footerView.applyButton.isHidden = false
        //            self.footerView.isApplied = model
        //            self.tableView.frame = CGRect(
        //                x: 0.0, y: 0, width: QWidthScreen,
        //                height: QHeightScreen - footerView.dispayHeight)
        //        }).disposed(by: rx.disposeBag)
        
        viewModal.storeInfoRelay.subscribe(onNext: { [weak self] storeInfo in
            guard let self = self, !storeInfo.showName.isEmpty else { return }
            self.showNavigationModalView()
        }).disposed(by: rx.disposeBag)
        
        viewModal.commentVariable.asDriver().skip(1).drive(onNext: { [weak self] model in
            guard let self = self else { return }
            self.footerView.setCommentCount(total: model.totalStr)
            self.tableView.si.reloadDataWithStyle()
        }).disposed(by: rx.disposeBag)
        
        // 报名按钮 (五种状态)
        footerView.applyButton.addTarget(
            self, action: #selector(applyButtonDidClick), for: .touchUpInside)
        
        ///预填信息
        footerView.informationView.rx.tap().subscribe(onNext: { [weak self] _ in
            self?.applyInfomationButtonDidClcik()
        }).disposed(by: rx.disposeBag)
        footerView.informationStateButton.addTarget(
            self, action: #selector(applyInfomationButtonDidClcik), for: .touchUpInside)
        
        // 点击收藏按钮
        fakeNavView.collectionView.rx.tap.bind { [weak self] _ in
            guard let self = self else { return }
            guard SiSYPHEAuth.isSignIn else {
                QLink.linkLogin()
                return
            }
            Tracker.track(event: SysAnalyticsCulturalActivitiesEventName.xxfactivity_detail_collection.rawValue)
            self.fakeNavView.collectionView.isSelected.toggle()
            if self.fakeNavView.collectionView.isSelected {
                self.viewModal.addActivityCollection(activityId: self.activityId) { success in
                    if success {
                        self.fakeNavView.isCollection = true
                    } else {
                        self.fakeNavView.collectionView.isSelected = false
                    }
                }
            } else {
                self.viewModal.cancelActivityCollection(activityId: self.activityId) { success in
                    if success {
                        self.fakeNavView.isCollection = false
                    } else {
                        self.fakeNavView.collectionView.isSelected = true
                    }
                }
            }
        }
        .disposed(by: self.rx.disposeBag)
        
        // 点击评论跳转
        footerView.commentView.rx.tapGesture().when(.recognized).subscribe(onNext: {
            [weak self] gesture in
            guard let self = self else { return }
            let listVC = CommentListVC()
            listVC.refTuple = (self.activityId, CommentRefType.activity.rawValue)
            QLink.link(listVC)
        })
        .disposed(by: rx.disposeBag)
        
        locationSub = LocationManager.instance.$status.sink(receiveValue: { [weak self] (status) in
            guard let self = self else { return }
            switch status {
            case .notDetermined, .locating:
                //定位中
                break
            case .located:
                //第一次进入 获取传入门店的距离
                if self.isGetDistanceFlag {
                    self.isGetDistanceFlag = false
                    guard let cultrualDetailModel = self.viewModal.cultrualDetailRelay.value else { return }
                    let code = cultrualDetailModel.baseInfo.stationCode
                    if code.count > 0 {
                        self.storeViewModel.getStoreDistance(stationCode: code)
                    }
                }
            default:
                self.adressInfoCell?.distance = nil
                break
            }
        })
        
        self.storeViewModel.nowStoreDistance.subscribe(onNext: { [weak self] (distance) in
            guard let self = self else { return }
            self.distance = distance
            self.adressInfoCell?.distance = "\(distance as String)"
        }).disposed(by: self.rx.disposeBag)
        
    }
    
    // MARK: - fetch Data
    
    //    /// 获取用户与活动相关信息
    //    private func fetchUserActivityInfo() {
    //        viewModal.fetchIsCollectionActivity(activityId: activityId)
    //        viewModal.fetchIsAppiedActivity(activityId: activityId)
    //    }
    
    /// 刷新活动详情数据
    private func refreshDetailData() {
        self.adressInfoCell?.distance = nil
        self.isGetDistanceFlag = true
        // 初始化地址
        viewModal.storeInfoRelay.accept(StoreInfoModel())
        
        // 请求数据信息
        viewModal.fetchAllData(activityId: activityId)
        viewModal.commentNet(activityId)
        showSkeletonView()
    }
    
    // MARK: - Notification
    
    /// 报名状态修改监听
    @objc private func applyChange(_ notification: Notification) {
        //        viewModal.isApplied.accept(false)
        //        footerView.modal = viewModal.cultrualDetailRelay.value.baseInfo
        guard let object = notification.object as? [String: Any] else {
            return
        }
        let activityId = object["activityId"] as? String
        let isApplied = object["isApplied"] as? Bool ?? false
        if activityId != self.activityId {
            return
        }
        if isApplied {
            viewModal.culturalActivityDynRelay.value?.userBehaviorInfo.applied = true
            reloadData()
            reloadActivityDynModelData()
        } else {
            // 报名取消请求接口
            viewModal.getCulturalActivitiesDetailDynInfo(activityId: self.activityId).subscribe(onNext: { _ in
            }).disposed(by: self.rx.disposeBag)
        }
    }
    
    /// 活动详情刷新
    @objc private func activityRefresh() {
        viewModal.fetchAllData(activityId: activityId)
    }
    
    // MARK: - Action
    
    /// 点击预填报名信息按钮
    @objc private func applyInfomationButtonDidClcik() {
        if !SiSYPHEAuth.isSignIn {
            QLink.linkLogin()
            return
        }
        
        viewModal.fetchPreApplyComfirmDetail(
            activityId: activityId,
            actionBlock: { [weak self] success in
                guard let self = self else { return }
                if success {
                    self.nextToApplyComfrimVC(self.distance, true, false)
                }
            })
    }
    
    ///点击底部的绿色button。状态很多，需要判断。
    @objc private func applyButtonDidClick() {
        if !SiSYPHEAuth.isSignIn {
            QLink.linkLogin()
            return
        }
        
        var analyticsClickType = "其他"
        
        guard let cultrualDetailModel = self.viewModal.cultrualDetailRelay.value, let culturalActivityDynModel = self.viewModal.culturalActivityDynRelay.value else { return }
        let userBehaviorInfoModel = culturalActivityDynModel.userBehaviorInfo
        // 先判断，是否已经报名
        if userBehaviorInfoModel.applied {  // 已经报名状态，查看二维码
            let infoDetailVC = AppliedInfoDetailVC()
            infoDetailVC.activityId = self.activityId
            infoDetailVC.shareModel = self.viewModal.culturalShareRelay.value
            infoDetailVC.culturalActivityVc = self
            self.navigationController?.pushViewController(infoDetailVC)
            analyticsClickType = "查看二维吗"
        } else {
            let applyStatus = culturalActivityDynModel.activityDynInfo.applyStatus
            
            if applyStatus == .start {  // 可以报名状态
                
                ///先答题
                if cultrualDetailModel.baseInfo.enableNeedAnswer {
                    
                    viewModal.fetchPreApplyQuestions(activityId: activityId) { [weak self] questions in
                        self?.showActionSheet(title: "本次报名需进行答题验证") {
#if DEBUG
                            ActivityRegistrationVerificationView(questions: questions.isEmpty ? ActivityRegistrationVerificationQuestion.mockQuestions : questions) { answers, completion in
                                self?.submitPreApplyQuestions(answers: answers, completion: completion)
                            }
#else
                            ActivityRegistrationVerificationView(questions: questions) { answers, completion in
                                self?.submitPreApplyQuestions(answers: answers, completion: completion)
                            }
#endif
                        }
                    }
                    return
                }
                analyticsClickType = "立即报名"
                startApply()
            } else if applyStatus == .applyFull {  // 报名名额已满
                QToast(message: "名额已满，暂不支持报名")
            } else if applyStatus == .end {  // 报名已经结束
                QToast(message: "报名已结束")
            } else if applyStatus == .notStart {
                subscribeActivityNotificaiton()
            }
        }
        
        let params = ["type": analyticsClickType]
        Tracker.track(event: SysAnalyticsCulturalActivitiesEventName.xxfactivity_detail_signup.rawValue, properties: params)
    }
    
    // MARK: - Method
    
    private func reloadData() {
        guard let model = self.viewModal.cultrualDetailRelay.value else { return }
        if model.baseInfo.publishStatus == .delete || model.code == .culturalLost {  // 活动已经删除
            self.view.addSubview(self.deleteActivityView)
            self.fakeNavView.shareButton.isHidden = true
            return
        }
        
        if model.baseInfo.stationCode.count > 0 {  //请求定位距离
            LocationManager.instance.start()
        }
        
        self.headerImageView.si.loadImagePath(path: model.baseInfo.headImg, placeholder: UIImage())
        
        // 活动下架的情况展示不同的FooterView
        if model.baseInfo.publishStatus == .cancelRelease {  // 活动已经下架
            self.viewLayout(isCancelRelease: true)
            self.fakeNavView.shareButton.isHidden = true
        } else {
            self.viewLayout(isCancelRelease: false)
            //            if let userBehaviorInfoModel = viewModal.culturalActivityDynRelay.value?.userBehaviorInfo {
            //                self.footerView.existPreApplyInfo = userBehaviorInfoModel.existPreApplyInfo
            //                self.footerView.subscribe = userBehaviorInfoModel.subscribe
            //            }
            //            self.footerView.modal = model.baseInfo  // 脚部信息
        }
        
        //        self.tableView.frame = CGRect(
        //            x: 0.0, y: 0, width: QWidthScreen,
        //            height: QHeightScreen - footerView.dispayHeight)
        self.tableView.si.reloadDataWithStyle()
        
        DispatchQueue.main.asyncAfter(deadline: DispatchTime.now() + 0.05) { [weak self] in
            guard let self = self else { return }
            self.tableView.setContentOffset(CGPoint.zero, animated: true)
        }
        
        // TODO: 获取用户与活动相关信息 ??
        if SiSYPHEAuth.isSignIn {
            if model.baseInfo.applyStatus == .start {
                self.footerView.dateTitleLabel.isHidden = true
                self.footerView.dateLabel.isHidden = true
            }
            self.footerView.applyButton.isHidden = true
            //            self.fetchUserActivityInfo()
        }
    }
    
    /// 用户形态数据刷新
    private func reloadActivityDynModelData() {
        guard let culturalActivityDynModel = viewModal.culturalActivityDynRelay.value else { return }
        let userBehaviorInfoModel = culturalActivityDynModel.userBehaviorInfo
        fakeNavView.isCollection = userBehaviorInfoModel.collected
        if culturalActivityDynModel.activityDynInfo.applyStatus == .start {
            footerView.dateTitleLabel.isHidden = false
            footerView.dateLabel.isHidden = false
        }
        footerView.applyButton.isHidden = false
        footerView.updateData(self.viewModal.cultrualDetailRelay.value?.baseInfo,
                              self.viewModal.culturalActivityDynRelay.value)
        tableView.frame = CGRect(
            x: 0.0, y: 0, width: QWidthScreen,
            height: QHeightScreen - footerView.dispayHeight)
    }
    
    private func showSkeletonView() {
        culturalDetailSkeleton.frame = CGRect(x: 0, y: 0, width: QWidthScreen, height: 812)
        view.addSubview(culturalDetailSkeleton)
        culturalDetailSkeleton.snp.remakeConstraints { make in
            make.edges.equalTo(UIEdgeInsets(top: 0, left: 0, bottom: 0, right: 0))
        }
        culturalDetailSkeleton.showSkeleton(usingColor: .adapterColor("#F2F2F2"), transition: .none)
        view.bringSubviewToFront(fakeNavView)
    }
    
    private func hideSkeletonView() {
        culturalDetailSkeleton.removeFromSuperview()
    }
    
    private func updateNav() {
        if viewModal.loadAllDataRelay.value == .success {
            self.fakeNavView.shareButton.isHidden = false
            self.fakeNavView.collectionView.isHidden = false
        } else {
            self.fakeNavView.shareButton.isHidden = true
            self.fakeNavView.collectionView.isHidden = true
        }
    }
    
    private func viewLayout(isCancelRelease: Bool) {
        //        if viewModal.cultrualDetailRelay.value.baseInfo.isNetwokFailed {
        //            headerImageView.image = nil
        //            headerImageView.backgroundColor = .clear
        //            self.fakeNavView.shareButton.isHidden = true
        //            self.fakeNavView.leftButton.setImage(
        //                R.image.global_back()?.si.imageWithTintColor(color: .black), for: .normal)
        //            fakeNavView.titleLabel.textColor = UIColor.adapterColor("#000000")
        //            tableView.height = QHeightScreen
        //            footerView.removeFromSuperview()
        //            activityDeleteFootView.removeFromSuperview()
        //            return
        //        } else {
        //            headerImageView.backgroundColor = .adapterColor("#D0D0D0")
        //        }
        
        if isCancelRelease {
            tableView.height = QHeightScreen - activityDeleteFootView.height
            footerView.removeFromSuperview()
            view.addSubview(activityDeleteFootView)
        } else {
            tableView.height = QHeightScreen - footerView.height
            activityDeleteFootView.removeFromSuperview()
            if self.culturalDetailSkeleton.superview != nil {
                view.insertSubview(footerView, belowSubview: self.culturalDetailSkeleton)
            } else {
                view.addSubview(footerView)
            }
        }
        
        ///埋点
        if let model = viewModal.cultrualDetailRelay.value?.baseInfo {
            Tracker.track(event: QBuryPoint.ActivityPageView, properties: [
                "CulturalActivityType": model.typeAttr.rawValue,
                "CulturalActivityCode": model.activityId,
                "CulturalActivityName": model.activityName,
            ])
        }
    }
    
    /// 分享action
    private func clickShare() {
        Tracker.track(event: SysAnalyticsCulturalActivitiesEventName.xxfactivity_detail_share.rawValue)
        func showShareView(_ shareModel: ShareModel) {
            if shareModel.activityImage == nil {
                return
            }
            _ = ImageShareActionView.initWithStyle(
                viewStyle: .activityLinkShareChannel,
                show: true,
                actionEventBlock: { [weak self] eventType, _ in
                    guard let self = self, eventType == .makerPosterType else { return }
                    self.shareKit.shareModel = shareModel
                    self.shareKit.showCardType(cardType: .culturalActivity)
                }, shareModel: shareModel,
                shareSuccessBlock: { [weak self] eventType, _, flag in
                    if flag && eventType != .savePhotos {
                        self?.view.makeToast("分享成功")
                    }
                })
        }
        if let shareModel = viewModal.culturalShareRelay.value {
            showShareView(shareModel)
        } else {
            self.view.si.addHud()
            self.viewModal.fetchActivityShareInfo(activityId: activityId).subscribe(onNext: { [weak self]
                resp in
                guard let self = self else { return }
                self.view.si.dismissHud()
                guard let shareModel = self.viewModal.culturalShareRelay.value else { return }
                showShareView(shareModel)
            }).disposed(by: rx.disposeBag)
        }
    }
    
    /// 开始报名 跳转到报名确认页面
    private func nextToApplyComfrimVC(_ distance: String?, _ isPrefillInformation: Bool, _ commitImediate: Bool) {
        guard let cultrualDetailModel = self.viewModal.cultrualDetailRelay.value else { return }
        let applyConfrimVc = ActivityApplyComfrimVC(isPrefillInformation: isPrefillInformation,
                                                    commitImediate: commitImediate,
                                                    shareModel: viewModal.culturalShareRelay.value)
        applyConfrimVc.applyComfirmModal = self.viewModal.applyComfirmModal
        applyConfrimVc.applyComfirmModal?.isRealNameApply = cultrualDetailModel.baseInfo.isRealNameApply
        applyConfrimVc.culturalActivityVc = self
        applyConfrimVc.activityId = self.activityId
        applyConfrimVc.distance = distance
        applyConfrimVc.infoModal = cultrualDetailModel.baseInfo
        applyConfrimVc.detailViewModel = self.viewModal
        applyConfrimVc.addApplierBlock = { [weak self] in
            guard let self = self else { return }
            self.viewModal.culturalActivityDynRelay.value?.userBehaviorInfo.existPreApplyInfo = true
            self.footerView.updateData(self.viewModal.cultrualDetailRelay.value?.baseInfo,
                                       self.viewModal.culturalActivityDynRelay.value)
        }
        self.navigationController?.pushViewController(applyConfrimVc)
    }
    
    /// 订阅活动报名通知
    private func subscribeActivityNotificaiton() {
        guard let userBehaviorInfoModel = viewModal.culturalActivityDynRelay.value?.userBehaviorInfo else { return }
        let activityId = activityId
        let subscribe = userBehaviorInfoModel.subscribe
        viewModal.subscribeActivityNotification(activityId: activityId, isSubscribe: !subscribe) { [weak self] success in
            if success {
                self?.addCalendarEvent(!subscribe)
            }
        }
    }
    
    ///系统日历订阅和取消订阅
    private func addCalendarEvent(_ subscribe: Bool) {
        guard let cultrualDetailModel = viewModal.cultrualDetailRelay.value else { return }
        let startDate = cultrualDetailModel.baseInfo.applyStartTime.dateTimeIOS15_4 ?? Date()
        ///日期格式YYYY-MM-DD HH:mm
        let starDateString = startDate.string(withFormat: "YYYY-MM-dd HH:mm:ss")
        let notes = "活动报名将于\(starDateString)在西西弗App开始报名，敬请关注"
        let url = viewModal.culturalShareRelay.value?.shareUrl
        if subscribe {
            CalendarManager.shared.addEventToCalendar(
                cultrualDetailModel.baseInfo.activityName,
                startDate: startDate,
                endDate: startDate,
                location: cultrualDetailModel.baseInfo.addressDetail,
                notes: notes,
                url: URL(string: url)
            ) { [weak self] success in
                self?.showCalendarSuccessDialog(hasCalendar: success)
                self?.viewModal.culturalActivityDynRelay.value?.userBehaviorInfo.subscribe = true
                self?.reloadActivityDynModelData()
            }
        } else {
            CalendarManager.shared.removeEventFromCalendar(
                cultrualDetailModel.baseInfo.activityName,
                startDate: startDate,
                endDate: startDate,
                location: cultrualDetailModel.baseInfo.addressDetail,
                notes: notes) { [weak self] success in
                    QToast(message: "取消订阅成功")
                    self?.viewModal.culturalActivityDynRelay.value?.userBehaviorInfo.subscribe = false
                    self?.reloadActivityDynModelData()
                }
        }
    }
    
    private func showCalendarSuccessDialog(hasCalendar: Bool = true) {
        let hint = hasCalendar ? "报名开始前会通过APP消息推送提醒您\n并为您添加系统日历提醒" : "报名开始前会通过APP消息推送提醒您"
        let dialog = SIDialog(title: "提醒设置成功", content: hint)
        let comfirmAction = SiDialogAction(title: "确认", style: .confirm) {
        }
        dialog.alertActions = [comfirmAction]
        dialog.showAlert()
    }
    
    /// 提交答题
    private func submitPreApplyQuestions(answers: [[String: Any]], completion: ((Bool) -> Void)? = nil) {
        viewModal.submitPreApplyQuestions(activityId: activityId, answers: answers) { succes in
            completion?(succes)
            if succes {
                self.startApply()
            }
        }
    }
    
    private func startApply() {
        guard let userBehaviorInfoModel = viewModal.culturalActivityDynRelay.value?.userBehaviorInfo else { return }
        ///如果预填了信息，直接报名。如果没有预填信息，进入报名确认页面填信息
        if userBehaviorInfoModel.existPreApplyInfo {
            QNetworking.request(CulturalActivityApi.commitApplyInfo(params: ["activityId": self.activityId]).mapi) { [weak self] model in
                guard let self = self else { return }
                if model.code == .success {
                    let infoDetailVC = AppliedInfoDetailVC()
                    infoDetailVC.culturalActivityVc = self
                    infoDetailVC.activityId = self.activityId
                    infoDetailVC.shareModel = self.viewModal.culturalShareRelay.value
                    self.navigationController?.pushViewController(infoDetailVC)
                    // 报名成功发送取消报名true，刷新我的活动报名列表
                    QNotification.post(
                        name: QNotificationKey.activityApplyChange.name,
                        object:
                            ["activityId": self.activityId,
                             "isApplied": true])
                } else {
                    QToast(message: model.message ?? "报名失败，请稍后再试")
                }
            }
        } else {
            self.viewModal.fetchApplyComfirmDetail(
                activityId: self.activityId,
                actionBlock: { [weak self] success in
                    guard let self = self, success else { return }
                    self.nextToApplyComfrimVC(nil, false, true)
                }, culturalActivityApplyBlock: {[weak self] in
                    guard let self = self else { return }
                    // 报名已满
                    self.viewModal.culturalActivityDynRelay.value?.activityDynInfo.applyStatus = .applyFull
                    self.reloadActivityDynModelData()
                })
        }
    }
    
    private func showNavigationModalView() {
        Tracker.track(event: SysAnalyticsCulturalActivitiesEventName.xxfactivity_detail_navigation.rawValue)
        let storeInfo = viewModal.storeInfoRelay.value
        if storeInfo.showName.isEmpty {
            viewModal.fetchActivityLocationInfo(activityId: activityId)
        } else {
            let additionalItem = NavigationAdditionalItem(title: "进入该店铺") { [weak self] in
                guard let self = self else { return }
                if storeInfo.mirrorType == .winWill {
                    QLink.linkWinWill(from: self, stationCode: storeInfo.stationCode)
                } else {
                    let storeVC = VSStoreVC()
                    storeVC.stationType = storeInfo.stationType
                    storeVC.toolBarStyle =
                    storeInfo.mirrorType == .travelCustom ? .travelCustom : .conventional
                    storeVC.stationCode = storeInfo.stationCode
                    self.navigationController?.pushViewController(storeVC, animated: true)
                }
            }
            let navigationModalView = NavigationModalView(
                hideCancelButton: true,
                eachSeperated: true,
                additionalItems: storeInfo.stationCode.isEmpty ? nil : [additionalItem])
            navigationModalView.show(with: storeInfo)
        }
    }
}

// MARK: - UIScrollViewDelegate

extension CulturalActivityDetailVC: UIScrollViewDelegate {
    
    func scrollViewDidScroll(_ scrollView: UIScrollView) {
        if viewModal.loadAllDataRelay.value != .success {
            return
        }
        
        let offsetY = scrollView.contentOffset.y
        let sectionHeaderY = self.kHeaderImageH - NavBarHeight
        let threshold = offsetY / sectionHeaderY
        
        fakeNavView.changeColor(threshold)
    }
}

// MARK: - UITableViewDelegate, UITableViewDataSource

extension CulturalActivityDetailVC: UITableViewDelegate, UITableViewDataSource {
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        if viewModal.loadAllDataRelay.value != .success {
            return 0
        }
        return CulturalDetailSectionType.comment.rawValue + 1
    }
    
    func tableView(_ tableView: UITableView, heightForRowAt indexPath: IndexPath) -> CGFloat {
        guard let cultrualDetailModel = self.viewModal.cultrualDetailRelay.value else { return 0 }
        
        if indexPath.row == CulturalDetailSectionType.web.rawValue {  // h5详情
            return h5WebCell?.cellHeight ?? 0
        } else if indexPath.row == CulturalDetailSectionType.comment.rawValue {  // 评论组件高度
            if SINetworkingConfig.isTracficControlEnabled {///流控时完全不显示评论组件
                return 0
            }
            let commentListModel: LifeCommentModel = viewModal.commentVariable.value
            return commentListModel.cellHeight + SpacingMacro.spacing_s * 2
        } else if indexPath.row == CulturalDetailSectionType.activitySession.rawValue {  // 场次为小于1场不显示
            let tourModal = cultrualDetailModel.tourActivityInfo
            if tourModal.activityInfoList.count <= 1 {
                return 0
            } else {
                return UITableView.automaticDimension
            }
        } else if indexPath.row == CulturalDetailSectionType.advertise.rawValue {  // 文章回顾
            let url = cultrualDetailModel.activityReviewInfo.articleReviewInfo
                .subSkipValue
            if url.count == 0 {
                return 0
            } else {
                return UITableView.automaticDimension
            }
        } else if indexPath.row == CulturalDetailSectionType.author.rawValue {  // 作者/嘉宾
            let list = cultrualDetailModel.sortList()
            if list.count == 0 {
                return 0
            } else {
                return UITableView.automaticDimension
            }
        } else if indexPath.row == CulturalDetailSectionType.product.rawValue {  // 相关作品/商品显示
            let list = cultrualDetailModel.sortGoodsList()
            if list.count == 0 {
                return 0
            } else {
                return UITableView.automaticDimension
            }
        } else if indexPath.row == CulturalDetailSectionType.reviewPics.rawValue {  // 活动回顾 图片列表
            let list = cultrualDetailModel.activityReviewInfo.photoReviewInfos
            if list.count == 0 {
                return 0.01
            } else {
                return UITableView.automaticDimension
            }
            
        }
        
        return UITableView.automaticDimension
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        guard let cultrualDetailModel = self.viewModal.cultrualDetailRelay.value else {
            let cell = tableView.dequeueReusableCell(withClass: UITableViewCell.self)
            return cell
        }
        switch indexPath.row {
            
        case CulturalDetailSectionType.title.rawValue:  // 活动基本信息
            let cell = tableView.dequeueReusableCell(withClass: CulturalDetailTitleCell.self)
            cell.detailModel = cultrualDetailModel
            cell.activityTitleLabel.cityNameButton.rx.tap.subscribe(onNext: { [weak self] _ in
                let cityCulturalVC = CityCulturalActivityVC()
                cityCulturalVC.selectCityName = cultrualDetailModel.baseInfo.areaCity
                self?.navigationController?.pushViewController(cityCulturalVC, animated: true)
            }).disposed(by: cell.disposeBag)
            return cell
        case CulturalDetailSectionType.activitySession.rawValue:  // 巡回活动场次模块（可能为空不显示）
            let cell = tableView.dequeueReusableCell(withClass: CulturalDetailSessionCell.self)
            //1.16.2 是否展示更多
            cell.isShowSeeMore = cultrualDetailModel.isShowSeeMore
            cell.tourActivityModal = cultrualDetailModel.tourActivityInfo
            // 巡回活动点击
            cell.collectionCellClick = { [weak self] activityId in
                guard let self = self else { return }
                let jumpActivityId: String = activityId as? String ?? ""
                if self.activityId == jumpActivityId {
                    return
                }
                self.activityId = jumpActivityId
                self.refreshDetailData()
            }
            // 跳转list回调
            cell.jumpToSessionListClick = {
                [weak self] tourActivityId in
                guard let self = self else { return }
                let sessionListVc = ActivitySessionListVC()
                sessionListVc.tourActivityId = tourActivityId as! String
                sessionListVc.selectedActivityBlock = { [weak self] activityId in
                    guard let self = self else { return }
                    self.activityId = activityId as? String ?? ""
                    self.refreshDetailData()
                }
                self.navigationController?.pushViewController(sessionListVc)
            }
            return cell
        case CulturalDetailSectionType.reviewPics.rawValue:  // 活动回顾
            let cell = tableView.dequeueReusableCell(withClass: CulActivityReviewPicsCell.self)
            cell.photoReviewInfos = cultrualDetailModel.activityReviewInfo.photoReviewInfos
            cell.configReviewInfo(cultrualDetailModel.activityReviewInfo.textReviewInfo)
            cell.refreshCellBlock = { [weak self] in
                self?.tableView.reloadItemsAtIndexPaths([indexPath], animationStyle: .fade)
            }
            return cell
        case CulturalDetailSectionType.advertise.rawValue:  // 文章回顾
            let cell = tableView.dequeueReusableCell(withClass: CulturalDetailAdvertiseCell.self)
            cell.url = cultrualDetailModel.activityReviewInfo.articleReviewInfo.subSkipValue
            return cell
            
        case CulturalDetailSectionType.baseInfo.rawValue:  // 活动基本信息
            let cell = tableView.dequeueReusableCell(withClass: CulturalDetailInfoCell.self)
            self.adressInfoCell = cell
            // 基本信息模型
            let baseInfoModal = cultrualDetailModel.baseInfo
            cell.infoModal = baseInfoModal
            cell.navigateButton.rx.tap.subscribe(onNext: { [weak self] _ in
                self?.showNavigationModalView()
            }).disposed(by: cell.disposeBag)
            cell.navigateIcon.rx.tap().subscribe(onNext: { [weak self] _ in
                self?.showNavigationModalView()
            }).disposed(by: cell.disposeBag)
            return cell
            
        case CulturalDetailSectionType.author.rawValue:  // 作者/嘉宾
            let cell = tableView.dequeueReusableCell(withClass: CulturalDetailAuthorCell.self)
            cell.cultrualDetailModal = cultrualDetailModel
            // 点击作者头像
            cell.clickAuthorBlock = { authorCode in
                routeToURL(SiSYPHEURLPathMap.routeAuthorDetail.rawValue, ["authorCode": authorCode as? String ?? ""])
            }
            cell.refreshCellBlock = { [weak self] in
                self?.tableView.performBatchUpdates(nil, completion: nil)
            }
            return cell
        case CulturalDetailSectionType.product.rawValue:  // 相关作品/商品显示
            let cell = tableView.dequeueReusableCell(withClass: CulturalDetailProductCell.self)
            cell.cultrualDetailModal = viewModal.cultrualDetailRelay.value
            // 点击商品
            cell.clickProductBlock = { model in
                if let goods = model as? ActivityProductModel {
                    let vcModel = GoodsLinkModel(
                        spuType: goods.spuType, spuCode: goods.spuCode, sourcePage: "文化活动详情页")
                    QLink.linkGoodsVC(from: vcModel)
                    let params = ["type": "商品", "code": goods.spuCode]
                    Tracker.track(event: SysAnalyticsCulturalActivitiesEventName.xxfactivity_detail_guestgoods.rawValue, properties: params)
                }
            }
            return cell
        case CulturalDetailSectionType.web.rawValue:  // H5详细信息
            let cell = tableView.dequeueReusableCell(withClass: CulturaDetailWebCell.self)
            cell.url = cultrualDetailModel.baseInfo.activityContentUrl.removingPercentEncoding
            cell.refresh = { [weak self] type in
                if #available(iOS 11.0, *) {
                    UIView.performWithoutAnimation {
                        self?.tableView.si.reloadDataWithStyle()
                    }
                } else {
                    self?.tableView.beginUpdates()
                    if type == .open {
                        self?.tableView.si.reloadDataWithStyle()
                    } else {
                        self?.tableView.reloadRows(at: [IndexPath(row: 3, section: 0)], with: .automatic)
                    }
                    self?.tableView.endUpdates()
                }
            }
            
            h5WebCell = cell
            return cell
        case CulturalDetailSectionType.notice.rawValue:  // 活动须知
            let cell = tableView.dequeueReusableCell(withClass: CulturalDetailNoticeCell.self)
            cell.noticeLabel.text = cultrualDetailModel.baseInfo.applyInstructions
            cell.noticeLabel.si.lineHeight(23)
            cell.agreementButton.rx.tap.subscribe(onNext: { _ in
                let vc = QWebVC()
                vc.urlString = QWebUrl.culturalActivitiesAgreement
                vc.naviTitle = "西西弗文化活动用户协议"
                QLink.link(vc, true)
                
                Tracker.track(event: SysAnalyticsCulturalActivitiesEventName.xxfactivity_detail_agreement.rawValue)
            }).disposed(by: cell.disposeBag)
            
            return cell
            
        case CulturalDetailSectionType.comment.rawValue:  // 文化活动评论
            let cell = tableView.dequeueReusableCell(withClass: CulturalDetailCommentCell.self)
            cell.modelList = viewModal.commentVariable.value
            cell.clickCommentBlock = { [weak self] in
                guard let self = self else { return }
                let listVC = CommentListVC()
                listVC.refTuple = (self.activityId, CommentRefType.activity.rawValue)
                QLink.link(listVC)
            }
            return cell
        default:
            return UITableViewCell()
        }
    }
    
    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        if indexPath.row == CulturalDetailSectionType.comment.rawValue {  // 文化活动评论
            let listVC = CommentListVC()
            listVC.refTuple = (activityId, CommentRefType.activity.rawValue)
            QLink.link(listVC)
        } else if indexPath.row == CulturalDetailSectionType.advertise.rawValue {
            guard let cultrualDetailModel = self.viewModal.cultrualDetailRelay.value else { return }
            let model = cultrualDetailModel.activityReviewInfo.articleReviewInfo
            QNewLinkType.init(rawValue: model.linkType.rawValue)?.linkJump(
                name: model.skipName, skipValue: model.skipValue, subSkipValue: model.subSkipValue,
                subSkipType: model.subSkipType, pageName: "")
        }
    }
}

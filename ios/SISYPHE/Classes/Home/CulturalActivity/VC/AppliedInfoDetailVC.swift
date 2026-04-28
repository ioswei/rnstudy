//
//  AppliedInfoDetailVC.swift
//  SISYPHE
//
//  Created by Link on 2021/9/8.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import class RxSwift.MainScheduler
import class RxSwift.Observable
import typealias RxSwift.RxTimeInterval
import protocol RxSwift.Disposable
import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QHeightBottom
import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QNotification
import let SiSYPHEBase.QWidthScreen

import UIKit
import SiSYPHEUIKit


class AppliedInfoDetailVC: SBaseViewController {
    
    /// 活动分享所需数据
    var shareModel: ShareModel?
    
    /// 报名未核销
    private let infoNotVerifyH: CGFloat = 468.sfit
    
    /// 除了报名未核销的其他状态
    private let infoVerifyH: CGFloat = 438.sfit
    
    private let timePeriod: Int = 60

    override func viewDidLoad() {
        super.viewDidLoad()
        pageViewName = "报名结果页"
        
        customNavBarView.backgroundColor = UIColor.clear
        customNavBarView.tintColor = UIColor.color_text_icon_black_1
        view.backgroundColor = .white
        
        // 初始化背景
        view.addSubview(backImageView)
        backImageView.snp.makeConstraints { make in
            make.left.top.equalTo(0)
            make.width.equalTo(QWidthScreen)
            make.height.equalTo(575 / 390 * QWidthScreen)
        }
        view.addSubview(scrollContentView)
        scrollContentView.snp.makeConstraints { make in
            make.left.equalTo(0)
            make.top.equalTo(NavBarHeight)
            make.width.equalTo(QWidthScreen)
            make.height.equalTo(QHeightScreen - NavBarHeight)
        }
        
        let bounds = CGRect(x: 0, y: 0, width: QWidthScreen, height: QHeightScreen - bottomCoverH)
        // 绘制渐变layer
        let gradientLayer = CAGradientLayer()
        gradientLayer.frame = bounds
        gradientLayer.colors = [UIColor.adapterColor("#046626", 0.06).cgColor, UIColor.adapterColor("#FFFFFF").cgColor]
        backImageView.layer.addSublayer(gradientLayer)
        
        view.addSubview(customNavBarView)
        view.addSubview(bottomCoverView)
        bottomCoverView.snp.makeConstraints { make in
            make.left.right.bottom.equalToSuperview()
            make.height.equalTo(bottomCoverH)
        }
        bottomCoverView.addSubviews([shareButton, cancelApplyButton])
        //        updateBottomBtn(isMuti: true)
        
        scrollContentView.addSubview(titleButton)
        titleButton.snp.remakeConstraints { make in
            make.top.equalTo(4)
            make.centerX.equalToSuperview()
            make.width.equalTo(200.sfit)
        }
        scrollContentView.addSubview(entryTimeLabel)
        entryTimeLabel.snp.makeConstraints { make in
            make.top.equalTo(titleButton.snp.bottom).offset(8)
            make.centerX.equalTo(view)
        }
        
        titleButton.si.imagePosition(at: .left, space: 8.sfit)
        
        scrollContentView.addSubview(seatTicketLabel)
        seatTicketLabel.snp.makeConstraints { make in
            make.top.equalTo(titleButton.snp.bottom).offset(8)
            make.centerX.equalTo(view)
        }
        
        bind()
        refresh()
        
    }
    
    override func leftAction() {
        if culturalActivityVc != nil {  // 如果是报名后跳过来，直接返回报名详情
            navigationController?.popToViewController(
                culturalActivityVc ?? UIViewController(), animated: true)
        } else {
            super.leftAction()
        }
    }
    
    private func bind() {
        
        viewModal.appliedInfoRelay.skip(1).subscribe(onNext: { [weak self] modal in
            guard let self = self else { return }
            self.appliedInfoModal = modal
            self.layoutView()
            self.updateNoticeLabel()
        }).disposed(by: rx.disposeBag)
        
        // 刷新二维码
        viewModal.qrcodeStringRelay.skip(1).subscribe(onNext: { [weak self] code in
            guard let self = self else { return }
            self.infoView.setupQrCode(codeSting: code)
        }).disposed(by: rx.disposeBag)
        
        culturalViewModal.culturalShareRelay.skip(1).subscribe(onNext: { _ in
//            guard let self = self else { return }
        }).disposed(by: rx.disposeBag)
        
        // 点击刷新二维码
        infoView.refreshQrCodeButton.rx.tap.subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            self.viewModal.refreshQrCode(activityId: self.activityId) { code in
                self.errorCodeAction(code: code)
            }
            self.refreshQrCode()
        }).disposed(by: rx.disposeBag)
        
        // 点击活动查看详情
        infoView.titleButton.rx.tap.subscribe(onNext: { [weak self] _ in
            
            guard let self = self else { return }
            if self.culturalActivityVc != nil {  // 上级有活动详情则返回活动详情
                self.navigationController?.popToViewController(self.culturalActivityVc!, animated: true)
            } else {  // 上级没有活动详情则跳转活动详情
                let activityDetailVC = CulturalActivityDetailVC()
                activityDetailVC.activityId = self.activityId
                self.navigationController?.pushViewController(activityDetailVC)
            }
        }).disposed(by: rx.disposeBag)
        
    }
    
    /// 返回错误，活动结束，活动核销
    private func errorCodeAction(code: QResp) {
        
        if code == .culturalOver {  // 活动已经结束
            // 刷新报名信息View
            appliedInfoModal.verifyStatus = .outdate
        } else if code == .culturalVerify {  // 活动已经核验
            appliedInfoModal.verifyStatus = .verify
        } else if code == .culturalCancelRelease {  // 活动已经下架
            appliedInfoModal.verifyStatus = .unrelese
        } else if code == .culturalLost {  // 活动已经删除
            appliedInfoModal.verifyStatus = .delete
        }
        ///重置数据
        self.resetUIData()
        
        timerDisposable?.dispose()
    }
    
    /// 轮询刷新二维码状态
    func pollingRefreshCodeStatus() {
        /// 获取二维码对应信息核销状态 1- 未核销 2-已取消 3-已核销
        
        var code = appliedInfoModal.code
        if !viewModal.qrcodeStringRelay.value.isEmpty {
            // 每60秒会刷新二维码，如果有值，用刷新后的code
            code = viewModal.qrcodeStringRelay.value
        }
        
        viewModal.loadVerifyQrCodeStatus(code: code) { [weak self] statusCode in
            guard let self = self else { return }
            if statusCode == 3 {
                // 核销成功
                self.qrcodeVerification()
                self.timerDisposable?.dispose()
            }
            if statusCode == 1 {
                /// 没有核销成功，继续1秒轮询
                func isToday(dateString: String) -> Bool {
                           let formatter = DateFormatter()
                           formatter.timeZone = TimeZone.current
                           formatter.dateFormat = "yyyy-MM-dd HH:mm:ss"
                           formatter.locale = Locale.init(identifier: "zh_Hans_CN")
                           formatter.calendar = Calendar.init(identifier: .iso8601)
                           guard let date = formatter.date(from: dateString) else {
                               return false // 无法解析字符串
                           }
                           return Calendar.current.isDateInToday(date)
                       }
                if isToday(dateString: viewModal.appliedInfoRelay.value.activityStartTime) {
                    DispatchQueue.main.asyncAfter(deadline: .now() + 1) {
                        self.pollingRefreshCodeStatus()
                    }
                }
               
            }
        }
    }
    
    private func refresh() {
        viewModal.applySuccessInfo(activityId: activityId)
    }
    
    /// 取消报名
    private func cancelApplyAction() {
        viewModal.cancelApplied(activityId: activityId) { [weak self] code in
            guard let self = self else { return }
            if code != .success {
                self.errorCodeAction(code: code)
                return
            }
            
            self.appliedInfoModal.verifyStatus = .canceled
            self.resetUIData()
            self.timerDisposable?.dispose()
            // 发送取消报名状态通知
            QNotification.post(
                name: QNotificationKey.activityApplyChange.name,
                object: ["activityId": self.activityId,
                         "isApplied": false])
            
        }
    }
    
    /// 已使用
    private func qrcodeVerification() {
        // 刷新报名信息View
        appliedInfoModal.verifyStatus = .verify
        infoView.appliedInfoModal = appliedInfoModal
        cancelApplyButton.isHidden = true
        shareButton.isHidden = true
    }
    
    /// 刷新二维码定时器
    private func refreshQrCode() {
        timerDisposable?.dispose()
        let timer = Observable<Int>.timer(
            RxTimeInterval.seconds(timePeriod), period: RxTimeInterval.seconds(timePeriod),
            scheduler: MainScheduler.instance)
        timerDisposable = timer.subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            self.viewModal.refreshQrCode(activityId: self.activityId) { code in
                self.errorCodeAction(code: code)
            }
        })
    }
    
    /// 取消报名
    @objc private func cancelClick() {
        Tracker.track(event: SysAnalyticsCulturalActivitiesEventName.xxfactivity_result_cancel.rawValue)
        let alertView = CommonAlertView(title: "是否确认取消报名？", message: nil)
        let cancelAction = CommonAlertAction(
            title: "是",
            attributes: [.foregroundColor: UIColor.x7A7A7A],
            handler: { [weak self] in
                self?.cancelApplyAction()
            })
        let confirmAction = CommonAlertAction(
            title: "否",
            attributes: [.foregroundColor: UIColor.adapterColor("#1B8649")], handler: nil)
        alertView.actions = [cancelAction, confirmAction]
        alertView.show()
    }
    
    /// 分享二维码
    @objc private func shareClick() {
        Tracker.track(event: SysAnalyticsCulturalActivitiesEventName.xxfactivity_result_share.rawValue)
        func showShareView(_ shareModel: ShareModel) {
            if shareModel.activityImage == nil {
                return
            }
            ImageShareActionView.initWithStyle(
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
        if let shareModel = shareModel{
            showShareView(shareModel)
        } else {
            self.view.si.addHud()
            culturalViewModal.fetchActivityShareInfo(activityId: activityId).subscribe(onNext: {[weak self] _ in
                guard let self = self else { return }
                self.view.si.dismissHud()
                guard let shareModel = self.culturalViewModal.culturalShareRelay.value else { return }
                showShareView(shareModel)
            }).disposed(by: rx.disposeBag)
        }
    }
    
    /// 更新底部分享 || 取消
    private func updateBottomBtn(isMuti: Bool) {
        if isMuti {
            shareButton.isHidden = false
            cancelApplyButton.isHidden = false
            cancelApplyButton.snp.remakeConstraints { make in
                make.bottom.equalTo(-QHeightBottom - 8)
                make.left.equalTo(infoLeftMargin)
                make.height.equalTo(40)
            }
            shareButton.snp.remakeConstraints { make in
                make.height.width.bottom.equalTo(cancelApplyButton)
                make.right.equalTo(-infoLeftMargin)
                make.left.equalTo(cancelApplyButton.snp.right).offset(12)
            }
        } else {
            shareButton.isHidden = false
            cancelApplyButton.isHidden = true
            shareButton.snp.remakeConstraints { make in
                make.bottom.equalTo(-QHeightBottom - 8)
                make.left.equalTo(infoLeftMargin)
                make.height.equalTo(40)
                make.right.equalTo(-infoLeftMargin)
            }
        }
    }
    
    /// 入场须知
    private func updateNoticeLabel() {
        self.scrollContentView.addSubview(self.noticeLabel)
        self.scrollContentView.addSubview(self.noticeLabelTip)
        self.noticeLabel.text = appliedInfoModal.entryInstructions
        
        let bottomMargin: CGFloat = bottomCoverView.isHidden == false ? -62.sfit : -8.sfit
        
        if appliedInfoModal.entryInstructions.count > 0 {
            self.noticeLabel.isHidden = false
            self.noticeLabelTip.isHidden = false
            
            noticeLabelTip.snp.remakeConstraints { make in
                make.top.equalTo(infoView.snp.bottom).offset(16)
                make.left.right.equalTo(infoView)
            }
            
            noticeLabel.snp.remakeConstraints { make in
                make.top.equalTo(self.noticeLabelTip.snp.bottom).offset(SpacingMacro.spacing_xs)
                make.left.right.equalTo(noticeLabelTip)
                make.bottom.equalTo(scrollContentView).offset(bottomMargin)
            }
            
        } else {
            self.noticeLabel.isHidden = true
            self.noticeLabelTip.isHidden = true
            
            noticeLabel.snp.remakeConstraints { make in
                make.top.equalTo(infoView.snp.bottom)
                make.left.right.equalTo(noticeLabelTip)
                make.bottom.equalTo(scrollContentView).offset(bottomMargin)
            }
            
        }
        
    }
    
    /// 重置数据
    private func resetUIData() {
        scrollContentView.showsVerticalScrollIndicator = false
        scrollContentView.addSubview(infoView)
        infoView.snp.remakeConstraints { make in
            make.left.equalTo(infoLeftMargin)
            make.right.equalTo(-infoLeftMargin)
            make.top.equalTo(16.sfit)
            make.height.equalTo(infoVerifyH)
            make.width.equalTo(QWidthScreen - infoLeftMargin * 2)
        }
        infoView.layoutIfNeeded()
        titleButton.isHidden = true
        entryTimeLabel.isHidden = true
        seatTicketLabel.isHidden = true
        bottomCoverView.isHidden = true
        ///赋值infoView
        infoView.appliedInfoModal = appliedInfoModal
    }
    
    /// 数据返回刷新UI
    private func layoutView() {
        // 活动已经删除或者已经下架
        if appliedInfoModal.publishStatus == .delete {// 活动已经删除
            errorCodeAction(code: .culturalLost)
            return
        } else if appliedInfoModal.publishStatus == .cancelRelease {
            errorCodeAction(code: .culturalCancelRelease)
            return
        }
        
        if appliedInfoModal.activityStatus == .end {  // 活动已经结束
            errorCodeAction(code: .culturalOver)
            return
        }
        ///重置数据
        self.resetUIData()
        
        if appliedInfoModal.verifyStatus == .notVerify {
            titleButton.isHidden = false
            entryTimeLabel.isHidden = false
            titleButton.titleForNormal = "报名成功"
            titleButton.imageForNormal = R.image.applied_info_success()?.withTintColor(.color_line_brand_primary, renderingMode: .alwaysOriginal)
            // 1分钟刷新二维码一次
            refreshQrCode()
            
            // 未核销 轮询获取二维码对应信息核销状态
            self.pollingRefreshCodeStatus()
        } else {
            return
        }
        
        // 是否是坐票
        if appliedInfoModal.seatType == .normal {
            self.seatTicketLabel.text = ""
            // 未核销
            infoView.snp.remakeConstraints { make in
                make.left.equalTo(infoLeftMargin)
                make.right.equalTo(-infoLeftMargin)
                make.top.equalTo(entryTimeLabel.snp.bottom).offset(16.sfit)
                make.height.equalTo(infoNotVerifyH)
                make.width.equalTo(QWidthScreen - infoLeftMargin * 2)
            }
        } else {
            seatTicketLabel.isHidden = false
            self.seatTicketLabel.text = "请在活动开始前15分钟到场，过期作废"
            
            // 未核销
            infoView.snp.remakeConstraints { make in
                make.left.equalTo(infoLeftMargin)
                make.right.equalTo(-infoLeftMargin)
                make.top.equalTo(seatTicketLabel.snp.bottom).offset(16.sfit)
                make.height.equalTo(infoNotVerifyH)
                make.width.equalTo(QWidthScreen - infoLeftMargin * 2)
            }
        }
        bottomCoverView.isHidden = false
        if appliedInfoModal.verifyStatus == .notVerify {  // 已完成状态可以取消
            
            updateBottomBtn(isMuti: appliedInfoModal.enableCancelApply)
            
        } else {  // 已核销状态只能分享
            updateBottomBtn(isMuti: false)
        }
        
    }
    
    private let bottomCoverH: CGFloat = QHeightBottom + 8 + 40 + 8
    
    private let infoLeftMargin: CGFloat = 24.0
    
    private var timerDisposable: Disposable?
    
    private lazy var shareKit = ImageViewShareKit().then { kit in
        kit.shareViewStyle = .activityCardShareChannel
    }
    
    /// 当场活动id
    var activityId: String = ""
    
    /// 活动详情页，报名成功后会返回(如果有值，点击活动的时候就返回，如果没值，则跳转)
    weak var culturalActivityVc: CulturalActivityDetailVC?
    
    private var viewModal: AppliedInfoViewModel = AppliedInfoViewModel()
    var appliedInfoModal: AppliedInfoModel = AppliedInfoModel()
    
    /// 活动详情ViewModal用于分享
    let culturalViewModal = CulturalActivityDetailViewModel()
    
    /// 背景
    let backImageView = UIImageView().then { imageView in
        imageView.frame = CGRect(x: 0, y: 0, width: QWidthScreen, height: 575 / 390 * QWidthScreen)
        imageView.image = R.image.applied_info_backImage()
    }
    
    /// 标题View
    lazy var titleButton = UIButton().then { button in
        var title: String = ""
        button.isUserInteractionEnabled = false
        button.qk.setProperty(font: .xMedium(18.sfit), title: title, fontColor: .black)
    }
    
    /// 入场时间提示label
    lazy var entryTimeLabel = UILabel().then { label in
        label.qk.setProperty(font: UIFont.font_body_02_400(), title: "", fontColor: UIColor.color_text_icon_black_1)
        label.text = "请在活动开始前15分到场，过期作废"
        label.isHidden = true
    }
    
    /// 报名详情View
    let infoView = AppliedInfoView()
    
    /// 当坐票时显示
    lazy var seatTicketLabel = UILabel().then { label in
        label.qk.setProperty(font: .xMedium(12.sfit), title: "", fontColor: .x333333)
    }
    
    /// 入场须知
    let noticeLabel = UILabel().then { label in
        label.qk.setProperty(font: UIFont.font_body_03_400(), title: "", fontColor: UIColor.color_text_icon_black_4)
        label.numberOfLines = 0
        label.lineBreakMode = .byCharWrapping
    }
    
    let noticeLabelTip = UILabel().then { label in
        label.qk.setProperty(font: UIFont.font_title_05_500(), title: "入场须知", fontColor: UIColor.color_text_icon_black_1)
        label.lineBreakMode = .byCharWrapping
    }
    
    /// 取消报名按钮
    lazy var cancelApplyButton = SIOutlineButton(type: .gray, size: .M, block: true).then { outGrayBlock in
        outGrayBlock.setTitle("取消报名", .normal)
        outGrayBlock.addTarget(self, action: #selector(cancelClick), for: .touchUpInside)
    }
    
    /// 分享按钮
    lazy var shareButton = SIBoxButton(type: .solid, size: .L, block: true).then { boxBlock in
        boxBlock.setTitle("分享一下", .normal)
        boxBlock.addTarget(self, action: #selector(shareClick), for: .touchUpInside)
    }
    
    /// 底部遮罩
    lazy var bottomCoverView = UIView().then { view in
        view.backgroundColor = .white
        view.isHidden = true
    }
    
    /// 适配短屏，内容可以滚动
    let scrollContentView = UIScrollView(frame: CGRect(x: 0, y: NavBarHeight, width: QWidthScreen, height: QHeightScreen - NavBarHeight))
    
    override var preferredStatusBarStyle: UIStatusBarStyle {
        return .default
    }
    
    deinit {
        self.timerDisposable?.dispose()
    }
}

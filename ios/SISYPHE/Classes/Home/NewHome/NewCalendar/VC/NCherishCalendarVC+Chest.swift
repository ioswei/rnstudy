//
//  NCherishCalendarVC+Chest.swift
//  SISYPHE
//
//  Created by sy.best on 2023/12/8.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import class RxSwift.MainScheduler
import typealias RxSwift.RxTimeInterval
import protocol RxSwift.ReactiveCompatible
import class SiSYPHEBase.DebugLogTool
import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QHeightScreen

import Foundation
import Lottie


let kChestMainViewTag = 100058
let kOpenChestCoverViewTag = 100059

extension NCherishCalendarVC: UIPageViewControllerDataSource {
    
    // 返回页面个数
    func presentationCount(for pageViewController: UIPageViewController) -> Int {
        return allViewControllers.count
    }

    // 获取前一个页面
    func pageViewController(_ pageViewController: UIPageViewController, viewControllerBefore viewController: UIViewController) -> UIViewController? {
        // 获取当前页面的索引
        guard let index = allViewControllers.firstIndex(of: viewController as? NCCalendarMainVC ?? NCCalendarMainVC()) else { return nil }
        // 前一个页面
        let preIndex = index - 1
        // 如果在第一页向右滑动则滚动到最后一页
        if preIndex < 0 {
            return nil
        }
        currentMainIndex = preIndex
        //刷新数据
        updateDateListRequest(index: preIndex)
        // 判断当前索引是否大于0且少于总索引个数
        guard preIndex >= 0, allViewControllers.count > preIndex else { return nil }
        return allViewControllers[preIndex]
    }

    // 获取后一个页面
    func pageViewController(_ pageViewController: UIPageViewController, viewControllerAfter viewController: UIViewController) -> UIViewController? {
        // 获取当前页面的索引
        guard let index = allViewControllers.firstIndex(of: viewController as? NCCalendarMainVC ?? NCCalendarMainVC()) else { return nil }
        // 前一个页面
        let nextIndex = index + 1
        //刷新数据
        updateDateListRequest(index: nextIndex)
        if allViewControllers.count <= nextIndex {
            return nil
        }
        currentMainIndex = nextIndex
        // 判断当前索引是否大于0且少于总索引个数
        return allViewControllers[nextIndex]
    }
    
    ///判断是否更新数据
    func updateDateListRequest(index: Int) {
        if self.dateList.count > 10 && self.selectDate == nil {
            if index < 5 && self.lastDataSource == nil {
                self.fetchDatgaAttribute = .last
                self.fetchData(date: self.dateList.first!.currentDate)
            } else if index > self.dateList.count - 5 && self.nextDataSource == nil {
                self.fetchDatgaAttribute = .next
                self.fetchData(date: self.dateList.last!.currentDate)
            }
        }
    }
    
    ///判断是否当天首次进入
    func checkNowDayFirstOpen() {
        let dayDate = QSign.shared.getSystemTime()
        let firstOpen = QData.cache.bool(forKey: "\(dayDate.si.stringIOS15_4(withFormat: "yyyy/MM/dd"))open")
        if firstOpen {
            ///未显示标准
            viewModel.recordFirstAnimat.accept(false)
        } else {
            QData.cache.set(value: true, forKey: "\(dayDate.si.stringIOS15_4(withFormat: "yyyy/MM/dd"))open")
        }
    }
    
}


extension NCherishCalendarVC: UIPageViewControllerDelegate {
    
    func pageViewController(_ pageViewController: UIPageViewController, willTransitionTo pendingViewControllers: [UIViewController]) {
        //开始动画
        if !guideLottieView.isHidden {
            guideLottieView.stop()
        }
        if !guideGifView.isHidden {
            guideGifView.stopAnimate()
        }
        if currentMainVC.dataModel.hasEffectConfig {
            currentMainVC.stopGuideAnimate()
        }
    }
    
    func pageViewController(_ pageViewController: UIPageViewController, didFinishAnimating finished: Bool, previousViewControllers: [UIViewController], transitionCompleted completed: Bool) {
        ///获取当前 日期数据 - 动画完成
        if completed && finished {
            currentMainVC = getCurrentMainVC()
            let dataModel = currentMainVC.dataModel
            ///更新评论小条
            minTopHeader.questionLalbel.text = dataModel.ask
            ///更新反馈条
            faceBackView.setupData(model: dataModel)
            ///更新今日按钮
            updateTodayButtonState(date: dataModel.currentDate)
            /// 不显示反馈 - 需要更改 评论列表距上 间距
            bottomSheet.updateSheetMinHeight(height: QHeightScreen - NavBarHeight - 8 - (dataModel.hasShowFeedback ? 38 : 24) - mainHeight)
            ///update UI
            guard let animateVC = previousViewControllers.first as? NCCalendarMainVC else { return }
            //移除特殊日期动效
            animateVC.guideLottieView.isHidden = true
            animateVC.guideGifView.isHidden = true
            updateBottomSheetFrame(animateVC: animateVC)
        }
        
    }
    
    /// 获取当前阅历主页
    /// - Returns: 阅历主页
    func getCurrentMainVC() -> NCCalendarMainVC {
        guard currentMainIndex >= 0, allViewControllers.count > currentMainIndex else {
            if currentMainIndex >= allViewControllers.count {
                return allViewControllers.last ?? NCCalendarMainVC()
            }
            return allViewControllers.first ?? NCCalendarMainVC()
        }
        return allViewControllers[currentMainIndex]
    }
   
}

extension NCherishCalendarVC {
    
    //MARK: - 当前主页更新
    func updateCurrentMain() {
        viewModel.calendarGuideDelay.accept(-1)
        if !currentMainVC.isTomorrow {
            calendarSelectorView.selectDate = currentMainVC.dataModel.currentDate
            (bottomSheet.contentView as? NCCalendarCommentView)?.refTuple = (currentMainVC.dataModel.refId, 2)
            if !isErrorShow {
                ///不显示 有4弹窗
                currentMainVC.playCurrentDateLottie()
            }
            //判断是否为今天 显示隐藏小精灵
            if !Calendar.current.isDate(QSign.shared.getSystemTime(), inSameDayAs: currentMainVC.dataModel.currentDate) {
                cancelPlayGuide()
            }
            shareButton.isEnabled = true
            ///更新底部评论
            if !currentMainVC.dataModel.commentInputBoxGuide.isEmpty {
                ///评论输入框place
                bottomSheet.inputBoxView.placeHolderString = currentMainVC.dataModel.commentInputBoxGuide
            } else {
                bottomSheet.inputBoxView.placeHolderString = "说下你的想法吧"
            }
        } else {
            shareButton.isEnabled = false
            cancelPlayGuide()
        }
        
    }
    
    
    ///开宝箱领奖励
    @objc func openShowChestView(_ noti: Notification) {
        guideLottieView.isHidden = true
        guideGifView.isHidden = true
        guard let userInfo = noti.userInfo as? [String: String], let activityId = userInfo["activityId"] else { return }
        if !viewModel.calendarGuideModel.value.canApply {
            return
        }
        chestViewModel.activityId.accept(activityId)
        
        let chestContenView = UIView()
        chestContenView.tag = kChestMainViewTag
        chestContenView.backgroundColor = .clear
        view.addSubview(chestContenView)
        chestContenView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        
        /// 宝箱
        let chestView = NCCalendarChestView(type: calendarType)
        chestContenView.addSubview(chestView)
        if calendarType == .norm {
            ///标准
            let normView = currentMainVC.normView
            let rect = normView.convert(normView.frame, to: view)
            chestView.snp.makeConstraints { make in
                make.left.equalToSuperview().offset(rect.minX)
                make.top.equalToSuperview().offset(rect.minY)
                make.size.equalTo(CGSize(width: rect.width, height: 330.fit))
            }
        } else {
            ///龙版
            chestView.updateSnpZod()
            let rect = currentMainVC.view.convert(currentMainVC.view.frame, to: view)
            chestView.snp.makeConstraints { make in
                make.left.equalToSuperview().offset(rect.minX + 21.fit)
                make.top.equalToSuperview().offset(rect.minY + 33.fit)
                make.size.equalTo(CGSize(width: rect.width - 42.fit, height: 282.fit))
            }
        }
        chestView.prepareToAniamte()
        
        ///开宝箱
        chestView.openButton.rx.tap.throttle(RxTimeInterval.seconds(1), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] (_) in
            guard let `self` = self else { return }
            if QLink.hasJumpLogin() {
                self.receiveTreasureChestBenefitsRequest(acId: self.chestViewModel.activityId.value, anite:chestView)
                chestView.playLottieProgress { [weak self] in
                    guard let `self` = self else { return }
                    self.chestViewModel.openChestRealy.accept(true)
                }
            }
        }).disposed(by: rx.disposeBag)
       
        chestContenView.rx.tapGesture().when(.recognized).throttle(RxTimeInterval.seconds(1), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self]  _ in
            guard let `self` = self else { return }
            UIView.animate(withDuration: 0.3) {
                chestView.transform = CGAffineTransform(scaleX: 0.1, y: 0.1)
                chestView.alpha = 0
            } completion: { finish in
                chestContenView.removeFromSuperview()
                self.toggleCalendarPanGestureEnable(enable: true)
            }
        }).disposed(by: rx.disposeBag)
        
        ///开箱动画完成
        chestViewModel.openChestRealy.asDriver().skip(1).drive(onNext: { [weak self] (model) in
            guard let `self` = self else { return }
            if self.viewModel.calendarGuideModel.value.canApply && (self.chestViewModel.couponModelRealy.value.rewardType != .none) {
                self.showOpenChestGift()
            }
        }).disposed(by: rx.disposeBag)
        
    }
    
    ///领取宝箱
    private func receiveTreasureChestBenefitsRequest(acId: String, anite: NCCalendarChestView) {
        chestViewModel.fetchActivateBenefits(activityId: acId, calendarType: chestViewModel.currentCalendarRealy.value) {
            if self.chestViewModel.openChestRealy.value {
                self.showOpenChestGift()
            }
        } fail: {
            self.view.viewWithTag(kChestMainViewTag)?.removeFromSuperview()
            self.toggleCalendarPanGestureEnable(enable: true)
        } compete: {
//            anite.updateLottiePause()
        }
        
    }
    
    /// 弹出宝箱奖励
    func showOpenChestGift() {
        let model = chestViewModel.couponModelRealy.value
        model.fromType = .main
        CalendarCouponAlertView().show(model: model) {
            self.view.viewWithTag(kChestMainViewTag)?.removeFromSuperview()
            self.toggleCalendarPanGestureEnable(enable: true)
            DispatchQueue.main.asyncAfter(deadline: .now() + 0.1) {
                self.giftButton.breathBounce()
            }
        }
        ///领取后更改本地状态
        let oldModel = self.viewModel.calendarGuideModel.value
        oldModel.canApply = false
        viewModel.calendarGuideModel.accept(oldModel)
        currentMainVC.activityModel = oldModel
    }
    
    ///处理评论位置 最小高度
    func updateBottomSheetFrame(animateVC: NCCalendarMainVC) {
        ///如果是明天见
        if currentMainVC.isTomorrow  {
            todayButton.isHidden = false
            resertBottomSheetSnp(show: false)
        } else {
            if animateVC.isTomorrow {
                resertBottomSheetSnp(show: true)
            }
        }
    }
    
    ///复原/隐藏bottomsheet
    func resertBottomSheetSnp(show: Bool) {
        UIView.animate(withDuration: 0.3) {
            self.bottomSheet.snp.updateConstraints { make in
                make.top.equalToSuperview().offset((show ? 0 : NCCalendarCommentSheetView.sheetMinHeight+50.fit))
            }
            self.progressLabel.snp.updateConstraints { make in
                make.top.equalTo(self.mainPagingView.snp.bottom).offset((show ? 38 : 24))
            }
            self.view.layoutIfNeeded()
        }
    }
    
    ///播放小精灵
    @objc func playGuideLottieLittle() {
        if Calendar.current.isDate(QSign.shared.getSystemTime(), inSameDayAs: currentMainVC.dataModel.currentDate) {
            viewModel.calendarGuideDelay.accept(viewModel.calendarGuideModel.value.guideConfig.guideEffectDelay)
            if viewModel.calendarGuideDelay.value > 0 {
                /// 如果有延迟 ，开启倒计时
                viewModel.calendarGuideUpdateCountdown()
            }
        }
    }
    
    ///关闭小精灵
    func cancelPlayGuide() {
        ///取消倒计时
//        viewModel.countdownTimer.suspend()
        ///隐藏
        if viewModel.calendarGuideModel.value.guideConfig.effectFileType == 1 {
            guideGifView.stopAnimate()
        } else {
            guideLottieView.stop()
        }
    }
    
    //MARK: - 龙字点击
    @objc func dragClickPressedNoti(_ noti: Notification) {

        let redId = noti.object as? String
        let dataModel = currentMainVC.dataModel
        if redId != dataModel.refId {
            //TODO: - 应该找到为什么会执行两次
            return
        }
        let today =  Calendar.current.isDate(QSign.shared.getSystemTime(), inSameDayAs: self.currentMainVC.dataModel.currentDate)
        let isLitUp = dataModel.isLitUp
        let calendarDate = dataModel.shareCalendarDate ?? ""
        if SiSYPHEAuth.isSignIn { //已登录
            if isLitUp {//已点亮
                chestViewModel.findCalendarDragon(calendarDate: calendarDate, sucess: nil)
            } else {//未点亮
                if today{
                    chestViewModel.litUpDragon()
                } else {
                    chestViewModel.noLightFindCalendarDragon(calendarDate: calendarDate)
                }
                
            }
        } else {
            chestViewModel.noLightFindCalendarDragon(calendarDate: calendarDate)
        }
        
    }
    
    func showDragImage() {
        ///显示龙字
        if calendarType == .norm {
            currentMainVC.normView.bottomView.dragImgView.isHidden = false
        } else {
            currentMainVC.zodView.bottomView.dragImgView.isHidden = false
        }
        
    }
    
    ///点亮当前龙字
    @objc func updateDragLight() {
        
        if Date.shouldExecuteNewLogic() {
            if Calendar.current.isDate(QSign.shared.getSystemTime(), inSameDayAs: currentMainVC.dataModel.currentDate) {
                currentMainVC.dataModel.isLitUp = true
                currentMainVC.normView.bottomView.signImgView.image = R.image.nc_sign_click()
                currentMainVC.normView.bottomView.signImgView.isHidden = false
                currentMainVC.normView.bottomView.dragImgView.isHidden = true
            }
        } else {
            currentMainVC.dataModel.isLitUp = true
            currentMainVC.normView.bottomView.dragImgView.alpha = 1
            currentMainVC.zodView.bottomView.dragImgView.alpha = 1
        }
        
    }
    
    ///正在开启宝箱，取消翻页
    @objc func isOpenChestCancelPan(_ noti: NSNotification) {
        let enable = noti.object as? Bool ?? true
        toggleCalendarPanGestureEnable(enable: enable)
    }
    
    ///切换翻书手势状态
    func toggleCalendarPanGestureEnable(enable: Bool) {
        if !enable {
            let coverView = UIView()
            coverView.tag = kOpenChestCoverViewTag
            coverView.backgroundColor = .clear
            view.addSubview(coverView)
            coverView.snp.makeConstraints { make in
                make.edges.equalToSuperview()
            }
        } else {
            self.view.viewWithTag(kOpenChestCoverViewTag)?.removeFromSuperview()
        }
        
        mainViewVC.gestureRecognizers.forEach { gesture in
            if gesture is UIPanGestureRecognizer {
                gesture.isEnabled = enable
            }
        }
    }
    
    ///设置动画
    func setupGuideAnimation() {
        if viewModel.calendarGuideModel.value.guideConfig.effectFileType == 1 {
            ///gif
            guideGifView.loadImageUrl = viewModel.calendarGuideModel.value.guideConfig.effectFileUrl
        } else {
            ///lottie
            if let documentsDirectory = FileManager.default.urls(for: .documentDirectory, in: .userDomainMask).first {
                let destinationURL = documentsDirectory.appendingPathComponent("\(viewModel.calendarGuideModel.value.guideConfig.effectFileName)")
                guideLottieView.imageProvider = MyCustomImageProvider(imageProviderDictionary: ["file":"\(viewModel.calendarGuideModel.value.guideConfig.effectFileName)","imgPath":"\(viewModel.calendarGuideModel.value.guideConfig.effectFileName)"], baseImageProvider: guideLottieView.imageProvider)
                guideLottieView.animation = LottieAnimation.filepath("\(destinationURL.path)/\(viewModel.calendarGuideModel.value.guideConfig.effectFileName).json")
            }
        }
    }
    
    ///播放lottie小精灵
    func playLottieGuide() {
        guideLottieView.isHidden = self.viewModel.calendarGuideDelay.value != 0
        if !guideLottieView.isHidden {
            QDownProvider.instance.downLoadFinishBlock = { [weak self] fileName in
                guard let `self` = self else { return }
                if fileName == "\(self.viewModel.calendarGuideModel.value.guideConfig.effectFileName)" && Calendar.current.isDate(QSign.shared.getSystemTime(), inSameDayAs: self.currentMainVC.dataModel.currentDate) && !self.currentMainVC.isTomorrow {
                    self.setupGuideAnimation()
                    ///当前天
                    self.guideLottieView.play { [weak self] completed in
                        guard let `self` = self else { return }
                        self.guideLottieView.isHidden = true
                    }
                }
            }
            
            if !viewModel.calendarGuideModel.value.guideConfig.effectFileUrl.isEmpty {
                QDownProvider.instance.startDownloadZipUrl(url: viewModel.calendarGuideModel.value.guideConfig.effectFileUrl, fileName: viewModel.calendarGuideModel.value.guideConfig.effectFileName)
            }
            self.currentMainVC.updateAnimate()
        }
    }
    
    ///播放gif小精灵
    func playGifGuide() {
        guideGifView.isHidden = self.viewModel.calendarGuideDelay.value != 0
        if !guideGifView.isHidden {
            if guideGifView.isPlaying {
                return
            }
            guideGifView.loadImageUrl = viewModel.calendarGuideModel.value.guideConfig.effectFileUrl
            guideGifView.playLoadImageUrl(true) { [weak self] _ in
                guard let `self` = self else { return }
                self.guideGifView.isHidden = true
            }
            currentMainVC.updateAnimate()
        }
    }
    
}

class MyCustomImageProvider: AnimationImageProvider {
 
    let baseImageProvider: AnimationImageProvider?
    let imageProviderDictionary: [String: String]
    
    init(imageProviderDictionary: [String: String], baseImageProvider: AnimationImageProvider?) {
        self.imageProviderDictionary = imageProviderDictionary
        self.baseImageProvider = baseImageProvider
    }
    
    func imageForAsset(asset: ImageAsset) -> CGImage? {
        DebugLogTool.sprint("aaaaaaaa:\(asset.id)")
        let documentsDirectory = FileManager.default.urls(for: .documentDirectory, in: .userDomainMask).first
        let destinationURL = documentsDirectory?.appendingPathComponent("\(imageProviderDictionary["file"] ?? "unzippedFolder")")
        let image = UIImage(contentsOfFile: "\(destinationURL?.path ?? "")/\(imageProviderDictionary["imgPath"] ?? "")/\(self.getImageName(assId: asset.id, imgName: imageProviderDictionary["img"])).png")
        return image?.cgImage
    }
    
    func getImageName(assId: String, imgName: String?) -> String{
        guard let name = imgName else {
            let id = assId.components(separatedBy: "_").last ?? "0"
            return "img_\(id)"
        }
        return name
    }
    
}

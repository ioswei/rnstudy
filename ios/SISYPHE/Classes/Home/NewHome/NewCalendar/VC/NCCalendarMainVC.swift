//
//  NCCalendarMainVC.swift
//  SISYPHE
//
//  Created by sy.best on 2023/11/28.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QNotification
import UIKit
import Lottie
import AVFoundation


class NCCalendarMainVC: UIViewController {
    
    /// 点击后
    var openShowChestBlock: ((Int) -> Void)?
    
    /// 数据
    var dataModel: FocusConfigCalendarModel = FocusConfigCalendarModel() {
        didSet{
            normView.dataModel = dataModel
            zodView.dataModel = dataModel
            minMainView.updateDayData(type: calendarType, day: dataModel.showCardDayStr, month: dataModel.mouthChineseStr, special: (dataModel.weekDayEnStr == "SAT" || dataModel.weekDayEnStr == "SUN"))
            setupGuideAnimation()
        }
    }
    
    ///活动
    var activityModel: NCCActivityStatusModel = NCCActivityStatusModel() {
        didSet{
            
            ///需要判断活动周期
            if Calendar.current.isDate(QSign.shared.getSystemTime(), inSameDayAs: dataModel.currentDate) {
                normView.setupClickAllView()
                zodView.setupClickAllView()
            }
            
        }
    }
    
    /// 是否为明天
    var isTomorrow: Bool = false {
        didSet{
            normView.isHidden = true
            zodView.isHidden = true
            normTowmorrowView.isHidden = calendarType != .norm
            zodTowmorrowView.isHidden = calendarType == .norm
        }
    }
    
    /// 阅历类型
    var calendarType: NCCalendarType = .norm {
        didSet{
            if isTomorrow {
                normTowmorrowView.isHidden = calendarType != .norm
                zodTowmorrowView.isHidden = calendarType == .norm
            } else {
                normTowmorrowView.isHidden = true
                zodTowmorrowView.isHidden = true
                normView.isHidden = calendarType != .norm
                zodView.isHidden = calendarType == .norm
                minMainView.updateDayData(type: calendarType, day: dataModel.showCardDayStr, month: dataModel.mouthChineseStr, special: ( dataModel.weekDayEnStr == "SAT" || dataModel.weekDayEnStr == "SUN"))
                clearAllAnimate()
//                updateAnimate()
            }
        }
    }
    
    ///特殊日期
    lazy var guideLottieView = LottieAnimationView().then { view in
        view.contentMode = .scaleAspectFit
        view.loopMode = .playOnce
        view.isHidden = true
    }
    
    ///特殊日期GIF
    lazy var guideGifView = IndexAnimatedImageView().then { imgView in
        imgView.isHidden = true
        imgView.contentMode = .scaleAspectFit
        imgView.backgroundColor = .clear
    }
    
    /// 阅历主界面 - 标准
    lazy var normView = NCCalendarNormView().then { view in
        view.isHidden = true
        view.backgroundColor = .clear
    }
    
    /// 阅历主界面 - 标准 - 明天
    lazy var normTowmorrowView = NCCalendarNormTowmorrowView().then { view in
        view.isHidden = false
        view.backgroundColor = .clear
    }
    
    /// 阅历主界面 - 生肖
    lazy var zodView = NCCalendarZodiacView().then { view in
        view.isHidden = true
        view.si.boderColor(.x333333, boderWidth: 0.5)
        view.backgroundColor = .clear
    }
    
    /// 阅历主界面 - 生肖 - 明天
    lazy var zodTowmorrowView = NCCalendarZodiacTowmorrowView().then { view in
        view.isHidden = true
        view.si.boderColor(.x333333, boderWidth: 0.5)
        view.backgroundColor = .clear
    }
    
    /// 评论展开时显示的小界面
    lazy var minMainView = NCCalendarMainMinView().then { view in
        view.alpha = 0
    }
    
    /// 是否已经点击开启
    var isOpen: Bool = false
    
    /// 数据请求
    lazy var viewModel = CherishCalendarViewModel()
    
    /// 是否有活动
    var haveActivity: Bool = false
    
    /// 背景图片
    lazy var bgImgView = UIImageView(ossImageName: "nc_main_bg").then { imgView in
        imgView.contentMode = .scaleAspectFill
    }
    
    override func viewDidLoad() {
        super.viewDidLoad()
        view.backgroundColor = .white
        viewLayout()
        bind()
        view.bringSubviewToFront(minMainView)
    }
    
    private func viewLayout() {
        view.addSubview(bgImgView)
        bgImgView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        
        view.addSubviews([normView, normTowmorrowView, zodView, zodTowmorrowView, minMainView])
        normView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        
        normTowmorrowView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        
        zodView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets(top: 32.fit, left: 20.fit, bottom: 32.fit, right: 20.fit))
        }
        
        zodTowmorrowView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets(top: 32.fit, left: 20.fit, bottom: 32.fit, right: 20.fit))
        }
        
        minMainView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        
        view.addSubview(guideLottieView)
        guideLottieView.snp.makeConstraints { make in
            make.left.top.right.equalToSuperview()
            make.height.equalTo(guideLottieView.snp.width).multipliedBy(343.0/375.0)
        }
        
        view.addSubview(guideGifView)
        guideGifView.snp.makeConstraints { make in
            make.left.top.right.equalToSuperview()
            make.height.equalTo(guideGifView.snp.width).multipliedBy(343.0/375.0)
        }
        
    }
    
    private func bind() {
        ///区域点击
        normView.clickAreaBlock = { [weak self] area in
            guard let `self` = self else { return }
            if self.haveActivity {
                self.startFastClickAnimate(area: area)
            }
        }
        
        zodView.clickAreaBlock = { [weak self] area in
            guard let `self` = self else { return }
            if self.haveActivity {
                self.startFastClickAnimate(area: area)
            }
        }
        
    }
    
    /// 活动区域点击
    /// - Parameter area: 区域
    public func startFastClickAnimate(area: Int) {
        //判断下活动状态-领取后
        if !activityModel.canApply || isOpen {
            return
        }
        if area == activityModel.clickConfig.triggerArea {
//            self.clearAllAnimate()
            QNotification.post(name: QNotificationKey.CalendarOpenChestCancelPanNoti.name, object: false)
            isOpen = true
            startAniamte(area, true)
            DispatchQueue.main.asyncAfter(deadline: .now() + 0.8) {
                self.openShowChestView(area: area)
            }
        } else {
            failAniamte(area: area)
        }
    }
    
    public func updateMinHidden(hidden: Bool) {
        if self.minMainView.alpha == 0 && hidden || self.minMainView.alpha == 1 && !hidden {
            return
        }
        UIView.animate(withDuration: 0.1) {
            self.minMainView.alpha = hidden ? 0 : 1
        }
        if !hidden {
            normView.isHidden = true
            zodView.isHidden = true
        } else {
            normView.isHidden = calendarType != .norm
            zodView.isHidden = calendarType == .norm
        }
    }
    
    private func openShowChestView(area: Int) {
        viewModel.calenderCheckRegion(area: area) { [weak self] activityId in
            guard let `self` = self else { return }
            self.clearAllAnimate()
            self.isOpen = false
            //TODO: - 没有活动 未处理
            QNotification.post(name: QNotificationKey.CalendarOpenChestNoti.name, object: nil, userInfo: ["activityId": activityId])
        } fail: {
            self.isOpen = false
            self.clearAllAnimate()
        }
    }
    
    func updateAnimate() {
        if activityModel.canApply && Calendar.current.isDate(QSign.shared.getSystemTime(), inSameDayAs: dataModel.currentDate) {
            let area = activityModel.clickConfig.triggerArea
            startAniamte(area, false)
            haveActivity = true
        } else {
            haveActivity = false
            clearAllAnimate()
        }
    }
    
    private func startAniamte(_ area: Int, _ fast: Bool) {
        switch area {
        case 1:
            if calendarType == .norm {
                checkAnimateType(aniteView: normView.yearLabel, fast: fast)
            } else {
                checkAnimateType(aniteView: zodView.yearView, fast: fast)
            }
        case 2:
            if calendarType == .norm {
                checkAnimateType(aniteView: normView.weekDateLabel, fast: fast)
            } else {
                checkAnimateType(aniteView: zodView.weekDateLabel, fast: fast)
            }
        case 3:
            if calendarType == .norm {
                checkAnimateType(aniteView: normView.descLabel, fast: fast)
            } else {
                checkAnimateType(aniteView: zodView.descView, fast: fast)
            }
        case 4:
            if calendarType == .norm {
                checkAnimateType(aniteView: normView.dayLabelImgView, fast: fast)
            } else {
                checkAnimateType(aniteView: zodView.dayLabelImgView, fast: fast)
            }
        case 5:
            if calendarType == .norm {
                checkAnimateType(aniteView: normView.questionLabel, fast: fast)
            } else {
                checkAnimateType(aniteView: zodView.questionLabel, fast: fast)
            }
        default: break
        }
    }
    
    private func checkAnimateType(aniteView: UIView, fast: Bool) {
//        aniteView.layer.removeAllAnimations()
        let type = fast ? activityModel.clickConfig.clickEffect : activityModel.clickConfig.clickBeforeEffect
        switch type {
        case 1://呼吸
            aniteView.breath(false)
        case 2://弹跳
            aniteView.sideY(false)
        case 3://抖动
            aniteView.quiver(false)
        case 4://闪烁
            aniteView.aphla(false)
        case 5://快速呼吸
            aniteView.breath(true)
        case 6://快速弹跳
            aniteView.sideY(true)
        case 7://快速抖动
            aniteView.quiver(true)
        case 8://快速闪烁
            aniteView.aphla(true)
        default:
            break
        }
    }
    
    private func failAniamte(area: Int) {
        if activityModel.clickConfig.clickErrorEffect != 9 {
            //无效果
            return
        }
        switch area {
        case 1:
            normView.yearLabel.sideJitter()
            zodView.yearView.sideJitter()
        case 2:
            normView.weekDateLabel.sideJitter()
            zodView.weekDateLabel.sideJitter()
        case 3:
            normView.descLabel.sideJitter()
            zodView.descView.sideJitter()
        case 4:
            normView.dayLabelImgView.sideJitter()
            zodView.dayLabelImgView.sideJitter()
        default:
            normView.questionLabel.sideJitter()
            zodView.questionLabel.sideJitter()
        }
        AudioServicesPlaySystemSound(1519)
    }
    
    /// 清除全部动画
    public func clearAllAnimate() {
        normView.yearLabel.layer.removeAllAnimations()
        zodView.yearView.layer.removeAllAnimations()
        normView.weekDateLabel.layer.removeAllAnimations()
        zodView.weekDateLabel.layer.removeAllAnimations()
        normView.descLabel.layer.removeAllAnimations()
        zodView.descView.layer.removeAllAnimations()
        normView.dayLabelImgView.layer.removeAllAnimations()
        zodView.dayLabelImgView.layer.removeAllAnimations()
        normView.questionLabel.layer.removeAllAnimations()
        zodView.questionLabel.layer.removeAllAnimations()
    }
    
   public func playCurrentDateLottie() {
        if dataModel.hasEffectConfig {
            if dataModel.effectFileType == 1 {
                ///gif
                if guideGifView.isPlaying {
                    return
                }
                guideGifView.isHidden = false
                guideGifView.startAnimate { [weak self] completed in
                    guard let `self` = self else { return }
                    self.guideGifView.isHidden = true
                    
                    if Calendar.current.isDate(QSign.shared.getSystemTime(), inSameDayAs: self.dataModel.currentDate) && completed {
                        QNotification.post(name: QNotificationKey.CalendarDateLottieComepleteNoti.name, object: nil)
                    }
                }
            } else {
                ///lottie
                playDownloadLottie()
            }
        } else {
            guideLottieView.isHidden = true
            guideGifView.isHidden = true
            if Calendar.current.isDate(QSign.shared.getSystemTime(), inSameDayAs: self.dataModel.currentDate) {
                QNotification.post(name: QNotificationKey.CalendarDateLottieComepleteNoti.name, object: nil)
            }
        }
    }
    
    ///设置lottie动画
    func setupGuideAnimation() {
        if dataModel.effectFileType == 1 {///gif
            guideGifView.loadImageUrl = dataModel.effectFileUrl
        } else {
            let jsonName = dataModel.currentDate.string(withFormat: "yyyyMMdd")
            let fileNameDate = "\(jsonName)date"
            if let documentsDirectory = FileManager.default.urls(for: .documentDirectory, in: .userDomainMask).first {
                let destinationURL = documentsDirectory.appendingPathComponent("\(fileNameDate)")
                guideLottieView.imageProvider = MyCustomImageProvider(imageProviderDictionary: ["file":"\(fileNameDate)","imgPath":"\(jsonName)"], baseImageProvider: guideLottieView.imageProvider)
                guideLottieView.animation = LottieAnimation.filepath("\(destinationURL.path)/\(jsonName).json")
            }
        }
    }
    
    ///下载播放lottie
    func playDownloadLottie() {
        guideLottieView.isHidden = false
        if !guideLottieView.isHidden {
            let jsonName = dataModel.currentDate.string(withFormat: "yyyyMMdd")
            let fileNameDate = "\(jsonName)date"
            QDownProvider.instance.downLoadFinishBlock = { [weak self] fileName in
                guard let `self` = self else { return }
                if fileName == fileNameDate {
                    if self.guideLottieView.isAnimationPlaying {
                        return
                    }
                    self.setupGuideAnimation()
                    self.guideLottieView.play { [weak self] completed in
                        guard let `self` = self else { return }
                        self.guideLottieView.isHidden = true
                        
                        if Calendar.current.isDate(QSign.shared.getSystemTime(), inSameDayAs: self.dataModel.currentDate) && completed {
                            QNotification.post(name: QNotificationKey.CalendarDateLottieComepleteNoti.name, object: nil)
                        }
                        
                    }
                }
            }
            
            ///下载特殊日期动效
            QDownProvider.instance.startDownloadZipUrl(url: dataModel.effectFileUrl, fileName: fileNameDate)
            
        }
    }
    
    /// 停止特殊日期动画
    func stopGuideAnimate() {
        if dataModel.effectFileType == 1 {
            ///gif
            guideGifView.stopAnimate()
        } else {
            ///lottie
            guideLottieView.stop()
        }
    }
    
}

///缩到最小时 显示
class NCCalendarMainMinView: UIView {
    
    /// 天
    lazy var dayLabelImgView = UIImageView(image: R.image.nc_zod_1()).then { imgView in
        imgView.contentMode = .scaleAspectFill
    }
        
    /// 月份 星期
    lazy var weekDateLabel = UILabel().then { label in
        label.text = "十月"
        label.textColor = .black
        label.font = .xMedium(68.fit)
        label.textAlignment = .center
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        backgroundColor = .white
        viewLayout()
//        bind()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func viewLayout() {
        addSubviews([weekDateLabel, dayLabelImgView])
        weekDateLabel.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalToSuperview().offset(72.fit)
        }
        
        dayLabelImgView.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalToSuperview().offset(220.fit)
            make.size.equalTo(CGSize(width: 257.fit, height: 200.fit))
        }
        
    }
    
    /// 设置数据
    /// - Parameters:
    ///   - type: 类型
    ///   - day: 天
    ///   - month: 月
    public func updateDayData(type: NCCalendarType, day: String, month: String, special: Bool){
        weekDateLabel.text = month
        if special {
            ///周六、周天  变红
            dayLabelImgView.image = type == .norm ? UIImage(named: "nc_norm_\(day)")?.si.imageWithTintColor(color: .adapterColor("#B93A21")) : UIImage(named: "nc_zod_\(day)")?.si.imageWithTintColor(color: .adapterColor("#B93A21"))
        } else {
            dayLabelImgView.image = type == .norm ? UIImage(named: "nc_norm_\(day)") : UIImage(named: "nc_zod_\(day)")
        }
    }
    
}

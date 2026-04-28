//
//  NCCalendarNormView.swift
//  SISYPHE
//
//  Created by sy.best on 2023/11/27.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
// 阅历标准版

import class RxSwift.MainScheduler
import typealias RxSwift.RxTimeInterval
import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QNotification
import let SiSYPHEBase.QWidthScreen
import SiSYPHEUrlRoutes
import UIKit


/// 标准版
class NCCalendarNormView: UIView {
    
    /// 找宝藏
    var clickAreaBlock: ((Int) -> Void)?
    
    /// 数据模型
    var dataModel: FocusConfigCalendarModel = FocusConfigCalendarModel() {
        didSet{
            weekDateLabel.text = "\(dataModel.mouthChineseStr) \(dataModel.weekDayStr)"
            yearLabel.text = "\(dataModel.chineseEra.prefix(2))年·\(dataModel.lunarCalendar)".map({ "\($0)" }).joined(separator: "\n")
            festLabel.text = "\(dataModel.specialDay)".map({ "\($0)" }).joined(separator: "\n")
            questionLabel.text = dataModel.ask ?? ""
            descLabel.text = "\(dataModel.chatter)".map({ "\($0)" }).joined(separator: "\n")
            bottomView.setupDataModel(model: dataModel)
         
            if dataModel.weekDayEnStr == "SAT" || dataModel.weekDayEnStr == "SUN" {
                ///周六、周天； 变红
                dayLabelImgView.image = UIImage(named: "nc_norm_\(dataModel.showCardDayStr)")?.si.imageWithTintColor(color: .adapterColor("#B93A21"))
                questionLabel.textColor = .adapterColor("#B93A21")
                line.backgroundColor = .adapterColor("#D11A21")
            } else {
                dayLabelImgView.image = UIImage(named: "nc_norm_\(dataModel.showCardDayStr)")
                questionLabel.textColor = .x046626
                line.backgroundColor = .adapterColor("#81B292")
            }
        }
    }
    
    /// 月份 星期
    lazy var weekDateLabel = UILabel().then { label in
        label.text = "十月 星期四"
        label.textColor = .x333333
        label.font = .xMedium(14.fit)
        label.textAlignment = .center
    }
    
    /// 左侧年份 农历
    lazy var yearLabel = UILabel().then { label in
        label.text = "癸酉年·农历冬月二十".map({ "\($0)" }).joined(separator: "\n")
        label.textColor = .x999999
        label.font = .xRegular(10.fit)
        label.numberOfLines = 0
        label.textAlignment = .center
    }
    
    /// 当天描述
    lazy var descLabel = UILabel().then { label in
        label.text = "吃早餐多运动不熬夜常反思".map({ "\($0)" }).joined(separator: "\n")
        label.textColor = .x999999
        label.font = .xRegular(9.fit)
        label.numberOfLines = 0
    }
    
    /// 节日
    lazy var festLabel = UILabel().then { label in
        label.text = "重阳节".map({ "\($0)" }).joined(separator: "\n")
        label.textColor = .x333333
        label.font = .xSemibold(10.fit)
        label.numberOfLines = 0
    }
    
    /// 天
    lazy var dayLabelImgView = UIImageView(image: R.image.nc_zod_1()).then { imgView in
        imgView.contentMode = .scaleAspectFill
    }
    
    /// 今日问题
    lazy var questionLabel = UILabel().then { label in
        label.text = "有哪些环境上的变化，让你想明白了哪些重要的事？"
        label.textColor = .x046626
        label.font = .xSemibold(18.fit)
        label.textAlignment = .center
        label.numberOfLines = 0
    }
    
    /// 中部分割线
    lazy var line = UIView().then { view in
        view.backgroundColor = .adapterColor("#81B292")
    }
    
    /// 底部 书封 问题描述
    lazy var bottomView = NCCalendarContentDescView().then { view in
        view.backgroundColor = .clear
        view.calendarType = .norm
        view.openButton.setTitleColor(.x046626, for: .normal)
    }
    
    //MARK: - 触发区域
    /// 1号
    lazy var firstClickView = UIView().then { view in
        view.backgroundColor = .clear
    }
    
    /// 2号
    lazy var secondClickView = UIView().then { view in
        view.backgroundColor = .clear
    }
    
    /// 3号
    lazy var threeClickView = UIView().then { view in
        view.backgroundColor = .clear
    }
    
    /// 4号 就用日期
    
    /// 5号
    lazy var fiveClickView = UIView().then { view in
        view.backgroundColor = .clear
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        backgroundColor = .white
        viewLayout()
//        setupClickAllView()
        bind()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func viewLayout() {
        addSubviews([weekDateLabel, yearLabel, descLabel, festLabel, dayLabelImgView, questionLabel, line, bottomView])
        weekDateLabel.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalToSuperview().offset(32.fit)
        }
        
        dayLabelImgView.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalToSuperview().offset(78.fit)
            make.size.equalTo(CGSize(width: 188.fit, height: 140.fit))
        }
        
        yearLabel.snp.makeConstraints { make in
            make.top.equalToSuperview().offset(70.fit)
            make.left.equalToSuperview().offset(24.fit)
        }
        
        descLabel.snp.makeConstraints { make in
            make.top.equalTo(yearLabel)
            make.right.equalToSuperview().inset(24.fit)
        }
        
        festLabel.snp.makeConstraints { make in
            make.top.equalTo(yearLabel)
            make.right.equalTo(descLabel.snp.left).offset(-12.fit)
        }
        
        questionLabel.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.width.equalTo(267.fit)
            make.top.lessThanOrEqualTo(dayLabelImgView.snp.bottom).offset(52.fit)
            make.bottom.equalTo(line.snp.top).offset(-20.fit)
        }
        
        line.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalTo(dayLabelImgView.snp.bottom).offset(119.fit)
            make.size.equalTo(CGSize(width: 295.fit, height: 0.5))
        }
        
        bottomView.snp.makeConstraints { make in
            make.top.equalTo(line.snp.bottom).offset(2.5)
            make.left.equalToSuperview().offset(8)
            make.bottom.equalToSuperview().inset(4)
            make.right.equalToSuperview().inset(8)
        }
        
    }
    
    /// 设置各位触发区域
    public func setupClickAllView() {
        addSubviews([firstClickView, secondClickView, threeClickView, fiveClickView])
        firstClickView.snp.makeConstraints { make in
            make.top.equalToSuperview().offset(50.fit)
            make.centerX.equalTo(yearLabel)
            make.size.equalTo(CGSize(width: 50.fit, height: 200.fit))
        }
        
        secondClickView.snp.makeConstraints { make in
            make.center.equalTo(weekDateLabel)
            make.size.equalTo(CGSize(width: 200.fit, height: 40.fit))
        }
        
        threeClickView.snp.makeConstraints { make in
            make.top.equalToSuperview().offset(50.fit)
            make.right.equalToSuperview().inset(10.fit)
            make.size.equalTo(CGSize(width: 60.fit, height: 200.fit))
        }
        
        fiveClickView.snp.makeConstraints { make in
            make.center.equalTo(questionLabel)
            make.width.equalTo(questionLabel)
            make.height.equalTo(60.fit)
        }
        
    }
    
    private func bind() {
        firstClickView.rx.tapGesture().when(.recognized).throttle(RxTimeInterval.seconds(1), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] _ in
            guard let `self` = self else { return }
            self.clickAreaBlock?(1)
        }).disposed(by: rx.disposeBag)
        
        secondClickView.rx.tapGesture().when(.recognized).throttle(RxTimeInterval.seconds(1), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] _ in
            guard let `self` = self else { return }
            self.clickAreaBlock?(2)
        }).disposed(by: rx.disposeBag)
        
        threeClickView.rx.tapGesture().when(.recognized).throttle(RxTimeInterval.seconds(1), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] _ in
            guard let `self` = self else { return }
            self.clickAreaBlock?(3)
        }).disposed(by: rx.disposeBag)
        
        dayLabelImgView.rx.tapGesture().when(.recognized).throttle(RxTimeInterval.seconds(1), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] _ in
            guard let `self` = self else { return }
            self.clickAreaBlock?(4)
        }).disposed(by: rx.disposeBag)
        
        fiveClickView.rx.tapGesture().when(.recognized).throttle(RxTimeInterval.seconds(1), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] _ in
            guard let `self` = self else { return }
            self.clickAreaBlock?(5)
        }).disposed(by: rx.disposeBag)
        
    }
    
}

/// 阅历 问题描述 书封
class NCCalendarContentDescView: UIView {
    
    /// 问题描述
    lazy var quesDescLabel = UILabel().then { label in
        label.text = "      不管将离我们而去的这一年，有多少喜悦、欢乐、幸运、遗憾，失算和痛苦，此刻都已经跑到身后，我们面对着驾驭着春风而来的新的一年。"
        label.textColor = .x333333
        label.font = .xRegular(12.fit)
        label.numberOfLines = 5
    }
    
    /// 问题描述
    lazy var quesScrollView = UIScrollView().then { view in
        view.isScrollEnabled = true
        view.showsVerticalScrollIndicator = true
    }
    
    /// 左下角龙字
    lazy var dragImgView = UIImageView(image: R.image.nc_place_drag()).then { imgView in
        imgView.contentMode = .scaleAspectFit
        imgView.isHidden = Date.shouldExecuteNewLogic()
    }
    
    /// 签到
    lazy var signImgView = UIImageView(image: R.image.nc_sign()).then { imgView in
        imgView.contentMode = .scaleAspectFit
        imgView.isHidden = !Date.shouldExecuteNewLogic()
    }
    
    /// 书封
    lazy var coverImageView = ImageShadowBaseView().then { shadowBaseView in
        shadowBaseView.style = ImageShadowConfig.calendarBook
    }
    
    /// 书名
    lazy var bookNameLabel = UILabel().then { label in
        label.text = "《深度思考：不断逼近问题的本质》"
        label.font = .xMedium(11)
        label.textAlignment = .right
        label.textColor = .x333333
        label.numberOfLines = 2
    }
    
    /// 作者
    lazy var authorLabel = UILabel().then { label in
        label.text = "路易斯·普拉茨/苏珊娜·塞莱依"
        label.font = .xRegular(10)
        label.textAlignment = .right
        label.textColor = .x999999
    }
    
    /// 作者和书名
    lazy var authorBookView = UIView().then { view in
        view.backgroundColor = .clear
    }
    
    lazy var openButton = NoHighlightButton().then { button in
        button.setTitle("展开", for: .normal)
        button.setTitle("收起", for: .selected)
        button.titleLabel?.font = .xRegular(12.fit)
        button.addTarget(self, action: #selector(openRecomend), for: .touchUpInside)
        button.si.setEnlargeEdge(top: 8, bottom: 8, left: 8, right: 8)
        button.isHidden = true
    }
    
    var calendarType = NCCalendarType.norm
    
    /// 数据模型
    var dataModel = FocusConfigCalendarModel()
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        viewLayout()
        bind()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func viewLayout() {

        addSubview(quesScrollView)
        addSubviews([dragImgView, signImgView, coverImageView, authorBookView])
        quesScrollView.addSubviews([quesDescLabel, openButton])
        quesScrollView.bringSubviewToFront(openButton)

        quesDescLabel.snp.makeConstraints { make in
            make.top.left.equalToSuperview()
            make.width.equalToSuperview()
            make.bottom.equalToSuperview()
        }
        
        openButton.snp.makeConstraints { make in
            make.right.bottom.equalTo(quesDescLabel)
            make.height.equalTo(18.fit)
        }
        
        quesScrollView.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(16.fit)
            make.top.equalToSuperview().offset(16.fit)
            make.right.equalToSuperview().offset(-16.fit)
            make.bottom.equalToSuperview().offset(-16.fit)
        }
        
        openButton.snp.makeConstraints { make in
            make.right.bottom.equalTo(quesDescLabel)
            make.height.equalTo(18.fit)
        }
        
        dragImgView.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(16.fit)
            make.bottom.equalToSuperview().inset(16.fit)
            make.size.equalTo(CGSize(width: 42.fit, height: 42.fit))
        }
        
        signImgView.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(16.fit)
            make.bottom.equalToSuperview().inset(16.fit)
        }
        
        coverImageView.snp.makeConstraints { make in
            make.right.bottom.equalToSuperview().inset(16.fit)
            make.size.equalTo(CGSize(width: 28.fit, height: ImageShadowSizeConfig.bookHeight(width: 28.fit)))
        }
        
        authorBookView.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(58.fit)
            make.right.equalTo(coverImageView.snp.left).offset(-8)
            make.centerY.equalTo(coverImageView)
        }
        
        authorBookView.addSubviews([bookNameLabel, authorLabel])
        bookNameLabel.snp.makeConstraints { make in
            make.right.equalToSuperview().offset(6)
            make.top.left.equalToSuperview()
        }
        
        authorLabel.snp.makeConstraints { make in
            make.right.equalToSuperview()
            make.top.equalTo(bookNameLabel.snp.bottom).offset(4.fit)
            make.bottom.left.equalToSuperview()
        }
    }
    
    func bind() {
        ///龙点击
        dragImgView.rx.tapGesture().when(.recognized).throttle(RxTimeInterval.seconds(1), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] _ in
            guard let `self` = self else { return }
            QNotification.post(name: QNotificationKey.CalendarDragClickPressedNoti.name, object: self.dataModel.refId)
        }).disposed(by: rx.disposeBag)
        
        /// 签到
        signImgView.rx.tapGesture().when(.recognized).throttle(RxTimeInterval.seconds(1), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] _ in
            guard let `self` = self else { return }
            routeToURL(SiSYPHEURLPathMap.routeReadRalendarAchievement.rawValue, ["sign": Calendar.current.isDate(QSign.shared.getSystemTime(), inSameDayAs: self.dataModel.currentDate)])
        }).disposed(by: rx.disposeBag)
        
        /// 跳转商详
        quesDescLabel.rx.tapGesture().when(.recognized).throttle(RxTimeInterval.seconds(1), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] _ in
            guard let `self` = self else { return }
            let vcModel = GoodsLinkModel(spuType: self.dataModel.spuType, spuCode: self.dataModel.spu, sourcePage: "阅历")
            QLink.linkGoodsVC(from: vcModel)
        }).disposed(by: rx.disposeBag)
        
        coverImageView.rx.tapGesture().when(.recognized).throttle(RxTimeInterval.seconds(1), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] _ in
            guard let `self` = self else { return }
            let vcModel = GoodsLinkModel(spuType: self.dataModel.spuType, spuCode: self.dataModel.spu, sourcePage: "阅历")
            QLink.linkGoodsVC(from: vcModel)
        }).disposed(by: rx.disposeBag)
        
        authorBookView.rx.tapGesture().when(.recognized).throttle(RxTimeInterval.seconds(1), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] _ in
            guard let `self` = self else { return }
            let vcModel = GoodsLinkModel(spuType: self.dataModel.spuType, spuCode: self.dataModel.spu, sourcePage: "阅历")
            QLink.linkGoodsVC(from: vcModel)
        }).disposed(by: rx.disposeBag)
        
        
    }
    
    /// 赋值数据
    /// - Parameter model: 数据
    public func setupDataModel(model: FocusConfigCalendarModel) {
        dataModel = model
//        quesDescLabel.text = "      \(model.excerpt)"
        bookNameLabel.text = "《\(model.bookName)》"
        coverImageView.exp_loadImagePath(path: model.appImgUrl)
        authorLabel.text = model.author
        if Date.shouldExecuteNewLogic() {
            if Calendar.current.isDate(QSign.shared.getSystemTime(), inSameDayAs: model.currentDate) {
                //当天
                signImgView.image = model.isLitUp ? R.image.nc_sign_click() : R.image.nc_sign()
            } else {
                signImgView.image = model.isLitUp ? R.image.nc_sign_click() : R.image.nc_nosign_click()
            }
            
            signImgView.isHidden = false
            dragImgView.isHidden = true
            
        } else {
            if !model.shengxiaoUrl.isEmpty {
                dragImgView.si.loadImagePath(path: model.shengxiaoUrl)
                dragImgView.alpha = model.isLitUp ? 1 : 0.15
            } else {
                dragImgView.alpha = 0
            }
            dragImgView.isHidden = false
            signImgView.isHidden = true
        }
        
        let recomendString = "      \(model.excerpt)"
        if openButton.isSelected {
            quesDescLabel.numberOfLines = 0
            quesDescLabel.text = recomendString
            return
        } else {
            quesDescLabel.numberOfLines = 5
        }
        
        let attString = NSMutableAttributedString(string: recomendString, attributes: [.font: UIFont.xRegular(12.fit)])

        /// 文本宽度
        let width = QWidthScreen - (calendarType == .norm ? (32 + 16 + 32.fit) : (32 + 72.fit))
        let lines = attString.si.lines(width)

        if lines.count > 5 {
            quesDescLabel.attributedText = attString
            quesDescLabel.showKeyBookRecommendText(text: "    ", contentWidth: width, truncatedBottom: 2.fit)
            openButton.isHidden = false
        } else {
            quesDescLabel.text = recomendString
        }

        setNeedsLayout()
        layoutIfNeeded()
        
    }
    
    @objc func openRecomend() {
        if !openButton.isSelected {
            openButton.isSelected = true
            coverImageView.isHidden = true
            authorBookView.isHidden = true
            if Date.shouldExecuteNewLogic() {
                signImgView.isHidden = true
            } else {
                dragImgView.isHidden = true
            }
            setupDataModel(model: dataModel)
        } else {
            openButton.isSelected = false
            coverImageView.isHidden = false
            authorBookView.isHidden = false
            if Date.shouldExecuteNewLogic() {
                signImgView.isHidden = false
                
            } else {
                dragImgView.isHidden = false
            }
            setupDataModel(model: dataModel)
        }
    }
    
    override func hitTest(_ point: CGPoint, with event: UIEvent?) -> UIView? {
        let view = super.hitTest(point, with: event)
        if CGRectContainsPoint(openButton.frame, point) {
            return openButton
        }
        return view

    }
    
}

/// 标准版明天见
class NCCalendarNormTowmorrowView: UIView {
    
    lazy var centerImgView = UIImageView(image: R.image.nc_norm_tomorrow()).then { imgView in
        imgView.contentMode = .scaleAspectFit
    }
    
    /// 底部固定描述
    lazy var descImgView = UIImageView(image: R.image.nc_norm_tomorrow_des()).then { imgView in
        imgView.contentMode = .scaleAspectFill
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        viewLayout()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    private func viewLayout() {
        addSubviews([centerImgView, descImgView])
        centerImgView.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 100.fit, height: 264.fit))
            make.centerX.equalToSuperview()
            make.top.equalToSuperview().offset(88.fit)
        }
        
        descImgView.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.size.equalTo(CGSize(width: 108.fit, height: 20.fit))
            make.top.equalTo(centerImgView.snp.bottom).offset(83.fit)
        }
        
    }
    
}

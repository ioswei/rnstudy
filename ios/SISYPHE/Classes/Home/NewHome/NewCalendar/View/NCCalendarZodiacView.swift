//
//  NCCalendarZodiacView.swift
//  SISYPHE
//
//  Created by sy.best on 2023/11/28.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
// 阅历生肖版


import class RxSwift.MainScheduler
import typealias RxSwift.RxTimeInterval
import protocol RxSwift.ReactiveCompatible
import UIKit


/// 生肖版
class NCCalendarZodiacView: UIView {

    /// 找宝藏
    var clickAreaBlock: ((Int) -> Void)?
    
    /// 数据模型
    var dataModel: FocusConfigCalendarModel = FocusConfigCalendarModel() {
        didSet{
            weekDateLabel.text = "\(dataModel.mouthChineseStr) \(dataModel.weekDayStr)"
            yearView.descLabel.text = "\(dataModel.lunarCalendar)".map({ "\($0)" }).joined(separator: "\n")
            festLabel.text = "\(dataModel.specialDay)"
            questionLabel.text = dataModel.ask ?? ""
            descView.descLabel.text = "\(dataModel.chatter)".map({ "\($0)" }).joined(separator: "\n")
            ///为了适配以前的数据，只取前两个字
            if dataModel.chineseEra.count > 1 {
                let years = dataModel.chineseEra.prefix(2).map({ "\($0)" })
                yearView.topMarkLabel.text = years.first
                yearView.bottomMarkLabel.text = years.last
            }
            yearView.topMarkLabel.isHidden = dataModel.chineseEra.count < 2
            yearView.bottomMarkLabel.isHidden = dataModel.chineseEra.count < 2
            bottomView.setupDataModel(model: dataModel)
            if dataModel.weekDayEnStr == "SAT" || dataModel.weekDayEnStr == "SUN" {
                ///周六、周天  变红
                dayLabelImgView.image = UIImage(named: "nc_zod_\(dataModel.showCardDayStr)")?.si.imageWithTintColor(color: .adapterColor("#B93A21"))
                questionLabel.textColor = .adapterColor("#B93A21")
                yearView.updateMainColor(isSpecial: true)
                descView.updateMainColor(isSpecial: true)
            } else {
                dayLabelImgView.image = UIImage(named: "nc_zod_\(dataModel.showCardDayStr)")
                yearView.updateMainColor(isSpecial: false)
                descView.updateMainColor(isSpecial: false)
            }
        }
    }
    
    /// 月份 星期
    lazy var weekDateLabel = UILabel().then { label in
        label.text = "十月 星期四"
        label.textColor = .x333333
        label.font = .xMedium(12.fit)
        label.textAlignment = .center
    }
    
    /// 左侧年份 农历
    lazy var yearView = NCCZodicaHorizontalView().then { view in
        view.descLabel.font = .xRegular(10.fit)
    }
    
    /// 右侧 当天描述
    lazy var descView = NCCZodicaHorizontalView().then { view in
        view.topMarkLabel.text = "唠"
        view.bottomMarkLabel.text = "叨"
        view.descLabel.font = .xRegular(8.fit)
    }
    
    /// 节日
    lazy var festLabel = UILabel().then { label in
        label.text = "重阳节"
        label.textColor = .x333333
        label.font = .xSemibold(12.fit)
        label.numberOfLines = 0
    }
    
    /// 天
    lazy var dayLabelImgView = UIImageView(image: R.image.nc_zod_1()).then { imgView in
        imgView.contentMode = .scaleAspectFill
    }
    
    /// 今日问题
    lazy var questionLabel = UILabel().then { label in
        label.text = "有哪些环境上的变化，让你想明白了哪些重要的事？"
        label.textColor = .adapterColor("#EA9C34")
        label.font = .xSemibold(16.fit)
        label.textAlignment = .center
        label.numberOfLines = 0
    }
    
    /// 左侧分割线
    lazy var leftLine = UIView().then { view in
        view.backgroundColor = .x333333
    }
    
    /// 右侧分割线
    lazy var rightLine = UIView().then { view in
        view.backgroundColor = .x333333
    }
    
    /// 中部分割线
    lazy var line = UIView().then { view in
        view.backgroundColor = .x333333
    }
    
    /// 底部 书封 问题描述
    lazy var bottomView = NCCalendarContentDescView().then { view in
        view.backgroundColor = .clear
        view.calendarType = .zodiac
        view.openButton.setTitleColor(.adapterColor("#EA9C34"), for: .normal)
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
        setupClickAllView()
        bind()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func viewLayout() {
        addSubviews([weekDateLabel, yearView, descView, festLabel, dayLabelImgView, questionLabel, leftLine, rightLine, line, bottomView])
        weekDateLabel.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalToSuperview().offset(24.fit)
        }
        
        dayLabelImgView.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalToSuperview().offset(44.fit)
            make.size.equalTo(CGSize(width: 188.fit, height: 140.fit))
        }
        
        yearView.snp.makeConstraints { make in
            make.left.top.equalToSuperview()
            make.width.equalTo(32.fit)
        }
        
        leftLine.snp.makeConstraints { make in
            make.width.equalTo(0.5)
            make.top.equalToSuperview()
            make.left.equalTo(yearView.snp.right)
            make.bottom.equalTo(line)
        }
        
        rightLine.snp.makeConstraints { make in
            make.width.equalTo(0.5)
            make.top.equalToSuperview()
            make.right.equalTo(descView.snp.left)
            make.bottom.equalTo(line)
        }
        
        descView.snp.makeConstraints { make in
            make.top.equalTo(yearView)
            make.width.equalTo(32.fit)
            make.right.equalToSuperview()
        }
        
        festLabel.snp.makeConstraints { make in
            make.top.equalTo(dayLabelImgView.snp.bottom).offset(5)
            make.centerX.equalToSuperview()
            make.height.equalTo(12.fit)
        }
        
        questionLabel.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(49.fit)
            make.right.equalToSuperview().inset(49.fit)
            make.top.lessThanOrEqualTo(dayLabelImgView.snp.bottom).offset(39.fit)
            make.bottom.equalTo(line.snp.top).offset(-16.fit)
        }
        
        line.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.top.equalTo(dayLabelImgView.snp.bottom).offset(99.fit)
            make.height.equalTo(0.5)
        }
        
        bottomView.snp.makeConstraints { make in
            make.top.equalTo(line.snp.bottom)
            make.left.right.bottom.equalToSuperview()
        }
        
    }
    
    /// 设置各位触发区域
    public func setupClickAllView() {
        addSubviews([firstClickView, secondClickView, threeClickView, fiveClickView])
        firstClickView.snp.makeConstraints { make in
            make.top.left.equalToSuperview()
            make.right.equalTo(leftLine)
            make.bottom.equalTo(line)
        }
        
        secondClickView.snp.makeConstraints { make in
            make.center.equalTo(weekDateLabel)
            make.size.equalTo(CGSize(width: 200.fit, height: 40.fit))
        }
        
        threeClickView.snp.makeConstraints { make in
            make.top.right.equalToSuperview()
            make.left.equalTo(rightLine)
            make.bottom.equalTo(line)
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


/// 左右竖方向
class NCCZodicaHorizontalView: UIView {
    
    lazy var topMarkLabel = UILabel.label(.xMedium(10.fit), textColor: .adapterColor("#DBA45B"), text: "癸").then { label in
        label.si.viewRadius(9.fit)
        label.si.boderColor(.adapterColor("#EA9C34"), boderWidth: 1)
        label.textAlignment = .center
    }
    
    lazy var bottomMarkLabel = UILabel.label(.xMedium(10.fit), textColor: .adapterColor("#DBA45B"), text: "卯").then { label in
        label.si.viewRadius(9.fit)
        label.si.boderColor(.adapterColor("#EA9C34"), boderWidth: 1)
        label.textAlignment = .center
    }
    
    /// 描述
    lazy var descLabel = UILabel().then { label in
        label.text = "吃早餐多运动不熬夜常反思".map({ "\($0)" }).joined(separator: "\n")
        label.textColor = .x333333
        label.font = .xRegular(10.fit)
        label.numberOfLines = 0
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        viewLayout()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    private func viewLayout() {
        addSubviews([topMarkLabel, bottomMarkLabel, descLabel])
        topMarkLabel.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 18.fit, height: 18.fit))
            make.centerX.equalToSuperview()
            make.top.equalToSuperview().offset(23.fit)
        }
        
        bottomMarkLabel.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 18.fit, height: 18.fit))
            make.centerX.equalToSuperview()
            make.top.equalTo(topMarkLabel.snp.bottom)
        }
        
        descLabel.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalTo(bottomMarkLabel.snp.bottom).offset(14)
        }
        
    }
    
    /// 更新主题颜色- 是否为特殊日期 节假日
    /// - Parameter isSpecial: 是否为特殊日期 节假日
    public func updateMainColor(isSpecial: Bool) {
        if isSpecial {
            topMarkLabel.si.boderColor(.adapterColor("#B93A21"), boderWidth: 0.5)
            bottomMarkLabel.si.boderColor(.adapterColor("#B93A21"), boderWidth: 0.5)
            topMarkLabel.textColor = .adapterColor("#B93A21")
            bottomMarkLabel.textColor = .adapterColor("#B93A21")
        } else {
            topMarkLabel.si.boderColor(.adapterColor("#EA9C34"), boderWidth: 0.5)
            bottomMarkLabel.si.boderColor(.adapterColor("#EA9C34"), boderWidth: 0.5)
            topMarkLabel.textColor = .adapterColor("#EA9C34")
            bottomMarkLabel.textColor = .adapterColor("#EA9C34")
        }
    }
    
}

/// 生肖版 - 明天见
class NCCalendarZodiacTowmorrowView : UIView {
    
    lazy var centerImgView = UIImageView(image: R.image.nc_zod_tomorrow()).then { imgView in
        imgView.contentMode = .scaleAspectFit
    }
    
    /// 底部固定描述
    lazy var descImgView = UIImageView(image: R.image.nc_zod_tomorrow_des()).then { imgView in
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
            make.top.equalToSuperview().offset(64.fit)
        }
        
        descImgView.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.size.equalTo(CGSize(width: 108.fit, height: 20.fit))
            make.top.equalTo(centerImgView.snp.bottom).offset(70.fit)
        }
        
    }
    
}

//
//  IntegralActivityLotteryDrawCell .swift
//  SISYPHE
//
//  Created by 张晨曦 on 2022/7/19.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//  积分抽奖活动主页 - 中间 抽奖大cell

import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QWidthScreen
import UIKit
import Kingfisher
import Lottie
import SVGAPlayer
import SnapKit


class IntegralActivityLotteryDrawCell: UITableViewCell {
    // 入参
    var activityId: String = ""
    
    let viewModel = IntegralActivityViewModel()
    // 给当前主页面使用的model
    var mainModel = IntegralActivityMainModel()
    //
    var allJoinCount = ""
    var joinLimitStr = ""
    // 1，2，3个
    static var prizeCollectionViewHeight3 = ((QWidthScreen - 87) / 3 + 40) + 10
    // 4，5，6个
    static var prizeCollectionViewHeight6 = ((QWidthScreen - 87) / 3 + 50) * 2 + 8
    // >6个
    static var prizeCollectionViewHeight7 = ((QWidthScreen - 68) / 3.2 + 50) * 2 + 12
    
    // 每天第一次 手指动画
    let OpenOnceCalendarDateKey = "OpenOnceCalendarDateKey"
    // svga动画是否已开始
    var isStartSvga = false
    // 动画之后，奖品弹窗开始出现
    var isShowPopView = false
    // 给抽奖动画后弹窗使用的数据model
    var lotteryModel = LotteryDrawListModel()
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.selectionStyle = .none
        self.backgroundColor = .clear

        contentView.addSubview(useIntegralLabel)
        contentView.addSubview(joinCountLabel)
        contentView.addSubview(bookDockBgImgView)
        contentView.addSubview(activityStatusImgView)
        contentView.addSubview(activityStatusLabel)
        
        contentView.addSubview(bookStatusImgView)
        bookStatusImgView.addSubview(clickView)
        clickView.addSubviews([clickToReadBtn, thirdClickToReadBtn, tenClickToReadBtn])

        self.si.getCurrentVC()?.view.addSubview(bookmarksFlyOutAnimationView)
        bookmarksFlyOutAnimationView.addSubview(flyoutSvgaPlayer)
        bookmarksFlyOutAnimationView.addSubview(countDownIMG)
        
        contentView.addSubview(jackpotBgImgView)
        contentView.addSubview(jackpotTitleImgView)
        // 中奖概率说明按钮
//        jackpotBgImgView.addSubview(winPercentageBtn)
        // 奖池view(>=6个)
        jackpotBgImgView.addSubview(prizeCollectionView)
        // 奖池view(<=5个)
        jackpotBgImgView.addSubview(prizePoolView)
        // 中奖信息轮播view
        jackpotBgImgView.addSubview(winPrizeInfoView)
        
        // 布局
        setUI()
        // 绑定
        bind()
    }
    
    private func bind() {
        
        self.viewModel.statisticsRelay.asDriver().skip(1).drive(onNext: { [weak self] model in
            guard let self = self else { return }
            self.myIntegralModel = model

        }).disposed(by: self.rx.disposeBag)
        
        self.viewModel.lotteryDrawRelay.skip(1).subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }

                let data = self.viewModel.lotteryDrawRelay.value
                
                self.lotteryModel = data
                // 抽奖次数变化
                let participateCount = String(data.participateCount)
                let countText = participateCount + "/" + self.allJoinCount
                var date = ""
                if self.joinLimitStr == "DAY" {
                    date = "本日已参与"
                } else if self.joinLimitStr == "WEEK" {
                    date = "本周已参与"
                } else if self.joinLimitStr == "MONTH" {
                    date = "本月已参与"
                }
                let attributedName2 = NSMutableAttributedString(string: "\(date)\(countText)\("次")")
                let attributes2: [NSAttributedString.Key: Any] = [.foregroundColor: UIColor(hexString: "#068726")!,
                                                                 .font: UIFont.xMedium(10)]
                attributedName2.addAttributes(attributes2, range: NSRange(location: date.count,
                                                                        length: countText.count))
                self.joinCountLabel.attributedText = attributedName2
                
                // -----popView-----
                self.playAnimation()

        }).disposed(by: self.rx.disposeBag)
        self.viewModel.fetchIntegralStatistics()
    }
    
    var myIntegralModel: IntegralStatisticsModel = IntegralStatisticsModel() {
        didSet {
            let leftText = "我的积分: "
            let integralText = String(format: "%.02f", myIntegralModel.totalAmount.double() ?? 0)
            let attributedName = NSMutableAttributedString(string: "\(leftText)\(integralText)")
            let attributes: [NSAttributedString.Key: Any] = [.foregroundColor: UIColor(hexString: "#068726")!,
                                                             .font: UIFont(name: "Barlow-MediumItalic", size: 15.fit)!]
            attributedName.addAttributes(attributes, range: NSRange(location: leftText.count,
                                                                    length: integralText.count))
            useIntegralLabel.attributedText = attributedName
        }
    }
    
    // MARK: 数据配置
    func configMain(_ model: IntegralActivityMainModel) {
        
        if let base = model.base,
            let status = base.activityStatus["value"] as? String,
            let joinLimit = base.joinCountTimeLimitWay["value"] as? String {
            //根据可以翻次数显示按钮
            if base.tenIntegralExpendVal == nil &&  base.threeIntegralExpendVal  == nil {
                thirdClickToReadBtn.isHidden = true
                tenClickToReadBtn.isHidden = true
                clickToReadBtn.snp.remakeConstraints { make in
                    make.centerY.equalToSuperview()
                    make.width.equalTo(112.fit)
                    make.height.equalTo(58.fit)
                    make.centerX.equalToSuperview().offset(11)
                }
            } else if base.tenIntegralExpendVal == nil &&  base.threeIntegralExpendVal != nil {
                thirdClickToReadBtn.isHidden = false
                tenClickToReadBtn.isHidden = true
                clickToReadBtn.snp.remakeConstraints { make in
                    make.centerY.equalToSuperview()
                    make.right.equalTo(self.clickView.snp.centerX).offset(5)
                    make.width.equalTo(100.fit)
                    make.height.equalTo(56.fit)
                }
                thirdClickToReadBtn.snp.remakeConstraints { make in
                    make.centerY.equalToSuperview()
                    make.left.equalTo(self.clickView.snp.centerX).offset(10)
                    make.width.equalTo(100.fit)
                    make.height.equalTo(56.fit)
                }
            } else if base.tenIntegralExpendVal != nil &&  base.threeIntegralExpendVal == nil {
                thirdClickToReadBtn.isHidden = true
                tenClickToReadBtn.isHidden = false
                clickToReadBtn.snp.remakeConstraints { make in
                    make.centerY.equalToSuperview()
                    make.right.equalTo(self.clickView.snp.centerX).offset(5)
                    make.width.equalTo(100.fit)
                    make.height.equalTo(56.fit)
                }
                tenClickToReadBtn.snp.remakeConstraints { make in
                    make.centerY.equalToSuperview()
                    make.left.equalTo(self.clickView.snp.centerX).offset(10)
                    make.width.equalTo(100.fit)
                    make.height.equalTo(56.fit)
                }
            } else {
                thirdClickToReadBtn.isHidden = false
                tenClickToReadBtn.isHidden = false
                clickToReadBtn.snp.updateConstraints { make in
                    make.top.equalTo(52)
                    make.width.equalTo(112.fit)
                    make.height.equalTo(58.fit)
                    make.centerX.equalToSuperview().offset(11)
                }
                thirdClickToReadBtn.snp.remakeConstraints { make in
                    make.top.equalTo(clickToReadBtn.snp.bottom).offset(-12)
                    make.right.equalTo(clickToReadBtn.snp.centerX).offset(5)
                    make.width.equalTo(100.fit)
                    make.height.equalTo(56.fit)
                }
                tenClickToReadBtn.snp.remakeConstraints { make in
                    make.width.height.top.equalTo(thirdClickToReadBtn)
                    make.left.equalTo(clickToReadBtn.snp.centerX).offset(-5)
                }
            }
            // 赋值后，给抽奖次数变化时使用
            self.mainModel = model
            self.joinLimitStr = joinLimit
            
            markImageView.isHidden = base.tenConsecutiveMarketingCopywriting.count == 0
            markLabel.isHidden = base.tenConsecutiveMarketingCopywriting.count == 0
            markLabel.text = base.tenConsecutiveMarketingCopywriting
            
            
            let leftStr = "消耗"
            let minusAttri = NSMutableAttributedString(string: "\(leftStr)\(base.integralExpendVal)积分")
            minusAttri.addAttributes([.font: UIFont.xbarlowBoldItalic(8)], range: NSRange(location: leftStr.count,
                                                                    length: base.integralExpendVal.count))
            
            let thirdMinusAttri = NSMutableAttributedString(string: "\(leftStr)\(base.threeIntegralExpendVal ?? "")积分")
            thirdMinusAttri.addAttributes([.font: UIFont.xbarlowBoldItalic(8)], range: NSRange(location: leftStr.count,
                                                                                               length: base.threeIntegralExpendVal?.count ?? 0))
            
            let tenMinusAttri = NSMutableAttributedString(string: "\(leftStr)\(base.tenIntegralExpendVal ?? "")积分")
            tenMinusAttri.addAttributes([.font: UIFont.xbarlowBoldItalic(8)], range: NSRange(location: leftStr.count,
                                                                                             length: base.tenIntegralExpendVal?.count ?? 0))
            
            minusIntegralLabel.attributedText = minusAttri
            thirdMinusIntegralLabel.attributedText = thirdMinusAttri
            tenMinusIntegralLabel.attributedText = tenMinusAttri

            
            if status == "NOT_START" {
                bookStatusImgView.isHidden = false
                activityStatusImgView.isHidden = false
                activityStatusLabel.isHidden = false
                useIntegralLabel.isHidden = true
                joinCountLabel.isHidden = true
                clickView.isHidden = true
                activityStatusImgView.image = UIImage(named: "activityNoStartTitleImg")
                activityStatusLabel.text = "活动未开始"
                activityStatusLabel.textColor = .x7A7A7A
                bookStatusImgView.image = UIImage(named: "noStartBook")
                
                let topMagin = QWidthScreen == 428 ? 106 : 66
                
                bookStatusImgView.snp.remakeConstraints { make in
                    make.centerX.equalToSuperview().offset(-10)
                    make.top.equalTo(activityStatusImgView.snp.bottom).offset(topMagin)
                    make.width.equalTo(225)
                    make.height.equalTo(142)
                }
                
            } else if status == "PROCESSING" {

                bookStatusImgView.isHidden = false
                clickView.isHidden = false
                activityStatusImgView.isHidden = true
                activityStatusLabel.isHidden = true

                // 赋值后，给抽奖次数变化时使用
                self.allJoinCount = String(base.joinCount)
                
                let countText = String(base.participateCount) + "/" + String(base.joinCount)
                var date = ""
                if joinLimit == "DAY" {
                    date = "本日已参与 "
                } else if joinLimit == "WEEK" {
                    date = "本周已参与 "
                } else if joinLimit == "MONTH" {
                    date = "本月已参与 "
                }
                let attributedName2 = NSMutableAttributedString(string: "\(date)\(countText)\(" 次")")
                let attributes2: [NSAttributedString.Key: Any] = [.foregroundColor: UIColor(hexString: "#068726")!,
                                                                 .font: UIFont.xMedium(10)]
                attributedName2.addAttributes(attributes2, range: NSRange(location: date.count,
                                                                        length: countText.count))
                joinCountLabel.attributedText = attributedName2
                
                joinCountLabel.isHidden = !base.isShow
                
            } else if status == "OVER" {
                activityStatusImgView.isHidden = false
                activityStatusLabel.isHidden = false
                bookStatusImgView.isHidden = false
                
                useIntegralLabel.isHidden = true
                joinCountLabel.isHidden = true
                clickView.isHidden = true
                activityStatusImgView.image = UIImage(named: "activityEndImg")
                activityStatusLabel.text = "活动已结束"
                activityStatusLabel.textColor = .x333333
                bookStatusImgView.image = UIImage(named: "endBook")
                
                let topMagin = QWidthScreen == 428 ? 106 : 66
                
                bookStatusImgView.snp.remakeConstraints { make in
                    make.centerX.equalToSuperview().offset(-10)
                    make.top.equalTo(activityStatusImgView.snp.bottom).offset(topMagin)
                    make.width.equalTo(225)
                    make.height.equalTo(142)
                }
            }
            
            // ----奖池商品区域----
            if let prizeList = model.prizeList {
                if prizeList.count < 6 {
                    prizePoolView.config(prizeList)
                    prizePoolView.isHidden = false
                    prizePoolView.snp.makeConstraints { make in
                        make.left.right.equalToSuperview()
//                        make.top.equalTo(winPercentageBtn.snp.bottom).offset(12)
                        make.top.equalTo(jackpotTitleImgView.snp.bottom).offset(10)
                        if prizeList.count > 3 {
                            make.height.equalTo(IntegralActivityLotteryDrawCell.prizeCollectionViewHeight6)
                        } else {
                            make.height.equalTo(IntegralActivityLotteryDrawCell.prizeCollectionViewHeight3)
                        }
                    }
                } else {
                    prizeCollectionView.config(prizeList)
                    prizeCollectionView.isHidden = false
                    prizeCollectionView.snp.makeConstraints { make in
                        make.left.right.equalToSuperview()
//                        make.top.equalTo(winPercentageBtn.snp.bottom).offset(12)
                        make.top.equalTo(jackpotTitleImgView.snp.bottom).offset(10)
                        if prizeList.count > 6 {
                            make.height.equalTo(IntegralActivityLotteryDrawCell.prizeCollectionViewHeight7)
                        } else {
                            make.height.equalTo(IntegralActivityLotteryDrawCell.prizeCollectionViewHeight6)
                        }
                    }
                }
            }
        }
    }
    
    // MARK: 纵向轮播图数据
    func configRecordList(_ model: [WinListModel]) {
        if model.count > 0 {
            winPrizeInfoView.isHidden = false
            winPrizeInfoView.dataArr = model
            winPrizeInfoView.marqueeView.reloadData()
        }
    }
    
    // MARK: 点击事件 -- 抽奖
    @objc func clickToReadEvents(tag: Int) {
        // 抽奖
        self.viewModel.lotteryDraw(activityId: activityId, againToken: lotteryModel.againToken, tag: tag)
    }
    
    // 活动进行中时，指引的点击手势动画每个自然日只出现一次，是否出现过记在前端（点击后记一次）
    // ------ 判断是否是同一个自然日 ------ 再调
    private func judgeIsSameDay() -> Bool {
        let dateCache = UserDefaults.standard.object(forKey: OpenOnceCalendarDateKey) as? Date
        if let date = dateCache { // 缓存的日期
            let nowDate = Date()    // 当前日期
            if date.day != nowDate.day {
                // 如果不是同一天，返回false
                UserDefaults.standard.set(Date(), forKey: OpenOnceCalendarDateKey)
                return false
            }
            UserDefaults.standard.set(Date(), forKey: OpenOnceCalendarDateKey)
            return true
        }
        // app第一次进入
        UserDefaults.standard.set(Date(), forKey: OpenOnceCalendarDateKey)
        return false
    }
    
    // 抽奖动画
    private func playAnimation() {
        bookmarksFlyOutAnimationView.isHidden = false
        flyoutSvgaPlayer.isHidden = false
        
        UIView.animateKeyframes(withDuration: 0.3, delay: 0, options: [.calculationModeLinear], animations: {
 
            self.clickToReadBtn.transform = CGAffineTransform(scaleX: 0.001, y: 0.001)
            self.thirdClickToReadBtn.transform = CGAffineTransform(scaleX: 0.001, y: 0.001)
            self.tenClickToReadBtn.transform = CGAffineTransform(scaleX: 0.001, y: 0.001)
            
        }) { (_) in
            self.clickView.isHidden = true
            self.clickToReadBtn.transform = CGAffineTransform.identity
            self.thirdClickToReadBtn.transform = CGAffineTransform.identity
            self.tenClickToReadBtn.transform = CGAffineTransform.identity
            

            if self.lotteryModel.clickTag > 1 {
                //根据邹若兰UI走查 动画时间 延后 4月3
                DispatchQueue.main.asyncAfter(deadline: .now() + 1 ) {
                    self.countDownLabel.maxCount = self.lotteryModel.clickTag
                    self.countDownLabel.startCount()

                    self.countDownIMG.isHidden = false
                    
                    self.countDownIMG.transform = CGAffineTransform(scaleX: 0.001, y: 0.001)
                    UIView.animateKeyframes(withDuration: 0.3, delay: 0, options: [.calculationModeLinear], animations: {
                        self.countDownIMG.transform = .identity
                    })
                }
            }
            
            let parser = SVGAParser()
            parser.enabledMemoryCache = true
            if let svgURL = URL(string: kBooksFlyoutSvga) {
                parser.parse(with: svgURL) { [weak self] entity in
                    guard let self = self else { return }
                    
                    self.flyoutSvgaPlayer.videoItem = entity
                    self.flyoutSvgaPlayer.startAnimation()
                }
            }
            
            
        }

    }
    
    // 中奖概率说明
    @objc func winPercentageIntroduceEvents() {
        let alertView = IntegralWebPopView()
        alertView.urlStr = mainModel.base?.ruleContent ?? ""
        alertView.isFromRule = true
        self.si.getCurrentVC()?.view.addSubview(alertView)
        alertView.snp.makeConstraints { (make) in
            make.edges.equalToSuperview()
        }
        alertView.show()
    }
    
    // MARK: 布局
    func setUI() {
        
        useIntegralLabel.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalToSuperview().offset(5)
        }
        
        joinCountLabel.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalTo(useIntegralLabel.snp.bottom).offset(5)
        }
        
        activityStatusImgView.snp.makeConstraints { make in
            make.centerX.equalToSuperview().offset(-4)
            make.top.equalToSuperview().offset(60)
        }
        
        activityStatusLabel.snp.makeConstraints { make in
            make.centerX.equalToSuperview().offset(-4)
            make.centerY.equalTo(activityStatusImgView)
        }
        
        if QWidthScreen == 428 {
            bookDockBgImgView.snp.makeConstraints { make in
                make.centerX.equalToSuperview()
                make.top.equalToSuperview().offset(220)
                make.left.equalToSuperview().offset(16)
                make.height.equalTo(115)
            }
            
            bookStatusImgView.snp.makeConstraints { make in
                make.centerX.equalToSuperview().offset(-12.5)
                make.top.equalTo(joinCountLabel.snp.bottom).offset(17)
                make.width.equalTo(247)
                make.height.equalTo(251)
            }
            
        } else {
            bookDockBgImgView.snp.makeConstraints { make in
                make.centerX.equalToSuperview()
                make.top.equalToSuperview().offset(180)
                make.left.equalToSuperview().offset(16)
                make.height.equalTo(115)
            }
            
            bookStatusImgView.snp.makeConstraints { make in
                make.centerX.equalToSuperview().offset(-12.5)
                make.top.equalTo(joinCountLabel.snp.bottom).offset(7)
                make.width.equalTo(222)
                make.height.equalTo(226)
            }
            
        }

        clickView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        
        clickToReadBtn.snp.makeConstraints { make in
            make.top.equalTo(52)
            make.width.equalTo(112.fit)
            make.height.equalTo(58.fit)
            make.centerX.equalToSuperview().offset(11)
        }

        thirdClickToReadBtn.snp.makeConstraints { make in
            make.top.equalTo(clickToReadBtn.snp.bottom).offset(-12)
            make.right.equalTo(clickToReadBtn.snp.centerX).offset(5)
            make.width.equalTo(100.fit)
            make.height.equalTo(56.fit)
        }

        tenClickToReadBtn.snp.makeConstraints { make in
            make.width.height.top.equalTo(thirdClickToReadBtn)
            make.left.equalTo(clickToReadBtn.snp.centerX).offset(-5)
        }
        
        bookmarksFlyOutAnimationView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        
        flyoutSvgaPlayer.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        
        countDownIMG.snp.makeConstraints { make in
            make.top.equalTo(200)
            make.right.equalTo(-68)
            make.width.equalTo(51)
            make.height.equalTo(35)
        }
        
        jackpotBgImgView.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalTo(bookDockBgImgView.snp.bottom).offset(-2)
            make.left.equalToSuperview().offset(16)
            make.bottom.equalToSuperview()
        }
        
        jackpotTitleImgView.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalTo(jackpotBgImgView).offset(-30)
        }
        
//        winPercentageBtn.snp.makeConstraints { make in
//            make.centerX.equalToSuperview()
//            make.top.equalTo(jackpotTitleImgView.snp.bottom)
//        }
//
//        winPercentageBtn.si.imagePosition(at: .right, space: 3)
     
        winPrizeInfoView.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.bottom.equalToSuperview().offset(-5)
            make.height.equalTo(54)
        }
        
    }
    
    // MARK: 控件
    // 使用 xx积分 翻阅
    lazy var useIntegralLabel = UILabel.label(.xRegular(12.fit), textColor: .black, text: "")
    // 参与 xx次
    lazy var joinCountLabel = UILabel.label(.xRegular(10.fit), textColor: .x333333, text: "")
    
    // 放置书的平台view
    private let bookDockBgImgView: UIImageView = {
        let imgView = UIImageView(image: R.image.bookDockBg())
        imgView.isUserInteractionEnabled = true
        return imgView
    }()
    
    // 活动未开始or活动已结束 标题图片
    private let activityStatusImgView: UIImageView = {
        let imgView = UIImageView(image: R.image.activityNoStartTitleImg())
        imgView.isHidden = true
        return imgView
    }()
    
    // 活动状态 文字描述
    private let activityStatusLabel: UILabel = {
        let label = UILabel()
        label.font = .sBold14
        return label
    }()
    
    // 书的状态 图片（未开始/进行中/已结束）
    private let bookStatusImgView: UIImageView = {
        let imgView = UIImageView(image: R.image.prepareReadBook())
        imgView.isUserInteractionEnabled = true
        imgView.isHidden = true
        return imgView
    }()
    
    // 放svga动画的view -- 翻书+书签飞出动画
    private lazy var bookmarksFlyOutAnimationView: UIView = {
        let view = UIView()
        view.isHidden = true
        return view
    }()
    
    // 点击翻阅 按钮
    private lazy var clickToReadBtn: NoHighlightButton = {
        let btn = NoHighlightButton()
        btn.tag = 1
        btn.setBackgroundImage(R.image.integral_detail_click_top(), for: .normal)
        btn.addAction(1) { _ in
            self.clickToReadEvents(tag: btn.tag)
        }

        let tipLable = UILabel.label(.xMedium(12), textColor: UIColor.adapterColor("#333333"), text: "翻阅一次")
        btn.addSubviews([tipLable, self.minusIntegralLabel])
        tipLable.snp.makeConstraints { make in
            make.bottom.equalTo(btn.snp.centerY).offset(-1)
            make.centerX.equalToSuperview()
        }

        minusIntegralLabel.snp.makeConstraints { make in
            make.top.equalTo(btn.snp.centerY).offset(-2)
            make.centerX.equalToSuperview()
        }

        return btn
    }()

    private lazy var thirdClickToReadBtn: NoHighlightButton = {
        let btn = NoHighlightButton()
        btn.tag = 3
        btn.setBackgroundImage(R.image.integral_detail_click_bottom(), for: .normal)
        btn.addAction(1) { _ in
            self.clickToReadEvents(tag: btn.tag)
        }

        let tipLable = UILabel.label(.xMedium(11), textColor: UIColor.adapterColor("#046626"), text: "连翻三次")
        btn.addSubviews([tipLable, self.thirdMinusIntegralLabel])
        tipLable.snp.makeConstraints { make in
            make.bottom.equalTo(btn.snp.centerY).offset(-2)
            make.centerX.equalToSuperview()
        }

        thirdMinusIntegralLabel.snp.makeConstraints { make in
            make.top.equalTo(btn.snp.centerY).offset(-3)
            make.centerX.equalToSuperview()
        }
        return btn
    }()

    private lazy var tenClickToReadBtn: NoHighlightButton = {
        let btn = NoHighlightButton()
        btn.tag = 10
        btn.setBackgroundImage(R.image.integral_detail_click_bottom(), for: .normal)
        btn.addAction(1) { _ in
            self.clickToReadEvents(tag: btn.tag)
        }
        let tipLable = UILabel.label(.xMedium(11), textColor: UIColor.adapterColor("#046626"), text: "连翻十次")
        btn.addSubviews([tipLable, self.tenMinusIntegralLabel, markImageView, markLabel])
        tipLable.snp.makeConstraints { make in
            make.bottom.equalTo(btn.snp.centerY).offset(-2)
            make.centerX.equalToSuperview()
        }

        tenMinusIntegralLabel.snp.makeConstraints { make in
            make.top.equalTo(btn.snp.centerY).offset(-3)
            make.centerX.equalToSuperview()
        }

        markLabel.snp.makeConstraints { make in
            make.centerY.equalTo(btn.snp.top)
            make.centerX.equalTo(btn.snp.right).offset(-10)
        }
        markImageView.snp.makeConstraints { make in
            make.edges.equalTo(markLabel)
        }
        return btn
    }()

    lazy var minusIntegralLabel : UILabel = {
        let lable = UILabel.label(.xRegular(8), textColor: UIColor.adapterColor("##515151"), text: "消耗30积分")
        return lable
    }()

    lazy var thirdMinusIntegralLabel : UILabel = {
        let lable = UILabel.label(.xRegular(8), textColor: UIColor.adapterColor("##515151"), text: "消耗80积分")
        return lable
    }()

    lazy var tenMinusIntegralLabel : UILabel = {
        let lable = UILabel.label(.xRegular(8), textColor: UIColor.adapterColor("##515151"), text: "消耗120积分")
        return lable
    }()

    lazy var markLabel: PaddingLabel = {

        let label = PaddingLabel()
        label.font = .xMedium(8)
        label.textColor = UIColor.adapterColor("#C37510")
        label.text = "连抽更划算!"
        label.textInsets = UIEdgeInsets(top: 2, left: 6, bottom: 2, right: 6)
        label.isHidden = true

        return label
    }()

    lazy var markImageView = UIImageView(image: R.image.integral_detail_mark()).then { imageView in
        imageView.isHidden = true
    }

    private lazy var clickView: UIView = UIView()
    
    // 抽奖活动奖池bg
    private let jackpotBgImgView: UIImageView = {
        let imgView = UIImageView(image: R.image.jackpotBg())
        imgView.isUserInteractionEnabled = true
        return imgView
    }()
    
    // 抽奖活动奖池标题imgView
    lazy var jackpotTitleImgView = UIImageView().then { (imgView) in
        imgView.image = R.image.jackpotTitleBg()
        let label = UILabel.label(.sBold14, textColor: .black, text: "奖品池")
        label.textAlignment = .center
        imgView.addSubview(label)
        label.snp.makeConstraints { make in
            make.centerX.equalToSuperview().offset(-2)
            make.centerY.equalToSuperview().offset(-3)
        }
    }
    
    // 中奖概率说明 按钮
    private lazy var winPercentageBtn: UIButton = {
        let btn = UIButton()
        btn.setTitle("中奖概率说明", for: .normal)
        btn.setImage(R.image.blackArrow(), for: .normal)
        btn.setTitleColor(.black, for: .normal)
        btn.titleLabel?.font = .xRegular(11.fit)
        btn.addTarget(self, action: #selector(winPercentageIntroduceEvents), for: .touchUpInside)
        return btn
    }()
    
    // 底部中奖信息轮播view
    lazy var winPrizeInfoView: IntegralActivityWinPrizeInfoView = {
        let view = IntegralActivityWinPrizeInfoView()
        view.isHidden = true
        return view
    }()
    
    // 奖池view（>=6个）
    lazy var prizeCollectionView: IntegralActivityPrizeScrollView = {
        let view = IntegralActivityPrizeScrollView()
        view.isHidden = true
        return view
    }()
    
    // 奖池view（<=5个）
    lazy var prizePoolView: IntegralActivityPrizePoolView = {
        let view = IntegralActivityPrizePoolView()
        view.isHidden = true
        return view
    }()
    
    // svga播放器 -- 翻书+书签
    private lazy var flyoutSvgaPlayer: SVGAPlayer = {
        let player = SVGAPlayer()
        player.loops = 1
        player.clearsAfterStop = true
        player.delegate = self
        player.isHidden = true
        return player
    }()

    lazy var countDownLabel: IntegralCountDownLabel = {
        let label = IntegralCountDownLabel()
        label.textColor = UIColor.adapterColor("#006807")
        label.font = .xbarlowSemiBoldItalic(17)
        label.block = { [weak self] in
            guard let self = self else { return }

            UIView.animateKeyframes(withDuration: 0.3, delay: 0, options: [.calculationModeLinear], animations: {
                self.countDownIMG.transform =  CGAffineTransform(scaleX: 0.001, y: 0.001)
            }) { (_) in
                self.countDownIMG.isHidden = true
                self.countDownIMG.transform = CGAffineTransform.identity
            }
        }
        return label
    }()

    lazy var countDownIMG: UIImageView = {

        let imageView = UIImageView(image: R.image.integral_detail_animation_bg())
        let lable = UILabel.label(.xbarlowSemiBoldItalic(14), textColor: UIColor.adapterColor("#006807"), text: "x")
        imageView.addSubviews([lable, countDownLabel])
        lable.snp.makeConstraints { make in
            make.left.equalTo(16)
            make.bottom.equalTo(-12)
        }
        countDownLabel.snp.makeConstraints { make in
            make.left.equalTo(lable.snp.right).offset(2)
            make.bottom.equalTo(lable).offset(1)
        }
        imageView.isHidden = true

        return imageView

    }()
}

// MARK: SVGA动画 代理方法
extension IntegralActivityLotteryDrawCell: SVGAPlayerDelegate {
    func svgaPlayerDidAnimated(toPercentage percentage: CGFloat) {
        if percentage > 0.01 && isStartSvga == false {
            self.bookStatusImgView.isHidden = true
            isStartSvga = true
        }
        
        if percentage > 0.96 && isShowPopView == false {
            isShowPopView = true

            let data = self.lotteryModel
            if data.clickTag == 3 || data.clickTag == 10 {
                //TODO: -展示抽奖结果
                let virtualAlertView = IntegralActivityMoreLuckyPopView.initWithType(type: data.clickTag == 3 ? .three : .ten)
                self.si.getCurrentVC()?.view.addSubview(virtualAlertView)
                virtualAlertView.snp.makeConstraints { (make) in
                    make.edges.equalToSuperview()
                }
                virtualAlertView.configData(data)
                virtualAlertView.show()
                return
            }
            
            if data.hasHit == false {
                // 小弹窗
                let virtualAlertView = IntegralActivityWinVirtualPopView()
                self.si.getCurrentVC()?.view.addSubview(virtualAlertView)
                virtualAlertView.snp.makeConstraints { (make) in
                    make.edges.equalToSuperview()
                }
                virtualAlertView.configData(data)
                virtualAlertView.show()
            } else {
                if let type = data.prizeType["value"] as? String {
                    if type == "ELECTRONIC_CARD" || type == "INTEGRAL" || type == "COUPON" {
                        // 小弹窗
                        let virtualAlertView = IntegralActivityWinVirtualPopView()
                        self.si.getCurrentVC()?.view.addSubview(virtualAlertView)
                        virtualAlertView.snp.makeConstraints { (make) in
                            make.edges.equalToSuperview()
                        }
                        virtualAlertView.configData(data)
                        virtualAlertView.show()
                    } else if type == "CUSTOM" || type == "REAL" {
                        // 大弹窗
                        let entityAlertView = IntegralActivityWinEntityPopView()
                        self.si.getCurrentVC()?.view.addSubview(entityAlertView)
                        entityAlertView.snp.makeConstraints { (make) in
                            make.edges.equalToSuperview()
                        }
                        entityAlertView.configData(data)
                        entityAlertView.show()
                    } else if type == "AGAIN" {
                        // 再抽一次
                        let luckDrawAgainView = IntegralActivityLuckDrawAgainPopView()
                        self.si.getCurrentVC()?.view.addSubview(luckDrawAgainView)
                        luckDrawAgainView.snp.makeConstraints { (make) in
                            make.edges.equalToSuperview()
                        }
                        luckDrawAgainView.againBlock = { [weak self] in
                            self?.clickToReadEvents(tag: 1)
                            // 令牌用完置空
                            self?.lotteryModel.againToken = ""
                        }
                        luckDrawAgainView.abandonBlock = { [weak self] in
                            self?.viewModel.abandonLuckDrawAgain(againToken: self?.lotteryModel.againToken ?? "")
                            // 令牌用完置空
                            self?.lotteryModel.againToken = ""
                        }
                        luckDrawAgainView.show()
                    }
                }
            }
            
        }
    }
    
    func svgaPlayerDidFinishedAnimation(_ player: SVGAPlayer!) {
        
        self.flyoutSvgaPlayer.stopAnimation()
        self.flyoutSvgaPlayer.isHidden = true
        self.bookmarksFlyOutAnimationView.isHidden = true
        bookStatusImgView.isHidden = false
        clickView.isHidden = false

        isStartSvga = false
        isShowPopView = false
    }
}

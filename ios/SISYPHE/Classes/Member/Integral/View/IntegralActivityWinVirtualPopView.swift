//
//  IntegralActivityWinVirtualPopView.swift
//  SISYPHE
//
//  Created by 张晨曦 on 2022/7/25.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//  积分抽奖活动 - 虚拟中奖（一二三等奖）

import func SiSYPHEBase.QSafeHeightBottom
import let SiSYPHEBase.QWidthScreen
import SiSYPHEUrlRoutes
import UIKit


class IntegralActivityWinVirtualPopView: UIView {
    
    // 进 卡包 用的
    let cardViewModel = CardViewModel()
    let realNameViewModel = RealNameViewModel()
    private var submitView: RealNameSubmitView?
    // 抽奖奖品model
    var lotteryModel = LotteryDrawListModel()
    
    override init(frame: CGRect) {
        super.init(frame: frame)
                
        backgroundColor = .clear

        addSubview(maskBgView)
        addSubview(contentBgImgView)
        addSubview(headerBgImgView)
        addSubview(footerBgImgView)
        
        headerBgImgView.addSubview(titleImgView)
        headerBgImgView.addSubview(titleLabel)
        
        contentBgImgView.addSubview(prizeNameLabel)
        contentBgImgView.addSubview(tipsLabel)
        contentBgImgView.addSubview(exchangeCodeView)
        exchangeCodeView.addSubview(codeLabel)
        exchangeCodeView.addSubview(copyBtn)
        contentBgImgView.addSubview(prizeImgView)
        contentBgImgView.addSubview(msgLabel)
        contentBgImgView.addSubview(bottomBtn)
        
        setUI()
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    // MARK: 数据配置
    func configData(_ model: LotteryDrawListModel) {
        self.lotteryModel = model
        
        if let value = model.prizeGrade["value"] as? String {
            if value == "ONE" {
                titleImgView.image = R.image.firstTwoLine()
                titleLabel.textColor = UIColor.init(hexString: "#6D0000")
                headerBgImgView.image = R.image.redBgHead()
                contentBgImgView.si.setOSSImage("redBgContent")
                footerBgImgView.image = R.image.redBgFoot()
            } else if value == "TWO" {
                titleImgView.image = R.image.secondTwoLine()
                titleLabel.textColor = UIColor.init(hexString: "#542F00")
                headerBgImgView.image = R.image.yellowBgHead()
                contentBgImgView.si.setOSSImage("yellowBgContent")
                footerBgImgView.image = R.image.yellowBgFoot()
            } else {
                titleImgView.image = R.image.thirdTwoLine()
                titleLabel.textColor = UIColor.init(hexString: "#053C25")
                headerBgImgView.image = R.image.greenBgHead()
                contentBgImgView.si.setOSSImage("greenBgContent")
                footerBgImgView.image = R.image.greenBgFoot()
            }
        }
        
        if model.hasHit == false { // 谢谢参与
            titleLabel.text = model.name
            msgLabel.text = model.hitShow
            msgLabel.font = .sBold(14)
            prizeImgView.image = R.image.thanksForJoin()
            bottomBtn.setTitle("我知道了", for: .normal)
            exchangeCodeView.isHidden = true
            tipsLabel.isHidden = true
            msgLabel.snp.remakeConstraints { make in
                make.centerX.equalToSuperview()
                make.top.equalTo(titleLabel.snp.bottom).offset(30)
            }
            
            let topMargin = model.hitShow.count > 0 ? 50 : 25
            
            if QWidthScreen == 428 {
                let height = 210 * 106 / 171
                
                prizeImgView.snp.remakeConstraints { make in
//                    make.top.equalTo(titleLabel.snp.bottom).offset(100)
                    make.top.equalTo(titleLabel.snp.bottom).offset(topMargin + 50)
                    make.centerX.equalToSuperview()
                    make.width.equalTo(210)
                    make.height.equalTo(height)
                }
                
                contentBgImgView.snp.remakeConstraints { (make) in
                    make.centerX.equalToSuperview()
                    make.left.equalToSuperview().offset(38)
                    make.height.equalTo(360)
                    make.top.equalTo(headerBgImgView.snp.bottom).offset(-1)
                }
            } else {
                prizeImgView.snp.remakeConstraints { make in
//                    make.top.equalTo(titleLabel.snp.bottom).offset(75)
                    make.top.equalTo(titleLabel.snp.bottom).offset(topMargin + 25)
                    make.centerX.equalToSuperview()
                }
                
                contentBgImgView.snp.remakeConstraints { (make) in
                    make.centerX.equalToSuperview()
                    make.left.equalToSuperview().offset(38)
                    make.height.equalTo(300)
                    make.top.equalTo(headerBgImgView.snp.bottom).offset(-1)
                }
            }

        } else {
            let value = model.prizeType["value"] as? String
            if value == "INTEGRAL" || value == "COUPON" {  // 积分 or 优惠券
                exchangeCodeView.isHidden = true
                tipsLabel.text = "即将发放至您的账户，或有延迟请耐心等待"
                prizeImgView.snp.remakeConstraints { make in
                    make.centerX.equalToSuperview()
                    make.top.equalTo(tipsLabel.snp.bottom).offset(10)
                    make.width.height.equalTo(168)
                }
                contentBgImgView.snp.remakeConstraints { (make) in
                    make.centerX.equalToSuperview()
                    make.left.equalToSuperview().offset(38)
                    make.height.equalTo(390)
                    make.top.equalTo(headerBgImgView.snp.bottom).offset(-3)
                }
                
                if QSafeHeightBottom() > 0 {
                    headerBgImgView.snp.remakeConstraints { (make) in
                        make.centerX.equalToSuperview()
                        make.left.equalToSuperview().offset(38)
                        make.top.equalToSuperview().offset(140)
                        make.height.equalTo(150)
                    }
                } else {
                    headerBgImgView.snp.remakeConstraints { (make) in
                        make.centerX.equalToSuperview()
                        make.left.equalToSuperview().offset(38)
                        make.top.equalToSuperview().offset(60)
                        make.height.equalTo(150)
                    }
                }
                
                prizeNameLabel.text = model.name
                msgLabel.text = model.hitShow
                prizeImgView.si.loadImagePath(path: model.imgUrl, placeholder: R.image.prizePoolGoods_Placeholder(), true)
                
            } else if value == "ELECTRONIC_CARD" { // 电子兑换卡
                exchangeCodeView.isHidden = false
                tipsLabel.text = "请复制以下兑换码，前往“我的卡包”进行兑换"
                prizeNameLabel.text = model.name
                msgLabel.text = model.hitShow
                prizeImgView.snp.remakeConstraints { make in
                    make.centerX.equalToSuperview()
                    make.top.equalTo(exchangeCodeView.snp.bottom).offset(1)
                    make.width.height.equalTo(168)
                }
                msgLabel.snp.remakeConstraints { make in
                    make.centerX.equalToSuperview()
                    make.top.equalTo(prizeImgView.snp.bottom).offset(20)
                }
                contentBgImgView.snp.remakeConstraints { (make) in
                    make.centerX.equalToSuperview()
                    make.left.equalToSuperview().offset(38)
                    make.height.equalTo(420)
                    make.top.equalTo(headerBgImgView.snp.bottom).offset(-3)
                }
                if QSafeHeightBottom() > 0 {
                    headerBgImgView.snp.remakeConstraints { (make) in
                        make.centerX.equalToSuperview()
                        make.left.equalToSuperview().offset(38)
                        make.top.equalToSuperview().offset(140)
                        make.height.equalTo(150)
                    }
                } else {
                    headerBgImgView.snp.remakeConstraints { (make) in
                        make.centerX.equalToSuperview()
                        make.left.equalToSuperview().offset(38)
                        make.top.equalToSuperview().offset(40)
                        make.height.equalTo(150)
                    }
                }
                
                prizeImgView.si.loadImagePath(path: model.imgUrl, placeholder: R.image.prizePoolGoods_Placeholder(), true)
                bottomBtn.setTitle("前往“我的卡包”兑换", for: .normal)
                // 兑换码
                var codeText = model.redeemCode
                let start = codeText.index(codeText.startIndex, offsetBy: 0)
                let end = codeText.index(codeText.endIndex, offsetBy: -5)
                codeText.replaceSubrange(start...end, with: String(repeating: "*", count: codeText.count - 4))
                
                let attributedName = NSMutableAttributedString(string: "\("兑换码 ")\(codeText)")
                let attributes: [NSAttributedString.Key: Any] = [.foregroundColor: UIColor.x333333]
                attributedName.addAttributes(attributes, range: NSRange(location: 4,
                                                                        length: codeText.count))
                codeLabel.attributedText = attributedName
            }
        }
    }
    
    func setUI() {
        maskBgView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        
        headerBgImgView.snp.makeConstraints { (make) in
            make.centerX.equalToSuperview()
            make.left.equalToSuperview().offset(38)
            make.top.equalToSuperview().offset(140)
            make.height.equalTo(150)
        }
        
        contentBgImgView.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.left.equalToSuperview().offset(38)
            make.top.equalTo(headerBgImgView.snp.bottom).offset(-3)
            make.height.equalTo(250)
        }
        
        footerBgImgView.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.left.equalToSuperview().offset(38)
            make.top.equalTo(contentBgImgView.snp.bottom).offset(-2)
        }
        
        titleImgView.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.centerY.equalTo(titleLabel)
        }
        
        titleLabel.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.bottom.equalToSuperview().offset(-1)
        }
        
        prizeNameLabel.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalToSuperview().offset(25)
            make.left.equalToSuperview().offset(12)
            make.right.equalToSuperview().inset(12)
        }
        
        tipsLabel.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalTo(prizeNameLabel.snp.bottom).offset(12)
        }
        
        exchangeCodeView.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalTo(tipsLabel.snp.bottom).offset(10)
            make.width.equalTo(200)
            make.height.equalTo(38)
        }
        
        codeLabel.snp.makeConstraints { make in
            make.centerY.equalToSuperview().offset(-2)
            make.left.equalToSuperview().offset(12)
        }
        
        copyBtn.snp.makeConstraints { make in
            make.centerY.equalToSuperview().offset(-2)
            make.right.equalToSuperview().offset(-8)
        }
        copyBtn.si.setEnlargeEdge(top: 5, bottom: 5, left: 5, right: 5)
        
        prizeImgView.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalTo(exchangeCodeView.snp.bottom).offset(1)
            make.height.width.equalTo(168)
        }
        
        msgLabel.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalTo(prizeImgView.snp.bottom).offset(17)
        }
        
        bottomBtn.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.left.equalToSuperview().offset(17)
            make.bottom.equalToSuperview().offset(-5)
            make.height.equalTo(44)
        }
    }
    
    // MARK: 点击事件
    @objc func tapMask() {
        dismiss()
    }
    
    @objc func copyEvents() {
        let pasteboard = UIPasteboard.general
        pasteboard.string = self.lotteryModel.redeemCode
        QToast(message: "复制成功")
    }
    
    @objc func bottomBtnEvents() {
        if lotteryModel.hasHit == false { // 没中奖
            dismiss()
        }
        
        // 中奖
        let value = lotteryModel.prizeType["value"] as? String
        if value == "INTEGRAL" {  // 积分
            if QLink.hasJumpLogin() {
                QLink.link(IntegralDetailVC())
            }
            Tracker.track(event: SysAnalyticsUpdateEventName.xxfme_integral.rawValue)
        } else if value == "COUPON" { // 优惠券
            routeToURL(SiSYPHEURLPathMap.routeUserCouponList.rawValue)
        } else if value == "ELECTRONIC_CARD" { // 电子兑换卡
            goToCardBag()
        }
    }
    
    private func goToCardBag() {
        if QLink.hasJumpLogin() {
            self.cardViewModel.queryCardAlertProtocolsRecord { [weak self] status in
                guard let self = self else { return }
                
                if status && SiSYPHEAuth.realNameAuthentication { // 两个条件都满足，进入我的卡包
                    self.cardViewModel.queryElectronicsCardStatus { status in
                        let cardListVC = CardsListController()
                        cardListVC.isSingleAddCard = status
                        QLink.link(cardListVC)
                    }
                } else { // 只要有一个不满足，关闭当前页面，返回 我的tab
                    self.dismiss()
                    QLink.linkHome(index: TabbarEnum.mine.rawValue)
                }
            }
        }
    }

    // MARK: 控件
    lazy var maskBgView: UIView = {
        let view = UIView()
        view.backgroundColor = .xBlack(0.2)
        view.isUserInteractionEnabled = true
        view.addGestureRecognizer(UITapGestureRecognizer(target: self, action: #selector(tapMask)))
        return view
    }()
    
    // 三段式背景图片
    lazy var headerBgImgView: UIImageView = {
        let imgView = UIImageView()
        imgView.image = R.image.greenBgHead()
        return imgView
    }()
    
    lazy var contentBgImgView: UIImageView = {
        let imgView = UIImageView(ossImageName: "greenBgContent")
        imgView.isUserInteractionEnabled = true
        return imgView
    }()
    
    lazy var footerBgImgView: UIImageView = {
        let imgView = UIImageView()
        imgView.image = R.image.greenBgFoot()
        return imgView
    }()
    
    private lazy var titleImgView: UIImageView = {
        let imgView = UIImageView()
        imgView.image = R.image.thirdTwoLine()
        return imgView
    }()
    
    private let titleLabel: UILabel = {
        let label = UILabel()
        label.text = "恭喜中奖"
        label.font = .sBold18
        label.textColor = UIColor.init(hexString: "#053C25")
        return label
    }()
    
    // 奖品名称
    private let prizeNameLabel: UILabel = {
        let label = UILabel()
        label.font = .xMedium(16.fit)
        label.textColor = .x046626
        label.textAlignment = .center
        return label
    }()
    
    private let tipsLabel: UILabel = {
        let label = UILabel()
        label.font = .xRegular(12.fit)
        label.textColor = .x7A7A7A
        return label
    }()
    
    // 虚拟奖品图片
    private let prizeImgView: UIImageView = {
        let imgView = UIImageView()
        return imgView
    }()
    
    // 兑换码view
    private let exchangeCodeView: UIImageView = {
        let imgView = UIImageView(image: R.image.exchangeCodeBg())
        imgView.isUserInteractionEnabled = true
        return imgView
    }()
    
    private let codeLabel: UILabel = {
        let label = UILabel()
        label.font = .xRegular(12.fit)
        label.textColor = .x7A7A7A
        return label
    }()
    
    private lazy var copyBtn: UIButton = {
        let btn = UIButton()
        btn.setBackgroundImage(R.image.copyBtn(), for: .normal)
        btn.addTarget(self, action: #selector(copyEvents), for: .touchUpInside)
        return btn
    }()
    
    // 底部寄语
    private let msgLabel: UILabel = {
        let label = UILabel()
        label.font = .sBold(13.fit)
        label.textColor = UIColor.init(hexString: "#532F00")
        label.backgroundColor = UIColor.init(patternImage: R.image.msgBg()!)
        return label
    }()
    
    // 底部btn
    private lazy var bottomBtn: UIButton = {
        let btn = UIButton()
        btn.backgroundColor = .x046626
        btn.layer.cornerRadius = 4
        btn.layer.masksToBounds = true
        btn.addTarget(self, action: #selector(bottomBtnEvents), for: .touchUpInside)
        btn.setTitle("去查看", for: .normal)
        btn.titleLabel?.font = .xMedium(14)
        btn.setTitleColor(.white, for: .normal)
        return btn
    }()
}

extension IntegralActivityWinVirtualPopView {
    
    private func dismiss() {
        UIView.animate(withDuration: 0.2) {
            self.backgroundColor = .clear
            self.alpha = 0
        } completion: { _ in
            self.removeFromSuperview()
        }
    }

    func show() {
        backgroundColor = UIColor.init(white: 0, alpha: 0.5)
        self.alpha = 0
        UIView.animate(withDuration: 0.2) {
            self.alpha = 1
        }
    }
}

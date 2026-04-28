//
//  ShareCardModuleView.swift
//  SISYPHE
//
//  Created by 王科茗 on 2023/12/4.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import SnapKit


class ShareCardModuleView: UIView {
    var timer: Timer? // 倒计时计时器
    
    lazy var imageBackView = UIView().then { imageView in
    }
    
    lazy var cardImageView = UIImageView().then { imageView in
        imageView.cornerRadius = 8
    }
    
    lazy var familyCardImgView = UIImageView().then { view in
        view.image = UIImage.init(named: "receive_success_card")
    }
    
    lazy var cornorImageView = UIImageView().then { imageView in
        imageView.image = UIImage.init(named: "book_cornor_img")
    }
    
    lazy var titleLabel = UILabel().then { label in
        label.qk.setProperty(font: .xSemibold(18.7), title: "还差一步，即可完成赠送", fontColor: .x333333)
    }
    
    lazy var subTitleLabel = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(14.5), title: "请分享给TA，让TA来领取吧！", fontColor: .black)
    }

    lazy var countDownTimeLabel = UILabel().then { label in
        label.qk.setProperty(font: .xMedium(12.5), title: "请分享给TA，让TA来领取吧！", fontColor: .adapterColor("#5D856B"))
    }
    
    lazy var copyButton = UIButton().then { (button) in
        button.cornerRadius = 22
        button.titleLabel?.font = .xSemibold(16)
        button.setTitleColor(.x046626, for: .normal)
        button.setTitle("复制链接", for: .normal)
        button.borderWidth = 1
        button.borderColor = .x046626
        button.addTarget(self, action: #selector(copyUrlClick), for: .touchUpInside)
    }
    
    lazy var weixinShareButton = UIButton().then { (button) in
        button.cornerRadius = 22
        button.titleLabel?.font = .xSemibold(16)
        button.setTitleColor(.white, for: .normal)
        button.setTitle("微信分享", for: .normal)
        button.si.backgroundColor(.x046626, for: .normal)
        button.addTarget(self, action: #selector(shareClick), for: .touchUpInside)
    }
    
    lazy var toastLabelView = UILabel().then { view in
        view.backgroundColor = .xBlack(0.8)
        view.qk.setProperty(font: .xRegular(16), title: "复制成功\n去发送给对方即可", fontColor: .white)
        view.cornerRadius = 8
        view.numberOfLines = 0
        view.si.lineHeight(29,.center)
        view.alpha = 0
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        layoutUI()
    }
    
//    var cardListModel: CardListModel = CardListModel() {
//        didSet {
//            cardImageView.exp_loadImagePath(path: cardListModel.frontImgAddr, placeholder: R.image.cards_list_preload())
//        }
//    }
    
    var cardSuccessModel: CardGiftModel = CardGiftModel() {
        didSet {
            cardImageView.si.loadImagePath(path: cardSuccessModel.frontImgAddr, placeholder: R.image.cards_list_preload())
            self.timer?.invalidate()
            self.timer = nil
            self.timer = Timer(timeInterval: 1.0, target: self, selector: #selector(timerFired), userInfo: nil, repeats: true)
            if let timer = self.timer {
                RunLoop.current.add(timer, forMode: .common)
                timer.fire()
            }
        }
    }
    
    @objc func timerFired() {
        let date = NSDate().timeIntervalSince1970
        var tempTime: Int64 = Int64(cardSuccessModel.expirationTime - date)
        
        if tempTime <= 0 {
            self.countDownTimeLabel.text = "已失效"
            return
        }
        
        //小时计算
        // 时
        let hour = tempTime / 3600
        tempTime = tempTime % 3600
        // 分
        let minute = tempTime / 60
        tempTime = tempTime % 60
        // 秒
        let second = tempTime
        let hourString = String(format: "%.2d", hour)
        let minuteString = String(format: "%.2d", minute)
        let secondString = String(format: "%.2d", second)
    
        let text = "领取有效期  \(hourString) : \(minuteString) : \(secondString)"
        self.countDownTimeLabel.text = text
    }
    
    @objc func copyUrlClick() {
        UIPasteboard.general.string = cardSuccessModel.url
        self.show()
    }
    
    @objc func shareClick() {
        CardGiftViewModel.shareToFamily(shareUrl: cardSuccessModel.url, userName: "\(cardSuccessModel.nickName)(\(cardSuccessModel.name))") { falg in
            if falg {
                QToast(message: "分享成功!")
            } else {
                QToast(message: "分享失败!")
            }
        }
    }
    
    func layoutUI() {
        clipsToBounds = true
        addSubview(imageBackView)
        imageBackView.snp.makeConstraints { make in
            make.centerX.equalToSuperview() 
            make.size.equalTo(CGSize(width: 317, height: 200).fit)
            make.top.equalTo(65)
        }
        imageBackView.addSubview(cardImageView)
        imageBackView.layer.masksToBounds = false
        imageBackView.layer.shadowColor = UIColor.xBlack(0.1).cgColor
        imageBackView.layer.shadowOffset = CGSize(width: -2, height: 1)
        imageBackView.layer.shadowRadius = 5
        imageBackView.layer.shadowOpacity = 1.0
        imageBackView.layer.cornerRadius = 8
        
        cardImageView.snp.makeConstraints { make in
            make.edges.equalTo(imageBackView)
        }
        
        addSubview(familyCardImgView)
        familyCardImgView.snp.makeConstraints { make in
            make.right.equalTo(imageBackView).offset(6.24.fit)
            make.top.equalTo(imageBackView).offset(13.fit)
            make.size.equalTo(CGSize(width: 56, height: 30).fit)
        }
        
        let topView = UIView()
        topView.backgroundColor = .adapterColor("#EAF6E6")
        let bottomView = UIView()
        bottomView.backgroundColor = .adapterColor("#EAF6E6")
        addSubview(topView)
        addSubview(bottomView)
        topView.snp.makeConstraints { make in
            make.width.height.equalTo(96.fit)
            make.right.equalTo(imageBackView.snp.left).offset(32.fit)
            make.bottom.equalTo(imageBackView.snp.top).offset(32.fit)
        }
        bottomView.snp.makeConstraints { make in
            make.width.height.equalTo(96.fit)
            make.left.equalTo(imageBackView.snp.right).offset(-32.fit)
            make.top.equalTo(imageBackView.snp.bottom).offset(-32.fit)
        }

        let rotationAngle: CGFloat = CGFloat.pi / 4
        let rotationTransform = CGAffineTransform(rotationAngle: rotationAngle)
        topView.transform = rotationTransform
        bottomView.transform = rotationTransform
        
        let lineOneView = UIView()
        lineOneView.backgroundColor = .adapterColor("#90957D",0.3)
        let lineTwoView = UIView()
        lineTwoView.backgroundColor = .adapterColor("#90957D",0.3)
        let lineThreeView = UIView()
        lineThreeView.backgroundColor = .adapterColor("#90957D",0.3)
        addSubviews([lineOneView,lineTwoView,lineThreeView])
        
        addSubviews([titleLabel,subTitleLabel,countDownTimeLabel])
        titleLabel.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalTo(imageBackView.snp.bottom).offset(46.5)
            make.height.equalTo(26)
        }
        
        lineOneView.snp.makeConstraints { make in
            make.left.equalTo(16)
            make.right.equalTo(-16)
            make.top.equalTo(titleLabel.snp.bottom).offset(8)
            make.height.equalTo(0.5)
        }
        
        subTitleLabel.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalTo(titleLabel.snp.bottom).offset(21)
            make.height.equalTo(23)
        }
        
        lineTwoView.snp.makeConstraints { make in
            make.left.equalTo(16)
            make.right.equalTo(-16)
            make.top.equalTo(subTitleLabel.snp.bottom).offset(8)
            make.height.equalTo(0.5)
        }
        
        countDownTimeLabel.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalTo(subTitleLabel.snp.bottom).offset(27)
            make.height.equalTo(17)
        }
        
        lineThreeView.snp.makeConstraints { make in
            make.left.equalTo(16)
            make.right.equalTo(-16)
            make.top.equalTo(countDownTimeLabel.snp.bottom).offset(8)
            make.height.equalTo(0.5)
        }
        
        addSubview(copyButton)
        addSubview(weixinShareButton)
        copyButton.snp.makeConstraints { make in
            make.left.equalTo(44.fit)
            make.height.equalTo(44)
            make.top.equalTo(lineThreeView.snp.bottom).offset(35)
        }
        
        weixinShareButton.snp.makeConstraints { make in
            make.right.equalTo(-44.fit)
            make.height.equalTo(44)
            make.top.equalTo(lineThreeView.snp.bottom).offset(35)
            make.left.equalTo(copyButton.snp.right).offset(20.fit)
            make.width.equalTo(copyButton)
        }
        
        addSubview(cornorImageView)
        cornorImageView.snp.makeConstraints { make in
            make.bottom.left.equalToSuperview()
            make.size.equalTo(CGSize(width: 118, height: 80).fit)
        }
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    func show() {
        guard let window = UIWindow.key else {
            return
        }
        // 将 Toast 添加到 window 上
        window.addSubview(toastLabelView)
        toastLabelView.snp.makeConstraints { make in
            make.center.equalToSuperview()
            make.size.equalTo(CGSize(width: 189, height: 107))
        }

        // 使用动画显示 Toast
        UIView.animate(withDuration: 0.3, animations: {
            self.toastLabelView.alpha = 1
        }, completion: { _ in
            // 使用延时隐藏 Toast
            self.hide()
        })
    }

    func hide() {
        UIView.animate(withDuration: 0.3, delay: 2, animations: {
            self.toastLabelView.alpha = 0
        }, completion: { _ in
            // 从父视图移除 Toast
            self.toastLabelView.removeFromSuperview()
        })
    }
}


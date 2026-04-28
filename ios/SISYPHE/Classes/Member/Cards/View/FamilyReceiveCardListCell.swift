//
//  FamilyReceiveCardListCell.swift
//  SISYPHE
//
//  Created by 王科茗 on 2023/12/5.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QWidthScreen
import UIKit
import DynamicBlurView
import let SiSYPHEBase.kMargin


class FamilyReceiveCardListCell: UITableViewCell {
    var timer: Timer?
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.backgroundColor = UIColor.clear
        self.selectionStyle = .none
        self.viewLayout()
    }

    override func layoutSubviews() {
        super.layoutSubviews()
    }
    
    lazy var blurView: DynamicBlurView = {
        let blurView = DynamicBlurView(frame: CGRect.zero)
        blurView.blurRadius = 50
        blurView.alpha = 0.96
        blurView.cornerRadius = 8
        blurView.trackingMode = .tracking
        blurView.borderColor = .white
        blurView.borderWidth = 0.2
        return blurView
    }()

    func viewLayout() {
        contentView.addSubview(containerView)
        self.containerView.snp.makeConstraints { (maker) in
            maker.left.equalTo(kMargin)
            maker.right.equalTo(-kMargin)
            maker.top.equalTo(12)
            maker.height.equalTo(217.fit)
            maker.bottom.equalToSuperview()
        }
        
        containerView.addSubview(subLayerView)
        
        containerView.addSubview(blurView)
        blurView.snp.makeConstraints { make in
            make.left.right.bottom.equalToSuperview()
            make.height.equalTo(108.fit)
        }
        
        containerView.addSubview(infoView)
        infoView.snp.makeConstraints { make in
            make.left.right.bottom.equalToSuperview()
            make.height.equalTo(108.fit)
        }
        
//        let blurEffect = UIBlurEffect(style: .light)
//        let blurEffectView = UIVisualEffectView(effect: blurEffect)
//        blurEffectView.frame = CGRect(x: 0, y: 0, width: QWidthScreen-kMargin*2, height: 108.fit)
//        blurEffectView.alpha = 1.0
        
        
        infoView.addSubviews([headIcon, nameLabel, getLabel, timeLabel])
        headIcon.snp.makeConstraints { make in
            make.left.equalTo(16)
            make.top.equalTo(24.fit)
            make.width.height.equalTo(32.fit)
        }
        
        nameLabel.snp.makeConstraints { make in
            make.left.equalTo(headIcon.snp.right).offset(7)
            make.centerY.equalTo(headIcon)
            make.right.equalTo(-16)
        }
        
        getLabel.snp.makeConstraints { make in
            make.right.equalTo(-20)
            make.size.equalTo(CGSize(width: 80, height: 30).fit)
            make.bottom.equalTo(-16.fit)
        }
        
        timeLabel.snp.makeConstraints { make in
            make.left.equalTo(52)
            make.centerY.equalTo(getLabel)
        }
    }

    var cardListModel: FamilyWaitReceiveModel = FamilyWaitReceiveModel() {
        didSet {
            self.containerView.si.loadImagePath(path: cardListModel.frontImgAddr, placeholder: R.image.cards_list_preload()) {[weak self] image in
                self?.blurView.remove()
                self?.containerView.image = image
                self?.blurView.refresh()
            }
            headIcon.si.loadImagePath(path: cardListModel.avatarUrl, placeholder: UIImage.init(named: "avatar-enlarge-male"))
            nameLabel.text = cardListModel.displayName
            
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
        var tempTime: Int64 = Int64(cardListModel.expirationTime - date)
        
        if tempTime <= 0 {
            self.timeLabel.text = "请在00:00:00内领取"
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
        let text = "请在\(hourString):\(minuteString):\(secondString)内领取"
        self.timeLabel.text = text
    }
    
    lazy var subLayerView = UIView().then { layerView in
        layerView.frame = CGRect(x: 0, y: 0, width: QWidthScreen - kMargin * 2, height: CardDetailHeaderView.imageHight)
        layerView.alpha = 1
        // fillCode
        let bglayer1 = CAGradientLayer()
        bglayer1.colors = [UIColor(red: 0, green: 0, blue: 0, alpha: 0.00).cgColor, UIColor(red: 0, green: 0, blue: 0, alpha: 0.00).cgColor, UIColor(red: 0, green: 0, blue: 0, alpha: 0.30).cgColor, UIColor(red: 0, green: 0, blue: 0, alpha: 0.60).cgColor]
        bglayer1.locations = [0, 0.63, 0.87, 1]
        bglayer1.frame = layerView.bounds
        layerView.layer.addSublayer(bglayer1)
        bglayer1.startPoint = CGPoint(x: 0.50, y: 0.02)
        bglayer1.endPoint = CGPoint(x: 0.50, y: 0.97)
    }
    
    lazy var headIcon = UIImageView().then { (view) in
        view.cornerRadius = 16.fit
        view.borderColor = .white
        view.borderWidth = 1
    }
    
    lazy var nameLabel = UILabel().then { label in
        label.qk.setProperty(font: .xMedium(16.fit), title: "", fontColor: .white)
    }
    
    lazy var getLabel = UILabel().then { label in
        label.backgroundColor = .white
        label.qk.setProperty(font: .xMedium(14.fit), title: "点击领取", fontColor: .x046626)
        label.cornerRadius = 15.fit
        label.textAlignment = .center
    }
    
    lazy var timeLabel = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(12.fit), title: "", fontColor: .white)
    }

    // MARK: Properties
    lazy var containerView = UIImageView().then { (view) in
        view.cornerRadius = 8
    }
    
    lazy var infoView = UIView().then { (view) in
        view.cornerRadius = 8
    }
}


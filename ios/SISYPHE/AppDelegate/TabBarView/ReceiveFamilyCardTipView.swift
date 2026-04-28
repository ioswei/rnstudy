//
//  ReceiveFamilyCardTipView.swift
//  SISYPHE
//
//  Created by 王科茗 on 2023/11/30.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import SiSYPHEUIKit

class ReceiveFamilyCardTipView: UIView {
    var timer: Timer? // 倒计时计时器
    
    lazy var backImageView = UIImageView().then { view in
        view.image = UIImage(named: "recevie_card_notice_bg")
        view.contentMode = .scaleAspectFill
    }
    
    lazy var closeImageView = UIImageView().then { view in
        view.image = SIKitIcon(.close_regular)
    }
    
    lazy var infoLabel = UILabel().then { label in
        label.qk.setProperty(font: .font_label_02_400(), title: "", fontColor: .color_text_icon_black_2)
        label.textAlignment = .center
    }
    
    lazy var timeLabel = UILabel().then { label in
        label.qk.setProperty(font: .font_label_02_400(), title: "", fontColor: .color_text_icon_black_2)
        label.textAlignment = .center
    }
    
    lazy var closeButton = UIButton().then { button in
        button.addTarget(self, action: #selector(self.closeViewAction), for: .touchUpInside)
    }
    
    var item: ReceiveFamilyCardModel = .init() {
        didSet {
            self.infoLabel.text = "收到 \(self.item.num) 张西西弗亲情卡，"
            self.timer?.invalidate()
            self.timer = nil
            self.timer = Timer(timeInterval: 1.0, target: self, selector: #selector(self.timerFired), userInfo: nil, repeats: true)
            if let timer = self.timer {
                RunLoop.current.add(timer, forMode: .common)
                timer.fire()
            }
        }
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        clipsToBounds = false
        self.layoutUI()
    }
    
    @objc func closeViewAction() {
        self.timer?.invalidate()
        self.timer = nil
        self.removeFromSuperview()
        self.isHidden = true
    }
    
    @objc func timerFired() {
        let date = NSDate().timeIntervalSince1970
        var tempTime = Int64(item.expirationTime - date)
        if tempTime <= 0 {
            self.closeViewAction()
            return
        }
        
        // 小时计算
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
        let attr = NSMutableAttributedString(string: text)
        let range = NSMakeRange(0, text.count)
        attr.addAttribute(.font, value: self.timeLabel.font!, range: range)
        attr.addAttribute(.kern, value: 0.84, range: range)
        self.timeLabel.attributedText = attr
    }
    
    func layoutUI() {
        addSubviews([self.backImageView, self.closeImageView, self.infoLabel, self.timeLabel, self.closeButton])
        self.backImageView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        
        self.infoLabel.snp.makeConstraints { make in
            make.left.equalTo(SpacingMacro.spacing_xs + SpacingMacro.spacing_xs)
            make.top.equalTo(SpacingMacro.spacing_xxs + 6.sfit)
            make.height.equalTo(UIFont.font_label_02_400().slineHeight)
        }
        
        self.timeLabel.snp.makeConstraints { make in
            make.left.equalTo(self.infoLabel.snp.right)
            make.centerY.equalTo(self.infoLabel)
        }
        
        self.closeImageView.snp.makeConstraints { make in
            make.right.equalTo(-SpacingMacro.spacing_xs - 6.sfit)
            make.centerY.equalTo(infoLabel)
            make.size.equalTo(16.sfit)
        }
        
        self.closeButton.snp.makeConstraints { make in
            make.right.top.equalToSuperview()
            make.size.equalTo(CGSize(width: 36.sfit, height: 36.sfit))
        }
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}

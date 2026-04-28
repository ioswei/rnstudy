//
//  CalendarCurrentAlertView.swift
//  SISYPHE
//
//  Created by awl on 2023/11/30.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import SiSYPHEUrlRoutes
import UIKit
import Then
import SnapKit


enum CurrentAlertType {
    ///过去
    case past
    ///将来
    case future
    ///已经领取
    case already
    ///已经领完
    case stockout
}

class CalendarCurrentAlertView: UIView {
    
    lazy var contentView = UIView().then { (view) in
        view.backgroundColor = .clear
        view.cornerRadius = 12
    }
    
    lazy var contentBackIMG = UIImageView(ossImageName: "activity_alert_bg").then { imageView in
        imageView.isUserInteractionEnabled = true

    }
    
    lazy var recordBtn = UIButton().then { btn in
        btn.setTitle("查看我的领取记录", for: .normal)
        btn.setImage(R.image.calendar_current_already_arrow(), for: .normal)
        btn.setTitleColor(UIColor.adapterColor("#046626"), for: .normal)
        btn.addTarget(self, action: #selector(confirm), for: .touchUpInside)
        btn.titleLabel?.font = .xRegular(12)
        btn.isHidden = true
    }
    
    var confirmClosure: (() -> Void)?
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()

        let tapGestureRecognizer = UITapGestureRecognizer(target: self, action: #selector(dismiss))
        tapGestureRecognizer.delegate = self
        self.addGestureRecognizer(tapGestureRecognizer)
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    override func layoutSubviews() {
        super.layoutSubviews()
        recordBtn.si.imagePosition(at: .right, space: 1)
    }
    

    lazy var closeButton = UIButton().then { (button) in
        button.setImage(R.image.activity_alert_close(), for: .normal)
        button.addTarget(self, action: #selector(dismiss), for: .touchUpInside)
    }
    
    func viewLayout() {
        self.backgroundColor = .clear

        self.addSubview(self.contentView)
        
        let ratioHeight: CGFloat = 302
        
        let ratioWidht: CGFloat = 283
        
        self.contentView.snp.makeConstraints { (maker) in

            maker.centerY.equalToSuperview()
            maker.centerX.equalToSuperview()
            //ratioHeight + 16 + 44
            maker.height.equalTo(ratioHeight + 60)
            maker.width.equalTo(ratioWidht)
        }

        self.contentView.addSubview(self.contentBackIMG)
        self.contentBackIMG.snp.makeConstraints { (maker) in
            maker.top.left.right.equalToSuperview()
            maker.height.equalTo(ratioHeight)
        }
        
        self.contentBackIMG.addSubview(recordBtn)
        recordBtn.snp.makeConstraints { make in
            make.bottom.equalTo(-24)
            make.centerX.equalToSuperview()
        }
        
        self.contentView.addSubview(self.closeButton)
        self.closeButton.snp.makeConstraints { maker in
            maker.bottom.equalToSuperview()
            maker.width.height.equalTo(40)
            maker.centerX.equalToSuperview()
        }
    }
    
    @objc func dismiss() {
        UIView.animate(withDuration: 0.2) {
            self.contentView.transform = CGAffineTransform(scaleX: 0.1, y: 0.1)
            self.contentView.alpha = 0
            self.backgroundColor = .clear
            self.confirmClosure?()
        } completion: { (_) in
            self.removeFromSuperview()
        }
    }

    @objc func confirm() {
        routeToURL(URLPathMap.routeNewCherishCalendarClaimRecordVC)
        self.confirmClosure?()
    }
    
    var type = CurrentAlertType.past
    
    func show(type: CurrentAlertType = .past ,confirm: (() -> Void)? = nil) {
        self.type = type
        self.recordBtn.isHidden = true
        if type == .past {
            contentBackIMG.image = R.image.calendar_current_past()
        } else if type == .future {
            contentBackIMG.image = R.image.calendar_current_future()
        } else if type == .already {
            contentBackIMG.image = R.image.calendar_current_already()
            self.recordBtn.isHidden = false
        } else if type == .stockout {
            contentBackIMG.image = R.image.calendar_current_stockout()
        }
        

        self.subShow(confirm: confirm)

    }
    
    func subShow(confirm: (() -> Void)? = nil) {
        self.confirmClosure = confirm


        if let currentVC = self.si.getCurrentVC() {
            currentVC.view.addSubview(self)
        } else {
            guard let currentWindow = UIWindow.key else { return }
            currentWindow.addSubview(self)
        }
   
        self.snp.makeConstraints { (maker) in
            maker.edges.equalToSuperview()
        }
        self.contentView.transform = CGAffineTransform(scaleX: 0.5, y: 0.5)
        UIView.animate(withDuration: 0.2,
                       delay: 0,
                       usingSpringWithDamping: 0.5,
                       initialSpringVelocity: 10,
                       options: .curveEaseOut) {
            self.backgroundColor = UIColor(white: 0, alpha: 0.6)
            self.contentView.transform = .identity
        }
    }

}


extension CalendarCurrentAlertView: UIGestureRecognizerDelegate {
    override func gestureRecognizerShouldBegin(_ gestureRecognizer: UIGestureRecognizer) -> Bool {
        let point = gestureRecognizer.location(in: self)
        return !self.contentView.frame.contains(point)
    }
}

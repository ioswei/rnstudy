//
//  SSTabSweepView.swift
//  SISYPHE
//
//  Created by awl on 2023/11/28.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QNotification
import typealias SiSYPHEBase.Function
import UIKit
import Then
import SnapKit


class SSTabSweepView: QModalView {
    
    /// 扫一扫移除回调
    public var dismissBlock: Function?
    
    /// 总内容高度
    private static let kViewHeight = QHeightScreen-103.fit
    
    var sweepView = SSSweepView()
    let calendarVC = SSCalendarSweepVC()
    
    lazy var rightTitleLabel = UILabel().then { (label) in
        label.textColor = .black
        label.font = .xRegular(16)
        label.textAlignment = .center
        label.text = "扫惜福阅历"
    }
    
    lazy var calendarNewIMG = UIImageView(image: R.image.sw_new_calendar()).then { imageView in
        imageView.isHidden = true
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    override init(frame: CGRect) {
        super.init(frame: frame)
        backViewHeight = Self.kViewHeight
        
        titleLabel.text = "扫码解书"
        titleLabel.font = .xMedium(20)
        closeButton.setImage(R.image.sw_close(), for: .normal)
        closeButton.isHidden = false
        initViews()
        // 移除父级dismiss监听
        QNotification.removeObserver(self, name: QNotificationKey.closePopView.name, object: nil)
        
        // 添加点击手势识别器
        let scanTapGesture = UITapGestureRecognizer(target: self, action: #selector(scanTapped))
        titleLabel.addGestureRecognizer(scanTapGesture)
        titleLabel.isUserInteractionEnabled = true
        
        let readTapGesture = UITapGestureRecognizer(target: self, action: #selector(calendarTapped))
        rightTitleLabel.addGestureRecognizer(readTapGesture)
        rightTitleLabel.isUserInteractionEnabled = true
        
        self.scanTapped()
    }
    
    @objc func scanTapped() {

        DispatchQueue.global(qos: .background).async {
            self.calendarVC.stopCapturing()
            self.sweepView.cameraViewController.startAll()
        }
        self.sweepView.cameraViewController.coverView.alpha = 1
        self.calendarVC.view.endEditing(true)
        sweepView.endEditing(true)
        
        calendarVC.view.isHidden = true
        sweepView.isHidden = false
        
        self.titleLabel.font = .xSemibold(20.fit)
        self.rightTitleLabel.font = .xRegular(14.fit)

        self.titleLabel.snp.remakeConstraints { make in
            make.right.equalTo(self.backView.snp.centerX)
            make.bottom.equalTo(self.backView.snp.top).offset(48)
        }

        self.rightTitleLabel.snp.remakeConstraints { make in
            make.left.equalTo(self.titleLabel.snp.right).offset(16)
            make.bottom.equalTo(self.titleLabel).offset(-4)
        }

    }
    
    @objc func calendarTapped() {
        

        DispatchQueue.global(qos: .background).async {
            self.sweepView.cameraViewController.stopAll()
            self.calendarVC.startCapturing()
        }
        self.calendarVC.coverView.alpha = 1
        self.calendarVC.view.endEditing(true)
        sweepView.endEditing(true)
        
        calendarVC.view.isHidden = false
        sweepView.isHidden = true
        
        self.titleLabel.font = .xRegular(14.fit)
        self.rightTitleLabel.font = .xSemibold(20.fit)

        
        self.rightTitleLabel.snp.remakeConstraints { make in
            make.left.equalTo(self.backView.snp.centerX)
            make.bottom.equalTo(self.backView.snp.top).offset(48)
        }
        
        self.titleLabel.snp.remakeConstraints { make in
            make.right.equalTo(self.rightTitleLabel.snp.left).offset(-16)
            make.bottom.equalTo(self.rightTitleLabel).offset(-4)
            
        }
        
        QData.cache.set(string: "1", forKey: QKeys.calendarScanFirstAlert.rawValue)
        calendarNewIMG.isHidden = true
    }
    
    /// 布局修改
    private func initViews() {
        backView.addSubviews([rightTitleLabel, calendarNewIMG])
        
        closeButton.snp.remakeConstraints { make in
            make.top.equalTo(25.fit)
            make.right.equalTo(-20)
        }
        
        calendarNewIMG.snp.makeConstraints { make in
            make.right.equalTo(rightTitleLabel)
            make.bottom.equalTo(rightTitleLabel.snp.top).offset(0)
            make.width.equalTo(25)
            make.height.equalTo(14)
        }
        
        if let currentVC = si.getCurrentVC() {
            currentVC.add(calendarVC, childView: backView)
        } else {
            TabBarViewController.instance.add(calendarVC, childView: backView)
        }
        calendarVC.view.snp.makeConstraints { make in
            make.top.equalTo(72)
            make.left.right.bottom.equalToSuperview()
        }
        calendarVC.view.isHidden = true
        
        backView.addSubviews([sweepView])
        sweepView.snp.makeConstraints { make in
            make.top.equalTo(72)
            make.left.right.bottom.equalToSuperview()
        }
        
        let indexNumber = QData.cache.string(forKey: QKeys.calendarScanFirstAlert.rawValue).int ?? 0
        if indexNumber <= 0 {
            calendarNewIMG.isHidden = false
        }
    }
    
    //MARK: - 显示该页
    override func show(){
        //如果有登录领红包弹窗-关闭
        QNotification.post(name: QNotificationKey.showTakeCloseRed.name, object: nil)
        super.show()
        sweepView.show()
        
    }
    
    //MARK: - 隐藏弹窗
    @objc override func dismiss(){
        super.dismissCompete { [weak self] in
            guard let self = self else { return }
            self.calendarVC.view.removeFromSuperview()
            self.calendarVC.removeFromParent()
            self.sweepView.dismissRemove()
            self.dismissBlock?()
        }
    }
    

}

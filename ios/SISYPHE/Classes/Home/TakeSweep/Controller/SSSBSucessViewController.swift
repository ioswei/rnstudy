//
//  SSSBSucessViewController.swift
//  SISYPHE
//
//  Created by 张传海 on 2023/1/5.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//


import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QNotification
import UIKit

class SSSBSucessViewController: SBaseViewController {

    lazy var tipImgView = UIImageView().then { imageView in
        imageView.image = R.image.sw_sup_sucess()
    }
    
    lazy var backBt = NoHighlightButton().then { sender in
        sender.setTitle("返回扫码", for: .normal)
        sender.titleLabel?.font = .xRegular(14)
        sender.setTitleColor(.x046626, for: .normal)
        sender.si.viewRadius(4)
        sender.si.boderColor(.x046626, boderWidth: 0.5)
        sender.rx.tap.subscribe(onNext: { [weak self] (_) in
            ///返回扫码
            self?.closeClick()
        }).disposed(by: self.rx.disposeBag)
    }
    
    lazy var goOnBt = NoHighlightButton().then { sender in
        sender.setTitle("继续提交", for: .normal)
        sender.titleLabel?.font = .xRegular(14)
        sender.setTitleColor(.x046626, for: .normal)
        sender.si.viewRadius(4)
        sender.si.boderColor(.x046626, boderWidth: 0.5)
        sender.rx.tap.subscribe(onNext: { [weak self] (_) in
            ///继续补充
            self?.tapGoSubmitBlock()
        }).disposed(by: self.rx.disposeBag)
    }
    
    lazy var mainTipLbl = UILabel().then { label in
        label.text = "提交成功"
        label.textColor = .x333333
        label.font = .xMedium(22)
    }
    
    lazy var secondTipLbl = UILabel().then { label in
        label.text = "感谢你的反馈"
        label.textColor = .x999999
        label.font = .xRegular(16)
    }
    
    
    override func viewDidLoad() {
        super.viewDidLoad()
        view.backgroundColor = .white
        initViews()
        
        self.customNavBarView.backBlock = { [weak self] in
            self?.closeClick()
        }
    }
    
    
    func initViews() {
        view.addSubviews([tipImgView,backBt,goOnBt,mainTipLbl,secondTipLbl])
        tipImgView.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.size.equalTo(CGSize(width: 52.fit, height: 52.fit))
            make.top.equalToSuperview().offset(246.fit)
        }
        
        mainTipLbl.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalTo(tipImgView.snp.bottom).offset(36)
        }
        
        secondTipLbl.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalTo(mainTipLbl.snp.bottom).offset(6)
        }
        
        goOnBt.snp.makeConstraints { make in
            make.centerX.equalToSuperview().offset(-46.5)
            make.top.equalTo(secondTipLbl.snp.bottom).offset(24)
            make.size.equalTo(CGSize(width: 80, height: 30))
        }
        
        backBt.snp.makeConstraints { make in
            make.centerX.equalToSuperview().offset(46.5)
            make.top.equalTo(secondTipLbl.snp.bottom).offset(24)
            make.size.equalTo(CGSize(width: 80, height: 30))
        }
        
    }
    
    /// 继续提交回调
    func tapGoSubmitBlock() {
        QLink.dismiss()
    }
    
    /// 返回扫码回调
    func closeClick() {
        guard let navVC = navigationController else { return }
        navVC.popToRootViewController(animated: true)
        QNotification.post(name: QNotificationKey.dissTakeSweepErrAlert.name, object: nil)
    }
  
}

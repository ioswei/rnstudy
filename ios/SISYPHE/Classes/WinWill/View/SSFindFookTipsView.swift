//
//  SSFindFookTipsView.swift
//  SISYPHE
//
//  Created by 张传海 on 2022/12/29.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import typealias SiSYPHEBase.Function
import let SiSYPHEBase.QWidthScreen
import UIKit


class SSFindFookTipsView: UIView {
    
    /// 点击移除回调
    var dissBlock: Function?
    
    var storeInfo: StoreInfoModel?
    
    lazy var triangleView = UIImageView().then { view in
        view.image = R.image.triangle_index()?.si.imageWithTintColor(color: .white)
    }
    
    lazy var contentView = UIView().then { view in
        view.backgroundColor = .white
        view.si.viewRadius(4)
        view.addShadow(ofColor: .black, radius: 4, offset: CGSize(width: 4, height: 4), opacity: 0.08)
    }
    
    lazy var markLbl = UILabel().then { label in
        label.text = "快速定位店内图书具体位置"
        label.textColor = .black
        label.font = .xRegular(14)
    }
    
    /// 试一试
    lazy var openBt = NoHighlightButton().then { sender in
        sender.setTitle("试一试", for: .normal)
        sender.setTitleColor(.white, for: .normal)
        sender.titleLabel?.font = .xMedium(12)
        sender.si.viewRadius(11)
        sender.backgroundColor = .x046626
        sender.si.setEnlargeEdge(top: 4, bottom: 4, left: 4, right: 4)
        sender.rx.tap.subscribe(onNext: { [weak self] (_) in
            self?.diss()
            let findVC = FindBookViewController()
            findVC.useExchange = false
            findVC.shopModel = self?.storeInfo
            QLink.link(findVC)
        }).disposed(by: self.rx.disposeBag)
    }
    
    /// 关闭
    lazy var closeBt = NoHighlightButton().then { sender in
        sender.setWillWillImage("winwill_tips_close", for: .normal)
        sender.si.setEnlargeEdge(top: 4, bottom: 4, left: 4, right: 4)
        sender.rx.tap.subscribe(onNext: { [weak self] (_) in
            self?.diss()
        }).disposed(by: self.rx.disposeBag)
    }
    
    override init(frame: CGRect) {
        super.init(frame:frame)
        initViews()
    }
    
    func initViews() {
        addSubviews([triangleView,contentView])
        bringSubviewToFront(triangleView)
        triangleView.snp.makeConstraints { make in
            make.top.equalTo(0)
            make.left.equalToSuperview().offset(24)
            make.height.equalTo(7)
        }
        
        contentView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets(top: 6, left: 0, bottom: 0, right: 0))
        }
        
        contentView.addSubviews([markLbl,openBt,closeBt])
        markLbl.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(12)
            make.top.equalToSuperview()
            make.height.equalTo(40)
        }
        
        closeBt.snp.makeConstraints { make in
            make.centerY.equalTo(markLbl)
            make.size.equalTo(CGSize(width: 12, height: 12))
            make.right.equalToSuperview().inset(14)
        }
        
        openBt.snp.makeConstraints { make in
            make.centerY.equalTo(markLbl)
            make.size.equalTo(CGSize(width: 52, height: 22))
            make.right.equalToSuperview().inset(34)
        }
        
    }
    
    //MARK: - 展示Show 去补充 提示
    func show(){
        
        self.alpha = 1
        let originAnchorPoint = self.layer.anchorPoint as CGPoint
        let offetPoint = CGPoint(x: 27.0/(QWidthScreen-32) - originAnchorPoint.x, y: 0 - originAnchorPoint.y)
        let offetX = (offetPoint.x)*(QWidthScreen-32)
        let offetY = (offetPoint.y)*self.height
        
        self.layer.anchorPoint = CGPoint.init(x: 27.0/(QWidthScreen-32), y: 0)
        
        self.layer.position = CGPoint(x: self.layer.position.x + offetX, y: self.layer.position.y + offetY)
        
        self.transform = CGAffineTransform(scaleX: 0.001, y: 0.001)
        UIView.animateKeyframes(withDuration: 0.3, delay: 0, options: [.calculationModeLinear], animations: {
            self.transform = CGAffineTransform.identity
        })
        
        //记录弹出
        QData.cache.set(string: "1", forKey: QKeys.willFindAlertValue.rawValue)
        
    }
    
    //MARK: - 移除 去补充 提示
    func diss() {
        UIView.animateKeyframes(withDuration: 0.3, delay: 0, options: [.calculationModeLinear], animations: {
            self.transform =  CGAffineTransform(scaleX: 0.001, y: 0.001)
        }) { (_) in
            self.alpha = 0
            self.transform = CGAffineTransform.identity
        }
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
}

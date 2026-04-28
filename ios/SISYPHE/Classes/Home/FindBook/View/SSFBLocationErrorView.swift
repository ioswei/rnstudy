//
//  SSFBLocationErrorView.swift
//  SISYPHE
//
//  Created by 张传海 on 2022/12/27.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import typealias SiSYPHEBase.Function
import UIKit


class SSFBLocationErrorView: UIView {

    /// 点击移除回调
    var dissBlock: Function?
    
    lazy var contentView = UIView().then { view in
        view.backgroundColor = .clear
    }
    
    lazy var titleLbl = UILabel().then { label in
        label.text = "定位服务未开启"
        label.textColor = .black
        label.font = .xSemibold(16)
        label.textAlignment = .center
    }
    lazy var markLbl = UILabel().then { label in
        label.text = "开启后才能看到附近门店"
        label.textColor = .adapterColor("#7A7A7A")
        label.font = .xRegular(14)
        label.textAlignment = .center
    }
    
    /// 去开启定位
    lazy var openBt = NoHighlightButton().then { sender in
        sender.setTitle("开启定位", for: .normal)
        sender.setTitleColor(.white, for: .normal)
        sender.titleLabel?.font = .xMedium(14)
        sender.si.viewRadius(14)
        sender.backgroundColor = .adapterColor("#046626")
        sender.si.setEnlargeEdge(top: 4, bottom: 4, left: 4, right: 4)
        sender.rx.tap.subscribe(onNext: { [weak self] (_) in
            //跳转设置
            if let url = URL(string: UIApplication.openSettingsURLString),UIApplication.shared.canOpenURL(url) {
                UIApplication.shared.open(url)
            }
        }).disposed(by: self.rx.disposeBag)
    }
    
    override init(frame: CGRect) {
        super.init(frame:frame)
        initViews()
    }
    
    func initViews() {
        addSubviews([contentView])
        
        contentView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets(top: 6, left: 0, bottom: 0, right: 0))
        }
        
        contentView.addSubviews([titleLbl, markLbl,openBt])
        
        titleLbl.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.centerY.equalToSuperview().offset(-88)
            make.height.equalTo(22)
        }
        
        markLbl.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.top.equalTo(titleLbl.snp.bottom).offset(4)
            make.height.equalTo(22)
        }
        
        openBt.snp.makeConstraints { make in
            make.centerX.equalTo(markLbl)
            make.size.equalTo(CGSize(width: 84, height: 32))
            make.top.equalTo(markLbl.snp.bottom).offset(12)
        }
    }
    
    //MARK: - 展示Show 去补充 提示
    func show(){
        self.alpha = 1
    }
    
    //MARK: - 移除 去补充 提示
    func diss() {
        self.alpha = 0
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
}

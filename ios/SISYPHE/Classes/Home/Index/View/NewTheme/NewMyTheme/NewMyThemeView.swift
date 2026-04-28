//
//  NewMyThemeView.swift
//  SISYPHE
//
//  Created by sy.best on 2023/5/18.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//



import class RxSwift.MainScheduler
import typealias RxSwift.RxTimeInterval
import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QNotification
import typealias SiSYPHEBase.Function
import let SiSYPHEBase.QWidthScreen

import UIKit
import SiSYPHEUrlRoutes

/// 我的主题
class NewMyThemeView: QModalView {
    
    // MARK: - System Functions
    override init(frame: CGRect) {
        super.init(frame: frame)
        backViewHeight = Self.kViewHeight
        titleLabel.text = "我的主题"
        titleLabel.font = .xRegular(16)
        initViews()
    }
    
    // MARK: - Custom Functions
    func initViews() {
        self.backView.addSubviews([mySubscribeBtn, myHistoryBtn, contentScrollView])
        
        mySubscribeBtn.snp.makeConstraints { make in
            make.left.equalTo(16)
            make.top.equalTo(titleLabel.snp.bottom).offset(12)
            make.height.equalTo(22)
        }
        myHistoryBtn.snp.makeConstraints { make in
            make.left.equalTo(mySubscribeBtn.snp.right).offset(12)
            make.top.equalTo(titleLabel.snp.bottom).offset(12)
            make.height.equalTo(22)
        }
        
        contentScrollView.snp.makeConstraints { make in
            make.left.right.bottom.equalTo(self)
            make.top.equalTo(mySubscribeBtn.snp.bottom).offset(16)
        }
        
        contentScrollView.addSubviews([mySubscribeView, myHistoryView])
        mySubscribeView.snp.makeConstraints { make in
            make.left.top.bottom.equalTo(0)
            make.width.equalTo(QWidthScreen)
            make.height.equalToSuperview()
        }
        
        myHistoryView.snp.makeConstraints { make in
            make.left.equalTo(mySubscribeView.snp.right)
            make.right.top.bottom.equalTo(0)
            make.width.equalTo(QWidthScreen)
            make.height.equalToSuperview()
        }
        showMySubscribeType(showMySubscribeType: true)
        
        bind()
    }
    
    func bind() {
        
        /// 点击事件，跳转到主题列表
        self.mySubscribeView.didSelectedCellBlock = { model in
            routeToURL(SiSYPHEURLPathMap.routeMarketThemeSearchBookThemeList.rawValue, ["categoryCode": model.topicCode])
        }
        
        /// 点击事件，跳转到主题列表
        self.myHistoryView.didSelectedCellBlock = { model in
            routeToURL(SiSYPHEURLPathMap.routeMarketThemeSearchBookThemeList.rawValue, ["categoryCode": model.topicCode])
        }
        
        /// 登录成功回调
        QNotification.rx.notification(SiSYPHEAuth.UserCenterNotificationKey.userLogin.name).subscribe(onNext: {[weak self] _ in
            guard let self = self else { return }
            self.viewModel.getMyTopicThemeSubscribe()
            self.mySubscribeView.viewModel.getMyThemeSubscribeList()
            self.mySubscribeView.updateLoginStatus()
            self.myHistoryView.updateLoginStatus()
        }).disposed(by: self.rx.disposeBag)
        ///获取我的 历史列表
        self.viewModel.historysSubject.subscribe(onNext: { [weak self] list in
            guard let self = self else { return }
            self.myHistoryView.loadDatas(list: list)
        }).disposed(by: self.rx.disposeBag)
        
        ///获取我的 订阅列表  - 我的加分也逻辑调整
//        self.viewModel.mySubscribeSubject.skip(1).subscribe(onNext: { [weak self] list in
//            guard let self = self else { return }
//            self.mySubscribeView.viewModel.mySubscribeSubject.accept(list)
//            self.mySubscribeView.viewModel.index = 2
//            self.mySubscribeView.loadDatas(list: list)
//        }).disposed(by: self.rx.disposeBag)
        
        /// 获取我的订阅总数
        self.viewModel.mySubCount.skip(1).subscribe(onNext: { [weak self] count in
            guard let `self` = self else { return }
            if count < 1 {
                self.mySubscribeBtn.setTitle("我的订阅", for: .normal)
            } else {
                self.mySubscribeBtn.setTitle("我的订阅 \(count)", for: .normal)
            }
        }).disposed(by: self.rx.disposeBag)
        
        if SiSYPHEAuth.isSignIn {
            // 已登录
            self.viewModel.getMyTopicThemeSubscribe()
            self.mySubscribeView.viewModel.getMyThemeSubscribeList()
        }
        
        mySubscribeBtn.rx.tap().throttle(RxTimeInterval.milliseconds(500), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            self.showMySubscribeType(showMySubscribeType: true)
            self.mySubscribeView.viewModel.getMyThemeSubscribeList()
        }).disposed(by: self.rx.disposeBag)
        
        myHistoryBtn.rx.tap().throttle(RxTimeInterval.milliseconds(500), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            self.showMySubscribeType(showMySubscribeType: false)
        }).disposed(by: self.rx.disposeBag)
        
        contentScrollView.rx.didEndDecelerating.subscribe(onNext: {[weak self] _ in
            guard let self = self else { return }
            self.showMySubscribeType(showMySubscribeType: self.contentScrollView.contentOffset.x == 0)
        }).disposed(by: self.rx.disposeBag)
        
        // 没有内容 -- 点击 去看看 关闭当前view
        self.mySubscribeView.contentEmptyBtn.rx.tap().throttle(RxTimeInterval.milliseconds(1000), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            self.dismiss()
        }).disposed(by: self.rx.disposeBag)
        
        // 没有内容 -- 点击 去看看 关闭当前view
        self.myHistoryView.contentEmptyBtn.rx.tap().throttle(RxTimeInterval.milliseconds(1000), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            self.dismiss()
        }).disposed(by: self.rx.disposeBag)
    }
    
    override func layoutSubviews() {
        super.layoutSubviews()
        self.backView.si.roundCorners([.topLeft, .topRight], radius: 16.fit)
    }
    
    func showMySubscribeType(showMySubscribeType: Bool) {
        
        setBtnSelected(isSelected: showMySubscribeType, btn: self.mySubscribeBtn)
        setBtnSelected(isSelected: !showMySubscribeType, btn: self.myHistoryBtn)
        
        contentScrollView.setContentOffset(CGPointMake(QWidthScreen * (showMySubscribeType ? 0 : 1), 0), animated: true)
    }
    
    
    func setBtnSelected(isSelected: Bool, btn: UIButton) {
        btn.setTitleColor(isSelected ? UIColor.adapterColor("#046626") : UIColor.adapterColor("#7A7A7A") , for: .normal)
        btn.backgroundColor = isSelected ? UIColor.adapterColor("#ECF4F0") : .clear
        btn.cornerRadius = isSelected ? 12 : 0
        btn.titleLabel?.font = isSelected ? UIFont.xMedium(12) : UIFont.xRegular(12)
    }
    
    // MARK: - Properties
    /// 总内容高度
    private static let kViewHeight = QHeightScreen-89.fit
    
    var viewModel = NewThemeViewModel()
    
    lazy var mySubscribeBtn = UIButton().then {
        $0.setTitle("我的订阅", for: .normal)
        $0.contentEdgeInsets = UIEdgeInsets.init(top: 0, left: 12, bottom: 0, right: 12)
    }
    
    lazy var myHistoryBtn = UIButton().then {
        $0.setTitle("浏览历史", for: .normal)
        $0.contentEdgeInsets = UIEdgeInsets.init(top: 0, left: 12, bottom: 0, right: 12)
    }
    
    lazy var contentScrollView = UIScrollView().then {
        $0.isPagingEnabled = true
        $0.showsHorizontalScrollIndicator = false
    }
    
    lazy var mySubscribeView = NewMyThemeSubView().then {
        $0.viewType = .myThemeType
    }
    
    lazy var myHistoryView = NewMyThemeSubView().then {
        $0.viewType = .viewHistoryType
    }
}

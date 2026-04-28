//
//  ApplierBaseManagerVC.swift
//  SISYPHE
//
//  Created by Link on 2021/11/30.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//


import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QWidthScreen
import UIKit
import class SiSYPHEOCLegacy.ZJAnimationPopView

class ApplierBaseManagerVC: SBaseViewController {
    
    var viewModal: ApplyComfirmViewModel? = ApplyComfirmViewModel()
    
    var dataArray: [ApplierModel] = []
    
//    /// 新增报名人弹窗
//    lazy var addPopContentView = AddApplierPopView().then { view in
//        view.frame = CGRect(x: 0, y: 0, width: QWidthScreen-104.fit, height: 308)
//    }
    
    /// 新增报名人弹窗
    lazy var addPopContentView = SIAddApplierSheetView().then { view in
        view.linkPage = .dailyTopic
    }
    
    /// 弹出动画
    var popAnimationView: ZJAnimationPopView?
    
//    lazy var agreeWeb = QWebVC()
    
//    lazy var agreeView = UIView().then { view in
//        view.backgroundColor = .white
//        view.frame = CGRect(x: 0, y: QHeightScreen - 52 - QHeightBottom - 14, width: QWidthScreen, height: 66+QHeightBottom)
//        view.addSubview(agreeBackButton)
//    }
//    /// 协议知道了按钮
//    lazy var agreeBackButton = UIButton().then { button in
//        button.qk.setProperty(font: .xRegular(14), title: "知道了", fontColor: .white, frame: CGRect(x: 16, y: 14, width: QWidthScreen - 32, height: 40))
//        button.cornerRadius = 4
//        button.backgroundColor = .adapterColor("#004F23")
//        button.rx.tap.subscribe(onNext: { [weak self] _ in
//            self?.agreeWeb.navigationController?.popViewController(animated: true)
//        }).disposed(by: self.rx.disposeBag)
//    }
    
    /// tableView头部View
//    lazy var tableViewHeaderView = UIView().then { headerView in
//        headerView.frame = CGRect(x: 0, y: 0, width: QWidthScreen, height: 94)
//        
//        let addApplierButton = UIButton()
//        addApplierButton.backgroundColor = .white
//        addApplierButton.cornerRadius = 4
//        addApplierButton.setImageForAllStates(R.image.applier_manager_add()!)
//        addApplierButton.qk.setProperty(font: .xRegular(14), title: "新增", fontColor: .black, frame: CGRect(x: 16, y: 27, width: QWidthScreen - 32, height: 48))
//        addApplierButton.centerTextAndImage(spacing: 12)
//        headerView.addSubview(addApplierButton)
//        // 点击新增按钮
//        addApplierButton.rx.tap.subscribe(onNext: { [weak self] _ in
//            self?.popAddApplierView()
//            Tracker.track(event: SysAnalyticsCulturalActivitiesEventName.xxfactivity_paticipants_add.rawValue)
//        }).disposed(by: self.rx.disposeBag)
//    }
//    
    @objc func popAddApplierView() {
        Tracker.track(event: SysAnalyticsCulturalActivitiesEventName.xxfactivity_paticipants_add.rawValue)
        if dataArray.count >= 10 {
            QToast(message: "最多支持10位报名人")
            return
        }
//        let popAnimationView = ZJAnimationPopView(customView: addPopContentView, popStyle: .NO, dismissStyle: .NO)!
//        popAnimationView.superView = view
//        popAnimationView.pop()
//        self.popAnimationView = popAnimationView
        addPopContentView.show()
    }
    
    func bind() {
        NotificationCenter.default.rx.notification(UIResponder.keyboardWillChangeFrameNotification)
            .take(until: rx.deallocated)
            .subscribe { notification in
                guard let popAnimationView = self.popAnimationView else {
                    return
                }
                if let keyRect = (notification.element?.userInfo?[UIResponder.keyboardFrameEndUserInfoKey] as? NSValue)?.cgRectValue {
                    let offsetY = keyRect.origin.y == QHeightScreen ? 0 : 160.fit
                    popAnimationView.transform = CGAffineTransform(translationX: 0, y: -offsetY)
                }
            }.disposed(by: rx.disposeBag)
        
//        addPopContentView.protocolButton.rx.tap.subscribe(onNext: { [weak self] _ in
//            self?.agreeWeb.urlString = QWebUrl.autonymAgree
//            //self?.agreeWeb.naviTitle = "西西弗文化活动实名须知"
//            self?.navigationController?.pushViewController(self?.agreeWeb ?? QWebVC(), animated: true)
//            self?.agreeWeb.webView.scrollView.contentInset = UIEdgeInsets(top: 0, left: 0, bottom: self?.agreeView.height ?? 0, right: 0)
//            self?.agreeWeb.view.addSubview(self?.agreeView ?? UIView())
//            Tracker.track(event: SysAnalyticsCulturalActivitiesEventName.xxfactivity_newpaticipants_realnameinform.rawValue)
//        }).disposed(by: rx.disposeBag)
    }
    
    override func viewDidLoad() {
        super.viewDidLoad()
    }
    
    func refresh() {
        viewModal?.fetchApplierList()
    }
}

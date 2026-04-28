//
//  SCViewModel.swift
//  SISYPHE
//
//  Created by sy.best on 2023/9/28.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//


import class RxRelay.BehaviorRelay
import protocol RxSwift.ReactiveCompatible
import SiSYPHEUIKit

import UIKit

class SCViewModel: QViewModel {
    
    static let instance = SCViewModel()
    
    private var submitView: RealNameSubmitView?
    private var showAddCard: Bool = false
    let realNameViewModel = RealNameViewModel()
    let cardViewModel = CardViewModel()
    
    /// 储值卡飘红
    lazy var cardRedList = BehaviorRelay<[SCardDataModel]>(value: [SCardDataModel]())
    
    override init() {
        super.init()
        bind()
    }
    
    /// 事件
    func bind() {
        /// 实名
        self.realNameViewModel.realNameRelay.skip(1).subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            let vc = CardsListController()
            vc.showAddCardPopView = self.showAddCard
            TabBarViewController.instance.navigationController?.pushViewController(vc, animated: true)
            self.submitView?.dismiss()
            self.submitView = nil
            SCViewModel.instance.cardRedList.value.forEach { model in
                if model.type == .family {
                    SCViewModel.instance.upReportClickCard(type: model.type)
                }
            }
            self.showAddCard = false
        }).disposed(by: self.rx.disposeBag)
        
    }
    
    /// 我的卡包
    func showMyCardPackage(_ showAddCard: Bool = false) {
        self.showAddCard = showAddCard
        if QLink.hasJumpLogin() {
            Self.getCurrentVC()?.view.si.addHud()
            self.cardViewModel.queryCardAlertProtocolsRecord(false, statusBlock: { [weak self] status in
                guard let self = self else { return }
                if status {
                    self.pushMyCardPacket()
                } else {
                    // 弹出协议
                    Self.getCurrentVC()?.view.si.dismissHud()
                    CardsProtocolAlertView.show { status in
                        if status {
                            Self.getCurrentVC()?.view.si.addHud()
                            // 保存同意协议
                            self.cardViewModel.reportCardAlertProtocolsRecord(false, statusBlock: { status in
                                if status {
                                    self.pushMyCardPacket()
                                } else {
                                    Self.getCurrentVC()?.view.si.dismissHud()
                                }
                            })
                        }
                    }
                }
            })
        }
    }
    
    /// 跳转我的卡包
    func pushMyCardPacket() {
        ///是否进行实名验证
        let openAuth = TimeUnit.sharedInstance.configModelVariable.value.prepaidCardConfig.enableRealNameAuthn
        if !SiSYPHEAuth.realNameAuthentication && openAuth {
            Self.getCurrentVC()?.view.si.dismissHud()
            let submitView = RealNameSubmitView()
            submitView.submitClosure = { [weak self] method, name, number in
                self?.realNameViewModel.authenticate(method: method, name: name, number: number)
            }
            if let window = QMainWindow {
                submitView.show(in: window)
            }
            self.submitView = submitView
            return
        }
        self.cardViewModel.queryElectronicsCardStatus(false, statusBlock: { status in
            Self.getCurrentVC()?.view.si.dismissHud()
            let cardListVC = CardsListController()
            cardListVC.showAddCardPopView = self.showAddCard
            cardListVC.isSingleAddCard = status
            QLink.link(cardListVC)
            self.showAddCard = false
            SCViewModel.instance.cardRedList.value.forEach { model in
                if model.type == .family {
                    SCViewModel.instance.upReportClickCard(type: model.type)
                }
            }
        })
    }
    
    /// 储值卡功能飘红
    func getCardRedTipRequest() {
        if !SiSYPHEAuth.isSignIn {
            self.cardRedList.accept([])
            return
        }
        QNetworking.request(SApi.findCardRed.mapi) { model in
            if model.code == .success {
                if let redListModels = model.transform(type: SCardDataModel.self, data: model.data as? [Any]) {
                    self.cardRedList.accept(redListModels)
                }
            } else {
                self.cardRedList.accept([])
            }
        }
    }
    
    /// 上报储值第一次亲情卡
    func upReportClickCard(type: SCardRedType) {
        QNetworking.request(SApi.upReportClick(params: ["type":type.rawValue]).mapi) { model in
            if model.code == .success {
            }
        }
    }
}

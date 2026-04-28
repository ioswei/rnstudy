//
//  CartCountRefreshManager.swift
//  SISYPHE
//
//  Created by Link on 2023/3/31.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import class RxRelay.BehaviorRelay
import let SiSYPHEBase.QNotification

import UIKit

class CartCountRefreshManager: NSObject {
    static let instance = CartCountRefreshManager()
    let cartCountVariable = BehaviorRelay<Int>(value: 0)

    override init() {
        super.init()
        QNotification.addObserver(forName: QNotificationKey.cartFresh.name, object: nil, queue: OperationQueue.main) { [weak self] notif in
            guard let count = notif.object as? Int else { return }
            self?.cartCountVariable.accept(count)
        }

        QNotification.addObserver(forName: SiSYPHEAuth.UserCenterNotificationKey.userLogin.name, object: nil, queue: OperationQueue.main) { [weak self] _ in
            self?.fetchShoppingCartSum()
        }
        
        QNotification.addObserver(forName: SiSYPHEAuth.UserCenterNotificationKey.userLogout.name, object: nil, queue: OperationQueue.main) { [weak self] _ in
            self?.cartCountVariable.accept(0)
        }
        
    }

    /// 获取购物车中当前总数量
    func fetchShoppingCartSum() {
        QNetworking.request(UserApi.shoppingCartSum.mapi) { model in
            if model.code == .success {
                if let count = model.data as? Int {
                    self.cartCountVariable.accept(count)
                }
            }
        }
    }
}

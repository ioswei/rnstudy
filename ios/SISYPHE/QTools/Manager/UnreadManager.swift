//
//  UnreadManager.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/12/6.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import class RxRelay.BehaviorRelay
import protocol RxSwift.ReactiveCompatible

import Foundation
import RxCocoa

class UnreadManager: NSObject {
    static let instance = UnreadManager()
    
    private var systemUnreadCount = -1
    
    var unreadCount = BehaviorRelay<Int>(value: 0)
    
    override init() {
        super.init()
    }
    
    /// 获取系统消息未读数量
    func refreshSystemUnreadCount() {
        if SiSYPHEAuth.isSignIn {
            let tagList = [MessageType.official.rawValue,
                           MessageType.member.rawValue,
                           MessageType.system.rawValue,
                           MessageType.order.rawValue,
                           MessageType.commentMy.rawValue,
                           MessageType.thubmsUpMy.rawValue]
            let parameters = ["tagList": tagList]
            QNetworking.request(MessageCenterApi.queryMsgCount(params: parameters).mapi) { response in
                self.systemUnreadCount = response.total
                self.unreadCount.accept(self.systemUnreadCount)
            }
        } else {
            self.unreadCount.accept(0)
        }
    }
}

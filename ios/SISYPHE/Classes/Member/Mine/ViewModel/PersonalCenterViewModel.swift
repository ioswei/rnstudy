//
//  PersonalCenterViewModel.swift
//  SISYPHE
//
//  Created by trimaximus on 2020/12/10.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//


import Foundation


class PersonalCenterViewModel: QViewModel {

    enum ActionType {
        case info
        case coupons
    }

    var group: DispatchGroup?
    var unusedCoupons: Int = 0

    func loadBasicUserInfo(refresh: Bool = false) {
        if refresh {
            self.group?.enter()
        }
        QNetworking.request(UserApi.basicInfo.mapi) { (response) in
            if response.code == .success {
                if let model = response.transform(type: PersonalInfo.self) {
                    PersonalInfo.instance = model
                }
            }
            self.resultObject.onNext(.next(ActionType.info))
            if refresh {
                self.group?.leave()
            }
        }
    }

    func loadUnreadMessageCount(refresh: Bool = false) {
        UnreadManager.instance.refreshSystemUnreadCount()
    }

    func loadCouponsCount(refresh: Bool = false) {
        guard let userCode = SiSYPHEAuth.userModel?.userCode, !userCode.isEmpty else { return }
        if refresh {
            self.group?.enter()
        }
        QNetworking.request(UserApi.couponsCount(params: ["memberCode": userCode]).mapi) { (response) in
            if response.code == .success, let dictionary = response.data as? [String: Int] {
                if let unused = dictionary["unusedDiscountedPrice"] {
                    self.unusedCoupons = unused
                    self.resultObject.onNext(.next(ActionType.coupons))
                }
            }
            if refresh {
                self.group?.leave()
            }
        }
    }

    func refresh() {
        self.group = nil
        self.group = DispatchGroup()
        self.loadBasicUserInfo(refresh: true)
        self.loadUnreadMessageCount(refresh: true)
        self.loadCouponsCount(refresh: true)
        self.group?.notify(queue: .main, execute: {
            self.refreshStatus.accept(.endHeaderRefresh)
        })
    }
}

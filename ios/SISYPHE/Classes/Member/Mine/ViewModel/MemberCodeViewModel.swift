//
//  MemberCodeViewModel.swift
//  SISYPHE
//
//  Created by AWL on 2022/2/22.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//


import protocol HandyJSON.HandyJSON
import class RxRelay.BehaviorRelay

import UIKit

class MemberCodeViewModel: QViewModel {
    
    static let instance = MemberCodeViewModel()
    
    lazy var memberCodeModelRelay = BehaviorRelay<QRCodeInfoModel?>(value: nil)
    
    func refreshMemberCode() {
        if !SiSYPHEAuth.isSignIn { return }
        QNetworking.request(UserApi.appDynamicQRCodeInfo.mapi) {
            response in
            if response.code == .success, let model = response.transform(type: QRCodeInfoModel.self) {
                self.memberCodeModelRelay.accept(model)
            } else {
                self.resultObject.onNext(.failed)
            }
        }
    }
    
}

class QRCodeInfoModel: HandyJSON {
    var rightsPackagesName = ""
    /*
     西西弗会员-1
     西西弗书友-2
     员工会员-3
     2025版-4
     */
    var type = 2
    var userCode = ""
    
    var userQrImage: UIImage?
    var userBarImage: UIImage?
    
    /// 有效期开始时间
    var effectiveStartTime: String = ""
    ///  有效期结束时间
    var effectiveEndTime: String = ""
    /// 剩余天数
    var remainingDays: Int = 0
    /// 显示说明
    var visibleDescription: String = ""
    /// 是否展示有效期
    var displayValidityPeriod: String = ""
    
    required init() {}
    
    func didFinishMapping() {
        DispatchQueue.global().async {
            self.userQrImage = UIImage.createClearQRCodeImage(text: self.userCode, color: .black, scale: 30)
            self.userBarImage = UIImage.generateBarCode(messgae: self.userCode, width: 264, height: 62)
        }
    }
    
}

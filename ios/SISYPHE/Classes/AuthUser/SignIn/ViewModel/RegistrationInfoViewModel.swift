//
//  RegistrationInfoViewModel.swift
//  SISYPHE
//
//  Created by trimaximus on 2022/4/2.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import class RxRelay.BehaviorRelay

import RxCocoa
import SwifterSwift
import UIKit

class RegistrationInfoViewModel: QViewModel {
    lazy var avatarURLString = BehaviorRelay<String>(value: "")
    lazy var nickname = BehaviorRelay<String>(value: "")
    lazy var gender = BehaviorRelay<SiSYPHEAuth.Gender>(value: .unknown)
    lazy var birthday = BehaviorRelay<Date?>(value: nil)
    lazy var city = BehaviorRelay<QAreaModel?>(value: nil)

    func upload(avatar: UIImage) {
        QLoadActivity.share.loading()
        QObsObject.uploadImage(images: [avatar]) { urlStrings in
            if let urlString = urlStrings.first, !urlString.isEmpty {
                self.avatarURLString.accept(urlString)
            }
            QLoadActivity.share.dismiss()
        }
    }

    func submit() {
        let urlString = self.avatarURLString.value
        let name = self.nickname.value.trimmed
        if (urlString.isEmpty || urlString == SiSYPHEAuth.userModel?.avatarUrl ?? "")
            && (name.isEmpty || name == SiSYPHEAuth.userModel?.nickName ?? "")
            && self.gender.value == .unknown && self.birthday.value == nil && self.city.value == nil
        {
            self.resultObject.onNext(.next(nil))
            return
        }

        QLoadActivity.share.loading()
        SiSYPHEAuth.submitRegistrationInfo(
            avatarURLString: urlString, nickname: name, gender: self.gender.value,
            birthday: self.birthday.value?.si.stringIOS15_4(withFormat: "yyyy-MM-dd"),
            cityName: self.city.value?.name, cityCode: self.city.value?.code
        ) { success, message in
            QLoadActivity.share.dismiss()
            if success {
                QToast(message: "信息提交成功，头像昵称通过审核后即可展示。")
                self.resultObject.onNext(.next(nil))
            } else {
                QToast(message: message)
            }
        }
    }
}

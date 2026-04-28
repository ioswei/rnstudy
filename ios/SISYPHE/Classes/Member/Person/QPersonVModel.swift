//
//  QPersonVModel.swift
//  SISYPHE
//
//  Created by 西西弗文化传播有限公司 on 2019/11/27.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//

import UIKit


class QPersonVModel: QViewModel {
    
    func updateImage(image: UIImage, completion: ((String) -> Void)? = nil) {
        QLoadActivity.share.loading()
        QObsObject.uploadImage(images: [image]) { urlStrings in
            if let urlString = urlStrings.first {
                completion?(urlString)
            }
        }
    }
    ///更新用户头像
    func updateUserAvater(urlString: String) {
        SiSYPHEAuth.applyModifyUserInfo(avatarUrlString: urlString, completion: { (result, _, message) in
            if result {
                SiSYPHEAuth.userModel?.avatarUrl = urlString
                PersonalInfo.instance.avatarUrl = urlString
                PersonalInfo.instance.save()
                NotificationCenter.default.post(name: SiSYPHEAuth.UserCenterNotificationKey.userInfoChanged.name, object: nil)
                self.refreshObject.onNext(nil)
            } else {
                QToast(message: message)
            }
            QLoadActivity.share.dismiss()
        })
    }

    func updateUserGender(gender: SiSYPHEAuth.Gender) {
        SiSYPHEAuth.modifyUserInfo(gender: gender, completion: { (result, message) in
            if result {
                PersonalInfo.instance.gender = gender.rawValue
                PersonalInfo.instance.save()
                NotificationCenter.default.post(name: SiSYPHEAuth.UserCenterNotificationKey.userInfoChanged.name, object: nil)
                self.refreshObject.onNext(nil)
            } else {
                QToast(message: message)
            }
        })
    }
    
    func updateBirthday(_ birthday: Date) {
        let dateString = birthday.si.stringIOS15_4(withFormat: "yyyy-MM-dd")
        SiSYPHEAuth.modifyUserInfo(birthday: dateString) { result, message in
            if result {
                NotificationCenter.default.post(name: SiSYPHEAuth.UserCenterNotificationKey.userInfoChanged.name, object: nil)
                self.refreshObject.onNext(nil)
            } else {
                QToast(message: message)
            }
        }
    }
    
    func updateCity(_ city: QAreaModel) {
        SiSYPHEAuth.modifyUserInfo(cityName: city.name, cityCode: city.code) { result, message in
            if result {
                NotificationCenter.default.post(name: SiSYPHEAuth.UserCenterNotificationKey.userInfoChanged.name, object: nil)
                self.refreshObject.onNext(nil)
            } else {
                QToast(message: message)
            }
        }
    }

    /// 修改个人简介
    func updateUserBrief(_ brief: String) {
        QNetworking.request(UserApi.modifyBrief(parameters: ["displayMessage": brief]).mapi) { (response) in
            if response.code == .success {
                PersonalInfo.instance.displayMessage = brief
                PersonalInfo.instance.save()
                QToast(message: "设置成功")
                self.resultObject.onNext(.next(nil))
            } else {
                QToast(message: response.message ?? "")
            }
        }
    }
}

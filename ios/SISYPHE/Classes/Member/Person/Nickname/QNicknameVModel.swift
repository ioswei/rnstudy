//
//  QNicknameVModel.swift
//  SISYPHE
//
//  Created by 西西弗文化传播有限公司 on 2019/11/7.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//

import class RxRelay.BehaviorRelay
import class RxSwift.Observable
import class RxSwift.PublishSubject

import UIKit
import RxCocoa


class QNicknameVModel: QViewModel {
    let nickValid = PublishSubject<Bool>()
    let nameText = BehaviorRelay<String>(value: "")
    
    init(nickSer: TextInput<QTextField>) {
        super.init()
        ///昵称长度限制
        let temp = nickSer.text.orEmpty.asObservable().map { (text) -> String in
            guard nickSer.base.markedTextRange?.isEmpty ?? true else {
                return ""
            }
            var temp = text
            if temp.count > 15 {
                //长度不能超过15位
                temp = String(temp.prefix(15))
            }
            nickSer.base.text = temp
            if temp.count == 0 {
                self.nickValid.onNext(false)
            } else {
                self.nickValid.onNext(true)
            }
            
            return temp
        }
        temp.bind(to: nameText).disposed(by: rx.disposeBag)
    }
    
    func applyModifyNickname() {
        if self.nameText.value.hasPrefix(" ") ||
            (self.nameText.value.hasPrefix(" ") && self.nameText.value.hasSuffix(" ")) {
            QToast(message: "昵称不能以空格开头，请修改后提交")
            return
        }
        var nickname =  self.nameText.value.trimmingCharacters(in: .whitespaces)
        nickname = nickname.replacingOccurrences(of: "\n", with: "")
        if (nickname.isEmpty) {
            QToast(message: "不要为空哦~")
            return
        }
        QLoadActivity.share.loading()
        SiSYPHEAuth.applyModifyUserInfo(nickname: nickname, completion: { (result, isAudit, message) in
            QLoadActivity.share.dismiss()
            if result {
                SiSYPHEAuth.userModel?.nickName = nickname
                PersonalInfo.instance.name = nickname
                PersonalInfo.instance.save()
                NotificationCenter.default.post(name: SiSYPHEAuth.UserCenterNotificationKey.userInfoChanged.name, object: nil)
                self.resultObject.onNext(.next(nil))
            } else {
                if isAudit {
                    self.resultObject.onNext(.next(nil))
                }
                QToast(message: message)
            }
        })
    }
}

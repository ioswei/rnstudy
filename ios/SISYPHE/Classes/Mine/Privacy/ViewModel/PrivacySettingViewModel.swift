//
//  PrivacySettingViewModel.swift
//  SISYPHE
//
//  Created by trimaximus on 2020/12/14.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import Foundation

class PrivacySettingViewModel: QViewModel {

    var settingsGroup = [UserPrivacy.SettingType: [UserPrivacy]]()
    var isPersonalQuery: Bool = false
    func loadPrivacies() {
        QNetworking.request(UserApi.userPrivacies.mapi) { (response) in
            if response.code == .success {
                self.settingsGroup.removeAll()
                self.isPersonalQuery = false
                if var itemList = response.transform(type: UserPrivacy.self, data: response.data as? [Any]) {
                    if itemList.first(where: {$0.name == "个人信息查询"}) != nil {
                        self.isPersonalQuery = true
                        itemList.removeAll(where: {$0.name == "个人信息查询"})
                    }
                    let privacySettings = itemList.filter({ $0.type == .privacy })
                    if privacySettings.count > 0 {
                        self.settingsGroup[.privacy] = privacySettings
                    }
                    let recommendSettings = itemList.filter({ $0.type == .recommend })
                    if !recommendSettings.isEmpty {
                        self.settingsGroup[.recommend] = recommendSettings
                    }
                }
                self.resultObject.onNext(.next(nil))
            } else {
                self.resultObject.onNext(response.code == .netLost ? .lost : .failed)
                QToast(message: response.message ?? "")
            }
        }
    }

    func updatePrivacy(type: UserPrivacy.SettingType, atIndex index: Int) {
        guard let model = self.settingsGroup[type]?[index] else { return }
        var settingItems = [UserPrivacy]()
        self.settingsGroup.forEach { (_, value) in
            settingItems.append(contentsOf: value)
        }

        let items: [[String: Any]] = settingItems.map { (userPrivacy) -> [String: Any] in
            return ["privacyId": userPrivacy.privacyId,
                    "able": userPrivacy.privacyId == model.privacyId ? !userPrivacy.able : userPrivacy.able]
        }

        let parameters: [String: Any] = ["list": items]
        self.privacyEventAnalytics(model: model)
        QNetworking.request(UserApi.setPrivacy(parameters: parameters).mapi) { (response) in
            if response.code == .success {
                model.able = !model.able
                self.settingsGroup[type]?[index] = model
            } else {
                self.resultObject.onNext(.toast(response.message ?? "修改隐私设置失败"))
                self.refreshObject.onNext(index)
            }
        }
    }

    //埋点
    func privacyEventAnalytics(model: UserPrivacy) {
        let openTitle = (!model.able ? "打开" : "关闭")
         if model.name.contains("收藏") {
            let clickParams = ["privacyState": openTitle] as [String : Any]
             Tracker.track(event: SysAnalyticsNewAccountEventName.clickAccountCenterLPrivacyCollection.rawValue, properties: clickParams)
        } else if model.name.contains("评论") {
            let clickParams = ["privacyState": openTitle] as [String : Any]
            Tracker.track(event: SysAnalyticsNewAccountEventName.clickAccountCenterLPrivacyComment.rawValue, properties: clickParams)
        } else if model.name.contains("点赞") {
            let clickParams = ["privacyState": openTitle] as [String : Any]
            Tracker.track(event: SysAnalyticsNewAccountEventName.clickAccountCenterLPrivacyLikes.rawValue, properties: clickParams)
        }
    }
}

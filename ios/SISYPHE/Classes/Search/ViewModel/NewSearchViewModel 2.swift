//
//  NewSearchViewModel.swift
//  SISYPHE
//
//  Created by 张晨曦 on 2022/8/30.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import class RxRelay.BehaviorRelay
import RxSwift
import RxRelay
import Foundation
import RxCocoa

class NewSearchViewModel: QViewModel {
    
    let shadingWordRelay = BehaviorRelay<[ShadingWordModel]>(value: [ShadingWordModel]())
    // 底纹词
    func getShadingWord(searchShadingChannel: String) {
        let parameters = ["searchShadingChannel": searchShadingChannel]
        QNetworking.request(NewSearchApi.getShadingWord(parameters: parameters).mapi) { response in
            if response.code == .success {
                print("底纹词data-----\(response.data)")
                if let activityList = response.transform(type: ShadingWordModel.self, data: response.data as? [Any])  {
                    self.shadingWordRelay.accept(activityList)
                }
            }
        }
    }


    let associateWordRelay = BehaviorRelay<[AssociateWordModel]>(value: [AssociateWordModel]())
    // 联想词
    func getAssociateWord(searchKey: String, searchType: String) {
        let parameters = ["searchKey": searchKey, "searchType": searchType]
        QNetworking.request(NewSearchApi.getAssociateWord(parameters: parameters).mapi) { response in
            if response.code == .success {
                print("联想词data-----\(response.data)")
                if let activityList = response.transform(type: AssociateWordModel.self, data: response.data as? [Any])  {
                    self.associateWordRelay.accept(activityList)
                }
            }
        }
    }
    
    
    let getSearchPageBaseInfoRelay = BehaviorRelay<[SearchBaseInfoModel]>(value: [SearchBaseInfoModel]())
    // 搜索页基本信息
    func getSearchPageBaseInfo(searchPageDetailChannel: String) {
        let parameters = ["searchPageDetailChannel": searchPageDetailChannel]
        QNetworking.request(NewSearchApi.getSearchPageBaseInfo(parameters: parameters).mapi) { response in
            if response.code == .success {
                print("搜索页基本信息data-----\(response.data)")
                if let activityList = response.transform(type: SearchBaseInfoModel.self, data: response.data as? [Any])  {
                    self.getSearchPageBaseInfoRelay.accept(activityList)
                }
            }
        }
    }
    
    
//    let getSearchResultRelay = BehaviorRelay<[SearchBaseInfoModel]>(value: [SearchBaseInfoModel]())
//    // 搜索结果
//    func getSearchPageBaseInfo(searchPageDetailChannel: String) {
//        let parameters = ["searchPageDetailChannel": searchPageDetailChannel]
//        QNetworking.request(NewSearchApi.getSearchResult(parameters: parameters).mapi) { response in
//            if response.code == .success {
//                print("搜索结果data-----\(response.data)")
//                if let activityList = response.transform(type: SearchBaseInfoModel.self, data: response.data as? [Any])  {
//                    self.getSearchPageBaseInfoRelay.accept(activityList)
//                }
//            }
//        }
//    }
    
    
    let uploadLocalSearchRecordRelay = BehaviorRelay<Bool>(value: false)
    // 用户登录后上传本地搜索记录
    func uploadLocalSearchRecord(searchHistory: [String: Any]) {
        let parameters = ["searchHistory": searchHistory]
        QNetworking.request(NewSearchApi.uploadLocalSearchRecord(parameters: parameters).mapi) { response in
            if response.code == .success {
                print("用户登录后上传本地搜索记录data-----\(response.data)")
                self.uploadLocalSearchRecordRelay.accept(true)
            } else {
                QToast(message: response.message ?? "上传本地搜索记录失败")
            }
        }
    }

}

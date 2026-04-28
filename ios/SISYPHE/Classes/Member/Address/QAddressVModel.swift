//
//  QAddressVModel.swift
//  SISYPHE
//
//  Created by 西西弗文化传播有限公司 on 2019/12/4.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//

import class RxRelay.BehaviorRelay
import class RxSwift.PublishSubject
import class RxSwift.BehaviorSubject
import protocol RxSwift.ReactiveCompatible
import Differentiator


import UIKit
import RxCocoa

class QAddressVModel: QViewModel {

    var areaType: Int {
        switch self.areaCode {
        case .mainland:
            return 1
        case .hk:
            return 2
        case .macao:
            return 3
        case .taiwan:
            return 4
        }
    }

    var areaCode = SiSYPHEAuth.PhoneAreaCode.mainland
    var addressList = [QAddressModel]()
    var dataModel = BehaviorSubject(value: [
        SectionModel(model: "0", items: [""]),
        SectionModel(model: "1", items: [""]),
        SectionModel(model: "2", items: [""]),
        SectionModel(model: "3", items: [""]),
        SectionModel(model: "4", items: [false]),
    ])
    var addressModel = BehaviorRelay(value: QAddressModel())
    var cellEdit = PublishSubject<(IndexPath, Any)>()
    var saveTap = PublishSubject<Void>()

    override init() {
        super.init()
        cellEdit.subscribe(onNext: { [weak self] (path) in
            guard let self = self else { return }
            var items = try! self.dataModel.value()
            let section = path.0.section
            if section == 2 {
                let model = path.1 as! QAddressModel
                
                let item = self.addressModel.value
                item.provinceId = model.provinceId
                item.provinceName = model.provinceName
                item.cityName = model.cityName
                item.cityId = model.cityId
                item.areaName = model.areaName
                item.areaId = model.areaId
                self.addressModel.accept(item)
                
                items[0].items = [item.addressee ?? ""]
                items[1].items = [item.telephone ?? ""]
                items[2].items = [item.proviceCityArea]
                items[3].items = [item.address ?? ""]
                items[4].items = [item.isDefault]
                self.dataModel.onNext(items)
            } else if section == 4 {
                let flag = path.1 as! Bool
                
                let model = self.addressModel.value
                model.isDefault = flag
                self.addressModel.accept(model)
                items[0].items = [model.addressee ?? ""]
                items[1].items = [model.telephone ?? ""]
                items[2].items = [model.proviceCityArea]
                items[3].items = [model.address ?? ""]
                items[4].items = [model.isDefault]
                self.dataModel.onNext(items)
            }
        }).disposed(by: rx.disposeBag)
        
        saveTap.subscribe(onNext: { [weak self] (_) in
            guard let self = self else { return }
            QMainWindow?.endEditing(true)
            let model = self.addressModel.value
            guard let name = model.addressee?.withoutSpacesAndNewLines, name.count != 0 else {
                QToast(message: R.string.localizable.addressConsigneePlaceHolder())
                return
            }
            guard let phone = model.telephone?.withoutSpacesAndNewLines, phone.count == 11 else {
                QToast(message: R.string.localizable.addressMobilePlaceHolder())
                return
            }
            
            guard let zone = model.areaId?.withoutSpacesAndNewLines, zone.count > 0 else {
                QToast(message: R.string.localizable.addressLocationPlaceHolder())
                return
            }
            
            guard let address = model.address?.withoutSpacesAndNewLines, address.count != 0 else {
                QToast(message: R.string.localizable.addressLocationDetailPlaceHolder())
                return
            }
            if address.count > 50 {
                QToast(message: "详细地址字数不超过50字")
                return
            }
            if model.addressId > 0 {
                self.addressUpdate()
            } else {
                self.addressSave()
            }
        }).disposed(by: self.rx.disposeBag)
    }
    
}

extension QAddressVModel {
    
    func fetchAddressList(_ showsLoading: Bool = true) {
        QNetworking.request(QOrderApi.addressList(parameters: ["showsLoading": showsLoading]).mapi) { response in
            if response.code == .success {
                let array = response.transform(
                    type: QAddressModel.self, data: response.data as? [Any]
                ) ?? [QAddressModel]()
                self.addressList.removeAll()
                self.addressList.append(contentsOf: array)
                self.refreshObject.onNext(nil)
            } else {
                if response.code != .netLost {
                    self.resultObject.onNext(.toast(response.message ?? "地址获取失败"))
                    self.resultObject.onNext(.failed)
                } else {
                    self.resultObject.onNext(.lost)
                }
            }
        }
    }
    
    func addressUpdate() {
        let model = addressModel.value
        var params = model.toJSON()!
        params["isDefault"] = model.isDefault ? 1 : 0
        params["areaType"] = self.areaType
        params.removeValue(forKey: "allAddress")
        params.removeValue(forKey: "isSelected")
        QNetworking.request(QOrderApi.addressUpdate(params: params).mapi) { response in
            if response.code == .success {
                let address = response.transform(type: QAddressModel.self)
                address?.addressId = model.addressId
                self.resultObject.onNext(.next(address))
            } else {
                if response.code != .netLost {
                    self.resultObject.onNext(.toast(response.message ?? "地址更新失败"))
                }
            }
        }
        Tracker.track(event: SysAnalyticsAddressEventName.clickAddressEditSave.rawValue)
    }

    func addressSave() {
        let model = addressModel.value
        var params = model.toJSON()!
        params["isDefault"] = model.isDefault ? 1 : 0
        params["areaType"] = self.areaType
        params.removeValue(forKey: "allAddress")
        params.removeValue(forKey: "isSelected")
        QNetworking.request(QOrderApi.addressSave(params: params).mapi) { (model) in
            if model.code == .success {
                self.resultObject.onNext(.next(model.transform(type: QAddressModel.self)))
            } else {
                self.resultObject.onNext(.toast(model.message ?? "地址保存失败"))
            }
        }
        Tracker.track(event: SysAnalyticsAddressEventName.clickAddressAddSave.rawValue)
    }
    
    func addressDelete(pid: Int, index: Int) {
        QNetworking.request(QOrderApi.addressDelete(params: ["addressId": pid]).mapi) { (model) in
            if model.code == .success, index < self.addressList.count {
                let deleted = self.addressList.remove(at: index)
                if deleted.addressId == self.addressModel.value.addressId {
                    let address = self.addressList.first(where: { $0.isDefault }) ?? self.addressList.first
                    self.addressModel.accept(address ?? QAddressModel())
                }
                self.resultObject.onNext(.refresh(index))
                self.resultObject.onNext(.toast("地址删除成功"))
            } else {
                if model.code != .netLost {
                    self.resultObject.onNext(.toast("地址删除失败"))
                }
            }
        }
    }
}

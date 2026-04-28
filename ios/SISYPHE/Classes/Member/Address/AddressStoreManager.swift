//
//  AddressStoreManager.swift
//  SISYPHE
//
//  Created by Link on 2023/5/5.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class AddressStoreManager: NSObject {
    static let instance = AddressStoreManager()
    let StoreChoseAddressID = "StoreChoseAddressID"
    
    /// 当前存储的AddressID
    private var storeAddress: QAddressModel = QAddressModel()
    
    func storeAddressModal(address: QAddressModel) {
        if address.addressId == 0 || address.addressId != storeAddress.addressId {
            storeAddress = address
            let addressJson = address.toJSONString()
            if let addressJson = addressJson {
                QData.cache.set(string: addressJson, forKey: StoreChoseAddressID)
            }
        }
    }
    
    func fetchAddressModal() -> QAddressModel {
        if storeAddress.addressId != 0 {
            return storeAddress
        }
        let jsonString = QData.cache.string(forKey: StoreChoseAddressID)
        
        if jsonString.isEmpty {
            storeAddress = QAddressModel()
        }else{
            if let adressModel = QAddressModel.deserialize(from: jsonString) {
                storeAddress = adressModel
            } else{
                storeAddress = QAddressModel()
            }
        }
        return storeAddress
    }
}

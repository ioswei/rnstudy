//
//  SKUDisplayModel.swift
//  SISYPHE
//
//  Created by trimaximus on 2020/8/24.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import Foundation

class SKUDisplayModel {

    private(set) var displayName: String!
    private(set) var offline = true
    private(set) var soldOut = true
    private(set) var onSale = false
    init(value: String, otherSelectedValues: [String], lifeModel: LifeModel) {
        
        let skus = lifeModel.skus
        
        let multiProp = lifeModel.skuPrimaryProperty.count > 1
        
        let validValues = otherSelectedValues.filter({ !$0.isEmpty })
        let validSkus = skus.filter { (sku) -> Bool in
            var valid = false
            if multiProp {
                if value.contains("-") {
                    valid = sku.primaryProperty.contains(value)
                } else {
                    let primaryArray = sku.primaryProperty.split(separator: "-")
                    for primaryStr in primaryArray {
                        if primaryStr == value {
                            valid = true
                        }
                    }
                }
            } else {
                valid = sku.primaryProperty == value
            }
            for otherValue in validValues {
                if !sku.primaryProperty.contains(otherValue) {//只要不含有,就是false,除非全部含有
                    valid = false
                    break
                }
            }
            return valid
        }
        validSkus.forEach { (sku) in
            if sku.stockAmount > 0 {
                self.soldOut = false
            }
            if sku.publishStatus == 2 {
                self.offline = false
            }
            if !self.offline {
                self.onSale = sku.onSale == 0
            }
        }
        self.displayName = value
    }
}

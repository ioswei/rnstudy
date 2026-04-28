//
//  Object+Ext.swift
//  SISYPHE
//
//  Created by blank on 2023/6/15.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import Foundation

protocol TagPropertyProtocol {
    var spuSubjectTag: GoodsTagModel { get set }
    /// 运营标签 - 1.15.0
    var operationType: GoodsOperationType { get }
    /// 特色标签 - 1.15.0
    var featureType: GoodsFeatureType { get }
}

extension TagPropertyProtocol {
    var operationType: GoodsOperationType {
        if spuSubjectTag.hasPopularity {
            return .hot
        } else if spuSubjectTag.hasNew {
            return .new
        } else {
            return .none
        }
    }

    var featureType: GoodsFeatureType {
        /// 特色标签
        if spuSubjectTag.hasSisypheMade {
            return .sisyphe
        } else if spuSubjectTag.hasExclusiveCultural {
            return .life
        } else if spuSubjectTag.hasExclusiveChannel {
            return .channel
        } else {
            return .none
        }
    }
}

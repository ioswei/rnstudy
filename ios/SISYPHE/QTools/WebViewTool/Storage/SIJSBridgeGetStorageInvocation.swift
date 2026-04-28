//
//  SIJSBridgeGetStorageInvocation.swift
//  SISYPHE
//
//  Created by LuoHuanyu on 2024/8/2.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import MMKV
import SiSJSBridge

class SIJSBridgeGetStorageInvocation: SiSJSBridgeInvocation {
    override func invoke(withParameters parameters: [AnyHashable: Any]?) {
        guard let mmkv = MMKV.default() else {
            fail(withValues: nil, completed: true)
            return
        }
        
        guard let parameters = parameters,
              let key = parameters["key"] as? String
        else {
            fail(withValues: nil, completed: true)
            return
        }
        
        guard let typeValue = mmkv.string(forKey: "\(key)_type"),
              let type = JSStorageValueType(rawValue: typeValue)
        else {
            fail(withValues: nil, completed: true)
            return
        }
        
        switch type {
        case .string:
            let value = mmkv.string(forKey: key)
            finish(withValues: ["data": value ?? ""], completed: true)
        case .int:
            let value = mmkv.int64(forKey: key)
            finish(withValues: ["data": value], completed: true)
        case .double:
            let value = mmkv.double(forKey: key)
            finish(withValues: ["data": value], completed: true)
        case .bool:
            let value = mmkv.bool(forKey: key)
            finish(withValues: ["data": value], completed: true)
        case .json:
            guard let jsonString = mmkv.string(forKey: key),
                  let data = jsonString.data(using: .utf8),
                  let value = try? JSONSerialization.jsonObject(with: data, options: []) as? [AnyHashable: Any]
            else {
                fail(withValues: nil, completed: true)
                return
            }
            finish(withValues: ["data": value], completed: true)
        }
    }
}

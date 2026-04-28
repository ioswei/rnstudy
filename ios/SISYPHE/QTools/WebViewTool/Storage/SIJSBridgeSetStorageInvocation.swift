//
//  SIJSBridgeSetStorageInvocation.swift
//  SISYPHE
//
//  Created by LuoHuanyu on 2024/8/2.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import MMKV
import SiSJSBridge

enum JSStorageValueType: String {
    case string
    case int
    case double
    case bool
    case json
}

class SIJSBridgeSetStorageInvocation: SiSJSBridgeInvocation {
    override func invoke(withParameters parameters: [AnyHashable: Any]?) {
        guard let mmkv = MMKV.default() else {
            fail(withValues: nil, completed: true)
            return
        }
        
        guard let parameters = parameters,
              let key = parameters["key"] as? String,
              let value = parameters["value"]
        else {
            fail(withValues: nil, completed: true)
            return
        }
        
        if let value = value as? String {
            mmkv.set("string", forKey: "\(key)_type")
            mmkv.set(value, forKey: key)
        } else if let value = value as? Int64 {
            mmkv.set("int", forKey: "\(key)_type")
            mmkv.set(value, forKey: key)
        } else if let value = value as? Double {
            mmkv.set("double", forKey: "\(key)_type")
            mmkv.set(value, forKey: key)
        } else if let value = value as? Bool {
            mmkv.set("bool", forKey: "\(key)_type")
            mmkv.set(value, forKey: key)
        } else if let value = value as? [AnyHashable: Any], let jsonString = value.jsonString() {
            mmkv.set("json", forKey: "\(key)_type")
            mmkv.set(jsonString, forKey: key)
        } else {
            fail(withValues: nil, completed: true)
            return
        }
        
        finish(withValues: nil, completed: true)
    }
}

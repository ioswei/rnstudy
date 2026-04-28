//
//  WeakTimerDelegate.swift
//  SISYPHE
//
//  Created by awl on 2022/5/11.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class WeakTimerDelegate: NSObject {
    weak var target: NSObjectProtocol?

    init(target: NSObjectProtocol) {
        self.target = target
        super.init()
    }
    
    override func responds(to aSelector: Selector!) -> Bool {
        return (target?.responds(to: aSelector) ?? false) || super.responds(to: aSelector)
    }

    override func forwardingTarget(for aSelector: Selector!) -> Any? {
        return target
    }

}

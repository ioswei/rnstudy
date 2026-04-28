//
//  Observable+Logging.swift
//  SwiftHub
//
//  Created by Khoren Markosyan on 1/4/17.
//  Copyright © 2017 Khoren Markosyan. All rights reserved.
//

import Foundation
import class RxSwift.Observable
import class SiSYPHEBase.DebugLogTool

extension Observable {
    func logError(prefix: String = "Error: ") -> Observable<Element> {
        return self.do(onNext: nil,
                       onError: { error in
                           DebugLogTool.sprint("\(prefix)\(error)")
                       },
                       onCompleted: nil,
                       onSubscribe: nil,
                       onDispose: nil)
    }

    func logServerError(message: String) -> Observable<Element> {
        return self.do(onNext: nil,
                       onError: { error in
                           DebugLogTool.sprint("\(message)")
                           DebugLogTool.sprint("Error: \(error.localizedDescription). \n")
                       },
                       onCompleted: nil,
                       onSubscribe: nil,
                       onDispose: nil)
    }

    func logNext() -> Observable<Element> {
        return self.do(onNext: { element in
                           DebugLogTool.sprint("\(element)")
                       },
                       onError: nil,
                       onCompleted: nil,
                       onSubscribe: nil,
                       onDispose: nil)
    }
}

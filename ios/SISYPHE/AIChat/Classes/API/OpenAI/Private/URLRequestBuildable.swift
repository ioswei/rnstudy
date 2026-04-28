//
//  File.swift
//  
//
//  Created by Sergii Kryvoblotskyi on 02/04/2023.
//

import Foundation
#if canImport(FoundationNetworking)
import FoundationNetworking
#endif

protocol URLRequestBuildable {
    
    associatedtype ResultType
    
    func build(token: String, organizationIdentifier: String?, timeoutInterval: TimeInterval, sseEnable: Bool) throws -> URLRequest
    
    func sign(request: inout URLRequest) -> Bool
}

extension URLRequestBuildable {
    
    func sign(request: inout URLRequest) -> Bool {
        false
    }
}



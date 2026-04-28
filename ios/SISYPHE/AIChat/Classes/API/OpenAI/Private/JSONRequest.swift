//
//  JSONRequest.swift
//
//
//  Created by Sergii Kryvoblotskyi on 12/19/22.
//

import Foundation
#if canImport(FoundationNetworking)
import FoundationNetworking
#endif

final class JSONRequest<ResultType> {
    
    let body: Codable?
    let url: URL
    let method: String
    
    init(body: Codable? = nil, url: URL, method: String = "POST") {
        self.body = body
        self.url = url
        self.method = method
    }
}

extension JSONRequest: URLRequestBuildable {
    
    func build(token: String, organizationIdentifier: String?, timeoutInterval: TimeInterval, sseEnable: Bool) throws -> URLRequest {
        var request = URLRequest(url: url, timeoutInterval: timeoutInterval)
        request.setValue("application/json", forHTTPHeaderField: "Content-Type")
        //        request.setValue("Bearer \(token)", forHTTPHeaderField: "Authorization")
        //        request.setValue("11111", forHTTPHeaderField: "x-xxf-c-user-code")
        if let organizationIdentifier {
            //            request.setValue(organizationIdentifier, forHTTPHeaderField: "OpenAI-Organization")
            request.setValue(organizationIdentifier, forHTTPHeaderField: "X-DashScope-WorkSpace")
        }
        if sseEnable {
            request.setValue("enable", forHTTPHeaderField: "X-DashScope-SSE")
        }
        request.httpMethod = method
        if try sign(request: &request) {
            debugPrint("Request signed")
        } else if let body = body {
            request.httpBody = try JSONEncoder().encode(body)
        }
        return request
    }
    
}

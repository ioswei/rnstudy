//
//  AppDelegate+UniversalLinks.swift
//  SISYPHE
//
//  Created by LuoHuanyu on 2024/8/8.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import SiSYPHEUrlRoutes
import UIKit

extension AppDelegate {
    func handleUniversalLinkIfNeeed() {
        if let universalLink = universalLink {
            if handleUniversalLink(universalLink) {
                self.universalLink = nil
            }
        } else if let sisypheSchemeURL = sisypheSchemeURL {
            if handleSisypheURL(sisypheSchemeURL) {
                self.sisypheSchemeURL = nil
            }
        }
    }
    
    @discardableResult
    func handleUniversalLink(_ urlString: String) -> Bool {
        guard let components = URLComponents(string: urlString) else {
            return false
        }
        var queryDict: [String: Any]?
        if let queryItems = components.queryItems {
            queryDict = queryItems.reduce(into: [String: Any]()) { result, item in
                result[item.name] = item.value
            }
        }
        
        let urlString = "sisyphe:/\(components.path)"
        return routeToURL(urlString, queryDict) != nil
    }
    
    @discardableResult
    func handleSisypheURL(_ urlString: String) -> Bool {
        guard var components = URLComponents(string: urlString) else {
            return false
        }
        var queryDict: [String: Any]?
        if let queryItems = components.queryItems {
            queryDict = queryItems.reduce(into: [String: Any]()) { result, item in
                result[item.name] = item.value
            }
        }
        components.queryItems = nil
        guard let url = components.url else {
            return false
        }
        return routeToURL(url.absoluteString, queryDict) != nil
    }
}

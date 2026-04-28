//
//  RemoteResourcesManager.swift
//  SISYPHE
//
//  Created by LuoHuanyu on 2024/10/23.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import Alamofire
import Foundation
import SiSYPHEBase
import RxSwift

/// 管理远程资源。通过url下载资源，保存到本地，返回本地路径，优先读取Document目录下的缓存。
class RemoteResourcesManager: NSObject {
    static let shared = RemoteResourcesManager()
    
    override init() {
        super.init()
        createCacheDirectoryIfNeeded()
    }
    
    func download(url: URL, completion: @escaping (Result<URL, Error>) -> Void) {
        let cachePath = cachePathFor(url: url)
        if FileManager.default.fileExists(atPath: cachePath.path) {
            completion(.success(cachePath))
        } else {
            let task = URLSession.shared.downloadTask(with: url) { location, _, error in
                if let error = error {
                    completion(.failure(error))
                } else if let location = location {
                    do {
                        try FileManager.default.moveItem(at: location, to: cachePath)
                        completion(.success(cachePath))
                    } catch {
                        completion(.failure(error))
                    }
                }
            }
            task.resume()
        }
    }
    
    func createCacheDirectoryIfNeeded() {
        let cacheDirectory = FileManager.default.urls(for: .documentDirectory, in: .userDomainMask).first!.appendingPathComponent("RemoteResources")
        if !FileManager.default.fileExists(atPath: cacheDirectory.path) {
            try? FileManager.default.createDirectory(at: cacheDirectory, withIntermediateDirectories: true, attributes: nil)
        }
    }
    
    func cachePathFor(url: URL) -> URL {
        let cacheDirectory = FileManager.default.urls(for: .documentDirectory, in: .userDomainMask).first!.appendingPathComponent("RemoteResources")
        return cacheDirectory.appendingPathComponent(url.lastPathComponent)
    }
    
    func loadFonts() {
        logger.debug("开始加载自定义字体")
        UIFont.loadAllFontFile { success in
            if success {
                logger.debug("加载字体成功")
            } else {
                logger.debug("加载字体失败, 监听网络状态，网络可用时重新加载")
                self.loadFontsWhenNetworkReachable()
            }
        }
    }
    
    func loadFontsWhenNetworkReachable() {
        NetwrokMonitor.shared.status.skip(1).subscribe(onNext: { status in
            if status == .reachable {
                if NetworkReachabilityManager.default?.isReachableOnEthernetOrWiFi == true {
                    DispatchQueue.main.async {
                        logger.debug("开始加载自定义字体")
                        UIFont.loadAllFontFile { success in
                            print("加载字体：\(success)")
                        }
                    }
                }
            }
        }).disposed(by: self.rx.disposeBag)
    }
}

//
//  QDownload.swift
//  SISYPHE
//
//  Created by blank on 2024/3/19.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import Moya

class WebService {
    // response result type
    enum Result {
        case success(Data, URL)
        case failure(String)
    }
}

class FileSystem {
    static let documentsDirectory: URL = {
        let urls = FileManager.default.urls(for: .documentDirectory, in: .userDomainMask)
        return urls[urls.endIndex - 1]
    }()

//    static let cacheDirectory: URL = {
//        let urls = FileManager.default.urls(for: .cachesDirectory, in: .userDomainMask)
//        return urls[urls.endIndex - 1]
//    }()

    static let downloadDirectory: URL = {
        let directory: URL = FileSystem.documentsDirectory.appendingPathComponent("Download/")
        return directory
    }()
}

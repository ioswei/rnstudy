//
//  QDownProvider.swift
//  SISYPHE
//
//  Created by sy.best on 2023/12/8.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import Foundation
import Moya
import class SiSYPHEBase.DebugLogTool
import Zip

enum FileDownloadService {
    case downloadZipFile(url: URL)
}

extension FileDownloadService: TargetType {
    var baseURL: URL {
        switch self {
        case .downloadZipFile(let url):
            return url
        }
    }

    var path: String {
        return ""
    }

    var method: Moya.Method {
        return .get
    }

    var task: Task {
        return .downloadDestination { _, _ in
            let documentURL = FileManager.default.urls(for: .documentDirectory, in: .userDomainMask)[0]
            let fileURL = documentURL.appendingPathComponent("downloadedFile.zip")
            return (fileURL, [.removePreviousFile, .createIntermediateDirectories])
        }
    }

    var headers: [String: String]? {
        return nil
    }

    var sampleData: Data {
        return Data()
    }
}

class QDownProvider: NSObject {
    static let instance = QDownProvider()
    let provider = MoyaProvider<FileDownloadService>()

    /// 下载完成
    var downLoadFinishBlock: ((String) -> Void)?

    func startDownloadZipUrl(url: String = "", fileName: String = "unzippedFolder") {
        if url.isEmpty {
            /// 为空
            return
        }
        provider.request(.downloadZipFile(url: URL(string: url)!)) { result in
            switch result {
            case .success:
                DebugLogTool.sprint("Zip file downloaded successfully")
                // 处理下载完成的 .zip 文件，例如解压缩等
                self.unzipFile(fileName: fileName)
            case .failure(let error):
                DebugLogTool.sprint("Error downloading zip file: \(error.localizedDescription)")
                // 处理下载失败的情况
            }
        }
    }

    func unzipFile(fileName: String = "unzippedFolder") {
        do {
            let documentURL = FileManager.default.urls(for: .documentDirectory, in: .userDomainMask)[0]
            let zipFilePath = documentURL.appendingPathComponent("downloadedFile.zip")
            let destinationURL = documentURL.appendingPathComponent("\(fileName)")

            try Zip.unzipFile(zipFilePath, destination: destinationURL, overwrite: true, password: nil)
            downLoadFinishBlock?(fileName)
            DebugLogTool.sprint("Zip file successfully extracted to \(destinationURL.path)")
        } catch {
            DebugLogTool.sprint("Error extracting zip file: \(error.localizedDescription)")
        }
    }

    func isUnzippedFolderExist(fileName: String = "unzippedFolder") -> Bool {
        let documentURL = FileManager.default.urls(for: .documentDirectory, in: .userDomainMask)[0]
        let destinationURL = documentURL.appendingPathComponent("\(fileName)")
        return FileManager.default.fileExists(atPath: destinationURL.path)
    }
}

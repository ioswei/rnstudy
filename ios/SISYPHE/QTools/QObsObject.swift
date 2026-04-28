//
//  QObsObject.swift
//  SISYPHE
//
//  Created by 西西弗文化传播有限公司 on 2019/11/27.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSON
import Moya
import SwiftUI
import UIKit

enum UploadImageChannelType {
    case normal, ugc, normalAnonymous, ocr, calendar
}

enum UploadImageApi: SNetworkingPostImages {
    case normal(data: UIImage)
    case ugc(data: UIImage)
    case normalAnonymous(data: UIImage)
    case ocr(data: UIImage)
    case calendar(data: UIImage)

    var path: String {
        switch self {
        case .normal:
            return "app-application-common-api-v2/common/file/upload-picture"
        case .ugc:
            return "app-application-common-api-v2/common/file/upload-picture-no-sensitive"
        case .normalAnonymous:
            return "app-application-common-api-v2/anonymous/common/file/upload-picture"
        case .calendar:
            return "app-application-content-api-v2/anonymous/experience/recognition/scanCodeExperience"
        case .ocr:
            return "app-application-content-api-v2/anonymous/review/tool/getOrcText"
        }
    }

    var image: UIImage {
        switch self {
        case let .normal(data),
             let .ugc(data),
             let .normalAnonymous(data),
             let .ocr(data),
             let .calendar(data):
            return data
        }
    }

    var maxByteLength: Int {
        switch self {
        case .normal, .ugc, .ocr, .normalAnonymous:
            return maxByteLengthConfig
        case .calendar:
            return calendarMaxByteLengthConfig
        }
    }
}

// 限制最大字节
private let maxByteLengthConfig = 1 * 1024 * 1024
// 阅历限制最大字节
private let calendarMaxByteLengthConfig = 900 * 1024

class QObsObject: HandyJSON {
    /// 文件名
    var fileName = ""
    /// 文件url地址
    var url = ""

    required init() {}

    /// 上传多张图片
    /// - Parameters:
    ///   - images: 图片数组
    ///   - channel: 渠道
    ///   - isCompletionError: 是否补全失败的图片URL，将失败的补全为空字符串
    ///   - resultModel: 阅历使用
    ///   - result: 上传之后的URL
    class func uploadImage(images: [UIImage], channel: UploadImageChannelType = .normal, isCompletionError: Bool = false, resultModel: ((Any?) -> Void)? = nil, result: @escaping ([String]) -> Void) {
        var urlStrings = [String]()
        let uploadGroup = DispatchGroup()
        images.forEach { originalImage in
            guard let image = originalImage.compressTo(maxSizeInBytes: channel == .calendar ? calendarMaxByteLengthConfig : maxByteLengthConfig) else {
                return
            }
            uploadGroup.enter()
            var target = UploadImageApi.normal(data: image).mapi
            if channel == .ugc {
                target = UploadImageApi.ugc(data: image).mapi
            } else if channel == .normalAnonymous {
                target = UploadImageApi.normalAnonymous(data: image).mapi
            } else if channel == .ocr {
                target = UploadImageApi.ocr(data: image).mapi
            } else if channel == .calendar {
                target = UploadImageApi.calendar(data: image).mapi
            }
            QNetworking.request(target) { response in
                if channel == .ocr {
                    QOCRLoadActivity.share.dismiss()
                    if response.code == .success {
                        if let responseList = response.transform(type: ocrWordModel.self, data: response.data as? [Any]) {
                            urlStrings.removeAll()
                            _ = responseList.map({ urlStrings.append($0.words) })
                        }
                    } else {
                        QToast(message: response.message ?? "图片上传失败")
                    }
                } else if channel == .calendar {
                    QOCRLoadActivity.share.dismiss()
                    if response.code == .success {
                        if let model = response.transform(type: CalendarScanModel.self) {
                            model.jumpType = .scan
                            resultModel?(model)
                        } else {
                            let model = CalendarScanModel()
                            model.jumpType = .error
                            resultModel?(model)
                        }
                    } else {
                        let model = CalendarScanModel()
                        model.jumpType = .error
                        resultModel?(model)
                    }
                } else {
                    if response.code == .success, let object = response.transform(type: QObsObject.self) {
                        urlStrings.append(object.url)
                    } else {
                        if isCompletionError {
                            urlStrings.append("")
                        }
                        QToast(message: response.message ?? "图片上传失败")
                    }
                }
                uploadGroup.leave()
            }
        }
        uploadGroup.notify(queue: .main) {
            result(urlStrings)
        }
    }
}

struct ocrWordModel: HandyJSON {
    var words: String = ""
}

enum CalendarJumpType {
    /// 扫码日期
    case scan
    /// 当天
    case current
    /// error
    case error
}

class CalendarScanModel: HandyJSON {
    var calendarDate = "" // （yyyy-mm-dd 2024-01-01）
    var calendarType: Int = 1 // 1-标准版,2-生肖版,可用值:1,2
    // 1：图像识别大于阈值直接响应  2：ocr和图像识别重合比较成功响应  3：有ocr无图像识别  4：有图像识别无ocr
    var recognizeType = 1

    var jumpType = CalendarJumpType.scan
    //====自定义

    required init() {}
}


extension UIImage {
    
    /// 压缩图片到指定的文件大小
    /// - Parameters:
    ///   - maxSizeInBytes: 目标文件大小（以字节为单位）
    ///   - compressionStep: 每次调整的压缩比率，范围为 (0, 1)（默认值为0.05）
    /// - Returns: 压缩后的UIImage，如果无法压缩到目标大小，则返回nil
    func compressTo(maxSizeInBytes: Int, compressionStep: CGFloat = 0.05) -> UIImage? {
        guard maxSizeInBytes > 0 else { return nil }
        
        var compression: CGFloat = 1.0
        guard var imageData = self.jpegData(compressionQuality: compression) else { return nil }
        
        // 如果初始大小小于目标大小，直接返回
        if imageData.count <= maxSizeInBytes {
            print("jpg格式大小：\(imageData.count / 1024)KB")
            return UIImage(data: imageData)
        }
        
        while imageData.count > maxSizeInBytes && compression > 0.01 {
            compression -= compressionStep
            if let newImageData = self.jpegData(compressionQuality: compression) {
                imageData = newImageData
            } else {
                break
            }
        }
        print("压缩后大小：\(imageData.count / 1024)KB")
        return UIImage(data: imageData)
    }
}

//
//  FindSimilarBooksViewModel.swift
//  SISYPHE
//
//  Created by LuoHuanyu on 2024/6/6.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import Foundation
import Moya
import SiSYPHEUrlRoutes
import UIKit

enum SimilarBookAPI: SNetworkingProtocol {
    case find(spuCode: String)
    
    var method: Moya.Method {
        .post
    }
    
    var path: String {
        "app-application-common-api-v2/anonymous/similarity/find"
    }
    
    var task: Task {
        switch self {
        case .find(let spuCode):
            return .requestParameters(parameters: ["spuCode": spuCode], encoding: JSONEncoding.default)
        }
    }
    
    var sampleData: Data {
        return Data()
    }
}

import SwiftUI

class FindSimilarBooksViewModel {
#if DEBUG
    @AppStorage("FindSimilarBooksViewModel.useMockData") static var useMockData = false
#endif
    
    func findSimilarBooks(_ spuCode: String) async throws -> [SimilarBook] {
        do {
            return try await withCheckedThrowingContinuation { continuation in
                
                /// 埋点
                Tracker.track(event: QBuryPoint.GoodsSimilarityRequest, properties: ["GoodsSpuCode": spuCode])
                /// 请求
                QNetworking.request(.api(SimilarBookAPI.find(spuCode: spuCode)), responseHandler: { response in
#if DEBUG
                    if FindSimilarBooksViewModel.useMockData {
                        continuation.resume(returning: SimilarBook.mockList)
                        return
                    }
#endif
                    guard response.code == .success else {
                        continuation.resume(throwing: MoyaError.requestMapping("Response error: \(response.code)"))
                        return
                    }
                    if let books = SIConversionTool<SimilarBook>().parseArray(response.data as? [Any]) {
                        continuation.resume(returning: books)
                    } else {
                        continuation.resume(throwing: MoyaError.requestMapping("Mapping Failed"))
                    }
                })
            }
        } catch {
            throw error
        }
    }
}

struct SimilarBook: Codable, Identifiable {
    var id: String {
        spuCode
    }
    
    let coverURL: URL?
    let name: String
    let recommendedReasonDesc: String
    let spuCode: String
    
    private enum CodingKeys: String, CodingKey {
        case coverURL = "appImgUrl"
        case name = "appShowName"
        case recommendedReasonDesc
        case spuCode
    }
    
    static let mock = SimilarBook(
        coverURL: .init(string: "https://imagespzt.sisyphe.top/2024/04/08/6b02a4bc-b72e-40cd-a35e-2e4c8107abca0.jpg")!,
        name: "我还能看到多少次满月升起",
        recommendedReasonDesc: "推荐了，你看不看吧",
        spuCode: "BK00000000001FC4A"
    )
    
    static var mockList: [SimilarBook] { [
        .init(
            coverURL: .init(
                string: "https://imagespzt.sisyphe.top/2024/05/21/3ac87791-de21-40ca-b622-c92938f98be256.jpg"),
            name: "罗斯福总统夫人回忆录",
            recommendedReasonDesc: "不同作者",
            spuCode: "BK000000000029092"
        ),
        .init(
            coverURL: .init(
                string: "https://imagespzt.sisyphe.top/2024/04/08/6b02a4bc-b72e-40cd-a35e-2e4c8107abca0.jpg"),
            name: "我还能看到多少次满月升起",
            recommendedReasonDesc: "日本人写的",
            spuCode: "BK00000000001FC4A"
        ),
        .init(
            coverURL: .init(
                string: "https://imagespzt.sisyphe.top/2024/05/28/f4766358-a61c-4b6d-a2e2-47b06024aeff1.jpg"),
            name: "林中水滴",
            recommendedReasonDesc: "没啥原因",
            spuCode: "BK0000000000292AE"
        ),
        .init(
            coverURL: .init(
                string: "https://imagespzt.sisyphe.top/2024/05/22/2d866212-f3cb-438c-bccf-0f0e14fa26c20.jpg"),
            name: "猛虎下山",
            recommendedReasonDesc: "别被名字骗了，讲的不是这故事~",
            spuCode: "BK000000000028A19"
        ),
        .init(
            coverURL: .init(
                string: "https://imagespzt.sisyphe.top/2024/05/29/522d324f-02a2-42be-93d1-71ed5440a6300.jpg"),
            name: "浮光掠影",
            recommendedReasonDesc: "名字还不错",
            spuCode: "BK0000000000294C8"
        ),
        .init(
            coverURL: .init(
                string: "https://imagespzt.sisyphe.top/2024/05/09/73ae3934-195d-4acd-933e-7eda4fd2b86c0.jpg"),
            name: "续窗边的小豆豆",
            recommendedReasonDesc: "日本👵🏻写的",
            spuCode: "BK000000000028807"
        ),
        .init(
            coverURL: .init(
                string: "https://obs-sisyspzt.obs.cn-north-1.myhuaweicloud.com/2021/IMG93/APP_IMG_93/BK000000000016254001.jpg"),
            name: "鬼灭之刃17:继承者们",
            recommendedReasonDesc: "二次元都知道吧",
            spuCode: "BK000000000016250"
        ),
        .init(
            coverURL: .init(
                string: "https://imagespzt.sisyphe.top/2023/11/28/20870cad-cf0d-41aa-9d4e-11a6a2de34c29.png"),
            name: "哈尔的移动城堡",
            recommendedReasonDesc: "算神作了",
            spuCode: "BK0000000000243E6"
        ),
        .init(
            coverURL: .init(
                string: "https://imagespzt.sisyphe.top/2024/04/30/d0c8e71b-09e8-4610-a889-d051f1a6af6d49.png"),
            name: "契诃夫短篇小说精选(珍藏版)",
            recommendedReasonDesc: "历史级别的小说",
            spuCode: "BK0000000000289F2"
        ),
        .init(
            coverURL: .init(
                string: "https://imagespzt.sisyphe.top/2024/05/14/2061be28-5a10-4f60-97e5-3a9b1b0517f511.png"),
            name: "二胎记",
            recommendedReasonDesc: "这也能出书？",
            spuCode: "BK000000000028FD3"
        ),
        .init(
            coverURL: .init(
                string: "https://imagespzt.sisyphe.top/2024/05/23/4b432a17-c9c1-4334-a3ad-9a98ffd3967e58.jpg"),
            name: "见一面吧",
            recommendedReasonDesc: "唠个嗑吧",
            spuCode: "BK000000000029529"
        ),
        .init(
            coverURL: .init(
                string: "https://imagespzt.sisyphe.top/2024/03/26/a30bd140-7f36-4e4b-b7a6-b41bf1ce2db60.jpg"),
            name: "平面国",
            recommendedReasonDesc: "思维训练",
            spuCode: "BK000000000027AC0"
        )
        
    ].shuffled()
    }
}

extension String {
    var url: URL? {
        URL(string: self)
    }
}

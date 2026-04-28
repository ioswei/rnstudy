//
//  QApi.swift
//  SISYPHE
//
//  Created by 西西弗文化传播有限公司 on 2019/11/13.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//

import class HandyJSON.JSONDeserializer
import protocol HandyJSON.HandyJSON
import class RxSwift.Observable
import HandyJSON
import Moya
import RxCocoa
import RxSwift
import SiSYPHENetworkCache
import UIKit
import SiSYPHEBase

struct QApi {
    /// 缓存策略
    enum CachePolicy {
        /**
         * 默认策略
         * 请求前先检查是否存在未过期缓存
         * 若存在未过期缓存，直接返回缓存结果，不再进行网络请求
         * 若不存在未过期缓存，则清理缓存（若存在），并进行网络请求，刷新缓存，返回结果
         */
        case `default`

        /**
         * 缓存优先
         * 请求前先检查是否存在未过期缓存
         * 若存在未过期缓存，返回缓存结果，并进行网络请求
         * 网络请求完成后刷新缓存，返回结果
         */
        case cacheFirst
    }

    var userApi: UserApi!
    var focusConfigApi: FoucsConfigApi!
    var indexApi: IndexApi!
    var articleAPI: ArticleApi!
    var bookDetailApi: BookDetailApi!
    var orderApi: QOrderApi!
    var mallAPI: MallAPI!
    var commentAPI: QCommentApi!
    var storeAPI: StoreAPI!
    var messageCenterAPI: MessageCenterApi!
    var imAPI: SIMAPI!
    var virtualStoreAPI: VirtualStoreApi!
    var choicenessAPI: ChoicenessAPI!
    var culturalActivityAPI: CulturalActivityApi!
    var authorApi: AuthorApi!
    var cardsApi: CardsApi!
    var themeApi: ThemeAPI!
    var integralApi: IntegralApi!
    var searchApi: NewSearchApi!
    var videoDetailApi: VideoDetailApi!
    var childrenApi: ChildrenApi!
    var ugcApi: UGCApi!
    var mapApi: MapApi!
    var sweepApi: SweepApi!
    var discoveryApi: DiscoveryApi!
    var newBookAPI: NewBookAPI!
    var filterGoodsApi: FilterGoodsApi!
    var newBookListApi: NewBookListApi!
    var newReadDynamicApi: NewReadDynamicApi!
    var libraryApi: LifeLibraryApi!
    
    /// 2.1.0商城首页
    var newMallApi: NewMallApi!
    
    /// 客服
    var sobotApi: SobotApi!
    
    var abTestApi: QABTestAPI!

    var sApi: SApi!
    
    init(discovery: DiscoveryApi) {
        discoveryApi = discovery
    }

    init(sweep: SweepApi) {
        sweepApi = sweep
    }

    init(ugc: UGCApi) {
        ugcApi = ugc
    }

    init(map: MapApi) {
        mapApi = map
    }

    init(children: ChildrenApi) {
        childrenApi = children
    }

    init(virtualStoreApi: VirtualStoreApi) {
        virtualStoreAPI = virtualStoreApi
    }

    init(theme: ThemeAPI) {
        themeApi = theme
    }

    init(card: CardsApi) {
        cardsApi = card
    }

    init(user: UserApi) {
        userApi = user
    }

    init(home: IndexApi) {
        indexApi = home
    }

    init(theme: ArticleApi) {
        articleAPI = theme
    }

    init(order: QOrderApi) {
        orderApi = order
    }

    init(bookDetail: BookDetailApi) {
        bookDetailApi = bookDetail
    }

    init(choiceness: ChoicenessAPI) {
        choicenessAPI = choiceness
    }

    init(focusConfig: FoucsConfigApi) {
        focusConfigApi = focusConfig
    }

    init(mallAPI: MallAPI) {
        self.mallAPI = mallAPI
    }

    init(commentAPI: QCommentApi) {
        self.commentAPI = commentAPI
    }

    init(storeAPI: StoreAPI) {
        self.storeAPI = storeAPI
    }

    init(messageCenterApi: MessageCenterApi) {
        messageCenterAPI = messageCenterApi
    }

    init(imAPI: SIMAPI) {
        self.imAPI = imAPI
    }

    init(culturalActivityAPI: CulturalActivityApi) {
        self.culturalActivityAPI = culturalActivityAPI
    }

    init(authorApi: AuthorApi) {
        self.authorApi = authorApi
    }

    init(integralApi: IntegralApi) {
        self.integralApi = integralApi
    }

    init(searchApi: NewSearchApi) {
        self.searchApi = searchApi
    }

    init(videoDetailApi: VideoDetailApi) {
        self.videoDetailApi = videoDetailApi
    }

    init(newbookapi: NewBookAPI) {
        newBookAPI = newbookapi
    }

    // 筛选
    init(filterGoodsApi: FilterGoodsApi) {
        self.filterGoodsApi = filterGoodsApi
    }

    // 新建书单
    init(newBookListApi: NewBookListApi) {
        self.newBookListApi = newBookListApi
    }

    // 新建阅读状态
    init(newReadDynamicApi: NewReadDynamicApi) {
        self.newReadDynamicApi = newReadDynamicApi
    }

    /// 文创
    init(libraryApi: LifeLibraryApi) {
        self.libraryApi = libraryApi
    }

    /// 客服
    init(sobotApi: SobotApi) {
        self.sobotApi = sobotApi
    }
    
    // A/B Test
    init(abTestApi: QABTestAPI) {
        self.abTestApi = abTestApi
    }
    
    //S
    init(sApi: SApi) {
        self.sApi = sApi
    }
    
    init(newMallApi: NewMallApi) {
        self.newMallApi = newMallApi
    }
}

enum QApiTarget {
    /// 数据接口
    case api(_ api: QApi)
    /// 上传图片
    case uploadImage(datas: [MultipartFormData])
    /// 上传图片(匿名)
    case anonymousUploadImage(datas: [MultipartFormData])
    /// 上传图片
    case ugcUploadImage(datas: [MultipartFormData])
    /// 上传OCR图片
    case ocrUploadImage(datas: [MultipartFormData])
    /// 上传阅历图片
    case ocrScanImage(datas: [MultipartFormData])

    /// 缓存策略
    var cachePolicy: QApi.CachePolicy {
        return .default
    }
}

extension QApiTarget: SiSYPHENetworkCacheProtocol {
    var cachedPath: String {
        switch self {
        case let .api(api):
            if api.mallAPI != nil {
                return api.mallAPI.cachedPath
            }
            if api.articleAPI != nil {
                return api.articleAPI.cachedPath
            }
            if api.virtualStoreAPI != nil {
                return api.virtualStoreAPI.cachedPath
            }
            if api.authorApi != nil {
                return api.authorApi.cachedPath
            }
            if api.storeAPI != nil {
                return api.storeAPI.cachedPath
            }
            if api.themeApi != nil {
                return api.themeApi.cachedPath
            }
            if api.childrenApi != nil {
                return api.childrenApi.cachedPath
            }
            if api.newBookAPI != nil {
                return api.newBookAPI.cachedPath
            }
            if api.filterGoodsApi != nil {
                return api.filterGoodsApi.cachedPath
            }
            if api.newBookListApi != nil {
                return api.newBookListApi.cachedPath
            }
            if api.newReadDynamicApi != nil {
                return api.newReadDynamicApi.cachedPath
            }
            if api.libraryApi != nil {
                return api.libraryApi.cachedPath
            }
            if api.orderApi != nil {
                return api.orderApi.cachedPath
            }
            if api.indexApi != nil {
                return api.indexApi.cachedPath
            }
            if api.focusConfigApi != nil {
                return api.focusConfigApi.cachedPath
            }
            if api.searchApi != nil {
                return api.searchApi.cachedPath
            }
            if api.sApi != nil {
                return api.sApi.cachedPath
            }
            if api.newMallApi != nil {
                return api.newMallApi.cachedPath
            }
            if api.sobotApi != nil {
                return api.sobotApi.cachedPath
            }
            return ""
        default:
            return ""
        }
    }

    var cachedParameters: [String: Any]? {
        switch self {
        case let .api(api):
            if api.mallAPI != nil {
                return api.mallAPI.cachedParameters
            }
            if api.articleAPI != nil {
                return api.articleAPI.cachedParameters
            }
            if api.virtualStoreAPI != nil {
                return api.virtualStoreAPI.cachedParameters
            }
            if api.authorApi != nil {
                return api.authorApi.cachedParameters
            }
            if api.storeAPI != nil {
                return api.storeAPI.cachedParameters
            }
            if api.themeApi != nil {
                return api.themeApi.cachedParameters
            }
            if api.childrenApi != nil {
                return api.childrenApi.cachedParameters
            }
            if api.filterGoodsApi != nil {
                return api.filterGoodsApi.cachedParameters
            }
            if api.newBookListApi != nil {
                return api.newBookListApi.cachedParameters
            }
            if api.libraryApi != nil {
                return api.libraryApi.cachedParameters
            }
            if api.orderApi != nil {
                return api.orderApi.cachedParameters
            }
            if api.indexApi != nil {
                return api.indexApi.cachedParameters
            }
            if api.focusConfigApi != nil {
                return api.focusConfigApi.cachedParameters
            }
            if api.searchApi != nil {
                return api.searchApi.cachedParameters
            }
            if api.sApi != nil {
                return api.sApi.cachedParameters
            }
            if api.newMallApi != nil {
                return api.newMallApi.cachedParameters
            }
            if api.sobotApi != nil {
                return api.sobotApi.cachedParameters
            }
            return nil
        default:
            return nil
        }
    }

    var cacheExpireSeconds: TimeInterval {
        switch self {
        case let .api(api):
            if api.mallAPI != nil {
                return api.mallAPI.cacheExpireSeconds
            }
            if api.articleAPI != nil {
                return api.articleAPI.cacheExpireSeconds
            }
            if api.virtualStoreAPI != nil {
                return api.virtualStoreAPI.cacheExpireSeconds
            }
            if api.authorApi != nil {
                return api.authorApi.cacheExpireSeconds
            }
            if api.storeAPI != nil {
                return api.storeAPI.cacheExpireSeconds
            }
            if api.themeApi != nil {
                return api.themeApi.cacheExpireSeconds
            }
            if api.childrenApi != nil {
                return api.childrenApi.cacheExpireSeconds
            }
            if api.filterGoodsApi != nil {
                return api.filterGoodsApi.cacheExpireSeconds
            }
            if api.newBookListApi != nil {
                return api.newBookListApi.cacheExpireSeconds
            }
            if api.newReadDynamicApi != nil {
                return api.newReadDynamicApi.cacheExpireSeconds
            }
            if api.libraryApi != nil {
                return api.libraryApi.cacheExpireSeconds
            }
            if api.orderApi != nil {
                return api.orderApi.cacheExpireSeconds
            }
            if api.indexApi != nil {
                return api.indexApi.cacheExpireSeconds
            }
            if api.focusConfigApi != nil {
                return api.focusConfigApi.cacheExpireSeconds
            }
            if api.searchApi != nil {
                return api.searchApi.cacheExpireSeconds
            }
            if api.sApi != nil {
                return api.sApi.cacheExpireSeconds
            }
            if api.newMallApi != nil {
                return api.newMallApi.cacheExpireSeconds
            }
            if api.sobotApi != nil {
                return api.sobotApi.cacheExpireSeconds
            }
            return 0
        default:
            return 0
        }
    }
}

enum DomainType: Int {
    case main = 0
    case fts // 快捷加速域名
}

extension QApiTarget: TargetType {
    // 基础URL
    var baseURL: URL {
        if domainType == .fts {
            return URL(string: QHostConfig.ftsDomain)!
        } else {
            return URL(string: QHostConfig.mainDomain)!
        }
    }

    var domainType: DomainType {
        switch self {
        /// 需要切换域名的api
        case let .api(api):
            if api.orderApi != nil { /// 使用特殊域名的情况
                return api.orderApi.domainType
            }
            if api.focusConfigApi != nil { /// 使用特殊域名的情况
                return api.focusConfigApi.domainType
            }
        default:
            return .main
        }
        return .main
    }

    // (UIScrollView加载失败站位图刷新)
    var isEmptyFailViewRefresh: Bool {
        switch self {
        case let .api(api):
            if api.orderApi != nil {
                return api.orderApi.isEmptyFailViewRefresh
            }
            return true
        default:
            return true
        }
    }
    
    // (UIScrollView空页面站位图刷新)
    var isEmptyViewRefresh: Bool {
        switch self {
        case let .api(api):
            if api.cardsApi != nil {
                return api.cardsApi.isEmptyViewRefresh
            }
            if api.themeApi != nil {
                return api.themeApi.isEmptyViewRefresh
            }
            if api.indexApi != nil {
                return api.indexApi.isEmptyViewRefresh
            }
            if api.articleAPI != nil {
                return api.articleAPI.isEmptyViewRefresh
            }
            if api.orderApi != nil {
                return api.orderApi.isEmptyViewRefresh
            }
            if api.bookDetailApi != nil {
                return api.bookDetailApi.isEmptyViewRefresh
            }
            if api.choicenessAPI != nil {
                return false
            }
            if api.focusConfigApi != nil {
                return api.focusConfigApi.isEmptyViewRefresh
            }
            if api.mallAPI != nil {
                return api.mallAPI.isEmptyViewRefresh
            }
            if api.commentAPI != nil {
                return api.commentAPI.isEmptyViewRefresh
            }
            if api.storeAPI != nil {
                return api.storeAPI.isEmptyViewRefresh
            }
            if api.messageCenterAPI != nil {
                return api.messageCenterAPI.isEmptyViewRefresh
            }
            if api.imAPI != nil {
                return api.imAPI.isEmptyViewRefresh
            }
            if api.virtualStoreAPI != nil {
                return api.virtualStoreAPI.isEmptyViewRefresh
            }
            if api.culturalActivityAPI != nil {
                return api.culturalActivityAPI.isEmptyViewRefresh
            }
            if api.authorApi != nil {
                return api.authorApi.isEmptyViewRefresh
            }
            if api.integralApi != nil {
                return api.integralApi.isEmptyViewRefresh
            }
            if api.searchApi != nil {
                return api.searchApi.isEmptyViewRefresh
            }
            if api.videoDetailApi != nil {
                return api.videoDetailApi.isEmptyViewRefresh
            }
            if api.ugcApi != nil {
                return api.ugcApi.isEmptyViewRefresh
            }
            if api.mapApi != nil {
                return api.mapApi.isEmptyViewRefresh
            }
            if api.childrenApi != nil {
                return api.childrenApi.isEmptyViewRefresh
            }
            if api.discoveryApi != nil {
                return api.discoveryApi.isEmptyViewRefresh
            }
            if api.sweepApi != nil {
                return api.sweepApi.isEmptyViewRefresh
            }
            if api.newBookAPI != nil {
                return api.newBookAPI.isEmptyViewRefresh
            }
            if api.filterGoodsApi != nil {
                return api.filterGoodsApi.isEmptyViewRefresh
            }
            if api.newBookListApi != nil {
                return api.newBookListApi.isEmptyViewRefresh
            }
            if api.newReadDynamicApi != nil {
                return api.newReadDynamicApi.isEmptyViewRefresh
            }
            if api.abTestApi != nil {
                return api.abTestApi.isEmptyViewRefresh
            }
            if api.libraryApi != nil {
                return api.libraryApi.isEmptyViewRefresh
            }
            if api.sApi != nil {
                return api.sApi.isEmptyViewRefresh
            }
            if api.newMallApi != nil {
                return api.newMallApi.isEmptyViewRefresh
            }
            if api.sobotApi != nil {
                return api.sobotApi.isEmptyViewRefresh
            }
            return api.userApi.isEmptyViewRefresh
        case .uploadImage,
             .ugcUploadImage,
             .ocrUploadImage,
             .ocrScanImage,
             .anonymousUploadImage:
            return false
        }
    }

    // 请求类型
    var method: Moya.Method {
        switch self {
        case let .api(api):
            if api.themeApi != nil {
                return api.themeApi.method
            }
            if api.cardsApi != nil {
                return api.cardsApi.method
            }
            if api.indexApi != nil {
                return api.indexApi.method
            }
            if api.articleAPI != nil {
                return api.articleAPI.method
            }
            if api.orderApi != nil {
                return api.orderApi.method
            }
            if api.bookDetailApi != nil {
                return api.bookDetailApi.method
            }
            if api.choicenessAPI != nil {
                return api.choicenessAPI.method
            }
            if api.focusConfigApi != nil {
                return api.focusConfigApi!.method
            }
            if api.mallAPI != nil {
                return api.mallAPI.method
            }
            if api.commentAPI != nil {
                return api.commentAPI.method
            }
            if api.storeAPI != nil {
                return api.storeAPI.method
            }
            if api.messageCenterAPI != nil {
                return api.messageCenterAPI.method
            }
            if api.imAPI != nil {
                return api.imAPI.method
            }
            if api.virtualStoreAPI != nil {
                return api.virtualStoreAPI.method
            }
            if api.culturalActivityAPI != nil {
                return api.culturalActivityAPI.method
            }
            if api.authorApi != nil {
                return api.authorApi.method
            }
            if api.integralApi != nil {
                return api.integralApi.method
            }
            if api.searchApi != nil {
                return api.searchApi.method
            }
            if api.videoDetailApi != nil {
                return api.videoDetailApi.method
            }
            if api.ugcApi != nil {
                return api.ugcApi.method
            }
            if api.mapApi != nil {
                return api.mapApi.method
            }
            if api.childrenApi != nil {
                return api.childrenApi.method
            }
            if api.discoveryApi != nil {
                return api.discoveryApi.method
            }
            if api.sweepApi != nil {
                return api.sweepApi.method
            }
            if api.newBookAPI != nil {
                return api.newBookAPI.method
            }
            if api.filterGoodsApi != nil {
                return api.filterGoodsApi.method
            }
            if api.newBookListApi != nil {
                return api.newBookListApi.method
            }
            if api.newReadDynamicApi != nil {
                return api.newReadDynamicApi.method
            }
            if api.abTestApi != nil {
                return api.abTestApi.method
            }
            if api.libraryApi != nil {
                return api.libraryApi.method
            }
            if api.sApi != nil {
                return api.sApi.method
            }
            if api.newMallApi != nil {
                return api.newMallApi.method
            }
            if api.sobotApi != nil {
                return api.sobotApi.method
            }
            return api.userApi.method
        case .uploadImage,
             .ugcUploadImage,
             .ocrUploadImage,
             .ocrScanImage,
             .anonymousUploadImage:
            return .post
        }
    }

    var path: String {
        switch self {
        case let .api(api):
            if api.themeApi != nil {
                return api.themeApi.path
            }
            if api.cardsApi != nil {
                return api.cardsApi.path
            }
            if api.indexApi != nil {
                return api.indexApi.path
            }
            if api.articleAPI != nil {
                return api.articleAPI.path
            }
            if api.orderApi != nil {
                return api.orderApi.path
            }
            if api.bookDetailApi != nil {
                return api.bookDetailApi.path
            }
            if api.choicenessAPI != nil {
                return api.choicenessAPI.path
            }
            if api.focusConfigApi != nil {
                return api.focusConfigApi.path
            }
            if api.mallAPI != nil {
                return api.mallAPI.path
            }
            if api.commentAPI != nil {
                return api.commentAPI.path
            }
            if api.storeAPI != nil {
                return api.storeAPI.path
            }
            if api.messageCenterAPI != nil {
                return api.messageCenterAPI.path
            }
            if api.imAPI != nil {
                return api.imAPI.path
            }
            if api.virtualStoreAPI != nil {
                return api.virtualStoreAPI.path
            }
            if api.culturalActivityAPI != nil {
                return api.culturalActivityAPI.path
            }
            if api.authorApi != nil {
                return api.authorApi.path
            }
            if api.integralApi != nil {
                return api.integralApi.path
            }
            if api.searchApi != nil {
                return api.searchApi.path
            }
            if api.videoDetailApi != nil {
                return api.videoDetailApi.path
            }
            if api.ugcApi != nil {
                return api.ugcApi.path
            }
            if api.mapApi != nil {
                return api.mapApi.path
            }
            if api.childrenApi != nil {
                return api.childrenApi.path
            }
            if api.discoveryApi != nil {
                return api.discoveryApi.path
            }
            if api.sweepApi != nil {
                return api.sweepApi.path
            }
            if api.newBookAPI != nil {
                return api.newBookAPI.path
            }
            if api.filterGoodsApi != nil {
                return api.filterGoodsApi.path
            }
            if api.newBookListApi != nil {
                return api.newBookListApi.path
            }
            if api.newReadDynamicApi != nil {
                return api.newReadDynamicApi.path
            }
            if api.abTestApi != nil {
                return api.abTestApi.path
            }
            if api.libraryApi != nil {
                return api.libraryApi.path
            }
            if api.sApi != nil {
                return api.sApi.path
            }
            if api.newMallApi != nil {
                return api.newMallApi.path
            }
            if api.sobotApi != nil {
                return api.sobotApi.path
            }
            return api.userApi.path
        case .uploadImage:
            return "app-application-common-api-v2/common/file/upload-picture"
        case .ugcUploadImage:
            return "app-application-common-api-v2/common/file/upload-picture-no-sensitive"
        case .anonymousUploadImage:
            return "app-application-common-api-v2/anonymous/common/file/upload-picture"
        case .ocrScanImage:
            return "app-application-content-api-v2/anonymous/experience/recognition/scanCodeExperience"
        case .ocrUploadImage:
            return "app-application-content-api-v2/anonymous/review/tool/getOrcText"
        }
    }

    var task: Task {
        switch self {
        case let .api(api):
            if api.themeApi != nil {
                return api.themeApi.task
            }
            if api.cardsApi != nil {
                return api.cardsApi.task
            }
            if api.indexApi != nil {
                return api.indexApi.task
            }
            if api.articleAPI != nil {
                return api.articleAPI.task
            }
            if api.orderApi != nil {
                return api.orderApi.task
            }
            if api.bookDetailApi != nil {
                return api.bookDetailApi.task
            }
            if api.choicenessAPI != nil {
                return api.choicenessAPI.task
            }
            if api.focusConfigApi != nil {
                return api.focusConfigApi.task
            }
            if api.mallAPI != nil {
                return api.mallAPI.task
            }
            if api.commentAPI != nil {
                return api.commentAPI.task
            }
            if api.storeAPI != nil {
                return api.storeAPI.task
            }
            if api.messageCenterAPI != nil {
                return api.messageCenterAPI.task
            }
            if api.imAPI != nil {
                return api.imAPI.task
            }
            if api.virtualStoreAPI != nil {
                return api.virtualStoreAPI.task
            }
            if api.culturalActivityAPI != nil {
                return api.culturalActivityAPI.task
            }
            if api.authorApi != nil {
                return api.authorApi.task
            }
            if api.integralApi != nil {
                return api.integralApi.task
            }
            if api.searchApi != nil {
                return api.searchApi.task
            }
            if api.videoDetailApi != nil {
                return api.videoDetailApi.task
            }
            if api.ugcApi != nil {
                return api.ugcApi.task
            }
            if api.mapApi != nil {
                return api.mapApi.task
            }
            if api.childrenApi != nil {
                return api.childrenApi.task
            }
            if api.discoveryApi != nil {
                return api.discoveryApi.task
            }
            if api.sweepApi != nil {
                return api.sweepApi.task
            }
            if api.newBookAPI != nil {
                return api.newBookAPI.task
            }
            if api.filterGoodsApi != nil {
                return api.filterGoodsApi.task
            }
            if api.newBookListApi != nil {
                return api.newBookListApi.task
            }
            if api.newReadDynamicApi != nil {
                return api.newReadDynamicApi.task
            }
            if api.abTestApi != nil {
                return api.abTestApi.task
            }
            if api.libraryApi != nil {
                return api.libraryApi.task
            }
            if api.sApi != nil {
                return api.sApi.task
            }
            if api.newMallApi != nil {
                return api.newMallApi.task
            }
            if api.sobotApi != nil {
                return api.sobotApi.task
            }
            return api.userApi.task
        case let .uploadImage(datas),
             let .ugcUploadImage(datas),
             let .ocrUploadImage(datas),
             let .ocrScanImage(datas),
             let .anonymousUploadImage(datas):
            return .uploadMultipart(datas)
        }
    }

    var showLoading: Bool {
        switch self {
        case let .api(api):
            if api.themeApi != nil {
                return api.themeApi.showLoading
            }
            if api.cardsApi != nil {
                return api.cardsApi.showLoading
            }
            if api.indexApi != nil {
                return api.indexApi.showLoading
            }
            if api.articleAPI != nil {
                return api.articleAPI.showLoading
            }
            if api.orderApi != nil {
                return api.orderApi.showLoading
            }
            if api.bookDetailApi != nil {
                return api.bookDetailApi.showLoading
            }
            if api.choicenessAPI != nil {
                return api.choicenessAPI.showLoading
            }
            if api.focusConfigApi != nil {
                return api.focusConfigApi.showLoading
            }
            if api.mallAPI != nil {
                return api.mallAPI.showLoading
            }
            if api.commentAPI != nil {
                return api.commentAPI.showLoading
            }
            if api.storeAPI != nil {
                return api.storeAPI.showLoading
            }
            if api.messageCenterAPI != nil {
                return api.messageCenterAPI.showLoading
            }
            if api.imAPI != nil {
                return api.imAPI.showLoading
            }
            if api.virtualStoreAPI != nil {
                return api.virtualStoreAPI.showLoading
            }
            if api.culturalActivityAPI != nil {
                return api.culturalActivityAPI.showLoading
            }
            if api.authorApi != nil {
                return api.authorApi.showLoading
            }
            if api.integralApi != nil {
                return api.integralApi.showLoading
            }
            if api.searchApi != nil {
                return api.searchApi.showLoading
            }
            if api.videoDetailApi != nil {
                return api.videoDetailApi.showLoading
            }
            if api.ugcApi != nil {
                return api.ugcApi.showLoading
            }
            if api.mapApi != nil {
                return api.mapApi.showLoading
            }
            if api.childrenApi != nil {
                return api.childrenApi.showLoading
            }
            if api.discoveryApi != nil {
                return api.discoveryApi.showLoading
            }
            if api.sweepApi != nil {
                return api.sweepApi.showLoading
            }
            if api.newBookAPI != nil {
                return api.newBookAPI.showLoading
            }
            if api.filterGoodsApi != nil {
                return api.filterGoodsApi.showLoading
            }
            if api.newBookListApi != nil {
                return api.newBookListApi.showLoading
            }
            if api.newReadDynamicApi != nil {
                return api.newReadDynamicApi.showLoading
            }
            if api.abTestApi != nil {
                return api.abTestApi.showLoading
            }
            if api.libraryApi != nil {
                return api.libraryApi.showLoading
            }
            if api.sApi != nil {
                return api.sApi.showLoading
            }
            if api.newMallApi != nil {
                return api.newMallApi.showLoading
            }
            if api.sobotApi != nil {
                return api.sobotApi.showLoading
            }
            return api.userApi.showLoading
        case .anonymousUploadImage, .ocrUploadImage, .ocrScanImage:
            return false
        default:
            return true
        }
    }

    /// 获取用于签名的字符串
    func signString() -> String {
        switch task {
        case let .requestData(data):
            return String(data: data, encoding: .utf8) ?? ""
        case let .requestParameters(parameters, _):
            if method == .post {
                /// 单独处理post标单请求方式
                switch self {
                case let .api(api):
                    if api.culturalActivityAPI != nil {
                        switch api.culturalActivityAPI {
                        case .addCollection(params: _),
                             .cancelCollection(params: _),
                             .deleteApplier(params: _),
                             .refreshQrCode(params: _),
                             .cancelApplied(params: _):
                            return URLEncoding(
                                destination: .queryString, arrayEncoding: .brackets, boolEncoding: .numeric
                            ).getEncodeString(parameters: parameters)
                        default:
                            break
                        }
                    }
                    if api.integralApi != nil {
                        switch api.integralApi {
                        case .integralActivityAbandonLuckDrawAgain(parameters: _):
                            return URLEncoding(
                                destination: .queryString, arrayEncoding: .brackets, boolEncoding: .numeric
                            ).getEncodeString(parameters: parameters)
                        default:
                            break
                        }
                    }
                    if api.mapApi != nil {
                        switch api.mapApi {
                        case .saveLastBrowseRecord(params: _):
                            return URLEncoding(
                                destination: .queryString, arrayEncoding: .brackets, boolEncoding: .numeric
                            ).getEncodeString(parameters: parameters)
                        default:
                            break
                        }
                    }
                default:
                    break
                }
                return JSONEncoding.default.getEncodeString(parameters: parameters)
            } else {
                return URLEncoding(
                    destination: .queryString, arrayEncoding: .brackets, boolEncoding: .numeric
                ).getEncodeString(parameters: parameters)
            }
        default:
            return ""
        }
    }

    // 请求header添加参数
    var headers: [String: String]? {
        let tempAppVersion = QInfo.version
        var headers = [String: String]()
        switch method {
        case .post:
            headers = ["Content-Type": "application/json"]
        default:
            break
        }

        switch self {
        case let .api(api):
            if api.bookDetailApi != nil {
                switch api.bookDetailApi {
                case .newLifeSpumaininfo:
                    // tempAppVersion = "1.8.1"
                    break
                default:
                    break
                }
            }
            /// 防止请求没有严格的按照get和post的请求方式，需要单独设置
            if api.culturalActivityAPI != nil {
                switch api.culturalActivityAPI {
                case .addCollection(params: _),
                     .cancelCollection(params: _),
                     .deleteApplier(params: _),
                     .refreshQrCode(params: _),
                     .cancelApplied(params: _):
                    headers = ["Content-Type": "application/x-www-form-urlencoded"]
                default:
                    break
                }
            }
            if api.indexApi != nil {
                switch api.indexApi {
                case .multiSearch(params: _):
                    headers = ["Content-Type": "application/x-www-form-urlencoded"]
                default:
                    break
                }
            }
            if api.integralApi != nil {
                switch api.integralApi {
                case .integralActivityAbandonLuckDrawAgain(parameters: _):
                    headers = ["Content-Type": "application/x-www-form-urlencoded"]
                default:
                    break
                }
            }
            if api.mapApi != nil {
                switch api.mapApi {
                case .saveLastBrowseRecord(params: _):
                    headers = ["Content-Type": "application/x-www-form-urlencoded"]
                default:
                    break
                }
            }
        default:
            break
        }

        let access = "\(Int(Date().unixTimestamp))"
        if SiSYPHEAuth.isSignIn {
            headers["Authorization"] = SiSYPHEAuth.token
        }
        headers["xxf_traffic_appversion"] = "ios_\(tempAppVersion!)"
        headers["appVersion"] = tempAppVersion
        headers["deviceUuid"] = QInfo.identifierNumber
        headers["deviceName"] = QInfo.model
        headers["deviceOs"] = QInfo.systemName + QInfo.systemVersion
        headers["devicePlatform"] = "iOS"

        #if product
            headers["xxf_traffic_id"] = QTools.shared.productTrafficId
        #elseif test || preProd
            headers["xxf_traffic_id"] = QTools.shared.preProdTrafficId // A/B测试用
        #endif

        headers["X-BASE-VERSION"] = "1"
        headers["X-API-VERSION"] = tempAppVersion
        headers["X-App-Version"] = tempAppVersion
        headers["X-API-PLATFORM"] = "iOS"
        headers["x-xxf-access-origin"] = "APP"

        #if !product || DEBUG
            if QTools.shared.localAdress?.isEmpty == false {
                headers["x-xxf-instance-prefer"] = QTools.shared.localAdress
            }
        #endif

        let cliendId = QData.cache.string(forKey: QKeys.clientid.rawValue)
        if !cliendId.isEmpty {
            headers["clientId"] = cliendId
        }
        headers["accessDate"] = access
        let sign =
            "\(method.rawValue)/\(path)669ltz5fMww5Q5jZ\(access)\(tempAppVersion!)\(SiSYPHEAuth.token)"
        headers["apiSign"] = sign.si.md5()
        /// 加密相关
        let signString = signString()
        headers["sign"] = QSign.shared.signWithParmar(paramsString: signString)
        headers["appId"] = QSign.shared.getAppId()
        headers["nonce"] = QSign.shared.nonce
        headers["timestamp"] = QSign.shared.timestamp

        return headers
    }

    var sampleData: Data {
        return "".data(using: String.Encoding.utf8)!
    }

    var verificationRule: VerificationRule<Bool, Bool, String, Bool> {
        switch self {
        case let .api(api):
            if api.orderApi != nil {
                if !api.orderApi.verificationRule.verificationCustom.isEmpty {
                    return VerificationRule(custom: "\(self.path)\(api.orderApi.verificationRule.verificationCustom)")
                }
                return api.orderApi.verificationRule
            }
            if api.indexApi != nil {
                if !api.indexApi.verificationRule.verificationCustom.isEmpty {
                    return VerificationRule(custom: "\(self.path)\(api.indexApi.verificationRule.verificationCustom)")
                }
                return api.indexApi.verificationRule
            }
            if api.commentAPI != nil {
                return api.commentAPI.verificationRule
            }
            if api.newMallApi != nil {
                return api.newMallApi.verificationRule
            }
            return VerificationRule(path: false, parameters: false)
        case .uploadImage:
            return VerificationRule(path: false, parameters: false)
        case .anonymousUploadImage:
            return VerificationRule(path: false, parameters: false)
        case .ugcUploadImage:
            return VerificationRule(path: false, parameters: false)
        case .ocrUploadImage:
            return VerificationRule(path: false, parameters: false)
        case .ocrScanImage:
            return VerificationRule(path: false, parameters: false)
        }
    }
}

extension ObservableType where Element == Response {
    public func mapModel<T: HandyJSON>(_ type: T.Type) -> Observable<T> {
        return flatMap { response -> Observable<T> in
            Observable.just(try response.mapModel(T.self))
        }
    }
}

extension Response { // 基础QData数据组装
    func mapModel<T: HandyJSON>(_ type: T.Type) throws -> T {
        if statusCode == 204 {
            let model = QModel()
            model.code = .success
            if let result = model as? T {
                return result
            }
            return T()
        }

        guard let object = JSONDeserializer<T>.deserializeFrom(json: try mapString()) else {
            throw MoyaError.jsonMapping(self)
        }

        if let model = object as? QModel {
            if let data = model.data as? [String: Any] {
                if let pageNum = data["current"] as? Int {
                    model.pageNum = pageNum
                }
                if let pageSize = data["size"] as? Int {
                    model.pageSize = pageSize
                }
                if let total = data["total"] as? Int {
                    model.total = total
                }
                if let total = data["total"] as? String {
                    model.total = Int(total) ?? 0
                }
                if let pages = data["pages"] as? Int {
                    model.pages = pages
                }
            }

            model.statusCode = statusCode
            if let result = model as? T {
                return result
            }
        }

        let model = QModel()
        model.statusCode = statusCode
        if let result = model as? T {
            return result
        }

        return T()
    }
}

/// 扩展URL编码
extension URLEncoding {
    func getEncodeString(parameters: [String: Any]?) -> String {
        guard let parameters = parameters else { return "" }
        var components: [(String, String)] = []

        for key in parameters.keys.sorted(by: <) {
            let value = parameters[key]!
            components += queryComponents(fromKey: key, value: value)
        }
        let string = components.map { "\($0)=\($1)" }.joined(separator: "&")
        return string.removingPercentEncoding ?? ""
    }
}

/// 扩展JSON编码
extension JSONEncoding {
    func getEncodeString(parameters: [String: Any]?) -> String {
        guard let parameters = parameters else { return "" }
        do {
            let data = try JSONSerialization.data(withJSONObject: parameters, options: options)
            return String(data: data, encoding: .utf8) ?? ""
        } catch {
        }
        return ""
    }
}

public struct VerificationRule<path, parameters, custom, cancle> {
    
    /// 是否校验地址
    public var verificationPath: Bool = false
    
    /// 是否校验参数
    public var verificationParameters: Bool = false
    
    /// 自定义校验
    public var verificationCustom: String = ""
    
    /// 是否校验完成之后取消
    public var verificatioCancle: Bool = true

    public init(path: Bool, parameters: Bool) {
        verificationPath = path
        verificationParameters = parameters
    }
    
    public init(path: Bool, parameters: Bool, cancle: Bool) {
        verificationPath = path
        verificationParameters = parameters
        verificatioCancle = cancle
    }
    
    public init(custom: String) {
        verificationCustom = custom
    }
}

//
//  NewReadDynamicViewModel.swift
//  SISYPHE
//
//  Created by sy.best on 2023/3/27.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//


import UIKit
import class RxSwift.PublishSubject
import Foundation

/// 阅读动态VM
class NewReadDynamicViewModel: NSObject {
    var contentStirng = ""
    var posterImage:UIImage?
    var locationString = ""
    var bookModel: GoodsResultModel?
    
    private var posterImageString = ""

    let saveSuccObject = PublishSubject<String>()

    let saveErrorObject = PublishSubject<Any?>()
    
    func save() {
        if contentStirng.isEmpty {
            QToast(message: "请输入阅读状态")
            return
        }
        
        if posterImage == nil {
            QToast(message: "请选择照片")
            return
        }
        if locationString.isEmpty {
            QToast(message: "请输入阅读位置")
            return
        }
        self.postPosterImage()
    }
    
    private func postPosterImage() {
        guard let posterImage = posterImage else {
            return
        }
        QObsObject.uploadImage(images: [posterImage]) { [weak self] imageArray in
            if imageArray.count > 0 {
                self?.posterImageString = imageArray[0]
                self?.postAll()
            } else {
                self?.saveErrorObject.onNext(nil)
            }
        }
    }
    
    private func postAll() {
        var parameters = [String: Any]()
        parameters["remarks"] = contentStirng
        parameters["trendsImage"] = self.posterImageString
        parameters["seat"] = locationString
        if let bookModel = bookModel {
            parameters["spuCode"] = bookModel.spuCode
        }
        QNetworking.request(NewReadDynamicApi.save(parameters: parameters).mapi) {[weak self] response in
            if response.code == .success {
                self?.saveSuccObject.onNext(response.data as? String ?? "")
                QToast(message: response.message ?? "发布阅读动态成功")
            } else {
                self?.saveErrorObject.onNext(nil)
                QToast(message: response.message ?? "发布阅读瞬间失败")
            }
        }
    }
}

//
//  NewBookListViewModel.swift
//  SISYPHE
//
//  Created by blank on 2023/3/23.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import class RxSwift.PublishSubject
import UIKit


class NewBookListViewModel: NSObject {
    var contentStirng = ""
    var bookArray = [AnyObject]()
    var posterImage:UIImage?
    
    private var posterImageString = ""

    let saveSuccObject = PublishSubject<Any?>()

    let saveErrorObject = PublishSubject<Any?>()
    
    func save() {
        if self.bookArray.count == 0 {
            QToast(message: "请选择图书")
        } else {
            self.postPosterImage()
        }
    }
    
    private func postPosterImage() {
        guard let posterImage = posterImage else {
            QToast(message:  "未成功获取到海报封面")
            return
        }
        QObsObject.uploadImage(images: [posterImage]) { [weak self] imageArray in
            if imageArray.count > 0 {
                self?.posterImageString = imageArray[0]
                self?.postBookImage()
            } else {
                self?.saveErrorObject.onNext(nil)
            }
        }
    }
    
    private func postBookImage() {
        let uploadGroup = DispatchGroup()
        var isSuccess = true
        self.bookArray.forEach {[weak self] itme in
            if let itme = itme as? NewBookListModel {
                guard let image = itme.image else { return }
                if itme.imageUrl.isEmpty {
                    uploadGroup.enter()
                    QObsObject.uploadImage(images: [image]) { imageArray in
                        if imageArray.count > 0 {
                            itme.imageUrl = imageArray[0]
                            uploadGroup.leave()
                        } else {
                            isSuccess = false
                            self?.saveErrorObject.onNext(nil)
                            uploadGroup.leave()
                            return
                        }
                    }
                }
            }
        }
        uploadGroup.notify(queue: .main) {
            if isSuccess {
                self.postAll()
            }
        }
    }
    
    private func postAll() {
        var parameters = [String: Any]()
        var array:[Any] = [Any]()
        self.bookArray.forEach { itme in
            if let itme = itme as? GoodsResultModel {
                var dic = [String: Any]()
                //仅书籍为存在数据时
                dic["spuCode"] = itme.spuCode
                array.append(dic)
            } else if let itme = itme as? NewBookListModel {
                var dic = [String: Any]()
                //书名 仅为用户录入书籍
                dic["bookName"] = itme.title
                //图书封面 仅为用户录入书籍
                dic["bookImages"] = itme.imageUrl
                array.append(dic)
            }
        }

        //书单合成图片
        parameters["bookListImage"] = self.posterImageString
        parameters["bookList"] = array
        parameters["remarks"] = self.contentStirng
        
        QNetworking.request(NewBookListApi.save(parameters: parameters).mapi) {[weak self] response in
            if response.code == .success {
                self?.saveSuccObject.onNext(response.data as? String ?? "")
                QToast(message: response.message ?? "发布书单成功")
            } else {
                self?.saveErrorObject.onNext(nil)
                QToast(message: response.message ?? "发布书单失败")
            }
        }
    }
}

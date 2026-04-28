//
//  SSTakeSweepViewModel.swift
//  SISYPHE
//
//  Created by 张传海 on 2022/12/21.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//


import class RxRelay.BehaviorRelay

import UIKit

///ISBN来源：1-相机 2-手动录入
enum ScanType {
    case camera,input
}

class SSTakeSweepViewModel: QViewModel {
    
    /// 上传的图片
    lazy var avatarURLString = BehaviorRelay<String>(value: "")
    
    /// 查询isbn
    /// - Parameters:
    ///   - code:     isbn
    ///   - scanType: 1-相机 2-手动录入
    func QueryFindByIsbn(code:String, scanType:ScanType, stationCode: String? = nil) {
        var parameters: [String: Any] = ["isbn": code,"scanType": scanType == .camera ? 1 : 2]
        if let stationCode = stationCode {
            parameters["stationCode"] = stationCode
        }
        let taget: QApiTarget =  SweepApi.findByIsbn(parameters: parameters).mapi
        QNetworking.request(taget) { (model) in
            QLoadActivity.share.dismiss()
            if model.code == .success {
                if let responseList = model.transform(type: GoodsResultModel.self, data: model.data as? [Any]) {
                    ///判断数量跳转商品详情，或者列表
                    if responseList.count == 1 {
                        //跳转商品详情
                        if let stationCode = stationCode {
                            let goodsModel = responseList.first! as GoodsResultModel
                            let vc = SIWSStronglyGoodsInfoVC()
                            vc.stationCode = stationCode
                            vc.spuCode = goodsModel.spuCode
                            vc.sourcePage = "扫码解书"
                            QLink.link(vc)
                        } else {
                            let goodsModel = responseList.first! as GoodsResultModel
                            let model = GoodsLinkModel(spuType: goodsModel.spuType, spuCode: goodsModel.spuCode, sourcePage: "ISBN条码查书")
                            QLink.linkGoodsVC(from: model, true)
                        }
                        self.resultObject.onNext(.back)
                    } else if (responseList.count > 1){
                        //跳转书本列表
                        self.resultObject.onNext(.refresh(responseList))
                    }else {
                        //提示-收录图书
                        self.resultObject.onNext(.toast(""))
                    }
                }else{
                    //无法识别
                    self.resultObject.onNext(.failed)
                }
            } else {
                //无法识别
                self.resultObject.onNext(.failed)
            }
        }
    }
    
    /// 上传图片
    /// - Parameter avatar: 图片
    func upload(avatar: UIImage) {
//        QLoadActivity.share.loading()
        QObsObject.uploadImage(images: [avatar],channel: .normalAnonymous) { urlStrings in
            if let urlString = urlStrings.first, !urlString.isEmpty {
                self.avatarURLString.accept(urlString)
            } else {
                self.avatarURLString.accept("")
            }
//            QLoadActivity.share.dismiss()
        }
    }
    
    /// 添加未收录isbn
    /// - Parameters:
    ///   - author: 作者
    ///   - goodsName: 图书名称
    ///   - isbn: isbn
    ///   - pic: 封面
    func UpdateAddIsbn(author:String, goodsName:String, isbn:String) {
        let parameters: [String: Any] = ["author": author,"goodsName": goodsName,"isbn":isbn,"pic":self.avatarURLString.value]
        let taget: QApiTarget =  SweepApi.addIsbn(parameters: parameters).mapi
        QNetworking.request(taget) { (model) in
            if model.code == .success {
                //提交成功
                self.resultObject.onNext(.next(nil))
            }else{
                QToast(message: model.message ?? "提交失败！")
            }
        }
    }
    
}

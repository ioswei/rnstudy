//
//  NewThemeViewModel.swift
//  SISYPHE
//
//  Created by 张传海 on 2023/5/5.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//


import class RxRelay.BehaviorRelay
import UIKit


class NewThemeViewModel: QViewModel {
    
    var index: Int = 1
    var pageSize = 20
    
    /// 随便看看 正在展开
    lazy var isNowRandScan = BehaviorRelay<Bool>(value: false)
    
    //MARK: - 绘制线
    func drawLine(layer: CALayer, start: CGPoint, end: CGPoint, animation: Bool = false, dash: Bool = false, befor: Double = 50.0, width: Double = 64.0) -> CAShapeLayer {
        let linePath = UIBezierPath()
        linePath.move(to: start)
        linePath.addLine(to: end)
        
        let lineLayer = CAShapeLayer()
        lineLayer.lineWidth = 1
        if dash {
            let start = NSNumber(floatLiteral: befor)
            let end = NSNumber(floatLiteral: width)
            lineLayer.lineDashPattern = [start,end]
        }
        lineLayer.strokeColor = UIColor(0xC8C8C8).cgColor
        lineLayer.path = linePath.cgPath
        lineLayer.fillColor = nil
        lineLayer.zPosition = -1
        layer.addSublayer(lineLayer)
        
        if animation {
            self.drawLineAnimation(layer: lineLayer)
        }
        return lineLayer
    }
    
    //绘制动画
    func drawLineAnimation(layer: CALayer) {
        let bas = CABasicAnimation(keyPath: "strokeEnd")
        bas.duration = 0.5
        bas.fromValue = 0
        bas.toValue = 1
        layer.add(bas, forKey: "key")
    }
    
    //获取 类型🌲
    lazy var treeModels = BehaviorRelay<[NewThemeModel]>(value: [NewThemeModel]())
    func getQueryTopicThree() {
        QNetworking.request(IndexApi.querytopicTree.mapi) { (model) in
            if model.code == .success {
                if let items = model.transform(type: NewThemeModel.self, data: model.data as? [Any]) {
                    self.treeModels.accept(items)
                }
            } else {
                QToast(message: model.message ?? "请求失败！")
            }
        }
    }
    
    
    /// 我的订阅主题
    let mySubscribeSubject = BehaviorRelay<[NewThemeSubscribeModel]>(value: [NewThemeSubscribeModel]())
    
    /// 浏览历史
    let historysSubject = BehaviorRelay<[NewThemeSubscribeModel]>(value: [NewThemeSubscribeModel]())
    
    /// 我的订阅主题总数
    let mySubCount = BehaviorRelay<Int>(value: 0)
    
    /// 获取我订阅的主题&我的浏览历史
    func getMyTopicThemeSubscribe() {
        QLoadActivity.share.loading()
        // 1-我的订阅+浏览历史,2-仅我的订阅,3-仅浏览历史,可用值:1,2,3
        let parameters = ["topicSubRequest": 1, "pageNum":1 ,"pageSize":20]
        QNetworking.request(IndexApi.myTopicSubscribe(params: parameters).mapi) { (model) in
            if model.code == .success {
                if let list = model.transform(type: NewThemeSubscribeList.self) {
                    self.historysSubject.accept(list.myHistory)
                    self.mySubscribeSubject.accept(list.mySub)
                    self.mySubCount.accept(list.subCount)
                }
            } else {
                QToast(message: model.message ?? "请求失败！")
            }
            QLoadActivity.share.dismiss()
        }
    }
    
    ///我的主题分页
    func getMyThemeSubscribeList(isMore: Bool = false) {
        if !isMore {
            self.index = 1
        }
        let parameters = ["topicSubRequest": 2, "pageNum":index ,"pageSize":pageSize]
        QNetworking.request(IndexApi.myTopicSubscribe(params: parameters).mapi) { (model) in
            if model.code == .success {
                if let list = model.transform(type: NewThemeSubscribeList.self) {
                    
                    if self.index == 1 {
                        self.refreshStatus.accept(.endHeaderRefresh)
                        self.mySubscribeSubject.accept(list.mySub)
                    } else {
                        self.refreshStatus.accept(.endFooterRefresh)
                        var items = self.mySubscribeSubject.value
                        items.append(contentsOf: list.mySub)
                        self.mySubscribeSubject.accept(items)
                    }
                    
                    if list.mySub.isEmpty || list.subCount == self.mySubscribeSubject.value.count {
                        self.refreshStatus.accept(.noMoreData)
                    }
                }
                self.index += 1
            } else {
                if self.index == 1 {
                    self.refreshStatus.accept(.endHeaderRefresh)
                } else {
                    self.refreshStatus.accept(.endFooterRefresh)
                }
                self.refreshStatus.accept(.noMoreData)
            }
        }
    }
    
    
}

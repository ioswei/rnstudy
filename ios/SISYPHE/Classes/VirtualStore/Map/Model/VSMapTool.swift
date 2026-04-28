//
//  VSMapTool.swift
//  SISYPHE
//
//  Created by AWL on 2021/9/29.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//


import protocol HandyJSON.HandyJSON
import class HandyJSON.JSONDeserializer
import let SiSYPHEBase.QWidthScreen
import UIKit

class VSMapTool {
    // 共2种状态,一种初始,一种放大状态(1.2)
    static var canvasWidth: Double = QWidthScreen.double - 16 * 2 //初始大小
    
    static func transform(coordinatesX: Double, coordinatesY: Double, canvasProportion: Int, canvasWidth: Double) -> (Double, Double) {
        VSMapTool.canvasWidth = canvasWidth
        let transFormX = (coordinatesX) * canvasWidth / 860 / canvasProportion.double
        let transFormY = transFormX * coordinatesY / (coordinatesX)
        return (transFormX, transFormY)
    }
    
    static func handyMapModelJson() -> VSMapModel {
        
        let model = JSONDeserializer<VSMapModel>.deserializeFrom(json: self.getStr())
        
        return model ?? VSMapModel()
        
    }
    
    static func getStr() -> String {
        //测试数据
        return ""
        
    }
}

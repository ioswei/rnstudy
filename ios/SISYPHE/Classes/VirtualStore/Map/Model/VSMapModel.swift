//
//  VSMapModel.swift
//  SISYPHE
//
//  Created by AWL on 2021/9/29.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//  镜像店地图模型

import protocol HandyJSON.HandyJSON
import UIKit

class VSMapModel: HandyJSON {
    ///ID
    var id: String = ""
    ///楼层
    var floor = 0
    ///站点图片
    var imgUrl: String = ""
    ///真实坐标和图片坐标比例
    var proportion = 0
    ///画布缩放比例
    var canvasProportion = 1
    ///站点编码
    var stationCode = ""
    ///道具信息
    var props = [MapPropsDTO]()
    ///区位信息
    var zones = [MapZoneDTO]()
    
    required init() {}
}

class MapPropsDTO: HandyJSON {
    ///道具坐标点
    var geo: MapGeoDTO?
    ///道具标号
    var propCode = ""
    
    required init() {}
}

class MapZoneDTO: HandyJSON {
    ///道具坐标点
    var geo: MapGeoDTO?
    ///前台类目编码
    var frontCategoryCode = ""
    ///区位名称
    var zoneName = ""
    
    required init() {}
}

class MapGeoDTO: HandyJSON {
    ///坐标系
    var coordinates: [Double] = []
    ///
    var type = ""
    
    required init() {}
}

class MapPositionDTO: HandyJSON {
    ///画布缩放比例
    var canvasProportion = 1
    ///楼层
    var floor = -1
    ///前台类目编码
    var frontCategoryCode = ""
    ///道具标号
    var propCode = ""
    ///区位名称
    var zonesName = ""
    var pointF = MapPointDTO()
    
    
    //================本地数据
    var spuCode = ""
    var stationCode = ""
    
    
    required init() {}
}

class MapPointDTO: HandyJSON {
    ///x坐标
    var x:Double = 0.0
    ///y坐标
    var y:Double = 0.0
    required init() {}
}

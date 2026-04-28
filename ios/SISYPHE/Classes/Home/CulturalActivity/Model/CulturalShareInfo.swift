//
//  CulturalShareInfo.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/9/14.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSON
import Foundation


class CulturalShareInfo: HandyJSON {
    
    var activityDescription = ""
    var activityEndTime = ""
    var activityId = ""
    var activityName = ""
    var activityStartTime = ""
    var addressDetail = ""
    var areaCity = ""
    var areaProvince = ""
    var h5Url = ""
    var latitude: Double = 0
    var longitude: Double = 0
    var placardImg = ""
    
    required init() {}
    
    func shareModel() -> ShareModel {
        let shareModel = ShareModel()
        shareModel.activityId = activityId
        let format = "yyyy-MM-dd HH:mm:ss"
        let startDate = activityStartTime.date(withFormat: format) ?? Date()
        let endDate = activityEndTime.date(withFormat: format) ?? Date()
        let components: Set<Calendar.Component> = [.year, .month, .day, .hour, .minute]
        let startComponents = Calendar.current.dateComponents(components, from: startDate)
        let endComponents = Calendar.current.dateComponents(components, from: endDate)
        let startDateString = startDate.si.stringIOS15_4(withFormat: "yyyy.MM.dd HH:mm")
        let titleDateString = startDate.si.stringIOS15_4(withFormat: "MM/dd")
        if startComponents.year != endComponents.year {
            shareModel.activityEndTime = endDate.si.stringIOS15_4(withFormat: "yyyy.MM.dd HH:mm")
        } else {
            if startComponents.month != endComponents.month ||
                startComponents.day != endComponents.day {
                shareModel.activityEndTime = endDate.si.stringIOS15_4(withFormat: "MM.dd HH:mm")
            } else {
                shareModel.activityEndTime = endDate.si.stringIOS15_4(withFormat: "HH:mm")
            }
        }
        let title = "\(titleDateString) \(areaCity)丨\(activityName)"
        shareModel.title = title
        shareModel.urlTitle = title
        shareModel.desc = activityDescription
        shareModel.shareUrl = h5Url
        shareModel.avatarUrl = placardImg
        shareModel.activityName = activityName
        shareModel.activityAddress = addressDetail
        shareModel.activityContent = activityDescription
        shareModel.activityContentUrl = h5Url
        shareModel.activityStartTime = startDateString
        return shareModel
    }
}

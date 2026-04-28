//
//  QCommtentMoreModel.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2020/9/17.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSON
import UIKit

class QCommtentMoreModel: HandyJSON {
    var title: String = ""
    var type: CommentsMoreType = .commentsMoreShare
    var iconImage: UIImage? {
        get {
            if type == .commentsMoreNotShare {
                return EFIconFontSisypheTool.imageShareBlackIcon()
            } else if type == .commentsMoreShare {
                return EFIconFontSisypheTool.imageShareBlackIcon()
            } else  if type == .commentsMoreCopy {
                return R.image.iconcopy()
            } else  if type == .commentsMoreReport {
                return R.image.iconreport()
            } else  if type == .commentsMoreDelete {
                return R.image.icondelete()
            }
            return UIImage()
        }
    }
    required init() {

    }
}

extension QCommtentMoreModel {
    static func getMoreModels(popupType: CommentsMorePopupType) -> Array<QCommtentMoreModel> {
        let commtentShareModel =  QCommtentMoreModel()
        commtentShareModel.type = .commentsMoreShare
        commtentShareModel.title = "分享"
        
        let commtentCopyModel =  QCommtentMoreModel()
        commtentCopyModel.type = .commentsMoreCopy
        commtentCopyModel.title = "复制"
        
        let commtentReportModel =  QCommtentMoreModel()
        commtentReportModel.type = .commentsMoreReport
        commtentReportModel.title = "举报"
        
        let commtentDeleteModel =  QCommtentMoreModel()
        commtentDeleteModel.type = .commentsMoreDelete
        commtentDeleteModel.title = "删除"

        if !SiSYPHEAuth.isSignIn {
            return [commtentShareModel, commtentCopyModel]
        }

        if popupType == .commentsMoreGuest {
            return [commtentShareModel, commtentCopyModel, commtentReportModel]
        }
        
        return [commtentShareModel, commtentCopyModel, commtentDeleteModel]
    }
}

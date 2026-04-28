//
//  QAppReview.swift
//  SISYPHE
//
//  Created by 西西弗文化传播有限公司 on 2019/11/6.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import StoreKit

class QAppReview {

    class func request()  {
        UIApplication.shared.open(URL(string: "itms-apps://itunes.apple.com/app/id/\(QUnion.appId.appstore)?mt=8")!)
    }
}

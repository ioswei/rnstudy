//
//  QAnalyticsUpdateEventName.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/4/2.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import Foundation
///1.3.1版本更新的埋点
enum SysAnalyticsUpdateEventName: String, SysAnalytics {
    case xxfhome_message    //,首页的消息入口,1
    case xxfhome_bottom_2   //,首页_逛店,1
    case xxfhome_bottom_3   //,首页_商城,1
    case xxfhome_bottom_4   //,首页_我的,1
    case xxfme_integral     //,我的页面_积分按钮,1
    case xxfme_bottom_1     //,我的页面_聚焦,1
    case xxfme_bottom_2     //,我的页面_逛店,1
    case xxfme_bottom_3     //,我的页面_商城,1
    case xxfstore_cart      //,商城页顶部购物车按钮,1
    case xxfstore_bottom_1  //,商城页_聚焦,1
    case xxfstore_bottom_2  //,商城页_逛店,1
    case xxfstore_bottom_4  //,商城页_我的,1
}

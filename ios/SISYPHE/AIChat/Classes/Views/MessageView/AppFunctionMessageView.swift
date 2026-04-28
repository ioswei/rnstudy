//
//  AppFunctionMessageView.swift
//  SISYPHE
//
//  Created by LuoHuanyu on 2024/11/22.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import SwiftUI

struct AppFunctionMessageView: View {
    
    var message: Message
    
    var function: UserIntent.AppFunction
    
    var body: some View {
        switch function {
        case .memberCode:
            AsyncMemberCodeView(message: message)
        case .order,
                .logistics:
            OrderMessageView(message: message)
        case .rewardPoints:
            AsyncIntegrateView(message: message)
        case .cards:
            AsyncCardsView(message: message)
        case .coupon:
            AsyncCouponView(message: message)
        case .logOn:
            LogOnView()
            
        }
    }
}

//
//  UGCUserViewModel.swift
//  SISYPHE
//
//  Created by Link on 2022/12/8.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//


import class RxRelay.BehaviorRelay
import let SiSYPHEBase.QNotification


import UIKit

class UGCUserViewModel: QViewModel {
    var userCode = ""

    var basicInfoVariable = BehaviorRelay<FollowUserModel>(value: FollowUserModel())
    
}

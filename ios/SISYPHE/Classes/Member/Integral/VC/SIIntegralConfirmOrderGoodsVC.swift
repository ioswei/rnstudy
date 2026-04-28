//
//  SIIntegralConfirmOrderGoodsVC.swift
//  SISYPHE
//
//  Created by blank on 2024/7/26.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class SIIntegralConfirmOrderGoodsVC: UIViewController {
    var properties: [[String: Any]] = []
    
    override func viewDidLoad() {
        super.viewDidLoad()

        // Do any additional setup after loading the view.
        view.addSubview(rctView)
        rctView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets.zero)
        }
    }
    
    lazy var rctView = RNBaseView(module: "RewardPointsProductListView", initialProperties: ["list": properties])

}

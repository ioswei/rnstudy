//
//  ElectronicTicketViewModel.swift
//  SISYPHE
//
//  Created by blank on 2023/2/24.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//
//"卡号：", "卡类型：", "订单金额：", "优惠金额：", "应付金额：",
//import UIKit
//
//class ElectronicTicketViewModel: NSObject {
//    var dataList = BehaviorRelay(value: [SectionModel<String, ElectronicTicketModel>]())
//    func loadData() {
//        let items = [SectionModel(model: "下单时间：", items: [
//            ElectronicTicketModel()
//                        ]),
//                    SectionModel(model: "属性", items: [
//                        ElectronicTicketModel()
//                    ]),
//                     SectionModel(model: "商品", items: [
//                        ElectronicTicketModel(),
//                        ElectronicTicketModel()
//                     ]),
//                     SectionModel(model: "合计：", items: [
//                        ElectronicTicketModel()
//                     ]),
//                     SectionModel(model: "应付金额：", items: [
//                        ElectronicTicketModel(),
//                     ]),
//                     SectionModel(model: "实付金额：", items: [
//                        ElectronicTicketModel()
//                     ]),
//                    SectionModel(model: "抹零：", items: [
//                        ElectronicTicketModel()
//                    ]),
//                     SectionModel(model: "优惠活动：", items: [
//                         ElectronicTicketModel(),
//                         ElectronicTicketModel()
//                     ]),
//                     SectionModel(model: "支付方式：", items: [
//                         ElectronicTicketModel(),
//                         ElectronicTicketModel(),
//                         ElectronicTicketModel()
//                     ]),
//                     SectionModel(model: "本次积分：", items: [
//                         ElectronicTicketModel(),
//                         ElectronicTicketModel()
//                     ])
//        ]
//        self.dataList.accept(items)
//    }
//    
//}

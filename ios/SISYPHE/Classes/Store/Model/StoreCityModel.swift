//
//  StoreCityModel.swift
//  SISYPHE
//
//  Created by trimaximus on 2020/11/23.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//


import protocol HandyJSON.HandyJSON

class StoreCityModel: HandyJSON {

    /// 城市编码
    var cityAddress = ""
    /// 城市名称
    var cityAddressName = ""
    /// 所在省编码
    var provinceAddress = ""
    /// 所在省名称
    var provinceAddressName = ""
    /// 拼音字符
    var latin = ""

    required init() {}

    func didFinishMapping() {
        if self.cityAddressName.hasPrefix("长") {
            self.latin = "c"
        } else if self.cityAddressName.hasPrefix("厦") {
            self.latin = "x"
        } else {
            self.latin = self.cityAddressName.si.transformLatin()
        }
    }
}

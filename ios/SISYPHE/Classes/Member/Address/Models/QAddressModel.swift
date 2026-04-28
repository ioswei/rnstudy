//
//  QAddressModel.swift
//  SISYPHE
//
//  Created by 西西弗文化传播有限公司 on 2019/11/18.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSON
import UIKit

class QAddressModel: HandyJSON {
    ///地址ID
    var addressId = 0
    ///区域ID
    var areaId: String?
    ///国际区号
    var areaCode: String?

    /// 区号枚举
    var newAreaCode: SiSYPHEAuth.PhoneAreaCode {
        guard let code = self.areaCode else { return .mainland }
        switch code {
        case "2":
            return .hk
        case "3":
            return .macao
        case "4":
            return .taiwan
        default:
            return .mainland
        }
    }
    ///收件人
    var addressee: String?
    ///区域名
    var areaName: String?
    ///城市ID
    var cityId: String?
    ///城市名
    var cityName: String?
    /// 省ID
    var provinceId: String?
    /// 省
    var provinceName: String?
    /// 电话
    var telephone: String?
    /// 详细地址
    var address: String?
    /// 是否默认
    var isDefault = false
    /// 维度
    var lat: Double = 0.0
    /// 经度
    var lng: Double = 0.0
    /// 默认选中
    var defaultSelected = false
    /// 模糊号码
    var secPhone: String {
        guard telephone != nil else {
            return ""
        }
        let temp = telephone!
        return temp[safe: 0..<3]!+"****"+temp[safe: 7..<11]!
    }
    /// 显示地址
    var allAddress: String {
        let address = "\(self.provinceName ?? "")\(self.cityName ?? "")\(self.areaName ?? "")\(self.address ?? "")"
        return address.withoutSpacesAndNewLines
    }
    /// 省市区
    var proviceCityArea: String {
        let region = "\(self.provinceName ?? "")\(self.cityName ?? "")\(self.areaName ?? "")"
        return region.withoutSpacesAndNewLines
    }
    var isSelected = false

    required init() {}
}

class OrderConfirmAdressModel: HandyJSON {

    required init() {}

    /// 收货地址详细信息
    var addressDetail = ""
    /// 市编码
    var cityCode = ""
    /// 市名称
    var cityName = ""
    /// 收货人名称
    var consignee = ""
    /// 收货人联系电话
    var consigneePhone = ""
    /// 区号
    var consigneePhoneAreaCode = ""
    /// 区编码
    var districtCode = ""
    /// 区名称
    var districtName = ""
    /// 省编码
    var provinceCode = ""
    /// 省名称
    var provinceName = ""
    /// 维度
    var lat: Double = 0.0
    /// 经度
    var lng: Double = 0.0
    /// 从地址模型创建订单确认地址模型
    /// - Parameter addressModel: 地址模型
    /// - Returns: 订单确认地址模型
    class func createFrom(addressModel: QAddressModel) -> OrderConfirmAdressModel {
        let model = OrderConfirmAdressModel()
        model.addressDetail = addressModel.address ?? ""
        model.cityCode = addressModel.cityId ?? ""
        model.cityName = addressModel.cityName ?? ""
        model.consignee = addressModel.addressee ?? ""
        model.consigneePhone = addressModel.telephone ?? ""
        model.consigneePhoneAreaCode = addressModel.areaCode ?? "1"
        model.districtCode = addressModel.areaId ?? ""
        model.districtName = addressModel.areaName ?? ""
        model.provinceCode = addressModel.provinceId ?? ""
        model.provinceName = addressModel.provinceName ?? ""
        model.lat = addressModel.lat
        model.lng = addressModel.lng
        return model
    }

}

class OrderChangeAdressModel: HandyJSON {

    required init() {}
    var orderCode = ""
    /// 收货地址详细信息
    var addressDetail = ""
    /// 市编码
    var cityCode = ""
    /// 市名称
    var cityName = ""
    /// 收货人名称
    var consignee = ""
    /// 收货人联系电话
    var consigneePhone = ""
    /// 区号
    var consigneePhoneAreaCode = ""
    /// 区编码
    var districtCode = ""
    /// 区名称
    var districtName = ""
    /// 省编码
    var provinceCode = ""
    /// 省名称
    var provinceName = ""
    /// 维度
    var receiptLatitude: Double = 0.0
    /// 经度
    var receiptLongitude: Double = 0.0
    /// 从地址模型创建订单确认地址模型
    /// - Parameter addressModel: 地址模型
    /// - Returns: 订单确认地址模型
    class func createFrom(addressModel: QAddressModel) -> OrderChangeAdressModel {
        let model = OrderChangeAdressModel()
        model.addressDetail = addressModel.address ?? ""
        model.cityCode = addressModel.cityId ?? ""
        model.cityName = addressModel.cityName ?? ""
        model.consignee = addressModel.addressee ?? ""
        model.consigneePhone = addressModel.telephone ?? ""
        model.consigneePhoneAreaCode = addressModel.areaCode ?? "1"
        model.districtCode = addressModel.areaId ?? ""
        model.districtName = addressModel.areaName ?? ""
        model.provinceCode = addressModel.provinceId ?? ""
        model.provinceName = addressModel.provinceName ?? ""
        model.receiptLatitude = addressModel.lat
        model.receiptLongitude = addressModel.lng
        return model
    }

}

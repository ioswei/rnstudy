//
//  SIJSBridgeShowRegionPickerInvocation.swift
//  SISYPHE
//
//  Created by blank on 2024/8/2.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import SiSJSBridge
import SiSYPHEUIKit

import UIKit

class SIJSBridgeShowRegionPickerInvocation: SiSJSBridgeInvocation {
    private var regions: [QAreaModel] = []
    private var selectRegions: [QAreaModel] = []
    private var province: String = ""
    private var district: String = ""
    private var city: String = ""
    private let specialCityPrefixes = ["香港", "澳门", "台湾"]

    override func invoke(withParameters parameters: [AnyHashable: Any]?) {
        if let string = parameters?["province"] as? String {
            province = string
        }
        if let string = parameters?["district"] as? String {
            district = string
        }
        if let string = parameters?["city"] as? String {
            city = string
        }
        let json = QData.cache.string(forKey: QKeys.area.rawValue)
        if var initializeProvinces = [QAreaModel].deserialize(from: json) as? [QAreaModel] {
            initializeProvinces = initializeProvinces.filter { region in
                !self.specialCityPrefixes.contains(where: { $0 == String(region.name.prefix(2)) })
            }
            regions = initializeProvinces
            let provinceModel = QAreaModel()
            provinceModel.name = province

            let districtModel = QAreaModel()
            districtModel.name = district

            let cityModel = QAreaModel()
            cityModel.name = city

            modalView.regionView.reloadDataWithSelectArray(regions, [provinceModel, districtModel, cityModel])
            modalView.showView()
        }
    }

    private func finishPostData() {
        finish(withValues: ["data": ["province": province, "district": district, "city": city]], completed: true)
    }

    private lazy var modalView: SIRegionSelectionModalView = {
        let view = SIRegionSelectionModalView()
        view.regionDelegate = self
        return view
    }()
}

extension SIJSBridgeShowRegionPickerInvocation: SIRegionSelectionDelegate {
    func modelDisplayText(_ regionView: SiSYPHEUIKit.SIRegionSelectionView, _ model: any Equatable) -> String {
        if let model = model as? QAreaModel {
            return model.name
        }
        return ""
    }

    func appendSectionArray<T>(_ regionView: SiSYPHEUIKit.SIRegionSelectionView, _ level: Int, _ model: T) -> [T]? where T: Equatable {
        if let model = model as? QAreaModel {
            return model.child as? [T]
        }
        return nil
    }

    func updateDidSelectedModels(_ regionView: SiSYPHEUIKit.SIRegionSelectionView, _ models: [any Equatable]) {
        if let models = models as? [QAreaModel] {
            selectRegions = models
        }
    }

    func didSelected(_ regionView: SiSYPHEUIKit.SIRegionSelectionView, _ model: any Equatable, _ level: Int) {
        if let model = model as? QAreaModel {
            if model.child == nil {
                if selectRegions.count > 0 {
                    province = selectRegions[0].name
                }
                if selectRegions.count > 1 {
                    district = selectRegions[1].name
                }
                if selectRegions.count > 2 {
                    city = selectRegions[2].name
                }
                finishPostData()
                modalView.dismiss()
            }
        }
    }

    func location(_ regionView: SiSYPHEUIKit.SIRegionSelectionView, _ longitude: Double, _ latitude: Double, _ province: String, _ city: String, _ subLocality: String, _ street: String) {
        self.province = province
        self.city = city
        district = street
        finishPostData()
    }

    func segmentedView(_ regionView: SiSYPHEUIKit.SIRegionSelectionView, didSelectedItemAt index: Int, _ listView: UITableView) {}
}

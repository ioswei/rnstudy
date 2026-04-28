//
//  NavigationModalView.swift
//  SISYPHE
//
//  Created by trimaximus on 2020/11/25.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//


import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QiPhoneX
import let SiSYPHEBase.QHeightScreen
import typealias SiSYPHEBase.Function
import MapKit
import UIKit

class NavigationModalView: QModalView {

    enum MapApp: Int {
        case gaode = 1001
        case baidu = 1002
        case apple = 1003

        var name: String {
            switch self {
            case .gaode:
                return "高德地图"
            case .baidu:
                return "百度地图"
            case .apple:
                return "苹果地图"
            }
        }

        var urlString: String {
            switch self {
            case .gaode:
                return "iosamap://"
            case .baidu:
                return "baidumap://"
            case .apple:
                return ""
            }
        }
    }

    private static let kAdditionalTag = 2000

    private lazy var cancelButton = UIButton().then { (button) in
        button.titleLabel?.font = .xRegular(14)
        button.setTitle("取消", for: .normal)
        button.setTitleColor(.black, for: .normal)
        button.rx.tap.subscribe(onNext: { [weak self] (_) in
            self?.dismiss()
        }).disposed(by: self.rx.disposeBag)
    }

    private var storeInfo: StoreInfoModel!
    private var maps = [MapApp]()
    private var hideCancelButton = false
    private var eachSeperated = false
    private var additionalItems: [NavigationAdditionalItem]?

    convenience init(hideCancelButton: Bool = false,
                     eachSeperated: Bool = false,
                     additionalItems: [NavigationAdditionalItem]? = nil) {
        self.init(frame: .zero)
        self.hideCancelButton = hideCancelButton
        self.eachSeperated = eachSeperated
        if let items = additionalItems {
            self.additionalItems = items
        }
        self.additionalLayout()
    }

    convenience init() {
        self.init(frame: .zero)
        self.additionalLayout()
    }

    override func viewLayout() {
        super.viewLayout()
        self.titleLabel.isHidden = true
        self.checkMapAppInstalled()
    }

    private func additionalLayout() {
        var height = self.maps.count.cgFloat * 62
        for (index, map) in self.maps.enumerated() {
            let button = UIButton()
            button.titleLabel?.font = .xRegular(14)
            button.setTitle(map.name, for: .normal)
            button.setTitleColor(.black, for: .normal)
            button.tag = map.rawValue
            button.addTarget(
                self, action: #selector(handleNavigationAction(sender:)), for: .touchUpInside)
            self.backView.addSubview(button)
            button.snp.makeConstraints { (maker) in
                maker.leading.trailing.equalToSuperview()
                maker.height.equalTo(62)
                maker.top.equalToSuperview().offset(index * 62)
            }
            if self.eachSeperated {
                if index == self.maps.count - 1 {
                    if self.hideCancelButton && self.additionalItems.isNilOrEmpty {
                        continue
                    }
                }
                let seperator = UIView()
                seperator.backgroundColor = UIColor(hex: 0xEEEEEE)
                button.addSubview(seperator)
                seperator.snp.makeConstraints { (maker) in
                    maker.leading.bottom.trailing.equalToSuperview()
                    maker.height.equalTo(0.5)
                }
            }
        }
        if let items = self.additionalItems, !items.isEmpty {
            height += items.count.cgFloat * 62
            for (index, item) in items.enumerated() {
                let button = UIButton()
                button.titleLabel?.font = .xRegular(14)
                button.setTitle(item.title, for: .normal)
                button.setTitleColor(.black, for: .normal)
                button.tag = Self.kAdditionalTag + index
                button.addTarget(
                    self, action: #selector(handleAdditionalAction(sender:)), for: .touchUpInside)
                self.backView.addSubview(button)
                button.snp.makeConstraints { (maker) in
                    maker.leading.trailing.equalToSuperview()
                    maker.height.equalTo(62)
                    maker.top.equalToSuperview().offset((self.maps.count + index) * 62)
                }
                if self.eachSeperated {
                    if index == items.count - 1 && self.hideCancelButton {
                        continue
                    }
                    let seperator = UIView()
                    seperator.backgroundColor = UIColor(hex: 0xEEEEEE)
                    button.addSubview(seperator)
                    seperator.snp.makeConstraints { (maker) in
                        maker.leading.bottom.trailing.equalToSuperview()
                        maker.height.equalTo(0.5)
                    }
                }
            }
        }

        if !self.eachSeperated && !self.hideCancelButton {
            height += 0.5
            let seperator = UIView()
            seperator.backgroundColor = UIColor(hex: 0xEEEEEE)
            self.backView.addSubview(seperator)
            seperator.snp.makeConstraints { (maker) in
                maker.leading.trailing.equalToSuperview()
                maker.height.equalTo(0.5)
                maker.bottom.equalToSuperview().offset(-42 - (QiPhoneX ? 32 : 20))
            }
        }

        if !self.hideCancelButton {
            self.backView.addSubview(self.cancelButton)
            self.cancelButton.snp.makeConstraints { (maker) in
                maker.leading.trailing.bottom.equalToSuperview()
                maker.height.equalTo(62)
                maker.top.equalToSuperview().offset(height)
            }
            height += 62
        }
        height += QHeightBottom
        self.backViewHeight = height
    }

    func show(with storeInfo: StoreInfoModel) {
        self.storeInfo = storeInfo
        super.show()
    }

    private func checkMapAppInstalled() {
        self.maps.removeAll()
        if let gaodeURL = URL(string: MapApp.gaode.urlString), UIApplication.shared.canOpenURL(gaodeURL)
        {
            self.maps.append(.gaode)
        }
        if let baiduURL = URL(string: MapApp.baidu.urlString), UIApplication.shared.canOpenURL(baiduURL)
        {
            self.maps.append(.baidu)
        }
        self.maps.append(.apple)
    }

    @objc func handleNavigationAction(sender: UIButton) {
        if let map = MapApp(rawValue: sender.tag) {
            switch map {
            case .gaode:
                let appName = QInfo.name ?? "西西弗"
                let urlString =
                    "iosamap://path?sourceApplication=\(appName)&dname=\(self.storeInfo.showName)&dlat=\(self.storeInfo.glatitude)&dlon=\(self.storeInfo.glongitude)&t=\(0)"
                if let url = URL(
                    string: urlString.addingPercentEncoding(withAllowedCharacters: .urlQueryAllowed)
                        ?? "iosamap://")
                {
                    UIApplication.shared.open(url)
                }
            case .baidu:
                let destination = "\(self.storeInfo.blatitude),\(self.storeInfo.blongitude)"
                let urlString =
                    "baidumap://map/direction?" + "&destination="
                    + "name:\(self.storeInfo.showName)|latlng:\(destination)" + "&mode=driving"
                if let url = URL(
                    string: urlString.addingPercentEncoding(withAllowedCharacters: .urlQueryAllowed)
                        ?? "baidumap://")
                {
                    UIApplication.shared.open(url)
                }
            case .apple:
                let currentLocation = MKMapItem.forCurrentLocation()
                let toCoordinate = CLLocationCoordinate2DMake(
                    self.storeInfo.glatitude, self.storeInfo.glongitude)
                let toPlacemark = MKPlacemark(coordinate: toCoordinate, addressDictionary: nil)
                let toLocation = MKMapItem(placemark: toPlacemark)
                toLocation.name = self.storeInfo.showName
                let launchOptions: [String: Any] = [
                    MKLaunchOptionsDirectionsModeKey: MKLaunchOptionsDirectionsModeDriving,
                    MKLaunchOptionsShowsTrafficKey: NSNumber(booleanLiteral: true),
                ]
                MKMapItem.openMaps(with: [currentLocation, toLocation], launchOptions: launchOptions)
            }
        }
        self.dismiss()
    }

    @objc private func handleAdditionalAction(sender: UIButton) {
        guard let items = self.additionalItems else { return }
        let index = sender.tag - Self.kAdditionalTag
        items[index].action?()
        self.dismiss()
    }
}

class NavigationAdditionalItem {
    let title: String
    let action: Function?

    init(title: String, action: Function? = nil) {
        self.title = title
        self.action = action
    }
}

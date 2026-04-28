//
//  RegionSelectionComponent.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/11/30.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//


import class RxRelay.BehaviorRelay
import protocol RxSwift.ReactiveCompatible

import UIKit
import JXSegmentedView
import RxCocoa
import SnapKit
import SwifterSwift
import Then

class RegionSelectionComponent: QModalView {
    
    enum Source {
        case address
        case city
    }
    
    private lazy var segmentedView = JXSegmentedView().then { segmentedView in
        let separator = UIView()
        separator.backgroundColor = .xF0F0F0
        segmentedView.addSubview(separator)
        separator.snp.makeConstraints { make in
            make.leading.trailing.bottom.equalToSuperview()
            make.height.equalTo(0.5)
        }
        segmentedView.contentEdgeInsetLeft = 16
        segmentedView.contentEdgeInsetRight = 16
        let indicator = JXSegmentedIndicatorLineView()
        indicator.cornerRadius = 1
        indicator.indicatorHeight = 2
        indicator.indicatorColor = UIColor(hex: 0x048726)!
        segmentedView.indicators = [indicator]
        segmentedView.dataSource = self.dataSource
        segmentedView.delegate = self
    }
    private lazy var dataSource: JXSegmentedTitleDataSource = {
        let dataSource = JXSegmentedTitleDataSource()
        dataSource.titles = self.viewModel.titles.value
        dataSource.titleNormalFont = .xRegular(14)
        dataSource.titleSelectedColor = .black.withAlphaComponent(0.85)
        dataSource.isItemSpacingAverageEnabled = false
        dataSource.itemSpacing = 24
        return dataSource
    }()
    
    private lazy var tableView = UITableView().then { tableView in
        tableView.separatorStyle = .none
        tableView.showsVerticalScrollIndicator = false
        tableView.rowHeight = 42
        tableView.register(cellWithClass: RegionItemCell.self)
        tableView.dataSource = self
        tableView.delegate = self
    }
    
    let source: RegionSelectionComponent.Source
    let viewModel: RegionViewModel
    var regionSelected: ((QAddressModel) -> Void)?
    var citySelected: ((QAreaModel) -> Void)?
    
    init(source: RegionSelectionComponent.Source = .address) {
        self.viewModel = RegionViewModel(source: source)
        self.source = source
        super.init(frame: .zero)
        self.viewModel.regions.subscribe(onNext: { [weak self] regions in
            guard let self = self else { return }
            self.tableView.reloadData()
            if let selectedIndex = regions.firstIndex(where: { $0.isSelected }) {
                self.tableView.safeScrollToRow(
                    at: IndexPath(row: selectedIndex, section: 0), at: .middle, animated: false)
            } else {
                self.tableView.safeScrollToRow(
                    at: IndexPath(row: 0, section: 0), at: .top, animated: false
                )
            }
        }).disposed(by: self.rx.disposeBag)
        self.viewModel.titles.subscribe(onNext: { [weak self] titles in
            guard let self = self else { return }
            self.dataSource.titles = titles
            self.segmentedView.defaultSelectedIndex = titles.count - 1
            self.segmentedView.reloadData()
        }).disposed(by: self.rx.disposeBag)
        self.viewModel.resultObject.subscribe(onNext: { [weak self] action in
            guard let self = self else { return }
            switch action {
            case .next(let sender):
                if let address = sender as? QAddressModel {
                    self.regionSelected?(address)
                    self.dismiss()
                }
            case .refresh(let sender):
                if let city = sender as? QAreaModel {
                    self.citySelected?(city)
                    self.dismiss()
                }
            default:
                break
            }
        }).disposed(by: self.rx.disposeBag)
    }

    override func viewLayout() {
        super.viewLayout()
        self.backViewHeight = 442
        self.titleLabel.font = .xRegular(16)
        self.titleLabel.text = R.string.localizable.addressAreaTitle()
        self.titleLabel.snp.remakeConstraints { make in
            make.leading.top.trailing.equalToSuperview()
            make.height.equalTo(46)
        }
        self.backView.addSubviews([self.segmentedView, self.tableView])
        self.segmentedView.snp.makeConstraints { make in
            make.leading.trailing.equalToSuperview()
            make.top.equalTo(self.titleLabel.snp.bottom).offset(0)
            make.height.equalTo(28)
        }
        self.tableView.snp.makeConstraints { make in
            make.leading.trailing.bottom.equalToSuperview()
            make.top.equalTo(self.segmentedView.snp.bottom)
        }
    }
}

extension RegionSelectionComponent: UITableViewDataSource, UITableViewDelegate {
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return self.viewModel.regions.value.count
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withClass: RegionItemCell.self)
        let region = self.viewModel.regions.value[indexPath.row]
        cell.titleLabel.text = region.name
        cell.titleLabel.textColor = region.isSelected ? .x046626 : .black
        cell.titleLabel.font =  region.isSelected ? .xRegular(14) : .xLight(14)
        if self.source == .address {
            if self.viewModel.level == .province &&
                self.viewModel.specialCityPrefixes.contains(String(region.name.prefix(2))) {
                cell.titleLabel.textColor = .x999999
            }
        }
        
        cell.selectedIcon.isHidden = !region.isSelected
        return cell
    }
    
    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        let region = self.viewModel.regions.value[indexPath.row]
        if self.source == .address {
            if ["台湾省", "香港特别行政区", "澳门特别行政区"].contains(region.name) {
                tableView.deselectRow(at: indexPath, animated: false)
                QToast(message: "该区域暂时不支持配送")
                return
            }
        }
        self.viewModel.update(by: self.viewModel.level, region: region)
    }
}

extension RegionSelectionComponent: JXSegmentedViewDelegate {
    func segmentedView(_ segmentedView: JXSegmentedView, didSelectedItemAt index: Int) {
        switch index {
        case 0:
            self.viewModel.update(by: .province)
        case 1:
            self.viewModel.update(by: .city)
        case 2:
            self.viewModel.update(by: .area)
        default:
            break
        }
    }
}

internal class RegionItemCell: UITableViewCell {
    
    let titleLabel = UILabel().then { label in
        label.font = .xLight(14)
        label.textColor = .black
    }
    let selectedIcon = UIImageView().then { imageView in
        imageView.image = R.image.ic_selected_s()
        imageView.contentMode = .scaleAspectFill
    }
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.selectionStyle = .none
        self.contentView.addSubviews([self.titleLabel, self.selectedIcon])
        self.titleLabel.snp.makeConstraints { make in
            make.leading.equalToSuperview().offset(16)
            make.centerY.equalToSuperview()
        }
        self.selectedIcon.snp.makeConstraints { make in
            make.left.equalTo(self.titleLabel.snp.right).offset(6)
            make.width.height.equalTo(14)
            make.centerY.equalTo(self.titleLabel)
        }
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}

internal class RegionViewModel: QViewModel {
    
    enum Level {
        case province, city, area, street
    }
    
    let specialCityPrefixes = ["香港", "澳门", "台湾"]
    let directlyCityPrefixes = ["北京", "天津", "上海", "重庆"]
    private(set) var level = Level.province
    private var provinces = [QAreaModel]()
    lazy var regions = BehaviorRelay<[QAreaModel]>(value: [QAreaModel]())
    lazy var titles = BehaviorRelay<[String]>(value: [R.string.localizable.addressAreaProvince()])
    
    private(set) var province: QAreaModel?
    private(set) var city: QAreaModel?
    private(set) var area: QAreaModel?
    private(set) var street: QAreaModel?
    
    private var source = RegionSelectionComponent.Source.address
    init(source: RegionSelectionComponent.Source) {
        super.init()
        self.source = source
        let json = QData.cache.string(forKey: QKeys.area.rawValue)
        if var initializeProvinces = [QAreaModel].deserialize(from: json) as? [QAreaModel] {
            if self.source == .address {
                initializeProvinces = initializeProvinces.filter { region in
                    return !self.specialCityPrefixes.contains(where: { $0 == String(region.name.prefix(2)) })
                }
            }
            self.provinces = initializeProvinces
        }
        self.regions.accept(self.provinces)
    }
    
    func update(by level: Level, region: QAreaModel? = nil) {
        region?.isSelected = true
        switch level {
        case .province:
            self.updateProvinceSelection(region: region)
        case .city:
            self.updateCitySelection(region: region)
        case .area:
            self.updateAreaSelection(region: region)
        case .street:
            self.street?.isSelected = false
            self.street = region
            if let street = region {
                self.titles.accept([
                    self.province?.name ?? "", self.city?.name ?? "",
                    self.area?.name ?? "", street.name
                ])
            }
            self.resultObject.onNext(.next(self.assembleSelectionResult()))
        }
    }
    
    private func updateProvinceSelection(region: QAreaModel?) {
        self.city?.isSelected = false
        self.city = nil
        self.area?.isSelected = false
        self.area = nil
        self.street?.isSelected = false
        self.street = nil
        if let province = region {
            self.province?.isSelected = false
            self.province = province
            if self.source == .city &&
                (self.specialCityPrefixes.contains(String(province.name.prefix(2))) ||
                 self.directlyCityPrefixes.contains(String(province.name.prefix(2)))) {
                self.titles.accept([R.string.localizable.addressAreaProvince()])
                self.regions.accept(self.provinces)
                self.resultObject.onNext(.refresh(province))
            } else {
                self.titles.accept([province.name, R.string.localizable.addressAreaCity()])
                self.regions.accept(province.child ?? [QAreaModel]())
                self.level = .city
            }
        } else {
            if let province = province {
                self.titles.accept([province.name])
            } else {
                self.titles.accept([R.string.localizable.addressAreaProvince()])
            }
            self.regions.accept(self.provinces)
            self.level = .province
        }
    }
    
    private func updateCitySelection(region: QAreaModel?) {
        self.area?.isSelected = false
        self.area = nil
        self.street?.isSelected = false
        self.street = nil
        if let city = region {
            self.city?.isSelected = false
            self.city = city
            if self.source == .address {
                self.titles.accept([self.province?.name ?? "", city.name,
                                    R.string.localizable.addressAreaArea()])
                self.regions.accept(city.child ?? [QAreaModel]())
                self.level = .area
            } else {
                self.titles.accept([self.province?.name ?? "", R.string.localizable.addressAreaCity()])
                self.regions.accept(self.regions.value)
                self.resultObject.onNext(.refresh(city))
            }
        } else {
            if let city = city {
                self.titles.accept([self.province?.name ?? "", city.name])
            } else {
                self.titles.accept([self.province?.name ?? "", R.string.localizable.addressAreaProvince()])
            }
            self.regions.accept(self.province?.child ?? [QAreaModel]())
            self.level = .city
        }
    }
    
    private func updateAreaSelection(region: QAreaModel?) {
        self.street?.isSelected = false
        self.street = nil
        if let area = region {
            self.area?.isSelected = false
            self.area = area
            if var children = area.child, !children.isEmpty {
                if children.last?.name != "其他" {
                    let other = QAreaModel()
                    other.name = "其他"
                    children.append(other)
                }
                self.titles.accept([
                    self.province?.name ?? "", self.city?.name ?? "",
                    area.name, R.string.localizable.addressAreaStreet()
                ])
                self.regions.accept(children)
                self.level = .street
            } else {
                // 无街道信息，直接返回
                self.resultObject.onNext(.next(self.assembleSelectionResult()))
            }
        } else {
            if let area = area {
                self.titles.accept([
                    self.province?.name ?? "", self.city?.name ?? "",
                    area.name
                ])
            } else {
                self.titles.accept([
                    self.province?.name ?? "", self.city?.name ?? "",
                    R.string.localizable.addressAreaArea()
                ])
            }
            self.regions.accept(self.city?.child ?? [QAreaModel]())
            self.level = .area
        }
    }
    
    private func assembleSelectionResult() -> QAddressModel {
        let address = QAddressModel()
        address.provinceId = self.province?.id.string
        address.provinceName = self.province?.name
        address.cityId = self.city?.id.string
        address.cityName = self.city?.name
        address.areaId = self.area?.id.string
        address.areaName = self.area?.name
        return address
    }
}

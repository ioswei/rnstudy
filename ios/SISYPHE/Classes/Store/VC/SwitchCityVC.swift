//
//  SwitchCityVC.swift
//  SISYPHE
//
//  Created by trimaximus on 2020/11/17.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import enum SiSYPHEBase.VerticalAlignment
import let SiSYPHEBase.QHeightBottom
import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QWidthScreen

import UIKit
import RxCocoa
import SnapKit
import SwifterSwift
import Then
import SiSYPHEUIKit
import Combine

enum CityPageViewType: Int {
    case store = 1
    case culturalActivities = 2
}

enum HeaderType {
    case findBook
    case pickedUpOnlySelectCity
    case pickedUpSelectStore
    case other
}

class SwitchCityVC: SBaseViewController {
    
    /// 内容图层
    lazy var mainView = UIView().then { view in
        view.backgroundColor = .clear
    }
    
    /// 头部导航样式
    public var headerType:HeaderType = .other {
        didSet{
            self.view.backgroundColor = headerType == .other ? .xF7F7F7 : .clear
        }
    }
    
    /// 门店找书
    lazy var findBackHeader = UIView().then { view in
        
        view.backgroundColor = .xF7F7F7
        
        var titleLabel = UILabel().then{
            $0.text = "选择城市"
            $0.textColor = .black
            $0.font = .xRegular(16)
        }
        
        view.addSubviews([titleLabel, backBt])
        
        titleLabel.snp.makeConstraints { make in
            make.top.equalTo(10)
            make.centerX.equalToSuperview()
            make.height.equalTo(30)
        }
        
        backBt.snp.makeConstraints { make in
            make.top.equalToSuperview().offset(16)
            make.left.equalTo(16)
        }
    }
    
    lazy var backBt = NoHighlightButton().then { sender in
        sender.setImage(R.image.pub_cover_back(), for: .normal)
        sender.si.imagePosition(at: .left, space: 8)
        sender.si.setEnlargeEdge(top: 4, bottom: 4, left: 16, right: 6)
        sender.rx.tap.subscribe(onNext: { [weak self] (_) in
            //移除当前
            UIView.animateKeyframes(withDuration: 0.3, delay: 0, options: [.calculationModeLinear], animations: {
                self?.view.transform = CGAffineTransform(translationX: QWidthScreen, y: 0)
            }) { (_) in
                self?.view.removeFromSuperview()
                self?.removeFromParent()
            }
        }).disposed(by: rx.disposeBag)
    }
    
    lazy var searchView = UIView().then { (view) in
        view.backgroundColor = .xFAFAFA
        view.addSubview(self.cancelButton)
        self.cancelButton.snp.makeConstraints { (maker) in
            maker.top.bottom.equalToSuperview()
            maker.leading.equalToSuperview().offset(-32)
            maker.width.equalTo(48)
        }
        view.addSubview(self.searchField)
        self.searchField.snp.makeConstraints { (maker) in
            maker.top.equalToSuperview().offset(16)
            maker.trailing.bottom.equalToSuperview().offset(-16)
            maker.left.equalTo(self.cancelButton.snp.right)
        }
        view.isHidden = true
    }

    lazy var searchField = UITextField().then { (textField) in
        textField.backgroundColor = .white
        textField.borderColor = .xC8C8C8
        textField.borderWidth = 0.5
        textField.cornerRadius = 4
        textField.font = .xLight(12)
        textField.placeholder = "搜索你想选择的城市"
        textField.returnKeyType = .search
        textField.enablesReturnKeyAutomatically = true
        let leftView = UIView(frame: CGRect(x: 0, y: 0, width: 12, height: 36))
        textField.leftView = leftView
        textField.leftViewMode = .always
        let rightView = UIView(frame: CGRect(x: 0, y: 0, width: 38, height: 36))
        rightView.addSubview(self.fieldRightButton)
        textField.rightView = rightView
        textField.rightViewMode = .always
        textField.delegate = self
    }

    lazy var fieldRightButton = UIButton(frame: CGRect(x: 0, y: 0, width: 38, height: 36)).then { (button) in
        button.setImage(R.image.storeIconSearch(), for: .normal)
        button.setImage(R.image.storeLocationClear(), for: .selected)
        button.addTarget(self, action: #selector(handleFieldRightAction(_:)), for: .touchUpInside)
    }

    lazy var cancelButton = UIButton().then { (button) in
        button.setImage(EFIconFontSisypheTool.imageBackColor(.black), for:.normal)
        button.rx.tap.subscribe(onNext: { [weak self] (_) in
            self?.searchField.resignFirstResponder()
        }).disposed(by: self.rx.disposeBag)
        button.alpha = 0
    }

    lazy var cityTableView = UITableView(frame: .zero, style: .plain).then { (tableView) in
        tableView.si.tableViewDefault()
        tableView.backgroundColor = .xFAFAFA
        tableView.contentInset = UIEdgeInsets(top: 0, left: 0, bottom: QHeightBottom, right: 0)
        tableView.separatorStyle = .none
        tableView.dataSource = self
        tableView.delegate = self
        tableView.register(cellWithClass: StoreCityLocationCell.self)
        tableView.register(cellWithClass: StoreCityListCell.self)
        tableView.register(headerFooterViewClassWith: StoreCitySectionHeaderView.self)
    }

    lazy var searchTableView = UITableView(frame: .zero, style: .plain).then { (tableView) in
        tableView.si.tableViewDefault()
        tableView.removeEmptyDataSet()
        tableView.backgroundColor = .xFAFAFA
        tableView.contentInset = UIEdgeInsets(top: 0, left: 0, bottom: QHeightBottom, right: 0)
        tableView.separatorStyle = .none
        tableView.dataSource = self
        tableView.delegate = self
        tableView.register(cellWithClass: StoreCityListCell.self)
        tableView.alpha = 0
    }

    lazy var indexView = MYTableViewIndex(frame: .zero).then { (view) in
        view.backgroundColor = .clear
        view.indexInset = UIEdgeInsets(top: 0, left: 0, bottom: 0, right: 24)
        view.itemSpacing = 8
        view.contentVerticalAlignment = .top
        view.minWidth = 48
        view.dataSource = self
        view.delegate = self
    }

    private var loaded = false
    var citySelectClosure:((_ model: StoreCityModel) -> Swift.Void)?
    let viewModel = StoreCityViewModel()
    var pageViewType: CityPageViewType = .store
    override func viewDidLoad() {
        super.viewDidLoad()
        self.viewLayout()
        self.bind()

        DispatchQueue.main.asyncAfter(deadline: .now() + 5) {
            if let indexView = self.cityTableView.subviews.first(where: { $0.isKind(of: NSClassFromString("UITableViewIndex")!) }) {
                indexView.backgroundColor = .clear
            }
        }
        
        if headerType == .findBook ||  headerType == .pickedUpSelectStore {
            UIView.animateKeyframes(withDuration: 0.3, delay: 0, options: [.calculationModeLinear], animations: {
                self.view.transform = CGAffineTransform.identity
            })
        }
    }

    func viewLayout() {
        
        view.addSubview(mainView)
        
        if headerType == .findBook ||  headerType == .pickedUpSelectStore ||  headerType == .pickedUpOnlySelectCity {
            //门店找书弹窗
            cityTableView.backgroundColor = .xF7F7F7
            
            view.addSubview(findBackHeader)
            findBackHeader.snp.makeConstraints { make in
                make.left.top.right.equalToSuperview()
                make.height.equalTo(48)
            }
            isHiddenCustomNavBarView = true
            if headerType == .pickedUpOnlySelectCity {
                backBt.isHidden = true
            }
            findBackHeader.backgroundColor = .white
        } else {
            self.customTitle = "选择城市"
            view.sendSubviewToBack(mainView)
        }
        
        mainView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets(top: 0, left: 0, bottom: 0, right: 0))
        }
        
        mainView.addSubview(self.cityTableView)
        self.cityTableView.snp.makeConstraints { (maker) in
            maker.leading.trailing.bottom.equalToSuperview()
            if headerType == .other  {
                maker.top.equalTo(NavBarHeight)
            } else {
                maker.top.equalTo(findBackHeader.snp.bottom)
            }
        }
        if headerType == .findBook {
            self.view.transform = CGAffineTransform(translationX: QWidthScreen, y: 0)
        }
        
        mainView.addSubview(self.indexView)
        self.indexView.snp.makeConstraints { (maker) in
            maker.top.trailing.bottom.equalToSuperview()
            maker.width.equalTo(48)
        }
    }
    
    var locationSub: Cancellable?

    func bind() {
        if self.pageViewType == .culturalActivities {
            locationSub = LocationManager.instance.$status.sink(receiveValue: { [weak self] (status) in
                guard let self = self else { return }
                switch status {
                case .located: //定位成功
                    self.cityTableView.reloadData()
                default:
                    break
                }

            })
            LocationManager.instance.start()
        }
        
        self.viewModel.resultObject.subscribe(onNext: { [weak self] (action) in
            guard let self = self else { return }
            switch action {
            case .next:
                self.cityTableView.reloadData()
                self.indexView.indexView.isHidden = true
                self.indexView.reloadData()
                DispatchQueue.main.asyncAfter(deadline: .now() + 0.2) {
                    let x = self.indexView.frame.size.width - 16 - self.indexView.indexView.frame.size.width
                    self.indexView.indexView.frame = CGRect(x: x, y: 239, width: self.indexView.indexView.frame.size.width, height: self.indexView.indexView.frame.size.height)
                    self.indexView.indexView.isHidden = false
                }
            case .toast(let message):
                QToast(message: message)
            case .failed:
                self.cityTableView.si.reloadDataWithStyle(.faild)
            case .lost:
                self.cityTableView.si.reloadDataWithStyle(.lost)
            default:
                break
            }
        }).disposed(by: self.rx.disposeBag)

        if self.viewModel.groupedCities.count == 0 {
            if headerType == .findBook {
                self.viewModel.pageType = .findBook
            } else if headerType == .pickedUpOnlySelectCity || headerType == .pickedUpSelectStore {
                self.viewModel.pageType = .saleableCityList
            } else {
                self.viewModel.pageType = .other
            }
            
            self.viewModel.loadAllCities()
        } else {
            self.searchView.isHidden = false
        }
        
        cityTableView.emptyTapBlock = { [weak self] in
            self?.viewModel.loadAllCities()
            if self?.pageViewType == .culturalActivities {
                LocationManager.instance.start()
            }
        }
    }

    @objc func handleFieldRightAction(_ sender: UIButton) {
        if sender.isSelected {
            sender.isSelected = false
            self.searchField.clear()
            UIView.animate(withDuration: 0.25) {
                self.searchTableView.alpha = 0
            }
            self.searchTableView.reloadData()
        }
    }

}

extension SwitchCityVC: UITableViewDataSource, UITableViewDelegate {

    func numberOfSections(in tableView: UITableView) -> Int {
        if tableView == self.searchTableView {
            return 1
        } else {
            let groupCount = self.viewModel.groupedCities.keys.count
            if self.pageViewType == .store {
                return groupCount > 0 ? groupCount + 1 : 0
            } else {
                return groupCount > 0 ? groupCount + 2 : 0
            }
        }
    }

    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        if tableView == self.searchTableView {
            guard let keywords = self.searchField.text, keywords.count > 0 else { return 0 }
            let result = self.viewModel.allCities.filter({ $0.cityAddressName.contains(keywords) || $0.latin.contains(keywords.lowercased()) })
            return result.count
        } else {
            if self.pageViewType == .store {
                if section == 0 {
                    return 1
                }
                let allKeys = self.viewModel.groupedCities.keys.sorted()
                let key = allKeys[section - 1]
                return self.viewModel.groupedCities[key]?.count ?? 0
            } else {
                if section == 0 || section == 1 {
                    return 1
                }
                let allKeys = self.viewModel.groupedCities.keys.sorted()
                let key = allKeys[section - 2]
                return self.viewModel.groupedCities[key]?.count ?? 0
            }
        }
    }

    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        if tableView == self.searchTableView {
            let cell = tableView.dequeueReusableCell(withClass: StoreCityListCell.self)
            cell.contentView.backgroundColor = .xFAFAFA
            if let keywords = self.searchField.text, keywords.count > 0 {
                let result = self.viewModel.allCities.filter({ $0.cityAddressName.contains(keywords) || $0.latin.contains(keywords.lowercased()) })
                let model = result[indexPath.row]
                cell.titleLabel.text = model.cityAddressName
            }
            return cell
        } else {
            if indexPath.section == 0 {
                let cell = tableView.dequeueReusableCell(withClass: StoreCityLocationCell.self)
                cell.cityNameLbl.rx.tap().subscribe(onNext: { [weak self] (_) in
                    if LocationManager.instance.status == .located {
                        let model = StoreCityModel()
                        model.cityAddressName = LocationManager.instance.currentCity
                        model.provinceAddressName = LocationManager.instance.currentProvince
                        self?.citySelectClosure?(model)
                        if self?.headerType == .other {
                            self?.leftAction()
                        } else {
                            self?.findBookPop()
                        }
                    }
                }).disposed(by: cell.disposeBag)
                cell.contentView.backgroundColor = headerType == .findBook ? .xF7F7F7 : .white
                return cell
            } else {
                let cell = tableView.dequeueReusableCell(withClass: StoreCityListCell.self)
                cell.contentView.backgroundColor = headerType == .findBook ? .xF7F7F7 : .white
                let allKeys = self.viewModel.groupedCities.keys.sorted()
                if self.pageViewType == .store {
                    let key = allKeys[indexPath.section - 1]
                    if let cities = self.viewModel.groupedCities[key] {
                        let city = cities[indexPath.row]
                        cell.titleLabel.text = city.cityAddressName
                        if indexPath.row == cities.count - 1 {
                            cell.seperator.isHidden = true
                        } else {
                            cell.seperator.isHidden = false
                        }
                    }
                } else {
                    if indexPath.section == 1 {
                        cell.titleLabel.text = "全国"
                    } else {
                        let key = allKeys[indexPath.section - 2]
                        if let cities = self.viewModel.groupedCities[key] {
                            let city = cities[indexPath.row]
                            cell.titleLabel.text = city.cityAddressName
                            if indexPath.row == cities.count - 1 {
                                cell.seperator.isHidden = true
                            } else {
                                cell.seperator.isHidden = false
                            }
                        }
                    }
                }
                return cell
            }
        }
    }

    func tableView(_ tableView: UITableView, heightForRowAt indexPath: IndexPath) -> CGFloat {
        if tableView == self.cityTableView && indexPath.section == 0 {
            return StoreCityLocationCell.height
        }
        return StoreCityListCell.height
    }

    func tableView(_ tableView: UITableView, heightForHeaderInSection section: Int) -> CGFloat {
        if tableView == self.cityTableView && section > 0 {
            return StoreCitySectionHeaderView.height
        }
        return 0
    }

    func tableView(_ tableView: UITableView, viewForHeaderInSection section: Int) -> UIView? {
        if tableView == self.cityTableView && section > 0 {
            let view = tableView.dequeueReusableHeaderFooterView(withClass: StoreCitySectionHeaderView.self)
            view.background.backgroundColor = headerType == .findBook ? .xF2F2F2 : .xF7F7F7
            let allKeys = self.viewModel.groupedCities.keys.sorted()
            if self.pageViewType == .store {
                let key = allKeys[section - 1]
                view.titleLabel.text = key
            } else {
                if section == 1 {
                    view.titleLabel.text = "#"
                } else {
                    let key = allKeys[section - 2]
                    view.titleLabel.text = key
                }
            }
            return view
        }
        return nil
    }

    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        if tableView == self.cityTableView {
            if indexPath.section == 0 {
                return
            }
            let allKeys = self.viewModel.groupedCities.keys.sorted()
            if self.pageViewType == .store {
                let key = allKeys[indexPath.section - 1]
                if let model = self.viewModel.groupedCities[key]?[indexPath.row] {
                    self.citySelectClosure?(model)
                }
            } else {
                if indexPath.section == 1 {
                    let cityModel = StoreCityModel()
                    cityModel.cityAddressName = "全国"
                    self.citySelectClosure?(cityModel)
                } else {
                    let key = allKeys[indexPath.section - 2]
                    if let model = self.viewModel.groupedCities[key]?[indexPath.row] {
                        self.citySelectClosure?(model)
                    }
                }
            }
        } else {
            if let keywords = self.searchField.text, keywords.count > 0 {
                let result = self.viewModel.allCities.filter({ $0.cityAddressName.contains(keywords) || $0.latin.contains(keywords.lowercased()) })
                let model = result[indexPath.row]
                self.citySelectClosure?(model)
            }
        }
        tableView.deselectRow(at: indexPath, animated: true)
        if headerType == .other {
            self.leftAction()
        } else {
            self.findBookPop()
        }
    }
    
    func scrollViewDidEndDragging(_ scrollView: UIScrollView, willDecelerate decelerate: Bool) {
        if !decelerate {
            self.scrollViewDidEndDecelerating(scrollView)
        }
    }
    
    func scrollViewDidEndDecelerating(_ scrollView: UIScrollView) {
        if scrollView == self.cityTableView {
            if self.viewModel.groupedCities.count == 0 {
                return
            }
            if let topIndexPath = self.cityTableView.indexPathsForVisibleRows?.sorted().first {
                self.indexView.currentIndex = topIndexPath.section
            }
        }
    }

    //MARK: - 门店找书跳转的返回
    func findBookPop() {
        UIView.animateKeyframes(withDuration: 0.3, delay: 0, options: [.calculationModeLinear], animations: {
            self.view.transform = CGAffineTransform(translationX: QWidthScreen, y: 0)
        }) { (_) in
            self.view.removeFromSuperview()
            self.removeFromParent()
        }
    }
    
}

extension SwitchCityVC: MYTableViewIndexDataSource, MYTableViewIndexDelegate {
    func indexItems(for tableViewIndex: MYTableViewIndex) -> [UIView] {
        if self.viewModel.groupedCities.count == 0 {
            return [UIView]()
        }
        var indexes = [UIView]()
        //        let locationItem = StringItem(text: "定位")
        //        locationItem.font = .xMedium(12)
        //        locationItem.tintColor = .xDFA450
        //        indexes.append(locationItem)
        var allKeys = self.viewModel.groupedCities.keys.sorted()
        if self.pageViewType == .culturalActivities {
            var tempAllKyes = [String]()
            tempAllKyes.append("#")
            tempAllKyes.append(contentsOf: allKeys)
            allKeys = tempAllKyes
        }
        allKeys.forEach { (text) in
            let item = MYStringItem(text: text)
            item.font = .xMedium(12)
            item.tintColor = .black
            indexes.append(item)
        }
        return indexes
    }

    func tableViewIndex(_ tableViewIndex: MYTableViewIndex, didSelect item: UIView, at index: Int) -> Bool {
        let indexPath = IndexPath(row: 0, section: index)
        tableViewIndex.items.forEach { (view) in
            view.tintColor = .black
        }
        //        item.tintColor = .xDFA450
        self.cityTableView.scrollToRow(at: indexPath, at: .top, animated: true)
        return true
    }


}

extension SwitchCityVC: UITextFieldDelegate {

    func textFieldShouldBeginEditing(_ textField: UITextField) -> Bool {
        UIView.animate(withDuration: 0.25) {
            textField.borderColor = .x046626
        }
        return true
    }

    func textFieldShouldEndEditing(_ textField: UITextField) -> Bool {
        UIView.animate(withDuration: 0.25) {
            textField.borderColor = .xC8C8C8
        }
        return true
    }

    func textField(_ textField: UITextField, shouldChangeCharactersIn range: NSRange, replacementString string: String) -> Bool {
        let target = NSString(string: textField.text ?? "").replacingCharacters(in: range, with: string)
        self.fieldRightButton.isSelected = target.count > 0
        DispatchQueue.main.asyncAfter(deadline: .now() + .milliseconds(5)) {
            self.searchTableView.reloadData()
            if target.count > 0 {
                if self.searchTableView.alpha == 0 {
                    UIView.animate(withDuration: 0.25) {
                        self.searchTableView.alpha = 1
                    }
                }
            } else {
                if self.searchTableView.alpha == 1 {
                    UIView.animate(withDuration: 0.25) {
                        self.searchTableView.alpha = 0
                    }
                }
            }
        }
        return true
    }

}

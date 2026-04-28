//
//  SIGoodsDetailNearbyStoresView.swift
//  SISYPHE
//
//  Created by blank on 2024/10/18.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//
import class SiSYPHEBase.BaseCell
import let SiSYPHEBase.QHeightScreen
import SiSYPHEUIKit
import UIKit

class SIGoodsDetailNearbyStoresView: SIActionSheetView, UITableViewDelegate, UITableViewDataSource {
    
    var infoModel: [LifeNearStoreModel] = [] {
        didSet {
            tableView.reloadData()
        }
    }
    
    var spuCode = ""
    
    var spuType = 1
    
    override func viewLayout() {
        contentHeight = QHeightScreen * 0.6
        
        let navigationBar = SITopNavigationView()
        navigationBar.title = "附近门店"
        navigationBar.backgroundColor = .clear
        let right = UIButton(type: .custom)
        right.setImage(UIImage.kitIcon(.close_regular), for: .normal)
        
        // 添加右侧按钮
        navigationBar.addRightButton(barButton: right) { [weak self] in
            self?.dismiss()
        }
        
        contentView.addSubview(navigationBar)
        navigationBar.snp.makeConstraints { make in
            make.top.left.right.equalToSuperview()
            make.height.equalTo(SINavigationBar.height)
        }
        
        contentView.backgroundColor = .color_background_gray_1
        
        contentView.addSubview(tableView)
        tableView.snp.makeConstraints { make in
            make.left.right.bottom.equalToSuperview()
            make.top.equalTo(navigationBar.snp.bottom)
        }
    }
    
    override func dismissCompletion() {
        self.removeFromSuperview()
    }
    
    // MARK: - Lazy
    
    private lazy var tableView = UITableView(frame: .zero, style: .plain).then { tableView in
        tableView.delegate = self
        tableView.dataSource = self
        tableView.separatorStyle = .none
        tableView.showsVerticalScrollIndicator = false
        tableView.contentInsetAdjustmentBehavior = .never
        tableView.si.tableViewDefault()
        tableView.backgroundColor = .color_background_gray_1
        tableView.register(cellWithClass: SIGoodsDetailNearbyStoresCell.self)
        
        if #available(iOS 15.0, *) {
            tableView.sectionHeaderTopPadding = 0
        }
    }
    
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return infoModel.count
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withClass: SIGoodsDetailNearbyStoresCell.self, for: indexPath)
        cell.spuType = spuType
        cell.spuCode = spuCode
        cell.model = infoModel[indexPath.row]
        return cell
    }
    
    func tableView(_ tableView: UITableView, heightForRowAt indexPath: IndexPath) -> CGFloat {
        return SIGoodsDetailNearbyStoresCell.getCellHeight()
    }
}

class SIGoodsDetailNearbyStoresCell: BaseCell {
    class func getCellHeight() -> CGFloat {
        return 74.sfit
    }
    
    var spuType = 1
    
    var spuCode = ""
    
    var dismissBlock: (() -> Void)?
    
    override var model: Any? {
        didSet {
            if let stationModel = model as? Station {
                shopNameLabel.text = stationModel.showName
                shopAddressLabel.text = stationModel.distanceDesc
                if stationModel.stock {
                    positionButton.iconImageView.image = UIImage(named: "goods_position")
                    positionButton.titleLabel.text = spuType == 3 ? "店内文创位置" : "店内图书位置"
                    positionButton.titleLabel.textAlignment = .center
                } else {
                    positionButton.iconImageView.image = UIImage(named: "goods_no_stock")
                    positionButton.titleLabel.text = "暂无现货"
                    positionButton.titleLabel.textAlignment = .center
                }
            } else if let infoModel = model as? LifeNearStoreModel {
                var distance = ""
                if infoModel.distance < 1.0 {
                    distance = String(format: "%.1fm", infoModel.distance * 1000)
                } else {
                    distance = String(format: "%.1f", infoModel.distance) + "km"
                }
                shopNameLabel.text = infoModel.showName
                shopAddressLabel.text = infoModel.distance == 0.0 ? infoModel.addressDetail : "距您 \(distance) ·\(infoModel.addressDetail)"
                if infoModel.stock {
                    positionButton.iconImageView.image = UIImage(named: "goods_position")
                    positionButton.titleLabel.text = spuType == 3 ? "店内文创位置" : "店内图书位置"
                    positionButton.titleLabel.textAlignment = .center
                } else {
                    positionButton.iconImageView.image = UIImage(named: "goods_no_stock")
                    positionButton.titleLabel.text = "暂无现货"
                    positionButton.titleLabel.textAlignment = .center
                }
            }
        }
    }
    
    override func viewLayout() {
        super.viewLayout()
        contentView.addSubview(containerView)
        containerView.snp.makeConstraints { make in
            make.top.equalToSuperview()
            make.left.equalTo(SpacingMacro.spacing_xs)
            make.right.equalTo(-SpacingMacro.spacing_xs)
            make.bottom.equalTo(-SpacingMacro.spacing_xs)
        }
        containerView.si.cornerRadius = SpacingMacro.radius_s
        containerView.addSubviews([shopNameLabel, shopAddressLabel, positionButton, navigationButton])
        shopNameLabel.snp.makeConstraints { make in
            make.top.left.equalTo(SpacingMacro.spacing_s)
            make.right.lessThanOrEqualTo(positionButton.snp.left).offset(-SpacingMacro.spacing_s)
        }
        shopAddressLabel.snp.makeConstraints { make in
            make.left.equalTo(SpacingMacro.spacing_s)
            make.right.lessThanOrEqualTo(positionButton.snp.left).offset(-SpacingMacro.spacing_s)
            make.bottom.equalTo(-SpacingMacro.spacing_s)
        }
        shopAddressLabel.setContentCompressionResistancePriority(.defaultHigh, for: .horizontal)
        navigationButton.snp.makeConstraints { make in
            make.bottom.equalTo(shopAddressLabel)
            make.right.equalTo(-SpacingMacro.spacing_s)
            make.width.equalTo(ceil(24.sfit))
        }
        positionButton.snp.makeConstraints { make in
            make.width.equalTo(ceil(60.sfit))
            make.bottom.equalTo(shopAddressLabel)
            make.right.equalTo(navigationButton.snp.left).offset(-SpacingMacro.spacing_m)
        }
    }
    
    @objc private func positionAction() {
        if let stationModel = model as? Station {
            let model = MapPositionDTO()
            model.stationCode = stationModel.stationCode
            model.spuCode = spuCode
            // 跳转到店内找书界面，并且展示书籍信息
            FindBookViewController.gotoFindBookViewControllerWithBookInfo(posionModel: model, hideBookDetailBtn: true)
        } else if let infoModel = model as? LifeNearStoreModel, infoModel.stock {
            let model = MapPositionDTO()
            model.stationCode = infoModel.stationCode
            model.spuCode = spuCode
            // 跳转到店内找书界面，并且展示书籍信息
            FindBookViewController.gotoFindBookViewControllerWithBookInfo(posionModel: model, hideBookDetailBtn: true)
        }
        dismissBlock?()
    }
    
    @objc private func navigationAction() {
        if let stationModel = model as? Station {
            let infoModel = StoreInfoModel()
            infoModel.blatitude = stationModel.blatitude
            infoModel.blongitude = stationModel.blongitude
            infoModel.glatitude = stationModel.glatitude
            infoModel.glongitude = stationModel.glongitude
            infoModel.wlatitude = stationModel.wlatitude
            infoModel.wlongitude = stationModel.wlongitude
            infoModel.showName = stationModel.showName
            infoModel.addressDetail = stationModel.addressDetail
            let navigationModalView = NavigationModalView()
            navigationModalView.show(with: infoModel)
        } else if let infoModel = model as? LifeNearStoreModel {
            let navigationModalView = NavigationModalView()
            navigationModalView.show(with: infoModel.conversionStoreModel())
        }
        dismissBlock?()
    }
    
    private lazy var shopNameLabel: SILabel = {
        let label = SILabel.siLabel(UIFont.font_label_02_400(), textColor: .color_text_icon_black_1, text: "问闻书店（西西弗概念店）")
        return label
    }()
    
    private lazy var shopAddressLabel: SILabel = {
        let label = SILabel.siLabel(UIFont.font_label_03_400(), textColor: .color_text_icon_black_4, text: "距您 99km · 渝中区化龙桥翠湖天地A座6609")
        return label
    }()
    
    private lazy var positionButton: SIGoodsDetailLocationButton = {
        let button = SIGoodsDetailLocationButton()
        button.titleLabel.text = "店内图书位置"
        button.iconImageView.image = UIImage(named: "goods_position")
        button.button.addTarget(self, action: #selector(positionAction), for: .touchUpInside)
        button.setContentHuggingPriority(.required, for: .horizontal)
        
        return button
    }()
    
    private lazy var navigationButton: SIGoodsDetailLocationButton = {
        let button = SIGoodsDetailLocationButton()
        button.titleLabel.text = "导航"
        button.iconImageView.image = UIImage(named: "goods_navigation")
        button.button.addTarget(self, action: #selector(navigationAction), for: .touchUpInside)
        button.setContentHuggingPriority(.required, for: .horizontal)
        return button
    }()
    
    private lazy var containerView: UIView = {
        let view = UIView()
        view.backgroundColor = .white
        return view
    }()
}

class SIGoodsDetailLocationButton: UIView {
    override init(frame: CGRect) {
        super.init(frame: frame)
        backgroundColor = .clear
        addSubviews([titleLabel, iconImageView, button])
        iconImageView.snp.makeConstraints { make in
            make.top.equalToSuperview()
            make.centerX.equalTo(titleLabel.snp.centerX)
        }
        titleLabel.snp.makeConstraints { make in
            make.top.equalTo(iconImageView.snp.bottom).offset(SpacingMacro.spacing_xxxs)
            make.bottom.right.left.equalToSuperview()
        }
        button.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        //        titleLabel.setContentHuggingPriority(.defaultHigh, for: .horizontal)
        //        setContentHuggingPriority(.defaultHigh, for: .horizontal)
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    lazy var titleLabel: SILabel = {
        let label = SILabel.siLabel(.font_body_04_400(), textColor: .color_text_icon_black_4, text: "定位失败")
        label.setContentHuggingPriority(.defaultHigh, for: .horizontal)
        label.textAlignment = .center
        return label
    }()
    
    lazy var iconImageView: UIImageView = {
        let imageView = UIImageView()
        return imageView
    }()
    
    lazy var button: UIButton = {
        let button = UIButton()
        return button
    }()
}

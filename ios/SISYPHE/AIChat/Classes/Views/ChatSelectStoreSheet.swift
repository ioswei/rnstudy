//
//  ChatSelectStoreSheet.swift
//  SISYPHE
//
//  Created by blank on 2024/11/25.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//
import class SiSYPHEBase.BaseCell
import let SiSYPHEBase.QWidthScreen
import let SiSYPHEBase.QHeightScreen
import SiSYPHEUIKit
import SiSYPHEUrlRoutes
import UIKit

class ChatSelectStoreSheet: SIActionSheetView, UITableViewDelegate, UITableViewDataSource {
    
    /// 站点信息
    private var statios: [ChatAppSreamPayloadInfoStatioModel] = [] {
        didSet {
            tableView.si.reloadData(.empty)
        }
    }
    
    var spuCode = ""
    var provinceAddressName = ""
    var cityAddressName = ""
    var glatitude:Double = 0.0
    var glongitude:Double = 0.0
    var spuType: Int = 1
    var dismissBlock: (() -> Void)?

    override func viewLayout() {
        contentHeight = QHeightScreen * 0.6
        
        let navigationBar = SITopNavigationView()
        navigationBar.title = "更多门店"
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
        dismissBlock?()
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
        tableView.register(cellWithClass: ChatOnlineShoppingCell.self)
        if #available(iOS 15.0, *) {
            tableView.sectionHeaderTopPadding = 0
        }
    }
    
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return statios.count
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        if let model = statios[indexPath.row].stationInfo {
            if model.isOnlineStation {
                let cell = tableView.dequeueReusableCell(withClass: ChatOnlineShoppingCell.self, for: indexPath)
                cell.model = model
                cell.spuCode = spuCode
                cell.spuType = spuType
                cell.dismissBlock = { [weak self] in
                    self?.dismiss()
                }
                return cell
            }
            let cell = tableView.dequeueReusableCell(withClass: SIGoodsDetailNearbyStoresCell.self, for: indexPath)
            cell.spuCode = spuCode
            cell.model = model
            cell.dismissBlock = { [weak self] in
                self?.dismiss()
            }
            return cell
        }
        let cell = tableView.dequeueReusableCell(withClass: SIGoodsDetailNearbyStoresCell.self, for: indexPath)
        cell.spuCode = spuCode
        cell.dismissBlock = { [weak self] in
            self?.dismiss()
        }
        return cell
    }
    
    func tableView(_ tableView: UITableView, heightForRowAt indexPath: IndexPath) -> CGFloat {
        guard let model = statios[indexPath.row].stationInfo else { return CGFloat.leastNonzeroMagnitude }
        if model.isOnlineStation {
            return ChatOnlineShoppingCell.getCellHeight()
        }
        return SIGoodsDetailNearbyStoresCell.getCellHeight()
    }
    
    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        guard let model = statios[indexPath.row].stationInfo else { return }
        if model.isOnlineStation {
            self.dismiss()
            routeToURL(SiSYPHEURLPathMap.routeNewGoodsDetail.rawValue, ["spuType": spuType, "spuCode": spuCode])
        }
    }
    
    func showWithData(_ statios: [ChatAppSreamPayloadInfoStatioModel]) {
        self.statios = statios
        guard let keyWindow = UIWindow.key
        else {
            show()
            return
        }
        show(keyWindow)
    }
}

class ChatOnlineShoppingCell: BaseCell {
    class func getCellHeight() -> CGFloat {
        return 74.sfit
    }
    
    var spuCode = ""
    var spuType: Int = 1
    
    var dismissBlock: (() -> Void)?

    override var model: Any? {
        didSet {
            if let model = model as? Station {
                titleLabel.text = model.showName
                subTitleLabel.text = model.addressDetail
                outStockLabel.isHidden = model.stock
                outStockImageView.isHidden = model.stock
            }
        }
    }
    
    override func viewLayout() {
        super.viewLayout()
        let layer = CAGradientLayer()
        layer.colors = [
            UIColor(red: 0.913, green: 0.987, blue: 0.939, alpha: 1).cgColor,
            UIColor(red: 1, green: 1, blue: 1, alpha: 1).cgColor
        ]
        layer.locations = [0, 1]
        layer.startPoint = CGPoint(x: 0.25, y: 0.5)
        layer.endPoint = CGPoint(x: 0.75, y: 0.5)
        layer.frame = CGRect(x: 0, y: 0, width: QWidthScreen - SpacingMacro.spacing_xs*2 , height: ChatOnlineShoppingCell.getCellHeight()-SpacingMacro.spacing_xs)
        containerView.layer.addSublayer(layer)
        
        contentView.addSubview(containerView)
        containerView.snp.makeConstraints { make in
            make.top.equalToSuperview()
            make.left.equalTo(SpacingMacro.spacing_xs)
            make.right.equalTo(-SpacingMacro.spacing_xs)
            make.bottom.equalTo(-SpacingMacro.spacing_xs)
        }
        containerView.si.cornerRadius = SpacingMacro.radius_s
        containerView.addSubviews([titleLabel, subTitleLabel, viewDetailsButton, outStockLabel, outStockImageView])
        titleLabel.snp.makeConstraints { make in
            make.top.left.equalTo(SpacingMacro.spacing_s)
        }
        subTitleLabel.snp.makeConstraints { make in
            make.left.equalTo(SpacingMacro.spacing_s)
            make.bottom.equalTo(-SpacingMacro.spacing_s)
        }
        viewDetailsButton.snp.makeConstraints { make in
            make.centerY.equalToSuperview()
            make.right.equalTo(-SpacingMacro.spacing_s)
        }
        outStockLabel.snp.makeConstraints { make in
            make.right.top.equalToSuperview()
            make.height.equalTo(18.sfit)
            make.width.equalTo(48.sfit)
        }
        outStockImageView.snp.makeConstraints { make in
            make.right.equalTo(outStockLabel.snp.left)
            make.top.equalToSuperview()
            make.size.equalTo(CGSize(width: 4, height: 4).sfit)
        }
    }
    
    @objc private func viewDetailsAction() {
        dismissBlock?()
        routeToURL(SiSYPHEURLPathMap.routeNewGoodsDetail.rawValue, ["spuType": spuType, "spuCode": spuCode])
    }
    
    private lazy var titleLabel: SILabel = {
        let label = SILabel.siLabel(UIFont.font_label_02_400(), textColor: .color_text_icon_black_1, text: "西西弗线上商城")
        return label
    }()
    
    private lazy var subTitleLabel: SILabel = {
        let label = SILabel.siLabel(UIFont.font_label_03_400(), textColor: .color_text_icon_black_4, text: "随时随地买好书")
        return label
    }()
    
    private lazy var viewDetailsButton: SITextButton = {
        let button = SITextButton(size: .M)
        button.setTitle("查看详情", .normal)
        button.setImage(UIImage.kitIcon(.chevron_right).scaled(toWidth: 16.sfit)?.withTintColor(.color_text_icon_black_3) ?? UIImage.kitIcon(.chevron_right).withTintColor(.color_text_icon_black_3), .normal, .center)
        button.setColor(.color_text_icon_black_3, .normal)
        button.addTarget(self, action: #selector(viewDetailsAction), for: .touchUpInside)
        return button
    }()
    
    private lazy var outStockImageView: UIImageView = {
        let imageView = UIImageView(image: UIImage(named: "chat_out_of_stock"))
        return imageView
    }()
    
    private lazy var outStockLabel: UILabel = {
        let label = UILabel()
        label.textColor = .color_text_icon_black_3
        label.font = .font_label_05_400()
        label.backgroundColor = .color_background_gray_3
        label.textAlignment = .center
        label.text = "暂无现货"
        return label
    }()
    
    private lazy var containerView: UIView = {
        let view = UIView()
        view.backgroundColor = .white
        return view
    }()
}

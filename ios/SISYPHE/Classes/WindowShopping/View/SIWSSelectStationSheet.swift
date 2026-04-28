//
//  SIWSSelectStationSheet.swift
//  SISYPHE
//
//  Created by yh on 2025/4/18.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QWidthScreen
import let SiSYPHEBase.QHeightBottom
import class SiSYPHEBase.BaseCell
import SiSYPHEUIKit

class SIWSSelectStationSheet: QModalView {
    
    public var current: Station?
    
    /// 顶部显示的智能推荐坐标点
    private var topStation: Station?

    /// 是否为智能选择
    private var intelligentRecom: Bool = true
    
    public var stations: [Station]?  {
        didSet {
//            if let stations = stations {
//                if stations.filter({ $0.distance <= 10}).count == 0 {
//                    // 定位开，10公里以内无门店，取第一个线上商城
//                    topStation = stations.first
//                } else {
//                    if stations.count > 1 {
//                        topStation = stations[safe: 1]
//                    } else {
//                        topStation = stations.first
//                    }
//                }
//            }
            current = stations?.first
            topStation = stations?.first
            tableView.reloadData()
        }
    }
    
//    /// 是否为智能选择
//    public var intelligentRecom: Bool = true
    
    public var selectCompelet: ((Station) -> Void)?
    
    lazy var tableView: UITableView = UITableView(frame: .zero, style: .plain).then { tableView in
        tableView.dataSource = self
        tableView.delegate = self
        tableView.separatorStyle = .none
        tableView.contentInsetAdjustmentBehavior = .never
        tableView.backgroundColor = .color_line_gray_2
        if #available(iOS 15.0, *) {
            tableView.sectionHeaderTopPadding = 0
        }
        tableView.showsVerticalScrollIndicator = false
        tableView.contentInset = UIEdgeInsets(top: 0, left: 0, bottom: QHeightBottom, right: 0)
        tableView.register(cellWithClass: SIWSSelectStationSheetHeaderCell.self)
        tableView.register(cellWithClass: ChatSelectStationCell.self)
        tableView.register(cellWithClass: ChatSelectStationInterCell.self)
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        backgroundColor = .xBlack(0.5)
        backView.backgroundColor = .color_line_gray_2
        backViewHeight = 501.sfit
    }
    
    override func viewLayout() {
        super.viewLayout()
        
        backView.backgroundColor = .color_background_gray_1
        
        let navigationBar = SITopNavigationView()
        navigationBar.backgroundColor = .color_line_gray_2
        navigationBar.title = "选择门店"
        
        let coloseButton = UIButton(type: .custom)
        coloseButton.setImage(SIKitIcon(.close_regular).si.imageWithTintColor(color: .color_text_icon_black_1), for: .normal)
        
        // 添加右侧按钮
        navigationBar.addRightButton(barButton: coloseButton) {[weak self] in
            guard let `self` = self else { return }
            self.dismiss()
        }
        
        backView.addSubview(navigationBar)
        navigationBar.snp.makeConstraints { make in
            make.top.left.right.equalToSuperview()
            make.height.equalTo(SINavigationBar.height)
        }
        
        //        backView.addSubview(tableHeader)
        //        tableHeader.snp.makeConstraints { make in
        //            make.left.right.equalToSuperview()
        //            make.top.equalTo(navigationBar.snp.bottom)
        //            make.height.equalTo(60.sfit)
        //        }
        
        backView.addSubview(tableView)
        tableView.snp.makeConstraints { make in
            make.left.bottom.right.equalToSuperview()
            make.top.equalTo(navigationBar.snp.bottom)
        }
    }
    
//    class func show(_ current: Station, _ stations: [Station]?, _ intelligentRecom: Bool,selectCompelet: (((Station, Bool)) -> Void)?) {
//        let storeView = ChatSelectStationSheet()
//        storeView.selectCompelet = selectCompelet
//        storeView.current = current
//        storeView.stations = stations
//        storeView.intelligentRecom = intelligentRecom
//        storeView.linkPage = .normal
//        storeView.show()
//    }
    
}

extension SIWSSelectStationSheet: UITableViewDelegate, UITableViewDataSource {
    func numberOfSections(in tableView: UITableView) -> Int {
        return 2
    }
    
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        if let count = stations?.count, count > 0 {
            if section == 0 {
                return 1
            }
            return count
        }
        return 0
    }
    
    func tableView(_ tableView: UITableView, heightForRowAt indexPath: IndexPath) -> CGFloat {
        if indexPath.section == 0 {
            return UITableView.automaticDimension
        }
        return UITableView.automaticDimension
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        if indexPath.section == 0 {
            let cell = tableView.dequeueReusableCell(withClass: SIWSSelectStationSheetHeaderCell.self)
            if let topStation = topStation {
                cell.setupStation(topStation)
            }
            cell.selectedImgView.isHidden = !intelligentRecom
            return cell
        } else {
            let cell = tableView.dequeueReusableCell(withClass: ChatSelectStationCell.self)
            if let stations = stations, let station = stations[safe: indexPath.row] {
                cell.setupStation(station)
                if intelligentRecom {
                    cell.selectedImgView.isHidden = true
                } else {
                    cell.selectedImgView.isHidden = station.stationCode != current?.stationCode
                }
                cell.tagLabel.isHidden = true
//                cell.tagLabel.isHidden = indexPath.row != 0
                cell.update(isLast: indexPath.row == stations.count - 1, isFirst: indexPath.row == 0)
            }
            return cell
        }
    }
    
    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        if indexPath.section == 0 {
            intelligentRecom = true
            if let topStation = topStation {
                current = topStation
                tableView.reloadData()
                selectCompelet?((topStation))
                dismiss()
            }
        } else {
            intelligentRecom = false
            if let station = stations?[safe: indexPath.row] {
                current = station
                tableView.reloadData()
                selectCompelet?((station))
                dismiss()
            }
        }
    }
}

class SIWSSelectStationSheetHeaderCell: BaseCell {
    
    lazy var containerView: UIView = {
        let view = UIView()
        view.backgroundColor = .color_background_white
        view.cornerRadius = SpacingMacro.radius_m
        return view
    }()
    
    lazy var markImgView: UIImageView = {
        let imgView = UIImageView(image: UIImage(named: "icon_station_tag"))
        imgView.contentMode = .scaleAspectFill
        return imgView
    }()
    
    lazy var markTextImgView: UIImageView = {
        let imgView = UIImageView(image: UIImage(named: "icon_station_text"))
        imgView.contentMode = .scaleAspectFit
        return imgView
    }()
    
    lazy var staionNameLabel: PaddingLabel = {
        let label = PaddingLabel()
        label.textColor = .color_text_icon_brand_primary
        label.backgroundColor = .color_background_brand_primary_1
        label.font = .font_body_03_400()
        label.numberOfLines = 1
        label.textInsets = UIEdgeInsets(horizontal: SpacingMacro.spacing_xxs, vertical: 0)
        label.text = "问闻书店（西西弗总部概念店）"
        label.cornerRadius = 4.sfit
        label.setContentCompressionResistancePriority(.defaultLow, for: .horizontal)
        return label
    }()
    
    lazy var descLabel: SILabel = {
        let label = SILabel(text: "距您 9km · 渝中区化龙桥翠湖天地A座6609")
        label.textColor = .color_text_icon_black_4
        label.font = .font_body_03_400()
        label.numberOfLines = 0
        return label
    }()
    
    lazy var selectedImgView: UIImageView = {
        let imgView = UIImageView(image: SIKitIcon(.check_regular).si.imageWithTintColor(color: .color_text_icon_brand_primary))
        imgView.contentMode = .scaleAspectFill
        imgView.isHidden = true
        imgView.setContentHuggingPriority(.defaultHigh, for: .horizontal)
        return imgView
    }()
    
    override func viewLayout() {
        contentView.backgroundColor = .color_line_gray_2
        
        contentView.addSubview(containerView)
        containerView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets(top: 0, left: SpacingMacro.spacing_s, bottom: SpacingMacro.spacing_s, right: SpacingMacro.spacing_s))
        }
    
       
        containerView.addSubview(markImgView)
        containerView.addSubview(markTextImgView)
        containerView.addSubview(staionNameLabel)
        containerView.addSubview(descLabel)
        containerView.addSubview(selectedImgView)
        
        markImgView.snp.makeConstraints { make in
            make.centerY.equalTo(staionNameLabel)
            make.left.equalTo(SpacingMacro.spacing_s)
        }
        
        markTextImgView.snp.makeConstraints { make in
            make.left.equalTo(markImgView.snp.right).offset(SpacingMacro.spacing_xxxs)
            make.centerY.equalTo(staionNameLabel)
            make.height.equalTo(18.sfit)
            make.width.equalTo(48.sfit)
        }
        
        staionNameLabel.snp.makeConstraints { make in
            make.top.equalTo(SpacingMacro.spacing_s)
            make.left.equalTo(markTextImgView.snp.right).offset(SpacingMacro.spacing_xs)
            make.right.lessThanOrEqualTo(selectedImgView.snp.left).offset(-SpacingMacro.spacing_s)
            make.height.equalTo(UIFont.font_body_03_400().slineHeight)
        }
        
        descLabel.snp.makeConstraints { make in
            make.left.equalTo(SpacingMacro.spacing_s)
            make.top.equalTo(staionNameLabel.snp.bottom).offset(SpacingMacro.spacing_xxs)
            make.right.equalToSuperview().inset(48.sfit)
            make.bottom.equalTo(-SpacingMacro.spacing_s)
        }
        
        selectedImgView.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 20, height: 20).sfit)
            make.centerY.equalToSuperview()
            make.right.equalToSuperview().inset(SpacingMacro.spacing_s)
        }
    }
    
    public func setupStation(_ station: Station) {
        staionNameLabel.text = station.showName
        descLabel.text = station.distanceDesc
    }

}

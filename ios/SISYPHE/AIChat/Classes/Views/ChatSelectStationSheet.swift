//
//  ChatSelectStationSheet.swift
//  SISYPHE
//
//  Created by 张传海 on 2024/11/19.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QWidthScreen
import let SiSYPHEBase.QHeightBottom
import class SiSYPHEBase.BaseCell
import SiSYPHEUIKit

class ChatSelectStationSheet: QModalView {
    
    public var current: Station?
    
    /// 顶部显示的智能推荐坐标点
    private var topStation: Station?

    public var stations: [Station]?  {
        didSet {
            if let stations = stations {
                if stations.filter({ $0.distance <= 10}).count == 0 {
                    // 定位开，10公里以内无门店，取第一个线上商城
                    topStation = stations.first
                } else {
                    if stations.count > 1 {
                        topStation = stations[safe: 1]
                    } else {
                        topStation = stations.first
                    }
                }
            }
            tableView.reloadData()
        }
    }
    
    /// 是否为智能选择
    public var intelligentRecom: Bool = true
    
    public var selectCompelet: (((Station, Bool)) -> Void)?
    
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
        tableView.register(cellWithClass: ChatSelectStationSheetHeaderCell.self)
        tableView.register(cellWithClass: ChatSelectStationCell.self)
        tableView.register(cellWithClass: ChatSelectStationInterCell.self)
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        backgroundColor = .xBlack(0.5)
        backView.backgroundColor = .color_line_gray_2
        backViewHeight = QHeightScreen - 124.sfit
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
    
    class func show(_ current: Station, _ stations: [Station]?, _ intelligentRecom: Bool,selectCompelet: (((Station, Bool)) -> Void)?) {
        let storeView = ChatSelectStationSheet()
        storeView.selectCompelet = selectCompelet
        storeView.current = current
        storeView.stations = stations
        storeView.intelligentRecom = intelligentRecom
        storeView.linkPage = .normal
        storeView.show()
    }
    
}

extension ChatSelectStationSheet: UITableViewDelegate, UITableViewDataSource {
    func numberOfSections(in tableView: UITableView) -> Int {
        return 3
    }
    
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        if let count = stations?.count, count > 0 {
            if section == 0 || section == 1 {
                return 1
            }
            return  count - 1
        }
        return 0
    }
    
    func tableView(_ tableView: UITableView, heightForRowAt indexPath: IndexPath) -> CGFloat {
        if indexPath.section == 0 {
            return 86.sfit + SpacingMacro.spacing_s
        } else if indexPath.section == 1 {
            return 44.sfit
        }
        return UITableView.automaticDimension
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        if indexPath.section == 0 {
            let cell = tableView.dequeueReusableCell(withClass: ChatSelectStationSheetHeaderCell.self)
            cell.staionNameLabel.text = topStation?.showName ?? "西西弗线上商城"
            cell.selectedImgView.isHidden = !intelligentRecom
            return cell
        } else if indexPath.section == 1 {
            let cell = tableView.dequeueReusableCell(withClass: ChatSelectStationInterCell.self)
            if let station = stations?[safe: indexPath.row] {
                cell.setupStation(station)
                if intelligentRecom {
                    cell.selectedImgView.isHidden = true
                } else {
                    cell.selectedImgView.isHidden = station.stationCode != current?.stationCode
                }
            }
            return cell
        } else {
            let cell = tableView.dequeueReusableCell(withClass: ChatSelectStationCell.self)
            if let stations = stations, let station = stations[safe: indexPath.row + 1] {
                cell.setupStation(station)
                if intelligentRecom {
                    cell.selectedImgView.isHidden = true
                } else {
                    cell.selectedImgView.isHidden = station.stationCode != current?.stationCode
                }
                cell.tagLabel.isHidden = true
//                cell.tagLabel.isHidden = indexPath.row != 0
                cell.update(isLast: indexPath.row == stations.count - 2, isFirst: false)
            }
            return cell
        }
    }
    
    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        if indexPath.section == 0 {
            if let topStation = topStation {
                intelligentRecom = true
                tableView.reloadData()
                selectCompelet?((topStation, intelligentRecom))
                dismiss()
            }
        } else if indexPath.section == 1 {
            if let station = stations?.first {
                current = station
                intelligentRecom = false
                tableView.reloadData()
                selectCompelet?((station, intelligentRecom))
                dismiss()
            }
        } else {
            if let station = stations?[safe: indexPath.row + 1] {
                current = station
                intelligentRecom = false
                tableView.reloadData()
                selectCompelet?((station, intelligentRecom))
                dismiss()
            }
        }
    }
}

class ChatSelectStationCell: BaseCell {
    
    lazy var nameLabel: UILabel = {
        let label = UILabel(text: "问闻书店（西西弗总部概念店）")
        label.textColor = .color_text_icon_black_1
        label.font = .font_label_02_400()
        label.setContentHuggingPriority(.defaultLow, for: .vertical)
        label.setContentCompressionResistancePriority(.defaultHigh, for: .vertical)
        return label
    }()
    
    lazy var descLabel: SILabel = {
        let label = SILabel()
        label.textColor = .color_text_icon_black_4
        label.font = .font_label_03_400()
        label.numberOfLines = 0
        label.setContentHuggingPriority(.required, for: .vertical)
        return label
    }()
    
    lazy var tagLabel: UILabel = {
        let label = UILabel(text: "距您最近")
        label.textAlignment = .center
        label.textColor = .color_text_icon_brand_primary
        label.font = .font_label_05_400()
        label.backgroundColor = .color_background_brand_primary_1
        label.cornerRadius = SpacingMacro.radius_xs
        return label
    }()
    
    lazy var selectedImgView: UIImageView = {
        let imgView = UIImageView(image: SIKitIcon(.check_regular).si.imageWithTintColor(color: .color_text_icon_brand_primary))
        imgView.contentMode = .scaleAspectFill
        imgView.isHidden = true
        return imgView
    }()
    
    lazy var containerView: UIView = {
        let view = UIView()
        view.backgroundColor = .color_background_white
        return view
    }()
    
    override func viewLayout() {
        contentView.backgroundColor = .color_line_gray_2
        
        contentView.addSubview(containerView)
        containerView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets(top: 0, left: ceil(SpacingMacro.spacing_s), bottom: 0, right: ceil(SpacingMacro.spacing_s)))
        }
        
        containerView.addSubviews([nameLabel, descLabel, tagLabel, selectedImgView])
        nameLabel.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(ceil(SpacingMacro.spacing_s))
            make.top.equalToSuperview().offset(SpacingMacro.spacing_m)
            make.height.equalTo(UIFont.font_label_02_400().slineHeight)
            make.right.lessThanOrEqualToSuperview().inset(52.sfit)
        }
        
        tagLabel.snp.makeConstraints { make in
            make.left.equalTo(nameLabel.snp.right).offset(SpacingMacro.spacing_xxs)
            make.centerY.equalTo(nameLabel)
            make.size.equalTo(CGSize(width: 48, height: 18).sfit)
        }
        
        descLabel.snp.makeConstraints { make in
            make.left.equalTo(nameLabel)
            make.top.equalTo(nameLabel.snp.bottom).offset(SpacingMacro.spacing_xxs)
            make.right.equalToSuperview().inset(ceil(SpacingMacro.spacing_s))
        }
        
        selectedImgView.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 20, height: 20).sfit)
            make.centerY.equalToSuperview()
            make.right.equalToSuperview().inset(SpacingMacro.spacing_s)
        }
        
    }
    
    override func bind() {
        
    }
    
    private var station: Station?
    public func setupStation(_ station: Station) {
        self.station = station
        nameLabel.text = station.showName
        descLabel.text = station.distanceDesc
//        let paragraphStyle = NSMutableParagraphStyle()
//        paragraphStyle.lineBreakMode = .byWordWrapping
//        paragraphStyle.minimumLineHeight = UIFont.font_label_03_400().slineHeight
//        paragraphStyle.maximumLineHeight = UIFont.font_label_03_400().slineHeight
//        paragraphStyle.lineHeightMultiple = 0
//        descLabel.attributedText = NSMutableAttributedString(string: station.distanceDesc, attributes: [NSAttributedString.Key.paragraphStyle: paragraphStyle])
    }
    
    public func update(isLast: Bool, isFirst: Bool) {
        let top = isFirst ? SpacingMacro.spacing_s : SpacingMacro.spacing_m
        let bottom = isLast ? SpacingMacro.spacing_s : 0
        nameLabel.snp.remakeConstraints { make in
            make.left.equalToSuperview().offset(SpacingMacro.spacing_s)
            make.top.equalToSuperview().offset(top)
            make.height.equalTo(UIFont.font_label_02_400().slineHeight)
            make.right.lessThanOrEqualToSuperview().inset(52.sfit)
        }
        let paragraphStyle = NSMutableParagraphStyle()
        paragraphStyle.minimumLineHeight = UIFont.font_label_03_400().slineHeight
        paragraphStyle.maximumLineHeight = UIFont.font_label_03_400().slineHeight
        paragraphStyle.lineHeightMultiple = 0
        let attributedString = NSMutableAttributedString(string: station?.distanceDesc ?? "", attributes: [NSAttributedString.Key.paragraphStyle: paragraphStyle])
    
        let size = CGSize(width: QWidthScreen - ceil(SpacingMacro.spacing_s) * 4.0, height: .greatestFiniteMagnitude)
        let options: NSStringDrawingOptions = [.usesLineFragmentOrigin, .usesFontLeading]
        let rect = attributedString.boundingRect(with: size, options: options, context: nil)
        let height = UIFont.font_label_02_400().slineHeight + top + bottom + ceil(rect.height) + SpacingMacro.spacing_xxs
        containerView.snp.remakeConstraints { make in
            make.edges.equalTo(UIEdgeInsets(top: 0, left: SpacingMacro.spacing_s, bottom: 0, right: SpacingMacro.spacing_s))
            make.height.equalTo(height)
        }
        if isLast && !isFirst {
            // 最后一行
            let maskPath = UIBezierPath(
                roundedRect: CGRect(x: 0, y: 0, width: QWidthScreen - SpacingMacro.spacing_s*2, height: height),
                byRoundingCorners: [.bottomLeft, .bottomRight],
                cornerRadii: CGSize(width: SpacingMacro.radius_m, height: SpacingMacro.radius_m))

            let shape = CAShapeLayer()
            shape.path = maskPath.cgPath
            containerView.layer.mask = shape
            return
        } else if !isLast && !isFirst {
            // 中间
            containerView.layer.mask = nil
        }  else if isLast && isFirst {
            // 只有一行
            containerView.layer.cornerRadius = SpacingMacro.radius_m
        } else {
            // 第一行
            let maskPath = UIBezierPath(
                roundedRect: CGRect(x: 0, y: 0, width: QWidthScreen - SpacingMacro.spacing_s*2, height: height),
                byRoundingCorners: [.topLeft, .topRight],
                cornerRadii: CGSize(width: SpacingMacro.radius_m, height: SpacingMacro.radius_m))

            let shape = CAShapeLayer()
            shape.path = maskPath.cgPath
            containerView.layer.mask = shape
        }
    }
}

class ChatSelectStationInterCell: BaseCell {
    
    lazy var nameLabel: UILabel = {
        let label = UILabel(text: "西西弗线上商城")
        label.textColor = .color_text_icon_black_1
        label.font = .font_label_02_400()
        return label
    }()
    
    lazy var selectedImgView: UIImageView = {
        let imgView = UIImageView(image: SIKitIcon(.check_regular).si.imageWithTintColor(color: .color_text_icon_brand_primary))
        imgView.contentMode = .scaleAspectFill
        imgView.isHidden = true
        return imgView
    }()
    
    lazy var bottomLine: UIView = {
        let line = UIView()
        line.backgroundColor = .color_line_gray_2
        return line
    }()
    
    lazy var containerView: UIView = {
        let view = UIView()
        view.backgroundColor = .color_background_white
        return view
    }()
    
    override func viewLayout() {
        contentView.backgroundColor = .color_line_gray_2
        
        contentView.addSubview(containerView)
        containerView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets(top: 0, left: SpacingMacro.spacing_s, bottom: 0, right: SpacingMacro.spacing_s))
        }
        
        containerView.addSubviews([nameLabel, selectedImgView, bottomLine])
        nameLabel.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(SpacingMacro.spacing_s)
            make.height.equalTo(UIFont.font_label_02_400().slineHeight)
            make.right.lessThanOrEqualToSuperview().inset(36.sfit)
            make.top.equalTo(SpacingMacro.spacing_s)
            //            make.centerY.equalToSuperview().offset(-2.sfit)
        }
        
        selectedImgView.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 20, height: 20).sfit)
            make.centerY.equalTo(nameLabel)
            make.right.equalToSuperview().inset(SpacingMacro.spacing_m)
        }
        
        bottomLine.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(SpacingMacro.spacing_s)
            make.right.equalToSuperview().inset(SpacingMacro.spacing_s)
            make.height.equalTo(1)
            make.bottom.equalToSuperview()
        }
                
        let maskPath = UIBezierPath(
            roundedRect: CGRect(x: 0, y: 0, width: QWidthScreen - SpacingMacro.spacing_s*2, height: 44.sfit),
            byRoundingCorners: [.topLeft, .topRight],
            cornerRadii: CGSize(width: SpacingMacro.radius_m, height: SpacingMacro.radius_m))

        let shape = CAShapeLayer()
        shape.path = maskPath.cgPath
        containerView.layer.mask = shape
        
    }
    
    override func bind() {
        
    }
    
    public func setupStation(_ station: Station) {
        nameLabel.text = station.showName
    }
    
}

class ChatSelectStationSheetHeaderCell: BaseCell {
    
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
    
    lazy var tagLabel: SILabel = {
        let label = SILabel(text: "小西会识别附近门店，有店时优先推荐店内好书，若无门店则推荐线上商城，让你随时畅享阅读")
        label.textColor = .color_text_icon_black_4
        label.font = .font_body_03_400()
        label.numberOfLines = 2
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
        containerView.addSubview(staionNameLabel)
        markImgView.snp.makeConstraints { make in
            make.centerY.equalTo(staionNameLabel)
            make.left.equalTo(SpacingMacro.spacing_s)
        }
        
        containerView.addSubview(markTextImgView)
        markTextImgView.snp.makeConstraints { make in
            make.left.equalTo(markImgView.snp.right).offset(SpacingMacro.spacing_xxxs)
            make.centerY.equalTo(staionNameLabel)
            make.height.equalTo(18.sfit)
            make.width.equalTo(48.sfit)
        }
        
        containerView.addSubview(selectedImgView)
        staionNameLabel.snp.makeConstraints { make in
            make.top.equalTo(SpacingMacro.spacing_s)
            make.left.equalTo(markTextImgView.snp.right).offset(SpacingMacro.spacing_xs)
            make.right.lessThanOrEqualTo(selectedImgView.snp.left).offset(-SpacingMacro.spacing_s)
            make.height.equalTo(UIFont.font_body_03_400().slineHeight)
        }
        
        containerView.addSubview(tagLabel)
        tagLabel.snp.makeConstraints { make in
            make.top.equalTo(staionNameLabel.snp.bottom).offset(4.sfit)
            make.left.equalToSuperview().offset(SpacingMacro.spacing_s)
            make.right.lessThanOrEqualTo(selectedImgView.snp.left).offset(-SpacingMacro.spacing_s)
        }
        
        selectedImgView.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 20, height: 20).sfit)
            make.centerY.equalToSuperview()
            make.right.equalToSuperview().inset(SpacingMacro.spacing_s)
        }
    }
}

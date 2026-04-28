//
//  SIHWCalendarCollectionCell.swift
//  SISYPHE
//
//  Created by 张传海 on 2024/6/12.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
// 日历cell

import UIKit
import SiSYPHEBase
import SiSYPHEUIKit

class SIHWCalendarCollectionCell: BaseCollectionCell {
    
    /// 日期
    lazy var dateLabel = SILabel().then { label in
        label.textColor = .color_text_icon_black_1
        label.font = .font_label_02_500()
        label.textAlignment = .center
    }
    
    lazy var mainView = SIHWCalendarCCellThingItem().then { view in
        view.isUserInteractionEnabled = false
    }
    
    /// 底部分割线
    lazy var bottomLine = UIView().then { view in
        view.backgroundColor = .color_line_gray_2
    }
    
    /// 选中日期的背景颜色
    lazy var selectedBg = UIView().then { view in
        view.backgroundColor = .color_background_brand_primary_6
        view.cornerRadius = 14.sfit
        view.isHidden = true
    }
    
    //MARK: - super funcs
    override func mounted() {
        
    }
    
    override func viewLayout() {
        contentView.addSubviews([selectedBg, mainView, dateLabel])
        dateLabel.snp.makeConstraints { make in
            make.centerX.top.equalToSuperview()
            make.height.equalTo(28.sfit)
        }
        
        contentView.insertSubview(selectedBg, belowSubview: dateLabel)
        selectedBg.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 28.sfit, height: 28.sfit))
            make.center.equalTo(dateLabel)
        }
        
        mainView.snp.makeConstraints { make in
            make.top.equalTo(dateLabel.snp.bottom).offset(SpacingMacro.spacing_xxs)
            make.size.equalTo(SIHWCalendarCCellThingItem.itemSize())
        }
        
    }
    
    override func bind() {
        
    }
    
    func addBottomLine() {
        addSubview(bottomLine)
        bottomLine.snp.makeConstraints { make in
            make.right.equalToSuperview().offset(2.5.sfit)
            make.height.equalTo(1)
            make.top.equalTo(self.snp.bottom).offset(0.5 + SpacingMacro.spacing_xs)
            make.width.equalTo(QWidthScreen - 27.sfit - SpacingMacro.spacing_m * 2.0)
        }
    }
    
    func removeBottomLine() {
        bottomLine.removeFromSuperview()
    }
    
    public func setDate(_ date: String) {
        dateLabel.text = date
    }
    
    /// 设置重磅数据
    /// - Parameter model: 重磅
    public func setModel(_ model: SIHWCalendarListItemModel?) {
        self.model = model
        mainView.titleLabel.text = ""
        mainView.isHidden = true
        if let item = model {
            mainView.isHidden = false
            mainView.updateModel(item)
        }
        
    }
    
    /// 是否选中当前日期
    /// - Parameter selected: 是否选中
    public func setSelectedDate(_ selected: Bool) {
        selectedBg.isHidden = !selected
        dateLabel.textColor = selected ? .color_text_icon_white_1 : dateLabel.text == "今" ? .x046626 : .color_text_icon_black_1
    }
    
    //MAKR: - class funcs
    class func cellSize() -> CGSize {
        let height = SIHWCalendarCCellThingItem.itemSize().height + SpacingMacro.spacing_xxs + 28.sfit
        return CGSize(width: SIHWCalendarCCellThingItem.itemSize().width, height: height)
    }
}

//MAKR: - 事件显示
class SIHWCalendarCCellThingItem: UIView {
    
    var model: SIHWCalendarListItemModel?
    
    /// 标题
    lazy var titleLabel = SILabel().then { label in
        label.textColor = .color_text_icon_white_1
        label.font = .font_label_05_500()
        label.textAlignment = .center
        label.numberOfLines = 2
    }
    
    /// 数量
    lazy var numLabel = PaddingLabel().then { label in
        label.textColor = .color_text_icon_white_1
        label.font = .font_label_05_500()
        label.textAlignment = .center
        label.si.boderColor(.white, boderWidth: 1)
        label.cornerRadius = 8.sfit
        label.isHidden = true
        label.backgroundColor = .color_background_brand_primary_6
        label.textInsets = UIEdgeInsets(top: 0, left: 4, bottom: 0, right: 4)
    }
    
    lazy var mainView = UIView().then { view in
        view.backgroundColor = .color_background_brand_primary_6
        view.cornerRadius = SpacingMacro.radius_s
    }
    
    //MARK: - super funcs
    override init(frame: CGRect) {
        super.init(frame: frame)
        
        viewLayout()
        bind()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func viewLayout() {
        snp.makeConstraints { make in
            make.size.equalTo(SIHWCalendarCCellThingItem.itemSize())
        }
        
        addSubview(mainView)
        mainView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets.zero)
        }
        
        addSubview(titleLabel)
        titleLabel.snp.makeConstraints { make in
            make.center.equalToSuperview()
        }
        
        addSubview(numLabel)
        numLabel.snp.makeConstraints { make in
            make.height.equalTo(16.sfit)
            make.right.equalToSuperview().offset(8.sfit)
            make.top.equalToSuperview().offset(-8.sfit)
        }
        
    }
    
    func bind() {
        
    }
    
    func updateModel(_ model: SIHWCalendarListItemModel) {
        self.model = model
        setupTitle(model.releaseTag)
        numLabel.isHidden = model.countNum < 2
        numLabel.text = "\(model.countNum)"
    }
    
    func setupTitle(_ title: String) {
        switch title.count {
        case 4:
            titleLabel.text = "\(title.slicing(from: 0, length:2) ?? "")\n\(title.slicing(from: 2, length: 2) ?? "")"
        case 5, 6:
            titleLabel.text = "\(title.slicing(from: 0, length: 3) ?? "")\n\(title.slicing(from: 3, length: title.count - 3) ?? "")"
        default:
            titleLabel.text = title
        }
        titleLabel.textAlignment = .center
    }
    
    //MAKR: - class funcs
    /// 事件大小
    class func itemSize() -> CGSize {
        return CGSize(width: 38.sfit, height: 36.sfit)
    }
}

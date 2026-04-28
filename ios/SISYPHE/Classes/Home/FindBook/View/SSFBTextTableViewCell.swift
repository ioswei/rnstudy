//
//  SSFBTextTableViewCell.swift
//  SISYPHE
//
//  Created by 张传海 on 2022/12/23.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import UIKit


/// 门店列表cell 类型: 当前定位城市 需要现实距离 / 其他城市门店只显示名称
enum shopCellType {
    case current, other
}

class SSFBTextTableViewCell: UITableViewCell {

    public lazy var mainView = UIView().then { view in
    }
    
    /// 门店名称
    lazy var titleLbl = UILabel().then { label in
        label.text = "北京五棵松店"
        label.textColor = .black
        label.font = .xRegular(14)
        label.setContentCompressionResistancePriority(.defaultLow, for: .horizontal)
    }
    
    /// 距离最近的标签
    lazy var nearTipLbl = UILabel().then { label in
        label.text = "距离最近"
        label.textColor = .x046626
        label.font = .xRegular(9)
        label.textAlignment = .center
        label.setContentCompressionResistancePriority(.required, for: .horizontal)
    }
    
    lazy var nearTipContentView = UIView().then { view in
        view.si.viewRadius(1)
        view.si.boderColor(.x046626, boderWidth: 0.6)
    }
    
    /// 距离
    lazy var distanceLbl = UILabel().then { label in
        label.text = "7.4km"
        label.textColor = .x999999
        label.font = .xRegular(13)
        label.textAlignment = .right
        label.setContentCompressionResistancePriority(.required, for: .horizontal)
    }
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
//        backgroundColor = .clear
//        contentView.backgroundColor = .clear
        selectionStyle = .none
        layoutUI()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func layoutUI() {
        contentView.addSubview(mainView)
        mainView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets(top: 0, left: 0, bottom: 0, right: 0))
        }
        
        mainView.addSubviews([titleLbl,nearTipLbl,distanceLbl])
        
        distanceLbl.snp.makeConstraints { make in
            make.centerY.equalToSuperview()
            make.right.equalToSuperview().inset(16)
        }
        
        titleLbl.snp.makeConstraints { make in
            make.top.bottom.equalToSuperview()
            make.left.equalToSuperview().offset(16)
        }
        
        nearTipLbl.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 36, height: 10))
            make.centerY.equalToSuperview()
            make.left.equalTo(titleLbl.snp.right).offset(6)
            make.right.lessThanOrEqualTo(distanceLbl.snp.left).offset(-12)
        }
        
        nearTipLbl.addSubview(nearTipContentView)
        nearTipContentView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets(top: -2, left: -2, bottom: -2, right: -2))
        }
        
    }
    
    func config(keywords: String, currentCity: String, model: StoreInfoModel, indexPath: IndexPath) {
        if LocationManager.instance.status == .located {
            self.nearTipLbl.isHidden = true
            self.distanceLbl.isHidden = false
            if indexPath.item == 0 && currentCity == LocationManager.instance.currentCity {
                self.nearTipLbl.isHidden = false
            } else {
                self.nearTipLbl.isHidden = true
            }
            titleLbl.snp.remakeConstraints { make in
                make.top.bottom.equalToSuperview()
                make.left.equalToSuperview().offset(16)
            }
            nearTipLbl.snp.updateConstraints { make in
                make.right.lessThanOrEqualTo(distanceLbl.snp.left).offset( indexPath.item == 0 ? -12 : 40)
            }
            self.distanceLbl.text = model.displayDistance.hasSuffix("-") ? "" : model.displayDistance
        } else {
            self.nearTipLbl.isHidden = true
            self.distanceLbl.isHidden = true
            titleLbl.snp.remakeConstraints { make in
                make.top.bottom.equalToSuperview()
                make.left.equalToSuperview().offset(16)
                make.right.equalToSuperview().inset(16)
            }
        }
        
        if keywords.count > 0, let range = model.showName.range(of: keywords) {
            let nsRange = model.showName.si.nsRange(from: range)
            let attributedContent = NSMutableAttributedString(string: model.showName)
            attributedContent.addAttribute(.foregroundColor, value: UIColor.xC50000, range: nsRange)
            self.titleLbl.attributedText = attributedContent
        } else {
            self.titleLbl.text = model.showName
        }
    }
    
    override func awakeFromNib() {
        super.awakeFromNib()
        // Initialization code
    }

    override func setSelected(_ selected: Bool, animated: Bool) {
        super.setSelected(selected, animated: animated)

        // Configure the view for the selected state
    }

}

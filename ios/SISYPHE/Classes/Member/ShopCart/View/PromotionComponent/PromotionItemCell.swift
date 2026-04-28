//
//  PromotionItemCell.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/7/20.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//
import SiSYPHEUIKit
import let SiSYPHEBase.QWidthScreen
import UIKit

class PromotionItemCell: UITableViewCell {
    
    private lazy var typeBgView = UIView().then { view in
        view.backgroundColor = .adapterColor("#FFF2F2")
    }
    
    private lazy var typeLabel = UILabel().then { label in
        label.font = .font_label_02_400()
        label.textColor = .color_text_icon_brand_tertiary
        label.text = "满300元减30元"
        label.backgroundColor = .adapterColor("#FFF2F2")
        label.textAlignment = .center
    }
    
    private lazy var describeLabel = UILabel().then { label in
        label.font = .font_label_02_400()
        label.textColor = .color_text_icon_black_1
        label.text = "满300元减30元"
    }
    
    private lazy var selectionButton = UIButton().then { button in
        button.isUserInteractionEnabled = false
//        button.setImage(UIImage.creatOptionImage(.radio, false, false), for: .normal)
//        button.setImage(UIImage.creatOptionImage(.radio, true, false), for: .selected)
//        button.setImage(UIImage.creatOptionImage(.radio, false, true), for: .selected)
        button.setImage(R.image.checkBoxNormal(), for: .normal)
        button.setImage(R.image.ic_selected_s()?.si.imageWithTintColor(color: .color_text_icon_brand_primary), for: .selected)
        button.setImage(R.image.checkBoxDisable(), for: .disabled)
    }
    
    private lazy var mainView: UIView = {
        let view = UIView()
        view.si.boderColor(.adapterColor("#FFF2F2"), boderWidth: 1)
        view.cornerRadius = .radius_s
        return view
    }()
    
    override var isSelected: Bool {
        didSet {
            if self.selectionButton.isEnabled {
                self.selectionButton.isSelected = self.isSelected
            }
        }
    }
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.selectionStyle = .none
        self.backgroundColor = .white
        self.contentView.addSubviews([selectionButton, mainView])
        
        selectionButton.snp.makeConstraints { maker in
            maker.left.equalTo(SpacingMacro.spacing_m)
            maker.centerY.equalTo(mainView.snp.centerY)
            maker.width.equalTo(20.sfit)
        }
        
        mainView.snp.makeConstraints { make in
            make.right.equalTo(-SpacingMacro.spacing_m)
            make.left.equalTo(selectionButton.snp.right).offset(SpacingMacro.spacing_xs)
            make.top.equalToSuperview()
            make.bottom.equalTo(-SpacingMacro.spacing_s)
        }
        
        mainView.addSubviews([typeBgView, describeLabel])
        typeBgView.snp.makeConstraints { make in
            make.left.top.bottom.equalToSuperview()
        }
        typeBgView.addSubview(typeLabel)
        typeLabel.snp.makeConstraints { make in
            make.top.bottom.equalToSuperview()
            make.left.equalTo(SpacingMacro.spacing_xs)
            make.right.equalTo(-SpacingMacro.spacing_xs)
        }
        
        describeLabel.snp.makeConstraints { maker in
            maker.left.equalTo(typeBgView.snp.right).offset(SpacingMacro.spacing_xs)
            maker.right.lessThanOrEqualToSuperview().offset(-SpacingMacro.spacing_s)
            maker.top.equalToSuperview().offset(SpacingMacro.spacing_xxs)
            maker.bottom.equalTo(-SpacingMacro.spacing_xxs)
            maker.height.equalTo(UIFont.font_label_02_400().slineHeight)
        }
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func config(_ activity: ProductActivityModel, isEnabble: Bool = false) {
        let showTypeStr = activity.showType
        typeLabel.text = showTypeStr
        self.selectionButton.isEnabled = true
        var description = activity.visibleName
        if activity.activityCategory == .EXCHANGE_PURCHASE || !activity.isCanJoin {
            if activity.activityCategory == .EXCHANGE_PURCHASE {
                description += "（可在购物车参与换购活动）"
            }
            self.selectionButton.isEnabled = isEnabble
        }
        self.describeLabel.text = description
    }
    
    class func cellHeight(_ activity: ProductActivityModel) -> CGFloat {
        return SpacingMacro.spacing_xxs * 2 + SpacingMacro.spacing_s + UIFont.font_label_02_400().slineHeight
    }
}

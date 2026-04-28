//
//  SKUPromotionItemCell.swift
//  SISYPHE
//
//  Created by 何文学 on 2022/5/30.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import protocol SiSYPHEBase.BaseCellDelegate
import class SiSYPHEBase.BaseCell
import let SiSYPHEBase.QWidthScreen
import UIKit
import SiSYPHEUIKit

class SKUPromotionItemCell: UITableViewCell {
    weak var delegate: BaseCellDelegate?
    private var activityModel = ProductActivityModel()
    
    let activityLabel = UILabel().then { label in
        label.font = .font_label_02_400()
        label.textColor = .color_text_icon_brand_tertiary
        label.lineBreakMode = .byCharWrapping
        label.backgroundColor = .adapterColor("#FFF2F2")
        label.text = "满300元减30元"
        label.textAlignment = .center
        label.setContentHuggingPriority(.defaultHigh, for: .horizontal)
    }
    
    let activityLabelSuper: UIView = {
        let view = UIView()
        view.backgroundColor = .adapterColor("#FFF2F2")
        view.setContentHuggingPriority(.defaultHigh, for: .horizontal)
        return view
    }()
    
    let describeLabel = UILabel().then { label in
        label.font = .font_label_02_400()
        label.textColor = .color_text_icon_black_1
        label.text = "满300元减30元"
    }
    
    let selectionButton = UIButton().then { button in
        button.isUserInteractionEnabled = false
        button.setImage(R.image.checkBoxNormal(), for: .normal)
        button.setImage(R.image.ic_selected_s(), for: .selected)
        button.setImage(R.image.checkBoxDisable(), for: .disabled)
    }
    
    let noStockLabel = UILabel().then { label in
        label.font = .font_label_03_400()
        label.textColor = .color_text_icon_black_4
        label.lineBreakMode = .byCharWrapping
        label.text = "赠品已领完"
        label.isHidden = true
    }
    
    lazy var actionButton: SITextButton = {
        let button = SITextButton(size: .S)
        button.setTitle("", .normal)
        button.setTitle("更换赠品", .selected)
        button.setImage(EFIconFontSisypheTool.imageArrowRight(color: .color_text_icon_brand_tertiary, size: 12.sfit), .selected, .center)
        button.setColor(.color_text_icon_brand_tertiary, .selected)
        button.addTarget(self, action: #selector(showActivityDetail), for: .touchUpInside)
        button.isHidden = true
        return button
    }()
    
    
    public override var isSelected: Bool {
        didSet {
            if selectionButton.isEnabled {
                selectionButton.isSelected = isSelected
                if activityModel.activityCategory == .REACH_GIFT ||
                    activityModel.activityCategory == .EACH_REACH_GIFT {
                    actionButton.isHidden = !isSelected
                } else {
                    actionButton.isHidden = true
                }
            }
        }
    }
    
    lazy var mainView: UIView = {
        let view = UIView()
        view.si.boderColor(.adapterColor("#FFF2F2"), boderWidth: 1)
        view.cornerRadius = 4.sfit
        return view
    }()
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.selectionStyle = .none
        self.backgroundColor = .clear
        
        activityLabelSuper.addSubview(self.activityLabel)
        self.activityLabel.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets(top: 0, left: SpacingMacro.spacing_xs, bottom: 0, right: SpacingMacro.spacing_xs))
        }
        
        contentView.addSubviews([mainView, selectionButton])
        mainView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets(top: SpacingMacro.spacing_s, left: 28.sfit, bottom: 0, right: 0))
        }
        
        
        mainView.addSubviews([activityLabelSuper, describeLabel, actionButton, noStockLabel])
        
        selectionButton.snp.makeConstraints { maker in
            maker.centerY.equalTo(activityLabelSuper)
            maker.left.equalToSuperview()
            maker.width.height.equalTo(20.sfit)
        }
        
        activityLabelSuper.snp.makeConstraints { make in
            make.left.top.bottom.equalToSuperview()
        }
        
        describeLabel.snp.makeConstraints { maker in
            maker.left.equalTo(activityLabelSuper.snp.right).offset(SpacingMacro.spacing_xs)
            maker.right.equalToSuperview().offset(0)
            maker.centerY.equalToSuperview()
        }
        
        actionButton.snp.makeConstraints { maker in
            maker.right.equalToSuperview().offset(-SpacingMacro.spacing_s)
            maker.centerY.equalToSuperview()
            maker.width.equalTo(64.sfit)
        }
        
        noStockLabel.snp.makeConstraints { make in
            make.right.equalToSuperview().offset(-SpacingMacro.spacing_s)
            make.centerY.equalToSuperview()
        }
        
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    @objc func showActivityDetail() {
        if self.activityModel.isCanJoin {
            self.delegate?.action?(model: self.activityModel)
        }
    }
    
    func config(_ activity: ProductActivityModel, isEnabble: Bool = false) {
        noStockLabel.isHidden = true
        activityModel = activity
        
        if activity.giftStatus == 0 {
            actionButton.isSelected = false
        } else {
            actionButton.isSelected = true
        }
        
        selectionButton.isEnabled = true
        var description = activity.visibleName
        if activity.activityCategory == .EXCHANGE_PURCHASE || !activity.isCanJoin {
            if activity.activityCategory == .EXCHANGE_PURCHASE {
                description += "（可在购物车参与换购活动）"
            }
            selectionButton.isEnabled = isEnabble
        }
        
        activityLabel.text = "\(activity.showType)"
        describeLabel.text = "\(description)"
        
        if activity.activityCategory == .REACH_GIFT ||
            activity.activityCategory == .EACH_REACH_GIFT {
            if activity.tempIsCanJoin {
                noStockLabel.isHidden = !activity.nostock
            }
            describeLabel.snp.updateConstraints { maker in
                maker.right.equalToSuperview().offset((self.isSelected || !noStockLabel.isHidden) ? -(16+64).sfit : -16.sfit)
            }
        } else {
            describeLabel.snp.updateConstraints { maker in
                maker.right.equalToSuperview().offset(-16.sfit)
            }
        }
    }
    
    class func cellHeight(_ activity: ProductActivityModel) -> CGFloat {
        return 32.sfit + SpacingMacro.spacing_s
    }
}

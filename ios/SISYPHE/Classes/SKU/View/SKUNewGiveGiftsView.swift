//
//  SKUNewGiveGiftsView.swift
//  SISYPHE
//
//  Created by 张传海 on 2025/2/10.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
// 新 - sku 单品满赠活动

import let SiSYPHEBase.QiPhoneX
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QWidthScreen
import UIKit
import SiSYPHEUIKit

protocol SKUNewGiveGiftsDelegate: AnyObject {
    func selectedGiftActionDelegate(_ model: SKUActivityDetailModel)
}

class SKUNewGiveGiftsView: UIView {

    private var giftModel: SKUActivityDetailModel = SKUActivityDetailModel()
    
    weak var delegate: SKUNewGiveGiftsDelegate?
    
    lazy var contentView: UIView = {
        let view = UIView()
        view.backgroundColor = .color_background_brand_tertiary_1
        view.cornerRadius = .radius_s
        return view
    }()
    
    lazy var markImgView: UIImageView = {
        let imgView = UIImageView(image: R.image.icon_sale_gift())
        imgView.contentMode = .scaleAspectFill
        return imgView
    }()
    
    lazy var titleLabel: UILabel = {
        let label = UILabel(text: "赠品活动名称赠品活动名称赠品活动名称赠品活动名称")
        label.font = .font_label_03_400()
        label.textColor = .color_text_icon_brand_tertiary
        label.setContentCompressionResistancePriority(.defaultLow, for: .horizontal)
        return label
    }()
    
    lazy var ruleLabel: UILabel = {
        let label = UILabel(text: "")
        label.font = .font_label_03_400()
        label.textColor = .color_text_icon_brand_tertiary
        label.setContentCompressionResistancePriority(.required, for: .horizontal)
        return label
    }()
    
    lazy var changeButton: SITextButton = {
        let button = SITextButton(size: .S)
        button.setTitle("更换赠品", .selected)
        button.setImage(SIKitIcon(.chevron_right), .selected, .center)
        button.setColor(.color_text_icon_brand_tertiary, .selected)
        button.addTarget(self, action: #selector(actionDelegate), for: .touchUpInside)
        return button
    }()
    
    let noStockLabel = UILabel().then { label in
        label.font = .font_label_03_400()
        label.textColor = .color_text_icon_black_4
        label.lineBreakMode = .byCharWrapping
        label.text = "赠品已领完"
        label.isHidden = true
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        
        viewLayout()
        bind()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func viewLayout() {
        addSubview(contentView)
        contentView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets(top: SpacingMacro.spacing_xxs, left: SpacingMacro.spacing_m, bottom: SpacingMacro.spacing_xs, right: SpacingMacro.spacing_m))
        }
        
        contentView.addSubviews([markImgView, titleLabel, ruleLabel, changeButton, noStockLabel])
        markImgView.snp.makeConstraints { make in
            make.left.top.bottom.equalToSuperview()
            make.width.equalTo(32.sfit)
        }
        
        titleLabel.snp.makeConstraints { make in
            make.top.bottom.equalToSuperview()
            make.left.equalTo(markImgView.snp.right).offset(SpacingMacro.spacing_xs)
        }
        
        ruleLabel.snp.makeConstraints { make in
            make.top.bottom.equalToSuperview()
            make.left.equalTo(titleLabel.snp.right)
            make.right.lessThanOrEqualTo(changeButton.snp.left).offset(-SpacingMacro.spacing_xs)
        }
        
        changeButton.snp.makeConstraints { make in
            make.centerY.equalToSuperview()
            make.right.equalToSuperview().offset(-SpacingMacro.spacing_xxs)
            make.width.equalTo(64.sfit)
        }
        
        noStockLabel.snp.makeConstraints { make in
            make.right.equalToSuperview().offset(-SpacingMacro.spacing_s)
            make.centerY.equalToSuperview()
        }
        
    }
    
    func bind() {
        
    }
    
    public func setupGiftModel(_ model: SKUActivityDetailModel) {
        giftModel = model
        noStockLabel.isHidden = true
        
        titleLabel.text = model.showText
        ruleLabel.text = model.ruleConditionText.isEmpty ? "" : "，\(model.ruleConditionText)"
        if model.activityCategory == .EACH_REACH_GIFT {
            changeButton.setTitle("查看赠品", .selected)
            changeButton.isSelected = true
        } else {
            if model.activityJoinStatus == .SELECTABLE {
                changeButton.isSelected = false
            } else {
                changeButton.setTitle("更换赠品", .selected)
                changeButton.isSelected = true
            }
        }
        
        noStockLabel.isHidden = !(model.giftClaimedOut ?? false)
        
        if model.activityJoinStatus == .SELECTABLE {
            
            changeButton.isHidden = true
            
            ruleLabel.snp.updateConstraints { make in
                make.right.lessThanOrEqualTo(changeButton.snp.left).offset(64.sfit)
            }
        } else {
            
//            changeButton.isHidden = model.activityJoinStatus != .SELECTABLE
            changeButton.isHidden = false
            
            ruleLabel.snp.updateConstraints { make in
                make.right.lessThanOrEqualTo(changeButton.snp.left).offset(-SpacingMacro.spacing_xs)
            }
        }
        
    }
    
    @objc func actionDelegate() {
        if giftModel.activityJoinStatus != .SELECTABLE {
            delegate?.selectedGiftActionDelegate(giftModel)
        } else {
            SIToast.makeToast("当前不满足活动条件！", .failure)
        }
        
    }
    
    class func cellHeight() -> CGFloat {
        return 36.sfit
    }
    
}

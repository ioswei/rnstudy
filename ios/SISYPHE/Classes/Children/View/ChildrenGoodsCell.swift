//
//  ChildrenGoodsCell.swift
//  SISYPHE
//
//  Created by 何文学 on 2022/11/15.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSONEnum
import protocol HandyJSON.HandyJSON
import SnapKit
import Then
import UIKit


enum ChildrenGoodsType: String, HandyJSONEnum {
    /// 分类
    case fullCategory
    /// 向前阅读
    case readList
    /// 阅读计划
    case plan
}

class ChildrenGoodsCell: UITableViewCell {
    var cartClosure: ((ChildrenGoodsCell) -> Void)?
    var cellType = ChildrenGoodsType.fullCategory {
        didSet {
            if cellType == .plan {
                self.backgroundColor = UIColor.clear
                self.contentView.backgroundColor = UIColor.clear
            }
        }
    }
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        selectionStyle = .none
        backgroundColor = .xFAFAFA
        viewLayout()
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func viewLayout() {
        goodsContainerView.cartClosure = { [weak self] in
            guard let self = self else { return }
            if QLink.hasJumpLogin() {
                self.cartClosure?(self)
            }
        }
        contentView.addSubview(containerView)
        containerView.snp.makeConstraints { maker in
            maker.top.equalToSuperview()
            maker.leading.equalToSuperview().offset(16)
            maker.trailing.equalToSuperview().offset(-16)
            maker.bottom.equalToSuperview().offset(-16)
        }
        containerView.addSubviews([
            goodsContainerView, failureLable, introduceView, ageBackImageView,
        ])
        
        goodsContainerView.snp.makeConstraints { make in
            make.left.top.equalToSuperview().offset(12)
            make.right.equalToSuperview().offset(-12)
            make.bottom.equalTo(-12)
        }
        
        ageBackImageView.snp.makeConstraints { maker in
            maker.bottom.equalTo(self.goodsContainerView.coverImageView.snp.bottom).offset(-6)
            maker.width.equalTo(44)
            maker.height.equalTo(22)
            maker.right.equalTo(self.goodsContainerView.coverImageView.snp.right)
        }
        
        failureLable.snp.makeConstraints { make in
            make.right.equalTo(-12)
            make.width.equalTo(48)
            make.height.equalTo(24)
            make.bottom.equalTo(self.goodsContainerView.coverImageView.snp.bottom)
        }
    }
    
    var model = GoodsResultModel() {
        didSet {
            if cellType == .plan {
                goodsContainerView.titleLabel.numberOfLines = 1
                goodsContainerView.type = .childrenPlan
                goodsContainerView.activityDisplayAndAdvanceLableView.isShowActivity = false
                goodsContainerView.isOperatorAdvertise = true
            } else {
                goodsContainerView.titleLabel.numberOfLines = 2
                goodsContainerView.type = .children
                goodsContainerView.activityDisplayAndAdvanceLableView.isShowActivity = true
                goodsContainerView.isOperatorAdvertise = false
            }
            goodsContainerView.config(model: model)
            if model.ifExpired {
                failureLable.isHidden = false
                goodsContainerView.cartButton.isHidden = true
            } else {
                failureLable.isHidden = true
                goodsContainerView.cartButton.isHidden = false
            }
            
            showData(model)
            
            if model.contentBrief.count <= 0 {
                introduceView.isHidden = true
                introduceView.snp.removeConstraints()
                goodsContainerView.snp.remakeConstraints { make in
                    make.left.top.equalToSuperview().offset(12)
                    make.right.equalToSuperview().offset(-12)
                    make.bottom.equalTo(-12)
                }
            } else {
                introduceLeftLabel.text = "内容简介:"
                introduceRightLabel.text = model.contentBrief
                introduceIMGRight.isHidden = false
                var firstLineHeadIndent: CGFloat = 70
                if cellType == .plan {
                    if model.judgment == 1 {
                        firstLineHeadIndent = 73
                        introduceLeftLabel.text = "推荐原因:"
                        introduceIMGLeft.image = R.image.child_detail_cell_introduce_left()
                        introduceRightLabel.numberOfLines = 0
                        introduceIMGRight.isHidden = true
                        
                    } else {
                        introduceLeftLabel.text = "内容简介:"
                        introduceIMGLeft.image = R.image.theme_detail_cell_introduce_left()
                        introduceRightLabel.numberOfLines = 5
                        introduceIMGRight.isHidden = false
                    }
                }
                
                let paragraphStyle = NSMutableParagraphStyle()
                paragraphStyle.lineSpacing = 20 - UIFont.xLight(12).lineHeight
                paragraphStyle.firstLineHeadIndent = firstLineHeadIndent
                let attributes = [NSAttributedString.Key.paragraphStyle: paragraphStyle]
                introduceRightLabel.attributedText = NSAttributedString(
                    string: introduceRightLabel.text ?? "", attributes: attributes
                )
                introduceRightLabel.lineBreakMode = .byTruncatingTail
                introduceView.isHidden = false
                
                goodsContainerView.snp.remakeConstraints { make in
                    make.left.top.equalToSuperview().offset(12)
                    make.right.equalToSuperview().offset(-12)
                }
                introduceView.snp.remakeConstraints { make in
                    make.top.equalTo(self.goodsContainerView.snp.bottom).offset(12)
                    make.left.equalTo(12)
                    make.right.equalTo(-12)
                    make.bottom.equalTo(-12)
                }
            }
        }
    }
    
    func showData(_ model: GoodsResultModel) {
        if !model.ifExpired && model.salePrice < model.standardPrice {
            goodsContainerView.originPriceLabel.isHidden = false
            let attributes = [NSAttributedString.Key.strikethroughStyle: NSUnderlineStyle.single.rawValue]
            let attributedOriginal = NSAttributedString(string: "¥ \(model.standardPrice.priceString)",
                                                        attributes: attributes)
            goodsContainerView.originPriceLabel.attributedText = attributedOriginal
        } else {
            goodsContainerView.originPriceLabel.isHidden = true
        }
        
        if model.maxAge < 0 {
            ageBackImageView.isHidden = true
        } else if model.maxAge == model.minAge {
            ageBackImageView.isHidden = false
            ageLabel.text = "\(model.maxAge)岁"
        } else {
            ageBackImageView.isHidden = false
            ageLabel.text = "\(model.minAge)-\(model.maxAge)岁"
        }
    }
    
    lazy var containerView = UIView().then { view in
        view.backgroundColor = .white
        view.cornerRadius = 8.0
    }
    
    lazy var goodsContainerView = GoodsListContainerView().then { view in
        view.backgroundColor = .clear
        view.type = .childrenPlan
    }
    
    lazy var introduceView = UIView().then { view in
        view.backgroundColor = .xF7F7F7
        view.cornerRadius = 4.0
        
        view.addSubviews([introduceIMGLeft, introduceIMGRight, self.introduceLeftLabel, self.introduceRightLabel])
        introduceIMGLeft.snp.makeConstraints { make in
            make.left.equalTo(11)
            make.height.equalTo(16)
            make.top.equalTo(12)
        }
        introduceIMGRight.snp.makeConstraints { make in
            make.right.bottom.equalToSuperview()
            make.width.equalTo(31)
            make.height.equalTo(41)
        }
        self.introduceLeftLabel.snp.makeConstraints { make in
            make.left.equalTo(introduceIMGLeft.snp.right).offset(4)
            make.centerY.equalTo(introduceIMGLeft)
        }
        self.introduceRightLabel.snp.makeConstraints { make in
            make.left.equalTo(introduceIMGLeft)
            make.right.equalTo(-11)
            make.top.equalTo(self.introduceLeftLabel)
            make.bottom.equalTo(-11)
        }
    }
    
    lazy var introduceIMGLeft = UIImageView(image: R.image.theme_detail_cell_introduce_left()).then { imageView in
        imageView.contentMode = .scaleAspectFit
    }
    
    lazy var introduceIMGRight = UIImageView(image: R.image.theme_detail_cell_introduce_right())
    
    lazy var introduceLeftLabel = UILabel.label(.xSemibold(12), textColor: UIColor.black, text: "品管推荐:")
    lazy var introduceRightLabel = UILabel.label(.xLight(12), textColor: .x7A7A7A, text: "").then { label in
        label.numberOfLines = 2
        label.lineBreakMode = .byTruncatingTail
    }
    
    lazy var failureLable = UILabel().then { label in
        label.font = .xRegular(12)
        label.textColor = .xCCCCCC
        label.textAlignment = .center
        label.backgroundColor = .xF0F0F0
        label.cornerRadius = 2
        label.text = "已下架"
        label.isHidden = true
    }
    
    lazy var ageBackImageView = UIImageView(image: R.image.children_read_cell_age()).then { imageView in
        imageView.isHidden = true
        imageView.addSubview(self.ageLabel)
        self.ageLabel.snp.makeConstraints { maker in
            maker.bottom.equalTo(-2)
            maker.centerX.equalToSuperview()
        }
    }
    
    lazy var ageLabel = UILabel.label(.xRegular(10), textColor: .white, text: "").then { label in
        label.textAlignment = .center
    }
}

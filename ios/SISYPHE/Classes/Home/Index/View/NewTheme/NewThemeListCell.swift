//
//  NewThemeListCell.swift
//  SISYPHE
//
//  Created by 张传海 on 2023/5/16.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import typealias SiSYPHEBase.FunctionParam
import typealias SiSYPHEBase.Function
import UIKit


class NewThemeListCell: UICollectionViewCell {
    
    var addCartFunction: FunctionParam?
    
    var containerContentView: GoodsListContainerView = {
        let contentView = GoodsListContainerView()
        contentView.coverImageView.style = ImageShadowBaseViewStyle.newMall.shadowLayerType
        return contentView
    }()
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        viewLayout()
    }
    
    required init?(coder: NSCoder) {
        super.init(coder: coder)
        viewLayout()
    }
    
    func viewLayout() {
        
        self.contentView.addSubview(self.containerView)
        self.containerView.snp.makeConstraints { maker in
            maker.top.equalToSuperview()
            maker.leading.equalToSuperview().offset(16)
            maker.trailing.equalToSuperview().offset(-16)
            maker.bottom.equalToSuperview().offset(-12)
        }
        self.containerView.addSubviews([
            self.introduceView
        ])
        
        containerView.addSubview(containerContentView)
        containerContentView.snp.makeConstraints { make in
            make.top.left.equalToSuperview().offset(12)
            make.right.equalToSuperview().inset(12)
        }
        
        containerContentView.cartClosure = {[weak self] in
            guard let `self` = self else { return }
            self.addCartAction()
        }
        
    }
    
    @objc  func addCartAction() {
        if QLink.hasJumpLogin() {
            self.addCartFunction?(self.model)
        }
    }
    
    var model = ThemeDetailModel() {
        didSet {
           
            self.showData(model)
            
            if model.adaptedRecommend.contentDesc.count <= 0 {
                
                containerContentView.snp.remakeConstraints { make in
                    make.top.left.equalToSuperview().offset(12)
                    make.bottom.right.equalToSuperview().inset(12)
                }
                
                introduceView.isHidden = true
                introduceView.snp.remakeConstraints { make in
                    make.height.equalTo(0)
                }
            } else {
                
                if model.adaptedRecommend.contentType == 1 {
                    introduceLeftLabel.text = "品管推荐:"
                } else if model.adaptedRecommend.contentType == 2 {
                    introduceLeftLabel.text = "编辑推荐:"
                } else if model.adaptedRecommend.contentType == 3 {
                    introduceLeftLabel.text = "内容简介:"
                } else if model.adaptedRecommend.contentType == 4 {
                    introduceLeftLabel.text = "作者简介:"
                }
                introduceRightLabel.text = model.adaptedRecommend.contentDesc
                
                let paragraphStyle = NSMutableParagraphStyle()
                paragraphStyle.lineSpacing = 20 - UIFont.xLight(12).lineHeight
                paragraphStyle.firstLineHeadIndent = 70
                let attributes = [NSAttributedString.Key.paragraphStyle: paragraphStyle]
                self.introduceRightLabel.attributedText = NSAttributedString(
                    string: introduceRightLabel.text ?? "", attributes: attributes
                )
                introduceRightLabel.lineBreakMode = .byTruncatingTail
                introduceView.isHidden = false
                
                containerContentView.snp.remakeConstraints { make in
                    make.top.left.equalToSuperview().offset(12)
                    make.right.equalToSuperview().inset(12)
                }
                introduceView.snp.remakeConstraints { make in
                    make.top.equalTo(containerContentView.snp.bottom).offset(12)
                    make.left.equalTo(12)
                    make.right.equalTo(-12)
                    make.bottom.equalTo(-12)
                }
            }
        }
    }
    
    func showData(_ model: GoodsResultModel) {
  
        containerContentView.config(model: model)
        
    }
    
    lazy var containerView = UIView().then { (view) in
        view.backgroundColor = .white
        view.cornerRadius = 4.0
    }
    
    lazy var introduceView = UIView().then { view in
        view.backgroundColor = .xF7F7F7
        view.cornerRadius = 4.0
        
        let leftIMG = UIImageView(image: R.image.theme_detail_cell_introduce_left())
        let rightIMG = UIImageView(image: R.image.theme_detail_cell_introduce_right())
        view.addSubviews([leftIMG,rightIMG, self.introduceLeftLabel, self.introduceRightLabel])
        leftIMG.snp.makeConstraints { make in
            make.left.equalTo(11)
            make.width.equalTo(11)
            make.height.equalTo(16)
            make.top.equalTo(12)
        }
        rightIMG.snp.makeConstraints { make in
            make.right.bottom.equalToSuperview()
            make.width.equalTo(31)
            make.height.equalTo(41)
        }
        self.introduceLeftLabel.snp.makeConstraints { make in
            make.left.equalTo(leftIMG.snp.right).offset(4)
            make.centerY.equalTo(leftIMG)
        }
        self.introduceRightLabel.snp.makeConstraints { make in
            make.left.equalTo(leftIMG)
            make.right.equalTo(-11)
            make.top.equalTo(self.introduceLeftLabel)
            make.bottom.equalTo(-11)
        }
    }
    
    lazy var introduceLeftLabel = UILabel.label(.xSemibold(12), textColor: UIColor.black, text: "品管推荐:")
    lazy var introduceRightLabel = UILabel.label(.xLight(12), textColor: .x7A7A7A, text: "").then { label in
        label.numberOfLines = 2
        label.lineBreakMode = .byTruncatingTail
    }

    //高度自适应
    override func preferredLayoutAttributesFitting(_ layoutAttributes: UICollectionViewLayoutAttributes) -> UICollectionViewLayoutAttributes {
        setNeedsLayout()
        layoutIfNeeded()
        let size = contentView.systemLayoutSizeFitting(layoutAttributes.size)
        var cellFrame = layoutAttributes.frame
        cellFrame.size.height = size.height
        layoutAttributes.frame = cellFrame
        return layoutAttributes
    }
    
}

class NewThemeListCoverCell: UICollectionViewCell {
    
    var addCartFunction: FunctionParam?
    
    lazy var shadowView = ImageShadowBaseView().then { shadowView in
        shadowView.style = ImageShadowBaseViewStyle.newMall.shadowLayerType
    }
    
    var model = ThemeDetailModel() {
        didSet {
            self.shadowView.exp_loadImagePath(path: model.appImgUrl, placeholder: R.image.store_goods_pld(), true)
        }
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        viewLayout()
    }
    
    required init?(coder: NSCoder) {
        super.init(coder: coder)
        viewLayout()
    }
    
    func viewLayout() {
        self.contentView.addSubview(self.shadowView)
        
        self.shadowView.snp.makeConstraints { (maker) in
            maker.top.equalToSuperview().offset(0)
            maker.left.equalToSuperview().offset(6.fit)
            maker.size.equalTo(CGSize(width: 100.fit, height: 150.fit))
        }
        
    }
    
    func configData(model: ThemeDetailModel) {
        shadowView.exp_loadImagePath(path: model.appImgUrl)
    }
    
    @objc  func addCartAction() {
        if QLink.hasJumpLogin() {
            self.addCartFunction?(self.model)
        }
    }
}

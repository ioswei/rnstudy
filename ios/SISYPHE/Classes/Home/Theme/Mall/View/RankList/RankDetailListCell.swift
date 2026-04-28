//
//  RankDetailListCell.swift
//  SISYPHE
//
//  Created by blank on 2023/3/14.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.kMargin
import typealias SiSYPHEBase.FunctionParam
import typealias SiSYPHEBase.Function
import UIKit

class RankDetailListCell: UITableViewCell {

    var addCartBlock:FunctionParam?
    
    // MARK: - didSet

    var model:GoodsResultModel = GoodsResultModel(){
        didSet {
            self.goodsContainerView.config(model: model)
            
            self.goodsContainerView.titleLabel.numberOfLines = 2
            if (model.goodsActivityDTOS?.count ?? 0) > 0 {
                if model.spuType == 3 {
                    self.goodsContainerView.titleLabel.numberOfLines = 1
                }
               
            }
            if model.contentBrief.isEmpty {
                if !introduceView.isHidden {
                    self.introduceView.snp.removeConstraints()
                    self.goodsContainerView.snp.remakeConstraints { make in
                        make.left.equalTo(12)
                        make.top.equalTo(12)
                        make.bottom.equalTo(-12)
                        make.right.equalTo(-12)
                    }
                }
                self.introduceView.isHidden = true
            } else {
                if introduceView.isHidden {
                    self.goodsContainerView.snp.remakeConstraints { make in
                        make.left.equalTo(12)
                        make.top.equalTo(12)
                        make.right.equalTo(-12)
                    }
                    introduceView.snp.makeConstraints { make in
                        make.left.equalTo(goodsContainerView.snp.left)
                        make.right.equalTo(-12)
                        make.top.equalTo(goodsContainerView.snp.bottom).offset(12)
                        make.bottom.equalTo(-12)
                    }
                }
                self.introduceView.isHidden = false
                self.introduceLabel.font = UIFont.xLight(12)
                self.introduceLabel.textColor = UIColor.x7A7A7A
                self.introduceLabel.attributedText = "内容简介: \(model.contentBrief)".masString(masString: "内容简介:", color: UIColor.black, font: UIFont.xSemibold(12))
            }
        }
    }
    
    // MARK: - cell
    
    override func awakeFromNib() {
        super.awakeFromNib()
        // Initialization code
    }

    override func setSelected(_ selected: Bool, animated: Bool) {
        super.setSelected(selected, animated: animated)

        // Configure the view for the selected state
    }

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.selectionStyle = .none
        contentView.backgroundColor = .xF7F7F7
        containerView.backgroundColor = .white
        contentView.addSubview(containerView)
        containerView.addSubviews([goodsContainerView, tagImageView, introduceView])
        viewLayout()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    // MARK: - viewLayout

    func viewLayout() {
        
        goodsContainerView.cartClosure = {[weak self] in
            guard let self = self else { return }
            if QLink.hasJumpLogin() {
                self.addCartBlock?(self.model)
            }
        }
        
        containerView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets(top: 0, left: kMargin, bottom: kMargin, right: kMargin))
        }
        
        goodsContainerView.snp.makeConstraints { make in
            make.right.equalTo(-12)
            make.left.equalTo(12)
            make.top.equalTo(12)
        }
        
        tagImageView.snp.makeConstraints { make in
            make.left.equalTo(goodsContainerView.snp.left).offset(8)
            make.top.equalTo(goodsContainerView.snp.top)
        }
        
        introduceView.snp.makeConstraints { make in
            make.left.equalTo(goodsContainerView.snp.left)
            make.right.equalTo(-12)
            make.top.equalTo(goodsContainerView.snp.bottom).offset(12)
            make.bottom.equalTo(-12)
        }
    
    }
    
    // MARK: - Lazy

    lazy var containerView = UIView().then { (view) in
        view.backgroundColor = .white
        view.cornerRadius = 4
        view.addShadow(ofColor: UIColor.adapterColor("#D0D0D0", 1.0),
                       radius: 6,
                                      offset: CGSize(width: 0, height: 3),
                                      opacity: 1)
    }
    
    /// 内容
    lazy var goodsContainerView = GoodsListContainerView().then { (view) in
//        view.coverImageView.style = ImageShadowBaseViewStyle.high.shadowLayerType
//        view.coverImageView.coverImageView.si.viewRadius(8)
        view.backgroundColor = .clear
    }
    
    lazy var introduceView = UIView().then { view in
        view.backgroundColor = .xF5F5F5
        view.cornerRadius = 4.0
        
        view.addSubviews([self.introduceLabel])
        introduceLabel.snp.makeConstraints { make in
            make.left.equalTo(11)
            make.right.equalTo(-7)
            make.top.equalTo(10)
            make.bottom.equalTo(-10)
        }
    }
    
    lazy var introduceLabel = UILabel().then { (label) in
        label.text = "内容简介"
        label.textColor = UIColor.black
        label.textAlignment = .left
        label.numberOfLines = 3
        label.font = .xSemibold(12)
        label.setContentCompressionResistancePriority(.defaultLow, for: .vertical)
    }
    
    lazy var tagImageView = UIImageView().then { tagImageView in

    }

}

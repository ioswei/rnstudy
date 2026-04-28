//
//  LifeRankGoodsCell.swift
//  SISYPHE
//
//  Created by Link on 2023/4/13.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//


import typealias SiSYPHEBase.FunctionParam
import typealias SiSYPHEBase.Function
import let SiSYPHEBase.kMargin
import UIKit

class LifeRankGoodsCell: UITableViewCell {
    var addCartBlock: FunctionParam?

    // MARK: - didSet
    
    var model: GoodsResultModel = GoodsResultModel() {
        didSet {
            self.goodsContainerView.config(model: model)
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
        selectionStyle = .none
        backgroundColor = .clear
        contentView.backgroundColor = .clear
        containerView.backgroundColor = .clear
        containerView.clipsToBounds = false
        containerView.layer.masksToBounds = false
        self.clipsToBounds = false
        self.layer.masksToBounds = false
        contentView.clipsToBounds = false
        contentView.layer.masksToBounds = false
        contentView.addSubview(containerView)
        containerView.addSubviews([goodsContainerView, tagImageView, rankImageView])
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
            make.edges.equalToSuperview()
        }

        goodsContainerView.snp.makeConstraints { make in
            make.left.equalTo(kMargin)
            make.right.equalTo(-kMargin)
            make.top.equalTo(7)
            make.bottom.equalTo(-7)
        }

        tagImageView.snp.makeConstraints { make in
            make.left.equalTo(goodsContainerView.coverImageView.snp.left).offset(2)
            make.top.equalTo(goodsContainerView.coverImageView.snp.top).offset(-6)
        }
        
        rankImageView.snp.makeConstraints { make in
            make.left.equalTo(goodsContainerView.coverImageView.snp.left).offset(6)
            make.top.equalTo(goodsContainerView.coverImageView.snp.top).offset(0)
            make.size.equalTo(CGSize(width: 18, height: 21))
        }
        
        rankImageView.addSubview(rankTitleLabel)
        rankTitleLabel.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalToSuperview()
            make.bottom.equalTo(-3)
        }
        rankImageView.isHidden = true
    }

    // MARK: - Lazy

    lazy var containerView = UIView()

    /// 内容
    lazy var goodsContainerView = GoodsListContainerView().then { (view) in
        view.type = .cultural
        view.backgroundColor = .clear
    }

    lazy var tagImageView = UIImageView().then { _ in
    }

    lazy var rankImageView = UIImageView().then { imageback in
        imageback.image = R.image.rank_back_img()
    }
    
    lazy var rankTitleLabel = UILabel().then { label in
        label.qk.setProperty(font: UIFont.systemFont(ofSize: 11, weight: .heavy), title: "", fontColor: .white)
    }
}

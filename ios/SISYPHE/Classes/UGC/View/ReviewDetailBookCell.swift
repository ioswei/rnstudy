//
//  ReviewDetailBookCell.swift
//  SISYPHE
//
//  Created by blank on 2023/3/27.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import let SiSYPHEBase.kMargin

class ReviewDetailBookCell: UITableViewCell {
    
    static let height:CGFloat = ReviewDetailBookCell.contentHeight + kMargin
    
    static let contentHeight:CGFloat = 84.fit
    
    var goodsModel:ReviewRelationBookModel = ReviewRelationBookModel() {
        didSet {
            titleLabel.text = goodsModel.appShowName
            authorLabel.text = goodsModel.authorName
            publisherLabel.text = goodsModel.pressName
            self.bookImageView.exp_loadImagePath(path: goodsModel.appImgUrl, placeholder: R.image.store_goods_pld(), true)
            if goodsModel.authorName.isEmpty && goodsModel.pressName.isEmpty {
                titleLabel.snp.remakeConstraints { make in
                    make.centerY.equalToSuperview()
                    make.left.equalTo(bookImageView.snp.right).offset(8)
                    make.right.equalTo(self.bgView.snp.right).offset(-kMargin)
                }
            } else {
                titleLabel.snp.remakeConstraints { make in
                    make.top.equalTo(10)
                    make.left.equalTo(bookImageView.snp.right).offset(8)
                    make.right.equalTo(self.bgView.snp.right).offset(-kMargin)
                }
            }
        }
    }
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        selectionStyle = .none
        viewLayout()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    override func awakeFromNib() {
        super.awakeFromNib()
        // Initialization code
    }

    override func setSelected(_ selected: Bool, animated: Bool) {
        super.setSelected(selected, animated: animated)

        // Configure the view for the selected state
    }

    private func viewLayout() {
        
        self.backgroundColor = .white
        self.contentView.backgroundColor = .white
        self.contentView.addSubview(bgView)
        self.bgView.addSubviews([bookImageView, titleLabel, authorLabel, publisherLabel])
        
        bgView.snp.makeConstraints { make in
            make.left.equalTo(0)
            make.right.equalTo(0)
            make.top.equalTo(0)
            make.height.equalTo(ReviewDetailBookCell.contentHeight)
            make.bottom.equalTo(-kMargin)
        }
        
        bookImageView.snp.makeConstraints { make in
            make.top.bottom.left.equalTo(0)
            make.width.equalTo(56.fit)
            make.height.equalTo(ReviewDetailBookCell.contentHeight)
        }
        
        titleLabel.snp.makeConstraints { make in
            make.top.equalTo(10)
            make.left.equalTo(bookImageView.snp.right).offset(8)
            make.right.equalTo(self.bgView.snp.right).offset(-kMargin)
        }
        
        authorLabel.snp.makeConstraints { make in
            make.top.equalTo(titleLabel.snp.bottom).offset(2)
            make.right.equalTo(self.bgView.snp.right).offset(-kMargin)
            make.left.equalTo(titleLabel)
        }
        
        publisherLabel.snp.makeConstraints { make in
            make.top.equalTo(authorLabel.snp.bottom).offset(1)
            make.right.equalTo(self.bgView.snp.right).offset(-kMargin)
            make.left.equalTo(titleLabel)
        }
    }
    
    lazy var bgView = UIView().then { view in
        view.backgroundColor = .xF0F0F0
        view.layer.cornerRadius = 4
        view.layer.masksToBounds = true
    }
    
    lazy var bookImageView = ImageShadowBaseView().then { imageView in
        imageView.style = ImageShadowBaseViewStyle.high.shadowLayerType
        imageView.coverImageView.addBorder()
    }

    lazy var titleLabel = UILabel().then { label in
        label.text = "对你来说意义至深的书"
        label.textColor = .black
        label.font = .sBold14
    }
    
    lazy var authorLabel: UILabel = {
        let view = UILabel()
        view.font = .sRegular(11)
        view.textColor = .x7A7A7A
        view.numberOfLines = 1
        return view
    }()

    lazy var publisherLabel: UILabel = {
        let view = UILabel()
        view.font = .sRegular(11)
        view.textColor = .x7A7A7A
        view.numberOfLines = 1
        return view
    }()

}

//
//  NewBookListBookCell.swift
//  SISYPHE
//
//  Created by blank on 2023/3/23.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//
import let SiSYPHEBase.kMargin
import protocol RxSwift.ReactiveCompatible
import UIKit


class NewBookListBookCell: UICollectionViewCell {
    
    static let height:CGFloat = 102.fit
    
    var deleteBlcok: ((NewBookListBookCell) -> Void)?
    
    var goodsModel:GoodsResultModel = GoodsResultModel() {
        didSet {
            authorLabel.isHidden = false
            publisherLabel.isHidden = false
            titleLabel.text = goodsModel.appShowName
            authorLabel.text = goodsModel.authorName
            publisherLabel.text = goodsModel.pressName
            self.bookImageView.exp_loadImagePath(path: goodsModel.appImgUrl, placeholder: R.image.store_goods_pld(), true)
        }
    }
    
    var newBookModel:NewBookListModel = NewBookListModel() {
        didSet {
            authorLabel.isHidden = true
            publisherLabel.isHidden = true
            self.bookImageView.coverImageView.image = newBookModel.image ?? UIImage()
            self.titleLabel.text = newBookModel.title
        }
    }

    var isShowMove:Bool = false {
        didSet {
            self.moveImageView.isHidden = !isShowMove
            deleteButton.snp.remakeConstraints { make in
                if isShowMove {
                    make.right.equalTo(moveImageView.snp.left).offset(-20)
                } else {
                    make.right.equalTo(moveImageView.snp.right)
                }
                make.centerY.equalTo(self.bgView)
            }
        }
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        layoutUI()
    }
    
    required init?(coder: NSCoder) {
        super.init(coder: coder)
        layoutUI()
    }

    private func layoutUI() {
        
        self.backgroundColor = .white
        self.contentView.backgroundColor = .white
        self.contentView.addSubview(bgView)
        self.bgView.addSubviews([bookImageView, titleLabel, authorLabel, publisherLabel, deleteButton, moveImageView])
        
        bgView.snp.makeConstraints { make in
            make.left.equalTo(0)
            make.right.equalTo(0)
            make.top.equalTo(0)
            make.height.equalTo(NewBookListBookCell.height)
            make.bottom.equalTo(0)
        }
        
        bookImageView.snp.makeConstraints { make in
            make.top.bottom.left.equalTo(0)
            make.width.equalTo(68.fit)
        }
        
        titleLabel.snp.makeConstraints { make in
            make.top.equalTo(21)
            make.left.equalTo(bookImageView.snp.right).offset(8)
            make.right.lessThanOrEqualTo(self.deleteButton.snp.left).offset(-8)
        }
        
        authorLabel.snp.makeConstraints { make in
            make.top.equalTo(titleLabel.snp.bottom).offset(2)
            make.right.lessThanOrEqualTo(self.deleteButton.snp.left).offset(-8)
            make.left.equalTo(titleLabel)
        }
        
        publisherLabel.snp.makeConstraints { make in
            make.top.equalTo(authorLabel.snp.bottom).offset(9)
            make.right.lessThanOrEqualTo(self.deleteButton.snp.left).offset(-8)
            make.left.equalTo(titleLabel)
        }
        
        deleteButton.snp.makeConstraints { make in
            make.right.equalTo(moveImageView.snp.left).offset(-20)
            make.centerY.equalTo(self.bgView)
        }
        
        moveImageView.snp.makeConstraints { make in
            make.right.equalTo(-kMargin)
            make.centerY.equalTo(self.bgView)
        }
        
        titleLabel.setContentCompressionResistancePriority(.defaultLow, for: .horizontal)
        authorLabel.setContentCompressionResistancePriority(.defaultLow, for: .horizontal)
        publisherLabel.setContentCompressionResistancePriority(.defaultLow, for: .horizontal)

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

    lazy var deleteButton = UIButton().then { button in
        button.setImage(R.image.new_book_list_delete(), for: .normal)
        button.rx.tap.subscribe(onNext: { [weak self] _ in
            guard let self = self else {return}
            self.deleteBlcok?(self)
        }).disposed(by: self.rx.disposeBag)
    }
    
    lazy var moveImageView = UIImageView().then { imageView in
        imageView.image = R.image.new_book_list_move()
        imageView.isUserInteractionEnabled = true
    }
    
}

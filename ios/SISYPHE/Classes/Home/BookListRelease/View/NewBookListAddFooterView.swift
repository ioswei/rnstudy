//
//  NewBookListAddFooterView.swift
//  SISYPHE
//
//  Created by blank on 2023/3/23.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//


import typealias SiSYPHEBase.Function
import let SiSYPHEBase.kMargin
import UIKit

class NewBookListAddFooterView: UICollectionReusableView {
        
    var selectBookBlock:Function?
    
    var count:Int = 0{
        didSet {
            self.countLabel.text = "\(count)/10"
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
    
    override func awakeFromNib() {
        super.awakeFromNib()
        // Initialization code
    }

    private func layoutUI() {
        self.backgroundColor = .white
        self.addSubview(bgView)
        self.bgView.addSubviews([tagImageView, titleLabel, countLabel, button])
        
        bgView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets(top: 6, left: kMargin, bottom: -kMargin, right: kMargin))
            make.height.equalTo(58)
        }
        tagImageView.snp.makeConstraints { make in
            make.left.equalTo(12)
            make.centerY.equalTo(bgView)
        }
        titleLabel.snp.makeConstraints { make in
            make.left.equalTo(tagImageView.snp.right).offset(4)
            make.centerY.equalTo(bgView)
        }
        countLabel.snp.makeConstraints { make in
            make.right.equalTo(-kMargin)
            make.centerY.equalTo(bgView)
        }
        button.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets.zero)
        }
        
    }

    @objc func selectBook(_ sender: UIButton) {
        if self.count < 10 {
            self.selectBookBlock?()
        }
    }
    
    lazy var bgView = UIView().then { view in
        view.layer.cornerRadius = 4
        view.layer.borderWidth = 0.5
        view.layer.borderColor = UIColor.adapterColor("#82B292").cgColor
    }
    
    lazy var tagImageView = UIImageView().then { imageView in
        imageView.image = R.image.new_book_list_add()
    }
    
    lazy var titleLabel = UILabel().then { label in
        label.text = "添加书籍"
        label.textColor = .x046626
        label.font = .xRegular(14)
    }
    
    lazy var countLabel = UILabel().then { label in
        label.text = "0/10"
        label.textColor = .x999999
        label.font = .xRegular(12)
    }
    
    lazy var button = UIButton().then { btn in
        btn.backgroundColor = .clear
        btn.addTarget(self, action: #selector(selectBook(_:)), for: .touchUpInside)
    }
}

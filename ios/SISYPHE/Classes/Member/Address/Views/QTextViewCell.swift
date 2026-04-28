//
//  QAddressTextViewCell.swift
//  SISYPHE
//
//  Created by 西西弗文化传播有限公司 on 2019/11/18.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//


import class RxSwift.DisposeBag
import UIKit

class QTextViewCell: UITableViewCell {
    var disposeBag = DisposeBag()

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        
        viewLayout()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    override func prepareForReuse() {
        super.prepareForReuse()
        disposeBag = DisposeBag()
    }
    
    // MARK: - viewLayout
    func viewLayout() {
        contentView.addSubview(bgView)
        bgView.snp.makeConstraints { (make) in
            make.top.left.equalTo(16)
            make.height.equalTo(160)
            make.bottom.equalTo(-16)
            make.right.equalTo(-16)
        }
        
        self.bgView.addSubview(self.titleLabel)
        self.titleLabel.snp.makeConstraints { (maker) in
            maker.leading.equalToSuperview().offset(6)
            maker.top.equalToSuperview().offset(12)
        }
        
        bgView.addSubview(textView)
        self.textView.snp.makeConstraints { maker in
            maker.top.left.equalTo(self.titleLabel)
            maker.trailing.equalToSuperview().offset(-8)
            maker.bottom.equalToSuperview().offset(-16)
            maker.height.equalTo(64).priority(999)
        }
        
        bgView.addSubview(placeholdLabel)
        placeholdLabel.snp.makeConstraints { (make) in
            make.top.equalTo(textView)
            make.left.equalTo(textView).offset(8)
        }

        bgView.addSubview(countLabel)
        countLabel.snp.makeConstraints { (make) in
            make.right.equalTo(-12)
            make.width.equalTo(100)
            make.bottom.equalTo(-12)
        }
    }
    
    // MARK: - lazy properties
    lazy var titleLabel: UILabel = {
        let view = UILabel()
        view.font = UIFont.xLight(14)
        view.textColor = .x7A7A7A
        view.numberOfLines  = 1
        return view
    }()
    
    lazy var bgView: UIView = {
        let view = UIView()
        view.backgroundColor = .xFAFAFA
        view.layer.cornerRadius = 4
        return view
    }()
    
    lazy var placeholdLabel: UILabel = {
        let view = UILabel()
        view.font = .xLight(12)
        view.textColor = .x7A7A7A
        view.numberOfLines  = 2
        view.text = R.string.localizable.addressLocationDetailPlaceHolder()
        return view
    }()
    
    lazy var countLabel: UILabel = {
        let view = UILabel()
        view.font = .xLight(12)
        view.textAlignment = .right
        view.textColor = .x7A7A7A
        view.numberOfLines  = 1
        view.textAlignment = .right
        view.text = "0/100"
        return view
    }()
    
    lazy var textView: UITextView = {
        let view = UITextView()
        view.font = .xRegular(15)
        view.textColor = .xBlack(0.85)
        view.backgroundColor = .clear
        view.textContainerInset = UIEdgeInsets(top: 0, left: 0, bottom: 0, right: 0)
        return view
    }()

}

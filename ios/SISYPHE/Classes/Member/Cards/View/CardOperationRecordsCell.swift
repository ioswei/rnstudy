//
//  CardOperationRecordsCell.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2022/4/7.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//


import class RxSwift.DisposeBag
import let SiSYPHEBase.QWidthScreen
import UIKit


let kCardRecordsCellScale:CGFloat = 0.4
class CardOperationRecordsCell: UITableViewCell {
    
    lazy var titleLabel = UILabel().then { (label) in
        label.font = .xRegular(14)
        label.textColor = .black
        label.textAlignment = .center
    }
    
    lazy var describeLabel = UILabel().then { (label) in
        label.font = .xRegular(12)
        label.textColor = .x666666
        label.textAlignment = .right
        label.textAlignment = .center
    }
    
    lazy var seperator = UIView().then { (view) in
        view.backgroundColor = .xE5E5E5
    }
    
    var disposeBag = DisposeBag()
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.selectionStyle = .none
        self.viewLayout()
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    override func prepareForReuse() {
        super.prepareForReuse()
        self.disposeBag = DisposeBag()
    }
    
    func viewLayout() {
        self.contentView.addSubview(self.seperator)
        self.seperator.snp.makeConstraints { (maker) in
            maker.leading.equalToSuperview().offset(16)
            maker.trailing.equalToSuperview().offset(-16)
            maker.height.equalTo(0.5)
            maker.bottom.equalToSuperview()
        }
        
        self.contentView.addSubview(self.titleLabel)
        self.titleLabel.snp.makeConstraints { (maker) in
            maker.left.equalToSuperview()
            maker.centerY.equalToSuperview()
            maker.width.equalTo(QWidthScreen * kCardRecordsCellScale)
        }
        
        self.contentView.addSubview(self.describeLabel)
        self.describeLabel.snp.makeConstraints { (maker) in
            maker.left.equalTo(self.titleLabel.snp.right)
            maker.centerY.equalTo(self.titleLabel)
            maker.right.equalToSuperview()
        }
    }
}


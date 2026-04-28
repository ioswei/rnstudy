//
//  QTableCell.swift
//  SISYPHE
//
//  Created by 西西弗文化传播有限公司 on 2019/11/7.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//

import enum SiSYPHEBase.VerticalAlignment
import class SiSYPHEBase.SISLabel
import UIKit


class QTableCell: UITableViewCell {
    var titlePostionTop:CGFloat = 0.0 {
        willSet {
            titleLabel.snp.remakeConstraints { (make) in
                make.centerX.equalToSuperview()
                make.top.equalTo(newValue)
            }
        }
    }
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        
        viewLayout()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    //MARK: - viewLayout
    func viewLayout() {
        self.contentView.addSubview(titleLabel)
        titleLabel.snp.makeConstraints { (make) in
            make.bottom.equalTo(-20.fit)
            make.centerX.equalToSuperview()
            make.width.equalTo(15.fit)
        }
        
        self.contentView.addSubview(iconView)
        iconView.snp.makeConstraints { (make) in
            make.centerY.equalTo(titleLabel)
            make.width.height.equalTo(14.fit)
            make.left.equalTo(titleLabel.snp.right).offset(10.fit)
        }
    }
    
    // MARK: - lazy properties
    lazy var titleLabel: UILabel = {
        let view = UILabel()
        view.textColor = .xBlack(0.65)
        view.font = .xRegular(15)
        view.textAlignment = .center
        
        return view
    }()
    
    lazy var iconView: UIImageView = {
        let view = UIImageView()
        view.contentMode = .scaleAspectFill
        view.clipsToBounds = true
        
        return view
    }()
}


class QTableSheetCell: UITableViewCell {
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.viewLayout()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    //MARK: - viewLayout
    func viewLayout() {
        self.contentView.addSubview(self.titleLabel)
        self.titleLabel.snp.makeConstraints { (make) in
            make.bottom.equalTo(-20)
            make.top.equalTo(20)
            make.height.equalTo(22)
            make.centerX.equalToSuperview()
        }
        
        self.contentView.addSubview(self.lineView)
        self.lineView.snp.makeConstraints { make in
            make.bottom.equalTo(-0.5)
            make.right.left.equalToSuperview()
            make.height.equalTo(0.5)
        }
    }
    
    // MARK: - lazy properties
    lazy var titleLabel: SISLabel = {
        let view = SISLabel()
        view.textColor = .xBlack(0.65)
        view.font = .xRegular(15)
        view.verticalAlignment = .VerticalAlignmentMiddle
        view.textAlignment = .center
        
        return view
    }()
    
    lazy var lineView = UIView().then { view in
        view.backgroundColor = UIColor(hex: 0xeeeeee)
    }
}

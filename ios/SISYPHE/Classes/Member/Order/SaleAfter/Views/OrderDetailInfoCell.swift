//
//  QOrderDetailInfoCell.swift
//  SISYPHE
//
//  Created by 西西弗文化传播有限公司 on 2019/11/20.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//
import let SiSYPHEBase.kMargin
import UIKit

class OrderDetailInfoCell: UITableViewCell {
    var topSpace:CGFloat = 20.fit {
        willSet {
           
        }
    }
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        
        viewLayout()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    // MARK: - viewLayout
    func viewLayout() {
        selectionStyle = .none
        
        contentView.addSubview(infoLabel)
        infoLabel.snp.makeConstraints { (make) in
           make.top.equalTo(kMargin)
            make.left.equalTo(kMargin)
            make.right.equalTo(-kMargin)
            make.bottom.right.equalTo(-kMargin)
        }
        
        contentView.addSubview(lineView)
        lineView.snp.makeConstraints { (make) in
            make.bottom.equalTo(0)
            make.right.equalTo(-kMargin)
            make.left.equalTo(kMargin)
            make.height.equalTo(0.5)
        }
    }
    
    // MARK: - lazy properties
    lazy var infoLabel: UILabel = {
        let view = UILabel()
        view.font = .xLight(14)
        view.textColor = UIColor.black
        view.numberOfLines = 0
        
        return view
    }()
    
    lazy var lineView: UIImageView = {
        let view = UIImageView()
        view.contentMode = .scaleAspectFill
        view.clipsToBounds = true
        view.backgroundColor = .xE5E5E5
        
        return view
    }()

}

//
//  BlessTextEditCell.swift
//  SISYPHE
//
//  Created by awl on 2022/7/19.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class BlessTextEditCell: UITableViewCell {
    
    static var cell_height: CGFloat = 93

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
        self.backgroundColor = UIColor.clear
        viewLayout()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func viewLayout() {
        contentView.addSubview(bgView)
        bgView.snp.makeConstraints { (make) in
            make.left.equalTo(16)
            make.right.equalTo(-16)
            make.top.equalTo(0)
            make.height.equalTo(60)
            make.bottom.equalTo(-33)
        }
        bgView.addSubview(textView)
        textView.snp.makeConstraints { (make) in
            make.top.left.right.bottom.equalToSuperview()
        }
        contentView.addSubview(countLabel)
        countLabel.snp.makeConstraints { (make) in
            make.right.equalTo(-16)
            make.width.equalTo(100)
            make.bottom.equalTo(-12)
        }
    }
    
    lazy var bgView: UIView = {
        let view = UIView()
        view.backgroundColor = .clear
        view.si.viewRadius(4)
        view.layer.borderWidth = 0.5
        view.layer.borderColor = UIColor.adapterColor("#DBC7A3").cgColor
        return view
    }()
    
    lazy var countLabel: UILabel = {
        let view = UILabel()
        view.font = .xLight(12)
        view.textAlignment = .right
        view.textColor = .x7A7A7A
        view.numberOfLines  = 1
        view.textAlignment = .right
        view.text = "0/40"
        return view
    }()
    lazy var textView: TextViewMaster = {
        let view = TextViewMaster()
        view.font = .sMedium12
        view.textColor = UIColor.adapterColor("#333333")
        view.backgroundColor = .clear
        view.cornerRadius = 4
        view.textContainerInset = UIEdgeInsets(top: 10, left: 7, bottom: 16, right: 7)
        return view
    }()

}

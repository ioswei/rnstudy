//
//  WinWillIntroduceCell.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/11/8.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import SnapKit
import Then

class WinWillIntroduceCell: UITableViewCell {
    
    let introduceImageView = UIImageView().then { imageView in
        imageView.contentMode = .scaleAspectFill
        imageView.clipsToBounds = true
    }
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.selectionStyle = .none
        self.backgroundColor = .clear
        self.contentView.addSubview(self.introduceImageView)
        self.introduceImageView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}

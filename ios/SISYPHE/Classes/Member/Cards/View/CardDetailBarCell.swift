//
//  CardDetailBarCell.swift
//  SISYPHE
//
//  Created by awl on 2022/8/23.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//
import let SiSYPHEBase.kMargin
import let SiSYPHEBase.QWidthScreen
import UIKit
import SnapKit


class CardDetailBarCell: UITableViewCell {

    static let barHight: CGFloat = 36.fit
    
    static func viewHeight() -> CGFloat {
        return CardDetailBarCell.barHight + 30 + 8.0
    }

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.backgroundColor = UIColor.clear
        self.selectionStyle = .none
        self.clipsToBounds = true
        contentView.addSubview(barContentView)
        barContentView.snp.makeConstraints { make in
            make.left.equalTo(kMargin)
            make.right.equalTo(-kMargin)
            make.top.equalToSuperview()
            make.height.equalTo(68)
        }
        barContentView.addSubview(barImageView)
        
        barImageView.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: QWidthScreen - (16 + 40) * 2, height: CardDetailBarCell.barHight))
            make.centerX.equalToSuperview()
            make.centerY.equalToSuperview()
        }

    }
    
    var codeNumber = "" {
        didSet {
            if codeNumber.count > 0 {
                self.barImageView.image = UIImage.generateBarCode(
                    messgae: codeNumber, width: QWidthScreen - (16 + 40) * 2, height: CardDetailBarCell.barHight)
            }
        }
    }
    
    lazy var barContentView = UIView().then { view in
        view.backgroundColor = UIColor.white
        view.cornerRadius = 4.0
    }
    
    let barImageView = UIImageView().then { imageView in
        imageView.backgroundColor = .white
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

}

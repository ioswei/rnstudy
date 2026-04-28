//
//  LifeLibrarySubTitleCell.swift
//  SISYPHE
//
//  Created by blank on 2023/4/13.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//


import let SiSYPHEBase.QWidthScreen
import UIKit

class LifeLibrarySubTitleCell: UITableViewCell {

    static let lineWidth:CGFloat = (QWidthScreen - 66 - 67*2 - 14*2)/2
    
    var titleTop:CGFloat = 14.0 {
        didSet {
            if oldValue == titleTop {
                return
            }
            self.titleLabel.snp.updateConstraints { make in
                make.top.equalTo(titleTop)
            }
        }
    }
    
    override func awakeFromNib() {
        super.awakeFromNib()
        // Initialization code
    }

    override func setSelected(_ selected: Bool, animated: Bool) {
        super.setSelected(selected, animated: animated)

        // Configure the view for the selected state
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.selectionStyle = .none
        clipsToBounds = true      
        self.backgroundColor = .white
        setUpUI()
    }
    
    private func setUpUI() {
        self.contentView.addSubview(titleLabel)
        self.contentView.addSubview(leftView)
        self.contentView.addSubview(rightView)
        
        self.titleLabel.snp.makeConstraints { make in
            make.top.equalTo(self.titleTop)
            make.centerX.equalToSuperview()
            make.bottom.equalToSuperview().offset(-15)
        }
        
        self.leftView.snp.makeConstraints { make in
//            make.size.equalTo(CGSize(width: LifeLibrarySubTitleCell.lineWidth, height: 1.5))
            make.centerY.equalTo(self.titleLabel.snp.centerY)
            make.right.equalTo(self.titleLabel.snp.left).offset(-14)
        }
        
        self.rightView.snp.makeConstraints { make in
//            make.size.equalTo(self.leftView.snp.size)
            make.centerY.equalTo(self.titleLabel.snp.centerY)
            make.left.equalTo(self.titleLabel.snp.right).offset(14)
        }
    }
//    library_left_line library_right_line
    private lazy var titleLabel = UILabel().then { label in
        label.text = "更多推荐"
        label.textColor = .x333333
        label.font = .xMedium(15.fit)
    }
    
    private lazy var leftView = UIImageView().then { view in
        view.image = R.image.library_left_line()
//        view.frame = CGRect(x: 0, y: 0, width: LifeLibrarySubTitleCell.lineWidth, height: 1.5)
//        view.alpha = 0.4
//        // fillCode
//        var bglayer = CAGradientLayer()
//        bglayer = bglayer.gradientLayer(startColor: UIColor.adapterColor("#ECF4F2", 0), endColor: UIColor.adapterColor("#F4C68C"), direction: .leftToRight)
//        bglayer.frame = view.bounds
//        view.layer.addSublayer(bglayer)
    }
    
    private lazy var rightView = UIImageView().then { view in
        view.image = R.image.library_right_line()
//        view.frame = CGRect(x: 0, y: 0, width: LifeLibrarySubTitleCell.lineWidth, height: 1.5)
//        view.alpha = 0.4
//        // fillCode
//        var bglayer = CAGradientLayer()
//        bglayer = bglayer.gradientLayer(startColor: UIColor.adapterColor("#F4C68C"), endColor: UIColor.adapterColor("#ECF4F2", 0), direction: .leftToRight)
//        bglayer.frame = view.bounds
//        view.layer.addSublayer(bglayer)
    }
}

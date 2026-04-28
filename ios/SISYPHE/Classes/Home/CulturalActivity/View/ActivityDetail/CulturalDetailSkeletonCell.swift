//
//  CulturalDetailSkeletonCell.swift
//  SISYPHE
//
//  Created by Link on 2021/11/4.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class CulturalDetailSkeletonCell: UITableViewCell {
    override func awakeFromNib() {
        super.awakeFromNib()
        // Initialization code
    }

    override func setSelected(_ selected: Bool, animated: Bool) {
        super.setSelected(selected, animated: animated)

        // Configure the view for the selected state
    }

    func layoutSkeletonView() {
        isSkeletonable = true
        contentView.backgroundColor = .white

        let view1 = UIView()
        view1.isSkeletonable = true
        contentView.addSubview(view1)
        view1.snp.makeConstraints { make in
            make.left.right.top.equalTo(0)
            make.height.equalTo(220)
        }

        let view2 = UIView()
        view2.isSkeletonable = true
        contentView.addSubview(view2)
        view2.cornerRadius = 10
        view2.snp.makeConstraints { make in
            make.left.equalTo(16)
            make.top.equalTo(view1.snp.bottom).offset(21)
            make.height.equalTo(20)
            make.width.equalTo(62)
        }

        let view3 = UIView()
        view3.isSkeletonable = true
        contentView.addSubview(view3)
        view3.snp.makeConstraints { make in
            make.left.equalTo(91)
            make.right.equalTo(-17)
            make.top.equalTo(view1.snp.bottom).offset(21)
            make.height.equalTo(20)
        }

        let view4 = UIView()
        view4.isSkeletonable = true
        contentView.addSubview(view4)
        view4.snp.makeConstraints { make in
            make.left.equalTo(16)
            make.right.equalTo(-86)
            make.top.equalTo(view2.snp.bottom).offset(9)
            make.height.equalTo(20)
        }

        let view5 = UIView()
        view5.isSkeletonable = true
        contentView.addSubview(view5)
        view5.snp.makeConstraints { make in
            make.left.equalTo(16)
            make.top.equalTo(view4.snp.bottom).offset(18)
            make.height.equalTo(72)
            make.width.equalTo(88)
        }

        let view6 = UIView()
        view6.isSkeletonable = true
        contentView.addSubview(view6)
        view6.snp.makeConstraints { make in
            make.left.equalTo(view5.snp.right).offset(12)
            make.top.equalTo(view4.snp.bottom).offset(18)
            make.height.equalTo(72)
            make.width.equalTo(88)
        }

        let view7 = UIView()
        view7.isSkeletonable = true
        contentView.addSubview(view7)
        view7.snp.makeConstraints { make in
            make.left.equalTo(view6.snp.right).offset(12)
            make.top.equalTo(view4.snp.bottom).offset(18)
            make.height.equalTo(72)
            make.width.equalTo(88)
        }

        let view8 = UIView()
        view8.isSkeletonable = true
        contentView.addSubview(view8)
        view8.snp.makeConstraints { make in
            make.left.equalTo(view7.snp.right).offset(12)
            make.top.equalTo(view4.snp.bottom).offset(18)
            make.height.equalTo(72)
            make.width.equalTo(88)
        }

        let view9 = UIView()
        view9.isSkeletonable = true
        contentView.addSubview(view9)
        view9.snp.makeConstraints { make in
            make.left.equalTo(16)
            make.right.equalTo(-143)
            make.top.equalTo(view8.snp.bottom).offset(16)
            make.height.equalTo(20)
        }

        let view10 = UIView()
        view10.backgroundColor = UIColor.adapterColor("#f5f5f5")
        contentView.addSubview(view10)
        view10.snp.makeConstraints { make in
            make.left.equalTo(16)
            make.right.equalTo(-16)
            make.top.equalTo(view9.snp.bottom).offset(12)
            make.height.equalTo(0.5)
        }

        let view11 = UIView()
        view11.isSkeletonable = true
        contentView.addSubview(view11)
        view11.snp.makeConstraints { make in
            make.left.equalTo(16)
            make.right.equalTo(-143)
            make.top.equalTo(view10.snp.bottom).offset(16)
            make.height.equalTo(20)
        }

        let view12 = UIView()
        view12.isSkeletonable = true
        contentView.addSubview(view12)
        view12.snp.makeConstraints { make in
            make.left.equalTo(16)
            make.right.equalTo(-75)
            make.top.equalTo(view11.snp.bottom).offset(16)
            make.height.equalTo(10)
        }

        let view13 = UIView()
        view13.isSkeletonable = true
        contentView.addSubview(view13)
        view13.cornerRadius = 14
        view13.snp.makeConstraints { make in
            make.right.equalTo(-16)
            make.top.equalTo(view10.snp.bottom).offset(22)
            make.height.width.equalTo(28)
        }

        let view14 = UIView()
        view14.isSkeletonable = true
        contentView.addSubview(view14)
        view14.snp.makeConstraints { make in
            make.right.equalTo(-16)
            make.top.equalTo(view13.snp.bottom).offset(5)
            make.height.equalTo(9)
            make.width.equalTo(28)
        }

        let view15 = UIView()
        view15.isSkeletonable = true
        contentView.addSubview(view15)
        view15.snp.makeConstraints { make in
            make.left.equalTo(16)
            make.top.equalTo(view12.snp.bottom).offset(9)
            make.height.equalTo(10)
            make.width.equalTo(137)
        }

        let view16 = UIView()
        view16.backgroundColor = UIColor.adapterColor("#f5f5f5")
        contentView.addSubview(view16)
        view16.snp.makeConstraints { make in
            make.left.right.equalTo(0)
            make.top.equalTo(view15.snp.bottom).offset(18)
            make.height.equalTo(8)
        }

        let view17 = UIView()
        view17.isSkeletonable = true
        contentView.addSubview(view17)
        view17.snp.makeConstraints { make in
            make.left.equalTo(16)
            make.top.equalTo(view16.snp.bottom).offset(16)
            make.height.equalTo(20)
            make.width.equalTo(64)
        }

        let view18 = UIView()
        view18.isSkeletonable = true
        contentView.addSubview(view18)
        view18.snp.makeConstraints { make in
            make.left.equalTo(16)
            make.right.equalTo(-16)
            make.top.equalTo(view17.snp.bottom).offset(12)
            make.height.equalTo(207)
            make.bottom.equalTo(0)
        }
    }

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        layoutSkeletonView()
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}

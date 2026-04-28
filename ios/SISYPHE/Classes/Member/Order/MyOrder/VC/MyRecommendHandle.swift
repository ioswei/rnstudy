//
//  MyRecommendHandle.swift
//  SISYPHE
//
//  Created by AWL on 2020/12/4.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//
import let SiSYPHEBase.kMargin
import UIKit

class MyRecommendHandle: NSObject {

    static func sectionheaderView() -> UIView {
        let headerVew = UIView()

        let lable = UILabel().then { (lable) in
            lable.font = .xRegular(14)
            lable.text = "为您推荐"
            lable.textColor = UIColor.black
        }

        let leftLineView = UIImageView().then { (view) in
            view.image = R.image.left_line()
            view.alpha = 0.6
        }

        let rightLineView = UIImageView().then { (view) in
            view.image = R.image.right_line()
            view.alpha = 0.6
        }

        headerVew.addSubview(lable)
        headerVew.addSubview(leftLineView)
        headerVew.addSubview(rightLineView)

        lable.snp.makeConstraints { (make) in
            make.centerX.equalToSuperview()
            make.height.equalTo(22)
            make.top.equalTo(20)
            make.bottom.equalTo(-12)
        }
        leftLineView.snp.makeConstraints { (make) in
            make.centerY.equalTo(lable)
            make.height.equalTo(1)
            make.right.equalTo(lable.snp.left).offset(-26)
            make.left.equalTo(kMargin)
        }

        rightLineView.snp.makeConstraints { (make) in
            make.centerY.height.equalTo(leftLineView)
            make.right.equalTo(-kMargin)
            make.left.equalTo(lable.snp.right).offset(26)
        }
        return headerVew
    }
}

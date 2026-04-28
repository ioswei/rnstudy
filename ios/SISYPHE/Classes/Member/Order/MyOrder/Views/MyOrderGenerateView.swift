//
//  OrderGenerateView.swift
//  SISYPHE
//
//  Created by AWL on 2020/7/13.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QWidthScreen
import let SiSYPHEBase.kMargin
import UIKit


struct MyOrderGenerateView {

    static func generateDetailHeaderView(_ title: String, _ status: String, _ color: UIColor) -> UIView {

        let headerView = UIView(frame: CGRect(x: 0, y: 0, width: QWidthScreen, height: kPackageH)).then { (view) in

            let titleLbl = PaddingLabel()
            titleLbl.backgroundColor  = UIColor.white
            titleLbl.textColor = UIColor.black
            titleLbl.font = .xRegular(14)
            titleLbl.text = title
            titleLbl.textInsets = UIEdgeInsets(top: 0, left: kMargin, bottom: 0, right: 0)
            view.addSubview(titleLbl)
            titleLbl.snp.makeConstraints { (make) in
                make.left.right.bottom.equalToSuperview()
                make.top.equalTo(8)
            }

            let statusLbl = UILabel.label(.xRegular(14), textColor: color, text: status)
            view.addSubview(statusLbl)
            statusLbl.snp.makeConstraints { (make) in
                make.right.equalTo(-kMargin)
                make.centerY.equalTo(titleLbl)
            }

            let lineView = UIView()
            lineView.backgroundColor = .xF0F0F0
            view.addSubview(lineView)
            lineView.snp.makeConstraints { make in
                make.bottom.equalToSuperview()
                make.left.right.equalToSuperview()
                make.height.equalTo(1)
            }

        }
        return headerView
    }
    ///带下划线的头部
    static func generateLineHeaderView() -> UIView {

        let headerView = UIView(frame: CGRect(x: 0, y: 0, width: QWidthScreen, height: 8)).then {

            $0.backgroundColor = UIColor.white

            let lineView = UIView()
            lineView.backgroundColor = .xE5E5E5

            $0.addSubview(lineView)
            lineView.snp.makeConstraints { (make) in
                make.left.equalTo(kMargin)
                make.right.equalTo(-kMargin)
                make.height.equalTo(0.5)
                make.top.equalToSuperview()
            }
        }
        return headerView
    }

    static func generateDetailFooterView(_ title: String) -> UIView {

        let footerView = UIView().then { (make) in
            make.backgroundColor = UIColor.white
            let lineView = UIView()
            lineView.backgroundColor = .xF0F0F0
            make.addSubview(lineView)

            lineView.snp.makeConstraints { (make) in
                make.left.equalTo(kMargin)
                make.right.equalTo(-kMargin)
                make.height.equalTo(0.5)
                make.top.equalToSuperview()
            }

            let btn = UIButton()
            btn.setTitleColor(UIColor.black, for: .normal)
            btn.titleLabel?.font = .xRegular(14)
            btn.cornerRadius = 4
            btn.borderColor = .xBFBFBF
            btn.borderWidth = kMyOrderBtnLineW
            btn.setTitle(title, for: .normal)
            btn.tag = 101

            make.addSubview(btn)
            btn.snp.makeConstraints { (make) in
                make.right.equalTo(-kMargin)
                make.height.equalTo(32)
                make.width.equalTo(80)
                make.centerY.equalToSuperview()
            }

        }

        return footerView
    }

}

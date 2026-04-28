//
//  VirtualStoreNoOpenViewController.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/4/2.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//


import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QHeightScreen
import UIKit

class VirtualStoreNoOpenViewController: SBaseViewController {
    override var preferredStatusBarStyle: UIStatusBarStyle {
        return .lightContent
    }
    
    override func viewDidLoad() {
        super.viewDidLoad()
        self.customNavBarView.backgroundColor = .clear
        self.customNavBarView.leftButton.setImage( EFIconFontSisypheTool.imageBackColor(.white), for: .normal)
        self.view.backgroundColor = .white
        self.view.insertSubview(self.backgroundImageView, belowSubview: self.customNavBarView)
        self.backgroundImageView.snp.makeConstraints { (maker) in
            maker.edges.equalToSuperview()
        }
        self.view.addSubview(self.textImageView)
        self.textImageView.snp.makeConstraints { (maker) in
            maker.left.equalTo((118/3.0))
            maker.size.equalTo(CGSize.init(width: (663/3.0).fit, height: (704/3.0).fit))
            maker.bottom.equalTo(-((141-34)/3.0+QHeightBottom))
        }
    }
    
    lazy var backgroundImageView: UIImageView = {
        let backgroundImageView = UIImageView()
        backgroundImageView.contentMode = .scaleAspectFill
        backgroundImageView.clipsToBounds = true
        backgroundImageView.si.setOSSImage("store_noopen")
        return backgroundImageView
    }()
    
    lazy var textImageView: UIImageView = {
        let textImageView = UIImageView()
        textImageView.contentMode = .scaleAspectFill
        textImageView.clipsToBounds = true
        textImageView.si.setOSSImage("store_noopen_txt")
        return textImageView
    }()
}

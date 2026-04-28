//
//  QAfterSubmitDoneViewController.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2020/7/10.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import var SiSYPHEBase.NavBarHeight
import SiSYPHEUrlRoutes
import UIKit
import SnapKit


///售后提交完成
class QAfterSubmitDoneViewController: SBaseViewController {
    
    override func viewDidLoad() {
        super.viewDidLoad()
        self.viewLayout()
    }
    
    let statusImageView = UIImageView().then { imageView in
        imageView.image = R.image.sale_after_icon()
        imageView.contentMode = .scaleAspectFill
    }
    
    func viewLayout(){
        self.view.backgroundColor = .white
        self.customTitle = "售后申请"
        self.customRightIcon = EFIconFontSisypheTool.imageIMIcon()
        self.customNavBarView.rightButtonHidden = true
        self.view.addSubview(statusImageView)
        self.view.addSubview(titleLabel)
        self.view.addSubview(desLabel)
        self.view.addSubview(self.backButton)
        self.desLabel.si.lineHeight(20)
        self.backButton.addTarget(self, action: #selector(backAction), for: .touchUpInside)
        
        self.statusImageView.snp.makeConstraints { (make) in
            make.top.equalTo(NavBarHeight+48)
            make.centerX.equalToSuperview()
            make.height.width.equalTo(93)
        }
        self.titleLabel.snp.makeConstraints { (make) in
            make.top.equalTo(statusImageView.snp.bottom).offset(36)
            make.left.equalTo(24)
            make.right.equalTo(-24)
        }
        self.desLabel.snp.makeConstraints { (make) in
            make.top.equalTo(self.titleLabel.snp.bottom).offset(24)
            make.left.right.equalTo(self.titleLabel)
        }
        self.backButton.snp.makeConstraints { (make) in
            make.top.equalTo(self.desLabel.snp.bottom).offset(56)
            make.centerX.equalToSuperview()
            make.size.equalTo(CGSize(width: 80, height: 30))
        }
    }
    
    // MARK: - func
    @objc func backAction() {
        self.leftAction()
    }
    
    // MARK: - lazy properties
//    lazy var topView: UILabel = {
//        let view = UILabel()
//        view.backgroundColor = .xFAFAFA
//        return view
//    }()
    
    lazy var titleLabel: UILabel = {
        let view = UILabel()
        view.font = .xMedium(18)
        view.textColor = UIColor.adapterColor("#000000").withAlphaComponent(1.0)
        view.numberOfLines  = 1
        view.textAlignment = .center
        view.text = "售后申请已提交"
        return view
    }()
    
    lazy var desLabel: UILabel = {
        let view = UILabel()
        view.font = .xRegular(13)
        view.lineBreakMode = .byTruncatingTail
        view.textColor = .x999999
        view.numberOfLines  = 3
        view.textAlignment = .center
        view.text = "您的售后申请已提交，请耐心等待客服审核处理。很抱歉给您带来不便，如有疑问请咨询客服。谢谢。"
        return view
    }()
    
    lazy var backButton = UIButton().then { (button) in
        button.backgroundColor = .clear
        button.layer.borderColor = UIColor.xCCCCCC.cgColor
        button.layer.borderWidth = 0.6
        button.layer.cornerRadius = 4
        button.clipsToBounds = true
        button.titleLabel?.font = .xRegular(14)
        button.setTitle("返回订单", for: .normal)
        button.contentEdgeInsets = UIEdgeInsets(top: 0, left: 0, bottom: 0, right: 0)
        button.setTitleColor(.x333333, for: .normal)
    }
    
    // MARK: - override
    override func rightAction() {
        CommonAlertView.exp_show("联系客服", "\(QInfo.customerMobile)", "取消", "确认") { (confirm) -> () in
            if confirm {
                UIApplication.shared.open(URL(string: "tel:\(QInfo.customerMobile)")!)
            }
        }
    }
    
    override func leftAction() {
        for vc in self.navigationController!.viewControllers {
            if (vc.isKind(of: MyOrderDetailVC.self)) {
                if let orderManagerVC = vc as? MyOrderDetailVC {
                    orderManagerVC.refresh()
                    self.navigationController?.popToViewController(orderManagerVC, animated: true)
                    return
                }
            }
        }
        routeToURL(SiSYPHEURLPathMap.routeMyOrderListVC.rawValue)
    }
}

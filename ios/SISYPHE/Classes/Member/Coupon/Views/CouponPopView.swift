//
//  CouponPopView.swift
//  SISYPHE
//
//  Created by 王科茗 on 2024/3/13.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//


import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QWidthScreen
import UIKit

enum CouponPopType: Int {
    case changeCode = 0
    case coupon = 1
    case giftRecord = 2
}
class CouponPopView: UIButton {
    var clickPopBlock: ((CouponPopType) -> Void)?

    lazy var backImageView = UIImageView().then { view in
        view.image = UIImage.init(named: "Coupon_pop_back")
        view.isUserInteractionEnabled = true
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        layoutUI()
    }
    
    func showPop() {
        self.frame = CGRect.init(x: 0, y: 0, width: QWidthScreen, height: QHeightScreen)
        guard let window = QMainWindow else { return }
        window.addSubview(self)
    }
    
    @objc func dismissPop() {
        self.removeFromSuperview()
    }
    
    @objc func clickCellAction(sender: UIButton) {
        self.clickPopBlock?(CouponPopType.init(rawValue: sender.tag) ?? .changeCode)
        self.dismissPop()
    }
    
    func layoutUI() {
        self.addTarget(self, action: #selector(dismissPop), for: .touchUpInside)
        addSubviews([backImageView])
        backImageView.snp.makeConstraints { make in
            make.right.equalTo(-6)
            make.top.equalTo(NavBarHeight-13)
            make.size.equalTo(CGSize(width: 154, height: 154))
        }
        
        let titleArr = ["兑换码","送TA优惠券","赠送记录"]
        let imageArr = ["Coupon_changecode","Coupon_coupon","Coupon_history"]
        for (index,title) in titleArr.enumerated() {
            let cell = CouponPopCellView()
            cell.configData(imageName: imageArr[index], titleName: title)
            backImageView.addSubview(cell)
            cell.snp.makeConstraints { make in
                make.left.equalTo(4)
                make.right.equalTo(-4)
                make.top.equalTo(15+44*index)
            }
            if index == 2 {
                cell.lineView.isHidden = true
            }
            cell.tag = index
            cell.addTarget(self, action: #selector(clickCellAction), for: .touchUpInside)
        }
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}

class CouponPopCellView: UIButton {
    lazy var iconView = UIImageView().then { view in
    }
    
    lazy var titleL = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(14), title: "", fontColor: .xBlack(1.0))
    }
    
    lazy var lineView = UIView().then { view in
        view.backgroundColor = .xF0F0F0
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        layoutUI()
    }
    
    func configData(imageName:String, titleName:String) {
        iconView.image = UIImage.init(named: imageName)
        titleL.text = titleName
    }
    
    func layoutUI() {
        addSubviews([iconView, titleL, lineView])
        iconView.snp.makeConstraints { make in
            make.left.equalTo(16)
            make.centerY.equalToSuperview()
            make.height.width.equalTo(18)
        }
        
        titleL.snp.makeConstraints { make in
            make.left.equalTo(iconView.snp.right).offset(6)
            make.centerY.equalToSuperview()
        }
        
        lineView.snp.makeConstraints { make in
            make.left.equalTo(10)
            make.right.equalTo(-10)
        }
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}

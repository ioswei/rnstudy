//
//  CouponChangeVC.swift
//  SISYPHE
//
//  Created by 王科茗 on 2023/10/20.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//


import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QWidthScreen
import UIKit

import RxCocoa
import RxDataSources
import SnapKit
import Then

class CouponChangeVC: SBaseViewController {
    var viewModel = CouponViewModel()
    
    override func viewDidLoad() {
        super.viewDidLoad()
        self.customTitle = "兑换优惠券"
        layoutUI()
    }
    
    func layoutUI() {
        view.addSubview(contentView)
        contentView.snp.makeConstraints { make in
            make.top.equalTo(NavBarHeight)
            make.left.right.bottom.equalToSuperview()
        }
        
        contentView.addSubview(inputFiledView)
        inputFiledView.frame = CGRect(x: 16, y: 28, width: QWidthScreen-32, height: 44)
        inputFiledView.addShadow(ofColor: .adapterColor("#AFAFAF", 0.31),radius: 4,offset: CGSize(width: 0, height: 2))
        
        contentView.addSubview(changeButton)
        changeButton.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 162, height: 44))
            make.top.equalTo(inputFiledView.snp.bottom).offset(44)
            make.centerX.equalToSuperview()
        }
        
        contentView.addSubview(infoView)
        infoView.snp.makeConstraints { make in
            make.top.equalTo(changeButton.snp.bottom).offset(48)
            make.left.equalTo(16)
            make.right.equalTo(-16)
        }
        
        let titleLabel = UILabel()
        titleLabel.qk.setProperty(font: .xMedium(14.fit), title: "兑换说明：", fontColor: .black)
        infoView.addSubview(titleLabel)
        titleLabel.snp.makeConstraints { make in
            make.left.equalTo(12.fit)
            make.top.equalTo(14.fit)
            make.height.equalTo(20.fit)
        }
        
        let oneLabel = UILabel()
        oneLabel.qk.setProperty(font: .xRegular(12.fit), title: "1.同一兑换码仅可兑换一次，兑换成功后，兑换码将失效", fontColor: .black)
        infoView.addSubview(oneLabel)
        oneLabel.snp.makeConstraints { make in
            make.left.equalTo(12.fit)
            make.top.equalTo(titleLabel.snp.bottom).offset(8.fit)
        }
        
        let twoLabel = UILabel()
        twoLabel.qk.setProperty(font: .xRegular(12.fit), title: "2.兑换码仅可在有效期内兑换，超过有效期将无法兑换", fontColor: .black)
        infoView.addSubview(twoLabel)
        twoLabel.snp.makeConstraints { make in
            make.left.equalTo(12.fit)
            make.top.equalTo(oneLabel.snp.bottom).offset(8.fit)
        }
        
        let threeLabel = UILabel()
        threeLabel.qk.setProperty(font: .xRegular(12.fit), title: "", fontColor: .black)
        infoView.addSubview(threeLabel)
        threeLabel.snp.makeConstraints { make in
            make.left.equalTo(12.fit)
            make.top.equalTo(twoLabel.snp.bottom).offset(8.fit)
            make.bottom.equalTo(-12.fit)
        }
        threeLabel.attributedText = "3.兑换成功后的优惠券，可前往底部导航“我的”-优惠券查看".masString(masString: "“我的”-优惠券", color: .x046626, font: .xMedium(12.fit))
    }
    
    @objc func changeConfrim() {
        let count = inputFiledView.text?.count ?? 0
        if count != 8 {
            if count == 0 {
                QToast(message: "请输入兑换码")
            } else {
                QToast(message: "兑换码仅可输入英文、数字，请重新填写")
            }
            
            return
        }
        viewModel.changeCouponRequset(textFiled: inputFiledView)
    }
    
    lazy var contentView = UIView().then { view in
        view.backgroundColor = .adapterColor("#F5F5F5")
    }
    
    lazy var inputFiledView = UITextField().then { textField in
        textField.font = .xRegular(16)
        textField.textColor = .black
        textField.backgroundColor = .white
        textField.cornerRadius = 4
        textField.placeholder = "请输入兑换码"
        textField.borderWidth = 0.8
        textField.borderColor = UIColor.x046626
        let leftView = UIView(frame: CGRect(x: 0, y: 0, width: 12, height: 12))
        textField.leftView = leftView
        textField.delegate = self
        textField.leftViewMode = .always
    }
    
    lazy var changeButton = UIButton().then { button in
        button.qk.setProperty(font: .xMedium(16), title: "兑换", fontColor: .white)
        button.cornerRadius = 4
        button.backgroundColor = UIColor.x046626
        button.addTarget(self, action: #selector(changeConfrim), for: .touchUpInside)
    }
    
    lazy var infoView = UIView().then { view in
        view.cornerRadius = 4
        view.backgroundColor = .adapterColor("#EBEBEB")
    }
    
}

extension CouponChangeVC: UITextFieldDelegate {
    
    func textFieldDidChangeSelection(_ textField: UITextField) {
        if let string = textField.text {
            if string.count > 8 {
                textField.text = String(string.prefix(8))
            }
        }
    }
    
    func textField(_ textField: UITextField, shouldChangeCharactersIn range: NSRange, replacementString string: String) -> Bool {
        let filterCharacter = CharacterSet(charactersIn: kNumberStringInputAllow)
        let filtered = string.components(separatedBy: filterCharacter).joined()
        return filtered == ""
    }
}

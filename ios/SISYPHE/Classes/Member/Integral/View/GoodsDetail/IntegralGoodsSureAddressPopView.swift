//
//  IntegralGoodsSureAddressPopView.swift
//  SISYPHE
//
//  Created by 张晨曦 on 2022/9/28.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import typealias SiSYPHEBase.FunctionParam
import typealias SiSYPHEBase.Function
import UIKit


class IntegralGoodsSureAddressPopView: UIView {
    
    // 地址vm
    private let addressViewModel = QAddressVModel()
    private var uploadAddressModel = QAddressModel()
    // 当前地址的id
    var currentAddressId = 0
    
    var contentViewHeight = 0
    
    var sureSubmitAddressBlock: FunctionParam?
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        backgroundColor = .clear
        isUserInteractionEnabled = true
        
        addSubviews([maskBgView,contentView])
        contentView.addSubviews([titleLabel,defaultLabel,nameTitleLabel,nameLabel,phoneTitleLabel,phoneLabel,addressTitleLabel,addressLabel])
        contentView.addSubviews([horizontalLineView,verticalLineView,leftBtn,rightBtn])
        
        NotificationCenter.default.addObserver(self, selector: #selector(refreshAddressAfterBackNoti(_:)), name: NSNotification.Name(rawValue: QAddressListVC.RefreshIntegralPopViewAddressNotification), object: nil)
        NotificationCenter.default.addObserver(self, selector: #selector(refreshAddressAfterClickNoti(noti:)), name: NSNotification.Name(rawValue: QAddressListVC.RefreshIntegralPopViewAddressAfterSelectedNotification), object: nil)
        
        setUI()
        bind()
    }
    
    // 普通返回
    @objc func refreshAddressAfterBackNoti(_: Notification) {
        if SiSYPHEAuth.isSignIn {
            self.addressViewModel.fetchAddressList()
        }
    }
    
    // 点击选择
    @objc func refreshAddressAfterClickNoti(noti: Notification) {
        if let model = noti.object as? QAddressModel, let telephone = model.telephone {
            
            if nameLabel.isHidden == true {
                nameTitleLabel.isHidden = false
                nameLabel.isHidden = false
                phoneTitleLabel.isHidden = false
                phoneLabel.isHidden = false
                addressTitleLabel.isHidden = false
                addressLabel.isHidden = false
                defaultLabel.isHidden = true
            }

            nameLabel.text = model.addressee
            addressLabel.text = model.allAddress
            // 号码脱敏
            let safePhone = telephone[safe: 0..<3]! + "****" + telephone[safe: 7..<11]!
            phoneLabel.text = model.newAreaCode.displayText + " " + safePhone

            currentAddressId = model.addressId

            if leftBtn.titleLabel?.text == "新增地址" {
                leftBtn.setTitleColor(.x999999, for: .normal)
                leftBtn.setTitle("修改地址", for: .normal)
                rightBtn.setTitleColor(.adapterColor("#1B8649"), for: .normal)
                rightBtn.backgroundColor = .clear
                rightBtn.isUserInteractionEnabled = true
            }
            
            uploadAddressModel = model
            
            calculateAddressHeight(address: model.allAddress)
            contentView.snp.updateConstraints { make in
                make.height.equalTo(self.contentViewHeight)
            }
        }
    }
    
    deinit {
        NotificationCenter.default.removeObserver(self)
    }
    
    private func bind() {
        self.addressViewModel.refreshObject.subscribe(onNext: { [weak self] action in
            guard let self = self else { return }
            
            self.configData()

        }).disposed(by: self.rx.disposeBag)

        if SiSYPHEAuth.isSignIn {
            self.addressViewModel.fetchAddressList()
        }
    }
    
    func configData() {
        if self.addressViewModel.addressList.count > 0 {
            defaultLabel.isHidden = true
            
            nameTitleLabel.isHidden = false
            nameLabel.isHidden = false
            phoneTitleLabel.isHidden = false
            phoneLabel.isHidden = false
            addressTitleLabel.isHidden = false
            addressLabel.isHidden = false
            
            leftBtn.setTitleColor(.x999999, for: .normal)
            leftBtn.setTitle("修改地址", for: .normal)
            
            rightBtn.setTitleColor(.adapterColor("#1B8649"), for: .normal)
            rightBtn.backgroundColor = .clear
            rightBtn.isUserInteractionEnabled = true
            
            var tempArr = [Int]()
            for model in self.addressViewModel.addressList {
                tempArr.append(model.addressId)
            }
            if !tempArr.contains(currentAddressId) {
                for model in self.addressViewModel.addressList {
                    if model.isDefault == true {
                        nameLabel.text = model.addressee
                        addressLabel.text = model.allAddress
                        
                        // 号码脱敏
                        if let phone = model.telephone {
                            let safePhone = phone[safe: 0..<3]! + "****" + phone[safe: 7..<11]!
                            phoneLabel.text = model.newAreaCode.displayText + " " + safePhone
                        }
                        currentAddressId = model.addressId
                        uploadAddressModel = model
                        
                        calculateAddressHeight(address: model.allAddress)
                        contentView.snp.updateConstraints { make in
                            make.height.equalTo(self.contentViewHeight)
                        }
                        break
                    } else {
                        if let tempModel = self.addressViewModel.addressList.first {
                            nameLabel.text = tempModel.addressee
                            addressLabel.text = tempModel.allAddress
                            
                            // 号码脱敏
                            if let phone = tempModel.telephone {
                                let safePhone = phone[safe: 0..<3]! + "****" + phone[safe: 7..<11]!
                                phoneLabel.text = model.newAreaCode.displayText + " " + safePhone
                            }
                            
                            currentAddressId = tempModel.addressId
                            uploadAddressModel = tempModel
                            
                            calculateAddressHeight(address: model.allAddress)
                            contentView.snp.updateConstraints { make in
                                make.height.equalTo(self.contentViewHeight)
                            }
                            break
                        }
                    }
                }
            }

        } else {
            nameTitleLabel.isHidden = true
            nameLabel.isHidden = true
            phoneTitleLabel.isHidden = true
            phoneLabel.isHidden = true
            addressTitleLabel.isHidden = true
            addressLabel.isHidden = true
            defaultLabel.isHidden = false
            
            leftBtn.setTitleColor(.adapterColor("#1B8649"), for: .normal)
            leftBtn.setTitle("新增地址", for: .normal)
            
            rightBtn.setTitleColor(.adapterColor("#999990"), for: .normal)
            rightBtn.backgroundColor = .xF0F0F0
            rightBtn.isUserInteractionEnabled = false
            
            contentView.snp.updateConstraints { make in
                make.height.equalTo(250)
            }
        }
    }
    
    // 计算地址高度
    private func calculateAddressHeight(address: String) {
        let attrStr = NSAttributedString.init(string: address, attributes: [.font: UIFont.xRegular(14)])
        let x = attrStr.si.calculateLines(159) // 计算行数
        let addressHeight = x * 20
        contentViewHeight = addressHeight + 200
    }
    
    private func setUI() {
        maskBgView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        
        contentView.snp.makeConstraints { make in
            make.center.equalToSuperview()
            make.width.equalTo(270)
            make.height.equalTo(250)
        }
        
        titleLabel.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalToSuperview().offset(16)
        }
        
        defaultLabel.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalTo(titleLabel.snp.bottom).offset(72)
        }
        
        nameTitleLabel.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(13)
            make.top.equalTo(titleLabel.snp.bottom).offset(25)
            make.width.equalTo(56)
        }
        
        nameLabel.snp.makeConstraints { make in
            make.centerY.equalTo(nameTitleLabel)
            make.left.equalTo(nameTitleLabel.snp.right).offset(12)
            make.right.equalToSuperview().offset(-30)
        }
        
        phoneTitleLabel.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(13)
            make.top.equalTo(nameTitleLabel.snp.bottom).offset(15)
            make.width.equalTo(56)
        }
        
        phoneLabel.snp.makeConstraints { make in
            make.centerY.equalTo(phoneTitleLabel)
            make.left.equalTo(phoneTitleLabel.snp.right).offset(12)
            make.right.equalToSuperview().offset(-30)
        }
        
        addressTitleLabel.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(13)
            make.top.equalTo(phoneTitleLabel.snp.bottom).offset(15)
            make.width.equalTo(56)
        }
        
        addressLabel.snp.makeConstraints { make in
            make.top.equalTo(addressTitleLabel.snp.top)
            make.left.equalTo(addressTitleLabel.snp.right).offset(12)
            make.right.equalToSuperview().offset(-30)
        }
        
        horizontalLineView.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.bottom.equalToSuperview().offset(-45)
            make.height.equalTo(0.5)
        }
        
        verticalLineView.snp.makeConstraints { make in
            make.top.equalTo(horizontalLineView.snp.bottom)
            make.width.equalTo(0.5)
            make.bottom.equalToSuperview()
            make.centerX.equalToSuperview()
        }
        
        leftBtn.snp.makeConstraints { make in
            make.top.equalTo(horizontalLineView.snp.bottom)
            make.left.bottom.equalToSuperview()
            make.right.equalTo(verticalLineView.snp.left)
        }
        
        rightBtn.snp.makeConstraints { make in
            make.top.equalTo(horizontalLineView.snp.bottom)
            make.right.bottom.equalToSuperview()
            make.left.equalTo(verticalLineView.snp.right)
        }
    }
    
    // MARK: 控件
    lazy var maskBgView: UIView = {
        let view = UIView()
        view.backgroundColor = .clear
        view.isUserInteractionEnabled = true
        view.addGestureRecognizer(UITapGestureRecognizer(target: self, action: #selector(tapMask)))
        return view
    }()
    
    lazy var contentView: UIView = {
        let view = UIView()
        view.backgroundColor = .white
        view.layer.cornerRadius = 12
        view.layer.masksToBounds = true
        view.isUserInteractionEnabled = true
        return view
    }()
    
    private let titleLabel: UILabel = {
        let label = UILabel()
        label.font = .xRegular(16)
        label.textColor = .x333333
        label.textAlignment = .center
        label.text = "确认收货地址"
        return label
    }()
    
    private let nameTitleLabel: UILabel = {
        let label = UILabel()
        label.font = .xRegular(14)
        label.textColor = .black
        label.textAlignment = .left
        label.text = "收件人"
        return label
    }()
    
    private let nameLabel: UILabel = {
        let label = UILabel()
        label.font = .xRegular(14)
        label.textColor = .x7A7A7A
        label.textAlignment = .left
        return label
    }()
    
    private let phoneTitleLabel: UILabel = {
        let label = UILabel()
        label.font = .xRegular(14)
        label.textColor = .black
        label.textAlignment = .left
        label.text = "联系电话"
        return label
    }()
    
    private let phoneLabel: UILabel = {
        let label = UILabel()
        label.font = .xRegular(14)
        label.textColor = .x7A7A7A
        label.textAlignment = .left
        return label
    }()
    
    private let addressTitleLabel: UILabel = {
        let label = UILabel()
        label.font = .xRegular(14)
        label.textColor = .black
        label.textAlignment = .left
        label.text = "收货地址"
        return label
    }()
    
    private let addressLabel: UILabel = {
        let label = UILabel()
        label.font = .xRegular(14)
        label.textColor = .x7A7A7A
        label.textAlignment = .left
        label.numberOfLines = 0
        return label
    }()
    
    private let defaultLabel: UILabel = {
        let label = UILabel()
        label.font = .xRegular(14)
        label.textColor = .x7A7A7A
        label.textAlignment = .center
        label.text = "暂无默认收货地址"
        label.isHidden = true
        return label
    }()
    
    lazy var leftBtn: UIButton = {
        let button = UIButton()
        button.titleLabel?.font = .xRegular(14)
        button.titleLabel?.textAlignment = .center
        button.setTitleColor(.x999999, for: .normal)
        button.setTitle("修改地址", for: .normal)
        button.addTarget(self, action: #selector(addressEvents(_:)), for: .touchUpInside)
        return button
    }()
    
    lazy var rightBtn: UIButton = {
        let button = UIButton()
        button.titleLabel?.font = .xRegular(14)
        button.titleLabel?.textAlignment = .center
        button.setTitleColor(.adapterColor("#1B8649"), for: .normal)
        button.setTitle("确认提交", for: .normal)
        button.addTarget(self, action: #selector(submitEvents(_:)), for: .touchUpInside)
        return button
    }()
    
    private let horizontalLineView: UIView = {
        let view = UIView()
        view.backgroundColor = .adapterColor("#F0F0F0")
        return view
    }()
    
    private let verticalLineView: UIView = {
        let view = UIView()
        view.backgroundColor = .adapterColor("#F0F0F0")
        return view
    }()
    
    // MARK: 点击事件
    @objc func submitEvents(_ btn: UIButton) {
        if sureSubmitAddressBlock != nil {
            sureSubmitAddressBlock!(uploadAddressModel)
        }
    }
    
    @objc func addressEvents(_ btn: UIButton) {
        let addressListVC = QAddressListVC()
        addressListVC.fromView = "积分兑换商品详情页"
        self.si.getCurrentVC()?.navigationController?.pushViewController(addressListVC, animated: true)
    }
    
    func show() {
        backgroundColor = UIColor.init(white: 0, alpha: 0.2)
        self.alpha = 0
        UIView.animate(withDuration: 0.2) {
            self.alpha = 1
        }
    }
    
    private func dismiss() {
        UIView.animate(withDuration: 0.2) {
            self.backgroundColor = .clear
            self.alpha = 0
        } completion: { _ in
            self.removeFromSuperview()
        }
    }
    
    @objc func tapMask() {
        dismiss()
    }

}

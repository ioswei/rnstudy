//
//  IntegralActivitySureAddressCell.swift
//  SISYPHE
//
//  Created by 张晨曦 on 2022/7/15.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//  积分活动 - 中奖弹窗 - 确认收货地址信息

import UIKit


@objc protocol IntegralActivitySureAddressCellDelegate {
    // 确认提交
    @objc func sureSubmit()
    // 修改地址
    @objc func changeAddress()
    // 展开
    @objc func unfold()
    // 收起
    @objc func fold()
}

class IntegralActivitySureAddressCell: UITableViewCell {
    
    var addressModel: QAddressModel?
    
    weak var delegate: IntegralActivitySureAddressCellDelegate?
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.selectionStyle = .none
        self.backgroundColor = .clear
    
        contentView.addSubview(titleLabel)
        contentView.addSubview(subtitleLabel)
        contentView.addSubview(personTitleLabel)
        contentView.addSubview(personLabel)
        contentView.addSubview(phoneTitleLabel)
        contentView.addSubview(phoneLabel)
        contentView.addSubview(addressTitleLabel)
        contentView.addSubview(addressLabel)
        // 无收货地址提示
        contentView.addSubview(noAddressLabel)
        // 左右2个按钮
        contentView.addSubview(leftBtn)
        contentView.addSubview(rightBtn)
        // 折叠展开控件
        contentView.addSubview(foldBtn)
        foldBtn.addSubview(bottomLabel)
        foldBtn.addSubview(arrowImgView)
        
        setUI()
    }
    
    // MARK: 点击事件
    @objc func foldEvents(_ btn: UIButton) {
        if btn.isSelected { // 收起 --> 展开
            bottomLabel.text = "收起"
            arrowImgView.image = R.image.upArrow()
            
            foldBtn.snp.remakeConstraints { make in
                make.centerX.equalToSuperview()
                make.bottom.equalToSuperview().offset(-1)
                make.width.equalTo(110)
                make.height.equalTo(36)
            }
            //
            titleLabel.isHidden = false
            subtitleLabel.isHidden = false
            leftBtn.isHidden = false
            rightBtn.isHidden = false

            if let count = addressModel?.addressee?.count, count > 0 {
                noAddressLabel.isHidden = true
                
                personTitleLabel.isHidden = false
                personLabel.isHidden = false
                phoneTitleLabel.isHidden = false
                phoneLabel.isHidden = false
                addressTitleLabel.isHidden = false
                addressLabel.isHidden = false
            } else {
                noAddressLabel.isHidden = false
            }
            
            //
            delegate?.unfold()
        } else {  // 展开 --> 收起
            bottomLabel.text = "展开以确认收货地址"
            arrowImgView.image = R.image.bottomArrow()
            
            foldBtn.snp.remakeConstraints { make in
                make.centerX.equalToSuperview()
                make.top.equalToSuperview().offset(20)
                make.width.equalTo(110)
                make.height.equalTo(36)
            }
            //
            titleLabel.isHidden = true
            subtitleLabel.isHidden = true
            personTitleLabel.isHidden = true
            personLabel.isHidden = true
            phoneTitleLabel.isHidden = true
            phoneLabel.isHidden = true
            addressTitleLabel.isHidden = true
            addressLabel.isHidden = true
            leftBtn.isHidden = true
            rightBtn.isHidden = true

            noAddressLabel.isHidden = true
            //
            delegate?.fold()
        }
        btn.isSelected = !btn.isSelected
    }
    
    @objc func submitEvents(_ btn: UIButton) {
        delegate?.sureSubmit()
    }
    
    @objc func addressEvents(_ btn: UIButton) {
        delegate?.changeAddress()
    }
    
    func configData() {
        if let count = addressModel?.addressee?.count, count > 0 { // 有地址
            noAddressLabel.isHidden = true
            personTitleLabel.isHidden = false
            personLabel.isHidden = false
            phoneTitleLabel.isHidden = false
            phoneLabel.isHidden = false
            addressTitleLabel.isHidden = false
            addressLabel.isHidden = false
            leftBtn.setTitle("修改地址", for: .normal)
            leftBtn.setImage(nil, for: .normal)
            rightBtn.si.backgroundColor(.x046626, for: .normal)
            rightBtn.setTitleColor(.white, for: .normal)
            rightBtn.isUserInteractionEnabled = true
            
            // 地址信息赋值
            personLabel.text = addressModel?.addressee
            if let phone = addressModel?.telephone, let areaCode = addressModel?.newAreaCode.displayText {
                let safePhone = phone[safe: 0..<3]! + "****" + phone[safe: 7..<11]!
                phoneLabel.text = areaCode + " " + safePhone
            }
            addressLabel.text = addressModel?.allAddress
        } else {
            noAddressLabel.isHidden = false
            personTitleLabel.isHidden = true
            personLabel.isHidden = true
            phoneTitleLabel.isHidden = true
            phoneLabel.isHidden = true
            addressTitleLabel.isHidden = true
            addressLabel.isHidden = true
            leftBtn.setTitle("新增地址", for: .normal)
            leftBtn.setImage(R.image.addAddressImg(), for: .normal)
            rightBtn.si.backgroundColor(UIColor(hexString: "#C4C4C4"), for: .normal)
            rightBtn.setTitleColor(.x7A7A7A, for: .normal)
            rightBtn.isUserInteractionEnabled = false
        }
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func setUI() {
        
        titleLabel.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalToSuperview().offset(14)
        }
        
        subtitleLabel.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalTo(titleLabel.snp.bottom).offset(3)
        }
        
        personTitleLabel.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(14)
            make.top.equalTo(subtitleLabel.snp.bottom).offset(12)
            make.width.equalTo(50)
        }
        
        personLabel.snp.makeConstraints { make in
            make.left.equalTo(personTitleLabel.snp.right).offset(12)
            make.centerY.equalTo(personTitleLabel)
            make.right.equalToSuperview().offset(-15)
        }
        
        phoneTitleLabel.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(14)
            make.top.equalTo(personTitleLabel.snp.bottom).offset(4)
            make.width.equalTo(50)
        }
        
        phoneLabel.snp.makeConstraints { make in
            make.left.equalTo(phoneTitleLabel.snp.right).offset(12)
            make.centerY.equalTo(phoneTitleLabel)
        }
        
        addressTitleLabel.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(14)
            make.top.equalTo(phoneTitleLabel.snp.bottom).offset(4)
            make.width.equalTo(50)
        }
        
        addressLabel.snp.makeConstraints { make in
            make.left.equalTo(addressTitleLabel.snp.right).offset(12)
            make.right.equalToSuperview().offset(-14)
            make.top.equalTo(addressTitleLabel)
        }
        
        noAddressLabel.snp.makeConstraints { make in
            make.top.equalTo(subtitleLabel.snp.bottom).offset(53)
            make.centerX.equalToSuperview()
        }
        
        leftBtn.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(16)
            make.bottom.equalTo(foldBtn.snp.top).offset(-15)
            make.height.equalTo(44)
        }
        
        rightBtn.snp.makeConstraints { make in
            make.right.equalToSuperview().offset(-16)
            make.centerY.size.equalTo(leftBtn)
            make.left.equalTo(leftBtn.snp.right).offset(16)
        }
        
        foldBtn.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.bottom.equalToSuperview().offset(-1)
            make.width.equalTo(110)
            make.height.equalTo(36)
        }
        
        bottomLabel.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.bottom.equalToSuperview().offset(-8)
        }
        
        arrowImgView.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.bottom.equalTo(bottomLabel.snp.top).offset(-5)
        }
        
        leftBtn.si.imagePosition(at: .left, space: 2)
    }
    
    // MARK: 控件
    private let titleLabel: UILabel = {
        let label = UILabel()
        label.text = "确认收货信息"
        label.font = .xMedium(14)
        label.textColor = .black
        return label
    }()
    
    private let subtitleLabel: UILabel = {
        let label = UILabel()
        label.text = "* 提交后不可更改，奖品发货时间请见活动规则"
        label.font = .xRegular(11)
        label.textColor = .x7A7A7A
        return label
    }()
    
    private let personTitleLabel: UILabel = {
        let label = UILabel()
        label.text = "收件人"
        label.font = .xRegular(12)
        label.textColor = .x333333
        return label
    }()
    
    private let personLabel: UILabel = {
        let label = UILabel()
        label.font = .xRegular(12)
        label.textColor = .black
        return label
    }()
    
    private let phoneTitleLabel: UILabel = {
        let label = UILabel()
        label.text = "联系电话"
        label.font = .xRegular(12)
        label.textColor = .black
        return label
    }()
    
    private let phoneLabel: UILabel = {
        let label = UILabel()
        label.font = .xRegular(12)
        label.textColor = .black
        return label
    }()
    
    private let addressTitleLabel: UILabel = {
        let label = UILabel()
        label.text = "收货地址"
        label.font = .xRegular(12)
        label.textColor = .black
        return label
    }()
    
    private let addressLabel: UILabel = {
        let label = UILabel()
        label.font = .xRegular(12)
        label.textColor = .black
        label.numberOfLines = 0
        return label
    }()
    
    private let noAddressLabel: UILabel = {
        let label = UILabel()
        label.text = "暂无默认收货地址"
        label.font = .xRegular(14)
        label.textColor = .x7A7A7A
        return label
    }()
    
    lazy var leftBtn: UIButton = {
        let button = UIButton()
        button.cornerRadius = 4
        button.titleLabel?.font = .xRegular(14)
        button.setTitleColor(UIColor(hex: 0x046626), for: .normal)
        button.borderWidth = 0.5
        button.borderColor = .adapterColor("#046626")
        button.setTitle("修改地址", for: .normal)
        button.addTarget(self, action: #selector(addressEvents(_:)), for: .touchUpInside)
        return button
    }()
    
    lazy var rightBtn: UIButton = {
        let button = UIButton()
        button.cornerRadius = 4
        button.si.backgroundColor(.x046626, for: .normal)
        button.titleLabel?.font = .xRegular(14)
        button.setTitleColor(.white, for: .normal)
        button.setTitle("确认提交", for: .normal)
        button.addTarget(self, action: #selector(submitEvents(_:)), for: .touchUpInside)
        return button
    }()
    
    let arrowImgView: UIImageView = {
        let imgView = UIImageView(image: R.image.upArrow())
        return imgView
    }()
     
    let bottomLabel: UILabel = {
        let label = UILabel()
        label.text = "收起"
        label.font = .xRegular(12)
        label.textColor = .x333333
        return label
    }()
    
    lazy var foldBtn: UIButton = {
        let button = UIButton()
        button.backgroundColor = .clear
        button.addTarget(self, action: #selector(foldEvents(_:)), for: .touchUpInside)
        return button
    }()
}

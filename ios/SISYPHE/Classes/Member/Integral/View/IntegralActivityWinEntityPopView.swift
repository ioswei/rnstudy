//
//  IntegralActivityWinEntityPopView.swift
//  SISYPHE
//
//  Created by 张晨曦 on 2022/7/18.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//  积分抽奖活动 - 实物中奖（一二三等奖）

import protocol RxSwift.ReactiveCompatible
import func SiSYPHEBase.QSafeHeightBottom
import UIKit


class IntegralActivityWinEntityPopView: UIView {
    
    // 奖品信息model
    private var prizeModel = LotteryDrawListModel()
    // 地址vm
    private let addressViewModel = QAddressVModel()
    private var addressModel = QAddressModel()
    // 确认提交
    private let integralViewModel = IntegralActivityViewModel()
    //
    private var isSelectAddress = false
    //
    var tableViewHeight = 0
    // 当前地址的id
    var currentAddressId = 0
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        
        backgroundColor = .clear
        
        NotificationCenter.default.addObserver(self, selector: #selector(refreshAddressNoti(_:)), name: NSNotification.Name(rawValue: QAddressListVC.RefreshIntegralPopViewAddressNotification), object: nil)
        NotificationCenter.default.addObserver(self, selector: #selector(refreshAddressAfterSelectedNoti(noti:)), name: NSNotification.Name(rawValue: QAddressListVC.RefreshIntegralPopViewAddressAfterSelectedNotification), object: nil)
        
        addSubview(maskBgView)
        addSubview(headerBgImgView)
        addSubview(contentBgImgView)
        addSubview(footerBgImgView)
        headerBgImgView.addSubview(titleImgView)
        headerBgImgView.addSubview(titleLabel)
        contentBgImgView.addSubview(tableView)
        // 设置UI
        setUI()
        // 绑定数据
        bind()
    }
    
    // MARK: 通知
    @objc func refreshAddressNoti(_: Notification) {

        self.isSelectAddress = false
        
        if SiSYPHEAuth.isSignIn {
            self.addressViewModel.fetchAddressList()
        }
    }
    
    @objc func refreshAddressAfterSelectedNoti(noti: Notification) {
        if let model = noti.object as? QAddressModel {
            self.isSelectAddress = true
            self.addressModel = model
            tableView.reloadData()
        }
    }
    
    deinit {
        NotificationCenter.default.removeObserver(self)
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    private func bind() {
        
        self.addressViewModel.refreshObject.subscribe(onNext: { [weak self] action in
            guard let self = self else { return }
            self.tableView.reloadSections([1], with: .none)
        }).disposed(by: self.rx.disposeBag)
        
        if SiSYPHEAuth.isSignIn {
            self.addressViewModel.fetchAddressList()
        }
    }
    
    // MARK: 数据配置
    func configData(_ model: LotteryDrawListModel) {
        self.prizeModel = model
        if let value = model.prizeGrade["value"] as? String {
            if value == "ONE" {
                titleImgView.image = R.image.firstTwoLine()
                titleLabel.textColor = UIColor.init(hexString: "#6D0000")
                headerBgImgView.image = R.image.redBgHead()
                contentBgImgView.si.setOSSImage("redBgContent")
                footerBgImgView.image = R.image.redBgFoot()
            } else if value == "TWO" {
                titleImgView.image = R.image.secondTwoLine()
                titleLabel.textColor = UIColor.init(hexString: "#542F00")
                headerBgImgView.image = R.image.yellowBgHead()
                contentBgImgView.si.setOSSImage("yellowBgContent")
                footerBgImgView.image = R.image.yellowBgFoot()
            } else {
                titleImgView.image = R.image.thirdTwoLine()
                titleLabel.textColor = UIColor.init(hexString: "#053C25")
                headerBgImgView.image = R.image.greenBgHead()
                contentBgImgView.si.setOSSImage("greenBgContent")
                footerBgImgView.image = R.image.greenBgFoot()
            }
        }
        tableView.reloadData()
    }
    
    // MARK: 点击事件
    @objc func tapMask() {
        dismiss()
    }
    
    // MARK: 布局
    func setUI() {
        
        maskBgView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        
        footerBgImgView.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.left.equalToSuperview().offset(38)
            make.top.equalTo(contentBgImgView.snp.bottom).offset(-2)
        }
        
        titleImgView.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.centerY.equalTo(titleLabel)
        }
        
        titleLabel.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.bottom.equalToSuperview().offset(-1)
        }

        tableViewHeight = 511 + 40
        
        tableView.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.top.equalToSuperview().offset(10)
            make.height.equalTo(tableViewHeight)
        }
        
        if QSafeHeightBottom() > 0 {
            contentBgImgView.snp.makeConstraints { make in
                make.centerX.equalToSuperview()
                make.centerY.equalToSuperview().offset(50)
                make.left.equalToSuperview().offset(38)
                make.height.equalTo(tableViewHeight + 10)
            }
            
            headerBgImgView.snp.makeConstraints { (make) in
                make.centerX.equalToSuperview()
                make.left.equalToSuperview().offset(38)
                make.bottom.equalTo(contentBgImgView.snp.top).offset(5)
                make.height.equalTo(152)
            }
        } else {
            contentBgImgView.snp.makeConstraints { make in
                make.centerX.equalToSuperview()
                make.left.equalToSuperview().offset(38)
                make.top.equalTo(headerBgImgView.snp.bottom).offset(-5)
                make.height.equalTo(tableViewHeight + 10)
            }
            
            headerBgImgView.snp.makeConstraints { (make) in
                make.centerX.equalToSuperview()
                make.left.equalToSuperview().offset(38)
                make.top.equalToSuperview().offset(1)
                make.height.equalTo(130)
            }
        }
    }
    
    // MARK: 控件
    lazy var maskBgView: UIView = {
        let view = UIView()
        view.backgroundColor = .xBlack(0.25)
        view.isUserInteractionEnabled = true
        view.addGestureRecognizer(UITapGestureRecognizer(target: self, action: #selector(tapMask)))
        return view
    }()
    
    // 三段式背景图片
    let headerBgImgView: UIImageView = {
        let imgView = UIImageView()
        imgView.image = R.image.greenBgHead()
        return imgView
    }()
    
    let contentBgImgView: UIImageView = {
        let imgView = UIImageView(ossImageName: "greenBgContent")
        imgView.isUserInteractionEnabled = true
        return imgView
    }()
    
    let footerBgImgView: UIImageView = {
        let imgView = UIImageView()
        imgView.image = R.image.greenBgFoot()
        return imgView
    }()
    
    private let titleImgView: UIImageView = {
        let imgView = UIImageView()
        imgView.image = R.image.thirdTwoLine()
        return imgView
    }()
    
    private let titleLabel: UILabel = {
        let label = UILabel()
        label.text = "恭喜中奖"
        label.font = .sBold18
        label.textColor = UIColor.init(hexString: "#053C25")
        return label
    }()
    
    private lazy var tableView: UITableView = {
        let tableView = UITableView()
        tableView.register(cellWithClass: IntegralActivityWinEntityCell.self)
        tableView.register(cellWithClass: IntegralActivitySureAddressCell.self)
        tableView.delegate = self
        tableView.dataSource = self
        tableView.backgroundColor = .clear
        tableView.separatorStyle = .none
        if #available(iOS 11.0, *) {
            tableView.contentInsetAdjustmentBehavior = .never
        }
        return tableView
    }()
    
}

extension IntegralActivityWinEntityPopView: UITableViewDelegate, UITableViewDataSource {
    
    func numberOfSections(in tableView: UITableView) -> Int {
        return 2
    }
    
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return 1
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        if indexPath.section == 0 {
            let cell = tableView.dequeueReusableCell(withClass: IntegralActivityWinEntityCell.self)
            cell.config(self.prizeModel)
            return cell
        } else {
            let cell = tableView.dequeueReusableCell(withClass: IntegralActivitySureAddressCell.self)
            cell.delegate = self

            if self.isSelectAddress {
                cell.addressModel = self.addressModel
                currentAddressId = cell.addressModel?.addressId ?? 0
            } else {
                if self.addressViewModel.addressList.count > 0 {
                    var tempArr = [Int]()
                    for model in self.addressViewModel.addressList {
                        tempArr.append(model.addressId)
                    }
                    
                    if !tempArr.contains(currentAddressId) {
                        for model in self.addressViewModel.addressList {
                            if model.isDefault == true {
                                cell.addressModel = model
                                self.addressModel = model
                            } else {
                                cell.addressModel = self.addressViewModel.addressList[0]
                                self.addressModel = self.addressViewModel.addressList[0]
                            }
                        }

                        currentAddressId = cell.addressModel?.addressId ?? 0
                    } else {
                        cell.addressModel = self.addressModel
                        currentAddressId = self.addressModel.addressId
                    }
                } else {
                    cell.addressModel = nil
                }
            }   
            
            cell.configData()
            return cell
        }
    }
    
    func tableView(_ tableView: UITableView, heightForRowAt indexPath: IndexPath) -> CGFloat {
        if indexPath.section == 0 {
            return self.prizeModel.hitShow.count > 0 ? 270 : 250
        }
        return 281
    }
}

extension IntegralActivityWinEntityPopView {
    
    private func dismiss() {
        UIView.animate(withDuration: 0.2) {
            self.backgroundColor = .clear
            self.alpha = 0
        } completion: { _ in
            self.removeFromSuperview()
        }
    }
    
    func show() {
        backgroundColor = UIColor.init(white: 0, alpha: 0.5)
        self.alpha = 0
        UIView.animate(withDuration: 0.2) {
            self.alpha = 1
        }
    }
}

extension IntegralActivityWinEntityPopView: IntegralActivitySureAddressCellDelegate {
    // 修改或添加地址
    func changeAddress() {
        let addressListVC = QAddressListVC()
        addressListVC.fromView = "积分抽奖活动页奖品弹窗"
        addressListVC.winRecordId = self.prizeModel.recordId
        self.si.getCurrentVC()?.navigationController?.pushViewController(addressListVC, animated: true)
    }
    
    // 确认提交
    func sureSubmit() {
        self.integralViewModel.sureAddressRelay.subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            UIView.performWithoutAnimation {
                QToast(message: "提交成功")
                self.dismiss()
            }
        }).disposed(by: self.rx.disposeBag)
        
        self.integralViewModel.integralActivitySureAddress(addressModel: self.addressModel,
                                                           recordId: self.prizeModel.recordId)
    }
    
    // 展开
    func unfold() {
        tableView.isScrollEnabled = true
        
        if QSafeHeightBottom() > 0 {
            headerBgImgView.snp.remakeConstraints { (make) in
                make.centerX.equalToSuperview()
                make.left.equalToSuperview().offset(38)
                make.bottom.equalTo(contentBgImgView.snp.top).offset(5)
                make.height.equalTo(152)
            }
            
            contentBgImgView.snp.remakeConstraints { make in
                make.centerX.equalToSuperview()
                make.centerY.equalToSuperview().offset(50)
                make.left.equalToSuperview().offset(38)
                make.height.equalTo(tableViewHeight + 10)
            }
        } else {
            headerBgImgView.snp.remakeConstraints { (make) in
                make.centerX.equalToSuperview()
                make.left.equalToSuperview().offset(38)
                make.top.equalToSuperview().offset(1)
                make.height.equalTo(130)
            }
            
            contentBgImgView.snp.remakeConstraints { make in
                make.centerX.equalToSuperview()
                make.left.equalToSuperview().offset(38)
                make.top.equalTo(headerBgImgView.snp.bottom).offset(-5)
                make.height.equalTo(tableViewHeight + 10)
            }
        }
        
    }
    
    // 折叠
    func fold() {
        tableView.isScrollEnabled = false
        let contentH = self.prizeModel.hitShow.count > 0 ? 332 : 312
        
        if QSafeHeightBottom() > 0 {
            contentBgImgView.snp.remakeConstraints { make in
                make.centerX.equalToSuperview()
                make.centerY.equalToSuperview().offset(50)
                make.left.equalToSuperview().offset(38)
                make.height.equalTo(contentH)
            }
            
            headerBgImgView.snp.remakeConstraints { (make) in
                make.centerX.equalToSuperview()
                make.left.equalToSuperview().offset(38)
                make.bottom.equalTo(contentBgImgView.snp.top).offset(5)
                make.height.equalTo(152)
            }
        } else {
            headerBgImgView.snp.remakeConstraints { (make) in
                make.centerX.equalToSuperview()
                make.left.equalToSuperview().offset(38)
                make.top.equalToSuperview().offset(60)
                make.height.equalTo(130)
            }
            
            contentBgImgView.snp.remakeConstraints { make in
                make.centerX.equalToSuperview()
                make.left.equalToSuperview().offset(38)
                make.top.equalTo(headerBgImgView.snp.bottom).offset(-5)
                make.height.equalTo(contentH)
            }
        }
    }
}



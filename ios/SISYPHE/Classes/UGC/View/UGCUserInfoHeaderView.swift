//
//  UGCUserInfoHeaderView.swift
//  SISYPHE
//
//  Created by Link on 2022/12/5.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import class RxSwift.MainScheduler
import typealias RxSwift.RxTimeInterval
import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QNotification

import UIKit
import Alamofire


class UGCUserInfoHeaderView: UIView,WriteOffLblProtocol {
    
    /// 是否官方视频号
    var isVideo: Bool = false {
        didSet{
            headIconView.snp.updateConstraints { make in
                make.size.equalTo(CGSize(width: 36, height: 36))
            }
            headIconView.cornerRadius = 18
            IdIconView.isHidden = false
        }
    }
    
    /// 官方认证图标
    lazy var IdIconView = UIImageView().then { icon in
        icon.isHidden = true
    }
//    identityIconUrl
    lazy var headerViewModel = UGCUserViewModel()
    
    var backImageView: UIView?
    
    var isNavView = false
    
    lazy var headIconView = UIImageView().then { imageView in
        imageView.image = R.image.pld_avatar_male()
        imageView.cornerRadius = 20
    }

    lazy var nameLabel = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(14), title: "这个人很懒，什么都没有介绍。", fontColor: .black)
    }
    
    lazy var desLabel = UILabel().then { label in
        label.qk.setProperty(font: .xMedium(12), title: "", fontColor: .x999999)
    }
    
    lazy var writeOffLbl = self.getWriteOffLbl()
   
    override init(frame: CGRect) {
        super.init(frame: frame)
        setupUI()
        QNotification.addObserver(self,
                                  selector: #selector(handleFollowStatusChanged(_:)),
                                  name: QNotificationKey.followStatusChanged.name,
                                  object: nil)
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    var userInfo: FollowUserModel = FollowUserModel() {
        didSet{
            self.headerViewModel.basicInfoVariable.accept(userInfo)
            self.headerViewModel.userCode = userInfo.userCode
            
            //注销用户 不显示V和关注按钮
            if userInfo.status == .writeOff {
                self.headIconView.image = R.image.ic_writeoff()
                nameLabel.isHidden = true
                writeOffLbl.isHidden = false
                desLabel.isHidden = true
                IdIconView.isHidden = true
            } else {
                self.headIconView.si.loadImagePath(path: userInfo.avatarUrl, placeholder: R.image.pld_avatar_male(), true)
                nameLabel.isHidden = false
                writeOffLbl.isHidden = true
                desLabel.isHidden = false
                IdIconView.isHidden = false
            }
            
            self.nameLabel.text = userInfo.nickName
            if userInfo.isOfficialAccount {
                if self.isNavView {
                    if userInfo.nickName.count > 8 {
                        self.nameLabel.text = userInfo.nickName.prefix(8) + "..."
                    }
                }else{
                    if userInfo.nickName.count > 12 {
                        self.nameLabel.text = userInfo.nickName.prefix(12) + "..."
                    }
                }
            }
            
            if userInfo.displayMessage.isEmpty {
                self.desLabel.text = "这个人很懒，什么都没有介绍。"
            }else{
                self.desLabel.text = userInfo.displayMessage
            }
            
            if isVideo {
                IdIconView.si.loadImagePath(path: userInfo.officialIdentityImageUrl)
                self.nameLabel.text = userInfo.nickName
                self.desLabel.text = userInfo.authDesc
            }
            
            if userInfo.isOfficialAccount {
                IdIconView.isHidden = false
                IdIconView.si.loadImagePath(path: userInfo.officialIdentityImageUrl)
            } else {
                IdIconView.isHidden = true
            }
        }
    }
    
    func setupUI() {
        addSubviews([headIconView, nameLabel, desLabel, writeOffLbl, IdIconView])
        headIconView.snp.makeConstraints { make in
            make.left.equalToSuperview()
            make.centerY.equalToSuperview()
            make.size.equalTo(CGSize(width: 40, height: 40))
        }
        
        nameLabel.snp.makeConstraints { make in
            make.left.equalTo(headIconView.snp.right).offset(8)
            make.top.equalTo(-1)
            make.height.equalTo(22)
            make.right.equalToSuperview().offset(-20)
        }
        
        IdIconView.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 14, height: 14))
            make.centerY.equalTo(nameLabel)
            make.left.equalTo(nameLabel.snp.right).offset(4)
        }
        
        writeOffLbl.snp.makeConstraints { make in
            make.left.equalTo(self.headIconView.snp.right).offset(12)
            make.centerY.equalTo(self.headIconView)
        }
        
        desLabel.snp.makeConstraints { make in
            make.left.equalTo(nameLabel)
            make.right.equalToSuperview().offset(-4)
            make.top.equalTo(nameLabel.snp.bottom)
            make.height.equalTo(20)
        }
        
    }
    
    @objc func handleFollowStatusChanged(_ notification: Notification) {
        if let info = notification.object as? PersonalInfo {
            if info.userCode == self.userInfo.userCode {
                self.userInfo.focusStatus = info.focusStatus
            }
        }
    }
        
    deinit {
        NotificationCenter.default.removeObserver(self, name: QNotificationKey.followStatusChanged.name, object: nil)
    }

}

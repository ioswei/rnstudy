//
//  SITabSweepView.swift
//  SISYPHE
//
//  Created by 张传海 on 2024/12/10.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QNotification
import typealias SiSYPHEBase.Function
import UIKit
import Then
import SnapKit

class SITabSweepView: QModalView {
    
    /// 扫一扫移除回调
    public var dismissBlock: Function?
    
    /// 总内容高度
    private static let kViewHeight = QHeightScreen - 103.fit
        
    /// 逛店所需站点信息
    var stationCode: String? {
        didSet {
            sweepView.stationCode = stationCode
        }
    }
    
    var sweepView = SSSweepView()
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        backViewHeight = Self.kViewHeight
        
        titleLabel.text = "扫码解书"
        titleLabel.font = .xMedium(20)
        closeButton.setImage(R.image.sw_close(), for: .normal)
        closeButton.isHidden = false
        initViews()
        // 移除父级dismiss监听
        QNotification.removeObserver(self, name: QNotificationKey.closePopView.name, object: nil)
        
        self.scanTapped()
    }
    
    @objc func scanTapped() {
        
        //        DispatchQueue.global(qos: .background).async {
        self.sweepView.cameraViewController.startAll()
        //        }
        self.sweepView.cameraViewController.coverView.alpha = 1
        sweepView.endEditing(true)
        
        sweepView.isHidden = false
        
        self.titleLabel.font = .xSemibold(20.fit)
        
        self.titleLabel.snp.remakeConstraints { make in
            make.centerX.equalTo(self.backView.snp.centerX)
            make.bottom.equalTo(self.backView.snp.top).offset(48)
        }
        
    }
    
    /// 布局修改
    private func initViews() {
        
        closeButton.snp.remakeConstraints { make in
            make.top.equalTo(25.fit)
            make.right.equalTo(-20)
        }
        
        backView.addSubviews([sweepView])
        sweepView.snp.makeConstraints { make in
            make.top.equalTo(72)
            make.left.right.bottom.equalToSuperview()
        }
        
    }
    
    //MARK: - 显示该页
    override func show(){
        //如果有登录领红包弹窗-关闭
        QNotification.post(name: QNotificationKey.showTakeCloseRed.name, object: nil)
        super.show()
        sweepView.show()
        
    }
    
    //MARK: - 隐藏弹窗
    @objc override func dismiss(){
        super.dismissCompete { [weak self] in
            guard let self = self else { return }
            self.sweepView.dismissRemove()
            self.dismissBlock?()
        }
    }
    
}

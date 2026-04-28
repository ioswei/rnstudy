//
//  ChangeLimitAlert.swift
//  SISYPHE
//
//  Created by 王科茗 on 2023/12/6.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//


import typealias SiSYPHEBase.Function
import UIKit
import SnapKit
class ChangeLimitAlert: AlertBackModule {
    var viewModel: CardGiftViewModel = CardGiftViewModel()
    var changeLimitView = ChangeLimiteModuleView()
    var certificateCode = ""
    
    var changeLimitSuccess:Function?
    override init(frame: CGRect) {
        super.init(frame: frame)
        layoutUI()
    }
    
    func layoutUI() {
        currentShowView = changeLimitView
        addSubview(changeLimitView)
        changeLimitView.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.centerY.equalToSuperview().offset(-80)
            make.size.equalTo(CGSize(width: 270, height: 230))
        }
        
        changeLimitView.leftBlock = { [weak self] in
            guard let self = self else { return }
            self.dismiss()
        }
        
        changeLimitView.rightBlock = { [weak self] in
            guard let self = self else { return }
            self.changeLimitAction()
        }
    }
    
    func changeLimitAction() {
        self.endEditing(true)
        let limitMoney = self.changeLimitView.fetchLimitMoney()
        if (limitMoney.int ?? 0) > 5000 {
            return
        }
        self.viewModel.changeLimitFamilyCard(certificateCode: certificateCode, cleanLimit: !self.changeLimitView.switchButton.isSelected, subAccountLimit: limitMoney) {[weak self] errorString in
            guard let self = self else { return }
            self.changeLimitSuccess?()
            self.dismiss()
        }
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
}

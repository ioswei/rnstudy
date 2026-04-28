//
//  SelectCityView.swift
//  SISYPHE
//
//  Created by blank on 2023/7/10.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QHeight
import SiSYPHEBase
import UIKit

class SelectCityView: QModalView {

    private static let kViewHeight = QHeightScreen - 88.0

    var citySelectClosure:((_ model: StoreCityModel) -> Swift.Void)?

    //MARK: - funcs
    override init(frame: CGRect) {
        super.init(frame: frame)
        
//        titleLabel.text = "选择城市"
//        titleLabel.font = .xRegular(16)
//        titleLabel.textColor = .black
//
      
        backView.backgroundColor = .xF7F7F7
                
        initViews()
        bind()
        
    }
    
    private func initViews() {
        backViewHeight = Self.kViewHeight
        closeButton.isHidden = true
    
        cityVC.citySelectClosure = { [weak self] (model) in
            guard let self = self else { return }
            self.citySelectClosure?(model)
        }
        self.backView.addSubview(cityVC.view)
        cityVC.view.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets.zero)
        }
    }
    
    private func bind() {
       
    }
    
    override func dismiss() {
        super.dismiss()
        self.cityVC.view.removeFromSuperview()
        self.cityVC.removeFromParent()
        self.removeFromSuperview()
    }
    
    private lazy var cityVC = SwitchCityVC().then { vc in
    }
}

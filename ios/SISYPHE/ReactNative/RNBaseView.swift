//
//  RNBaseView.swift
//  SISYPHE
//
//  Created by LuoHuanyu on 2024/4/26.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import React
import UIKit

class RNBaseView: RCTRootView {
#if DEBUG
    var showReactNativeLogo = true {
        didSet {
            label.isHidden = !showReactNativeLogo
        }
    }
    
    let label = UILabel(text: " RN ")
    
    func addReactNativeLogo() {
        label.font = .systemFont(ofSize: 14)
        label.backgroundColor = .systemGroupedBackground
        label.layer.cornerRadius = 8
        addSubview(label)
        label.snp.makeConstraints { make in
            make.centerY.equalToSuperview()
            make.right.equalToSuperview().offset(-8)
            make.height.equalTo(24)
        }
        label.isUserInteractionEnabled = true
        label.addGestureRecognizer(UITapGestureRecognizer(target: self, action: #selector(showReactNativeDevMenu)))
    }
#endif
    
    @objc func showReactNativeDevMenu() {
        ReactNativeManger.shared.bridge?.devMenu.show()
    }
    
    init(module: String, frame: CGRect = .zero, initialProperties: [AnyHashable: Any]? = nil) {
        guard let bridge = ReactNativeManger.shared.bridge else {
            fatalError("React Native Bridge not set")
        }
        super.init(frame: frame, bridge: bridge, moduleName: module, initialProperties: initialProperties)
#if DEBUG
        addReactNativeLogo()
#endif
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}

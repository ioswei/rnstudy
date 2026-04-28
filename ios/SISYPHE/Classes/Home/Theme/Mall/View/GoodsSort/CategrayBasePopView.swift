//
//  CategrayBasePopView.swift
//  SISYPHE
//
//  Created by Link on 2023/3/3.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QWidthScreen
import UIKit


class CategrayBasePopView: UIView {
    
    lazy var coverBtn: UIButton = UIButton().then { button in
        button.addTarget(self, action: #selector(dismiss), for: .touchUpInside)
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        addSubview(coverBtn)
        coverBtn.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        self.alpha = 0
        backgroundColor = .xBlack(0.5)
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    func show() {
        frame = CGRect(x: 0, y: 0, width: QWidthScreen, height: QHeightScreen)
        si.getCurrentVC()?.view.addSubview(self)
        UIView.animate(withDuration: 0.2) {
            self.alpha = 1
//            self.backgroundColor = .xBlack(0.5)
//            self.currentShowView.alpha = 1
        }
    }

    @objc func dismiss() {
        UIView.animate(withDuration: 0.2) {
            self.alpha = 0
//            self.currentShowView.alpha = 0
        } completion: { _ in
            self.removeFromSuperview()
        }
    }
}

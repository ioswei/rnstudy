//
//  SISnakeSignSucessAlert.swift
//  SISYPHE
//
//  Created by 张传海 on 2024/12/20.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import SiSYPHEUIKit

class SISnakeSignSucessAlert: UIView {

    private lazy var signImageView: UIImageView = {
        let imgView = UIImageView(image: R.image.nc_sign_sucess())
        imgView.contentMode = .scaleAspectFit
        imgView.alpha = 0.6
        imgView.transform = CGAffineTransform(0.6, 0, 0, 0.6, 0, -200.sfit)
        return imgView
    }()
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        backgroundColor = .xBlack(0)
        
        viewLayout()
        bind()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func viewLayout() {
        addSubview(signImageView)
        signImageView.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 240.sfit, height: 225.sfit))
            make.center.equalToSuperview()
        }
    }
    
    func bind() {
        
    }

    public func show() {
        si.getCurrentVC()?.view.addSubview(self)
        self.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets(top: 0, left: 0, bottom: 0, right: 0))
        }
        
        UIView.animate(withDuration: 0.3) {
            self.signImageView.transform = CGAffineTransform(1, 0, 0, 1, 0, 0)
            self.signImageView.alpha = 1
            self.backgroundColor = .xBlack(0.5)
        } completion: { _ in
            DispatchQueue.main.asyncAfter(deadline: .now() + 2) {
                self.dismiss()
            }
        }
    }
    
    public func dismiss() {
        UIView.animateKeyframes(withDuration: 0.2, delay: 0, options: [.calculationModeLinear], animations: {
            self.signImageView.transform = CGAffineTransform(0.6, 0, 0, 0.6, 0, 200.sfit)
            self.signImageView.alpha = 0
            self.backgroundColor = .xBlack(0)
        }) { _ in
            self.removeFromSuperview()
        }
    }
    
}

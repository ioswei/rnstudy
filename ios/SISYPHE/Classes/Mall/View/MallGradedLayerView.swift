//
//  MallGradedLayerView.swift
//  SISYPHE
//
//  Created by blank on 2023/11/9.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QWidthScreen
import UIKit

class MallGradedLayerView: UIView {
    static let height: CGFloat = MallBannerHeaderView.frame.size.height + MallNavBarView.height

    override init(frame: CGRect) {
        super.init(frame: frame)
        setUpUI()
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    private func setUpUI() {
    }

    func setGradientLayer(color: UIColor) {
        if let gradientLayer = gradientLayer {
            gradientLayer.removeFromSuperlayer()
        }
        gradientLayer = CAGradientLayer()
        gradientLayer?.colors = [color.cgColor, color.withAlphaComponent(0).cgColor]
        gradientLayer?.locations = [0, 1]
        gradientLayer?.frame = CGRect(x: 0, y: 0, width: QWidthScreen, height: MallGradedLayerView.height)
        let proportion = MallNavBarView.height / MallGradedLayerView.height
        gradientLayer?.startPoint = CGPoint(x: 0.49, y: proportion)
        gradientLayer?.endPoint = CGPoint(x: 0.49, y: 0.94)
        if let gradientLayer = gradientLayer {
            layer.addSublayer(gradientLayer)
        }
    }

    var gradientLayer: CAGradientLayer?
}

//
//  OCROverlayView.swift
//  SISYPHE
//
//  Created by 张传海 on 2023/2/28.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class OCROverlayView: UIView {

    let cornerLineWidth: CGFloat = 8
    
    lazy var lineH1 = UIView().then { view in
        view.backgroundColor = .xWhite(0.8)
    }
    
    lazy var lineH2 = UIView().then { view in
        view.backgroundColor = .xWhite(0.8)
    }
    
    lazy var lineW1 = UIView().then { view in
        view.backgroundColor = .xWhite(0.8)
    }
    
    lazy var lineW2 = UIView().then { view in
        view.backgroundColor = .xWhite(0.8)
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        si.boderColor(.white, boderWidth: 2)
        backgroundColor = .clear
        initViews()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func initViews() {
        addSubviews([lineH1,lineH2,lineW1,lineW2])
        lineH1.snp.makeConstraints { make in
            make.height.equalTo(1.5)
            make.left.right.equalToSuperview()
            make.centerY.equalTo(self.height/3.0)
        }
        
        lineH2.snp.makeConstraints { make in
            make.height.equalTo(1.5)
            make.left.right.equalToSuperview()
            make.centerY.equalTo(self.height/3.0*2.0)
        }
        
        lineW1.snp.makeConstraints { make in
            make.width.equalTo(1.5)
            make.top.bottom.equalToSuperview()
            make.centerX.equalTo(self.width/3.0)
        }
        
        lineW2.snp.makeConstraints { make in
            make.width.equalTo(1.5)
            make.top.bottom.equalToSuperview()
            make.centerX.equalTo(self.width/3.0*2.0)
        }
    }
    
    override func layoutSubviews() {
        super.layoutSubviews()
        
        setNeedsDisplay()
    }
    
    override func draw(_ rect: CGRect) {
        UIColor.white.set()
        
        let context = UIGraphicsGetCurrentContext()
        context?.setStrokeColor(UIColor.white.cgColor)
        context?.beginPath()
        context?.setLineWidth(cornerLineWidth)

        let boldLineLength: CGFloat = 30
        // 左上
        context?.move(to: CGPoint(x: 0, y: 6))
        context?.addLine(to: CGPoint(x: boldLineLength, y: 6))

        // 右上
        context?.move(to: CGPoint(x: rect.width - boldLineLength, y: 6))
        context?.addLine(to: CGPoint(x: rect.width, y: 6))

        // 左下
        context?.move(to: CGPoint(x: 0, y: rect.height - 6))
        context?.addLine(to: CGPoint(x: boldLineLength, y: rect.height - 6))

        // 右下
        context?.move(to: CGPoint(x: rect.width - boldLineLength, y: rect.height - 6))
        context?.addLine(to: CGPoint(x: rect.width, y: rect.height - 6))
        
        context?.strokePath()
        context?.setShadow(offset: CGSize(width: 1, height: 1), blur: 0)
        
        lineH1.snp.updateConstraints { make in
            make.centerY.equalTo(rect.height/3.0)
        }
        
        lineH2.snp.updateConstraints { make in
            make.centerY.equalTo(rect.height/3.0*2.0)
        }
        
        lineW1.snp.updateConstraints { make in
            make.centerX.equalTo(rect.width/3.0)
        }
        
        lineW2.snp.updateConstraints { make in
            make.centerX.equalTo(rect.width/3.0*2.0)
        }
    }

    
}

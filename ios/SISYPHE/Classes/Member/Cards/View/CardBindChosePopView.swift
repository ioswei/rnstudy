//
//  CardBindChosePopView.swift
//  SISYPHE
//
//  Created by 王科茗 on 2023/11/30.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//


import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QWidthScreen
import UIKit

class CardBindChosePopView: QModalView {
    var clickAction: ((Int) -> Void)?
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        backgroundColor = .xBlack(0.5)
        backViewHeight = 62*2+QHeightBottom
        let titleArr = ["新卡绑定","兑换码绑定"]
        for (index, item) in titleArr.enumerated() {
            let cellBtn = UIButton.init(type: .custom)
            cellBtn.qk.setProperty(font: .xRegular(14), title: item, fontColor: .black)
            cellBtn.frame = CGRect(x: 0, y: 62*index, width: Int(QWidthScreen), height: 62)
            backView.addSubview(cellBtn)
            cellBtn.addTarget(self, action: #selector(clickBindAction), for: .touchUpInside)
            cellBtn.tag = index
        }
        
        let lineView = UIView()
        lineView.backgroundColor = .adapterColor("#F0F0F0")
        backView.addSubview(lineView)
        lineView.snp.makeConstraints { make in
            make.left.equalTo(16)
            make.right.equalTo(-16)
            make.height.equalTo(0.5)
            make.top.equalTo(62)
        }
    }
    
    @objc func clickBindAction(sender: UIButton) {
        self.clickAction?(sender.tag)
        self.dismiss()
    }

}

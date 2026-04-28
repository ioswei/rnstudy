//
//  QCardCell.swift
//  SISYPHE
//
//  Created by liyuanbo on 2019/12/18.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//

import class SiSYPHEBase.BaseCollectionCell
import class SiSYPHEBase.BaseCell
import let SiSYPHEBase.QWidthScreen
import SiSYPHEBase
import UIKit


class QCardCell: BaseCell {

    // MARK: - viewLayout
    override func viewLayout() {
        self.selectionStyle = .none
        self.backgroundColor = .clear
        self.contentView.backgroundColor = .clear
        self.contentView.addSubview(shadowView)
        self.shadowView.addSubview(frameView)
        self.isSkeletonable = true
        self.contentView.isSkeletonable = true
    }

    // MARK: - makeConstraints
    func makeConstraints() {
        self.shadowView.si.addShadowRoundCorner(corner: 4)
        self.shadowView.snp.makeConstraints { (maker) in
            maker.centerX.equalTo(16+(QWidthScreen-32)/2)
            maker.width.equalTo(QWidthScreen-32)
            maker.top.equalTo(0.fit)
            maker.bottom.equalTo(-12)
        }
        self.frameView.snp.makeConstraints { (maker) in
            maker.edges.equalToSuperview()
        }
    }

    lazy var shadowView: UIView = {
        let view = UIView()
        view.isSkeletonable = true
        
        return view
    }()

    lazy var frameView: UIView = {
        let view = UIView()
        view.isSkeletonable = true
        view.backgroundColor = .white
        view.cornerRadius = 4
        return view
    }()
}

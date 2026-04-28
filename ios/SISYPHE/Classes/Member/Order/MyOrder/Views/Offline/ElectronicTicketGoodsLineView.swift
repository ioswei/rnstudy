//
//  ElectronicTicketGoodsLineView.swift
//  SISYPHE
//
//  Created by blank on 2023/2/24.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class ElectronicTicketGoodsLineView: UITableViewHeaderFooterView {

    override init(reuseIdentifier: String?) {
        super.init(reuseIdentifier: reuseIdentifier)
        self.backgroundColor = .clear
        self.backgroundColor = .clear
        self.contentView.addSubview(lineView)
        self.contentView.addSubview(lineSecondView)
        self.lineView.snp.updateConstraints { (maker) in
            maker.centerY.equalToSuperview()
            maker.left.equalToSuperview().offset(24)
            maker.right.equalToSuperview().offset(-24)
            maker.height.equalTo(1)
        }
        self.lineSecondView.snp.updateConstraints { (maker) in
            maker.centerY.equalTo(lineView.snp.centerY).offset(2)
            maker.left.equalToSuperview().offset(24)
            maker.right.equalToSuperview().offset(-24)
            maker.height.equalTo(1)
        }
        DispatchQueue.main.asyncAfter(deadline: .now()) {
            QTools.drawLineDashByCAShapeLayer(self.lineView, 4, 3, .black, true)
            QTools.drawLineDashByCAShapeLayer(self.lineSecondView, 4, 3, .black, true)
        }
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    lazy var lineView = UIView().then { (view) in
        view.backgroundColor = .xBlack(0.08)
        view.clipsToBounds = true
    }

    lazy var lineSecondView = UIView().then { (view) in
        view.backgroundColor = .xBlack(0.08)
        view.clipsToBounds = true
    }

}

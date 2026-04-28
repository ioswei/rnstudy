//
//  ActivityGiftBottomView.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/7/16.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QHeightScreen
import UIKit


class ActivityGiftBottomView: UIView {

    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    func viewLayout() {
        self.backgroundColor = UIColor.white
        self.addSubview(self.selectdesLable)
        self.addSubview(self.selectNumberLable)
        self.addSubview(self.confirmButton)

        if QHeightBottom > 0 {
            self.confirmButton.snp.makeConstraints { maker in
                maker.right.equalTo(-16)
                maker.top.equalTo(14)
                maker.width.equalTo(88)
                maker.height.equalTo(44)
            }
        } else {
            self.confirmButton.snp.makeConstraints { maker in
                maker.right.equalTo(-16)
                maker.height.equalTo(44)
                maker.centerY.equalToSuperview()
                maker.width.equalTo(88)
            }
        }

        self.selectdesLable.setContentHuggingPriority(.required, for: .horizontal)
        self.selectdesLable.snp.makeConstraints { maker in
            maker.left.equalTo(16)
            maker.centerY.equalTo(confirmButton)
        }

        self.selectNumberLable.snp.makeConstraints { maker in
            maker.left.equalTo(selectdesLable.snp.right).offset(8)
            maker.centerY.equalTo(selectdesLable)
        }
    }

    lazy var selectNumberLable: UILabel = {
        let view = UILabel()
        view.font =  .xLight(14)
        view.textAlignment = .left
        view.textColor = .black
        view.text = "0/0种商品"
        view.lineBreakMode = .byTruncatingTail
        view.isHidden = true
        return view
    }()

    lazy var selectdesLable: UILabel = {
        let view = UILabel()
        view.font = .xLight(14)
        view.textAlignment = .left
        view.textColor = .black
        view.text = "已选"
        view.lineBreakMode = .byTruncatingTail
        view.isHidden = true
        return view
    }()

    lazy var confirmButton = UIButton().then { (button) in
        button.titleLabel?.font = .xMedium(14)
        button.setTitleColor(.white, for: .normal)
        button.setTitle("完成", for: .normal)
        button.si.viewRadius(4)
        button.si.backgroundColor(UIColor.x046626, for: .normal)
        button.si.backgroundColor(UIColor.xC1C1C1, for: .disabled)
    }
}

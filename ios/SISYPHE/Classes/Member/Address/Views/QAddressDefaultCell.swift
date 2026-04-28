//
//  QAddressDefaultCell.swift
//  SISYPHE
//
//  Created by 西西弗文化传播有限公司 on 2019/11/18.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//


import class RxSwift.DisposeBag
import UIKit

class QAddressDefaultCell: UITableViewCell {
    var disposeBag = DisposeBag()
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        
        viewLayout()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    override func prepareForReuse() {
        super.prepareForReuse()
        disposeBag = DisposeBag()
    }
    
    // MARK: - viewLayout
    func viewLayout() {
        self.contentView.addSubview(self.titleLabel)
        self.titleLabel.snp.makeConstraints { (maker) in
            maker.top.bottom.equalToSuperview()
            maker.leading.equalToSuperview().offset(20)
            maker.height.equalTo(55)
        }
        
        self.contentView.addSubview(self.switchButton)
        self.switchButton.snp.makeConstraints { (maker) in
            maker.trailing.equalToSuperview().offset(-20)
            maker.centerY.equalTo(self.titleLabel)
        }
    }
    
    // MARK: - lazy properties
    lazy var titleLabel: UILabel = {
        let view = UILabel()
        view.font = .xRegular(14)
        view.textColor = .black
        view.numberOfLines  = 1
        view.text = R.string.localizable.addressSetDefaultTitle()
        return view
    }()
    
    lazy var switchButton: UISwitch = {
        let view = UISwitch()
        view.onTintColor = UIColor(hex: 0x338759)
        view.tintColor = UIColor(hex: 0xCFCFCF)
        return view
    }()
    
    lazy var backView: UIView = {
        let view = UIView()
        view.isUserInteractionEnabled = true
        view.backgroundColor = .xFAFAFA
        
        return view
    }()
    
    lazy var tipsView: UIButton = {
        let view = UIButton()
        view.titleLabel?.font = .xRegular(13)
        view.titleLabel?.numberOfLines = 0
        view.setTitleColor(.xBlack(0.65), for: .normal)
        view.setImage(R.image.ic_order_attention(), for: .normal)
        view.setTitle(R.string.localizable.addressLimitExplain(), for: .normal)
        view.contentHorizontalAlignment = .left
        view.titleEdgeInsets = UIEdgeInsets(top: 0, left: 5.fit, bottom: 0, right: 0)
        
        return view
    }()

}

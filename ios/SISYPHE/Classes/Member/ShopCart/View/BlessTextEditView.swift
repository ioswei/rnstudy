//
//  BlessTextEditView.swift
//  SISYPHE
//
//  Created by Link on 2023/7/24.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import enum SiSYPHEBase.VerticalAlignment
import class SiSYPHEBase.SISLabel
import typealias SiSYPHEBase.Function
import UIKit


class BlessTextEditView: UIView {
    var ktitleLabelLeft: CGFloat = 38
    var ktitleLabelRight: CGFloat = 14
    
    var choseSelfWriteBlock: Function?
    /// 更新弹框
    var updateGiftBlock: Function?

    override init(frame: CGRect) {
        super.init(frame: frame)
        self.backgroundColor = UIColor.clear
        viewLayout()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    @objc func selClick() {
        if self.checkButton.isSelected == true {
            return
        }
        isEdit = true
        self.choseSelfWriteBlock?()
    }
    
    var currentHeight: CGFloat = 139 - 66
    
    /// 是否是编辑状态
    var isEdit: Bool = false {
        didSet {
            if isEdit {
                self.checkButton.isSelected = true
                bgView.isHidden = false
                countLabel.isHidden = false
                bgView.snp.updateConstraints { make in
                    make.height.equalTo(76)
                }
                currentHeight = 139
                textView.becomeFirstResponder()
            } else {
                self.checkButton.isSelected = false
                bgView.isHidden = true
                countLabel.isHidden = true
                bgView.snp.updateConstraints { make in
                    make.height.equalTo(10)
                }
                currentHeight = 139 - 66
            }
            self.updateGiftBlock?()
        }
    }
    
    func viewLayout() {
        addSubviews([checkButton, titleLabel, rightImageView,selButton])
        checkButton.snp.makeConstraints { make in
            make.width.height.equalTo(16)
            make.centerY.equalTo(titleLabel)
            make.left.equalTo(12)
        }
        
        selButton.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.height.equalTo(30)
            make.centerY.equalTo(titleLabel)
        }
        
        titleLabel.snp.makeConstraints { make in
            make.left.equalTo(ktitleLabelLeft)
            make.top.equalToSuperview().offset(9.5)
            make.height.equalTo(20)
        }
        
        rightImageView.snp.makeConstraints { make in
            make.left.equalTo(titleLabel.snp.right).offset(4)
            make.centerY.equalTo(titleLabel)
            make.width.height.equalTo(12)
        }
        
        addSubview(bgView)
        bgView.snp.makeConstraints { (make) in
            make.left.equalTo(10)
            make.right.equalTo(-12)
            make.top.equalTo(titleLabel.snp.bottom).offset(12)
            make.height.equalTo(76)
        }
        bgView.addSubview(textView)
        textView.snp.makeConstraints { (make) in
            make.top.left.right.bottom.equalToSuperview()
        }
        addSubview(countLabel)
        countLabel.snp.makeConstraints { (make) in
            make.top.equalTo(bgView.snp.bottom).offset(4.8)
            make.right.equalTo(-12)
            make.width.equalTo(100)
            make.height.equalTo(17)
            make.bottom.equalToSuperview()
        }
    }
    
    lazy var bgView: UIView = {
        let view = UIView()
        view.backgroundColor = .adapterColor("#FAF1D8")
        view.si.viewRadius(4)
        return view
    }()
    
    lazy var countLabel: UILabel = {
        let view = UILabel()
        view.font = .xRegular(12)
        view.textAlignment = .right
        view.textColor = .x333333
        view.numberOfLines  = 1
        view.textAlignment = .right
        view.text = "0/40"
        return view
    }()
    
    lazy var textView: TextViewMaster = {
        let view = TextViewMaster()
        view.font = .xRegular(14)
        view.textColor = UIColor.black
        view.backgroundColor = .clear
        view.cornerRadius = 4
        view.textContainerInset = UIEdgeInsets(top: 16, left: 7, bottom: 16, right: 7)
        return view
    }()

    
    let checkButton = NoHighlightButton().then { button in
        button.isUserInteractionEnabled = false
        button.contentHorizontalAlignment = .right
        button.setImage(R.image.ic_giftService_btn_nomal(), for: .normal)
        button.setImage(R.image.ic_giftService_btn_select(), for: .selected)
    }
    
    lazy var selButton = UIButton().then { button in
        button.addTarget(self, action: #selector(selClick), for: .touchUpInside)
    }
    
    lazy var titleLabel = SISLabel().then { (maker) in
        maker.textColor = .adapterColor("#B38345")
        maker.font = .xRegular(14)
        maker.textAlignment = .left
        maker.verticalAlignment = .VerticalAlignmentTop
        maker.text = "自己写两句"
        maker.numberOfLines = 0
    }
    
    lazy var rightImageView = UIImageView(image: R.image.ic_bless_edit()).then { imageView in
        imageView.isHidden = false
    }
}

//
//  ChildrenRankCell.swift
//  SISYPHE
//
//  Created by 张晨曦 on 2022/11/3.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import UIKit


class ChildrenRankCell: UITableViewCell {
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.selectionStyle = .none
        self.backgroundColor = .clear
        
        contentView.addSubview(whiteBgView)
        whiteBgView.addSubview(bigTitleLabel)
        whiteBgView.addSubview(allBtn)
        
        whiteBgView.addSubview(thirdIcon)
        whiteBgView.addSubview(secondIcon)
        whiteBgView.addSubview(firstIcon)
        
        whiteBgView.addSubview(firstLabel)
        whiteBgView.addSubview(secondLabel)
        whiteBgView.addSubview(thirdLabel)
        
        setUI()
    }
    
    func configData(model: ChildrenRankListModel, row: Int) {
        
        bigTitleLabel.text = model.title
        
        var nameArr = [String]()
        var imgUrlArr = [String]()
        
        for item in model.goodsInfos {
            nameArr.append(item.name)
            imgUrlArr.append(item.imgUrl)
        }
        
        if imgUrlArr.count < 1 {
            firstIcon.image = R.image.children_ranklist_default_first()
            secondIcon.image = R.image.children_ranklist_default_second()
            thirdIcon.image = R.image.children_ranklist_default_third()
        } else if imgUrlArr.count < 2 {
            firstIcon.si.loadImagePath(path: imgUrlArr[0], placeholder: R.image.children_ranklist_default_first(), true)
            secondIcon.image = R.image.children_ranklist_default_second()
            thirdIcon.image = R.image.children_ranklist_default_third()
        } else if imgUrlArr.count < 3 {
            firstIcon.si.loadImagePath(path: imgUrlArr[0], placeholder: R.image.children_ranklist_default_first(), true)
            secondIcon.si.loadImagePath(path: imgUrlArr[1], placeholder: R.image.children_ranklist_default_second(), true)
            thirdIcon.image = R.image.children_ranklist_default_third()
        } else {
            firstIcon.si.loadImagePath(path: imgUrlArr[0], placeholder: R.image.children_ranklist_default_first(), true)
            secondIcon.si.loadImagePath(path: imgUrlArr[1], placeholder: R.image.children_ranklist_default_second(), true)
            thirdIcon.si.loadImagePath(path: imgUrlArr[2], placeholder: R.image.children_ranklist_default_third(), true)
        }
        
        if nameArr.count < 1 { return }
        let str1 = "1.  " + nameArr[0]
        let attributedString1 = NSMutableAttributedString(string: str1)
        attributedString1.addAttribute(.foregroundColor, value: UIColor.adapterColor("#E04D0A"), range: NSRange(location: 0, length: 4))
        attributedString1.addAttribute(.font, value: UIFont.xSemibold(12), range: NSRange(location: 0, length: 4))
        firstLabel.attributedText = attributedString1
        
        if nameArr.count < 2 { return }
        let str2 = "2. " + nameArr[1]
        let attributedString2 = NSMutableAttributedString(string: str2)
        attributedString2.addAttribute(.foregroundColor, value: UIColor.adapterColor("#F65906"), range: NSRange(location: 0, length: 3))
        attributedString2.addAttribute(.font, value: UIFont.xSemibold(12), range: NSRange(location: 0, length: 3))
        secondLabel.attributedText = attributedString2
        
        if nameArr.count < 3 { return }
        let str3 = "3. " + nameArr[2]
        let attributedString3 = NSMutableAttributedString(string: str3)
        attributedString3.addAttribute(.foregroundColor, value: UIColor.adapterColor("#F68558"), range: NSRange(location: 0, length: 3))
        attributedString3.addAttribute(.font, value: UIFont.xSemibold(12), range: NSRange(location: 0, length: 3))
        thirdLabel.attributedText = attributedString3
        
        if row == 0 {
            whiteBgView.snp.updateConstraints { make in
                make.top.equalToSuperview().offset(12)
            }
        } else {
            whiteBgView.snp.updateConstraints { make in
                make.top.equalToSuperview().offset(8)
            }
        }
    }
    
    func setUI() {
        whiteBgView.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(16)
            make.top.equalToSuperview().offset(8)
            make.right.equalToSuperview().offset(-16)
            make.bottom.equalToSuperview()
        }
        
        bigTitleLabel.snp.makeConstraints { make in
            make.left.top.equalToSuperview().offset(12)
        }
        
        allBtn.snp.makeConstraints { make in
            make.centerY.equalTo(bigTitleLabel)
            make.right.equalToSuperview().offset(-12)
        }
        
        firstIcon.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(12)
            make.top.equalTo(bigTitleLabel.snp.bottom).offset(8)
            make.width.equalTo(55)
            make.height.equalTo(65)
        }
        
        secondIcon.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(32)
            make.top.equalTo(bigTitleLabel.snp.bottom).offset(23)
            make.width.equalTo(43)
            make.height.equalTo(50)
        }
        
        thirdIcon.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(49)
            make.top.equalTo(bigTitleLabel.snp.bottom).offset(33)
            make.width.equalTo(34)
            make.height.equalTo(40)
        }
        
        firstLabel.snp.makeConstraints { make in
            make.left.equalTo(thirdIcon.snp.right).offset(10)
            make.right.equalToSuperview().offset(-15)
            make.top.equalTo(firstIcon.snp.top).offset(6)
        }
        
        secondLabel.snp.makeConstraints { make in
            make.left.equalTo(thirdIcon.snp.right).offset(10)
            make.right.equalToSuperview().offset(-15)
            make.top.equalTo(firstLabel.snp.bottom).offset(2)
        }
        
        thirdLabel.snp.makeConstraints { make in
            make.left.equalTo(thirdIcon.snp.right).offset(10)
            make.right.equalToSuperview().offset(-15)
            make.top.equalTo(secondLabel.snp.bottom).offset(2)
        }
        
        allBtn.si.imagePosition(at: .right, space: 2)
    }
    
    private lazy var whiteBgView: UIView = {
        let view = UIView()
        view.backgroundColor = .white
        view.si.addShadowRoundCorner(ofColor: .adapterColor("#696969"), radius: 12, corner: 8, offset: CGSize(width: 0, height: 1), opacity: 0.07)
        return view
    }()
    
    private let bigTitleLabel: UILabel = {
        let label = UILabel()
        label.textColor = .black
        label.font = .sBold16
        return label
    }()
    
    private lazy var allBtn: UIButton = {
        let button = UIButton()
        button.setTitle("全部", for: .normal)
        button.setTitleColor(.x999999, for: .normal)
        button.titleLabel?.textAlignment = .right
        button.titleLabel?.font = .xRegular(12)
        button.setImage(R.image.children_rank_grayArrow(), for: .normal)
        button.isUserInteractionEnabled = false
        return button
    }()
    
    private let firstIcon: UIImageView = {
        let imgView = UIImageView()
        imgView.layer.cornerRadius = 5
        imgView.layer.masksToBounds = true
        return imgView
    }()
    
    private let secondIcon: UIImageView = {
        let imgView = UIImageView()
        imgView.layer.cornerRadius = 5
        imgView.layer.masksToBounds = true
        imgView.alpha = 0.55
        return imgView
    }()
    
    private let thirdIcon: UIImageView = {
        let imgView = UIImageView()
        imgView.layer.cornerRadius = 5
        imgView.layer.masksToBounds = true
        imgView.alpha = 0.45
        return imgView
    }()
    
    private let firstLabel: UILabel = {
        let label = UILabel()
        label.font = .xRegular(12)
        label.textColor = .x333333
        label.lineBreakMode = .byTruncatingTail
        return label
    }()
    
    private let secondLabel: UILabel = {
        let label = UILabel()
        label.font = .xRegular(12)
        label.textColor = .x333333
        label.lineBreakMode = .byTruncatingTail
        return label
    }()
    
    private let thirdLabel: UILabel = {
        let label = UILabel()
        label.font = .xRegular(12)
        label.textColor = .x333333
        label.lineBreakMode = .byTruncatingTail
        return label
    }()
}

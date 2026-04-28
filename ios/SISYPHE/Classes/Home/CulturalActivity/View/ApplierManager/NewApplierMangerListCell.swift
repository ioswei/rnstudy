//
//  NewApplierMangerListCell.swift
//  SISYPHE
//
//  Created by LuoHuanyu on 2024/6/25.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import struct SiSYPHEUIKit.SpacingMacro
import UIKit

class NewApplierManagerListCell: UITableViewCell {
    var applierModel: ApplierModel? {
        didSet {
            nameLabel.text = applierModel?.name
            identityLabel.text = self.replaceMiddleWithAsterisk(applierModel?.credentialsNo ?? "")
            selectedCell(flag: applierModel?.selected ?? false)
            switch applierModel?.credentialsType {
            case .idcard:
                identityTitleLabel.text = "身份证:"
                break
            case .hk_card:
                identityTitleLabel.text = "港澳居民往来内地通行证:"
                break
            case .tw_card:
                identityTitleLabel.text = "台胞证:"
                break
            case .passport:
                identityTitleLabel.text = "护照:"
                break
            default:
                identityTitleLabel.text = "身份证:"
            }
        }
    }

    func replaceMiddleWithAsterisk(_ inputString: String) -> String {
        var result = inputString
        if inputString.count >= 3 {
            let firstIndex = inputString.index(after: inputString.startIndex)
            let lastIndex = inputString.index(before: inputString.endIndex)
            let middleRange = firstIndex ..< lastIndex
            let asteriskString = String(repeating: "*", count: inputString.distance(from: firstIndex, to: lastIndex))
            result.replaceSubrange(middleRange, with: asteriskString)
        }
        return result
    }

    lazy var backContentView = UIView().then { view in
        view.backgroundColor = .white
        view.cornerRadius = 4
    }

    lazy var identityTitleLabel = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(14), title: "身份证", fontColor: .color_text_icon_black_3)
        label.numberOfLines = 0
    }

    lazy var nameLabel = UILabel().then { label in
        label.qk.setProperty(font: .xMedium(14), title: "", fontColor: .color_text_icon_black_1)
    }

    lazy var identityLabel = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(14), title: "", fontColor: .color_text_icon_black_3)
    }

    lazy var selectImageView = UIImageView().then { imageView in
        imageView.image = R.image.applyComfirm_header_question_sel()
    }

    lazy var normalImageView = UIImageView().then { imageView in
        imageView.image = R.image.applyComfirm_header_question_nor()
    }

    /// 隐藏选中
    func selectedHidden(enable: Bool) {
        backContentView.backgroundColor = .white
        selectImageView.isHidden = true
        normalImageView.isHidden = true
    }

    func selectedCell(flag: Bool) {
        if flag == true {
            normalImageView.isHidden = true
            selectImageView.isHidden = false
        } else {
            normalImageView.isHidden = false
            selectImageView.isHidden = true
        }
    }

    func layoutView() {
        contentView.addSubview(backContentView)
        backContentView.snp.makeConstraints { make in
            make.left.equalTo(contentView).offset(SpacingMacro.spacing_s)
            make.right.equalTo(contentView).offset(-SpacingMacro.spacing_s)
            make.top.equalTo(contentView)
            make.bottom.equalTo(contentView).offset(-SpacingMacro.spacing_xl)
        }

        backContentView.addSubview(identityTitleLabel)
        backContentView.addSubview(nameLabel)
        backContentView.addSubview(identityLabel)
        backContentView.addSubview(selectImageView)
        backContentView.addSubview(normalImageView)

        identityTitleLabel.snp.makeConstraints { make in
            make.left.equalToSuperview()
            make.top.equalTo(nameLabel.snp.bottom).offset(SpacingMacro.spacing_xxs)
            make.height.equalTo(20)
        }

        nameLabel.snp.makeConstraints { make in
            make.left.equalToSuperview()
            make.top.equalToSuperview()
            make.height.equalTo(20)
        }

        identityLabel.snp.makeConstraints { make in
            make.left.equalTo(identityTitleLabel.snp.right).offset(6)
            make.centerY.equalTo(identityTitleLabel)
            make.height.equalTo(20)
        }

        selectImageView.snp.makeConstraints { make in
            make.right.equalToSuperview().offset(-10)
            make.centerY.equalToSuperview()
            make.width.height.equalTo(20)
        }

        normalImageView.snp.makeConstraints { make in
            make.right.equalToSuperview().offset(-10)
            make.centerY.equalToSuperview()
            make.width.height.equalTo(20)
        }
    }

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        backgroundColor = .clear
        selectionStyle = .none
        clipsToBounds = true
        layoutView()
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    override func awakeFromNib() {
        super.awakeFromNib()
        // Initialization code
    }

    override func setSelected(_ selected: Bool, animated: Bool) {
        super.setSelected(selected, animated: animated)

        // Configure the view for the selected state
    }
}

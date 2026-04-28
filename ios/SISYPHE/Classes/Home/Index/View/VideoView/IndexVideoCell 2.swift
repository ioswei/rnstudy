//
//  IndexVideoCell.swift
//  SISYPHE
//
//  Created by Link on 2022/8/19.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import class SiSYPHEBase.BaseCell
import SiSYPHEBase
import UIKit

class IndexVideoCell: BaseCell {
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.backgroundColor = .clear
        self.selectionStyle = .none
        self.contentView.addSubviews([self.frameView, self.labelView])
        self.frameView.addSubviews([self.titleLabel,
                                    self.viewButton,
                                    self.thumbButton])
        self.makeConstraints()
    }

    @available(*, unavailable)
    required init?(coder aDecoder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    func makeConstraints() {
        self.frameView.snp.makeConstraints { make in
            make.top.equalToSuperview()
            make.leading.equalToSuperview().offset(16)
            make.trailing.equalToSuperview().offset(-16)
            make.bottom.equalToSuperview().offset(-20)
        }
        self.labelView.snp.makeConstraints { make in
            make.leading.equalToSuperview().offset(10)
            make.top.equalToSuperview().offset(16)
            make.size.equalTo(CGSize(width: 48, height: 27))
        }
        
        frameView.addSubview(backgroundContent)
        backgroundContent.addSubview(background)
        backgroundContent.snp.makeConstraints { make in
            make.leading.top.trailing.equalToSuperview()
            make.height.equalTo(205.fit+4)
        }
        self.background.snp.makeConstraints { make in
            make.leading.top.trailing.equalToSuperview()
            make.height.equalTo(222.fit)
        }
        background.addSubview(palyIcon)
        palyIcon.snp.makeConstraints { make in
            make.right.bottom.equalTo(background).offset(-15)
            make.size.equalTo(CGSize(width: 44, height: 44))
        }
        
        self.titleLabel.snp.makeConstraints { make in
            make.top.equalTo(self.background.snp.bottom).offset(18)
            make.leading.equalToSuperview().offset(16)
            make.trailing.equalToSuperview().offset(-16)
            make.bottom.equalToSuperview().offset(-33).priority(.high)
        }

        self.thumbButton.snp.makeConstraints { make in
            make.trailing.equalToSuperview().offset(-18)
            make.bottom.equalToSuperview().offset(-12)
            make.height.equalTo(20)
        }
        self.viewButton.snp.makeConstraints { make in
            make.right.equalTo(self.thumbButton.snp.left).offset(-14)
            make.centerY.height.equalTo(self.thumbButton)
        }
    }
    
    override var model: Any? {
        didSet {
            if let model = self.model as? ArticleListModel {
                self.titleLabel.text = model.title
                self.titleLabel.lineHeight(27, .justified, lineBreakMode: .byTruncatingTail)
                self.viewButton.setTitle(model.viewNumStr, for: .normal)
                self.viewButton.imagePosition(at: .left, space: 4)
                self.thumbButton.setTitle(model.thumbsUpNumStr, for: .normal)
                self.thumbButton.imagePosition(at: .left, space: 4)
                self.background.sLoadImageUrlString(path: model.showImgDTO.showHomeImg?.first ?? "")
            }
        }
    }
    
    let titleLabel = UILabel().then { label in
        label.font = .sBold(18)
        label.numberOfLines = 2
        label.lineBreakMode = .byTruncatingTail
        label.text = "　　　　　　　　"
        label.lineHeight(27)
    }

    let backgroundContent = UIView().then { view in
        view.cornerRadius = 4
    }
    let background = UIImageView().then { imageView in
        imageView.contentMode = .scaleAspectFill
        imageView.layer.maskedCorners = .layerMinXMaxYCorner
        imageView.layer.masksToBounds = true
    }
    
    let labelView = UIButton().then { button in
        button.isUserInteractionEnabled = false
        button.setBackgroundImage(R.image.home_index_video(), for: .normal)
    }

    let viewButton = UIButton().then { button in
        button.isUserInteractionEnabled = false
        button.contentHorizontalAlignment = .right
        button.titleLabel?.font = .xRegular(14)
        button.setTitleColor(.x999999, for: .normal)
        button.setTitle("0", for: .normal)
        button.setImage(R.image.home_card_view_icon(), for: .normal)
    }

    let thumbButton = UIButton().then { button in
        button.isUserInteractionEnabled = false
        button.contentHorizontalAlignment = .right
        button.titleLabel?.font = .xRegular(14)
        button.setTitleColor(.x999999, for: .normal)
        button.setTitle("0", for: .normal)
        let image = R.image.index_thumb()
        button.setImage(image, for: .normal)
    }
    
    let palyIcon = UIImageView.init(image: R.image.home_index_video_play())

    let frameView = UIView().then { view in
        view.backgroundColor = .white
        view.addShadowRoundCorner(corner: 4)
    }
}

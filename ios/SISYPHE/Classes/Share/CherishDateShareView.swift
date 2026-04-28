//
//  CherishDateShareCardView.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/12/29.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class CherishDateShareView: UIView {
    
    static let height: CGFloat = 800
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
    }

    required init?(coder aDecoder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    // MARK: - viewLayout
    func viewLayout() {
        self.addSubview(self.backImageView)
        self.backImageView.snp.makeConstraints { make in
            make.left.right.top.equalToSuperview()
            make.bottom.equalToSuperview().offset(1) //图有瑕疵，有白边
        }
        self.addSubview(self.topShadowView)
        self.addSubview(self.bottomShadowView)

        self.addSubview(self.dateView)
        self.dateView.snp.makeConstraints { make in
            make.left.equalTo(16)
            make.right.equalTo(-16)
            make.top.equalTo(90)
            make.height.equalTo(294)
        }
        self.addSubview(self.logoTopImageView)
        self.logoTopImageView.snp.makeConstraints { make in
            make.bottom.equalTo(self.dateView.snp.top).offset(-16)
            make.centerX.equalToSuperview()
        }

        self.addSubview(self.contentView)
        self.contentView.snp.makeConstraints { make in
            make.left.equalTo(16)
            make.right.equalTo(-16)
            make.height.equalTo(291-192+192)
            make.top.equalTo(self.dateView.snp.bottom).offset(6)
        }

        self.addSubview(self.logoBottomImageView)
        self.logoBottomImageView.snp.makeConstraints { make in
            make.top.equalTo(self.contentView.snp.bottom).offset(16)
            make.centerX.equalToSuperview()
        }

        self.topShadowView.snp.makeConstraints { make in
            make.edges.equalTo(self.dateView)
        }
        self.bottomShadowView.snp.makeConstraints { make in
            make.edges.equalTo(self.contentView)
        }

        self.addSubview(self.leftIconRingImageView)
        self.leftIconRingImageView.snp.makeConstraints { make in
            make.left.equalTo(44)
            make.height.equalTo(46)
            make.centerY.equalTo(self.dateView.snp.bottom).offset(3)
            make.width.equalTo(16)
        }

        self.addSubview(self.righIconRingImageView)
        self.righIconRingImageView.snp.makeConstraints { make in
            make.right.equalTo(-44)
            make.centerY.width.height.equalTo(leftIconRingImageView)
        }
    }
    
    var model: FocusConfigCalendarModel? {
        didSet {
            if let model = model {
                self.contentView.model = model
                self.dateView.model = model
                if model.festivalsBackImage == "mask_bg_no_fu" {
                    self.backImageView.image = R.image.mask_bg_no_fu()
                } else {
                    self.backImageView.si.setOSSImage(model.festivalsBackImage)
                }
                
                if self.model?.festivalsBackImage == "mask_bg" {
                    self.logoTopImageView.image = R.image.cherish_top_logo_green()
                } else {
                    self.logoTopImageView.image = R.image.cherish_top_logo_red()
                }
                if model.festivalsBackImage != "mask_bg_fu" {
                    self.backImageView.viewWithTag(999)?.isHidden = false
                }
                self.setNeedsLayout()
                self.layoutIfNeeded()
            }
        }
    }

    lazy var topShadowView: UIView = {
        let shadowView = UIView()
        shadowView.backgroundColor = .white
        shadowView.si.viewRadius(8)
        shadowView.addShadow(ofColor: UIColor.black.withAlphaComponent(0.16), radius: 8, offset: CGSize.init(width: 0, height: 6), opacity: 16)
        return shadowView
    }()

    lazy var bottomShadowView: UIView = {
        let shadowView = UIView()
        shadowView.backgroundColor = .white
        shadowView.si.viewRadius(8)
        shadowView.addShadow(ofColor: UIColor.black.withAlphaComponent(0.16), radius: 8, offset: CGSize.init(width: 0, height: 6), opacity: 16)
        return shadowView
    }()

    lazy var dateView: CherishDateView = {
        let dateView = CherishDateView()
        dateView.commentButton.isHidden = true
        return dateView
    }()

    lazy var contentView: CherishDateContentShareView = {
        let contentView = CherishDateContentShareView()
        return contentView
    }()

    lazy var  backImageView: UIImageView = {
        let backImageView = UIImageView()
        backImageView.contentMode = .scaleAspectFill

        let maskmageView = UIImageView()
        maskmageView.image = R.image.card_bg_arts()
        maskmageView.contentMode = .scaleAspectFill
        maskmageView.isHidden = true
        maskmageView.tag = 999
        backImageView.addSubview(maskmageView)
        maskmageView.snp.makeConstraints { make in
            make.left.right.top.equalToSuperview()
        }

        return backImageView
    }()

    lazy var  logoTopImageView: UIImageView = {
        let logoTopImageView = UIImageView()
        return logoTopImageView
    }()

    lazy var  logoBottomImageView: UIImageView = {
        let logoBottomImageView = UIImageView()
        logoBottomImageView.image = R.image.cherish_bottom_logo()
        logoBottomImageView.isHidden = true
        return logoBottomImageView
    }()

    lazy var  leftIconRingImageView: UIImageView = {
        let leftIconImageView = UIImageView()
        leftIconImageView.image = R.image.left_ringIcon()
        return leftIconImageView
    }()

    lazy var  righIconRingImageView: UIImageView = {
        let righIconImageView = UIImageView()
        righIconImageView.image = R.image.right_ringIcon()
        return righIconImageView
    }()
}

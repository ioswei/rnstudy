//
//  UserInfoHeaderView.swift
//  SISYPHE
//
//  Created by trimaximus on 2020/12/8.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//


import class RxSwift.MainScheduler
import typealias RxSwift.RxTimeInterval
import class RxSwift.PublishSubject
import protocol RxSwift.ReactiveCompatible
import UIKit
import SnapKit
import Then


let kMaxUserHeaderHeight:CGFloat = 146

class UserInfoHeaderView: UIView {

    static var viewHeight: CGFloat {
        return SiSYPHEAuth.isSignIn ? kMaxUserHeaderHeight : 92
    }

    private lazy var avatarBackground = UIView().then { (view) in
        view.clipsToBounds = false
        view.skeletonCornerRadius = 32
        let shadowView = UIView()
        shadowView.backgroundColor = .white
        shadowView.si.add(cornerRadius: 16, shadowColor: .x666666, shadowOffset: CGSize(width: 0, height: 10))
        view.addSubview(shadowView)
        shadowView.snp.makeConstraints { (maker) in
            maker.width.height.equalTo(32)
            maker.centerX.equalToSuperview()
            maker.bottom.equalToSuperview().offset(-16)
        }
        view.addSubview(self.avatarImageView)
        self.avatarImageView.snp.makeConstraints { (maker) in
            maker.edges.equalToSuperview()
        }
        view.addSubview(self.genderImageView)
        self.genderImageView.snp.makeConstraints { (maker) in
            maker.width.height.equalTo(20)
            maker.right.bottom.equalTo(self.avatarImageView)
        }
    }

    lazy var avatarImageView = UIImageView(image: R.image.pld_avatar_male()).then { (imageView) in
        imageView.backgroundColor = .white
        imageView.contentMode = .scaleAspectFill
        imageView.isSkeletonable = true
        imageView.cornerRadius = 32
        imageView.skeletonCornerRadius = 32
        imageView.si.addHeaderBorder()
    }

    lazy var genderImageView = UIImageView(image: R.image.ic_mine_man()).then { (imageView) in
        imageView.isHidden = true
        imageView.isSkeletonable = true
        imageView.skeletonCornerRadius = 10
    }

    lazy var nameLabel = UILabel().then { (label) in
        label.font = .sBold18
        label.textColor = .black
        label.isHidden = true
    }

    lazy var welcomeLabel = UILabel().then { (label) in
        label.isHidden = true
        label.font = .sBold18
        label.adjustsFontSizeToFitWidth = true
        label.minimumScaleFactor = 0.5
        label.textColor = .black
        label.text = "Hi,欢迎来到西西弗书店"
    }

    lazy var tipLabel = UILabel().then { (label) in
        label.isHidden = true
        label.font = .xLight(12)
        label.adjustsFontSizeToFitWidth = true
        label.minimumScaleFactor = 0.5
        label.textColor = UIColor(hex: 0xD7A462)
        label.text = "点击头像登录后获取更多精彩内容"
    }
    
    lazy var bubbleBtn = NoHighlightButton().then { btn in
        btn.isHidden = true
        btn.setImage(R.image.ic_login_guidance_arrow(), for: .normal)
    }
    
    lazy var bubbleLabel = UILabel().then { (label) in
        label.textColor = UIColor.white
        label.font = .xRegular(12)
        label.textAlignment = .left
        label.text = "首次登录领300元新用户专享好礼"
    }

    lazy var briefLabel = UILabel().then { (label) in
        label.font = .xRegular(14)
        label.textColor = .x666666
        label.text = "这个人很懒，什么都没有介绍。"
        label.isHidden = true
    }

    lazy var dynamicLabel = UILabel().then { (label) in
        label.font = .xRegular(14)
        label.textColor = .x999999
        label.isHidden = true
    }
    
    lazy var followLabel = UILabel().then { (label) in
        label.font = .xRegular(14)
        label.textColor = .x999999
        label.isHidden = true
    }

    lazy var beFollowedLabel = UILabel().then { (label) in
        label.font = .xRegular(14)
        label.textColor = .x999999
        label.isHidden = true
    }
    
    lazy var memberCodeBtn = UIButton().then { (btn) in
        let imageView = UIImageView(image: R.image.mine_memberCode())
        btn.addSubview(imageView)
        imageView.snp.makeConstraints { (make) in
            make.left.right.top.equalToSuperview()
            make.height.equalTo(30)
        }
        
        let label = UILabel.label(.xMedium(10), textColor: .adapterColor("#00511D"), text: "会员码")
        label.textAlignment = .center
        btn.addSubview(label)
        label.snp.makeConstraints { (maker) in
            maker.bottom.equalToSuperview()
            maker.centerX.equalToSuperview()
            maker.height.equalTo(20)
            maker.width.equalTo(30)
        }
    }

    lazy var tapGesture = PublishSubject<Void>()

    /// 官方认证图标
    lazy var IdIconView = UIImageView().then { icon in
        icon.isHidden = true
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.isSkeletonable = true
        self.viewLayout()
        self.bind()
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    func viewLayout() {
        self.addSubview(self.avatarBackground)
        self.avatarBackground.snp.makeConstraints { (maker) in
            maker.top.equalToSuperview().offset(10)
            maker.leading.equalToSuperview().offset(16)
            maker.width.height.equalTo(64)
        }

        let arrowImageView = UIImageView(image: R.image.iconPersonalHeaderDisclosure())
        self.addSubview(arrowImageView)
        arrowImageView.snp.makeConstraints { (maker) in
            maker.trailing.equalToSuperview().offset(-16)
            maker.centerY.equalTo(avatarImageView)
            maker.width.height.equalTo(16)
        }

        self.addSubview(self.welcomeLabel)
        self.welcomeLabel.snp.makeConstraints { (maker) in
            maker.left.equalTo(self.avatarBackground.snp.right).offset(12)
            maker.top.equalTo(self.avatarBackground).offset(12)
            maker.right.equalTo(arrowImageView.snp.left).offset(-12)
        }
        
        self.addSubview(self.tipLabel)
        self.tipLabel.snp.makeConstraints { (maker) in
            maker.left.right.equalTo(self.welcomeLabel)
            maker.top.equalTo(self.welcomeLabel.snp.bottom).offset(6)
        }
        
        self.addSubview(self.bubbleBtn)
        self.bubbleBtn.addSubview(self.bubbleLabel)
        self.bubbleLabel.snp.makeConstraints { (make) in
            make.height.equalTo(16)
            make.left.equalTo(welcomeLabel).offset(8)
            make.top.equalTo(welcomeLabel.snp.bottom).offset(17)
        }
        
        self.bubbleBtn.snp.makeConstraints { make in
            make.top.equalTo(self.bubbleLabel.snp.top).offset(-13)
            make.left.equalTo(self.bubbleLabel.snp.left).offset(-8)
            make.bottom.equalTo(self.bubbleLabel).offset(8)
            make.width.equalTo(194)
        }

        self.addSubview(self.nameLabel)
        self.nameLabel.snp.makeConstraints { (maker) in
            maker.left.equalTo(self.avatarBackground.snp.right).offset(12)
//            maker.right.equalTo(arrowImageView.snp.left).offset(-12)
            maker.centerY.equalTo(self.avatarBackground)
            maker.right.lessThanOrEqualTo(arrowImageView.snp.left).offset(-24)
        }

        self.addSubview(IdIconView)
        IdIconView.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 18.fit, height: 18.fit))
            make.centerY.equalTo(nameLabel)
            make.left.equalTo(nameLabel.snp.right).offset(4)
        }
        
        self.addSubview(self.dynamicLabel)
        self.dynamicLabel.snp.makeConstraints { (maker) in
            maker.leading.equalToSuperview().offset(16)
            maker.bottom.equalToSuperview().offset(-8)
        }

        self.addSubview(self.followLabel)
        self.followLabel.snp.makeConstraints { (maker) in
            maker.firstBaseline.equalTo(self.dynamicLabel)
            maker.left.equalTo(self.dynamicLabel.snp.right).offset(24)
        }
        
        self.addSubview(self.beFollowedLabel)
        self.beFollowedLabel.snp.makeConstraints { (maker) in
            maker.firstBaseline.equalTo(self.followLabel)
            maker.left.equalTo(self.followLabel.snp.right).offset(24)
        }
        
        self.addSubview(memberCodeBtn)
        self.memberCodeBtn.snp.makeConstraints { make in
            make.right.equalToSuperview().offset(-27)
            make.bottom.equalTo(followLabel.snp.bottom)
            make.width.equalTo(33)
            make.height.equalTo(50)
        }
        
        self.addSubview(self.briefLabel)
        self.briefLabel.snp.makeConstraints { (maker) in
            maker.leading.equalToSuperview().offset(16)
            maker.trailing.equalToSuperview().offset(-60)
            maker.top.equalTo(memberCodeBtn.snp.top)
        }
        
        self.subviews.forEach { subview in
            subview.isSkeletonable = true
        }
    }
    
    override func layoutSubviews() {
        super.layoutSubviews()
        memberCodeBtn.si.imagePosition(at: .top, space: 5.fit)
    }

    func bind() {
        self.rx.tapGesture(configuration: { [weak self] (recognizer, _) in
            guard let self = self else { return }
            recognizer.delegate = self
        }).when(.recognized).subscribe(onNext: { [weak self] (_) in
            guard let self = self else { return }
            self.tapGesture.onNext(())
        }).disposed(by: self.rx.disposeBag)
        
        self.bubbleBtn.rx.tap.throttle(RxTimeInterval.seconds(1), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { (_) in
            ActivityNewUserAlertView().show(formType: .personal) {
                QLink.linkLogin()
            }
        }).disposed(by: self.rx.disposeBag)
    }

    func reloadData() {
        if SiSYPHEAuth.isSignIn {
            // 已登录
            self.welcomeLabel.isHidden = true
            self.tipLabel.isHidden = true
            self.nameLabel.isHidden = false
            self.briefLabel.isHidden = false
            self.memberCodeBtn.isHidden = false
            self.dynamicLabel.isHidden = false
            self.followLabel.isHidden = false
            self.beFollowedLabel.isHidden = false
            let gender = PersonalInfo.instance.genderType
            let avatarPlaceholder = gender == .female ? R.image.pld_avatar_female() : R.image.pld_avatar_male()
            self.avatarImageView.si.loadImagePath(path: PersonalInfo.instance.avatarUrl, placeholder: avatarPlaceholder)
            self.genderImageView.isHidden = gender == .unknown
            self.genderImageView.image = gender == .female ? R.image.ic_mine_woman() : R.image.ic_mine_man()
            self.nameLabel.text = PersonalInfo.instance.name
//            self.nameLabel.si.nikeNameOfficialLogo(isAdd: PersonalInfo.instance.isOfficialAccount, logoUrlString: PersonalInfo.instance.officialIdentityImageUrl)
            if PersonalInfo.instance.isOfficialAccount {
                //v1.11.0 测试提出 只隐藏名称 同步安卓
                IdIconView.isHidden = false
                IdIconView.si.loadImagePath(path: PersonalInfo.instance.officialIdentityImageUrl)
            } else {
                IdIconView.isHidden = true
            }
            self.briefLabel.text = PersonalInfo.instance.brief
            
            let dynamicAmount = PersonalInfo.instance.reviewCount.string
            let attributedDynamic = NSMutableAttributedString(string: "\(dynamicAmount) 动态")
            attributedDynamic.addAttributes([.font: UIFont.xMedium(16), .foregroundColor: UIColor.x333333],
                                           range: NSRange(location: 0, length: dynamicAmount.count))
            attributedDynamic.addAttributes(
                [.font: UIFont.xRegular(14), .foregroundColor: UIColor.x999999],
                range: NSRange(location: dynamicAmount.count, length: 3))
            self.dynamicLabel.attributedText = attributedDynamic
            
            let activeAmount = PersonalInfo.instance.focusAmount.activeAmount.string
            let attributedActive = NSMutableAttributedString(string: "\(activeAmount) 关注")
            attributedActive.addAttributes([.font: UIFont.xMedium(16), .foregroundColor: UIColor.x333333],
                                           range: NSRange(location: 0, length: activeAmount.count))
            attributedActive.addAttributes(
                [.font: UIFont.xRegular(14), .foregroundColor: UIColor.x999999],
                range: NSRange(location: activeAmount.count, length: 3))
            self.followLabel.attributedText = attributedActive
            
            let passiveAmount = PersonalInfo.instance.focusAmount.passtiveAmount.string
            let attributedPassive = NSMutableAttributedString(string: "\(passiveAmount) 被关注")
            attributedPassive.addAttributes([.font: UIFont.xMedium(16), .foregroundColor: UIColor.x333333],
                                            range: NSRange(location: 0, length: passiveAmount.count))
            attributedPassive.addAttributes(
                [.font: UIFont.xRegular(14), .foregroundColor: UIColor.x999999],
                range: NSRange(location: passiveAmount.count, length: 4))
            self.beFollowedLabel.attributedText = attributedPassive
            self.bubbleBtn.isHidden = true
        } else {
            // 未登录
            self.welcomeLabel.isHidden = false
            self.tipLabel.isHidden = false
            self.nameLabel.isHidden = true
            self.briefLabel.isHidden = true
            self.memberCodeBtn.isHidden = true
            self.dynamicLabel.isHidden = true
            self.followLabel.isHidden = true
            self.beFollowedLabel.isHidden = true
            self.genderImageView.isHidden = true
            self.avatarImageView.image = R.image.pld_avatar_male()
            self.IdIconView.isHidden = true
            if SiSYPHEAuth.mobile.count == 0 && ShareData.instance.loginActivityModel?.betweenActivityTime == true {
                self.bubbleBtn.isHidden = false
            } else {
                self.bubbleBtn.isHidden = true
            }
        }

        self.snp.updateConstraints { (maker) in
            maker.height.equalTo(Self.viewHeight)
        }
    }

}

extension UserInfoHeaderView: UIGestureRecognizerDelegate {
    func gestureRecognizer(_ gestureRecognizer: UIGestureRecognizer, shouldReceive touch: UITouch) -> Bool {
        if let touchView = touch.view {
            if touchView.isEqual(self.followLabel) || touchView.isEqual(self.beFollowedLabel) {
                return false
            }
        }
        return true
    }
}

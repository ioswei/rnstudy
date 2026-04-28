//
//  NotesScoreShareView.swift
//  SISYPHE
//
//  Created by awl on 2024/1/2.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import SnapKit


class NotesScoreShareView: UIView {

    
    static let height: CGFloat = 812.fit
    
    // MARK: - Setter
    var shareModel: ShareModel = ShareModel() {
        didSet {
            self.shareDateStr = shareModel.shareUrl ?? ""
            
            let gender = PersonalInfo.instance.genderType
            let avatarPlaceholder = gender == .female ? R.image.pld_avatar_female() : R.image.pld_avatar_male()
            avatarImageView.si.loadImagePath(path: PersonalInfo.instance.avatarUrl, placeholder: avatarPlaceholder)
            nameLabel.text = "\(PersonalInfo.instance.name)"
            
            //分数处理
            let scoreStr: String = shareModel.score
//            let scoreStr: String = "45"
            //第一位
            let firstStr = String(scoreStr.first ?? "0")
            
            if scoreStr.count >= 3 {
                //第二位
                let secondIndex = scoreStr.index(scoreStr.startIndex, offsetBy: 1)
                let secondDigit = String(scoreStr[secondIndex])
                //第三位
                let thirdIndex = scoreStr.index(scoreStr.startIndex, offsetBy: 2)
                let thirdDigit = String(scoreStr[thirdIndex])
                
                centreScoreImageView.snp.remakeConstraints { make in
                    make.width.equalTo(110.fit)
                    make.height.equalTo(223.fit)
                    make.centerX.equalToSuperview()
                    make.bottom.equalTo(-305.fit)
                }
                leftScoreImageView.snp.remakeConstraints { make in
                    make.width.height.bottom.equalTo(centreScoreImageView)
                    make.right.equalTo(centreScoreImageView.snp.left)
                }
                rightScoreImageView.snp.remakeConstraints { make in
                    make.width.height.bottom.equalTo(centreScoreImageView)
                    make.left.equalTo(centreScoreImageView.snp.right)
                }
                centreScoreImageView.isHidden = false
                leftScoreImageView.isHidden = false
                rightScoreImageView.isHidden = false
                
                leftScoreImageView.image = UIImage(named: "notes_score_\(firstStr)")
                centreScoreImageView.image = UIImage(named: "notes_score_\(secondDigit)")
                rightScoreImageView.image = UIImage(named: "notes_score_\(thirdDigit)")
                 
            } else if scoreStr.count <= 1 {
                centreScoreImageView.snp.remakeConstraints { make in
                    make.width.equalTo(110.fit)
                    make.height.equalTo(223.fit)
                    make.centerX.equalToSuperview()
                    make.bottom.equalTo(-305.fit)
                }
                
                centreScoreImageView.isHidden = false
                leftScoreImageView.isHidden = true
                rightScoreImageView.isHidden = true
                
                centreScoreImageView.image = UIImage(named: "notes_score_\(firstStr)")
                
            } else {
                //第二位
                let secondIndex = scoreStr.index(scoreStr.startIndex, offsetBy: 1)
                let secondDigit = String(scoreStr[secondIndex])
                centreScoreImageView.snp.remakeConstraints { make in
                    make.width.equalTo(110.fit)
                    make.height.equalTo(223.fit)
                    make.right.equalTo(bgImageView.snp.centerX).offset(5)
                    make.bottom.equalTo(-305.fit)
                }
                rightScoreImageView.snp.remakeConstraints { make in
                    make.width.height.bottom.equalTo(centreScoreImageView)
                    make.left.equalTo(centreScoreImageView.snp.right)
                }
                
                centreScoreImageView.isHidden = false
                leftScoreImageView.isHidden = true
                rightScoreImageView.isHidden = false
                
                centreScoreImageView.image = UIImage(named: "notes_score_\(firstStr)")
                rightScoreImageView.image = UIImage(named: "notes_score_\(secondDigit)")
                
            }
            
            if let scorValue = Int(scoreStr) {
                if scorValue >= 60 {
                    badgeImageView.image = R.image.notes_score_award_light()
                } else {
                    badgeImageView.image = R.image.notes_score_award_gray()
                }
            }
        }
    }
    
    var shareDateStr: String? {
        didSet {
            if var shareDate = shareDateStr, shareDate.count > 0 {
                shareDate += "?from=dati"
                shareDate =  shareDate.removingPercentEncoding ?? ""
                self.qrCodeImageView.image = UIImage.createQrCodeColor(codeSting: shareDate, color: UIColor.adapterColor("#254F73"), bgColor: UIColor.clear)
            } else {
                let qrcodeUrl = QData.cache.string(forKey: QKeys.downurl.rawValue)
                self.qrCodeImageView.image = UIImage.createQrCodeColor(codeSting: qrcodeUrl, color: UIColor.adapterColor("#254F73"), bgColor: UIColor.clear)
            }
        }
    }
    
    // MARK: - Lifecycle
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.backgroundColor = UIColor.adapterColor("#B94324")
        
        addSubview(bgImageView)
        bgImageView.snp.makeConstraints { (make) in
            make.left.top.right.equalToSuperview()
            make.height.equalTo(812.fit)
        }
        
        bgImageView.addSubview(qrCodeImageView)
        qrCodeImageView.snp.makeConstraints { make in
            make.right.equalTo(-24.fit)
            make.width.height.equalTo(40.fit)
            make.bottom.equalTo(-28.fit)
        }
        
        bgImageView.addSubviews([avatarView, nameLabel, badgeImageView, leftScoreImageView, centreScoreImageView, rightScoreImageView])
        avatarView.snp.makeConstraints { make in
            make.height.width.equalTo(58)
            make.top.equalTo(30.fit)
            make.centerX.equalToSuperview()
        }
        
        nameLabel.snp.makeConstraints { make in
            make.top.equalTo(avatarView.snp.bottom).offset(8.fit)
            make.centerX.equalToSuperview()
        }
        
        badgeImageView.snp.makeConstraints { make in
            make.bottom.equalTo(-168.fit)
            make.width.equalTo(139.fit)
            make.height.equalTo(142.fit)
            make.centerX.equalToSuperview()
        }
        
        leftScoreImageView.snp.makeConstraints { make in
            make.width.equalTo(110.fit)
            make.height.equalTo(223.fit)
            make.right.equalTo(bgImageView.snp.centerX)
            make.bottom.equalTo(-285.fit)
        }
        rightScoreImageView.snp.makeConstraints { make in
            make.width.height.bottom.equalTo(leftScoreImageView)
            make.left.equalTo(leftScoreImageView.snp.right)
        }
        
    }
    
    required init?(coder aDecoder: NSCoder) {
        super.init(coder: aDecoder)
    }
    
    // MARK: - Getter
    lazy var bgImageView = UIImageView(ossImageName: "notes_score_bg")
    
    lazy var qrCodeImageView = UIImageView().then {
        $0.contentMode = .scaleAspectFit
        $0.clipsToBounds = true
    }
    
    lazy var avatarView = UIView().then { view in
        view.backgroundColor = UIColor.white
        view.cornerRadius = 29
        view.addSubview(self.avatarImageView)
        self.avatarImageView.snp.makeConstraints { make in
            make.height.width.equalTo(56)
            make.centerX.centerY.equalToSuperview()
        }
    }
    
    lazy var avatarImageView = UIImageView().then { (imageView) in
        imageView.backgroundColor = .white
        imageView.contentMode = .scaleAspectFill
        imageView.cornerRadius = 28
        imageView.borderColor = UIColor.adapterColor("#753629", 1)
        imageView.borderWidth = 0.5
        
    }
    ///勋章
    lazy var badgeImageView = UIImageView().then { (imageView) in
        imageView.backgroundColor = .clear
        imageView.contentMode = .scaleAspectFill
        imageView.image = R.image.notes_score_award_gray()
    }
    
    
    lazy var leftScoreImageView = UIImageView().then { (imageView) in
        imageView.backgroundColor = .clear
        imageView.contentMode = .scaleAspectFill
        imageView.image = R.image.notes_score_9()
    }
    
    lazy var centreScoreImageView = UIImageView().then { (imageView) in
        imageView.backgroundColor = .clear
        imageView.contentMode = .scaleAspectFill
        imageView.image = R.image.notes_score_9()
    }
    
    lazy var rightScoreImageView = UIImageView().then { (imageView) in
        imageView.backgroundColor = .clear
        imageView.contentMode = .scaleAspectFill
        imageView.image = R.image.notes_score_0()
    }

    lazy var nameLabel = UILabel().then {
        $0.textAlignment = .center
        $0.textColor = UIColor.white
        $0.font = .xMedium(16)
    }

}

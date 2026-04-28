//
//  CalendarCardContentView.swift
//  SISYPHE
//
//  Created by awl on 2023/2/27.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import Then
import SnapKit


class CalendarCardContentShareView: UIView {

    
    static let kCalendarCardRadius: CGFloat = 4.0
    
    lazy var backgoundImageView: UIImageView = {
        let backgoundImageView = UIImageView()
        backgoundImageView.si.viewRadius(CalendarCardContentShareView.kCalendarCardRadius)
        backgoundImageView.clipsToBounds = true
        backgoundImageView.backgroundColor = UIColor.white
        return backgoundImageView
    }()
    
    lazy var quotaImageView = UIImageView(image: R.image.calendar_share_quota())
    
    lazy var coverImageView: ImageShadowBaseView = {
        let coverImageView = ImageShadowBaseView()
        coverImageView.style = ImageShadowBaseViewStyle.calendar.shadowLayerType
        let subImageView = coverImageView.viewWithTag(19999)
        subImageView?.layer.borderColor = UIColor(hex: 0xCCCCCC)!.cgColor
        subImageView?.layer.borderWidth = 0.5
        return coverImageView
    }()
    
    lazy var askLabel: UILabel = {
        let askLabel = UILabel()
        askLabel.font = .xSemibold(18)
        askLabel.textAlignment = .left
        askLabel.numberOfLines = 2
        askLabel.textColor = .black
        return askLabel
    }()
    
    lazy var briefLabel: UILabel = {
        let briefLabel = UILabel()
        briefLabel.font = .xRegular(14)
        briefLabel.numberOfLines = 0
        briefLabel.backgroundColor = .clear
        briefLabel.textColor = .black
        return briefLabel
    }()
    
    lazy var titleLabel: UILabel = {
        let titleLabel = UILabel()
        titleLabel.font = .xSemibold(14)
        titleLabel.textAlignment = .justified
        titleLabel.backgroundColor = .clear
        titleLabel.textColor = UIColor.black
        titleLabel.text = "《理商》"
        titleLabel.numberOfLines = 2
        titleLabel.setContentHuggingPriority(.required, for: .vertical)
        return titleLabel
    }()
    
    lazy var authorLabel: UILabel = {
        let authorLabel = UILabel()
        authorLabel.font = .xRegular(10)
        authorLabel.textAlignment = .left
        authorLabel.backgroundColor = .clear
        authorLabel.textColor = UIColor.black
        authorLabel.text = "斯坦诺维奇/理查德 韦斯特/玛吉 托普拉克"
        return authorLabel
    }()
    
    lazy var pressLabel: UILabel = {
        let pressLabel = UILabel()
        pressLabel.font = .xRegular(10)
        pressLabel.textAlignment = .left
        pressLabel.backgroundColor = .clear
        pressLabel.textColor = UIColor.black
        pressLabel.text = "机械工业出版社"
        return pressLabel
    }()

    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
    }

    required init?(coder aDecoder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    let kMagin: CGFloat = 24
    
    func viewLayout() {
        self.addSubviews([self.backgoundImageView,askLabel,quotaImageView,briefLabel,coverImageView,titleLabel,authorLabel,pressLabel])
        self.backgoundImageView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        
        askLabel.snp.makeConstraints { make in
            make.top.equalTo(kMagin)
            make.left.equalTo(kMagin)
            make.right.equalTo(-kMagin)
        }
        
        quotaImageView.snp.makeConstraints { make in
            make.top.equalTo(askLabel.snp.bottom).offset(40)
            make.left.equalTo(askLabel)
            make.width.height.equalTo(20)
        }
        
        briefLabel.snp.makeConstraints { make in
            make.top.equalTo(quotaImageView.snp.bottom).offset(16)
            make.left.right.equalTo(askLabel)
        }
        
        briefLabel.setContentHuggingPriority(.required, for: .vertical)
        briefLabel.setContentCompressionResistancePriority(.required, for: .vertical)
        
        coverImageView.snp.makeConstraints { make in
            make.top.equalTo(briefLabel.snp.bottom).offset(kMagin)
            make.width.equalTo(42)
            make.height.equalTo(60)
            make.left.equalTo(kMagin)
        }
        
        titleLabel.snp.makeConstraints { make in
            make.top.equalTo(coverImageView).offset(1)
            make.left.equalTo(coverImageView.snp.right).offset(7)
            make.right.equalTo(-7)
        }
        
        authorLabel.snp.makeConstraints { make in
            make.top.equalTo(titleLabel.snp.bottom).offset(6)
            make.right.equalTo(titleLabel)
            make.left.equalTo(coverImageView.snp.right).offset(12)
        }
        
        pressLabel.snp.makeConstraints { make in
            make.top.equalTo(authorLabel.snp.bottom).offset(4)
            make.left.right.equalTo(authorLabel)
        }
        
    }
    
    var model: FocusConfigCalendarModel? {
        didSet {
            self.coverImageView.exp_loadImagePath(path: model?.appImgUrl,
                                                  placeholder: R.image.store_goods_pld(), true)
            
            self.askLabel.text = self.model?.ask
            
            if let author = model?.author, author.count > 0 {
                self.authorLabel.text = author
            } else {
                self.authorLabel.text = ""
            }
            self.pressLabel.text = self.model?.press

            if let bookName = model?.bookName, bookName.count > 0 {
                self.titleLabel.text = "《\(model?.bookName ?? "")》"
            } else {
                self.titleLabel.text = ""
            }
            let excerpt = model?.excerpt
            self.briefLabel.text = excerpt
            self.briefLabel.si.lineHeight(22, .justified, lineBreakMode: .byTruncatingTail)
            self.refreshLayout()
            
        }
    }

    func refreshLayout() {
        self.setNeedsLayout()
        self.layoutIfNeeded()
        self.viewHight = self.coverImageView.frame.maxY + 40
    }
    
    var viewHight: CGFloat = 0.0

}

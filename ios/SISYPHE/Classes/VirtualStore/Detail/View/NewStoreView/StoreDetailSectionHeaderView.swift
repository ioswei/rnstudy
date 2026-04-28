//
//  StoreDetailSectionHeaderView.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/8/13.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class StoreDetailSectionHeaderView: UIView {
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func viewLayout() {
        self.addSubviews([self.leftLineImageView, self.rightLineImageView, self.titleLabel])
        self.titleLabel.snp.makeConstraints { maker in
            maker.top.equalTo(16)
            maker.height.equalTo(24)
            maker.centerX.equalToSuperview()
        }
        self.leftLineImageView.snp.makeConstraints { maker in
            maker.right.equalTo(titleLabel.snp.left).offset(-20)
            maker.centerY.equalTo(titleLabel.snp.centerY)
        }
        self.rightLineImageView.snp.makeConstraints { maker in
            maker.left.equalTo(titleLabel.snp.right).offset(20)
            maker.centerY.equalTo(titleLabel.snp.centerY)
        }
    }
    var sectionTitle: String? {
        didSet {
            self.titleLabel.text = self.sectionTitle
        }
    }
    
    static let kAdvantageSectionH: CGFloat = 6
    var layoutType: StoreDetailHomeLayout = .advantage {
        didSet {
            if self.layoutType == .advantage {
                self.style = 1
                self.titleLabel.text = "特色专区"
                //预留微调间距函数
                self.titleLabel.snp.remakeConstraints { maker in
                    maker.top.equalTo(12)
                    maker.height.equalTo(24)
                    maker.centerX.equalToSuperview()
                }
            } else if self.layoutType == .blockbuster {
                self.style = 0
                self.titleLabel.text = "重磅单品"
                //预留微调间距函数
                self.titleLabel.snp.remakeConstraints { maker in
                    maker.top.equalTo(12)
                    maker.height.equalTo(24)
                    maker.centerX.equalToSuperview()
                }
            } else if self.layoutType == .bestSales {
                self.style = 1
                self.titleLabel.text = "本店畅销"
                //预留微调间距函数
                self.titleLabel.snp.remakeConstraints { maker in
                    maker.top.equalTo(12)
                    maker.height.equalTo(24)
                    maker.centerX.equalToSuperview()
                }
            } else if self.layoutType == .newbook {
                self.style = 2
                self.titleLabel.text = "新书上架"
                //预留微调间距函数
                self.titleLabel.snp.remakeConstraints { maker in
                    maker.top.equalTo(12)
                    maker.height.equalTo(24)
                    maker.centerX.equalToSuperview()
                }
            }
        }
    }
    // 1绿色，2黄色，0红色
    private var style: Int = 0 {
        didSet {
            if self.style == 1 {
                self.leftLineImageView.image = R.image.store_personality_left()
                self.rightLineImageView.image = R.image.store_personality_right()
            } else if self.style == 2 {
                self.leftLineImageView.image = R.image.store_newBook_left()
                self.rightLineImageView.image = R.image.store_newBook_right()
            } else {
                self.leftLineImageView.image = R.image.store_blockbuster_left()
                self.rightLineImageView.image = R.image.store_blockbuster_right()
            }
        }
    }
    private lazy var titleLabel = UILabel().then { (label) in
        label.setContentHuggingPriority(.required, for: .horizontal)
        label.backgroundColor = .clear
        label.font = .xMedium(16)
        label.textColor = .black
        label.text = "本店畅销"
        label.textAlignment = .center
    }
    
    private lazy var leftLineImageView = UIImageView().then { imageView in
        imageView.image = R.image.store_personality_left()
    }
    
    private lazy var rightLineImageView = UIImageView().then { imageView in
        imageView.image = R.image.store_personality_right()
    }
}

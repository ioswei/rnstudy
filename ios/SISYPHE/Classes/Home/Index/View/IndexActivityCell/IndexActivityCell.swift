//
//  IndexActivityCell.swift
//  SISYPHE
//
//  Created by liyuanbo on 2019/11/3.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//

import class SiSYPHEBase.BaseCell
import UIKit
import SnapKit
import SwifterSwift
import Then
import SiSYPHEBase
import SiSYPHEUIKit


class ZanViewViewModule: UIView {
    /// 是否是高亮
    var isLight = false {
        didSet {
            if isLight {
                zanImageView.image = R.image.index_thumb()?.si.imageWithTintColor(color: .adapterColor("#E2E2E2"))
                viewImageView.image = R.image.home_card_view_icon()?.si.imageWithTintColor(color: .adapterColor("#E2E2E2"))
                commentImageView.image = R.image.index_comment()?.si.imageWithTintColor(color: .adapterColor("#E2E2E2"))
            }
        }
    }
    /// 是否是小卡片
    var isSmall = false {
        didSet {
            if isSmall {
                zanLabel.font = .xRegular(12)
                viewLabel.font = .xRegular(12)
                commentLabel.font = .xRegular(12)
                viewLabel.snp.updateConstraints { make in
                    make.right.equalTo(zanImageView.snp.left).offset(-3)
                }
                zanImageView.snp.updateConstraints { make in
                    make.size.equalTo(CGSize(width: 16, height: 16))
                }
                
                viewImageView.snp.updateConstraints { make in
                    make.size.equalTo(CGSize(width: 16, height: 16))
                }
                
                commentImageView.snp.updateConstraints { make in
                    make.size.equalTo(CGSize(width: 16, height: 16))
                }
            } else{
                zanLabel.font = .xRegular(13)
                viewLabel.font = .xRegular(13)
                commentLabel.font = .xRegular(13)
                
                viewLabel.snp.updateConstraints { make in
                    make.right.equalTo(zanImageView.snp.left).offset(-6.fit)
                }
                zanImageView.snp.updateConstraints { make in
                    make.size.equalTo(CGSize(width: 18, height: 18))
                }
                
                viewImageView.snp.updateConstraints { make in
                    make.size.equalTo(CGSize(width: 18, height: 18))
                }
                
                commentImageView.snp.updateConstraints { make in
                    make.size.equalTo(CGSize(width: 18, height: 18))
                }
            }
        }
    }
    
    var isIndexBlock = false {
        
        didSet {
            if isIndexBlock { //是重磅
                zanLabel.snp.remakeConstraints { make in
                    make.right.equalToSuperview()
                    make.centerY.equalToSuperview()
                    make.width.greaterThanOrEqualTo(5)
                }
                zanImageView.snp.remakeConstraints { make in
                    make.right.equalTo(zanLabel.snp.left).offset(-3.fit)
                    make.centerY.equalTo(commentLabel)
                    make.size.equalTo(CGSize(width: 18, height: 18))
                }
                
                viewLabel.snp.remakeConstraints { make in
                    make.right.equalTo(zanImageView.snp.left).offset(-6.fit)
                    make.centerY.equalToSuperview()
                }
                viewImageView.snp.remakeConstraints { make in
                    make.right.equalTo(viewLabel.snp.left).offset(-3.fit)
                    make.centerY.equalTo(viewLabel)
                    make.size.equalTo(CGSize(width: 18, height: 18))
                }
                
                self.viewLabel.isHidden = false
                self.viewImageView.isHidden = false
                
                commentLabel.isHidden = true
                commentImageView.isHidden = true
            }
        }
        
        
    }
    
    /// 是否为书单卡片
    var isBookList = false {
        didSet {
            if isBookList {
                bookListCardUpdate()
            }
        }
    }
    
    /// 是否为发现书单cell
    var isFindCell = false {
        didSet {
            if isFindCell {
                findSetupBookCell()
            }
        }
    }
    
    let commentImageView = UIImageView.init(image: R.image.index_comment())
    let zanImageView = UIImageView.init(image: R.image.index_thumb())
    var viewImageView = UIImageView.init(image: R.image.home_card_view_icon())
    
    lazy var commentLabel = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(13), title: "0", fontColor: .adapterColor("#C4C4C4", 1.0))
    }
    lazy var zanLabel = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(13), title: "0", fontColor: .adapterColor("#C4C4C4", 1.0))
    }
    
    lazy var viewLabel = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(13), title: "0", fontColor: .adapterColor("#C4C4C4", 1.0))
    }
    
    //KVO
//    private var zanKvo: NSKeyValueObservation?
//    private var commentKvo: NSKeyValueObservation?
//    private var viewKvo: NSKeyValueObservation?
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        
        addSubviews([zanImageView, zanLabel, viewImageView, viewLabel, commentImageView, commentLabel])
        
        commentLabel.snp.makeConstraints { make in
            make.right.equalToSuperview()
            make.centerY.equalToSuperview()
            make.width.greaterThanOrEqualTo(5)
        }
        commentImageView.snp.makeConstraints { make in
            make.right.equalTo(commentLabel.snp.left).offset(-3.fit)
            make.centerY.equalTo(commentLabel)
            make.size.equalTo(CGSize(width: 18, height: 18))
        }
        
        zanLabel.snp.makeConstraints { make in
            make.right.equalTo(commentImageView.snp.left).offset(-6.fit)
            make.centerY.equalToSuperview()
        }
        zanImageView.snp.makeConstraints { make in
            make.right.equalTo(zanLabel.snp.left).offset(-3.fit)
            make.centerY.equalTo(zanLabel)
            make.size.equalTo(CGSize(width: 18, height: 18))
        }
        
        viewLabel.snp.makeConstraints { make in
            make.right.equalTo(zanImageView.snp.left).offset(-6.fit)
            make.centerY.equalToSuperview()
        }
        viewImageView.snp.makeConstraints { make in
            make.right.equalTo(viewLabel.snp.left).offset(-3.fit)
            make.centerY.equalTo(viewLabel)
            make.size.equalTo(CGSize(width: 18, height: 18))
            make.left.equalToSuperview()
        }
        
        self.viewLabel.isHidden = true
        self.viewImageView.isHidden = true
        
        //添加监听
//        setupKVO()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    //MARK: - 书单卡片样式更新
    func bookListCardUpdate() {
        viewImageView.image = R.image.home_card_collect()
        zanLabel.snp.remakeConstraints { make in
            make.right.equalToSuperview()
            make.centerY.equalToSuperview()
            make.width.greaterThanOrEqualTo(5)
        }
        zanImageView.snp.remakeConstraints { make in
            make.right.equalTo(zanLabel.snp.left).offset(-3.fit)
            make.centerY.equalTo(commentLabel)
            make.size.equalTo(CGSize(width: 18, height: 18))
        }
        
        viewLabel.snp.remakeConstraints { make in
            make.right.equalTo(zanImageView.snp.left).offset(-6.fit)
            make.centerY.equalToSuperview()
        }
        viewImageView.snp.remakeConstraints { make in
            make.right.equalTo(viewLabel.snp.left).offset(-3.fit)
            make.centerY.equalTo(viewLabel)
            make.size.equalTo(CGSize(width: 18, height: 18))
        }
        
        viewLabel.isHidden = false
        viewImageView.isHidden = false
        
        commentLabel.isHidden = true
        commentImageView.isHidden = true
    }
    
    //MARK: - 发现书单广场
    func findSetupBookCell() {
        viewLabel.font = .xRegular(11)
        viewImageView.image = R.image.find_book_collect()
        viewImageView.snp.remakeConstraints { make in
            make.left.equalToSuperview()
            make.centerY.equalToSuperview()
            make.size.equalTo(CGSize(width: 12, height: 12))
        }
        viewLabel.snp.remakeConstraints { make in
            make.left.equalTo(viewImageView.snp.right).offset(2)
            make.centerY.equalToSuperview()
            make.width.greaterThanOrEqualTo(5)
            make.right.equalToSuperview()
        }
        
        viewImageView.isHidden = false
        viewLabel.isHidden = false
        
        zanImageView.isHidden = true
        zanLabel.isHidden = true
        
        commentLabel.isHidden = true
        commentImageView.isHidden = true
    }
    
   //MARK: - KVO 监听 text是否为0
//    func setupKVO() {
//        zanKvo = zanLabel.observe(\.text,options: [.new]) { zanLabel, change in
//            guard let newString = change.newValue else { return }
//            if self.zanLabel == zanLabel {
//                self.zanLabel.isHidden = newString == "0"
//            }
//        }
//        commentKvo = commentLabel.observe(\.text,options: [.new]) { commentLabel, change in
//            guard let newString = change.newValue else { return }
//            if self.commentLabel == commentLabel {
//                self.commentLabel.isHidden = newString == "0"
//            }
//        }
//        viewKvo = viewLabel.observe(\.text,options: [.new]) { viewLabel, change in
//            guard let newString = change.newValue else { return }
//            if self.viewLabel == viewLabel {
//                self.viewLabel.isHidden = newString == "0"
//            }
//        }
//    }
    
    func setupZanLabel(count: String) {
        self.zanLabel.isHidden = count == "0"
        self.zanLabel.text = count == "0" ? "" : count
    }
    
    func setupCommentLabel(count: String) {
        self.commentLabel.isHidden = count == "0"
        self.commentLabel.text = count == "0" ? "" : count
    }
    
    func setupViewLabel(count: String) {
        self.viewLabel.isHidden = count == "0"
        self.viewLabel.text = count
        
        if isBookList == true {
            if self.viewLabel.text == "0" {
                viewImageView.snp.remakeConstraints { make in
                    make.right.equalTo(zanImageView.snp.left).offset(-7.fit)
                    make.centerY.equalTo(viewLabel)
                    make.size.equalTo(CGSize(width: 18, height: 18))
                }
            } else {
                viewLabel.snp.remakeConstraints { make in
                    make.right.equalTo(zanImageView.snp.left).offset(-6.fit)
                    make.centerY.equalToSuperview()
                }
                viewImageView.snp.remakeConstraints { make in
                    make.right.equalTo(viewLabel.snp.left).offset(-3.fit)
                    make.centerY.equalTo(viewLabel)
                    make.size.equalTo(CGSize(width: 18, height: 18))
                }
            }
        }
        

        
    }
    
}

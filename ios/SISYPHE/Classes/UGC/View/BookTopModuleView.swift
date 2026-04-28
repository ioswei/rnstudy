//
//  BookTopModuleView.swift
//  SISYPHE
//
//  Created by blank on 2023/3/28.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QWidthScreen
import let SiSYPHEBase.kMargin
import UIKit
import Lantern
import Kingfisher


class BookTopModuleView: UIView {
    
    var model:ReviewModel = ReviewModel() {
        willSet {
            if newValue.remarks != model.remarks || newValue.bookListImage != model.bookListImage {
                contentLbl.text = newValue.remarks
                var urlString = newValue.bookListImage
                if urlString.containsChineseCharacters {
                    urlString = urlString.addingPercentEncoding(withAllowedCharacters: .urlQueryAllowed) ?? ""
                }
                self.contentImgView.kf.setImage(
                    with: URL(string: urlString),
                    placeholder: R.image.store_goods_pld(),
                    completionHandler: { result in
                        switch result {
                        case .success(let imageResult):
                            let image = imageResult.image
                            if newValue.goodsInfos.count == 1{
                                self.contentImgView.snp.updateConstraints { make in
                                    let width = 112.fit
                                    make.width.equalTo(width)
                                    make.height.equalTo(image.size.height/CGFloat(image.size.width/width))
                                }
                            } else {
                                if image.size.width > image.size.height {
                                    self.contentImgView.snp.updateConstraints { make in
                                        var width = image.size.width
                                        if image.size.width > QWidthScreen - 2*kMargin {
                                            width = QWidthScreen - 2*kMargin
                                        } else {
                                            if width < 200.fit {
                                                width = 200.fit
                                            }
                                        }
                                        make.width.equalTo(width)
                                        make.height.equalTo(image.size.height/CGFloat(image.size.width/width))
                                    }
                                } else {
                                    self.contentImgView.snp.updateConstraints { make in
                                        var width = image.size.width
                                        var height = image.size.height
                                        if image.size.width > QWidthScreen - 2*kMargin {
                                            width = QWidthScreen - 2*kMargin
                                            height = image.size.height/CGFloat(image.size.width/width)
                                        } else {
                                            if height < 168.fit {
                                                height = 168.fit
                                                width = image.size.width/CGFloat(image.size.height/height)
                                            }
                                        }
                                        make.height.equalTo(height)
                                        make.width.equalTo(width)
                                    }
                                }
                                self.layoutIfNeeded()
                                self.contentImgView.image = image
                                UIView.performWithoutAnimation {
                                    if let tableView = self.si.getTableView() {
                                        tableView.performBatchUpdates {
                                        }
                                    }
                                }
                            }
                        default:
                            break
                        }
                    }
                )
            }
        }
        didSet {
            
        }
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        initViews()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    private func initViews() {
        self.addSubviews([contentLbl, contentImgView])
     
        contentLbl.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.top.equalTo(self.snp.top).offset(0)
        }
        
        contentImgView.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 200.fit, height: 168.fit))
            make.left.equalToSuperview()
            make.top.equalTo(contentLbl.snp.bottom).offset(12)
            make.bottom.equalToSuperview().offset(0)
        }
        
    }
    
    private func showImage() {
        let lantern = Lantern()
        lantern.numberOfItems = { self.model.goodsInfos.count + 1}
        lantern.reloadCellAtIndex = { context in
            let browserCell = context.cell as? LanternImageCell
            if context.index == 0 {
                browserCell?.imageView.si.loadBookImagePath(path: self.model.bookListImage)
                if let lookBookView = browserCell?.viewWithTag(BookTopModuleLookBookView.viewTag) as? BookTopModuleLookBookView {
                    lookBookView.isHidden = true
                }                
            } else {
                browserCell?.imageView.si.loadBookImagePath(path: self.model.goodsInfos[context.index - 1].appImgUrl)
                if browserCell?.viewWithTag(BookTopModuleLookBookView.viewTag) == nil && !self.model.goodsInfos[context.index - 1].spuCode.isEmpty {
                    let lookBookView = BookTopModuleLookBookView().then { view in
                       
                    }
                    browserCell?.addSubview(lookBookView)
                    lookBookView.snp.makeConstraints { make in
                        make.width.lessThanOrEqualToSuperview().offset(-2*kMargin)
                        make.height.equalTo(32.fit)
                        make.centerX.equalToSuperview()
                        make.bottom.equalToSuperview().offset(-49)
                    }
                }
                let lookBookView = browserCell?.viewWithTag(BookTopModuleLookBookView.viewTag) as? BookTopModuleLookBookView ?? BookTopModuleLookBookView()
                lookBookView.isHidden = self.model.goodsInfos[context.index - 1].spuCode.isEmpty ? true : false
                lookBookView.label.text = self.model.goodsInfos[context.index - 1].appShowName
                lookBookView.button.tag = context.index + BookTopModuleLookBookView.buttonTag - 1
                lookBookView.jumpBookDetaileBlcok = {[weak self] (index) in
                    guard let self = self else { return }
                    lantern.dismiss(animated: false) {
                        let vcModel = GoodsLinkModel(spuType: self.model.goodsInfos[index].spuType.int ?? 0, spuCode: self.model.goodsInfos[index].spuCode, sourcePage: "书单详情")
                        QLink.linkGoodsVC(from: vcModel)
                    }
                }
            }
        }

//        lantern.transitionAnimator = LanternSmoothZoomAnimator(transitionViewAndFrame: { index, destinationView -> LanternSmoothZoomAnimator.TransitionViewAndFrame? in
//            let image = self.contentImgView.image
//            let transitionView = UIImageView(image: image)
//            transitionView.contentMode = .scaleAspectFill
//            transitionView.exp_loadImagePath(path: self.model.bookListImage, placeholder: R.image.comment_placeholder_small())
//            let thumbnailFrame = self.convert(self.contentImgView.frame, to: destinationView)
//            return (transitionView, thumbnailFrame)
//        })
        lantern.show()
    }
    
    private lazy var contentLbl = UILabel().then { label in
        label.text = ""
        label.textColor = .black
        label.font = .xRegular(14)
        label.numberOfLines = 0
    }
    
    private lazy var contentImgView = UIImageView().then { imgView in
        imgView.contentMode = .scaleAspectFill
        imgView.si.viewRadius(2)
        imgView.rx.tap().subscribe(onNext: {[weak self] in
            guard let self = self else { return }
            self.showImage()
        }).disposed(by: self.rx.disposeBag)
    }

}

/// 查看图片底部按钮
class BookTopModuleLookBookView: UIView {
    
    var jumpBookDetaileBlcok: ((Int) -> Void)?

    static let viewTag = 1000
    static let buttonTag = 2000
    override init(frame: CGRect) {
        super.init(frame: frame)
        setUI()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    private func setUI() {
        self.tag = BookTopModuleLookBookView.viewTag
        self.backgroundColor = .white
        self.si.viewRadius(32.fit/2)
        
        self.addSubviews([leftImageView, label, rightImageView, button])
        leftImageView.snp.makeConstraints { make in
            make.width.equalTo(R.image.book_top_module_left()?.size.width ?? 0 )
            make.left.equalTo(12)
            make.centerY.equalToSuperview()
        }
        label.snp.makeConstraints { make in
            make.left.equalTo(leftImageView.snp.right).offset(2)
            make.centerY.equalToSuperview()
        }
        rightImageView.snp.makeConstraints { make in
            make.width.equalTo(R.image.book_top_module_right()?.size.width ?? 0)
            make.left.equalTo(label.snp.right).offset(2)
            make.right.equalTo(-12)
            make.centerY.equalToSuperview()
        }
        button.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets.zero)
        }
        
    }
    
    lazy var label = UILabel().then { label in
        label.textColor = .black
        label.font = .xRegular(12)
        label.tag = 1001
    }
    
    lazy var  button = UIButton().then { button in
        button.backgroundColor = .clear
        button.rx.tap().subscribe(onNext: {[weak self] in
            guard let self = self else { return }
            self.jumpBookDetaileBlcok?(button.tag - BookTopModuleLookBookView.buttonTag)
        }).disposed(by: self.rx.disposeBag)
    }
    
    private lazy var  leftImageView = UIImageView().then { imageView in
        imageView.image = R.image.book_top_module_left()
    }

    private lazy var  rightImageView = UIImageView().then { imageView in
        imageView.image = R.image.book_top_module_right()
    }
}

//
//  AwardVC.swift
//  SISYPHE
//
//  Created by awl on 2023/3/23.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//  我的勋章

import class RxSwift.MainScheduler
import typealias RxSwift.RxTimeInterval
import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QHeightBottom
import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QWidthScreen
import UIKit
import SnapKit




class AwardVC: SBaseViewController {
    
    var viewModel = AwardViewModel()
    
    override func viewDidLoad() {
        super.viewDidLoad()
        self.viewLayout()
        self.bind()
    }
    
    override func viewDidLayoutSubviews() {
        super.viewDidLayoutSubviews()
        
        contentView.si.addShadowRoundCorner(ofColor: .adapterColor("#046626", 0.05), radius: 8, corner: 4, offset: CGSize(width: 0, height: 6), opacity: 1.0)
    }
    
    func viewLayout()  {
        self.title = ""
        self.customNavBarView.tintColor = UIColor.white
        self.customNavBarView.backgroundColor = UIColor.clear
        view.backgroundColor = UIColor.adapterColor("#FAFAFA")
        
        view.addSubview(myScrollView)
        view.addSubview(self.customNavBarView)
        view.addSubview(fakeNavView)
        view.addSubview(activeImgView)
        
        myScrollView.snp.makeConstraints { (make) in
            make.edges.equalToSuperview()
        }
        
        fakeNavView.snp.makeConstraints { (make) in
            make.left.right.top.equalToSuperview()
            make.height.equalTo(IndexThemeListNavView.height)
        }
        
        myScrollView.addSubviews([bgImageView, titleLable, subTitleLable, leftImageView, rightImageView, contentView])
        
        
        bgImageView.snp.makeConstraints { make in
            make.top.equalTo(0)
            make.width.equalTo(QWidthScreen)
            make.left.equalTo(0)
            make.height.equalTo(280)
        }
        
        titleLable.snp.makeConstraints { make in
            make.top.equalTo(IndexThemeListNavView.height + 24)
            make.centerX.equalToSuperview()
        }
        
        subTitleLable.snp.makeConstraints { make in
            make.top.equalTo(titleLable.snp.bottom).offset(1)
            make.centerX.equalToSuperview()
        }
        
        leftImageView.snp.makeConstraints { make in
            make.right.equalTo(titleLable.snp.left).offset(-8)
            make.centerY.equalTo(titleLable)
            make.width.equalTo(26)
            make.height.equalTo(32)
        }
        
        rightImageView.snp.makeConstraints { make in
            make.left.equalTo(titleLable.snp.right).offset(8)
            make.centerY.width.height.equalTo(leftImageView)
            
        }
        
        contentView.snp.makeConstraints { make in
            make.top.equalTo(contentViewY)
            make.left.equalTo(16)
            make.width.equalTo(QWidthScreen - 32)
            make.height.equalTo(contentView.viewHeight)
        }
        
        
        activeImgView.snp.makeConstraints { make in
            make.left.right.equalTo(contentView)
            make.height.equalTo(75)
            make.bottom.equalTo(-QHeightBottom - 20)
        }
        
        
    }
    
    var model = AwardModel() {
        didSet {
            
            if let url = SILuanchGetConfiguration.instance.readMonthInfo.value.thirdOperation?.operationPositionPatternUrl,url.count > 0 {
                //活动正在进行
                activeImgView.isHidden = false
                activeImgView.snp.updateConstraints { make in
                    make.height.equalTo(75)
                }
                
                if let url = SILuanchGetConfiguration.instance.readMonthInfo.value.thirdOperation?.operationPositionPatternUrl {
                    if url.hasSuffix("gif") {
                        activeImgView.loadImageUrl = url
                    } else {
                        activeImgView.si.loadImagePath(path: url)
                    }
                }
                
            } else {
                activeImgView.isHidden = true
                activeImgView.snp.updateConstraints { make in
                    make.height.equalTo(0)
                }
            }
        }
    }
    
    let contentViewY: CGFloat = IndexThemeListNavView.height + 120.0
    
    func bind() {
        
        viewModel.awardInfo.asDriver().skip(1).drive(onNext: { [weak self](model) in
            guard let self = self else { return }
            self.model = model
            self.contentView.si.removeEmptyView()
            self.contentView.layoutSubContent(model: self.model)
        }).disposed(by: rx.disposeBag)
        
        viewModel.resultObject.subscribe(onNext: { [weak self] action in
            guard let `self` = self else { return }
            switch action {
            case .failed:
                self.contentView.si.reloadEmptyView(.faild)
            default:
                break
            }
        }).disposed(by: rx.disposeBag)
        
        contentView.emptyTapBlock = { [weak self] in
            guard let `self` = self else { return }
            self.viewModel.getReadMonthConfig()
        }
        
        viewModel.getReadMonthConfig()
    }
    
    lazy var contentView: AwardContentView = {
        let view = AwardContentView()
        view.refreshBlock = {[weak self] in
            guard let self = self else {return}
            self.myScrollView.contentSize = CGSize(width: QWidthScreen, height: self.contentViewY + view.viewHeight + 141.0)
            
            contentView.snp.updateConstraints { make in
                make.height.equalTo(self.contentView.viewHeight)
            }
        }
        return view
    }()
    
    lazy var fakeNavView = IndexThemeListNavView(frame: CGRect(x: 0, y: 0, width: QWidthScreen, height: IndexThemeListNavView.height)).then { view in
        view.titleLabel.text = "主题选书"
        view.isHidden = true
        view.backBlock = { [weak self] in
            guard let self = self else { return }
            self.navigationController?.popViewController(animated: true)
        }
    }
    
    lazy var myScrollView: UIScrollView = {
        let scrolleView = UIScrollView()
        scrolleView.showsVerticalScrollIndicator = false
        scrolleView.showsHorizontalScrollIndicator = false
        scrolleView.isUserInteractionEnabled = true
        scrolleView.contentInsetAdjustmentBehavior = .never
        scrolleView.backgroundColor = UIColor.adapterColor("#EEF3F0")
        return scrolleView
    }()
    
    lazy var titleLable = UILabel.label(.xMedium(28), textColor: UIColor.adapterColor("#FFFAF5"), text: "我的勋章")
    
    lazy var subTitleLable = UILabel.label(.xRegular(14), textColor: UIColor.adapterColor("#FFFAF5"), text: "记录每一次阅读成就")
    
    lazy var leftImageView = UIImageView(image: R.image.award_top_left())
    lazy var rightImageView = UIImageView(image: R.image.award_top_right())
    lazy var bgImageView = UIImageView(image: R.image.award_top_bg()).then { imageView in
        imageView.contentMode = .scaleAspectFill
    }
    
    lazy var activeImgView = IndexAnimatedImageView().then { imgView in
        imgView.isHidden = true
        imgView.cornerRadius = 8.0
        imgView.contentMode = .scaleAspectFill
        imgView.backgroundColor = .clear
        imgView.rx.tapGesture().when(.recognized).throttle(RxTimeInterval.seconds(1), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] _ in
            // 跳转
            if let info: ChildrenHotThemeModel = SILuanchGetConfiguration.instance.readMonthInfo.value.thirdOperation {
                QNewLinkType.init(rawValue: info.linkType.rawValue)?.linkJump(name: info.skipName, skipValue: info.skipValue, subSkipValue:  info.subSkipValue, subSkipType: info.subSkipType, pageName: "我的勋章")
            }
        }).disposed(by: self.rx.disposeBag)
    }
    
    
}

extension AwardVC: UIScrollViewDelegate {
    
    func scrollViewDidScroll(_ scrollView: UIScrollView) {
        let offsetY = scrollView.contentOffset.y
        let sectionHeaderY = NavBarHeight - customNavBarView.leftButton.bottom + 14
        
        if offsetY > sectionHeaderY {
            fakeNavView.isHidden = false
            self.setNeedsStatusBarAppearanceUpdate()
        } else {
            fakeNavView.isHidden = true
            self.setNeedsStatusBarAppearanceUpdate()
        }
    }
}

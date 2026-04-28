//
//  WinWillQuestionDetailVC.swift
//  SISYPHE
//
//  Created by AWL on 2021/5/24.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//  天地千问详情页

import protocol SiSYPHEUIKit.FSPagerViewDataSource
import class SiSYPHEUIKit.FSPagerViewTransformer
import class SiSYPHEUIKit.FSPagerViewCell
import protocol SiSYPHEUIKit.FSPagerViewDelegate
import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QiPhoneX
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QNotification
import let SiSYPHEBase.QWidthScreen
import UIKit
import class SiSYPHEUIKit.FSPagerView


class WinWillQuestionDetailVC: SBaseViewController {
    
    static let questionWidth = 101
    
    let itemWidth = QWidthScreen - 25 * 2
    
    var itemHeight: CGFloat {
        if QiPhoneX {
            return itemWidth * (460.0 / 300.0)
        } else {
            return itemWidth * (460.0 / 300.0) - 30
        }
    }
    
    var questionsList = WinWillQuestionViewModel.instance.questionListRelay.value
    var currentQuestionModel = WinWillQuestionViewModel.instance.currentQuestionRelay.value
    var viewModel = WinWillQuestionViewModel.instance
    ///外部参数,如果有,跳转外部id,无的话取本地数据
    var questionId = ""
    ///外部参数,如果有,跳转外部id,无的话取本地数据
    var questionCode = ""
    var isFirstFlag = true
    var isScrollFlag = true
    var isRequestFlag = true
    
    private lazy var shareKit = ImageViewShareKit().then { kit in
        kit.shareViewStyle = .questionCardShareChannel
    }
    
    override func viewDidLoad() {
        super.viewDidLoad()
        self.customRightIcon = EFIconFontSisypheTool.shareIcon(color: UIColor(hex: 0xFFEDDC)!)
        self.customNavBarView.backgroundColor = .clear
        self.customNavBarView.leftButton.setImage(R.image.global_back()?.si.imageWithTintColor(color: UIColor.adapterColor("#FFEDDC")), for: .normal)
        self.customNavBarView.rightButton.setImage(ImageFromViewManager.instance.shareIconColor(color: UIColor.adapterColor("#FFEDDC")), for: .normal)
        
        let background = UIView()
        background.backgroundColor = .black
        self.view.addSubview(background)
        background.snp.makeConstraints { $0.edges.equalToSuperview() }
        self.view.addSubviews([self.bottomIMG, self.topIMG, self.bannerView])
        bannerView.snp.makeConstraints { (make) in
            make.centerX.equalToSuperview()
            make.centerY.equalToSuperview().offset(15)
            make.width.equalToSuperview()
            make.height.equalTo(itemHeight)
        }
        
        topIMG.snp.makeConstraints { (make) in
            make.top.left.right.equalToSuperview()
            make.height.equalTo(219 / 852 * QHeightScreen)
        }
        
        bottomIMG.snp.makeConstraints { (make) in
            make.bottom.left.right.equalToSuperview()
            make.height.equalTo(143 / 852 * QHeightScreen)
        }
        
        topIMG.contentMode = .scaleAspectFill
        bottomIMG.contentMode = .scaleAspectFill
        self.view.bringSubviewToFront(self.customNavBarView)
        bind()
        
    }
    
    override func viewWillAppear(_ animated: Bool) {
        super.viewWillAppear(animated)
        
        if !isFirstFlag {
            QNotification.post(name: QNotificationKey.commentCountRefresh.name, object: nil)
        }
        
        if isFirstFlag {
            isFirstFlag = false
        }
        
    }
    
    override func viewWillDisappear(_ animated: Bool) {
        super.viewWillDisappear(animated)
        if self.questionsList.count > 0 {
            viewModel.updateCurrentQustion(model: self.questionsList[self.bannerView.currentIndex])
        }
    }
    
    func bind() {
        
        self.viewModel.questionListRelay.skip(1).subscribe(onNext: { [weak self] modelList in
            guard let self = self else { return }
            self.questionsList = modelList
            self.bannerView.reloadData()
            ///外部链接且无列表数据
            if self.questionId.count > 0 {
                WinWillQuestionViewModel.instance.updateQuestion(questionId: self.questionId)
            } else if self.questionCode.count > 0 {
                WinWillQuestionViewModel.instance.updateQuestion(questionCode: self.questionCode)
            }
            
        }).disposed(by: self.rx.disposeBag)
        
        self.viewModel.currentQuestionRelay.skip(1).subscribe(onNext: { [weak self] model in
            guard let self = self else { return }
            for (index, value) in self.questionsList.enumerated() where value.code == model.code {
                DispatchQueue.main.asyncAfter(deadline: .now() + 0.2, execute: {
                    if self.isScrollFlag {
                        self.isScrollFlag = false
                        self.bannerView.scrollToItem(at: index, animated: false)
                    }
                    
                })
            }
            
        }).disposed(by: self.rx.disposeBag)
        ///无列表数据
        if questionsList.count == 0 {
            viewModel.fetchQuestionList()
        }
        
        if self.questionId.count > 0 {
            WinWillQuestionViewModel.instance.updateQuestion(questionId: self.questionId)
        } else if self.questionCode.count > 0 {
            WinWillQuestionViewModel.instance.updateQuestion(questionCode: self.questionCode)
        } else {
            if currentQuestionModel.id.count == 0 {
                WinWillQuestionViewModel.instance.fetchCurrentQuestion(code: WinWillQuestionViewModel.instance.questionListRelay.value.first?.code ?? "0")
            } else {
                for (index, value) in self.questionsList.enumerated() where value.code == currentQuestionModel.code {
                    DispatchQueue.main.asyncAfter(deadline: .now() + 0.2, execute: {
                        
                        if self.isScrollFlag {
                            self.isScrollFlag = false
                            self.bannerView.scrollToItem(at: index, animated: false)
                        }
                    })
                }
            }
        }
    }
    
    override func rightAction() {
        if self.questionsList.count > 0 {
            viewModel.updateCurrentQustion(model: self.questionsList[self.bannerView.currentIndex])
            let question = WinWillQuestionViewModel.instance.currentQuestionRelay.value
            self.shareKit.shareModel = question.getShareModel()
            self.shareKit.showCardType(cardType: .question)
        }
    }
    
    override var preferredStatusBarStyle: UIStatusBarStyle {
        return .lightContent
    }
    
    let topIMG = UIImageView().setWinWillImage("winWill_question_top")
    let bottomIMG = UIImageView().setWinWillImage("winWill_question_bottom")
    
    lazy var bannerView = FSPagerView().then { (pagerView) in
        pagerView.backgroundColor = .clear
        pagerView.removesInfiniteLoopForSingleItem = true
        pagerView.isInfinite = true
        pagerView.itemSize = CGSize(width: itemWidth, height: itemHeight)
        pagerView.register(WinWillQuestionDetailCell.self, forCellWithReuseIdentifier: "WinWillQuestionDetailCell")
        pagerView.dataSource = self
        pagerView.delegate = self
        let former = SISFSPagerViewTransformer(type: .linear)
        former.minimumScale = 0.88
        former.minimumAlpha = 1
        pagerView.transformer = former
    }
    
}

extension WinWillQuestionDetailVC: FSPagerViewDataSource, FSPagerViewDelegate {
    
    func numberOfItems(in pagerView: FSPagerView) -> Int {
        return questionsList.count
    }
    
    func pagerView(_ pagerView: FSPagerView, cellForItemAt index: Int) -> FSPagerViewCell {
        
        let cell = pagerView.dequeueReusableCell(withReuseIdentifier: "WinWillQuestionDetailCell", at: index) as? WinWillQuestionDetailCell ?? WinWillQuestionDetailCell()
        cell.model = questionsList[index]
        
        if let cell = pagerView.cellForItem(at: pagerView.currentIndex) as? WinWillQuestionDetailCell, self.isRequestFlag == true {
            cell.commentCountRefresh()
        }
        
        return cell
    }
    
    func pagerView(_ pagerView: FSPagerView, didSelectItemAt index: Int) {
        pagerView.deselectItem(at: index, animated: true)
    }
    
    func pagerViewWillEndDragging(_ pagerView: FSPagerView, targetIndex: Int) {
        self.isRequestFlag = false
        if let cell = pagerView.cellForItem(at: targetIndex) as? WinWillQuestionDetailCell {
            cell.commentCountRefresh()
        }
    }
    
    func pagerViewDidEndDecelerating(_ pagerView: FSPagerView) {
        viewModel.updateCurrentQustion(model: self.questionsList[pagerView.currentIndex], updateQuestionRelay: false)
    }
}

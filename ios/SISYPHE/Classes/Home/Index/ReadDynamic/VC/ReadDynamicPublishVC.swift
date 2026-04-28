//
//  ReadDynamicPublishVC.swift
//  SISYPHE
//
//  Created by sy.best on 2023/3/23.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import class RxSwift.Observable
import protocol RxSwift.ReactiveCompatible
import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QWidthScreen
import SiSYPHEUrlRoutes

import UIKit
import IQKeyboardManagerSwift
import RxKeyboard


/// 阅读状态——发布界面
class ReadDynamicPublishVC: SBaseViewController {
    private let viewMargin = 16
    
    // VM
    let viewModel = NewReadDynamicViewModel()
    
    let scrollContentView = UIScrollView()
    lazy var selectBookView = ReadDynamicPublishSelectBookView()
    lazy var inputContentView = ReadDynamicPublishInputContentView()
    lazy var photoView = ReadDynamicPublishPhotoView()
    lazy var locationView = ReadDynamicPublishLocationTagsView()
    
    override func viewDidLoad() {
        super.viewDidLoad()
        
        setUI()
        bind()
    }
    
    private func bind() {
        // 发布按钮状态
        Observable.combineLatest(
            self.inputContentView.contentObservable.map{$0 != ""},
            self.photoView.photoObservable.map{$0 != nil},
            self.locationView.LocationTagObservable.map{$0 != ""})
        .map({ $0 && $1 && $2})
        .subscribe(onNext: {[weak self] enable in
            self?.publishBtn.backgroundColor = enable ? .x046626 : .adapterColor("#CCCCCC")
            self?.publishBtn.isUserInteractionEnabled = enable
        })
        .disposed(by: self.rx.disposeBag)
        
        // 点击发布
        publishBtn.rx.tap.subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            QLoadActivity.share.loading()
            self.view.endEditing(true)
            
            self.viewModel.contentStirng = self.inputContentView.contentObservable.value
            self.viewModel.posterImage = self.photoView.photoObservable.value
            self.viewModel.locationString = self.locationView.LocationTagObservable.value
            self.viewModel.bookModel = self.selectBookView.bookObservable.value
            
            self.viewModel.save()
        }).disposed(by: rx.disposeBag)
        
        
        self.viewModel.saveSuccObject.subscribe(onNext: { [weak self] (reviewId) in
            QLoadActivity.share.dismiss()
            guard let self = self else { return }
            
            if reviewId.count ==  0 {
                self.navigationController?.popViewController(animated: true)
            } else {
                // 通过详情ID，跳转到详情界面
                routeToURL(SiSYPHEURLPathMap.routeReadBookExtract.rawValue, ["categoryId": reviewId, "refType": CommentRefType.readMonth.rawValue, "commentSourceFrom": "阅读瞬间发布器"])

//                let vc = ReviewDetailVC()
//                vc.firstSourcePage_Evar = "阅读瞬间发布器"
//                vc.refTuple = (reviewId, CommentRefType.readMonth.rawValue)
//                QLink.link(vc)
//                
                guard var viewControllers = self.si.getCurrentVC()?.navigationController?.viewControllers ,let index = viewControllers.firstIndex(of: self) else { return }
                viewControllers.remove(at: index)
                self.navigationController?.viewControllers = viewControllers
            }

        }).disposed(by: self.rx.disposeBag)
        
        
        self.viewModel.saveErrorObject.subscribe(onNext: {_ in
            QLoadActivity.share.dismiss()
        }).disposed(by: self.rx.disposeBag)
        
    }
    
    private func setUI() {
        customTitle = "阅读瞬间"
        view.backgroundColor = .white
        
        // 发布按钮
        customNavBarView.addSubview(publishBtn)
        publishBtn.snp.makeConstraints { make in
            make.right.equalToSuperview().offset(-16)
            make.centerY.equalTo(customNavBarView.titleLabel)
            make.width.equalTo(60)
            make.height.equalTo(32.fit)
        }
        
        let topView = UIView().then{
            $0.backgroundColor = UIColor.adapterColor("#FAFAFA")
        }
        view.addSubview(topView)
        topView.frame = CGRect(x: 0, y: NavBarHeight, width: QWidthScreen, height: 8)

        // ScrollView
        view.addSubview(scrollContentView)
        let scrollY = NavBarHeight+8
        scrollContentView.frame = CGRect(x: 0, y: scrollY, width: QWidthScreen, height: QHeightScreen-scrollY)
        
        // 标题
        scrollContentView.addSubview(titleLabel)
        titleLabel.snp.makeConstraints { make in
            make.left.equalTo(viewMargin)
            make.right.top.equalTo(0)
            make.height.equalTo(56)
            make.width.equalToSuperview().offset(-viewMargin)
        }
        var lineView = createLineView(topView: titleLabel)
        
        // 输入内容
        scrollContentView.addSubview(inputContentView)
        inputContentView.snp.makeConstraints { make in
            make.left.right.equalTo(0)
            make.height.equalTo(105)
            make.width.equalToSuperview()
            make.top.equalTo(lineView.snp.bottom)
        }
        lineView = createLineView(topView: inputContentView)
        
        // 选择图片
        scrollContentView.addSubview(photoView)
        photoView.snp.makeConstraints { make in
            make.left.right.equalTo(0)
            make.height.equalTo(140)
            make.width.equalToSuperview()
            make.top.equalTo(lineView.snp.bottom)
        }
        lineView = createLineView(topView: photoView)
        
      
        // 阅读位置
        scrollContentView.addSubview(locationView)
        locationView.snp.makeConstraints { make in
            make.left.right.equalTo(0)
            make.height.equalTo(136)
            make.width.equalToSuperview()
            make.top.equalTo(lineView.snp.bottom)
        }
        lineView = createLineView(topView: locationView)
        
        // 选择图书
        scrollContentView.addSubview(selectBookView)
        
        selectBookView.snp.makeConstraints {[weak self] make in
            make.left.right.equalTo(0)
            // 这里需要保存下高度约束，用于更新高度时候用。不知道为什么在这里updateConstraints没有删除以前的约束，而是新加了一个约束
            self?.selectBookView.selectedViewHeightConstraint = make.height.equalTo(58).constraint
            make.width.equalToSuperview()
            make.top.equalTo(lineView.snp.bottom).offset(16)
            make.bottom.equalTo(16)
        }
  
    }
    
    // MARK: - 控件
    lazy var publishBtn: UIButton = {
        let btn = UIButton()
        btn.setTitle("发布", for: .normal)
        btn.titleLabel?.font = .xRegular(14)
        btn.backgroundColor = .adapterColor("#CCCCCC")
        btn.layer.cornerRadius = 2
        btn.layer.masksToBounds = true
        btn.isUserInteractionEnabled = false
        return btn
    }()
    
    private let titleLabel = UILabel().then {
        $0.text = "# 分享你记录的阅读瞬间"
        $0.font = .xMedium(16)
        $0.textColor = UIColor.adapterColor("#674520")
    }
    
    private let firstLineView: UIView = {
        let view = UIView()
        view.backgroundColor = .xF0F0F0
        return view
    }()
    
    
    /// 添加线条view
    /// - Parameter topView: 上面的View
    /// - Returns: 当前线条
    private func createLineView(topView: UIView) -> UIView {
        let view = UIView()
        view.backgroundColor = .xF0F0F0
        
        scrollContentView.addSubview(view)
        view.snp.makeConstraints { make in
            make.top.equalTo(topView.snp.bottom)
            make.left.equalTo(viewMargin)
            make.right.equalTo(-viewMargin)
            make.height.equalTo(0.5)
        }
        
        return view
    }
    
    override func viewWillAppear(_ animated: Bool) {
        super.viewWillAppear(animated)
        IQKeyboardManager.shared.enable = false
    }

    override func viewDidDisappear(_ animated: Bool) {
        super.viewDidDisappear(animated)
        IQKeyboardManager.shared.enable = true
    }
}

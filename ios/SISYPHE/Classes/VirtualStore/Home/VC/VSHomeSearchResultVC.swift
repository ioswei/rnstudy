//
//  VSHomeSearchResultVC.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/3/15.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QHeightStatus
import let SiSYPHEBase.QHeightScreen
import typealias SiSYPHEBase.Function
import let SiSYPHEBase.QWidthScreen
import UIKit
import JXSegmentedView


class VSHomeSearchResultVC: SBaseViewController {
    
    var isShowResult: Bool = false
    
    var source: VSSearchSource = .search
    
    override func viewDidLoad() {
        super.viewDidLoad()
        self.viewLayout()
        self.pageViewName = "镜像店搜索结果页"
        addPopEdgeGesture()
    }
    
    override func edgeGesturePressed() {
        searchField.resignFirstResponder()
        navigationController?.dismiss(animated: true, completion: nil)
        dismissBlock?()
    }
    
    func viewLayout() {
        self.view.backgroundColor = .white
        self.view.addSubview(self.titleView)
        self.titleView.snp.makeConstraints { (maker) in
            maker.leading.trailing.equalToSuperview()
            maker.top.equalToSuperview().offset(QHeightStatus)
            maker.height.equalTo(44)
        }
        
        self.titleView.addSubview(self.cancelButton)
        self.cancelButton.snp.makeConstraints { (maker) in
            maker.top.trailing.bottom.equalToSuperview()
            maker.width.equalTo(60)
        }
        
        self.titleView.addSubview(self.searchField)
        self.searchField.snp.makeConstraints { (maker) in
            maker.leading.equalToSuperview().offset(16)
            maker.top.equalToSuperview().offset(4)
            maker.bottom.equalToSuperview().offset(-4)
            maker.right.equalTo(self.cancelButton.snp.left)
        }
        
        
        self.view.insertSubview(self.segmentedView, belowSubview: self.titleView)
        self.segmentedView.snp.makeConstraints { (maker) in
            maker.leading.trailing.equalToSuperview()
            maker.top.equalTo(self.titleView.snp.bottom).offset(-34)
            maker.height.equalTo(34)
        }
        
        self.view.addSubview(self.containerView)
        self.containerView.scrollView.isScrollEnabled = false
        self.containerView.snp.makeConstraints { (maker) in
            maker.leading.trailing.bottom.equalToSuperview()
            maker.top.equalTo(self.segmentedView.snp.bottom)
        }
    }
    
    var keywords = "" {
        didSet {
            self.searchField.resignFirstResponder()
            self.searchField.text = self.keywords
            SearchHistoryKit.sharedStoreList.addSearchHistoryItemToList(searchHistory: keywords.trim())
            self.segmentedView.reloadData()
            storeListVC.updateSearchData(key:keywords.trim())
        }
    }
    
    var dismissBlock: Function?
    
    lazy var titleView = UIView().then { (view) in
        view.backgroundColor = .white
    }
    
    lazy var searchField = UITextField().then { (textField) in
        textField.enablesReturnKeyAutomatically = false
        textField.returnKeyType = .search
        textField.backgroundColor = .xF5F5F5
        textField.cornerRadius = 18
        textField.attributedPlaceholder = NSAttributedString(string: "搜索全国门店",
                                                             attributes: [.foregroundColor: UIColor(hex: 0xB2B2B0) ?? UIColor.xBFBFBF])
        textField.font = .xRegular(14)
        let leftView = UIView(frame: CGRect(x: 0, y: 0, width: 36, height: 36))
        let leftButton = UIButton().then { (button) in
            button.frame = CGRect(x: 12, y: 8, width: 20, height: 20)
            button.isUserInteractionEnabled = false
            button.setImage(R.image.storeIconSearch()?.si.imageWithTintColor(color: UIColor.x7A7A7A), for: .normal)
        }
        leftView.addSubview(leftButton)
        textField.leftView = leftView
        textField.leftViewMode = .always
        textField.clearButtonMode = .whileEditing
        textField.rx.controlEvent(.editingDidBegin).subscribe(onNext: { [weak self] (_) in
            guard let self = self else { return }
            self.isShowResult = false
            if let keywords = textField.text, keywords.trimmed.count > 0 {
                let maxNumer = 300
                if keywords.trimmed.count >= maxNumer {
                    textField.text = String(textField.text!.prefix(maxNumer))
                }
                let content = "\(textField.text ?? "")"
                let resultContent =  content.trimmingCharacters(in: .whitespaces)
                if !resultContent.isEmpty {
                    
                } else {
                    
                }
            } else {
            }
        }).disposed(by: self.rx.disposeBag)
        textField.rx.controlEvent(.editingChanged).subscribe(onNext: { [weak self] (_) in
            guard let self = self else { return }
            self.isShowResult = false
            
            if let keywords = textField.text, keywords.trimmed.count > 0 {
                let maxNumer = 300
                if keywords.trimmed.count >= maxNumer {
                    textField.text = String(textField.text!.prefix(maxNumer))
                }
                let content = "\(textField.text ?? "")"
                let resultContent =  content.trimmingCharacters(in: .whitespaces)
                if !resultContent.isEmpty {
                    
                } else {
                    
                }
            } else {
                self.edgeGesturePressed()
            }
        }).disposed(by: self.rx.disposeBag)
        textField.rx.controlEvent(.editingDidEndOnExit).subscribe(onNext: { [weak self] (_) in
            guard let self = self else { return }
            self.isShowResult = true
            let content = "\(textField.text ?? "")"
            let resultContent =  content.trimmingCharacters(in: .whitespaces)
            guard let keywords = textField.text, keywords.trimmed.count > 0, resultContent.trimmed.count > 0 else {
                DispatchQueue.main.asyncAfter(deadline: .now() + 0.01) {
                    QToast(message: R.string.localizable.searchKeywordsEmpty())
                    textField.text = ""
                }
                return
            }
            self.keywords = textField.text!
        }).disposed(by: self.rx.disposeBag)
        textField.rx.controlEvent(.editingDidEnd).subscribe(onNext: { [weak self](_) in
            guard let self = self else { return }
            if !self.isShowResult && (textField.text?.count ?? 0) > 0 {
                
            } else {
                
            }
        }).disposed(by: self.rx.disposeBag)
    }
    
    lazy var cancelButton = UIButton().then {
        $0.setTitle("取消", for: .normal)
        $0.titleLabel?.font = .xRegular(14)
        $0.setTitleColor(.black, for: .normal)
        $0.rx.tap.subscribe(onNext: { [weak self](_) in
            Tracker.track(event: SysAnalyticsVirtualStoreEventName.xxfshopsearch_result_back.rawValue)
            
            self?.searchField.resignFirstResponder()
            self?.si.searchDisMissRoot()
        }).disposed(by: self.rx.disposeBag)
    }
    
    lazy var segmentedView: JXSegmentedView = {
        let view = JXSegmentedView()
        view.backgroundColor = .white
        view.dataSource = self.resultTitles
        view.delegate = self
        view.contentEdgeInsetLeft = 20
        view.contentEdgeInsetRight = 20
        let indicator = JXSegmentedIndicatorLineView()
        indicator.verticalOffset = 0
        indicator.indicatorHeight = 2
        indicator.si.viewRadius(1)
        indicator.indicatorColor = UIColor(hex: 0x048726)!
        view.indicators = [indicator]
        view.listContainer = self.containerView
        return view
    }()
    
    var resultTitles: JXSegmentedTitleDataSource = {
        let titles = JXSegmentedTitleDataSource()
        titles.titles = ["门店"]
        titles.isItemSpacingAverageEnabled = true
        titles.isTitleZoomEnabled = false
        titles.titleNormalColor = .x7A7A7A
        titles.titleSelectedColor = .black
        titles.titleSelectedFont = .xSemibold(16)
        titles.titleNormalFont = .xRegular(16)
        titles.itemWidth = (QWidthScreen - kSegmentedMargin * 3) / CGFloat(titles.titles.count)
        titles.itemWidthIncrement = 0
        titles.itemSpacing = 0
        
        return titles
    }()
    
    lazy var containerView = JXSegmentedListContainerView(dataSource: self).then { (view) in
        view.backgroundColor = UIColor(hex: 0xFAFAFA)
    }
    
    lazy var storeListVC = VSHomeSearchResultListVC().then { controller in
        controller.source = self.source
    }
}

extension VSHomeSearchResultVC: JXSegmentedViewDelegate {
    func segmentedView(_ segmentedView: JXSegmentedView, didSelectedItemAt index: Int) {
        
    }
}

extension VSHomeSearchResultVC: JXSegmentedListContainerViewDataSource {
    
    func numberOfLists(in listContainerView: JXSegmentedListContainerView) -> Int {
        return self.resultTitles.titles.count
    }
    
    func listContainerView(_ listContainerView: JXSegmentedListContainerView, initListAt index: Int) -> JXSegmentedListContainerViewListDelegate {
        return self.storeListVC
    }
}

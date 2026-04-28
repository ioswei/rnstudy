//
//  SearchResultVC.swift
//  SISYPHE
//
//  Created by trimaximus on 2020/7/6.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import JXSegmentedView
import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QHeightStatus
import SiSYPHEUIKit
import SiSYPHEUrlRoutes
import SnapKit
import UIKit

class SearchResultVC: SBaseViewController {
    // 是否点击了 联想词
    var isClickLenovosWord = false
    // 点击了SearchRoot页的 右上角和键盘 搜索
    var isClickRootPage_SearchAndKeyboardBtn = false
    // 从 聚焦or商城 页过来(搜索来源页面-埋点使用)
    var fromView = ""
    // 是否为底纹框词(埋点使用)
    var IsDefaultFilled_EVar = "否"
    // 底纹词词组模型
    var shadingWordArr = [ShadingWordModel]()
    // 首页，商城页，带过来的底纹词
    var shadingWord = ""
    // 返回并请求新的搜索历史记录
    static let BackToGetNewSearchHistoryNotification = "BackToGetNewSearchHistoryNotification"
    // 搜索按钮是否出现
    var isSearchBtnShow: Bool = false
    // 模型
    var isShowResult: Bool = false
    // 埋点曝光用
    var isFirstPagePoint = true

    // 搜索结果列表
    lazy var contentView: NewSearchResultContentView = {
        let contentView = NewSearchResultContentView()
        contentView.backgroundColor = .clear
        return contentView
    }()

    // 返回按钮
    lazy var backButton = UIButton().then {
        $0.setImage(R.image.search_newBack(), for: .normal)
        $0.rx.tap.subscribe(onNext: { [weak self] _ in
            self?.searchField.resignFirstResponder()

            NotificationCenter.default.post(name: Notification.Name(rawValue: SearchResultVC.BackToGetNewSearchHistoryNotification), object: nil)
            self?.navigationController?.dismiss(animated: true)
            self?.dismissBlock?()
        }).disposed(by: self.rx.disposeBag)
    }

    // 搜索按钮
    lazy var searchBtn: UIButton = {
        let btn = UIButton()
        btn.setTitle("搜索", for: .normal)
        btn.setTitleColor(.black, for: .normal)
        btn.titleLabel?.font = .xRegular(14)
        btn.addTarget(self, action: #selector(searchEvents), for: .touchUpInside)
        btn.isHidden = true
        return btn
    }()

    /// 骨架屏
    lazy var skeletonView: UIImageView = {
        let skeletonView = UIImageView(image: R.image.search_skeleton())
        skeletonView.contentMode = .scaleAspectFill
        return skeletonView
    }()

    /// 移除
    var dismissBlock: (() -> Void)?

    /// 搜索关键词
    var keywords = "" {
        didSet {
            self.searchField.resignFirstResponder()
            self.searchAssociateView.isHidden = true
            if self.keywords.count > 0 {
                self.contentView.newSearchViewModel.keyword = keywords.trim()

                if isClickLenovosWord == false {
                    if isClickRootPage_SearchAndKeyboardBtn == false {
                        var tempArr = [String]()

                        for item in self.shadingWordArr {
                            tempArr.append(item.shadingKey)
                        }
                        if tempArr.contains(self.contentView.newSearchViewModel.keyword) {
                            self.IsDefaultFilled_EVar = "是"
                        } else {
                            self.IsDefaultFilled_EVar = "否"
                        }

                        // 埋点
                        ShareData.instance.searchSessionID = QDate.generateCurrentSestion()
                        Tracker.track(event: QSearchBuryPoint.SearchPageSearchButtonClick, properties: ["SourcePage": fromView, "SearchWord": self.contentView.newSearchViewModel.keyword, "IsDefaultFillWord": self.IsDefaultFilled_EVar, "SearchSession": ShareData.instance.searchSessionID])
                    }
                    isClickRootPage_SearchAndKeyboardBtn = false
                }

                updateSearchData()
            }
        }
    }

    lazy var titleView = UIView().then { view in
        view.backgroundColor = UIColor.color_background_gray_1
    }

    lazy var searchField = UITextField().then { textField in
        textField.enablesReturnKeyAutomatically = false
        textField.returnKeyType = .search
        textField.backgroundColor = UIColor.white
        textField.cornerRadius = 16
        textField.font = .xRegular(14)
        let leftView = UIView(frame: CGRect(x: 0, y: 0, width: 36, height: 36))
        let leftButton = UIButton().then { button in
            button.frame = CGRect(x: 12, y: 8, width: 20, height: 20)
            button.isUserInteractionEnabled = false
            button.setImage(R.image.storeIconSearch()?.si.imageWithTintColor(color: UIColor.color_text_icon_black_4), for: .normal)
        }
        leftView.addSubview(leftButton)
        textField.leftView = leftView
        textField.leftViewMode = .always
        textField.clearButtonMode = .whileEditing

        textField.rx.controlEvent(.editingDidBegin).subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            self.isShowResult = false
            self.searchAssociateView.searchKeyword = textField.text
            if let keywords = textField.text, keywords.trimmed.count > 0 {
                let maxNumer = 300
                if keywords.trimmed.count >= maxNumer {
                    textField.text = String(textField.text!.prefix(maxNumer))
                }
                let content = "\(textField.text ?? "")"
                let resultContent = content.trimmingCharacters(in: .whitespaces)
                if !resultContent.isEmpty {
                    // searchType可用值:1-综合,2-商品,3-文章,4-用户,5-文创
                    self.contentView.newSearchViewModel.getAssociateWord(searchKey: keywords)
                } else {
                    self.searchAssociateView.isHidden = true
                    self.searchAssociateView.list = []
                }
            } else {
                self.searchAssociateView.isHidden = true
                self.searchAssociateView.list = []
            }
        }).disposed(by: self.rx.disposeBag)

        textField.rx.controlEvent(.editingChanged).subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            self.isShowResult = false
            self.searchAssociateView.searchKeyword = textField.text
            if let keywords = textField.text, keywords.trimmed.count > 0 {
                let maxNumer = 300
                if keywords.trimmed.count >= maxNumer {
                    textField.text = String(textField.text!.prefix(maxNumer))
                }
                let content = "\(textField.text ?? "")"
                let resultContent = content.trimmingCharacters(in: .whitespaces)
                if !resultContent.isEmpty {
                    // searchType可用值:1-综合,2-商品,3-文章,4-用户,5-文创
                    self.contentView.newSearchViewModel.getAssociateWord(searchKey: keywords)
                } else {
                    self.searchAssociateView.isHidden = true
                    self.searchAssociateView.list = []
                }
            } else {
                self.searchAssociateView.isHidden = true
                self.searchAssociateView.list = []

                textField.resignFirstResponder()

                self.navigationController?.dismiss(animated: true, completion: nil)
                self.dismissBlock?()
            }
        }).disposed(by: self.rx.disposeBag)

        textField.rx.controlEvent(.editingDidEndOnExit).subscribe(onNext: { [weak self] _ in
            guard let `self` = self else { return }
            self.isClickLenovosWord = false
            self.isShowResult = true
            let content = "\(textField.text ?? "")"
            let resultContent = content.trimmingCharacters(in: .whitespaces)

            guard let keywords = textField.text, keywords.trimmed.count > 0, resultContent.trimmed.count > 0 else {
                self.IsDefaultFilled_EVar = "是"
                self.keywords = self.shadingWord
                return
            }
            self.isClickRootPage_SearchAndKeyboardBtn = false
            self.keywords = textField.text ?? ""
        }).disposed(by: self.rx.disposeBag)

        textField.rx.controlEvent(.editingDidEnd).subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            self.searchAssociateView.searchKeyword = textField.text

            self.searchAssociateView.isHidden = true
            self.searchAssociateView.list = []
            // 刷新搜索栏样式
            self.refreshSearchBarUI()
        }).disposed(by: self.rx.disposeBag)
    }

    lazy var searchAssociateView = SearchLenovoswordView().then { view in
        view.fromView = self.fromView
        view.isHidden = true
    }

    // MARK: - init func
    override func viewWillDisappear(_ animated: Bool) {
        super.viewWillDisappear(animated)
        contentView.canUseAnimated = false
    }
    
    override func viewDidLoad() {
        super.viewDidLoad()
        customNavBarView.backgroundColor = UIColor.color_background_gray_1
        addPopEdgeGesture()
        viewLayout()
        bind()
    }

    func bind() {
        searchAssociateView.selectKeywordBlock = { [weak self] keyword in
            if let keywords = keyword as? String {
                self?.isClickLenovosWord = true
                self?.isShowResult = true
                self?.keywords = keywords
                self?.searchField.text = self?.keywords
            }
        }

        searchAssociateView.selectAddKeywordBlock = { [weak self] keyword in
            if let keywords = keyword as? String {
                self?.searchField.text = keywords
                self?.searchAssociateView.searchKeyword = keywords

                // searchType可用值:1-综合,2-商品,3-文章,4-用户
                // 第一次进入，默认是 1-综合
                self?.contentView.newSearchViewModel.getAssociateWord(searchKey: keywords)
            }
        }

        /// 商品列表
        contentView.newSearchViewModel.getSearchResultRelay.skip(1).subscribe(onNext: { [weak self] _ in
            guard let `self` = self else { return }
            UIView.performWithoutAnimation {
                let model = self.contentView.newSearchViewModel.getSearchResultRelay.value

                /// 曝光埋点
                if self.isFirstPagePoint {
                    self.isFirstPagePoint = false

                    Tracker.track(event: QBuryPoint.SearchResultPageView, properties: ["SearchRoutine": model.trace, "SearchWord": self.searchField.text ?? "", "SearchSession": ShareData.instance.searchSessionID])
                }

                if model.restrict { // 表示当前输入内容包含违禁词
                    if SearchSensitiveView.shared.superview == nil {
                        self.contentView.addSubview(SearchSensitiveView.shared)
                        SearchSensitiveView.shared.snp.makeConstraints { maker in
                            maker.edges.equalToSuperview()
                        }
                    }
                } else {
                    SearchSensitiveView.shared.removeFromSuperview()
                }
            }
        }).disposed(by: rx.disposeBag)

        // 默认占位文字由前页带过来
        searchField.attributedPlaceholder = NSAttributedString(string: shadingWord, attributes: [.foregroundColor: UIColor.color_text_icon_black_5])

        // 联想词
        contentView.newSearchViewModel.associateWordRelay.asDriver().skip(1).drive(onNext: { [weak self] _ in
            guard let self = self else { return }
            // 搜索按钮和搜索框的动画展示
            if self.isSearchBtnShow == false {
                self.searchBtn.isHidden = false
                self.searchBtn.transform = CGAffineTransform(translationX: 60, y: 0)
                UIView.animate(withDuration: 0.25) {
                    self.searchBtn.transform = CGAffineTransform(translationX: 0, y: 0)
                    self.searchField.snp.remakeConstraints { make in
                        make.top.equalToSuperview().offset(6)
                        make.bottom.equalToSuperview().offset(-6)
                        make.left.equalTo(self.backButton.snp.right)
                        make.right.equalTo(self.searchBtn.snp.left)
                    }
                    self.titleView.layoutIfNeeded()
                } completion: { _ in
                    self.isSearchBtnShow = true
                }
            }

            self.searchAssociateView.isHidden = false
            let model = self.contentView.newSearchViewModel.associateWordRelay.value
            self.searchAssociateView.list = model.result
            
        }).disposed(by: rx.disposeBag)

        /// 请求结果刷新
        contentView.newSearchViewModel.refreshStatus.asDriver().skip(1).drive(onNext: { [weak self] status in
            guard let `self` = self else { return }
            self.skeletonView.isHidden = true
            let goodList = contentView.newSearchViewModel.getSearchResultRelay.value.results
            self.contentView.goodsList = goodList
            switch status {
            case .endHeaderRefresh:
                self.contentView.bestModel = contentView.newSearchViewModel.newBestMatchRelay.value
                self.contentView.tableView.si.closeLoading()
            case .endFooterRefresh:
                self.contentView.tableView.si.closeLoading()
            case .noMoreData:
                self.contentView.tableView.si.closeLoading(true)
            default:
                break
            }
        }).disposed(by: rx.disposeBag)
        
    }

    func viewLayout() {
        view.backgroundColor = UIColor.color_background_gray_1

        view.addSubview(titleView)
        titleView.snp.makeConstraints { maker in
            maker.leading.trailing.equalToSuperview()
            maker.top.equalToSuperview().offset(QHeightStatus)
            maker.height.equalTo(44)
        }

        titleView.addSubview(backButton)
        backButton.snp.makeConstraints { maker in
            maker.top.bottom.equalToSuperview()
            maker.width.equalTo(36)
            maker.left.equalToSuperview().offset(16)
        }

        titleView.addSubview(searchBtn)
        searchBtn.snp.makeConstraints { maker in
            maker.top.right.bottom.equalToSuperview()
            maker.width.equalTo(60)
        }

        titleView.addSubview(searchField)
        searchField.snp.makeConstraints { maker in
            maker.top.equalToSuperview().offset(6)
            maker.bottom.equalToSuperview().offset(-6)
            maker.left.equalTo(backButton.snp.right)
            maker.right.equalToSuperview().offset(-16)
        }

        view.addSubview(contentView)
        contentView.snp.makeConstraints { make in
            make.leading.trailing.bottom.equalToSuperview()
            make.top.equalTo(titleView.snp.bottom)
        }

        view.addSubview(searchAssociateView)
        searchAssociateView.snp.makeConstraints { maker in
            maker.leading.trailing.bottom.equalToSuperview()
            maker.top.equalTo(titleView.snp.bottom).offset(4)
        }

        view.addSubview(skeletonView)
        skeletonView.snp.makeConstraints { make in
            make.top.equalTo(titleView.snp.bottom)
            make.left.right.bottom.equalToSuperview()
        }
        
    }

    func getNewSearchData(keywords: String, searchType: String) {
        contentView.newSearchViewModel.getSearchResult(firstPage: true, showsLoading: true)
    }

    func updateSearchData() {
        skeletonView.isHidden = false
        contentView.newSearchViewModel.fetchCommonSearch(searchKey: keywords)
    }

    // 搜索按钮和搜索框的动画展示
    private func refreshSearchBarUI() {
        if isSearchBtnShow == true {
            searchBtn.isHidden = true
            searchBtn.transform = CGAffineTransform(translationX: -60, y: 0)
            UIView.animate(withDuration: 0.25) {
                self.searchBtn.transform = CGAffineTransform(translationX: 0, y: 0)
                self.searchField.snp.remakeConstraints { make in
                    make.top.equalToSuperview().offset(6)
                    make.bottom.equalToSuperview().offset(-6)
                    make.left.equalTo(self.backButton.snp.right)
                    make.right.equalToSuperview().offset(-16)
                }
                self.titleView.layoutIfNeeded()
            } completion: { _ in
                self.isSearchBtnShow = false
            }
        }
    }

    @objc func searchEvents() {
        refreshSearchBarUI()
        isClickLenovosWord = false
        // 调用keywords的didSet方法即可
        keywords = self.searchField.text ?? ""
    }
    
    ///添加滑动触发事件
    override func edgeGesturePressed() {
        navigationController?.dismiss(animated: true)
        dismissBlock?()
    }
    
}

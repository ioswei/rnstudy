//
//  FindBookSearchView.swift
//  SISYPHE
//
//  Created by 张传海 on 2022/12/28.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QWidthScreen
import UIKit


/// 文字cell 的类型，搜索历史、关键词联想
enum TextCellType {
    case history, search, other
}

class FindBookSearchView: UIView {
    
    /// 是否允许切换门店
    var useExchange: Bool = true {
        didSet {
            shopBtn.isHidden = !useExchange
        }
    }
    
    ///  到搜索结果View
    var  toSearchResultViewBlock: ((_ keywords: String) -> Void)?
    
    /// 站点编码
    var stationCode: String? {
        didSet {
            self.searchResultView.viewModel.stationCode = stationCode ?? ""
        }
    }
    
    
    /// 热词列表model
    let newSearchViewModel = NewSearchViewModel()
    
    
    lazy var shopInfoView = UIView()
    
    /// 门店选择
    lazy var shopBtn = NoHighlightButton().then { sender in
        sender.backgroundColor = .white
        sender.setTitle("换一家", for: .normal)
        sender.setTitleColor(UIColor.adapterColor("#046626"), for: .normal)
        sender.titleLabel?.font = .xRegular(10)
        sender.si.setEnlargeEdge(top: 6, bottom: 4, left: 4, right: 16)
        sender.si.boderColor(.adapterColor("#046626"), boderWidth: 0.5)
        sender.si.viewRadius(10)
        sender.setContentCompressionResistancePriority(.required, for: .horizontal)
    }
    
    /// 门店名称
    lazy var shopNameLbl = UILabel().then { label in
        label.textColor = .adapterColor("#046626")
        label.font = .xMedium(12)
        label.setContentCompressionResistancePriority(.defaultLow, for: .horizontal)
    }
    
    /// 门店定位
    lazy var shopMarkImgView = UIImageView().then { view in
        view.image = R.image.findBook_icon_location()
        view.contentMode = .center
    }
    
    /// 关闭按钮
    lazy var closeView = UIView().then { view in
        let imageView = UIImageView(image: R.image.findBook_icon_close())
        view.addSubview(imageView)
        imageView.snp.makeConstraints { make in
            make.width.height.equalTo(24)
            make.center.equalToSuperview()
        }
    }
    
    /// 搜索框的样式
    lazy var inputContentView = UIView().then { view in
        view.si.viewRadius(20)
        view.backgroundColor = .adapterColor("#F0F0F0")
        
        var leftImgView = UIImageView().then { img in
            img.image = R.image.fb_search_search()
        }
        view.addSubview(leftImgView)
        leftImgView.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 18, height: 18))
            make.centerY.equalToSuperview()
            make.left.equalToSuperview().offset(12)
        }
        
    }
    
    /// 输入框
    lazy var inputField = UITextField().then { text in
        text.font = .xRegular(14)
        text.delegate = self
        text.textColor = .adapterColor("#333333")
        text.attributedPlaceholder = NSAttributedString(
            string: "你想在这家店内找哪本书？",
            attributes: [NSAttributedString.Key.foregroundColor: UIColor.adapterColor("#999999")]
        )
        text.returnKeyType = .search
        text.clearButtonMode = .always
        text.addTarget(self, action: #selector(searchAction), for: .editingChanged)
    }
    
    /// 标签
    lazy var markLbl = UILabel().then { label in
        label.text = "搜索历史"
        label.textColor = .adapterColor("#333333")
        label.font = .sBold(16)
    }
    
    /// 删除全部历史
    lazy var deleteBt = NoHighlightButton().then { sender in
        sender.setImage(R.image.fb_search_delete(), for: .normal)
        sender.si.setEnlargeEdge(top: 6, bottom: 6, left: 6, right: 6)
        sender.rx.tap.subscribe(onNext: { [weak self] (_) in
            ///删除全部历史
            DispatchQueue.main.async {
                self?.endEditing(true)
            }
            let alertView = CommonAlertView(title: "确定删除全部历史记录？", message: nil)
            let cancelAction = CommonAlertAction(title: "取消",
                                                 type: .cancel, handler: { [weak self] in
                
            })
            let confirmAction = CommonAlertAction(title: "确定") { [weak self] in
                //删除操作
                self?.deleteSearchHistory()
            }
            alertView.actions = [cancelAction, confirmAction]
            alertView.show()
        }).disposed(by: rx.disposeBag)
    }
    
    /// 历史列表
    lazy var historyCollectionView: UICollectionView = {
        let layout = VerticalLeftAlignmentFlowLayout()
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.backgroundColor = .clear
        if #available(iOS 11.0, *) {
            collectionView.contentInsetAdjustmentBehavior = .never
        }
        collectionView.contentInset = UIEdgeInsets.init(top: 0, left: 16, bottom: 0, right: 16)
        collectionView.register(cellWithClass: SearchHistoryItemCell.self)
        collectionView.dataSource = self
        collectionView.delegate =  self
        collectionView.alwaysBounceVertical = true
        collectionView.showsHorizontalScrollIndicator = false
        return collectionView
    }()
    
    //联想列表
    lazy var assTableView = UITableView(frame: .zero, style: .plain).then { view in
        view.delegate = self
        view.dataSource = self
        view.backgroundColor = .white
        view.separatorStyle = .singleLine
        view.showsVerticalScrollIndicator = false
        view.separatorColor = .xEDEDED
        view.separatorInset = UIEdgeInsets(top: 0, left: 0, bottom: 0, right: 0)
        view.register(cellWithClass: SSFBTextCell.self)
        view.isHidden = true
    }
    
    lazy var searchResultView = FindBookSearchResultView().then {
        $0.isHidden = true
    }
    /// true 展开 false 关闭
    var searchHistoryShowAll: Bool = false
    /// true 不需要展开，关闭功能
    var noNeedShowAll = false
    
    /// 搜索历史列表
    var searchHistoryDataArr = [String]()
    
    /// 搜索联想列表
    var list: [ConnectWord]? {
        didSet {
            self.assTableView.reloadData()
        }
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        backgroundColor = .white
        
        newSearchViewModel.searchPageDetailChannel = 4
        
        initViews()
        bind()
        
    }
    
    func initViews() {
        
        addSubviews([shopInfoView, closeView])
        shopInfoView.snp.makeConstraints { make in
            make.left.top.equalTo(0)
            make.height.equalTo(33)
        }
        closeView.snp.makeConstraints { make in
            make.right.equalTo(-12)
            make.top.equalTo(6)
            make.left.equalTo(shopInfoView.snp.right).offset(4)
            make.width.height.equalTo(36)
        }
        
        
        shopInfoView.addSubviews([shopMarkImgView,shopNameLbl,shopBtn])
        
        shopMarkImgView.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(28)
            make.top.equalToSuperview().offset(15)
            make.size.equalTo(CGSize(width: 18, height: 18))
        }
        
        shopNameLbl.snp.makeConstraints { make in
            make.centerY.equalTo(shopMarkImgView)
            make.left.equalTo(shopMarkImgView.snp.right).offset(4)
        }
        
        shopBtn.snp.makeConstraints { make in
            make.centerY.equalTo(shopMarkImgView)
            make.left.equalTo(shopNameLbl.snp.right).offset(8)
            make.size.equalTo(CGSize(width: 46, height: 20))
            make.right.lessThanOrEqualToSuperview().offset(-24)
        }
        
        addSubviews([inputContentView,markLbl,deleteBt,historyCollectionView,assTableView])
        
        inputContentView.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(16)
            make.right.equalTo(-16)
            make.top.equalTo(shopInfoView.snp.bottom).offset(16)
            make.height.equalTo(36)
        }
        
        markLbl.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(16)
            make.top.equalTo(inputContentView.snp.bottom).offset(24)
        }
        
        deleteBt.snp.makeConstraints { make in
            make.right.equalToSuperview().inset(16)
            make.centerY.equalTo(markLbl)
        }
        
        historyCollectionView.snp.makeConstraints { make in
            make.left.right.equalTo(0)
            make.top.equalTo(markLbl.snp.bottom).offset(12)
            make.bottom.equalToSuperview().inset(QHeightBottom)
        }
        
        inputContentView.addSubview(inputField)
        inputField.snp.makeConstraints { make in
            make.top.bottom.equalToSuperview()
            make.left.equalToSuperview().offset(36)
            make.right.equalToSuperview().inset(8)
        }
        
        bringSubviewToFront(assTableView)
        assTableView.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(16)
            make.right.equalToSuperview().inset(16)
            make.top.equalTo(inputField.snp.bottom).offset(10)
            make.bottom.equalToSuperview().inset(QHeightBottom)
        }
        
        self.addSubview(self.searchResultView)
        self.searchResultView.snp.makeConstraints { make in
            make.left.right.equalTo(0)
            make.bottom.equalTo(0)
            make.top.equalTo(self.inputContentView.snp.bottom).offset(8)
        }
        
    }
    
    func bind() {
        // 搜索发现的词组
        self.newSearchViewModel.getSearchPageBaseInfoRelay.subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            UIView.performWithoutAnimation {
                let model = self.newSearchViewModel.getSearchPageBaseInfoRelay.value
                if let history = model.searchHistory {
                    self.searchHistoryDataArr = history
                }
                // 刷新
                self.historyCollectionView.reloadData()
            }
        }).disposed(by: self.rx.disposeBag)
        
        newSearchViewModel.associateWordRelay.asDriver().drive(onNext: { [weak self](_) in
            let model = self?.newSearchViewModel.associateWordRelay.value
            self?.list = model?.result
        }).disposed(by: rx.disposeBag)
        
        
    }
    
    func requestSearch() {
        self.newSearchViewModel.getSearchPageBaseInfo(searchPageDetailChannel: "3")
    }
    
    /// 删除搜索历史
    private func deleteSearchHistory() {
        
        if SiSYPHEAuth.isSignIn {
            newSearchViewModel.deleteLocalSearchHistoryRelay.subscribe(onNext: { [weak self] _ in
                guard let self = self else { return }
                UIView.performWithoutAnimation {
                    QToast(message: "删除成功")
                    self.searchHistoryDataArr.removeAll()
                    self.historyCollectionView.reloadData()
                }
            }).disposed(by: self.rx.disposeBag)
            newSearchViewModel.deleteLocalSearchHistory(searchPageDetailChannel: 3)
        } else {
            SearchHistoryKit.sharedFindBookList.removeAllSearchHistory()
            QToast(message: "删除成功")
        }
        
        self.historyCollectionView.reloadData()
    }
    
    /// 输入框变化 联想
    @objc func searchAction() {
        if self.inputField.markedTextRange != nil {
            return
        }
        self.assTableView.isHidden = false
        if let keywords = self.inputField.text?.trimmed, !keywords.isEmpty {
            self.newSearchViewModel.getAssociateWord(searchKey: keywords, searchType: "2")
        } else {
            //输入为空
            self.assTableView.isHidden = true
            self.historyCollectionView.reloadData()
        }
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
}


extension FindBookSearchView: UICollectionViewDataSource, UICollectionViewDelegateFlowLayout {
    
    func getHistoryArr() -> [String] {
        return SiSYPHEAuth.isSignIn ? self.searchHistoryDataArr : SearchHistoryKit.sharedFindBookList.getSearchHistoryList()
    }
    
    func getHistoryKeyword(indexPath: IndexPath) -> String {
        let arr = self.getHistoryArr()
        if arr.count > indexPath.row {
            return arr[indexPath.row]
        }
        return ""
    }
    
    
    func numberOfSections(in collectionView: UICollectionView) -> Int {
        return 1
    }
    
    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        var itemAllWidth: Int = 16
        var count = 0
        
        let arr = self.getHistoryArr()
        
        if arr.isEmpty {
            self.deleteBt.isHidden = true
            self.markLbl.isHidden = true
        } else {
            self.deleteBt.isHidden = false
            self.markLbl.isHidden = false
        }
        
        for historyKeyword in arr {
            //下一个宽度
            let nextItemWidth: Int = Int(SearchHistoryItemCell.calculateCellSize(itemTitle: historyKeyword).width + 11)
            let totalWidth = (itemAllWidth + nextItemWidth)
            if totalWidth > Int(QWidthScreen) && itemAllWidth <  Int(QWidthScreen) {
                itemAllWidth = (itemAllWidth + (Int(QWidthScreen) - itemAllWidth % Int(QWidthScreen)) + 16) // 16换行开始宽度
            } else if totalWidth > Int(QWidthScreen) * 2 && (itemAllWidth > Int(QWidthScreen) && itemAllWidth <  Int(QWidthScreen) * 2) {
                itemAllWidth = (itemAllWidth + (Int(QWidthScreen) - itemAllWidth % Int(QWidthScreen)) + 16)
            } else if totalWidth > Int(QWidthScreen) * 3 && (itemAllWidth > Int(QWidthScreen) * 2 && itemAllWidth <  Int(QWidthScreen) * 3) {
                itemAllWidth = (itemAllWidth + (Int(QWidthScreen) - itemAllWidth % Int(QWidthScreen)) + 16)
            } else if totalWidth > Int(QWidthScreen) * 4 && (itemAllWidth > Int(QWidthScreen) * 3 && itemAllWidth <  Int(QWidthScreen) * 4) {
                itemAllWidth = (itemAllWidth + (Int(QWidthScreen) - itemAllWidth % Int(QWidthScreen)) + 16)
                break
            }
            //新增下一个宽度
            itemAllWidth = (itemAllWidth + nextItemWidth)
            count = (count + 1)
        }
        if itemAllWidth <= Int(QWidthScreen) * 2 {
            self.noNeedShowAll = true
            return arr.count
        } else {
            self.noNeedShowAll = false
            if self.searchHistoryShowAll == true {
                return arr.count + 1
            } else {
                count = 0
                itemAllWidth = 16
                for historyKeyword in arr {
                    if (itemAllWidth + 46) > Int(QWidthScreen) * 2 {
                        if (itemAllWidth + 46) - Int(QWidthScreen) * 2 <= 45 {
                            return count + 1
                        } else {
                            return count
                        }
                    }
                    //下一个宽度
                    let nextItemWidth: Int = Int(SearchHistoryItemCell.calculateCellSize(itemTitle: historyKeyword).width + 12 - 1)
                    let totalWidth = (itemAllWidth + nextItemWidth)
                    if totalWidth > Int(QWidthScreen) && itemAllWidth <  Int(QWidthScreen) {
                        itemAllWidth = (itemAllWidth + (Int(QWidthScreen) - itemAllWidth % Int(QWidthScreen))  + 16) // 16换行开始宽度
                    } else if totalWidth > Int(QWidthScreen) * 2 && (itemAllWidth > Int(QWidthScreen) && itemAllWidth <  Int(QWidthScreen) * 2) {
                        itemAllWidth = (itemAllWidth + (Int(QWidthScreen) - itemAllWidth % Int(QWidthScreen))  + 16)
                    } else if totalWidth > Int(QWidthScreen) * 3 && (itemAllWidth > Int(QWidthScreen) * 2 && itemAllWidth <  Int(QWidthScreen) * 3) {
                        itemAllWidth = (itemAllWidth + (Int(QWidthScreen) - itemAllWidth % Int(QWidthScreen))  + 16)
                    } else if totalWidth > Int(QWidthScreen) * 4 && (itemAllWidth > Int(QWidthScreen) * 3 && itemAllWidth <  Int(QWidthScreen) * 4) {
                        itemAllWidth = (itemAllWidth + (Int(QWidthScreen) - itemAllWidth % Int(QWidthScreen))  + 16)
                    }
                    //新增下一个宽度
                    itemAllWidth = (itemAllWidth + nextItemWidth)
                    count = (count + 1)
                }
            }
        }
        return arr.count
    }
    
    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        
        let cell = collectionView.dequeueReusableCell(withClass: SearchHistoryItemCell.self, for: indexPath)
        
        let historyList = self.getHistoryArr()
        cell.titleButton.setImage(nil, for: .normal)
        cell.titleButton.setTitle("", for: .normal)
        if self.noNeedShowAll == true {
            cell.titleButton.setTitle(historyList[indexPath.item], for: .normal)
        } else {
            let maxCount = self.collectionView(collectionView, numberOfItemsInSection: indexPath.section)
            if indexPath.item >= maxCount - 1 {
                cell.isTopButtonStyle = true
                if self.searchHistoryShowAll == false {
                    cell.titleButton.setImage(R.image.search_history_all(), for: .normal)
                } else {
                    cell.titleButton.setImage(R.image.search_history_all_up(), for: .normal)
                }
            } else {
                cell.isTopButtonStyle = false
                cell.titleButton.setTitle(historyList[indexPath.item], for: .normal)
            }
        }
        return cell
    }
    
    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, sizeForItemAt indexPath: IndexPath) -> CGSize {
        let historyList = getHistoryArr()
        if self.noNeedShowAll == true {
            return SearchHistoryItemCell.calculateCellSize(itemTitle: historyList[indexPath.item], true, true, false)
        } else {
            let maxCount = self.collectionView(collectionView, numberOfItemsInSection: indexPath.section)
            if indexPath.item >= maxCount - 1 {
                return CGSize.init(width: 32, height: 32)
            } else {
                let count = (self.collectionView(collectionView, numberOfItemsInSection: indexPath.section) - 1)
                return SearchHistoryItemCell.calculateCellSize(itemTitle: historyList[indexPath.item],
                                                               false, self.searchHistoryShowAll, (indexPath.row==count-1))
            }
        }
    }
    
    func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        if self.noNeedShowAll == true {
            pushSearchResuld(keywords: self.getHistoryKeyword(indexPath: indexPath))
        } else {
            let maxCount = self.collectionView(collectionView, numberOfItemsInSection: indexPath.section)
            if indexPath.item >= maxCount - 1 {
                self.searchHistoryShowAll =  !self.searchHistoryShowAll
                collectionView.reloadData()
            } else {
                pushSearchResuld(keywords: self.getHistoryKeyword(indexPath: indexPath))
            }
        }
    }
}


extension FindBookSearchView: UITableViewDelegate, UITableViewDataSource, UITextFieldDelegate, UIScrollViewDelegate {
    
    func scrollViewWillBeginDragging(_ scrollView: UIScrollView) {
        endEditing(true)
    }
    
    func textFieldShouldReturn(_ textField: UITextField) -> Bool {
        //点击 键盘搜索
        pushSearchResuld(keywords: textField.text?.trim() ?? "")
        return true
    }
    
    func textFieldDidBeginEditing(_ textField: UITextField) {
        self.searchResultView.isHidden = true
    }
    
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return list?.count ?? 0
    }
    
    func tableView(_ tableView: UITableView, heightForRowAt indexPath: IndexPath) -> CGFloat {
        return 46.fit
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        //联想
        let cell = tableView.dequeueReusableCell(withClass: SSFBTextCell.self)
        cell.cellType = .search
        if let model = self.list?[indexPath.row] {
            cell.configModel(model: model, searchKeyword: self.inputField.text ?? "")
        }
        return cell
    }
    
    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        //联想
        if let model = self.list?[indexPath.row] {
            pushSearchResuld(keywords: model.associationalWord)
        }
    }
    
    func pushSearchResuld(keywords: String) {
        if keywords.trimmed.count < 1 {
            QToast(message: "请输入图书名称!")
            return
        }
        
        self.endEditing(true)
        /// 如果是登录状态，需临时保存搜索历史，不用实时请求接口获取搜索历史
        if SiSYPHEAuth.isSignIn  {
            // 去重
            let index = self.searchHistoryDataArr.firstIndex(of: keywords)
            if let index = index {
                self.searchHistoryDataArr.remove(at: index)
            }
            self.searchHistoryDataArr.insert(keywords, at: 0)
            // 最多20个
            if self.searchHistoryDataArr.count > 20 {
                self.searchHistoryDataArr.removeLast()
            }
        }
        self.toSearchResultViewBlock?(keywords)
    }
    
}


class SSFBTextCell: UITableViewCell {
    
    /// cell的类型
    var cellType: TextCellType = .history {
        didSet{
            leftImgView.image = cellType == .history ? R.image.fb_search_history()?.si.imageWithTintColor(color: .x7A7A7A) : R.image.fb_location_search()?.si.imageWithTintColor(color: .x7A7A7A)
            if cellType == .other {
                leftImgView.isHidden = true
                titleLbl.snp.remakeConstraints { make in
                    make.centerY.equalToSuperview()
                    make.left.equalToSuperview().offset(16)
                    make.right.equalToSuperview()
                }
            }
        }
    }
    
    /// 当前输入的文字
    public var searchText: String? {
        didSet{
            //动态改变 结果列表中该文字的颜色
            
        }
    }
    
    /// 内容
    public lazy var mainView = UIView().then { view in
        view.backgroundColor = .clear
    }
    
    /// 门店名称
    lazy var titleLbl = UILabel().then { label in
        label.text = "小王子mini纪念版"
        label.textColor = .x333333
        label.font = .xRegular(14)
    }
    
    ///cell图标
    lazy var leftImgView = UIImageView().then { view in
        view.image = R.image.fb_search_history()?.si.imageWithTintColor(color: .x7A7A7A)
    }
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        backgroundColor = .clear
        contentView.backgroundColor = .clear
        selectionStyle = .none
        initViews()
    }
    
    func initViews() {
        
        contentView.addSubview(mainView)
        mainView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets(top: 0, left: 0, bottom: 0, right: 0))
        }
        
        mainView.addSubviews([titleLbl,leftImgView])
        leftImgView.snp.makeConstraints { make in
            make.centerY.equalToSuperview()
            make.left.equalToSuperview()
            make.size.equalTo(CGSize(width: 14, height: 14))
        }
        
        titleLbl.snp.makeConstraints { make in
            make.centerY.equalToSuperview()
            make.left.equalToSuperview().offset(22)
            make.right.equalToSuperview()
        }
        
    }
    
    // MARK: - Setter
    func configModel(model: ConnectWord, searchKeyword: String) {
        let searchWord = model.associationalWord
        
        if searchWord.isEmpty == false {
            let attStr = NSMutableAttributedString.init(string: searchWord)
            
            // 1.7.2先用旧版本
            if let rang = searchWord.range(of: searchKeyword) {
                let nsRang = searchWord.si.nsRange(from: rang)
                
                attStr.addAttribute(.foregroundColor, value: UIColor.x046626, range: nsRang)
                attStr.addAttribute(.font, value: UIFont.xMedium(14), range: nsRang)
            }
            //            for tagStr in model.associationalTag {
            //                if let rang = searchWord.range(of: tagStr) {
            //                    let nsRang = searchWord.si.nsRange(from: rang)
            //                    attStr.addAttribute(.foregroundColor, value: UIColor.x046626, range: nsRang)
            //                }
            //            }
            self.titleLbl.attributedText = attStr
        } else {
            self.titleLbl.text = searchWord
        }
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
}

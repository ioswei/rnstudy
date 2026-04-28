//
//  FindBookMainView.swift
//  SISYPHE
//
//  Created by sy.best on 2023/4/28.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import class RxSwift.DisposeBag
import protocol RxSwift.ReactiveCompatible
import enum SiSYPHEBase.VerticalAlignment
import let SiSYPHEBase.QWidthScreen

import UIKit


class FindBookMainView: UIView {
    /// 是不是问闻书店
    var isWinWill = false
    
    /// 是否允许切换门店
    var useExchange: Bool = true {
        didSet {
            if !useExchange {
                shopBtn.removeFromSuperview()
                shopNameLbl.snp.remakeConstraints { make in
                    make.centerY.equalTo(shopMarkBtn)
                    make.left.equalTo(30)
                    make.right.equalTo(-16)
                }
            }
        }
    }
    
    /// 热词列表model
    let newSearchViewModel = NewSearchViewModel()
    
    ///  到搜索结果View
    var  toSearchResultViewBlock: ((_ keywords: String) -> Void)?
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        initViews()
        bind()
        
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    /// 显示位置展开动画
    func showSpreadOutAnimation() {
        shopView.isHidden = true
        shopView.clipsToBounds = true
        DispatchQueue.main.asyncAfter(deadline: .now() + 0.4) {
            self.shopView.isHidden = false
            let width = self.shopView.width
            self.shopView.width = 0
            UIView.animate(withDuration: 0.4, animations: {
                self.shopView.width = width
            }) { _ in
                self.shopView.clipsToBounds = false
            }
        }
        
    }
    
    
    /// 配置书店类型
    /// - Parameter isWinWill: 是不是问闻书店
    func configShopType(isWinWill: Bool) {
        self.isWinWill = isWinWill
        
        shopMarkBtn.setImage(isWinWill ? R.image.findBook_icon_location_will() : R.image.findBook_icon_location(), for: .normal)
        let color = isWinWill ? UIColor.adapterColor("#5C3705") : UIColor.adapterColor("#046626")
        shopNameLbl.textColor = color
        shopView.backgroundColor = isWinWill ? .adapterColor("#F3E5D2") : .adapterColor("#EDF4F0")
        shopBtn.setTitleColor(color, for: .normal)
        shopBtn.si.boderColor(color, boderWidth: 0.5)
        
        inputContentView.placeLbl.textColor = isWinWill ? .adapterColor("#333333") : .adapterColor("#7A7A7A")
        inputContentView.searchIcon.image = isWinWill ?  R.image.findBook_icon_search_will() :  R.image.findBook_icon_search()
        contentView.backgroundColor = isWinWill ? .black : .white
        
        self.hotCollectionView.reloadData()
    }
    
    func bind() {
        // 获取底纹词
        newSearchViewModel.shadingWordRelay.subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            UIView.performWithoutAnimation {
                self.list = self.newSearchViewModel.shadingWordRelay.value
            }
        }).disposed(by: self.rx.disposeBag)
    }
    
    func requestHostWord() {
        newSearchViewModel.getShadingWord(searchShadingChannel: "4")
    }
    
    func initViews() {
        backgroundColor = .clear
        
        addSubview(shopView)
        shopView.snp.makeConstraints { make in
            make.left.equalTo(34)
            make.right.lessThanOrEqualTo(-34)
            make.top.equalTo(0)
            make.height.equalTo(40)
        }
        
        addSubview(shopMarkBtn)
        shopMarkBtn.snp.makeConstraints { make in
            make.left.equalTo(16)
            make.top.equalTo(2)
            make.width.height.equalTo(36)
        }
        
        shopView.addSubview(shopNameLbl)
        shopNameLbl.snp.makeConstraints { make in
            make.centerY.equalTo(shopMarkBtn)
            make.left.equalTo(30)
        }
        
        shopView.addSubview(shopBtn)
        shopBtn.snp.makeConstraints { make in
            make.centerY.equalTo(shopMarkBtn)
            make.left.equalTo(shopNameLbl.snp.right).offset(16)
            make.size.equalTo(CGSize(width: 46, height: 18))
            make.right.equalTo(-12)
        }
        
        addSubview(inputContentView)
        inputContentView.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(16)
            make.right.equalToSuperview().inset(16)
            make.height.equalTo(56)
            make.top.equalTo(shopView.snp.bottom).offset(6)
        }
        
        insertSubview(contentView, at: 0)
        contentView.snp.makeConstraints { make in
            make.left.right.bottom.equalTo(0)
            make.top.equalTo(shopView.snp.bottom).offset(34)
        }
        
        contentView.addSubview(hotCollectionView)
        hotCollectionView.snp.makeConstraints { make in
            make.top.equalTo(52)
            make.left.right.equalTo(0)
            make.height.equalTo(32)
        }
        
    }
    
    lazy var shopView = UIView().then {
        $0.isUserInteractionEnabled = false
        $0.backgroundColor = .adapterColor("#EDF4F0")
        $0.layer.cornerRadius = 8
        $0.layer.shadowColor = UIColor.black.cgColor
        $0.layer.shadowOpacity = 0.1
        $0.layer.shadowOffset = CGSizeMake(0, 3)
    }
    
    /// 门店选择
    lazy var shopBtn = NoHighlightButton().then { sender in
        sender.isUserInteractionEnabled = false
        sender.backgroundColor = .clear
        sender.setTitle("换一家", for: .normal)
        sender.setTitleColor(.adapterColor("#046626"), for: .normal)
        sender.titleLabel?.font = .xRegular(10)
        sender.si.setEnlargeEdge(top: 6, bottom: 4, left: 4, right: 16)
        sender.si.viewRadius(10)
        sender.si.boderColor(.adapterColor("#046626"), boderWidth: 0.5)
        sender.setContentCompressionResistancePriority(.required, for: .horizontal)
    }
    
    /// 门店名称
    lazy var shopNameLbl = UILabel().then { label in
        label.textColor = .adapterColor("#046626")
        label.font = .xSemibold(13)
        label.setContentCompressionResistancePriority(.defaultLow, for: .horizontal)
    }
    
    /// 门店定位
    lazy var shopMarkBtn = UIButton().then {
        $0.setImage(R.image.findBook_icon_location(), for: .normal)
        $0.backgroundColor = .white
        $0.layer.cornerRadius = 6
        $0.layer.shadowColor = UIColor.black.cgColor
        $0.layer.shadowOpacity = 0.1
        $0.layer.shadowOffset = CGSizeMake(0, 3)
    }
    
    /// 搜索框的样式
    lazy var inputContentView = FindBookMainViewInputView()
    
    /// 列表内容
    lazy var contentView = UIView().then { view in
        view.backgroundColor = .white
    }
    
    /// 热词
    lazy var hotCollectionView: UICollectionView = {
        let layout = HorizontalLeftAlignmentLayout()
        layout.scrollDirection = .horizontal
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.backgroundColor = .clear
        if #available(iOS 11.0, *) {
            collectionView.contentInsetAdjustmentBehavior = .never
        }
        collectionView.contentInset = UIEdgeInsets.init(top: 0, left: 16, bottom: 0, right: 16)
        collectionView.register(cellWithClass: FindBookHistoryCell.self)
        collectionView.dataSource = self
        collectionView.delegate =  self
        collectionView.showsHorizontalScrollIndicator = false
        return collectionView
    }()
    
    
    /// 热词列表
    var list: [ShadingWordModel]? {
        didSet {
            self.hotCollectionView.reloadData()
        }
    }
}


extension FindBookMainView: UICollectionViewDataSource, UICollectionViewDelegateFlowLayout {
    func numberOfSections(in collectionView: UICollectionView) -> Int {
        return 1
    }
    
    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        return self.list?.count ?? 0
    }
    
    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        let cell = collectionView.dequeueReusableCell(withClass: FindBookHistoryCell.self, for: indexPath)
        
        let historyList = self.list ?? []
        cell.titleButton.setImage(nil, for: .normal)
        cell.titleButton.setTitle(historyList[indexPath.item].shadingKey, for: .normal)
        cell.backgroundView?.backgroundColor = self.isWinWill ? .adapterColor("#45464c") : .adapterColor("#F0F0F0")
        cell.titleButton.setTitleColor(self.isWinWill ? .white : .adapterColor("#7A7A7A"), for: .normal)
        return cell
    }
    
    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, sizeForItemAt indexPath: IndexPath) -> CGSize {
        let historyList = self.list ?? []
        return FindBookHistoryCell.calculateCellSize(itemTitle: historyList[indexPath.item].shadingKey)
    }
    
    func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        if let model = self.list?[indexPath.row] {
            self.toSearchResultViewBlock?(model.shadingKey)
        }
    }
    
}



// MARK: FindBookHistoryCell
class FindBookHistoryCell: UICollectionViewCell {
    
    var disposeBag = DisposeBag()
    
    override func prepareForReuse() {
        super.prepareForReuse()
        self.disposeBag = DisposeBag()
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
    }
    
    required init?(coder: NSCoder) {
        super.init(coder: coder)
        self.viewLayout()
    }
    
    func viewLayout() {
        let backgroundView = UIView()
        backgroundView.backgroundColor = .clear
        backgroundView.cornerRadius = 16
        self.backgroundView = backgroundView
        
        self.addSubview(titleButton)
        self.titleButton.snp.makeConstraints { (maker) in
            maker.top.bottom.equalToSuperview()
            maker.leading.equalToSuperview().offset(12)
            maker.trailing.equalToSuperview().offset(-12)
        }
    }
    
    class func calculateCellSize(itemTitle: String) -> CGSize {
        let height: CGFloat = 32
        let width = NSString(string: itemTitle).boundingRect(with: CGSize(width: CGFloat.greatestFiniteMagnitude, height: 22),
                                                             options: [.usesFontLeading, .usesLineFragmentOrigin],
                                                             attributes: [.font: UIFont.sRegular14],
                                                             context: nil).width
        return CGSize(width: min(QWidthScreen - 32, max(32, width + 25 + 10)), height: height)
    }
    
    lazy var titleButton = UIButton().then { (button) in
        button.backgroundColor = .clear
        button.setTitleColor(.x7A7A7A, for: .normal)
        button.titleLabel?.font = .xRegular(14.fit)
        button.titleLabel?.lineBreakMode = .byTruncatingTail
        button.isUserInteractionEnabled = false
        button.contentVerticalAlignment = .center
        button.contentHorizontalAlignment = .center
    }
    
}


class FindBookMainViewInputView: UIView {
    override init(frame: CGRect) {
        super.init(frame: frame)
        
        self.backgroundColor = .white
        self.layer.cornerRadius = 8
        self.layer.shadowColor = UIColor.black.cgColor
        self.layer.shadowRadius = 16
        self.layer.shadowOpacity = 0.1
        self.layer.shadowOffset = CGSizeMake(0, 2)
        self.layer.borderWidth = 0.5
        self.layer.borderColor = UIColor.adapterColor("#E6E6E6").cgColor
        
        
        searchIcon.image = R.image.findBook_icon_search()
        searchIcon.contentMode = .center
        self.addSubview(searchIcon)
        searchIcon.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 20, height: 20))
            make.centerY.equalToSuperview()
            make.left.equalToSuperview().offset(12)
        }
       
        placeLbl.text = "你想在这家店内找哪本书？"
        placeLbl.textColor = .adapterColor("#7A7A7A")
        placeLbl.font = .xMedium(18)
        
        self.addSubview(placeLbl)
        placeLbl.snp.makeConstraints { make in
            make.centerY.equalToSuperview()
            make.left.equalToSuperview().offset(40)
        }
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    var searchIcon = UIImageView()
    var placeLbl = UILabel()
}

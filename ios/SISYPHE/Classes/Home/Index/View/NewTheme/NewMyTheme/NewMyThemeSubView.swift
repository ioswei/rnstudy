//
//  NewMyThemeSubView.swift
//  SISYPHE
//
//  Created by sy.best on 2023/5/18.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import class RxSwift.MainScheduler
import class RxSwift.Observable
import typealias RxSwift.RxTimeInterval
import class RxSwift.DisposeBag
import protocol RxSwift.ReactiveCompatible
import enum SiSYPHEBase.PFFont
import let SiSYPHEBase.QiPhoneX
import typealias SiSYPHEBase.Function
import let SiSYPHEBase.QWidthScreen

import UIKit
import MJRefresh

let kThemeBackColorArray = ["#F2E7E6","#EDEADF","#E1EBEE","#E9F1E4","#E2E1F0","#F1F1F1"] // 6个颜色依次获取
/// 主题Cell类型
enum NewMyThemeSubViewType {
    /// 我的订阅主题类型
    case myThemeType
    /// 浏览历史类型
    case viewHistoryType
}

/// 我的主题--我的订阅/浏览历史
class NewMyThemeSubView: UIView {
    
    var viewModel = NewThemeViewModel()
    
    // MARK: - Custom Functions
    func loadDatas(list: [NewThemeSubscribeModel]) {
        self.listDatas = list
        ///防止数量过少，下拉刷新 出现加载更多的loading - 我的加分也逻辑调整
//        if list.count < 20 {
//            self.viewModel.refreshStatus.accept(.noMoreData)
//        } else {
//            if viewType == .myThemeType {
//                self.viewModel.refreshStatus.accept(.endHeaderRefresh)
//            }
//        }
        self.collectionView.reloadData()
        
        if SiSYPHEAuth.isSignIn {
            self.contentEmptyView.isHidden = !list.isEmpty
        }
    }
    
    func updateLoginStatus() {
        self.notLoginView.isHidden = true
        self.contentEmptyView.isHidden = true
        if SiSYPHEAuth.isSignIn {
            // 已登录
            QLoadActivity.share.loading()
        } else {
            // 未登录
            self.notLoginView.isHidden = false
            
            // 去登录
            self.notloginBtn.rx.tap().throttle(RxTimeInterval.milliseconds(1000), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { _ in
                QLink.linkLogin(0, from: self.si.getCurrentVC())
            }).disposed(by: self.rx.disposeBag)
        }
    }
    
    func setUI() {
        self.addSubviews([self.collectionView, self.notLoginView, self.contentEmptyView])
        
        self.collectionView.snp.makeConstraints { make in
            make.top.left.right.bottom.equalToSuperview()
        }
        
        self.notLoginView.snp.makeConstraints { make in
            make.edges.equalTo(0)
        }
        
        self.contentEmptyView.snp.makeConstraints { make in
            make.edges.equalTo(0)
        }
        
        self.updateLoginStatus()
    }
    
    //MARK: - 刷新控件
    func setupRefrsh() {
        collectionView.si.addPullToRefresh { [weak self] in
            //刷新
            guard let `self` = self else { return }
            self.viewModel.getMyThemeSubscribeList()
        }
        
        collectionView.si.addInfiniteScrolling { [weak self] in
            //上拉加载
            guard let `self` = self else { return }
            self.viewModel.getMyThemeSubscribeList(isMore: true)
        }
    }
    
    func bind() {
        
        self.viewModel.mySubscribeSubject.subscribe(onNext: { [weak self] list in
            guard let self = self else { return }
//            self.loadDatas(list: list)
            self.listDatas = list
            self.collectionView.reloadData()
            if SiSYPHEAuth.isSignIn {
                self.contentEmptyView.isHidden = !list.isEmpty
            }
        }).disposed(by: self.rx.disposeBag)
        
        self.viewModel.refreshStatus.asObservable().subscribe(
            onNext: { [weak self] (status) in
                guard let `self` = self else { return }
                switch status {
                case .endHeaderRefresh:
                    self.collectionView.si.closeLoading()
                    self.collectionView.si.closeLoading(false, false)
                    break
                case .endFooterRefresh:
                    self.collectionView.si.closeLoading()
                    break
                case .noMoreData:
                    self.collectionView.si.closeLoading(true, false)
                    break
                default:
                    break
                }
            }
        ).disposed(by: self.rx.disposeBag)
        
    }
    
    // MARK: - System Functions
    override init(frame: CGRect) {
        super.init(frame: frame)
        setUI()
        bind()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    // MARK: - Properties
    
    var didSelectedCellBlock: ((NewThemeSubscribeModel) -> Void)?
    
    var viewType: NewMyThemeSubViewType = .myThemeType {
        didSet {
            self.notloginTitle.text = (viewType == .myThemeType) ? "登录后可查看订阅的主题" : "登录后可查看我的浏览历史"
            self.contentEmptyTitle.text = (viewType == .myThemeType) ? "你还没有订阅任何主题" : "你最近还没有浏览过主题"
            if viewType == .myThemeType {
                setupRefrsh()
            }
            
        }
    }
    
    var listDatas = [NewThemeSubscribeModel]()
    
    lazy var collectionView: UICollectionView = {
        let layout = VerticalLeftAlignmentFlowLayout()
        layout.scrollDirection = .vertical
        layout.minimumLineSpacing = 8
        layout.minimumInteritemSpacing = 12
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.si.collectionViewDefault()
        collectionView.showsVerticalScrollIndicator = true
        collectionView.backgroundColor = .white
        collectionView.alwaysBounceVertical = true
        collectionView.contentInset = UIEdgeInsets(
            top: 10, left: 16, bottom: QiPhoneX ? 34 : 12, right: 16
        )
        collectionView.register(cellWithClass: NewMyThemePreviewCell.self)
        collectionView.register(supplementaryViewOfKind: UICollectionView.elementKindSectionFooter, withClass: NewMyThemeCollectionFooter.self)
        collectionView.dataSource = self
        collectionView.delegate = self
        return collectionView
    }()
    
    lazy var notLoginView = UIView().then {
        $0.backgroundColor = UIColor.white
        
        $0.addSubviews([self.notloginTitle, self.notloginBtn])
        self.notloginTitle.snp.makeConstraints { make in
            make.top.equalTo(210)
            make.centerX.equalToSuperview()
        }
        self.notloginBtn.snp.makeConstraints { make in
            make.top.equalTo(self.notloginTitle.snp.bottom).offset(8)
            make.centerX.equalToSuperview()
            make.width.equalTo(60)
        }
    }
    lazy var notloginTitle = UILabel().then {
        $0.font = UIFont.xRegular(14)
        $0.text = "登录后可查看我订阅的主题更新"
        $0.textColor = UIColor.x333333
    }
    
    lazy var notloginBtn = UIButton().then {
        $0.setTitle("去登录", for: .normal)
        $0.setTitleColor(UIColor.x046626, for: .normal)
        $0.titleLabel?.font = UIFont.xRegular(14)
    }
    
    
    lazy var contentEmptyView = UIView().then {
        $0.backgroundColor = UIColor.white
        
        let emptyImageView = UIImageView(image: R.image.new_theme_empty_icon())
        
        $0.addSubviews([emptyImageView, self.contentEmptyTitle, self.contentEmptyBtn])
        
        emptyImageView.snp.makeConstraints { make in
            make.width.height.equalTo(130)
            make.top.equalTo(160)
            make.centerX.equalToSuperview()
        }
        
        self.contentEmptyTitle.snp.makeConstraints { make in
            make.top.equalTo(emptyImageView.snp.bottom).offset(18)
            make.centerX.equalToSuperview()
        }
        self.contentEmptyBtn.snp.makeConstraints { make in
            make.top.equalTo(self.contentEmptyTitle.snp.bottom).offset(1)
            make.centerX.equalToSuperview()
            make.width.equalTo(60)
        }
    }
    lazy var contentEmptyTitle = UILabel().then {
        $0.font = UIFont.xRegular(14)
        $0.text = "你最近还没有浏览过主题"
        $0.textColor = UIColor.xBlack(0.25)
    }
    
    lazy var contentEmptyBtn = UIButton().then {
        $0.setTitle("去逛逛", for: .normal)
        $0.setTitleColor(UIColor.x046626, for: .normal)
        $0.titleLabel?.font = UIFont.xRegular(14)
    }
    
}

extension NewMyThemeSubView: UICollectionViewDataSource, UICollectionViewDelegateFlowLayout {
    func numberOfSections(in collectionView: UICollectionView) -> Int {
        return 1
    }
    
    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        return listDatas.count
    }
    
    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        let cell = collectionView.dequeueReusableCell(withClass: NewMyThemePreviewCell.self, for: indexPath)
        cell.config(model: listDatas[indexPath.item])
        cell.mainView.backgroundColor = UIColor.adapterColor(kThemeBackColorArray[indexPath.row%6])
        return cell
    }
    
    func collectionView(_ collectionView: UICollectionView,
                        layout collectionViewLayout: UICollectionViewLayout,
                        sizeForItemAt indexPath: IndexPath) -> CGSize {
        return NewMyThemePreviewCell.cellSize()
    }
    
    func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        let model = listDatas[indexPath.item]
        if viewType == .myThemeType && model.updateCount != 0 {
            //我的订阅主题，点击移除更新数量
            model.updateCount = 0
            let cell = collectionView.cellForItem(at: indexPath) as? NewMyThemePreviewCell
            cell?.updateNewCount(count: 0)
        }
        self.didSelectedCellBlock?(model)
    }
    
    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, referenceSizeForFooterInSection section: Int) -> CGSize {
        return CGSize(width: QWidthScreen, height: 50)
    }
    
    func collectionView(_ collectionView: UICollectionView, viewForSupplementaryElementOfKind kind: String, at indexPath: IndexPath) -> UICollectionReusableView {
        if kind == UICollectionView.elementKindSectionFooter {
            let footer = collectionView.dequeueReusableSupplementaryView(ofKind: kind, withClass: NewMyThemeCollectionFooter.self, for: indexPath)
            if viewModel.refreshStatus.value == .noMoreData || viewType == .viewHistoryType {
                footer.tipLabel.isHidden = false
            } else {
                footer.tipLabel.isHidden = true
            }
            return footer
        }
        return UICollectionReusableView()
    }
    
}


class NewMyThemeCollectionFooter :UICollectionReusableView {
    var disposeBag = DisposeBag()

    lazy var tipLabel = UILabel().then { (label) in
        label.text = "- 到底了 -"
        label.textColor = .x7A7A7A
        label.font = PFFont.pingFangSCRegular.of(size: 12)
        label.textAlignment = .center
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.addSubviews([tipLabel])
        
        tipLabel.snp.makeConstraints { maker in
            maker.edges.equalTo(UIEdgeInsets(top: 0, left: 0, bottom: 0, right: 0))
        }

    }

    override func prepareForReuse() {
        super.prepareForReuse()
        self.disposeBag = DisposeBag()
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}

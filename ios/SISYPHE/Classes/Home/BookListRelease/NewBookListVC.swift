//
//  NewBookListVC.swift
//  SISYPHE
//
//  Created by blank on 2023/3/23.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QHeightBottom
import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QWidthScreen
import let SiSYPHEBase.kMargin
import SiSYPHEUrlRoutes

import UIKit
import IQKeyboardManagerSwift


class NewBookListVC: SBaseViewController {

    override func viewDidLoad() {
        super.viewDidLoad()
        setUpUI()
        bind()
        // Do any additional setup after loading the view.
    }
    
    private func setUpUI() {
        self.customTitle = "阅读动态"
        self.view.backgroundColor = .white
        
        customNavBarView.addSubview(publishBtn)
        publishBtn.snp.makeConstraints { make in
            make.right.equalToSuperview().offset(-16)
            make.centerY.equalTo(customNavBarView.titleLabel)
            make.width.equalTo(60)
            make.height.equalTo(32.fit)
        }
        
        self.view.addSubview(scrollView)
        scrollView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets(top: NavBarHeight, left: 0, bottom: 0, right: 0))
        }
        
        self.scrollView.addSubview(self.headerView)
        self.scrollView.addSubview(self.collectionView)
        self.scrollView.addSubview(self.footerView)
        
        headerView.snp.makeConstraints { make in
            make.top.left.right.equalToSuperview()
            make.width.equalTo(self.view)
        }
        
        collectionView.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.top.equalTo(self.headerView.snp.bottom)
            make.height.equalTo(0)
        }
        
        footerView.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.bottom.equalTo(-kMargin)
            make.top.equalTo(self.collectionView.snp.bottom)
        }
//        self.view.addSubview(collectionView)
//        collectionView.snp.makeConstraints { make in
//            make.edges.equalTo(UIEdgeInsets(top: NavBarHeight, left: 0, bottom: 0, right: 0))
//        }
        
        self.view.addSubview(previewBtn)
        previewBtn.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 108, height: 32).fit)
            make.centerX.equalTo(self.view)
            make.bottom.equalTo(-QHeightBottom - 50)
        }
        
    }
    
    override func viewWillAppear(_ animated: Bool) {
        super.viewWillAppear(animated)
        IQKeyboardManager.shared.enable = false
    }
    
    override func viewDidDisappear(_ animated: Bool) {
        super.viewDidDisappear(animated)
        IQKeyboardManager.shared.enable = true
    }
    
    private func bind() {
        
        self.viewModel.saveSuccObject.subscribe(onNext: { [weak self] (reviewId) in
            guard let self = self else { return }

            routeToURL(SiSYPHEURLPathMap.routeReadBookExtract.rawValue, ["categoryId": reviewId as? String ?? "", "refType": CommentRefType.bookList.rawValue, "commentSourceFrom": "动态发布器"])
//
//            
//            let vc = ReviewDetailVC()
//            vc.firstSourcePage_Evar = "动态发布器"
//            vc.refTuple = (reviewId as? String ?? "", CommentRefType.bookList.rawValue)
//            QLink.link(vc)
//            
            guard var viewControllers = self.si.getCurrentVC()?.navigationController?.viewControllers ,let index = viewControllers.firstIndex(of: self) else { return }
            viewControllers.remove(at: index)
            self.navigationController?.viewControllers = viewControllers
            QLoadActivity.share.dismiss()
        }).disposed(by: self.rx.disposeBag)
        
        self.viewModel.saveErrorObject.subscribe(onNext: { (_) in
            QLoadActivity.share.dismiss()
        }).disposed(by: self.rx.disposeBag)
        
    }
    
    private func deletBook(indexPath: IndexPath) {
        if indexPath.row+1 > self.viewModel.bookArray.count {
            return
        }
        var bookName = ""
        if let model = self.viewModel.bookArray[indexPath.row] as? GoodsResultModel {
            bookName = model.appShowName
        } else {
            bookName = (self.viewModel.bookArray[indexPath.row] as? NewBookListModel ?? NewBookListModel()).title
        }
        let alertController = CommonAlertView(title: "是否从书单中删除《\(bookName)》",
                                              message: nil)
        let cancelAction = CommonAlertAction(title: "取消", type: .cancel)
        let confirmAction = CommonAlertAction(title: "删除", handler: {[weak self] in
            self?.viewModel.bookArray.remove(at: indexPath.row)
            if self?.viewModel.bookArray.count == 0 {
                self?.previewBtn.isHidden = true
            }
            self?.updateUI(scrollToItem: false)
        })
        alertController.actions = [cancelAction, confirmAction]
        alertController.show()
    }
    
    private func addBook(book: AnyObject) {
        if !self.hasBook(book: book) {
            self.previewBtn.isHidden = false
            self.viewModel.bookArray.append(book)
            self.updateUI(scrollToItem: true)
        }
    }
    
    private func hasBook(book: Any) -> Bool {
        var has = false
        self.viewModel.bookArray.forEach { itme in
            if let itme = itme as? GoodsResultModel {
                if let model = book as? GoodsResultModel {
                    if itme.spuCode == model.spuCode  {
                        has = true
                    }
                }
            } else if let itme = itme as? NewBookListModel {
                if let model = book as? NewBookListModel {
                    if itme.title == model.title  {
                        has = true
                    }
                }
            }
        }
        if has {
            QToast(message: "你已经添加了这本书，无法重复添加")
        }
        return has
    }
    
    /// 查看海报
    private func showPoster() {
        let view = NewBookPreviewView(frame: .zero)
        view.imageArray = self.viewModel.bookArray
        view.imgaeBlock = { [weak self] (image) in
            if let image = image {
                self?.popBooksPosterPopView.image = image
                self?.popBooksPosterPopView.show()
            } else {
                QToast(message: "生成海报失败")
            }
        }
    }
    
    /// 选择图书
    private func showSelectPopView() {
        self.si.getCurrentVC()?.view.endEditing(true)
        let searchView = UGCSearchView(frame: .zero)
        searchView.showType = UGCSearchShowType.newBookList
        searchView.resultClosure = { [weak self] (model) in  // GoodsResultModel
            guard let self = self else { return }
            self.addBook(book: model)
        }
        
        searchView.addBookSaveBlcok = { [weak self] (image, text) in
            guard let self = self else { return }
            let model = NewBookListModel()
            model.image = image
            model.title = text
            self.addBook(book: model)
        }
        searchView.dismissCompeteBlock = {
            IQKeyboardManager.shared.enable = false
        }
        searchView.show()

        IQKeyboardManager.shared.enable = true
    }
    
    /// cell移动
    /// - Parameter recognizer:UILongPressGestureRecognizer
    @objc func longPressGestureClick(recognizer: UILongPressGestureRecognizer) {
        if self.viewModel.bookArray.count == 1 {
            return
        }
        switch(recognizer.state) {
        case .began:
            guard let selectedIndexPath = self.collectionView.indexPathForItem(at: recognizer.location(in: self.collectionView)) else { break }
            collectionView.beginInteractiveMovementForItem(at: selectedIndexPath)
            break
        case .changed:
            guard let recognizerView = recognizer.view else { return }
            collectionView.updateInteractiveMovementTargetPosition(CGPoint(x: self.view.centerX, y: recognizer.location(in: recognizerView).y))
            break
        case .ended:
            collectionView.endInteractiveMovement()
            break
        default:
            collectionView.cancelInteractiveMovement()
            break
        }
    }
    
    /// 刷新发布按钮状态
    private func updateUI(scrollToItem: Bool) {
        if self.viewModel.bookArray.count > 0 {
            self.publishBtn.isEnabled = true
        } else {
            self.publishBtn.isEnabled = false
        }
        self.footerView.count = self.viewModel.bookArray.count
        self.collectionView.snp.updateConstraints { make in
            make.height.equalTo(CGFloat(self.viewModel.bookArray.count)*(NewBookListBookCell.height+13.0))
        }
        
        self.footerView.isHidden = self.viewModel.bookArray.count < 10 ? false : true
        
        footerView.snp.remakeConstraints { make in
            make.left.right.equalToSuperview()
            make.bottom.equalTo(-kMargin)
            make.top.equalTo(self.collectionView.snp.bottom)
            if footerView.isHidden {
                make.height.equalTo(0)
            }
        }
        
        self.view.layoutIfNeeded()
        self.collectionView.reloadData()
        if scrollToItem {
            self.collectionView.scrollToItem(at: IndexPath(row: self.viewModel.bookArray.count - 1, section: 0), at: .centeredVertically, animated: false)
            if self.footerView.bottom + kMargin > QHeightScreen - NavBarHeight {
                self.scrollView.contentOffset = CGPoint(x: 0, y: self.footerView.bottom + kMargin - (QHeightScreen - NavBarHeight))
            }
        }
    }
    
    // MARK: - lazy

    private lazy var scrollView: UIScrollView = {
        let view = UIScrollView()
        view.backgroundColor = .white
        return view
    }()
    
    private lazy var headerView: NewBookListEditHeaderView = {
        let header = NewBookListEditHeaderView(frame: .zero)
        header.contentString = self.viewModel.contentStirng
        header.editChangeEndBlock = {[weak self] (string) in
            self?.viewModel.contentStirng = string as? String ?? ""
        }
        return header
    }()
    
    private lazy var footerView: NewBookListAddFooterView = {
        let footer = NewBookListAddFooterView(frame: .zero)
        footer.count = self.viewModel.bookArray.count
        footer.selectBookBlock = {[weak self] in
            self?.showSelectPopView()
        }
        return footer
    }()
    
    private lazy var collectionView: UICollectionView = {
        let layout = UICollectionViewFlowLayout()
        layout.scrollDirection = .vertical
        layout.sectionInset = UIEdgeInsets(top: 0, left: kMargin, bottom: 0, right: kMargin)
        layout.minimumInteritemSpacing = 13

        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.backgroundColor = .white
        collectionView.register(cellWithClass: NewBookListBookCell.self)
        collectionView.dataSource = self
        collectionView.delegate = self
        collectionView.showsHorizontalScrollIndicator = false
        collectionView.isScrollEnabled = false
        let longPressGestureRecognizer = UILongPressGestureRecognizer(target: self, action: #selector(longPressGestureClick(recognizer:)))
        longPressGestureRecognizer.minimumPressDuration = 0.5
        collectionView.addGestureRecognizer(longPressGestureRecognizer)
        return collectionView
    }()

    private lazy var publishBtn: UIButton = {
        let btn = UIButton()
        btn.si.backgroundColor(.x046626, for: .normal)
        btn.si.backgroundColor(.adapterColor("#81B292"), for: .disabled)
        btn.setTitle("发布", for: .normal)
        btn.titleLabel?.font = .xRegular(14)
        btn.layer.cornerRadius = 2
        btn.layer.masksToBounds = true
        btn.rx.tap.subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            QLoadActivity.share.loading()
            self.view.endEditing(true)
            let view = NewBookPreviewView(frame: .zero)
            view.imageArray = self.viewModel.bookArray
            view.imgaeBlock = { [weak self] (image) in
                if let image = image {
                    self?.viewModel.posterImage = image
                    self?.viewModel.save()
                } else {
                    QToast(message: "生成海报失败")
                    QLoadActivity.share.dismiss()
                }
            }
        }).disposed(by: self.rx.disposeBag)
        btn.isEnabled = false
        return btn
    }()

    private lazy var previewBtn: UIButton = {
        let btn = UIButton()
        btn.isHidden = true
        btn.setTitle("预览海报封面", for: .normal)
        btn.backgroundColor = .white
        btn.titleLabel?.font = .xMedium(12)
        btn.layer.cornerRadius = 16.fit
        btn.layer.borderColor = UIColor.adapterColor("#046626").cgColor
        btn.layer.masksToBounds = true
        btn.layer.borderWidth = 0.5
        btn.setTitleColor(.x046626, for: .normal)
        btn.rx.tap.subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            self.showPoster()
        }).disposed(by: self.rx.disposeBag)
        btn.si.addShadowRoundCorner(corner: 16.fit)
        return btn
    }()

    private lazy var popBooksPosterPopView:BooksPosterPopView = {
        let view = BooksPosterPopView(frame: .zero)
        return view
    }()
    
    private lazy var viewModel: NewBookListViewModel = {
        let viewModel = NewBookListViewModel()
        return viewModel
    }()

    private lazy var headerHeight:CGFloat =  NewBookListEditHeaderView.defaultHeight

}

extension NewBookListVC: UICollectionViewDataSource, UICollectionViewDelegateFlowLayout {
    
    func numberOfSections(in collectionView: UICollectionView) -> Int {
        return 1
    }
    
    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        return self.viewModel.bookArray.count
    }

    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, sizeForItemAt indexPath: IndexPath) -> CGSize {
        return CGSize(width: QWidthScreen - kMargin*2, height: NewBookListBookCell.height)
    }
    
    
    func collectionView(_ collectionView: UICollectionView,
                        layout collectionViewLayout: UICollectionViewLayout,
                        referenceSizeForHeaderInSection section: Int) -> CGSize {
        return CGSize(width: QWidthScreen, height: self.headerHeight)
    }

    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        let cell = collectionView.dequeueReusableCell(withClass: NewBookListBookCell.self, for: indexPath)
        if (self.viewModel.bookArray[indexPath.row] as? GoodsResultModel) != nil {
            cell.goodsModel = self.viewModel.bookArray[indexPath.row] as? GoodsResultModel ?? GoodsResultModel()
        } else {
            cell.newBookModel = self.viewModel.bookArray[indexPath.row] as? NewBookListModel ?? NewBookListModel()
        }
        cell.deleteBlcok = {[weak self] (cell) in
            if let indexPath = collectionView.indexPath(for: cell) {
                self?.deletBook(indexPath: indexPath)
            }
        }
        cell.isShowMove =  self.viewModel.bookArray.count == 1 ? false : true

        return cell
    }

    func collectionView(_ collectionView: UICollectionView, canEditItemAt indexPath: IndexPath) -> Bool {
        return true
    }
    
    func collectionView(_ collectionView: UICollectionView, moveItemAt sourceIndexPath: IndexPath, to destinationIndexPath: IndexPath) {
        let model = self.viewModel.bookArray[sourceIndexPath.row]
        self.viewModel.bookArray.remove(at: sourceIndexPath.row)
        self.viewModel.bookArray.insert(model, at: destinationIndexPath.row)
    }
    
    func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        
        
    }
    
}


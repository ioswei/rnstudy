//
//  SIWSStronglyGoodsInfoRecCell.swift
//  SISYPHE
//
//  Created by yh on 2025/4/10.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.

import protocol SiSYPHEBase.BaseCellDelegate
import class SiSYPHEBase.BaseCollectionCell
import class SiSYPHEBase.BaseCell
import let SiSYPHEBase.QWidthScreen
import SiSYPHEUIKit
import SiSYPHEUrlRoutes
import UIKit

protocol SIWSStronglyGoodsInfoRecCelllDelegate: BaseCellDelegate {
    
    func didSelect(_ model: SIWSGoodsListModel)
}
    

class SIWSStronglyGoodsInfoRecCell: BaseCell {
//    class func cellHeight(_ spuType: Int) -> CGFloat {
//        return ceil(UIFont.font_title_04_500().slineHeight + UIFont.font_label_02_400().slineHeight + SpacingMacro.spacing_s * 4 + SpacingMacro.spacing_xxxs) + SIWSStronglyGoodsInfoRecBookCell.cellSize(spuType).height
//    }
    
    weak var baseDelegate: SIWSStronglyGoodsInfoRecCelllDelegate? {
        delegate as? SIWSStronglyGoodsInfoRecCelllDelegate
    }
    
    private lazy var titleLabel: SILabel = {
        let label = SILabel.siLabel(.font_title_04_500(), textColor: .color_text_icon_black_1, text: "相关推荐")
        return label
    }()
    
    private lazy var layout: HomePageFlowLayout = {
        let layout = HomePageFlowLayout()
        layout.scrollPageWidth = SIWSStronglyGoodsInfoRecBookCell.cellSize(1).width * 3 + SpacingMacro.spacing_s * 3
        layout.scrollDirection = .horizontal
        layout.minimumInteritemSpacing = SpacingMacro.spacing_s
        layout.minimumLineSpacing = SpacingMacro.spacing_s
        layout.sectionInset = UIEdgeInsets(top: 0, left: SpacingMacro.spacing_s, bottom: 0, right: SpacingMacro.spacing_s)
        layout.itemSize = SIWSStronglyGoodsInfoRecBookCell.cellSize(1)
        return layout
    }()
    
    private lazy var collectionView: UICollectionView = {
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.backgroundColor = .white
        collectionView.showsHorizontalScrollIndicator = false
        collectionView.register(cellWithClass: SIWSStronglyGoodsInfoRecBookCell.self)
        collectionView.dataSource = self
        collectionView.delegate = self
        return collectionView
    }()
    
    private lazy var containerView: UIView = {
        let view = UIView()
        view.backgroundColor = .white
        return view
    }()
    
    override var model: Any? {
        didSet {
            if let model =  model as? [SIWSGoodsListModel] {
                list = model
                collectionView.reloadData()
            }
        }
    }
    
    private var list: [SIWSGoodsListModel]  = []
    
    var spuType: Int = 0 {
        didSet {
            if oldValue != spuType {
                layout.itemSize = SIWSStronglyGoodsInfoRecBookCell.cellSize(spuType)
                collectionView.snp.updateConstraints { make in
                    make.height.equalTo(SIWSStronglyGoodsInfoRecBookCell.cellSize(spuType).height)
                }
            }
        }
    }
    
    override func viewLayout() {
        super.viewLayout()
        containerView.cornerRadius = .radius_m
        contentView.addSubview(containerView)
        
        containerView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets(top: SpacingMacro.spacing_s,
                                            left: SpacingMacro.spacing_s,
                                            bottom: 0,
                                            right: SpacingMacro.spacing_s))
        }
        
        containerView.addSubviews([titleLabel,
                                   collectionView])
        titleLabel.snp.makeConstraints { make in
            make.left.top.equalTo(SpacingMacro.spacing_s)
        }
        collectionView.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.bottom.equalTo(-SpacingMacro.spacing_s)
            make.top.equalTo(titleLabel.snp.bottom).offset(SpacingMacro.spacing_s)
            make.height.equalTo(SIWSStronglyGoodsInfoRecBookCell.cellSize(1).height)
        }
    }
}

extension SIWSStronglyGoodsInfoRecCell: UICollectionViewDataSource, UICollectionViewDelegate {
    public func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        return list.count
    }
    
    public func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        let cell = collectionView.dequeueReusableCell(withClass: SIWSStronglyGoodsInfoRecBookCell.self, for: indexPath)
        cell.showSpuType = spuType
        cell.model = list[indexPath.row]
        return cell
    }
    
    public func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        guard let model = list[safe: indexPath.row] else { return }
        self.baseDelegate?.didSelect(model)
    }
}
class SIWSStronglyGoodsInfoRecBookCell: BaseCollectionCell {
    /// 商品宽度
    static let goodsWidth = ceil(100.sfit)
    
    /// 商品高度
    static let goodsHeight = ceil(SIWSStronglyGoodsInfoRecBookCell.goodsWidth * SIImageType.book.ration)
    
    let guideView = LongPressGuideView()
    
    override func prepareForReuse() {
        guideView.hide()
    }
    
    @discardableResult
    func showGuideIfNeeded() -> Bool {
        guideView.showIfNeeded()
    }
    
    var showSpuType: Int = 1 {
        didSet {
            updateLayout()
        }
    }
    
    override var model: Any? {
        didSet {
            if let model = model as? SIWSGoodsListModel {
                bookNameLabel.text = model.title
                bookImageView.si.loadGoodsImagePath(path: model.appImageUrl.resizeImage(SIWSStronglyGoodsInfoRecBookCell.goodsWidth, 60, 1.5), type: showSpuType == 3 ? .cultural : .book)
            } else if let model = model as? SimilarBook {
                bookNameLabel.text = model.name
                bookImageView.image = SIImageType.book.placeholderImage
                bookImageView.contentMode = .scaleAspectFill
                let urlString = model.coverURL?.absoluteString ?? ""
                bookImageView.si.loadGoodsImagePath(path: urlString.resizeImage(SIWSStronglyGoodsInfoRecBookCell.goodsWidth, 60, 1.5), type: showSpuType == 3 ? .cultural : .book)
            }
        }
    }
    
    override func viewLayout() {
        contentView.addSubviews([bookBgView, bookNameLabel])
        
        bookBgView.addSubview(bookImageView)
        bookBgView.enableFindSimilarBooksGesture(self)
        
        bookBgView.snp.makeConstraints { make in
            make.top.left.right.equalToSuperview()
            make.height.equalTo(SIWSStronglyGoodsInfoRecBookCell.goodsHeight)
        }
        
        bookImageView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        
        bookNameLabel.snp.makeConstraints { make in
            make.top.equalTo(bookImageView.snp.bottom).offset(SpacingMacro.spacing_xs)
            make.left.right.equalToSuperview()
            make.height.equalTo(UIFont.font_title_serif_04_600().lineHeight)
        }
        
        addSubview(guideView)
        guideView.snp.makeConstraints { make in
            make.left.equalToSuperview()
            make.top.equalToSuperview()
            make.width.equalTo(218.sfit)
            make.bottom.equalToSuperview()
        }
        guideView.longPressHandler = { [weak self] in
            self?.bookBgView.findSimilarBooks(self!)
        }
    }
    
    private func updateLayout() {
        if showSpuType == 3 {
            bookBgView.snp.updateConstraints { make in
                make.height.equalTo(ceil(SIWSStronglyGoodsInfoRecBookCell.goodsWidth * SIImageType.cultural.ration))
            }
        } else {
            bookBgView.snp.updateConstraints { make in
                make.height.equalTo(SIWSStronglyGoodsInfoRecBookCell.goodsHeight)
            }
        }
    }
    
    class func cellSize(_ spuType: Int) -> CGSize {
        let contentHeight = UIFont.font_title_serif_04_600().lineHeight
        if spuType == 3 {
            return CGSize(width: SIWSStronglyGoodsInfoRecBookCell.goodsWidth, height: SIWSStronglyGoodsInfoRecBookCell.goodsWidth + ceil(SpacingMacro.spacing_xs) + ceil(contentHeight))
        } else {
            return CGSize(width: SIWSStronglyGoodsInfoRecBookCell.goodsWidth, height: SIWSStronglyGoodsInfoRecBookCell.goodsHeight + ceil(SpacingMacro.spacing_xs) + ceil(contentHeight))
        }
    }
    
    // MARK: - Lazy
    
    private lazy var bookImageView = SIImageView(imageType: .book).then { view in
        view.clipsToBounds = true
        view.contentMode = .scaleAspectFill
        view.si.boderColor(.color_line_gray_2, boderWidth: 1)
    }
    
    private lazy var bookBgView = UIView().then { view in
        view.backgroundColor = .white
    }
    
    private let bookNameLabel = SILabel.siContentVerticalLabel(.font_title_serif_04_600(), textColor: .color_text_icon_black_1, text: "风来自你的方向")
}

extension SIWSStronglyGoodsInfoRecBookCell: FindSimilarBooksProvider {
    var coverURL: URL? {
        if let model = model as? SIWSGoodsListModel {
            return model.appImageUrl.resizeImage(SIWSStronglyGoodsInfoRecBookCell.goodsWidth, 60, 1.5).url
        } else if let model = model as? SimilarBook {
            return model.coverURL
        }
        return nil
    }
    
    var name: String {
        if let model = model as? SIWSGoodsListModel {
            return model.title
        } else if let model = model as? SimilarBook {
            return model.name
        }
        return ""
    }
    
    var spuCode: String {
        if let model = model as? SIWSGoodsListModel {
            return model.spuCode
        } else if let model = model as? SimilarBook {
            return model.spuCode
        }
        return ""
    }
    
    var spuType: Int {
        if let model = model as? SIWSGoodsListModel {
            return model.spuType
        } else if model is SimilarBook {
            return 1
        }
        return 0
    }
    
    var bookViews: [UIView] {
        [
            bookBgView,
        ]
    }
}

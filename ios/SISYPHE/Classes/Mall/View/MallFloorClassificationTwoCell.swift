//
//  MallFloorClassificationTwoCell.swift
//  SISYPHE
//
//  Created by blank on 2023/11/13.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//
import protocol RxSwift.ReactiveCompatible
import class SiSYPHEBase.BaseCell
import let SiSYPHEBase.QWidthScreen
import UIKit

/// 分类楼层、有banner、有两级标题 样式二
class MallFloorClassificationTwoCell: MallFloorClassificationBaseCell {
    static let bannerWidth: CGFloat = QWidthScreen - 2 * MallEdgeSpacing
    static let bannerHeight: CGFloat = 80.0 / 355.0 * MallFloorClassificationTwoCell.bannerWidth
    /// 除开滚动视图高度和顶部底部间距高度
    static let otherHeight: CGFloat = 16 + ceil(24.fit) + 16 + ceil(16.fit) + MallFloorClassificationTwoCell.bannerHeight + 12 + ceil(21.fit) + 14 + 12
    
    /// 加载更多
    var jumpMoreClosure: (() -> Void)? {
        didSet {
            categoryListView.jumpMoreClosure = jumpMoreClosure
        }
    }
    
    /// 重置了type 刷新
    var resetDataClosure: ((MallCategoryFloorModel) -> Void)?
    
    /// banner点击
    var bannerClosure: ((CategoryFloorStyleConfigBanerModel, Int) -> Void)?
    
    class func getCellHeight(_ model: MallCategoryFloorModel) -> CGFloat {
        var height = MallFloorClassificationTwoCell.otherHeight + MallFloorClassificationListScrollViewView.getAllHeight(type: model.type)
        if model.categoryFloorStyleConfig.padding == .PADDING_BOTTOM || model.categoryFloorStyleConfig.padding == .PADDING_TOP {
            height = height + 6.0
        } else if model.categoryFloorStyleConfig.padding == .PADDING_TOP_BOTTOM {
            height = height + 12.0
        }
        return height
    }
    
    var dataModel: MallCategoryFloorModel = MallCategoryFloorModel() {
        didSet {
            let categoryConfig = dataModel.categoryFloorStyleConfig
            if categoryConfig.bgStyle == .BG_IMG {
                bgImaegView.si.loadImagePath(path: categoryConfig.bgStyleImg.resizeImage(QWidthScreen))
                bgImaegView.backgroundColor = .clear
            } else {
                bgImaegView.image = nil
                bgImaegView.backgroundColor = .adapterColor(categoryConfig.bgStyleColor)
            }
            titleLabel.text = categoryConfig.name
            titleLabel.textColor = .adapterColor(categoryConfig.titleColor)
            explainLabel.text = categoryConfig.subName
            explainLabel.textColor = .adapterColor(categoryConfig.titleColor, 0.85)
            headerView.titleColor = .adapterColor(categoryConfig.titleColor)
            
            arowImaegView.image = UIImage(named: "mall_floor_classificationarow")?.si.imageWithTintColor(color: .adapterColor(categoryConfig.titleColor))
            
            categoryListView.floorModel = dataModel
            // 更新分割线布局
            topLineView.snp.remakeConstraints { make in
                make.left.right.top.equalToSuperview()
                make.height.equalTo((categoryConfig.padding == .NO_PADDING || categoryConfig.padding == .PADDING_BOTTOM) ? 0 : 6)
            }
            
            bottomLineView.snp.remakeConstraints { make in
                make.left.right.bottom.equalToSuperview()
                make.top.equalTo(categoryListView.snp.bottom).offset(12)
                make.height.equalTo((categoryConfig.padding == .NO_PADDING || categoryConfig.padding == .PADDING_TOP) ? 0 : 6)
            }
            layoutIfNeeded()
            // 设置tab数据和选中状态
            self.reloadTabData(array: dataModel.showTabs)
            // baner刷新
            bannerView1.si.loadImagePath(path: dataModel.categoryFloorStyleConfig.banner1?.bannerImg)
            bannerView2.si.loadImagePath(path: dataModel.categoryFloorStyleConfig.banner2?.bannerImg)
        }
    }
    
    override func awakeFromNib() {
        super.awakeFromNib()
        // Initialization code
    }
    
    override func setSelected(_ selected: Bool, animated: Bool) {
        super.setSelected(selected, animated: animated)
        
        // Configure the view for the selected state
    }
    
    override func viewLayout() {
        super.viewLayout()
        contentView.addSubviews([topLineView, bgImaegView, bannerView1, titleLabel, arowImaegView, bannerView2, explainLabel, headerView, categoryListView, bottomLineView])
        
        topLineView.snp.makeConstraints { make in
            make.left.right.top.equalToSuperview()
            make.height.equalTo(6)
        }
        
        bgImaegView.snp.makeConstraints { make in
            make.top.equalTo(topLineView.snp.bottom)
            make.bottom.equalTo(bottomLineView.snp.top)
            make.left.right.equalToSuperview()
        }
        
        titleLabel.snp.makeConstraints { make in
            make.top.equalTo(topLineView.snp.bottom).offset(16)
            make.left.equalTo(contentView.snp.left).offset(MallTitleEdgeSpacing)
            make.height.equalTo(ceil(24.fit))
        }
        
        arowImaegView.snp.makeConstraints { make in
            make.centerY.equalTo(titleLabel)
            make.left.equalTo(titleLabel.snp.right)
        }
        
        bannerView1.snp.makeConstraints { make in
            make.right.equalTo(-MallEdgeSpacing)
            make.size.equalTo(CGSize(width: 139.fit, height: 40.fit))
            make.top.equalTo(16)
        }
        
        explainLabel.snp.makeConstraints { make in
            make.top.equalTo(titleLabel.snp.bottom).offset(8)
            make.left.equalTo(titleLabel)
            make.height.equalTo(ceil(16.fit))
        }
        
        bannerView2.snp.makeConstraints { make in
            make.top.equalTo(explainLabel.snp.bottom).offset(8)
            make.left.equalTo(MallEdgeSpacing)
            make.right.equalTo(-MallEdgeSpacing)
            make.height.equalTo(Self.bannerHeight)
        }
        
        headerView.snp.makeConstraints { make in
            make.left.equalTo(MallTitleEdgeSpacing)
            make.right.equalTo(-MallTitleEdgeSpacing)
            make.top.equalTo(bannerView2.snp.bottom).offset(12)
            make.height.equalTo(21.fit)
        }
        
        categoryListView.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.top.equalTo(headerView.snp.bottom).offset(14)
        }
        
        bottomLineView.snp.makeConstraints { make in
            make.left.right.bottom.equalToSuperview()
            make.top.equalTo(categoryListView.snp.bottom).offset(12)
            make.height.equalTo(6)
        }
        
        headerView.selectTypeClosure = { [weak self] type in
            guard let self = self else { return }
            self.dataModel.selectTab = type
            self.dataModel.selectTabPage = 1
            self.resetDataClosure?(self.dataModel)
        }
        
        bannerView1.rx.tap().subscribe(onNext: { [weak self] in
            guard let self = self, let banner = self.dataModel.categoryFloorStyleConfig.banner1 else { return }
            self.bannerClosure?(banner, 0)
        }).disposed(by: rx.disposeBag)
        
        bannerView2.rx.tap().subscribe(onNext: { [weak self] in
            guard let self = self, let banner = self.dataModel.categoryFloorStyleConfig.banner2 else { return }
            self.bannerClosure?(banner, 1)
        }).disposed(by: rx.disposeBag)
    }
    
    func reloadTabData(array: [MallCategoryFloorTabType]?) {
        self.headerView.selectType = dataModel.selectTab
        if let showTabs = dataModel.showTabs {
            headerView.dataArray = showTabs
        } else {
            headerView.dataArray = [.ALL]
        }
    }
    
    /// 添加商品数据刷新
    func addProductsReloadTabData() {
        categoryListView.addDataReloadData()
    }
    
    lazy var explainLabel: UILabel = {
        let label = UILabel()
        label.font = .xRegular(12.fit)
        label.textColor = .xWhite(0.85)
        label.text = "给世界带来快乐和感动给世界带来给。"
        return label
    }()
    
    lazy var bannerView1: UIImageView = {
        let view = UIImageView()
        view.si.viewRadius(2)
        view.contentMode = .scaleAspectFill
        return view
    }()
    
    lazy var bannerView2: UIImageView = {
        let view = UIImageView()
        view.si.viewRadius(2)
        view.contentMode = .scaleAspectFill
        return view
    }()
    
    lazy var headerView: MallFloorClassificationHeaderView = {
        let view = MallFloorClassificationHeaderView()
        return view
    }()
    
    lazy var categoryListView: MallFloorClassificationListScrollViewView = {
        let view = MallFloorClassificationListScrollViewView()
        return view
    }()
}

class MallFloorClassificationHeaderView: UIScrollView {
    var selectTypeClosure: ((MallCategoryFloorTabType) -> Void)?
    var titleColor: UIColor = .xWhite(1.0)
    var selectButton: NoHighlightButton?
    var selectType: MallCategoryFloorTabType = .ALL
    var dataArray: [MallCategoryFloorTabType] = [] {
        didSet {
            viewLayout()
        }
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
    }
    
    required init?(coder: NSCoder) {
        super.init(coder: coder)
    }
    
    private func viewLayout() {
        removeSubviews()
        selectButton = nil
        var lastButton: NoHighlightButton?
        for (index, title) in dataArray.enumerated() {
            let button = NoHighlightButton()
            button.addTarget(self, action: #selector(menuButtonAction(button:)), for: .touchUpInside)
            button.setTitle(dataArray[index].showName, for: .normal)
            button.setTitleColor(titleColor.withAlphaComponent(0.7), for: .normal)
            button.setTitleColor(titleColor, for: .selected)
            button.backgroundColor = .clear
            button.tag = 100 + index
            button.isSelected = title == selectType ? true : false
            button.si.setEnlargeEdge(top: 12, bottom: 12, left: 12, right: 12)
            button.titleLabel?.font = title == selectType ? .xSemibold(15.fit) : .xMedium(13.fit)
            if title == selectType {
                selectButton = button
            }
            addSubview(button)
            button.snp.makeConstraints { make in
                if let lastButton = lastButton {
                    make.left.equalTo(lastButton.snp.right).offset(24)
                } else {
                    // 第一个
                    make.left.equalToSuperview()
                }
                if index == dataArray.count - 1 {
                    // 最后一个
                    make.right.equalToSuperview()
                }
                make.bottom.top.equalToSuperview()
                make.width.equalTo(32.fit)
                make.height.equalTo(21.fit)
            }
            lastButton = button
        }
    }
    
    // MARK: -  @objc func
    
    /// 分类按钮
    @objc func menuButtonAction(button: NoHighlightButton) {
        if button.isSelected {
            return
        }
        UIView.animate(withDuration: 0.3) {
            if let selectButton = self.selectButton {
                selectButton.titleLabel?.font = .xMedium(13.fit)
                selectButton.isSelected = false
            }
            button.titleLabel?.font = .xSemibold(15.fit)
            button.isSelected = true
        } completion: { _ in
            self.selectType = self.dataArray[button.tag - 100]
            self.selectButton = button
            self.selectTypeClosure?(self.selectType)
        }
    }
}

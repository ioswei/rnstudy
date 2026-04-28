//
//  SIWSAIRecoSheetView.swift
//  SISYPHE
//
//  Created by yh on 2025/5/8.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QWidthScreen
import func SiSYPHEBase.QSafeHeightBottom
import class SiSYPHEBase.BaseCollectionCell
import SiSYPHEUIKit

protocol SIWSAIRecoSheetViewDelegate: AnyObject {
    
    /// 关闭
    func close(_ hasBeenSelected: Bool)
    
    /// 已经选择
    func hasBeenSelected(_ tagCodeList: [String])
}

class SIWSAIRecoSheetView: SIActionSheetView {
    
    private lazy var collectionView: UICollectionView = {
        let layout = VerticalLeftAlignmentFlowLayout.init()
        layout.minimumLineSpacing = SpacingMacro.spacing_s
        layout.minimumInteritemSpacing = SpacingMacro.spacing_s
        layout.scrollDirection = .vertical
        layout.sectionInset = UIEdgeInsets(top: SpacingMacro.spacing_xs, left: 0, bottom: 0, right: 0)
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.backgroundColor = .white
        collectionView.delegate = self
        collectionView.dataSource = self
        collectionView.showsVerticalScrollIndicator = false
        collectionView.contentInset = UIEdgeInsets(top: 0, left: SpacingMacro.spacing_m, bottom: SpacingMacro.spacing_s, right: SpacingMacro.spacing_m)
        collectionView.register(cellWithClass: SIWSAIRecoSheetViewCell.self)
        collectionView.register(cellWithClass: SIWSAIRecoSheetChildCell.self)
        collectionView.register(supplementaryViewOfKind: UICollectionView.elementKindSectionHeader, withClass: SIWSAIRecoSheetViewHeaderView.self)
        collectionView.register(supplementaryViewOfKind: UICollectionView.elementKindSectionFooter, withClass: UICollectionReusableView.self)
        return collectionView
    }()
    
    private lazy var markLabel: UILabel = {
        let view = UILabel()
        view.text = "添加你的阅读喜好，AI推荐更准确哦"
        view.font = .font_label_02_400()
        view.textColor = .color_text_icon_black_3
        return view
    }()
    
    private lazy var lineView: UIView = {
        let view = UIView()
        view.backgroundColor = .color_line_gray_2
        return view
    }()
    
    private lazy var submiButton: SIBoxButton = {
        let sureButton = SIBoxButton(type: .solid, size: .L, block: true)
        sureButton.setTitle("保存", .normal)
//        sureButton.isEnabled = false
        sureButton.addTarget(self, action: #selector(submiButtonAction), for: .touchUpInside)
        return sureButton
    }()
    
    /// 骨架屏
    private lazy var skeletonView: SISkeletonView = {
        let view = SISkeletonView()
        return view
    }()
    
    public weak var delegate: SIWSAIRecoSheetViewDelegate?
    
    var dataArray: [SIWSAIRecoTagModel]?
    
    private var isOpen: Bool = false
    
    let viewModel = SIWSAIRecoSheetViewModel()
    
    /// 是否已经选择
    var hasBeenSelected = false

    override init(frame: CGRect) {
        super.init(frame: frame)
        isHandleBar = false
    }
    
    @MainActor required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    override func viewLayout() {
        super.viewLayout()
        contentHeight = QHeightScreen - 124.sfit
        
        let navigationBar = SITopNavigationView()
        navigationBar.backgroundColor = .white
        navigationBar.title = "偏好设置"
        
        let coloseButton = UIButton(type: .custom)
        coloseButton.setImage(SIKitIcon(.close_regular).si.imageWithTintColor(color: .color_text_icon_black_1), for: .normal)
        
        // 添加右侧按钮
        navigationBar.addRightButton(barButton: coloseButton) {[weak self] in
            guard let `self` = self else { return }
            self.dismiss()
        }
        
        contentView.addSubview(navigationBar)
        navigationBar.snp.makeConstraints { make in
            make.top.left.right.equalToSuperview()
            make.height.equalTo(SINavigationBar.height)
        }
        
        contentView.addSubview(markLabel)
        contentView.addSubview(collectionView)
        contentView.addSubview(submiButton)
        contentView.addSubview(lineView)
        contentView.addSubview(skeletonView)
        
        skeletonView.snp.makeConstraints { make in
            make.top.equalTo(navigationBar.snp.bottom)
            make.left.right.equalToSuperview()
        }
        
        markLabel.snp.makeConstraints { make in
            make.left.equalTo(SpacingMacro.spacing_m)
            make.top.equalTo(navigationBar.snp.bottom)
            make.height.equalTo(UIFont.font_label_02_400().slineHeight)
        }
        
        collectionView.snp.makeConstraints { make in
            make.top.equalTo(markLabel.snp.bottom)
            make.left.right.equalToSuperview()
        }
        
        lineView.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.height.equalTo(1)
            make.top.equalTo(collectionView.snp.bottom)
        }
        
        let bottom = QSafeHeightBottom() > 0 ? 21.sfit : 0
        submiButton.snp.makeConstraints { make in
            make.top.equalTo(lineView.snp.bottom).offset(SpacingMacro.spacing_xs)
            make.left.equalTo(SpacingMacro.spacing_m)
            make.right.equalTo(-SpacingMacro.spacing_m)
            make.height.equalTo(40.sfit)
            make.bottom.equalToSuperview().offset(-bottom - SpacingMacro.spacing_xs)
        }
    }

    override func dismissCompletion() {
        self.removeFromSuperview()
        self.delegate?.close(hasBeenSelected)
    }
    
    // MARK: bind
    
    override func bind() {
        super.bind()
        
        viewModel.hudSubject.subscribe(onNext: {[weak self] (action) in
            guard let self = self else { return }
            self.si.dismissHud()
        }).disposed(by: rx.disposeBag)
        
        viewModel.resultObject.subscribe(onNext: {[weak self] (action) in
            guard let self = self else { return }
            switch action {
            case .toast(let value):
                SIToast.makeToast(value , .failure, false, .window)
            case .refresh(let value):
                self.skeletonView.isHidden = true
                if let value = value as? [SIWSAIRecoTagModel] {
                    self.dataArray = value
                }
                self.collectionView.si.reloadData(.empty)
            case .lost:
                self.skeletonView.isHidden = true
                self.collectionView.si.reloadData(.lost)
            case .failed:
                self.skeletonView.isHidden = true
                self.collectionView.si.reloadData(.faild)
            case .next(let value):
                if let value = value as? [String] {
                    self.hasBeenSelected = true
                    self.delegate?.hasBeenSelected(value)
                    self.dismiss()
                }
            default:
                break
            }
        }, onError: nil, onCompleted: nil, onDisposed: nil).disposed(by: rx.disposeBag)
        
    }
    
    // MARK: Method
    
//    private func updateSubmitButtonEnabled() {
//        submiButton.isEnabled = getTagListSelect(dataArray)
//    }
    
    private func getTagListSelect(_ array: [SIWSAIRecoTagModel]) -> Bool {
        for section in array {
            let checkedChildren = section.children.filter { $0.checked }
            // 最少选中数不够，直接失败
            if checkedChildren.count < section.minSelectionCount {
                 SIToast.makeToast("你还未选择\(section.title)哦" , .warning, false, .window)
                return false
            }
            // 如果有子层级，又不满足递归条件，也失败
            if let grandChildren = checkedChildren.first?.children,
               !grandChildren.isEmpty,
               !getTagListSelect(grandChildren) {
                return false
            }
        }
        // 全部检查通过
        return true
    }
    
    @objc private func submiButtonAction() {
        guard let dataArray = dataArray else { return }
        if getTagListSelect(dataArray) == false {
            return
        }
        if !SiSYPHEAuth.isSignIn {
            QLink.linkLogin(from: self.si.getCurrentVC())
            return
        }
        let tagCodeList = viewModel.getTagCodeList(dataArray)
//        if viewModel.tagCodeList != nil && viewModel.tagCodeList == tagCodeList {
//            // 当前选中 并没有被修改
//            self.dismiss()
//            return
//        }
        self.si.addHud()
        viewModel.save(tagCodeList)
    }
}

extension SIWSAIRecoSheetView: UICollectionViewDelegateFlowLayout, UICollectionViewDataSource, UICollectionViewDelegate {
    
    func numberOfSections(in collectionView: UICollectionView) -> Int {
        return dataArray?.count ?? 0
    }
    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        guard let dataArray = dataArray else { return  0 }
        let model = dataArray[section]
        if model.children.filter({ $0.checked }).first?.children.count ?? 0 > 0 {
            return model.children.count + 1
        }
        return model.children.count
    }
    
    func collectionView(_ collectionView: UICollectionView,
                        cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        guard let dataArray = dataArray else {
            let cell = collectionView.dequeueReusableCell(withClass: SIWSAIRecoSheetViewCell.self, for: indexPath)
            return  cell
        }
        if let sectionModel = dataArray[safe: indexPath.section], indexPath.row == sectionModel.children.count {
            let cell = collectionView.dequeueReusableCell(withClass: SIWSAIRecoSheetChildCell.self, for: indexPath)
            cell.model = sectionModel.children.filter({ $0.checked }).first?.children
//            cell.selectBlock = {[weak self] in
//                self?.updateSubmitButtonEnabled()
//            }
            return cell
        }
        let cell = collectionView.dequeueReusableCell(withClass: SIWSAIRecoSheetViewCell.self, for: indexPath)
        cell.model = dataArray[safe: indexPath.section]?.children[safe: indexPath.row]
        return cell
    }
    
    func collectionView(_ collectionView: UICollectionView,
                        layout collectionViewLayout: UICollectionViewLayout,
                        sizeForItemAt indexPath: IndexPath) -> CGSize {
        guard let dataArray = dataArray else { return  .zero }
        if let sectionModel = dataArray[safe: indexPath.section] {
            if indexPath.row == sectionModel.children.count {
                return SIWSAIRecoSheetChildCell.size(sectionModel.children.filter({ $0.checked }).first?.children ?? [])
            }
        }
        return CGSize(width: 111.sfit - 0.1, height: 36.sfit)
    }
    
    func collectionView(_ collectionView: UICollectionView,
                        viewForSupplementaryElementOfKind kind: String,
                        at indexPath: IndexPath) -> UICollectionReusableView {
        if kind == UICollectionView.elementKindSectionHeader {
            let headerView = collectionView.dequeueReusableSupplementaryView(ofKind: kind,
                                                                             withClass: SIWSAIRecoSheetViewHeaderView.self,
                                                                             for: indexPath)
            if let dataArray = dataArray, let model = dataArray[safe: indexPath.section] {
                headerView.showTitleLabel.text = model.title
            }
            return headerView
        }
        
        return collectionView.dequeueReusableSupplementaryView(ofKind: kind, withClass: UICollectionReusableView.self, for: indexPath)
    }
    
    func collectionView(_ collectionView: UICollectionView,
                        layout collectionViewLayout: UICollectionViewLayout,
                        referenceSizeForHeaderInSection section: Int) -> CGSize {
        return CGSize(width: QWidthScreen, height: UIFont.font_title_04_500().slineHeight + SpacingMacro.spacing_xl)
    }
    
    func collectionView(_ collectionView: UICollectionView,
                        layout collectionViewLayout: UICollectionViewLayout,
                        referenceSizeForFooterInSection section: Int) -> CGSize {
        return .zero
    }
    
    func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        guard let dataArray = dataArray, let sectionModel = dataArray[safe: indexPath.section] else { return }
        if (indexPath.row == sectionModel.children.count) {
            return
        } else {
            let model = sectionModel.children[indexPath.row]
            let selectCount = sectionModel.children.filter( { $0.checked == true}).count
//            if sectionModel.minSelectionCount == 0 {
//                return
//            }
            switch sectionModel.maxSelectionCount {
            case 1:
                // 单选
                if model.checked == false {
                    _ = sectionModel.children.map( { $0.checked = false})
                    model.checked = true
                } else {
                    model.checked = false
                }
            case 0:
                // 多选且无限制：直接切换状态
//                if (selectCount < model.minSelectionCount) {
                    model.checked.toggle()
//                }
            default:
                // 限制选择几个 (>1)：
                if (selectCount + 1 >= model.maxSelectionCount && model.checked == false ) {
//                if (selectCount + 1 >= model.maxSelectionCount && model.checked == false ) || (selectCount >= model.minSelectionCount) {
                    // 超出 或者 当前选择的大于等于最小可选值
                } else {
                    model.checked = !model.checked
                }
            }
            collectionView.reloadData()
//            updateSubmitButtonEnabled()
        }
    }
}

class SIWSAIRecoSheetViewCell: BaseCollectionCell {
    
    override var model: Any? {
        didSet {
            if let model = model as? SIWSAIRecoTagModel {
                titleLabel.text = model.title
                contentView.layer.borderColor = model.checked ? UIColor.color_line_brand_secondary.cgColor : UIColor.color_line_gray_2.cgColor
                iconImageView.isHidden = !model.checked
            }
        }
    }
    
    lazy var titleLabel: UILabel = {
        let label = UILabel()
        label.font = .font_label_02_400()
        label.textColor = .color_text_icon_black_2
        label.text = "女性"
        label.textAlignment = .center
        label.adjustsFontSizeToFitWidth = true
        label.minimumScaleFactor = 0.5 // 最小缩放因子
        return label
    }()
    
    lazy var iconImageView: UIImageView = {
        let view = UIImageView()
        view.image = UIImage.init(named: "ws_ai_select_icon")
        return view
    }()
    
    override func viewLayout() {
        super.viewLayout()
        contentView.backgroundColor = .white
        contentView.cornerRadius = .radius_s
        cornerRadius = .radius_s
        contentView.layer.borderColor = UIColor.color_line_gray_2.cgColor
        contentView.layer.borderWidth = 1
        //        color/line/brand_secondary
        contentView.addSubviews([ titleLabel,
                                  iconImageView])
        
        titleLabel.snp.makeConstraints { make in
            make.left.equalTo(2.sfit)
            make.right.equalTo(-2.sfit)
            make.centerY.equalToSuperview()
        }
        
        iconImageView.snp.makeConstraints { make in
            make.top.right.equalToSuperview()
        }
    }
}

class SIWSAIRecoSheetViewHeaderView: UICollectionReusableView {
    
    lazy var showTitleLabel: UILabel = {
        let label = UILabel()
        label.font = .font_title_04_500()
        label.textColor = .color_text_icon_black_1
        label.text = "人群"
        return label
    }()
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        addSubview(showTitleLabel)
        showTitleLabel.snp.makeConstraints { make in
            make.left.bottom.equalToSuperview()
            make.height.equalTo(UIFont.font_title_04_500().slineHeight)
        }
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}

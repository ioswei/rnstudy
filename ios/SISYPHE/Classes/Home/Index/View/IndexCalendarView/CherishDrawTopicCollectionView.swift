//
//  CherishDrawTopicCollectionView.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2022/1/4.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import class RxSwift.Observable
import protocol RxSwift.ReactiveCompatible
import protocol SiSYPHEBase.BaseCellDelegate
import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QHeightScreen
import class SiSYPHEBase.BaseCell
import let SiSYPHEBase.QHeight
import let SiSYPHEBase.QWidthScreen
import RxSwift
import UIKit
import SiSYPHEBase

class CherishDrawTopicCollectionView: QModalView {
    
    let viewModel = CherishDrawTopicPreviewViewModel.shared
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.backgroundColor = .xBlack(0.3)
        self.linkPage = .dailyTopic
        self.backViewHeight = QHeightScreen * (748.0 / 812.0)
        self.bind()
    }

    required init?(coder aDecoder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    // MARK: - viewLayout
    override func viewLayout() {
        super.viewLayout()
        self.backView.addSubview(self.titleView)
        self.titleView.snp.makeConstraints { (maker) in
            maker.leading.top.trailing.equalToSuperview()
            maker.height.equalTo(40)
        }

        self.backView.insertSubview(self.collectionView, belowSubview: self.titleView)
        self.collectionView.snp.makeConstraints { (maker) in
            maker.leading.trailing.bottom.equalToSuperview()
            maker.top.equalTo(self.titleView.snp.bottom)
        }
    }

    lazy var collectionView: UICollectionView = {
        let layout = UICollectionViewFlowLayout()
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.si.collectionViewDefault()
        collectionView.alwaysBounceVertical = true
        collectionView.dataSource = self
        collectionView.delegate = self
        collectionView.empty_verticalOffset = -40
        collectionView.register(cellWithClass: CherishDrawTopicCell.self)
        collectionView.register(cellWithClass: CherishDrawTopicVerticalTwoCell.self)
        collectionView.register(supplementaryViewOfKind: UICollectionView.elementKindSectionHeader, withClass: CherishDrawTopicHeaderView.self)
        collectionView.accessibilityValue = kContentListValue
        collectionView.contentInset = UIEdgeInsets.zero
        return collectionView
    }()

    lazy var titleView = UIView().then { (view) in
        let backgoundImageView = UIImageView()
        backgoundImageView.image = R.image.pic_bottom_bg()
        view.addSubview(backgoundImageView)
        backgoundImageView.snp.makeConstraints { make in
            make.top.left.right.equalToSuperview()
        }

        let layerView = UIView()
        layerView.frame = CGRect(x: 0, y: 0, width: QWidthScreen, height: 40)
        layerView.alpha = 0.64
        let bglayer1 = CAGradientLayer()
        bglayer1.colors = [UIColor(red: 1, green: 1, blue: 1, alpha: 1.00).cgColor,
                           UIColor(red: 1, green: 1, blue: 1, alpha: 0.64).cgColor,
                           UIColor(red: 1, green: 1, blue: 1, alpha: 0.16).cgColor]
        bglayer1.locations = [0, 0.52, 1]
        bglayer1.frame = layerView.bounds
        layerView.layer.addSublayer(bglayer1)
        bglayer1.startPoint = CGPoint(x: 0.52, y: 0.00)
        bglayer1.endPoint = CGPoint(x: 0.53, y: 1.10)
        view.addSubview(layerView)

        let titleLabel = UILabel()
        titleLabel.font = .xMedium(16)
        titleLabel.textColor = .black
        titleLabel.text = "每日画题"
        view.addSubview(titleLabel)
        titleLabel.snp.makeConstraints { (maker) in
            maker.top.equalTo(20)
            maker.centerX.equalToSuperview()
        }

        let cancelButton = UIButton()
        cancelButton.titleLabel?.font = .xRegular(14)
        cancelButton.setTitleColor(.black, for: .normal)
        cancelButton.setTitle("取消", for: .normal)
        cancelButton.contentHorizontalAlignment = .left
        cancelButton.rx.tap.subscribe(onNext: { [weak self] (_) in
            guard let self = self else { return }
            self.dismiss()
        }).disposed(by: self.rx.disposeBag)
        view.addSubview(cancelButton)
        cancelButton.snp.makeConstraints { (maker) in
            maker.centerY.equalTo(titleLabel.snp.centerY)
            maker.left.equalTo(16)
            maker.width.equalTo(68)
        }
    }

    func bind() {
        self.viewModel.drawingVariable.asDriver().drive(onNext: { [weak self](model) in
            guard let self = self else { return }
            self.collectionView.si.reloadDataWithStyle()
        }).disposed(by: rx.disposeBag)
        self.collectionView.si.addInfiniteScrolling { [weak self] in
            guard let self = self else { return }
            self.viewModel.fetchDayDrawing()
        }
        self.collectionView.si.closeLoading(false, false)
        self.viewModel.refreshStatus.asObservable().subscribe(onNext: { [weak self] (status) in
            switch status {
            case .endFooterRefresh:
                self?.collectionView.si.closeLoading()
            case .noMoreData:
                self?.collectionView.si.closeLoading(true, false)
            default:
                break
            }
        }).disposed(by: self.rx.disposeBag)
        self.viewModel.fetchDayDrawing()
    }
}

extension CherishDrawTopicCollectionView: UICollectionViewDataSource, UICollectionViewDelegateFlowLayout {
    func collectionView(_ collectionView: UICollectionView,
                        viewForSupplementaryElementOfKind kind: String,
                        at indexPath: IndexPath) -> UICollectionReusableView {
        if kind == UICollectionView.elementKindSectionHeader {
            let header = collectionView.dequeueReusableSupplementaryView(ofKind: kind, withClass: CherishDrawTopicHeaderView.self, for: indexPath)
            let model = self.viewModel.groupDataSource[indexPath.section]
            header.titleLabel.text = model.monthStr
            return header
        }
        return UICollectionReusableView()
    }

    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, referenceSizeForHeaderInSection section: Int) -> CGSize {
        let model = self.viewModel.groupDataSource[section]
        if model.monthStr.count > 0 {
            return CherishDrawTopicHeaderView.size
        }
        return CGSize(width: QWidthScreen - 32, height: 16)
    }

    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, referenceSizeForFooterInSection section: Int) -> CGSize {
        return CGSize.init(width: QWidthScreen, height: 0)
    }

    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, insetForSectionAt section: Int) -> UIEdgeInsets {
        if section == self.viewModel.groupDataSource.count - 1 {
            return UIEdgeInsets(top: 0, left: 16, bottom: QHeightBottom + 16, right: 16)
        }
        return UIEdgeInsets.init(top: 0, left: 16, bottom: 0, right: 16)
    }

    func numberOfSections(in collectionView: UICollectionView) -> Int {
        return self.viewModel.groupDataSource.count
    }

    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        let model = self.viewModel.groupDataSource[section]
        let itemCounts = model.focusConfigModels?.count ?? 0
        if section == 0 {
            if itemCounts == 3 {
                return 2
            } else {
                return itemCounts
            }
        } else {
            return itemCounts
        }
    }

    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        let model = self.viewModel.groupDataSource[indexPath.section]
        if indexPath.section == 0 {
            let itemCounts = model.focusConfigModels?.count ?? 0
            if itemCounts == 3 {
                if indexPath.item == 0 {
                    let cell = collectionView.dequeueReusableCell(withClass: CherishDrawTopicCell.self, for: indexPath)
                    cell.model = model.focusConfigModels?[indexPath.item]
                    cell.delegate = self
                    return cell
                } else {
                    let cell = collectionView.dequeueReusableCell(withClass: CherishDrawTopicVerticalTwoCell.self, for: indexPath)
                    cell.models = [model.focusConfigModels![1], model.focusConfigModels![2]]
                    cell.delegate = self
                    return cell
                }
            } else {
                let cell = collectionView.dequeueReusableCell(withClass: CherishDrawTopicCell.self, for: indexPath)
                cell.model = model.focusConfigModels?[indexPath.item]
                cell.delegate = self
                return cell
            }
        } else {
            let cell = collectionView.dequeueReusableCell(withClass: CherishDrawTopicCell.self, for: indexPath)
            cell.model = model.focusConfigModels?[indexPath.item]
            cell.delegate = self
            return cell
        }
    }

    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, minimumLineSpacingForSectionAt section: Int) -> CGFloat {
        return 16
    }

    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, minimumInteritemSpacingForSectionAt section: Int) -> CGFloat {
        let model = self.viewModel.groupDataSource[section]
        if section == 0 {
            let itemCounts = model.focusConfigModels?.count ?? 0
            if itemCounts > 3 {
                return 13
            }
            return 16
        } else {
            return 13
        }
    }

    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, sizeForItemAt indexPath: IndexPath) -> CGSize {
        let model = self.viewModel.groupDataSource[indexPath.section]
        return CherishDrawTopicCell.cellSize(model: model, indexPath: indexPath)
    }
}

extension CherishDrawTopicCollectionView: BaseCellDelegate {
    func action(model: Any?) {
        if let model = model as? FocusConfigModel {
            let preViewVC = CherishDrawTopicPreviewVC()
            preViewVC.fromDrawingModel = model
            QLink.link(preViewVC)
            
            let index = self.viewModel.drawingVariable.value.list?.firstIndex(where: {$0.showDate == model.showDate}) ?? 0
            // GIO事件埋点 - 每日画题卡片框点击 - 第二处
            let arr = ["CalendarDate_Evar": model.showDate,
                       "DisplaySortNo_Evar": "\(index)"] as [String : Any]
            // 1.16.3注释，暂时不删Growing.track("DailyPictorialCard_Click", withVariable: arr)
        }
    }
}


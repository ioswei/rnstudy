//
//  ReadDynamicPublishLocationTagsView.swift
//  SISYPHE
//
//  Created by sy.best on 2023/3/24.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//


import UIKit
import class RxRelay.BehaviorRelay
import class RxSwift.Observable
import protocol RxSwift.ReactiveCompatible

import Foundation
import RxCocoa

/// 发布阅读状态-阅读位置View
class ReadDynamicPublishLocationTagsView: UIView {
    let LocationTagObservable = BehaviorRelay<String>(value: "")
    private let tagsArr = ["家里", "书店", "地铁里", "火星", "钝角", "比弗利山庄高档住宅区"]
    private let Title_MaxCount = 10
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        setupUI()
        bind()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    private func bind() {
        collectionView.delegate = self
        collectionView.dataSource = self
        
        titleTextField.rx.text.orEmpty
            .bind(to: LocationTagObservable)
            .disposed(by: rx.disposeBag)
        
        titleTextField.rx.text.orEmpty
            .subscribe(onNext: { [weak self] _ in
                self?.updateContentCount()
            }).disposed(by: rx.disposeBag)
    }
    
    private func setupUI() {
        addSubview(ballImageView)
        ballImageView.snp.makeConstraints { make in
            make.left.equalTo(16)
            make.top.equalTo(18)
            make.width.height.equalTo(20)
        }
        
        addSubview(titleTextField)
        titleTextField.snp.makeConstraints { make in
            make.left.equalTo(ballImageView.snp.right).offset(8)
            make.top.equalTo(16)
            make.height.equalTo(24)
        }
        
        addSubview(collectionView)
        collectionView.snp.makeConstraints { make in
            make.left.bottom.right.equalTo(0)
            make.top.equalTo(titleTextField.snp.bottom).offset(16)
        }
        
        addSubview(contentCountLabel)
        contentCountLabel.snp.makeConstraints { make in
            make.right.equalTo(-16)
            make.top.equalTo(16)
            make.left.equalTo(titleTextField.snp.right).offset(12)
            make.height.equalTo(20)
            make.width.equalTo(40)
        }
    }
    
    private let ballImageView = UIImageView().then{
        $0.clipsToBounds = true
        $0.image = R.image.read_dynamic_publish_ball()
    }
    
    lazy private var titleTextField = UITextField().then {
        $0.font = .xRegular(14)
        $0.textColor = .black
        $0.returnKeyType = .done
        $0.attributedPlaceholder = NSAttributedString.init(string:"输入你的阅读位置", attributes: [.foregroundColor: UIColor.adapterColor("#999999")])
        $0.delegate = self
    }
   
    private let contentCountLabel: UILabel = {
        let label = UILabel()
        label.font = .xRegular(12)
        label.textColor = .xB2B2B2
        label.textAlignment = .right
        return label
    }()
    
    private let collectionView: UICollectionView = {
        let layout = VerticalLeftAlignmentFlowLayout()
        layout.scrollDirection = .vertical
        layout.minimumInteritemSpacing = 8
        layout.minimumLineSpacing = 8
        layout.sectionInset = UIEdgeInsets(top: 0, left: 20, bottom: 0, right: 20)
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.backgroundColor = .white
        collectionView.showsHorizontalScrollIndicator = false
        collectionView.register(cellWithClass: ReadDynamicPublishLocationTagCell.self)

        return collectionView
    }()
    
    
    // 更新内容
    private func updateContentCount() {
        let len = titleTextField.text?.utf16.count ?? 0
        
        if titleTextField.text != nil {
            if len > Title_MaxCount {
                self.contentCountLabel.text = "\(len)/\(Title_MaxCount)"
            } else {
                self.contentCountLabel.text = "\(len)" + "/\(Title_MaxCount)"
            }
        }
    }
    
    private var textFieldIsSelection = false
}

extension ReadDynamicPublishLocationTagsView: UITextFieldDelegate {
    func textFieldShouldReturn(_ textField: UITextField) -> Bool {
        textField.resignFirstResponder()
        return true
    }
    
    func textFieldDidChangeSelection(_ textField: UITextField) {
        textFieldIsSelection = false
        if let selectedRange = textField.markedTextRange {
            let pos = textField.position(from: selectedRange.start, offset: 0)
            if pos != nil {
                textFieldIsSelection = true
            }
        }
        
        if !textFieldIsSelection && textField.text?.count ?? 0 > Title_MaxCount {
            textField.text = textField.text?.slice(from: 0, length: Title_MaxCount)
            QToast(message: "输入内容过长")
        }
    }
    
    func textField(_ textField: UITextField, shouldChangeCharactersIn range: NSRange, replacementString string: String) -> Bool {
        if string == "" {
            return true
        }
        //如果在变化中是高亮部分在变，就不要计算字符了
        if textFieldIsSelection {
            return true
        }
        if range.location >= Title_MaxCount || (range.location + string.utf16.count) > Title_MaxCount {
            QToast(message: "输入内容过长")
            return false
        }
        //九宫格中文输入法，输入的时候最开始是特殊数字需兼容。 u278A为：➊ u2792 为：➒
        let pattern = "[a-zA-Z\\u4E00-\\u9FA5\\u278A-\\u2792]"
        if !string.si.isMatchRegularExp(pattern) {
            QToast(message: "只能输入字母和文字")
            return false
        }
        return true
    }
    

}

extension ReadDynamicPublishLocationTagsView: UICollectionViewDataSource, UICollectionViewDelegateFlowLayout {
    func numberOfSections(in collectionView: UICollectionView) -> Int {
        return 1
    }
    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        return tagsArr.count
    }
    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        let cell = collectionView.dequeueReusableCell(withClass: ReadDynamicPublishLocationTagCell.self, for: indexPath)
        cell.titleLabel.text = tagsArr[indexPath.row]
        return cell
    }
    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, sizeForItemAt indexPath: IndexPath) -> CGSize {
        let title = tagsArr[indexPath.row]
        return ReadDynamicPublishLocationTagCell.calculatedCellSize(title)
    }

   
    func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        let title = tagsArr[indexPath.row]
        LocationTagObservable.accept(title)
        self.titleTextField.text = title
    }

}
// MARK: - TagCell
private class ReadDynamicPublishLocationTagCell: UICollectionViewCell {
    
    let titleLabel = UILabel().then {
        $0.font = .xRegular(14)
        $0.textColor = .adapterColor("#999999")
        $0.textAlignment = .center
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.cornerRadius = 14
        self.clipsToBounds = true
        self.contentView.backgroundColor = UIColor.adapterColor("#F5F5F5", 0.3)
        self.contentView.addSubview(self.titleLabel)
        self.titleLabel.snp.makeConstraints { make in
            make.edges.equalTo(0)
        }
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    class func calculatedCellSize(_ title: String) -> CGSize {
        let titleWidth = NSString(string: title).boundingRect(
            with: CGSize(width: .greatestFiniteMagnitude, height: 22.fit),
            options: [.usesFontLeading, .usesLineFragmentOrigin],
            attributes: [.font: UIFont.xRegular(14)],
            context: nil
        ).width
        return CGSize(width: titleWidth + 24.fit, height: 28.fit)
    }
}

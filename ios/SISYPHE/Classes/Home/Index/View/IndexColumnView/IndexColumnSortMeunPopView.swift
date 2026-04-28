//
//  IndexColumnSortMeunPopView.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/5/27.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import enum SiSYPHEBase.VerticalAlignment
import let SiSYPHEBase.QWidthScreen
import UIKit


enum ColumnSortType: Int {
    case other = -1
    case time = 0
    case heat = 1
}

class IndexColumnPopView: UIView {
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
    }

    required init?(coder aDecoder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    // MARK: - viewLayout
     func viewLayout() {
        //addSubViews
        self.backgroundColor = .clear
        self.addSubview(self.backgoundView)
        self.addSubview(self.triangleView)
        self.backgoundView.addSubview(self.newSortButton)
        self.backgoundView.addSubview(self.hotSortButton)
        self.makeConstraints()
    }

    // MARK: - makeConstraints
    func makeConstraints() {
        self.triangleView.snp.makeConstraints {
            $0.top.equalTo(0)
            $0.right.equalToSuperview().offset(-24)
            $0.height.equalTo(6)
        }
        self.backgoundView.snp.makeConstraints {
            $0.left.right.bottom.equalToSuperview()
            $0.top.equalTo(5.5)
        }
        self.newSortButton.snp.makeConstraints {
            $0.leading.equalTo(8)
            $0.right.equalTo(-8)
            $0.top.equalTo(9)
        }
        self.hotSortButton.snp.makeConstraints {
            $0.height.leading.right.equalTo(newSortButton)
            $0.top.equalTo(newSortButton.snp.bottom).offset(13)
            $0.bottom.equalTo(-9)
        }
    }

    override func layoutSubviews() {
        super.layoutSubviews()
        self.newSortButton.si.imagePosition(at: .right, space: 6)
        self.hotSortButton.si.imagePosition(at: .right, space: 6)
        self.backgoundView.layer.shadowPath = UIBezierPath(rect: self.backgoundView.bounds).cgPath
    }
    // MARK: - lazy
    lazy var backgoundView: UIView = {
        let view = UIView.init()
        view.backgroundColor = .white
        view.si.add(cornerRadius: 4,
                 shadowColor: UIColor(red: 0.76, green: 0.76, blue: 0.76, alpha: 0.60),
                 shadowOffset: CGSize(width: 4, height: 4), shadowRadius: 10)
        return view
    }()

    lazy var triangleView: UIImageView = {
        let view = UIImageView.init()
        view.image = R.image.triangle_index()
        view.layer.shadowRadius = 10
        view.layer.shadowColor = UIColor(red: 0.76, green: 0.76, blue: 0.76, alpha: 0.60).cgColor
        view.layer.shadowOffset = CGSize(width: 4, height: 4)
        return view
    }()

    lazy var newSortButton: UIButton = {
        let button = UIButton()
        button.setTitle("最新排序", for: .normal)
        button.adjustsImageWhenHighlighted = false
        button.setTitleColor(.black, for: .selected)
        button.setTitleColor(.x666666, for: .normal)
        button.setImage(R.image.column_sort_selected(), for: .selected)
        button.setImage(R.image.column_sort_selected()?.si.imageWithTintColor(color: .white), for: .normal)
        button.titleLabel?.font = .xRegular(12)
        button.contentHorizontalAlignment = .center
        button.contentVerticalAlignment = .center
        button.isSelected = true
        button.rx.tap.subscribe(onNext: { [weak self](_) in
            self?.newSortButton.isSelected = true
            self?.hotSortButton.isSelected = false
            self?.sortPopBlock?(.time)
            IndexColumnSortMeunPopView.diss()
        }).disposed(by: self.rx.disposeBag)
        return button
    }()

    lazy var hotSortButton: UIButton = {
        let button = UIButton()
        button.setTitle("最热排序", for: .normal)
        button.adjustsImageWhenHighlighted = false
        button.setTitleColor(.black, for: .selected)
        button.setTitleColor(.x666666, for: .normal)
        button.titleLabel?.font = .xRegular(12)
        button.setImage(R.image.column_sort_selected(), for: .selected)
        button.setImage(R.image.column_sort_selected()?.si.imageWithTintColor(color: .white), for: .normal)
        button.contentHorizontalAlignment = .center
        button.contentVerticalAlignment = .center
        button.rx.tap.subscribe(onNext: { [weak self](_) in
            self?.newSortButton.isSelected = false
            self?.hotSortButton.isSelected = true
            self?.sortPopBlock?(.heat)
            IndexColumnSortMeunPopView.diss()
        }).disposed(by: self.rx.disposeBag)
        return button
    }()
    var sortPopBlock: ((ColumnSortType) -> Void)?
    var selectSortType: ColumnSortType = .time {
        didSet {
            if self.selectSortType == .time || self.selectSortType == .other {
                self.newSortButton.isSelected = true
                self.hotSortButton.isSelected = false
            } else {
                self.newSortButton.isSelected = false
                self.hotSortButton.isSelected = true
            }
        }
    }
}


class IndexColumnSortMeunPopView: UIView {
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.addSubview(self.popView)
        self.rx.tapGesture().when(.recognized).subscribe(onNext: { [weak self] _ in
            self?.popView.sortPopBlock?(self?.popView.selectSortType ?? .time)
            IndexColumnSortMeunPopView.diss()
        }).disposed(by: rx.disposeBag)
    }

    required init?(coder aDecoder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    static let markNumber = 99999
    //type 1 index 2 列表
    static func show(currentView: UIView?,
                     selectSortType: ColumnSortType = .time,
                     type: Int = 1,
                     sortBlock:((ColumnSortType) -> Void)?) {
        if (UIWindow.key?.viewWithTag(markNumber)) != nil {
            return
        }
        if let currentItemView = currentView {
            let meunPopView = IndexColumnSortMeunPopView()
            meunPopView.frame = UIScreen.main.bounds
            meunPopView.tag = markNumber
            meunPopView.popView.sortPopBlock = sortBlock
            meunPopView.popView.selectSortType = selectSortType
            UIWindow.key?.addSubview(meunPopView)

            let rect = currentItemView.convert(currentItemView.frame, to: UIWindow.key)
            var frameY = rect.minY-44-16
            if type  == 2 {
                frameY = rect.minY-4
            }
            meunPopView.popView.frame = CGRect.init(x: QWidthScreen-rect.width-32,
                                                    y: frameY,
                                        width: 88,
                                        height: 79)
            meunPopView.popView.layer.anchorPoint = CGPoint.init(x: 56.0/88.0, y: 0)
            meunPopView.popView.transform = CGAffineTransform(scaleX: 0.001, y: 0.001)
            UIView.animateKeyframes(withDuration: 0.3, delay: 0, options: [.calculationModeLinear], animations: {
                meunPopView.popView.transform = CGAffineTransform.identity
            })
        }
    }

    static func diss() {
        if let meunPopView = UIWindow.key?.viewWithTag(markNumber) as? IndexColumnSortMeunPopView {
            UIView.animateKeyframes(withDuration: 0.3, delay: 0, options: [.calculationModeLinear], animations: {
                meunPopView.popView.transform =  CGAffineTransform(scaleX: 0.001, y: 0.001)
            }) { (_) in
                meunPopView.removeFromSuperview()
            }
        }
    }

    // MARK: - lazy
    lazy var popView: IndexColumnPopView = {
        let view = IndexColumnPopView.init()
        return view
    }()
}

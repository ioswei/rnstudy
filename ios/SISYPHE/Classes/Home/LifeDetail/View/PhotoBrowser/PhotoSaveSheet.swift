//
//  PhotoSaveSheet.swift
//  SISYPHE
//
//  Created by AWL on 2021/3/2.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//


import class RxSwift.Observable
import class RxSwift.DisposeBag
import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QHeightLessBottom
import typealias SiSYPHEBase.FunctionParam
import let SiSYPHEBase.QHeightScreen
import typealias SiSYPHEBase.Function
import Differentiator

import RxDataSources
import UIKit

class PhotoSaveSheet: QModalView {

    private let _disposeBag = DisposeBag()
    var resultBlock: FunctionParam?

    override init(frame: CGRect) {
        super.init(frame: frame)
        bindViewModel()
    }

    // MARK: - bindViewModel
    func bindViewModel() {
        customTableView.register(cellWithClass: QTableCell.self)

        let items = Observable.just([
            SectionModel(model: "", items: ["保存图片"]),
            SectionModel(model: "", items: ["取消"])
        ])
        let dataSource = RxTableViewSectionedReloadDataSource<SectionModel<String, String>>(configureCell: {
            (_, tableView, _, element) -> UITableViewCell in

            let cell = tableView.dequeueReusableCell(withIdentifier: String(describing: QTableSheetCell.self)) as! QTableSheetCell  // swiftlint:disable:this force_cast
            cell.titleLabel.text = element
            cell.lineView.isHidden = element == "取消"
            return cell
        })

        Observable.zip(customTableView.rx.itemSelected, customTableView.rx.modelSelected(String.self))
            .bind {indexPath, _ in
                self.customTableView.deselectRow(at: indexPath, animated: true)

                if self.resultBlock != nil {
                    self.resultBlock!(indexPath)
                }
                self.dismiss()
        }.disposed(by: _disposeBag)

        items.bind(to: customTableView.rx.items(dataSource: dataSource)).disposed(by: _disposeBag)
    }

    // MARK: - viewLayout
    override func viewLayout() {
        super.viewLayout()
        self.backgroundColor = .xBlack(0.65)
        self.backViewHeight = (155.0-QHeightLessBottom).fit
        self.closeButton.isHidden = true

        backView.addSubview(customTableView)
        customTableView.snp.makeConstraints { (make) in
            make.top.left.bottom.right.equalToSuperview()
        }
        customTableView.register(cellWithClass: QTableSheetCell.self)
    }

    // MARK: - lazy properties
    lazy var customTableView: UITableView = {
        let view = UITableView(frame: .zero, style: .plain)
        view.si.tableViewDefault()
        view.separatorColor = .xBlack(0.08)
        view.bounces = false
        view.rowHeight = 55.fit
        view.backgroundColor = .white
        view.si.bottomView()

        return view
    }()

}

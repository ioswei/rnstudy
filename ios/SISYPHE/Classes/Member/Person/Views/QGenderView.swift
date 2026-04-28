//
//  QGenderView.swift
//  SISYPHE
//
//  Created by 西西弗文化传播有限公司 on 2019/11/7.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//


import protocol HandyJSON.HandyJSONEnum
import protocol HandyJSON.HandyJSON
import class RxSwift.Observable
import class RxSwift.DisposeBag
import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QHeightLessBottom
import let SiSYPHEBase.QHeightScreen
import Differentiator

import RxCocoa
import RxDataSources
import UIKit

enum QGenderType: Int, HandyJSONEnum, Codable {
    case none = 2
    case man = 0
    case woman = 1
    var key: String {
        switch self {
        case .none:
            return ""
        case .man:
            return "男"
        case .woman:
            return "女"
        }
    }
    
}

typealias GenderBlock = (_ type: QGenderType) -> Void

class QGenderView: QModalView {
    private let _disposeBag = DisposeBag()
    var resultBlock: GenderBlock?
    
    var selectedIndex = -1 {
        didSet {
            self.customTableView.selectRow(
                at: IndexPath(row: 0, section: 0),
                animated: false, scrollPosition: .none
            )
        }
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.bindViewModel()
    }
    
    //MARK: - bindViewModel
    func bindViewModel() {
        self.customTableView.register(cellWithClass: QTableCell.self)
        let items = Observable.just([
            SectionModel(model: "", items: [QGenderType.man, QGenderType.woman])
        ])
        let dataSource = RxTableViewSectionedReloadDataSource<SectionModel<String, QGenderType>>(
            configureCell: {
                (source, tableView, indexPath, element) -> UITableViewCell in
                let cell = tableView.dequeueReusableCell(withClass: QTableCell.self)
                cell.titleLabel.text = element.key
                cell.titlePostionTop = 30.5
                cell.iconView.image = R.image.ic_pop_selected()
                cell.selectionStyle = .none
                if self.selectedIndex == indexPath.row {
                    cell.iconView.isHidden = false
                    cell.titleLabel.textColor = .xE91331
                } else {
                    cell.titleLabel.textColor = .xBlack(0.65)
                    cell.iconView.isHidden = true
                }
                return cell
            })
        
        Observable.zip(
            customTableView.rx.itemSelected,
            customTableView.rx.modelSelected(QGenderType.self)
        )
        .bind { [weak self] (indexPath, item) in
            guard let self = self else { return }
            self.customTableView.deselectRow(at: indexPath, animated: true)
            self.selectedIndex = indexPath.row
            self.resultBlock?(item)
            self.customTableView.reloadData()
            self.dismiss()
        }.disposed(by: _disposeBag)
        
        items.bind(to: customTableView.rx.items(dataSource: dataSource)).disposed(by: _disposeBag)
    }
    
    //MARK: - viewLayout
    override func viewLayout() {
        super.viewLayout()
        self.backgroundColor = .xBlack(0.65)
        self.backViewHeight = 256 - QHeightLessBottom
        self.titleLabel.isHidden = false
        self.lineView.isHidden = false
        self.titleLabel.text = R.string.localizable.personGenderSelectTitle()
        
        self.backView.addSubview(self.customTableView)
        self.customTableView.snp.makeConstraints { (maker) in
            maker.top.equalTo(self.lineView.snp.bottom)
            maker.leading.trailing.bottom.equalToSuperview()
        }
    }
    
    // MARK: - lazy properties
    lazy var customTableView = UITableView(frame: .zero, style: .plain).then { (tableView) in
        tableView.showsVerticalScrollIndicator = false
        tableView.isScrollEnabled = false
        tableView.separatorInset = UIEdgeInsets(top: 0, left: 15, bottom: 0, right: 15)
        tableView.separatorColor = .xBlack(0.08)
        tableView.rowHeight = 82
        tableView.backgroundColor = .white
        tableView.register(cellWithClass: QTableCell.self)
        tableView.tableFooterView = UIView()
    }
    
}

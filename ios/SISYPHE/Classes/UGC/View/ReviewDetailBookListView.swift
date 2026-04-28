//
//  ReviewDetailBookListView.swift
//  SISYPHE
//
//  Created by blank on 2023/3/27.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
// import GrowingAutoTrackKit

class ReviewDetailBookListView: UIView {

    var bookArray:[ReviewRelationBookModel] = [ReviewRelationBookModel]()
    
    private var activityTitle = ""

    func loadData(bookArray: [ReviewRelationBookModel], activityTitle: String) {
        self.bookArray =  bookArray
        self.activityTitle = activityTitle
        customTableView.reloadData()
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        setUp()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    private func setUp() {
        self.addSubview(customTableView)
        customTableView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets.zero)
        }
    }
    
    lazy var customTableView: UITableView = {
        let view = UITableView(frame: .zero, style: .plain)
        view.si.tableViewDefault()
        view.separatorStyle = .none
        view.delegate = self
        view.dataSource = self
        view.backgroundColor = .white
        view.isScrollEnabled = false
        view.si.registerHeaderFooterClass(ReviewDetailBookFooterView.self)
        view.si.registerHeaderFooterClass(ReviewDetailBookHeaderView.self)
        view.si.registerCellClass(ReviewDetailBookCell.self)
        
        return view
    }()
}

extension ReviewDetailBookListView: UITableViewDelegate, UITableViewDataSource {
    
    func numberOfSections(in tableView: UITableView) -> Int {
        return 1
    }

    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return bookArray.count
    }

    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withClass: ReviewDetailBookCell.self)
        cell.goodsModel = bookArray[indexPath.row]
        return cell
    }
    
    func tableView(_ tableView: UITableView, heightForHeaderInSection section: Int) -> CGFloat {
        return bookArray.count > 0 ?  ReviewDetailBookHeaderView.height : 0.01
    }
    
    func tableView(_ tableView: UITableView, heightForFooterInSection section: Int) -> CGFloat {
        return bookArray.count > 0 ?  ReviewDetailBookFooterView.height : 0.01
    }
    
    func tableView(_ tableView: UITableView, viewForFooterInSection section: Int) -> UIView? {
        if bookArray.count == 0 {
            return nil
        }
        let footer = tableView.dequeueReusableHeaderFooterView(withClass: ReviewDetailBookFooterView.self)
        footer.titleLabel.text = "  # \(self.activityTitle)  "
        return footer
    }
    
    func tableView(_ tableView: UITableView, viewForHeaderInSection section: Int) -> UIView? {
        if bookArray.count == 0 {
            return nil
        }
        let header = tableView.dequeueReusableHeaderFooterView(withClass: ReviewDetailBookHeaderView.self)
        header.titleLabel.text = "书单列表 (\(bookArray.count))"
        return header
    }
    
    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        if  bookArray[indexPath.row].spuCode.isEmpty  {
            QToast(message: "我们还没有收录这本书")
            return
        }
        let vcModel = GoodsLinkModel(spuType: bookArray[indexPath.row].spuType.int ?? 0, spuCode: bookArray[indexPath.row].spuCode, sourcePage: "书单详情")
        QLink.linkGoodsVC(from: vcModel)
    }

}

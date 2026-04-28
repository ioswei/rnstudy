//
//  FilterCurveDefaultSortView.swift
//  SISYPHE
//
//  Created by blank on 2023/3/3.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import UIKit


class FilterCurveDefaultSortView: UIView {
    
    class func getHeight(dataArray: [Category]) -> CGFloat {
        var height: CGFloat = 20
        let font = UIFont.xRegular(12.fit)
        for (index,item) in dataArray.enumerated() {
            if index == 5 {
                break
            }
            let wordHeight = item.categoryName.si.heightForComment(font: font, width: FilterCurveEaseInView.width-41)
            height = height + (12+wordHeight)
            
        }
        if height > 5*29+20 {
            height = 5*29+20
        }
        return height // CGFloat((min(count, 5))*29+20)
    }
    
    var selectAccomplishBlock: ((Int) -> Void)?
    
    func model(from array: [Any],
              getContentString: ((Any) -> String)? = nil) {
        contentArray = array
        guard let getContentString = getContentString else { return }
        self.getContentString = getContentString
    }
    
    var getContentString:((Any) -> String)?
        
    private var contentArray:[Any] = [Any]() {
        didSet{
            customTableView.si.reloadDataWithStyle()
        }
    }
    
    var outDataArray = [Category]() {
        didSet {
            var isScroll = false
            if let model = preSetOutSelData {
                if let selectIndex = outDataArray.firstIndex(of: model) {
                    self.selectIndex = selectIndex
                    self.preSetOutSelData = nil
                    isScroll = true
                }
            }
            
            customTableView.si.reloadDataWithStyle()
            if isScroll {
                DispatchQueue.main.asyncAfter(deadline: DispatchTime.now() + 0.06) {[weak self] in
                    self?.customTableView.scrollToRow(at: IndexPath.init(row: self?.selectIndex ?? 0, section: 0), at: .middle, animated: false)
                }
            }
        }
    }
    
    // 初始化预设选择cell
    var preSetOutSelData: Category?
    
    var selectIndex = 0
    
    /// 文本颜色，默认淡灰
    var textColor: UIColor = .x666666
    /// 对齐方式，默认居左
    var textAlignment: NSTextAlignment = .center
    /// 文本行数，默认多行自适应
    var textNumberOfLines: Int = 0
    /// 文本字体，默认系统12号字体
    var textFont: UIFont = .xRegular(12)
    
    func reloadTableView() {
        self.customTableView.si.reloadDataWithStyle()
    }
    
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.translatesAutoresizingMaskIntoConstraints = false
        self.viewLayout()
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func viewLayout() {
        self.backgroundColor = .clear
        self.addSubview(customTableView)
        customTableView.snp.makeConstraints {make in
            make.edges.equalTo(UIEdgeInsets(top: 10, left: 0, bottom: 10, right: 0))
        }
    }
    
    lazy var customTableView: UITableView = {
        let view = UITableView(frame: .zero, style: .plain)
        view.si.tableViewDefault()
        view.separatorStyle = .none
        view.delegate = self
        view.dataSource = self
        view.backgroundColor = .white
        view.contentInset = UIEdgeInsets.zero
        view.accessibilityValue = kShopOrderListValue
        view.register(cellWithClass: FilterCurveSortCell.self)
        return view
    }()

}

extension FilterCurveDefaultSortView: UITableViewDataSource, UITableViewDelegate {
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        if outDataArray.count > 0 {
            return outDataArray.count
        }
        return self.contentArray.count
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withClass: FilterCurveSortCell.self, for: indexPath)
        if outDataArray.count > 0 {
            cell.titleContentLabel.text = outDataArray[indexPath.row].categoryName
        } else {
            if let string = contentArray[indexPath.row] as? String {
                cell.titleContentLabel.text = string
            } else {
                cell.titleContentLabel.text = self.getContentString?(contentArray[indexPath.row])
            }
        }
        cell.updateState(isSelect: selectIndex == indexPath.row)
        cell.titleContentLabel.textColor = textColor
        cell.titleContentLabel.font = textFont
        cell.titleContentLabel.textAlignment = textAlignment
        cell.titleContentLabel.numberOfLines = textNumberOfLines
        return cell
    }
    
//    func tableView(_ tableView: UITableView, viewForFooterInSection section: Int) -> UIView? {
//        let view = UIView()
//        view.backgroundColor = .white
//        return view
//    }
//
//    func tableView(_ tableView: UITableView, viewForHeaderInSection section: Int) -> UIView? {
//        let view = UIView()
//        view.backgroundColor = .white
//        return view
//    }
    
   func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
       
       let oldCell = tableView.cellForRow(at: IndexPath(row: selectIndex, section: indexPath.section)) as? FilterCurveSortCell
       oldCell?.updateState(isSelect: false)
       
       selectIndex = indexPath.row
       guard let cell = tableView.cellForRow(at: indexPath) as? FilterCurveSortCell else { return }
       cell.updateState(isSelect: selectIndex == indexPath.row)
       self.selectAccomplishBlock?(indexPath.row)
   }
}

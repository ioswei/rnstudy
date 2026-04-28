//
//  CalendarPlayVC.swift
//  SISYPHE
//
//  Created by awl on 2023/12/4.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QHeightBottom
import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QWidthScreen
import UIKit


class CalendarPlayVC: SBaseViewController {
    
    var viewModel = CalendarPlayViewModel()
    
    var headerModel = CalendarFindHeadModel()
    
    var recordsArray = [CalendarHandlyRecordsModel]()
    
    var continuModel = CalendarLightModel()
    
    var totalModel = CalendarTotalModel()

    static let headerHeight: CGFloat = QWidthScreen * 0.80

    override func viewDidLoad() {
        super.viewDidLoad()
        self.view.backgroundColor = UIColor.adapterColor("#FFF0CF")
        self.viewLayout()
        self.adddConstraints()
        self.bind()
        
    }
    
    lazy var imageView:UIImageView = {
        let imageView = UIImageView()
        imageView.contentMode = .scaleAspectFill
        return imageView
    }()
    
    lazy var fakeNavView = CalendarPlayNavView(frame: CGRect(x: 0, y: 0, width: QWidthScreen, height: CalendarPlayNavView.height)).then { view in

        view.backBlock = { [weak self] in
            guard let self = self else { return }
            self.navigationController?.popViewController(animated: true)
        }
        view.rightActionBlock = { [weak self] in
            guard let self = self else { return }
            let model = self.headerModel
            model.linkType.linkJump(name: model.skipName, skipValue: model.skipValue, subSkipType: model.subSkipType, pageName: "龙字点亮")
           
        }
    }
    
    lazy var customTableView: UITableView = {
        let tableView = UITableView()
        tableView.delegate = self
        tableView.dataSource = self
        tableView.separatorStyle = .none
        tableView.si.tableViewDefault(true)
        tableView.backgroundColor = .clear
        tableView.showsVerticalScrollIndicator = false
        tableView.register(cellWithClass: UITableViewCell.self)
        tableView.register(cellWithClass: DragLigthTableCell.self)
        tableView.register(cellWithClass: CalendarContinuousCell.self)
        tableView.register(cellWithClass: CalendarTotalCell.self)
        
        tableView.estimatedRowHeight = 135
        tableView.accessibilityValue = kContentListValue
        tableView.empty_verticalOffset = -12
        tableView.backgroundColor = .clear
        tableView.contentInset = UIEdgeInsets.init(top: 0, left: 0, bottom: QHeightBottom, right: 0)
        if #available(iOS 11.0, *) {
            tableView.contentInsetAdjustmentBehavior = .never
        } else {
            self.automaticallyAdjustsScrollViewInsets = false
        }
        return tableView
    }()
    
    /// 分享model
    lazy var shareModel: ShareModel = ShareModel()
    private lazy var shareKit = ImageViewShareKit().then { kit in
        kit.shareViewStyle = .readPlanLinkShareChannel
    }
    
    override func viewWillAppear(_ animated: Bool) {
        super.viewWillAppear(animated)
    }
    
    override func viewDidLayoutSubviews() {
        super.viewDidLayoutSubviews()
        customTableView.insertSubview(imageView, at: 0)
    }
    
    func viewLayout()  {
        self.title = ""
        self.customNavBarView.isHidden = true
    }
    
    func adddConstraints()  {
        view.addSubview(customTableView)
        self.view.addSubview(self.customNavBarView)
        view.addSubview(fakeNavView)
        view.backgroundColor = UIColor.adapterColor("#FAFAFA")

        fakeNavView.snp.makeConstraints { (make) in
            make.left.right.top.equalToSuperview()
            make.height.equalTo(IndexThemeListNavView.height)
        }
        
        self.customTableView.snp.makeConstraints { (make) in
            make.bottom.left.right.equalToSuperview()
            make.top.equalToSuperview()
        }
        
        customTableView.insertSubview(imageView, at: 0)
        
        imageView.snp.makeConstraints { (make) in
            make.top.left.equalToSuperview()
            make.width.equalTo(QWidthScreen)
            make.height.equalTo(CalendarPlayVC.headerHeight)
        }
    }
    
    func fetchNet() {
        self.viewModel.findDragonHead()
        self.viewModel.findRecords()
        self.viewModel.findContinuousLighting()
        self.viewModel.findTotalLighting()
    }
    
    
    func bind() {
        
        self.viewModel.findHeadRealy.asDriver().skip(1).drive(onNext: { [weak self](headerModel) in
            guard let self = self else { return }
            self.headerModel = headerModel
            self.imageView.si.loadImagePath(path: headerModel.topImageUrl, placeholder: R.image.store_goods_pld(), true)

        }).disposed(by: rx.disposeBag)
        
        self.viewModel.findRecordsRealy.asDriver().skip(1).drive(onNext: { [weak self](modelArray) in
            guard let self = self else { return }
            self.recordsArray = modelArray
            self.customTableView.si.reloadDataWithStyle()

        }).disposed(by: rx.disposeBag)
        
        self.viewModel.continuLightRealy.asDriver().skip(1).drive(onNext: { [weak self](model) in
            guard let self = self else { return }
            self.continuModel = model
            self.customTableView.si.reloadDataWithStyle()

            if model.checkCycleJsonSignOff.count != 0 &&  model.isNeedAlert == 1 {

                DispatchQueue.main.asyncAfter(deadline: .now() + 3.5) {
                    
                    if model.popUpDisplayValue.count > 0 {
                        QToast(message: "连续点亮龙字\(model.day)天，已成功获得\(model.popUpDisplayValue)积分")
                    } else {
                        QToast(message: "连续点亮龙字\(model.day)天，已成功获得奖励")
                    }
                    
                }
            } else if (model.checkCycleState == 1 || model.checkCycleState == 2) && model.isNeedAlert == 1 {
                
                if model.popUpDisplayValue.count > 0 {
                    QToast(message: "连续点亮龙字\(model.day)天，已成功获得\(model.popUpDisplayValue)积分")
                } else {
                    QToast(message: "连续点亮龙字\(model.day)天，已成功获得奖励")
                }

            }

        }).disposed(by: rx.disposeBag)
        
        self.viewModel.totalLightRealy.asDriver().skip(1).drive(onNext: { [weak self](model) in
            guard let self = self else { return }
            self.totalModel = model
            self.customTableView.si.reloadDataWithStyle()

        }).disposed(by: rx.disposeBag)
  
        self.fetchNet()
    }
    
    override var preferredStatusBarStyle: UIStatusBarStyle {
        if fakeNavView.isHidden == true {
            return .lightContent
        }
        return .default
    }

}


extension CalendarPlayVC: UITableViewDelegate, UITableViewDataSource {

    func numberOfSections(in tableView: UITableView) -> Int {
        return 2
    }

    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        if section == 0 {
            return 3
        } else {
            return 1
        }
    }
    
    func tableView(_ tableView: UITableView, willDisplay cell: UITableViewCell, forRowAt indexPath: IndexPath) {
        tableView.insertSubview(imageView, at: 0)
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        if indexPath.section == 0 {
            if indexPath.row == 0 {
                let cell = tableView.dequeueReusableCell(withClass: UITableViewCell.self)
                cell.contentView.backgroundColor = UIColor.clear
                cell.backgroundColor = UIColor.clear
                cell.selectionStyle = .none
                return cell
            } else if indexPath.row == 1 {
                let cell = tableView.dequeueReusableCell(withClass: CalendarContinuousCell.self)
                cell.model = continuModel
                cell.closeBlock = {[weak self] in
                    guard let self = self else { return }
                    self.customTableView.si.reloadDataWithStyle()
                }
                return cell
            } else {
                let cell = tableView.dequeueReusableCell(withClass: CalendarTotalCell.self)
                cell.model = totalModel
                cell.refreshBlock = { [weak self] in
                    guard let self = self else { return }
                    self.customTableView.si.reloadDataWithStyle()
                }
                return cell
            }

        } else {
            
            let cell = tableView.dequeueReusableCell(withClass: DragLigthTableCell.self)
            cell.recordsArray = self.recordsArray
            return cell
        }
    }

    func tableView(_ tableView: UITableView, heightForRowAt indexPath: IndexPath) -> CGFloat {
        if indexPath.section == 0  {
            if indexPath.row == 0 {
                return CalendarPlayVC.headerHeight * 0.87
            } else if indexPath.row == 1 {

                if continuModel.unSucessClose == true || continuModel.id.count == 0 {
                    return 0.0
                } else {
                    return CalendarContinuousCell.cellHeight(model: continuModel)
                }
   
            } else {
                if totalModel.id.count == 0 {
                    return 0.0
                } else {
                    return CalendarTotalCell.cellHeight()
                }
               
            }
            
        } else {
            return DragLigthTableCell.cellHeight(recordsArray: self.recordsArray)
        }
    }
    
    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        
        tableView.deselectRow(at: indexPath, animated: true)
        
    }

}

extension CalendarPlayVC: UIScrollViewDelegate {

    func scrollViewDidScroll(_ scrollView: UIScrollView) {
        

        let offsetY = scrollView.contentOffset.y
        let sectionHeaderY = NavBarHeight - customNavBarView.leftButton.bottom + 14

        // 定义起始颜色和结束颜色
        let startColor = UIColor.white
        let endColor = UIColor.black
        // 计算偏移比例，使颜色在偏移时进行渐变
        let colorPercentage = min(max(offsetY / sectionHeaderY, 0), 1)
        // 使用线性插值计算渐变色
        let interpolatedColor = UIColor.interpolateColor(fromColor: startColor, toColor: endColor, progress: colorPercentage)

        fakeNavView.backgroundColor = UIColor.adapterColor("#FFFFFF", offsetY/sectionHeaderY)
        //            fakeNavView.titleLabel.textColor = UIColor.adapterColor("#000000", offsetY/sectionHeaderY)
        fakeNavView.rightButton.setTitleColor(interpolatedColor, for: .normal)
        fakeNavView.leftButton.setImage(R.image.global_back()?.si.imageWithTintColor(color: interpolatedColor), for: .normal)

        if scrollView.contentOffset.y <= 0 {
            scrollView.contentOffset.y = 0
        }

    }
}

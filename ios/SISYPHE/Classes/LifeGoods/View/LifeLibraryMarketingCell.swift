//
//  LifeLibraryMarketingView.swift
//  SISYPHE
//
//  Created by blank on 2023/4/12.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//
import let SiSYPHEBase.kMargin
import let SiSYPHEBase.QWidthScreen
import UIKit


/// 营销

class LifeLibraryMarketingCell: UITableViewCell {
       
    static let height:CGFloat = 212.0/343.0*(QWidthScreen - kMargin*2)+kMargin+2

    var selectGoodsItmeBlock:((LifeLibraryFloorRecommendListModel) -> Void)?

    var data:LifeLibraryFloorModel = LifeLibraryFloorModel() {
        didSet {
            if oldValue == data {
                return
            }
            if oldValue.recommendList.count != data.recommendList.count {
                self.layout.minimumInteritemSpacing = LifeLibraryMarketingSubCell.getSpace(count: data.recommendList.count)
                let width = LifeLibraryMarketingSubCell.getWidth(count: data.recommendList.count)*CGFloat(data.recommendList.count) + LifeLibraryMarketingSubCell.getSpace(count: data.recommendList.count)*CGFloat(data.recommendList.count - 1) + 12
                self.collectionView.snp.updateConstraints { make in
                    make.width.equalTo(min(QWidthScreen - kMargin*2, width))
                }
            }
            self.bgImageView.si.loadImagePath(path: data.bgImgUrl)
            collectionView.reloadData()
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
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.selectionStyle = .none
        clipsToBounds = true
        self.contentView.addSubview(bgImageView)
        self.contentView.addSubview(collectionView)
        viewLayout()
    }
    
    func viewLayout() {
        
        bgImageView.snp.makeConstraints { make in
            make.left.equalTo(kMargin)
            make.right.equalTo(-kMargin)
            make.bottom.equalToSuperview()
            make.top.equalToSuperview().offset(kMargin+2)
            make.height.equalTo(LifeLibraryMarketingCell.height-kMargin)
        }
    
        collectionView.snp.makeConstraints { make in
            make.left.equalTo(bgImageView)
            make.width.equalTo(0)
            make.bottom.equalToSuperview().offset(-20)
            make.height.equalTo(LifeLibraryMarketingSubCell.height)
        }
        
    }
    
    private lazy var bgImageView = UIImageView().then { view in
        view.backgroundColor = .white
        view.contentMode = .scaleAspectFill
        view.si.viewRadius(6)
        view.isUserInteractionEnabled = true
    }
    
    private lazy var layout: HorizontalLeftAlignmentLayout = {
        let layout = HorizontalLeftAlignmentLayout()
        layout.scrollDirection = .horizontal
//        layout.sectionInset = UIEdgeInsets(top: 0, left: 0, bottom: 0, right: 0)
        layout.minimumInteritemSpacing = LifeLibraryMarketingSubCell.getSpace(count: 1)
        return layout
    }()
    
    private lazy var collectionView: UICollectionView = {
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: self.layout)
        collectionView.backgroundColor = .clear
        collectionView.register(cellWithClass: LifeLibraryMarketingSubCell.self)
        collectionView.dataSource = self
        collectionView.delegate = self
        collectionView.showsHorizontalScrollIndicator = false
        collectionView.contentInset = UIEdgeInsets(top: 0, left: 12, bottom: 0, right: 0)
//        collectionView.isScrollEnabled = false
        return collectionView
    }()
}

extension LifeLibraryMarketingCell: UICollectionViewDataSource, UICollectionViewDelegateFlowLayout {
    func numberOfSections(in collectionView: UICollectionView) -> Int {
        return 1
    }

    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        return data.recommendList.count
    }

    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        let cell = collectionView.dequeueReusableCell(withClass: LifeLibraryMarketingSubCell.self, for: indexPath)
        cell.data =  self.data.recommendList[indexPath.row]
        return cell
    }

    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, sizeForItemAt indexPath: IndexPath) -> CGSize {
        return CGSize(width: LifeLibraryMarketingSubCell.getWidth(count: self.data.recommendList.count), height: LifeLibraryMarketingSubCell.height)
    }
    
    func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        self.selectGoodsItmeBlock?(self.data.recommendList[indexPath.row])
    }
}

class LifeLibraryMarketingSubCell: UICollectionViewCell {
    
    class func getSpace(count: Int) -> CGFloat {
        if count == 1 {
            return 12
        } else if count == 2 {
            return 12
        } else if count == 3 {
            return 12
        } else if count >= 4 {
            return 8
        }
        return 0
    }
    
    class func getWidth(count: Int) -> CGFloat {
        if count == 1 {
            return (QWidthScreen - kMargin*2 - 12*2 - 12)/2
        } else if count == 2 {
            return (QWidthScreen - kMargin*2 - 12*2 - 12)/2
        } else if count == 3 {
            return (QWidthScreen - kMargin*2 - 12*2  - 12*2)/3
        } else if count >= 4 {
            return (QWidthScreen - kMargin*2 - 12 - 8*2 - 36)/3
        }
        return 0
    }
    
    var data:LifeLibraryFloorRecommendListModel = LifeLibraryFloorRecommendListModel() {
        didSet {
            if oldValue == data {
                return
            }
            self.bgImageView.si.loadImagePath(path: data.imgUrl)
        }
    }
    
    static let height:CGFloat = 102.fit
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        layoutUI()
    }
    
    required init?(coder: NSCoder) {
        super.init(coder: coder)
        layoutUI()
    }
    
    private func layoutUI() {
        self.contentView.addSubview(bgImageView)
        bgImageView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets.zero)
        }
    }
    
    private lazy var bgImageView = UIImageView().then { view in
        view.backgroundColor = .white
        view.si.viewRadius(6)
        view.contentMode = .scaleToFill
    }
    
}

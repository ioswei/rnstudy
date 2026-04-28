//
//  SImagePickerController.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/5/7.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import Lantern
import Photos
import PhotosUI
import protocol RxSwift.ReactiveCompatible
import UIKit

class SImagePickerController: SBaseViewController {
    lazy var collectionView: UICollectionView = {
        let layout = UICollectionViewFlowLayout()
        layout.sectionInset = UIEdgeInsets(top: 2, left: 2, bottom: 2, right: 2)
        layout.itemSize = SImageCell.size
        layout.minimumLineSpacing = 2
        layout.minimumInteritemSpacing = 2
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.backgroundColor = .white
        collectionView.alwaysBounceVertical = true
        collectionView.contentInset = UIEdgeInsets(top: 0, left: 0, bottom: SImagePickerToolBar.height, right: 0)
        collectionView.register(cellWithClass: SImageCell.self)
        collectionView.dataSource = self
        collectionView.delegate = self
        return collectionView
    }()

    lazy var toolBar = SImagePickerToolBar().then { view in
        view.previewButton.rx.tap.subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            let images = self.selectedCells.map { cell in
                cell.imageView.image ?? UIImage()
            }
            let lantern = Lantern()
            lantern.numberOfItems = { images.count }
            lantern.reloadCellAtIndex = { context in
                let browserCell = context.cell as? LanternImageCell
                browserCell?.imageView.image = images[context.index]
            }
            lantern.show()
        }).disposed(by: self.rx.disposeBag)
        view.sendButton.rx.tap.subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            self.selectionClosure?(self.selections)
            self.navigationController?.dismiss(animated: true)
        }).disposed(by: self.rx.disposeBag)
    }

    lazy var result = PHFetchResult<PHAsset>()
    let imageManager = PHImageManager.default()
    let requestOptions = PHImageRequestOptions().then { options in
        options.deliveryMode = .highQualityFormat
        options.isSynchronous = false
        options.isNetworkAccessAllowed = true
        options.resizeMode = .none
    }

    static var requested = false

    lazy var selections = [PHAsset]()
    private lazy var selectedCells = [SImageCell]()

    private var selectionClosure: (([PHAsset]) -> Void)?

    override func viewDidLoad() {
        super.viewDidLoad()
        self.customNavBarView.leftButton.isHidden = true
        self.customTitle = "所有照片"
        self.customRightTitle = "取消"

        self.view.addSubview(self.collectionView)
        self.collectionView.snp.makeConstraints { maker in
            maker.leading.trailing.bottom.equalToSuperview()
            maker.top.equalTo(self.customNavBarView.snp.bottom)
        }

        self.view.addSubview(self.toolBar)
        self.toolBar.snp.makeConstraints { maker in
            maker.leading.trailing.bottom.equalToSuperview()
            maker.height.equalTo(SImagePickerToolBar.height)
        }

        let options = PHFetchOptions()
        options.sortDescriptors = [NSSortDescriptor(key: "creationDate", ascending: false)]
        self.result = PHAsset.fetchAssets(with: .image, options: options)
        self.collectionView.reloadData()
    }

    override func rightAction() {
        self.navigationController?.dismiss(animated: true)
    }

    func updateToolBar() {
        let count = self.selections.count
        if count > 0 {
            self.toolBar.previewButton.isEnabled = true
            self.toolBar.previewButton.setTitle("    预览 (\(count))    ", for: .normal)
            self.toolBar.sendButton.isEnabled = true
            self.toolBar.sendButton.setTitle("    发送 (\(count))    ", for: .normal)
        } else {
            self.toolBar.previewButton.isEnabled = false
            self.toolBar.previewButton.setTitle("    预览    ", for: .normal)
            self.toolBar.sendButton.isEnabled = false
            self.toolBar.sendButton.setTitle("    发送    ", for: .normal)
        }
    }

    class func present(from viewController: UIViewController, selectionComplete: (([PHAsset]) -> Void)?) {
        PHPhotoLibrary.requestAuthorization { status in
            switch status {
            case .authorized, .limited:
                DispatchQueue.main.async {
                    let options = PHFetchOptions()
                    options.sortDescriptors = [NSSortDescriptor(key: "creationDate", ascending: false)]
                    let count = PHAsset.fetchAssets(with: .image, options: options).count
                    if count > 0 {
                        let imagePickerController = SImagePickerController()
                        imagePickerController.selectionClosure = selectionComplete
                        let navigationController = imagePickerController.si.addNavigation()
                        navigationController.modalPresentationStyle = .overCurrentContext
                        viewController.present(navigationController, animated: true)
                    } else {
                        if self.requested {
                            if #available(iOS 14, *) {
                                PHPhotoLibrary.shared().presentLimitedLibraryPicker(from: viewController)
                            }
                        }
                    }
                    self.requested = true
                }
            default:
                break
            }
        }
    }
}

extension SImagePickerController: UICollectionViewDataSource, UICollectionViewDelegateFlowLayout {
    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        return self.result.count
    }

    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        let cell = collectionView.dequeueReusableCell(withClass: SImageCell.self, for: indexPath)
        if cell.tag != 0 {
            self.imageManager.cancelImageRequest(PHImageRequestID(Int32(cell.tag)))
        }
        let asset = self.result.object(at: indexPath.item)
        cell.tag = Int(self.imageManager.requestImage(for: asset,
                                                      targetSize: SImageCell.size,
                                                      contentMode: .aspectFill,
                                                      options: self.requestOptions,
                                                      resultHandler: { result, _ in
                                                          cell.imageView.image = result
                                                      }))
        if self.selections.contains(asset) {
            cell.selectionButton.isSelected = true
            if let index = self.selections.firstIndex(of: asset) {
                cell.selectionButton.setTitle("\(index + 1)", for: .selected)
            }
        } else {
            cell.selectionButton.isSelected = false
        }

        cell.selectionClosure = { [weak self] actionCell in
            guard let self = self, let index = self.collectionView.indexPath(for: actionCell)?.item else { return }
            if !actionCell.selectionButton.isSelected && self.selections.count >= 6 {
                QToast(message: "每次最多可发送六张图片")
                return
            }
            let asset = self.result.object(at: index)
            actionCell.selectionButton.isSelected = !actionCell.selectionButton.isSelected
            if actionCell.selectionButton.isSelected {
                self.selections.append(asset)
                self.selectedCells.append(actionCell)
                actionCell.selectionButton.setTitle("\(self.selections.count)", for: .selected)
            } else {
                actionCell.selectionButton.setTitle(nil, for: .normal)
                if let firstIndex = self.selections.firstIndex(of: asset) {
                    self.selections.remove(at: firstIndex)
                    self.selectedCells.remove(at: firstIndex)
                    for (selectedIndex, selectedCell) in self.selectedCells.enumerated() {
                        selectedCell.selectionButton.setTitle("\(selectedIndex + 1)", for: .selected)
                    }
                }
            }
            self.updateToolBar()
        }
        return cell
    }

    func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        guard let cell = collectionView.cellForItem(at: indexPath) as? SImageCell,
              let image = cell.imageView.image else { return }
        let lantern = Lantern()
        lantern.numberOfItems = { 1 }
        lantern.reloadCellAtIndex = { context in
            let browserCell = context.cell as? LanternImageCell
            browserCell?.imageView.image = image
        }
        lantern.transitionAnimator = LanternSmoothZoomAnimator(transitionViewAndFrame: { _, destinationView -> LanternSmoothZoomAnimator.TransitionViewAndFrame? in
            let transitionView = UIImageView(image: image)
            transitionView.contentMode = .scaleAspectFill
            transitionView.clipsToBounds = true
            let thumbnailFrame = cell.imageView.convert(cell.imageView.bounds, to: destinationView)
            return (transitionView, thumbnailFrame)
        })
        lantern.show()
    }
}

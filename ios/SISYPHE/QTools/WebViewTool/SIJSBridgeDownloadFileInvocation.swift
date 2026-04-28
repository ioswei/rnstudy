//
//  SIJSBridgeDownloadFileInvocation.swift
//  SISYPHE
//
//  Created by LuoHuanyu on 2024/7/31.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import Photos
import SiSJSBridge

final class SIJSBridgeDownloadFileInvocation: SiSJSBridgeInvocation {
    enum FileTypes: String {
        case image
        case video
        case file
    }
    
    override func invoke(withParameters parameters: [AnyHashable: Any]?) {
        guard let urlString = parameters?["url"] as? String,
              let url = URL(string: urlString),
              let t = parameters?["type"] as? String,
              let type = FileTypes(rawValue: t)
        else {
            fail(withValues: nil, completed: true)
            return
        }
        
        let showLoading = parameters?["showLoading"] as? Bool ?? false
        let ext = parameters?["ext"] as? String ?? url.pathExtension

        switch type {
        case .image:
            downloadImage(at: url)
        case .video:
            downloadVideo(at: url, ext: ext)
        case .file:
            downloadFile(at: url, ext: ext)
        }
            
        if showLoading {
            QLoadActivity.share.loading()
        }
    }
    
    override func fail(withValues values: [AnyHashable: Any]?, completed: Bool) {
        super.fail(withValues: values, completed: completed)
        QLoadActivity.share.dismiss()
    }
    
    override func finish(withValues values: [AnyHashable: Any]?, completed: Bool) {
        super.finish(withValues: values, completed: completed)
        QLoadActivity.share.dismiss()
    }
    
    func downloadImage(at url: URL) {
        let MediaSaver = MediaSaver(bridge: self)
        URLSession.shared.dataTask(with: url) { data, _, _ in
            if let data = data, let image = UIImage(data: data) {
                MediaSaver.writeToPhotoAlbum(image: image)
            } else {
                self.fail(withValues: nil, completed: true)
            }
        }.resume()
    }
    
    func downloadVideo(at url: URL, ext: String? = nil) {
        let MediaSaver = MediaSaver(bridge: self)
        URLSession.shared.downloadTask(with: url) { location, _, _ in
            if let location = location {
                let ext = ext ?? url.pathExtension
                if let fileName = url.lastPathComponent.deletingPathExtension.appendingPathExtension(ext) {
                    let newLocation = location.deletingLastPathComponent().appendingPathComponent(fileName)
                    try? FileManager.default.moveItem(at: location, to: newLocation)
                    MediaSaver.writeVideoToPhotoAlbum(videoURL: newLocation)
                } else {
                    self.fail(withValues: nil, completed: true)
                }
            } else {
                self.fail(withValues: nil, completed: true)
            }
        }.resume()
    }
    
    func downloadFile(at url: URL, ext: String? = nil) {
        let downloadTask = URLSession.shared.downloadTask(with: url) { location, _, _ in
            if let location = location {
                DispatchQueue.main.async {
                    let fileName = url.lastPathComponent
                    if let ext = ext {
                        let newFileName = (fileName as NSString).deletingPathExtension + ".\(ext)"
                        let newLocation = location.deletingLastPathComponent().appendingPathComponent(newFileName)
                        try? FileManager.default.moveItem(at: location, to: newLocation)
                        self.shareFile(at: newLocation, name: newFileName)
                    } else {
                        self.shareFile(at: location, name: fileName)
                    }
                }
            } else {
                self.fail(withValues: nil, completed: true)
            }
        }
        downloadTask.resume()
    }
    
    func shareFile(at location: URL, name: String) {
        let activityVC = UIActivityViewController(activityItems: [location], applicationActivities: nil)
        activityVC.completionWithItemsHandler = { _, completed, _, _ in
            if completed {
                self.finish(withValues: nil, completed: true)
            } else {
                self.fail(withValues: nil, completed: true)
            }
        }
        webViewController().present(activityVC, animated: true, completion: nil)
    }
}

final class MediaSaver: NSObject {
    var bridge: SIJSBridgeDownloadFileInvocation?
    
    init(bridge: SIJSBridgeDownloadFileInvocation? = nil) {
        self.bridge = bridge
    }
    
    func writeVideoToPhotoAlbum(videoURL: URL) {
        PHPhotoLibrary.shared().performChanges({
            PHAssetChangeRequest.creationRequestForAssetFromVideo(atFileURL: videoURL)
        }) { saved, _ in
            DispatchQueue.main.async {
                self.handleResult(saved)
            }
        }
    }
    
    func writeToPhotoAlbum(image: UIImage) {
        UIImageWriteToSavedPhotosAlbum(image, self, #selector(saveCompleted), nil)
    }

    @objc func saveCompleted(_ image: UIImage, didFinishSavingWithError error: Error?, contextInfo: UnsafeRawPointer) {
        handleResult(error == nil)
    }
    
    func handleResult(_ success: Bool) {
        if success {
            bridge?.finish(withValues: nil, completed: true)
            QToast(message: "保存成功")
        } else {
            bridge?.fail(withValues: nil, completed: true)
            QToast(message: "保存失败")
        }
    }
}

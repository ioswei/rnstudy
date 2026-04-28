//
//  DebugSettingsView.swift
//  SISYPHE
//
//  Created by LuoHuanyu on 2024/6/28.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

#if DEBUG
import FLEX
import PulseUI
import class SiSYPHEOCLegacy.FHHFPSIndicator
import SiSYPHEUrlRoutes
import SwiftUI
import UIKit

extension DebugSettingsView {
    static var isShowing = false
    
    @discardableResult
    static func show() -> Bool {
        if DebugSettingsView.isShowing {
            return false
        }
        let view = DebugSettingsView()
        let host = DebugHostViewController(rootView: view)
        
        if DebugSettings.shared.debugViewPresentation == .sheet {
            host.rootView.dismissHandler = { completion in
                host.dismiss(animated: true, completion: completion)
            }
            host.rootView.host = host
            let controller = UINavigationController(rootViewController: host)
            isShowing = true
            QLink.link(controller, false, false)
        } else {
            host.rootView.dismissHandler = { _ in
                host.navigationController?.popViewController(animated: true)
            }
            host.rootView.host = host
            isShowing = true
            QLink.link(host)
        }
        
        return true
    }
}

class DebugHostViewController<Content: View>: UIHostingController<Content> {
    override func viewDidLoad() {
        super.viewDidLoad()
        title = "Debug Settings"
        if DebugSettings.shared.debugViewPresentation == .sheet {
            navigationItem.rightBarButtonItem = UIBarButtonItem(systemItem: .close, primaryAction: UIAction(handler: { _ in
                self.dismiss(animated: true, completion: nil)
            }))
        }
    }
    
    override func viewWillAppear(_ animated: Bool) {
        super.viewWillAppear(animated)
        if DebugSettings.shared.debugViewPresentation == .navigation {
            navigationController?.setNavigationBarHidden(false, animated: true)
        }
    }
    
    @objc func close() {
        dismiss(animated: true, completion: nil)
    }
}

typealias DismissCompletionHandler = () -> Void

struct DebugSettingsView: View {
    @State var settings: DebugSettings = .shared
    
    var dismissHandler: ((DismissCompletionHandler?) -> Void)?
    
    var host: UIHostingController<DebugSettingsView>?
    
    @State var isPulseSheetPresented = false
    
    @State var searchText = ""
    
    var filteredPaths: [SiSYPHEURLPathMap] {
        if searchText.isEmpty {
            return SiSYPHEURLPathMap.allCases
        } else {
            return SiSYPHEURLPathMap.allCases.filter { $0.rawValue.contains(searchText) || $0.description.contains(searchText) }
        }
    }
    
    @AppStorage("DebugSettingsView.reactNativeModuleName") var reactNativeModuleName: String = "ReactNativeDemo"
    
    @AppStorage("DebugSettingsView.reactNativeInitialProps") var reactNativeInitialProps: String = ""
    
    @AppStorage("DebugSettingsView.h5DebugURL") var h5DebugURL: String = "\(QHostConfig.webShareMainDomain)app-debug.html"
        
    var body: some View {
        Form {
            Section(header: Text("传送门")) {
                Button(action: {
                    showJumpViewContoller()
                }) {
                    Label("快捷传送", systemImage: "arrow.right.circle")
                }
                VStack(alignment: .leading) {
                    Button(action: {
                        let toolsVC = SIWebviewToolVC()
                        toolsVC.url = h5DebugURL
                        let navModel = SIJSBridgeShowNavModel(topCase: .top)
                        toolsVC.showNavModel = navModel
                        toolsVC.isBottomSafeAreaEnabled = true
                        showUIKitViewContoller(toolsVC)
                    }) {
                        Label("H5调试", systemImage: "safari")
                    }
                    if #available(iOS 16.0, *) {
                        TextField("H5 URL", text: $h5DebugURL, axis: .vertical)
                            .lineLimit(1...5)
                            .textFieldStyle(.roundedBorder)
                    } else {
                        TextField("H5 URL", text: $h5DebugURL)
                            .textFieldStyle(.roundedBorder)
                    }
                }

                Button(action: {
                    showUIKitViewContoller(ReactNativeManger.shared.makeTestViewController())
                }) {
                    Label("React Native 调试", systemImage: "circle.grid.2x2.fill")
                }
                /// Pulse Console sheet
                Button(action: {
                    isPulseSheetPresented = true
                }) {
                    Label("Pulse Console", systemImage: "network")
                }
                
                NavigationLink {
                    if #available(iOS 15.0, *) {
                        List {
                            ForEach(filteredPaths) { path in
                                Button {
                                    routeToURL(path.rawValue)
                                } label: {
                                    Text(path.description)
                                }
                            }
                        }
                        .searchable(text: $searchText)
                        .navigationTitle("路由表")
                    } else {
                        List {
                            ForEach(SiSYPHEURLPathMap.allCases) { path in
                                Button {
                                    routeToURL(path.rawValue)
                                } label: {
                                    Text(path.description)
                                }
                            }
                        }
                        .navigationTitle("路由表")
                    }
                } label: {
                    Label("路由表", systemImage: "link")
                }
                
                NavigationLink {
                    LottieDebugView()
                } label: {
                    Label("Lottie", systemImage: "play.rectangle")
                }
                
                Button(action: {
                    let navigationController = UINavigationController(rootViewController: makeChatViewController())
                    navigationController.setNavigationBarHidden(true, animated: false)
                    navigationController.modalPresentationStyle = .fullScreen
                    host?.navigationController?.present(navigationController, animated: true)
                }) { 
                    Label("AI Chat", systemImage: "bubble.left")
                }
            }
            
            if #available(iOS 16.0, *) {
                Section {
                    ZStack(alignment: .trailing) {
                        TextField("React Native Module", text: $reactNativeModuleName)
                            .onSubmit {
                                showReactNativeViewController(reactNativeModuleName)
                            }
                        Button(action: {
                            showReactNativeViewController(reactNativeModuleName)
                        }) {
                            Image(systemName: "arrow.right.circle.fill")
                        }
                    }
                    TextField("Initial Props", text: $reactNativeInitialProps, axis: .vertical)
                        .textFieldStyle(.roundedBorder)
                        .lineLimit(5...10)
                } header: {
                    Text("RN页面任意门")
                } footer: {
                    Text("输入React Native模块名，回车提交跳转")
                }
            }
            
            Section(header: Text("工具")) {
                Button(action: {
                    FLEXManager.shared.toggleExplorer()
                }) {
                    Label("FLEX", systemImage: "f.square")
                }
                Button(action: {
                    if FHHFPSIndicator.shared()?.isShowingFps() ?? false {
                        FHHFPSIndicator.shared()?.hide()
                    } else {
                        FHHFPSIndicator.shared()?.show()
                    }
                }) {
                    Label("FPS", systemImage: "waveform.path.ecg")
                }
                Toggle(isOn: $settings.isPulseEnabled) {
                    Label("Pulse", systemImage: "network")
                }
                Toggle(isOn: $settings.isDoraemonEnabled) {
                    Label("Doraemon", systemImage: "d.circle")
                }
                Toggle(isOn: $settings.isInjectionEnabled) {
                    Label("Injection", systemImage: "i.circle")
                }
                Toggle(isOn: $settings.isNetworkLogEnabled) {
                    Label("控制台网络日志", systemImage: "dock.rectangle")
                }
            }
            
            Section {
                Picker(selection: $settings.environment) {
                    ForEach(DebugSettings.Environment.allCases) { environment in
                        Text(environment.description).tag(environment)
                    }
                } label: {
                    Label("环境", systemImage: "cube.transparent")
                }
            }
            
            Section(header: Text("本页面设置")) {
                Picker(selection: $settings.debugViewPresentation) {
                    ForEach(DebugSettings.DebugViewPresentation.allCases) { presentation in
                        Text(presentation.description).tag(presentation)
                    }
                } label: {
                    Label("打开方式", systemImage: "apps.iphone")
                }
                Toggle(isOn: $settings.isShakeEnabled) {
                    Label("摇一摇", systemImage: "iphone.radiowaves.left.and.right")
                }
            }
            
            Section(header: Text("Build Info")) {
                HStack {
                    Label("Git Branch", systemImage: "arrow.triangle.branch")
                    Spacer()
                    Text(buildInfo.gitBranch)
                        .foregroundColor(.secondary)
                }
                NavigationLink {
                    List {
                        Section(header: Text("最近提交")) {
                            ForEach(buildInfo.gitLog.components(separatedBy: "\n"), id: \.self) { log in
                                Text(log)
                            }
                        }
                        if !buildInfo.gitStatus.isEmpty {
                            Section(header: Text("本地更改")) {
                                ForEach(buildInfo.gitStatus.components(separatedBy: "\n"), id: \.self) { commit in
                                    Text(commit)
                                }
                            }
                        }
                    }
                    .navigationTitle("Git Log")
                } label: {
                    HStack {
                        Label("Git Log", systemImage: "doc.text")
                        Spacer()
                        Text(buildInfo.gitLog.components(separatedBy: "\n").first ?? "Unknown")
                            .foregroundColor(.secondary)
                    }
                }
                HStack {
                    Label("Build Time", systemImage: "calendar")
                    Spacer()
                    Text(buildInfo.buildTime)
                        .foregroundColor(.secondary)
                }
                HStack {
                    Label("macOS", systemImage: "desktopcomputer")
                    Spacer()
                    Text(buildInfo.macOS)
                        .foregroundColor(.secondary)
                }
                HStack {
                    Label("Mac Name", systemImage: "desktopcomputer")
                    Spacer()
                    Text(buildInfo.macName)
                        .foregroundColor(.secondary)
                }
                HStack {
                    Label("Xcode", systemImage: "hammer")
                    Spacer()
                    Text(buildInfo.xcode)
                        .foregroundColor(.secondary)
                }
            }
        }
        .sheet(isPresented: $isPulseSheetPresented) {
            NavigationView {
                ConsoleView()
            }
        }
        .onDisappear {
            DebugSettings.shared = settings
            DebugSettingsView.isShowing = false
        }
    }
    
    func showUIKitViewContoller(_ viewController: UIViewController) {
        if settings.debugViewPresentation == .sheet {
            dismissHandler? {
                QLink.link(viewController)
            }
        } else {
            host?.navigationController?.setNavigationBarHidden(true, animated: true)
            QLink.link(viewController)
        }
    }
    
    func showReactNativeViewController(_ module: String) {
        if settings.debugViewPresentation == .sheet {
            dismissHandler? {
                QLink.link(ReactNativeHybridViewController(module: module, initialProperties: reactNativeInitialProps.dictionaryValue))
            }
        } else {
            QLink.link(ReactNativeHybridViewController(module: module, initialProperties: reactNativeInitialProps.dictionaryValue))
        }
    }
    
    func showJumpViewContoller() {
        if settings.debugViewPresentation == .sheet {
            dismissHandler? {
                if let delegate = UIApplication.shared.delegate as? AppDelegate {
                    delegate.fastJumpClick()
                }
            }
        } else {
            host?.navigationController?.setNavigationBarHidden(true, animated: true)
            if let delegate = UIApplication.shared.delegate as? AppDelegate {
                delegate.fastJumpClick()
            }
        }
    }
    
    struct BuildInfo: Codable {
        var gitBranch: String
        var gitLog: String
        var gitCommit: String
        var gitStatus: String
        var buildTime: String
        var macOS: String
        var macName: String
        var xcode: String
    }
    
    /// 读取plist内容
    var buildInfo: BuildInfo {
        guard let path = Bundle.main.path(forResource: "Build", ofType: "plist"),
              let data = FileManager.default.contents(atPath: path),
              let info = try? PropertyListDecoder().decode(BuildInfo.self, from: data)
        else {
            return BuildInfo(gitBranch: "Unknown", gitLog: "Unknown", gitCommit: "Unknown", gitStatus: "Unknown", buildTime: "Unknown", macOS: "Unknown", macName: "Unknown", xcode: "Unknown")
        }
        return info
    }
}

extension String {
    var dictionaryValue: [String: Any] {
        guard let data = data(using: .utf8),
              let dictionary = try? JSONSerialization.jsonObject(with: data, options: .mutableContainers) as? [String: Any]
        else {
            return [:]
        }
        return dictionary
    }
}

#Preview {
    NavigationView {
        DebugSettingsView()
    }
}

#endif

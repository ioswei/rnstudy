//
//  SpeechRecognizer.swift
//  Pods
//
//  Created by LuoHuanyu on 2024/11/11.
//

#if !targetEnvironment(simulator)
import Foundation
import Speech
import AVFoundation
import Accelerate

class SpeechRecognizer: NSObject, ObservableObject {
    
    static let shared = SpeechRecognizer()

    private let audioEngine = AVAudioEngine()
    private let speechRecognizer = SFSpeechRecognizer(locale: Locale(identifier: "zh-CN"))
    private var recognitionRequest: SFSpeechAudioBufferRecognitionRequest?
    private var recognitionTask: SFSpeechRecognitionTask?
    private var fftSetup: FFTSetup?
    
    @Published var transcribedText: String = ""
    @Published var inputVolume: Float = 0.0
    
    override init() {
        super.init()
        requestAuthorization()
    }
    
    // 请求用户授权
    private func requestAuthorization() {
        SFSpeechRecognizer.requestAuthorization { status in
            DispatchQueue.main.async {
                switch status {
                case .authorized:
                    print("用户已授权语音识别")
                case .denied:
                    print("用户拒绝授权")
                case .restricted:
                    print("设备不支持语音识别")
                case .notDetermined:
                    print("未决定是否授权")
                @unknown default:
                    fatalError("未知的授权状态")
                }
            }
        }
    }
    
    // 开始录音并识别
    func startRecording() {
        // 取消当前识别任务
        if recognitionTask != nil {
            recognitionTask?.cancel()
            recognitionTask = nil
        }
        
        // 配置音频会话
        do {
            let audioSession = AVAudioSession.sharedInstance()
            try audioSession.setCategory(.record, mode: .measurement, options: [.duckOthers])
            try audioSession.setActive(true, options: .notifyOthersOnDeactivation)
            try audioSession.setAllowHapticsAndSystemSoundsDuringRecording(true)
        } catch {
            print("无法配置音频会话: \(error.localizedDescription)")
            return
        }
        
        // 创建识别请求
        recognitionRequest = SFSpeechAudioBufferRecognitionRequest()
        if #available(iOS 16, *) {
            recognitionRequest?.addsPunctuation = true
        } else {
            // Fallback on earlier versions
        }
        guard let recognitionRequest = recognitionRequest else {
            fatalError("无法创建识别请求")
        }
        
        recognitionRequest.shouldReportPartialResults = true
        
        // 启动识别任务
        recognitionTask = speechRecognizer?.recognitionTask(with: recognitionRequest) { [weak self] result, error in
            guard let self = self else { return }
            if let error {
                print("识别错误: \(error.localizedDescription)")
            } else if let result = result {
                // 更新识别文本
                self.transcribedText = result.bestTranscription.formattedString
            }
            
            if error != nil || result?.isFinal == true {
                self.audioEngine.stop()
                self.audioEngine.inputNode.removeTap(onBus: 0)
                self.recognitionRequest = nil
                self.recognitionTask = nil
            }
        }
        
        // 配置音频引擎并添加音量检测
        let inputNode = audioEngine.inputNode
        let recordingFormat = inputNode.outputFormat(forBus: 0)
        
        inputNode.removeTap(onBus: 0)
        inputNode.installTap(onBus: 0, bufferSize: 1024, format: recordingFormat) { [weak self] buffer, _ in
            self?.updateVolume(buffer: buffer)
            self?.recognitionRequest?.append(buffer)
        }
        
        audioEngine.prepare()
        
        do {
            try audioEngine.start()
        } catch {
            print("无法启动音频引擎: \(error.localizedDescription)")
        }
    }
    
    // 停止录音
    func stopRecording() {
        audioEngine.stop()
        recognitionRequest?.endAudio()
        recognitionTask?.cancel()
    }
    
    // 计算音量
    private func updateVolume(buffer: AVAudioPCMBuffer) {
        guard let channelData = buffer.floatChannelData?.pointee else { return }
        let frameLength = Int(buffer.frameLength)
        
        // 计算均方根值 (RMS)
        var rms: Float = 0.0
        vDSP_measqv(channelData, 1, &rms, vDSP_Length(frameLength))
        rms = sqrt(rms)
        
        // 转换为分贝 (dB)
        let db = 20 * log10(rms)
        
        DispatchQueue.main.async {
            self.inputVolume = max(0, db + 80) / 80 // 将分贝值归一化为 0 到 1 的范围
        }
    }
}

#endif

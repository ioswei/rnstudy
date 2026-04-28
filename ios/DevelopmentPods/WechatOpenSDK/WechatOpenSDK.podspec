Pod::Spec.new do |s|
  s.name = "WechatOpenSDK"
  s.version = "2.0.4"
  s.summary = "Includes the following WeChat features: Share to Moments, Log In via WeChat, Save to Favorites, WeChat Pay, etc."
  s.description = "This SDK may be used to invoke WeChat features including Share to Moments, Log In via WeChat, Save to Favorites, and WeChat Pay."
  s.homepage = "https://mp.weixin.qq.com"
  s.license = { :type => "Copyright", :text => " Copyright 2020 tencent.com. All rights reserved.\n" }
  s.author = { "tencent" => "weixin-open@qq.com" }
  s.source = { :git => 'https://github.com/your-username/WechatOpenSDK.git', :tag => s.version.to_s }
  s.platform = :ios, '13.0'
  s.requires_arc = false
  s.source_files = "OpenSDK2.0.4/*.{h,m}"
  s.vendored_libraries = "OpenSDK2.0.4/libWechatOpenSDK.a"
#  s.static_framework = true
  s.frameworks = ["Security", "UIKit", "CoreGraphics", "WebKit"]
  s.libraries = ["z", "sqlite3.0", "c++"]
  s.pod_target_xcconfig = { "EXCLUDED_ARCHS[sdk=iphonesimulator*]" => "arm64", "DEFINES_MODULE" => "YES"}
  s.user_target_xcconfig = { "EXCLUDED_ARCHS[sdk=iphonesimulator*]" => "arm64" }
end

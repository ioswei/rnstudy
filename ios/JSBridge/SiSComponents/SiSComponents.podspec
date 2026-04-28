Pod::Spec.new do |s|
  
  s.name         = "SiSComponents"
  s.version      = "1.3.6"
  s.summary      = "SiSComponents 通用组件"
  s.description  = <<-DESC
                    SiSComponents - 通用组件
                    DESC
  s.homepage     = "https://git.code.oa.com/wspd_ep-iOS/SiSComponents"
  s.license      = { :type => "", :file => "LICENSE" }
  s.author       = { "kloudzliang" => "kloudzliang@SiSYPHE.com" }
    
  s.ios.deployment_target = "8.0"
  s.osx.deployment_target = "10.10"
  
  s.source       = { :git => "https://git.code.oa.com/wspd_ep-iOS/SiSComponents.git", :tag => s.version.to_s }
  s.requires_arc = true
  
  s.frameworks   = "Foundation", "CoreFoundation"
  s.libraries    = "c", "c++"
  
  s.subspec "SiSFoundation" do |ss|
    ss.source_files = "SiSComponents/SiSFoundation/**/*.{h,m,mm}"
    ss.public_header_files = "SiSComponents/SiSFoundation/**/*.h"
    ss.ios.deployment_target = "8.0"
    ss.osx.deployment_target = "10.10"
    ss.watchos.deployment_target = "2.0"
  end
  
end

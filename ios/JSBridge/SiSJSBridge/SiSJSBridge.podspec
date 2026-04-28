Pod::Spec.new do |s|

  s.name          = "SiSJSBridge"
  s.version       = "1.2.3"
  s.summary       = "SiS JSBridge"
  s.description   = <<-DESC
                      SiSJSBridge - SiS 中服务于 H5 容器的组件
                      DESC
  s.homepage      = "https://github.com/groot-components/SiSJSBridge"
  s.license       = { :type => "", :file => "LICENSE" }
  s.authors       = { "kloudzliang" => "kloudzliang@SiSYPHE.com", "v_zwtzzhou" => "v_zwtzzhou@SiSYPHE.com" }

  s.ios.deployment_target = "8.0"
  
  s.source        = { :git => "", :tag => s.version.to_s }
  s.source_files  = "SiSJSBridge.h", "Headers/*.h"
  s.public_header_files = "SiSJSBridge.h", "Headers/*.h"
  s.requires_arc  = false
  
  s.resources     = "SiSJSBridge/SiSJSBridge.js"

  s.frameworks    = "Foundation", "UIKit", "WebKit"
  s.libraries     = "z.1.2.5"
  
  s.subspec "Core" do |ss|
    ss.source_files  = "SiSJSBridge/**/*.{h,m,mm}"
    ss.public_header_files = "SiSJSBridge/**/*.{h}"
    ss.private_header_files = "SiSJSBridge/Private/**/*.{h}"
  end
  
  s.vendored_libraries     = "Libraries/libSiSJSBridge.a"
  
  s.dependency "SiSBaseCore"
  s.dependency "SiSComponents/SiSFoundation", "~> 1.1"

end

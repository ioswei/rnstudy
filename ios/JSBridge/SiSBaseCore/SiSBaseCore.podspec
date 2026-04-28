Pod::Spec.new do |s|
  
  s.name         = "SiSBaseCore"
  s.version      = "1.0.1"
  s.summary      = "SiSBaseCore"
  s.description  = <<-DESC
                     SiSBaseCore - SiS基础组件
                      DESC
  s.homepage     = "https://git.code.oa.com/groot-components/SiSBaseCore"
  s.license      = { :type => "", :file => "LICENSE" }
  s.authors      = { "v_zwtzzhou" => "v_zwtzzhou@SiSYPHE.com" }
  
  s.ios.deployment_target = "9.0"
  
  s.source       = { :git => "", :tag => s.version.to_s }
  s.requires_arc = true
  
  s.frameworks   = "Foundation"
  
  s.subspec "Core" do |ss|
    ss.source_files          = "SiSBaseCore/**.{h,m,mm}"
    ss.public_header_files   = "SiSBaseCore/SiSBaseCore.h","SiSBaseCore/SiSBaseCoreDefine.h"
  end

end


# count_images.sh
> 统计项目中sisyphe/SISYPHE/Resources/Assets.xcassets的图片大小和数量

* 添加权限： `sudo chmod +x count_images.sh`
* 运行 `./count_images.sh`

输出结果：
> 图片数量：3052
>
> 图片总大小：175.26 MB



# compress_images.sh
> 压缩项目中sisyphe/SISYPHE/Resources/Assets.xcassets里的图片
>1. 将png图片用pngquant命令有损压缩
>2. 将jpg图片转换为PNG，并用pngquant命令有损压缩

**使用步骤**
* 如果是苹果芯片的电脑先安装rosetta `/usr/sbin/softwareupdate --install-rosetta --agree-to-license`

* 添加权限：`sudo chmod +x compress_images.sh`
* 安装pngquant。用于有损压缩png
    * 普通芯片： `brew install pngquant`。
    * 苹果芯片：`arch -x86_64 brew install pngquant`
* 安装imagemagick。用于将JPG转换为PNG
    * 普通芯片：`brew install imagemagick`
    * 苹果芯片`arch -x86_64 brew install imagemagick`
* 运行 `./compress_images.sh`

输出结果：
>文件数量: 2625
>
>压缩前大小: 141.03 MB
>
>压缩后大小: 84.74 MB
>
>变化大小: 56.29 MB

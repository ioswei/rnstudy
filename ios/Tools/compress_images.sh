#!/bin/bash

# 指定目录路径
directory="../SISYPHE/Resources/Assets.xcassets"

# 统计变量
total_before=0
total_after=0
total_savings=0
count=0

# 遍历目录下的图片文件
while IFS= read -r -d '' file; do
        # 获取文件扩展名
    extension="${file##*.}"

    png_file=$file
    before_size=$(stat -f "%z" "$file")
    before_size_mb=$(echo "scale=2; $before_size / 1024 / 1024" | bc)

    # 将非PNG图像转换为PNG格式
    if [[ "$extension" != "png" ]]; then
        png_file="${file%.*}.png"
        convert "$file" "$png_file"

        # 删除非PNG图片
        rm "$file"

        # 修改Contents.json里的内容【jpg/jpeg->修改为png】

        # 获取目录
        directory=$(dirname "$(echo -e $png_file | tr -d '[:space:]')")

        # 构建content.json的路径
        contents_file="${directory}/Contents.json"

        # 修改文件名字段中的".jpg/jpeg"为".png"并保存到临时文件
        pattern="s/\\.${extension}\"/.png\"/"

        # 在原文件上执行sed命令修改文件名
        sed -i '' "$pattern" "$contents_file"
    fi

    # 使用pngquant进行压缩
    pngquant -f --ext .png --quality=60-80 -- "$png_file"


    # 获取压缩后的文件大小
    after_size=$(stat -f "%z" "$png_file")
    after_size_mb=$(echo "scale=2; $after_size / 1024 / 1024" | bc)

    # 计算压缩前后大小变化
    savings=$(echo "scale=2; $before_size - $after_size" | bc)
    savings_mb=$(echo "scale=2; $savings / 1024 / 1024" | bc)

    # 输出文件信息
    echo "$png_file"

    # 累加总计
    total_before=$(echo "$total_before + $before_size" | bc)
    total_after=$(echo "$total_after + $after_size" | bc)
    total_savings=$(echo "$total_savings + $savings" | bc)
    count=$((count + 1))
done < <(find "$directory" -type f \( -iname "*.png" -o -iname "*.jpg" -o -iname "*.jpeg" \) -print0)


# 输出总计信息
total_before_mb=$(echo "scale=2; $total_before / 1024 / 1024" | bc)
total_after_mb=$(echo "scale=2; $total_after / 1024 / 1024" | bc)
total_savings_mb=$(echo "scale=2; $total_savings / 1024 / 1024" | bc)

echo "压缩完成!"
echo "文件数量: $count"
echo "压缩前大小: $total_before_mb MB"
echo "压缩后大小: $total_after_mb MB"
echo "变化大小: $total_savings_mb MB"

#!/bin/bash

# 定义函数，遍历目录中的所有图片文件
traverse_directory() {
  local dir="$1"

  # 遍历目录中的所有文件和子目录
  for file in "$dir"/*; do
    if [ -d "$file" ]; then
      # 如果是子目录，则递归调用函数
      traverse_directory "$file"
    elif [ -f "$file" ]; then
      # 如果是文件，则判断是否为图片文件
      if [[ "$file" =~ \.(jpg|jpeg|png|gif|bmp)$ ]]; then
        # 统计图片数量
        ((num_images++))
        echo $file
        
        # 统计图片总大小
        size=$(du -k "$file" | awk '{sum += $1} END {print sum}')
        ((total_size += size))
      fi
    fi
  done
}

# 初始化图片数量和总大小
num_images=0
total_size=0

# 调用函数遍历目录
traverse_directory "../SISYPHE/Resources/Assets.xcassets"

# 格式化图片总大小
formatted_size=$(echo "scale=2; $total_size/1024" | bc)

# 输出结果
echo "图片数量：$num_images"
echo "图片总大小：$formatted_size MB"

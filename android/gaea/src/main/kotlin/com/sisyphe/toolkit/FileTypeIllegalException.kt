package com.sisyphe.toolkit

import java.io.File

class FileTypeIllegalException(file: File, reason: String) : FileSystemException(file = file, reason = reason)
package com.sisyphe.share.utils

import android.graphics.Bitmap
import com.sisyphe.framework.workmanager.viewModel.FileOperatorViewModel


fun Bitmap.upload(fileOperatorViewModel: FileOperatorViewModel, failure: () -> Unit = {}, block: (String) -> Unit) {
    fileOperatorViewModel.uploadFile(this).observeForever { response ->
        response?.response?.let {
            val url = it.data?.url
            if (true == url?.isNotEmpty()) {
                block(url)
            } else {
                failure()
            }
        } ?: response?.errorResponse?.let {
            failure()
        }
    }
}
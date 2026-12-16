package com.motion.feature.subtitle.upload

/** Progress of an in-flight subtitle import shown by the upload sheet. */
data class UploadProgressState(
    val isUploading: Boolean = false,
    val progress: Float = 0f,
    val fileName: String? = null,
)

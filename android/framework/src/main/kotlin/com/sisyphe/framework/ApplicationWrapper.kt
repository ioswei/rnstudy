package com.sisyphe.framework

import android.app.Application
import javax.inject.Inject

/**
 * Application提供者
 */
class ApplicationWrapper @Inject constructor(val application: Application)
package org.gilistudio.tamee

import platform.UIKit.UIDevice
import platform.Foundation.*

class IOSPlatform: Platform {
    override val name: String = UIDevice.currentDevice.systemName() + " " + UIDevice.currentDevice.systemVersion
}

actual fun getPlatform(): Platform = IOSPlatform()

actual fun getCurrentEpochMilliseconds(): Long = (NSDate().timeIntervalSince1970 * 1000).toLong()

actual fun formatEpochMilliseconds(epochMillis: Long): String {
    val date = NSDate.dateWithTimeIntervalSince1970(epochMillis.toDouble() / 1000.0)
    val formatter = NSDateFormatter().apply {
        dateFormat = "MMM dd, yyyy HH:mm"
        locale = NSLocale.currentLocale
    }
    return formatter.stringFromDate(date)
}
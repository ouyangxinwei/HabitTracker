package com.ouyangxinwei.habittracker.core.time
import java.time.LocalDate
import java.time.ZoneId
interface DateProvider {
    fun today(): LocalDate
    fun zoneId(): ZoneId
    fun nowMillis(): Long
}
class DeviceDateProvider : DateProvider {
    override fun today() = LocalDate.now(zoneId())
    override fun zoneId() = ZoneId.systemDefault()
    override fun nowMillis() = System.currentTimeMillis()
}

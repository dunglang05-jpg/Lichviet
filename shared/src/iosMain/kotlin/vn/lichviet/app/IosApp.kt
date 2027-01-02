@file:OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)

package vn.lichviet.app

import kotlin.coroutines.resume
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import platform.Foundation.NSCalendar
import platform.Foundation.NSCalendarIdentifierGregorian
import platform.Foundation.NSDateComponents
import platform.Foundation.NSProcessInfo
import platform.Foundation.NSTimeZone
import platform.Foundation.timeZoneWithName
import platform.UserNotifications.UNAuthorizationOptionAlert
import platform.UserNotifications.UNAuthorizationOptionSound
import platform.UserNotifications.UNCalendarNotificationTrigger
import platform.UserNotifications.UNMutableNotificationContent
import platform.UserNotifications.UNNotificationRequest
import platform.UserNotifications.UNNotificationSound
import platform.UserNotifications.UNNotificationTrigger
import platform.UserNotifications.UNTimeIntervalNotificationTrigger
import platform.UserNotifications.UNUserNotificationCenter
import vn.lichviet.core.LunarCalendar
import vn.lichviet.data.AppHooks
import vn.lichviet.data.AppSettings
import vn.lichviet.data.EventRepository
import vn.lichviet.data.IosContext
import vn.lichviet.data.SettingsRepository
import vn.lichviet.data.Today
import vn.lichviet.data.UserEvent
import vn.lichviet.data.WidgetShare
import vn.lichviet.data.nowMillis
import vn.lichviet.reminder.ReminderPlan

/** Việc nền riêng của iOS: đặt sẵn thông báo nhắc việc và chuyển dữ liệu cho widget. Swift gọi lúc khởi động. */
object IosApp {
    /** iOS giữ tối đa 64 thông báo chờ cho mỗi ứng dụng. */
    private const val LIMIT = 60
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val tick = MutableStateFlow(0)
    private var refresh: () -> Unit = {}

    /** [groups]: các nhóm ứng dụng mà chứng chỉ cho phép; [reloadWidgets]: yêu cầu hệ thống vẽ lại widget. */
    fun start(groups: List<String>, reloadWidgets: () -> Unit) {
        refresh = { WidgetShare.write(groups); reloadWidgets() }
        AppHooks.refreshWidgets = { refresh() }
        val env = NSProcessInfo.processInfo.environment
        val test = env["LV_NHAC"] != null
        val settings = SettingsRepository.get(IosContext).settings
        val s = settings.value
        // Khi chụp màn hình tự động thì không hỏi quyền, tránh hộp thoại che mất màn hình.
        if ((env["LV_CHUP"] == null || test) && (s.morningNotify || s.remindSocVong || s.remindHolidays)) {
            UNUserNotificationCenter.currentNotificationCenter()
                .requestAuthorizationWithOptions(UNAuthorizationOptionAlert or UNAuthorizationOptionSound) { _, _ -> tick.value++ }
        }
        scope.launch {
            combine(settings, EventRepository.get(IosContext).events, tick) { a, b, _ -> a to b }.collectLatest { (a, b) ->
                delay(500) // gom nhiều thay đổi liên tiếp
                schedule(a, b)
                refresh()
                if (test) postTestNote()
            }
        }
    }

    /** Ứng dụng vừa hiện lên: đặt lại thông báo cho các ngày tới và làm mới widget. */
    fun onActive() { tick.value++ }

    private fun schedule(s: AppSettings, events: List<UserEvent>) {
        val now = nowMillis()
        val today = Today.jdAt(now)
        val from = if (now < Today.millisAt(today, s.notifyHour)) today else today + 1
        val items = ReminderPlan.build(from, s, events, LIMIT)
        UNUserNotificationCenter.currentNotificationCenter().removeAllPendingNotificationRequests()
        val zone = NSTimeZone.timeZoneWithName("Asia/Ho_Chi_Minh")
        for (i in items) {
            val d = LunarCalendar.jdToDate(i.jd)
            val at = NSDateComponents().apply {
                calendar = NSCalendar(NSCalendarIdentifierGregorian)
                timeZone = zone
                day = d[0].toLong(); month = d[1].toLong(); year = d[2].toLong()
                hour = s.notifyHour.toLong(); minute = 0
            }
            add(i.id, i.title, i.text, UNCalendarNotificationTrigger.triggerWithDateMatchingComponents(at, repeats = false))
        }
    }

    private fun add(id: String, title: String, text: String, trigger: UNNotificationTrigger) {
        val c = UNMutableNotificationContent().apply {
            setTitle(title); setBody(text); setSound(UNNotificationSound.defaultSound)
        }
        UNUserNotificationCenter.currentNotificationCenter()
            .addNotificationRequest(UNNotificationRequest.requestWithIdentifier(id, c, trigger), null)
    }

    /** Chỉ dùng cho kiểm thử: sau 8 giây hiện lời nhắc đầu tiên, kèm số lời nhắc hệ thống đang giữ. */
    private suspend fun postTestNote() {
        val pending = suspendCancellableCoroutine { c ->
            UNUserNotificationCenter.currentNotificationCenter().getPendingNotificationRequestsWithCompletionHandler { c.resume(it ?: emptyList<Any?>()) }
        }.filterIsInstance<UNNotificationRequest>()
        val dates = pending.mapNotNull { (it.trigger as? UNCalendarNotificationTrigger)?.nextTriggerDate()?.description }.sorted()
        val first = pending.firstOrNull { (it.trigger as? UNCalendarNotificationTrigger)?.nextTriggerDate()?.description == dates.firstOrNull() }
        add("thu", "Đang chờ ${pending.size}", "${dates.firstOrNull()} → ${dates.lastOrNull()}\n${first?.content?.title}\n${first?.content?.body}",
            UNTimeIntervalNotificationTrigger.triggerWithTimeInterval(8.0, repeats = false))
    }
}

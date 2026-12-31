package vn.lichviet.app

import android.app.Application
import vn.lichviet.data.AppHooks
import vn.lichviet.data.SettingsRepository
import vn.lichviet.reminder.ReminderScheduler
import vn.lichviet.widget.WidgetUpdater

class LichVietApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // Nối các việc riêng của Android vào màn hình dùng chung.
        AppHooks.refreshWidgets = { WidgetUpdater.updateAll(it) }
        AppHooks.scheduleReminder = { ctx, hour -> ReminderScheduler.schedule(ctx, hour) }
        // Nối các module: mỗi lần nhắc nhở chạy thì làm mới widget.
        ReminderScheduler.onDailyRun = { WidgetUpdater.updateAll(it) }
        ReminderScheduler.schedule(this, SettingsRepository.get(this).settings.value.notifyHour)
        WidgetUpdater.scheduleMidnight(this)
    }
}

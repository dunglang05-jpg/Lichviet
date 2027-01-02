import LichVietShared
import UIKit
import UserNotifications
import WidgetKit

@main
final class AppDelegate: UIResponder, UIApplicationDelegate, UNUserNotificationCenterDelegate {
    var window: UIWindow?

    func application(_ application: UIApplication,
                     didFinishLaunchingWithOptions launchOptions: [UIApplication.LaunchOptionsKey: Any]?) -> Bool {
        UNUserNotificationCenter.current().delegate = self
        IosApp.shared.start(groups: NhomChung.tatCa) { WidgetCenter.shared.reloadAllTimelines() }
        let w = UIWindow(frame: UIScreen.main.bounds)
        w.rootViewController = RootViewController()
        w.makeKeyAndVisible()
        window = w
        return true
    }

    func applicationDidBecomeActive(_ application: UIApplication) { IosApp.shared.onActive() }

    /// Đang mở ứng dụng vẫn hiện thông báo, như bản Android.
    func userNotificationCenter(_ center: UNUserNotificationCenter, willPresent notification: UNNotification,
                                withCompletionHandler done: @escaping (UNNotificationPresentationOptions) -> Void) {
        done([.banner, .list, .sound])
    }
}

/// Bọc màn hình Compose để đổi màu chữ thanh trạng thái theo giao diện sáng/tối của Lịch Việt.
final class RootViewController: UIViewController {
    private var dark = false

    override var preferredStatusBarStyle: UIStatusBarStyle { dark ? .lightContent : .darkContent }

    override func viewDidLoad() {
        super.viewDidLoad()
        let child = MainViewControllerKt.MainViewController { [weak self] isDark in
            self?.dark = isDark.boolValue
            self?.setNeedsStatusBarAppearanceUpdate()
        }
        addChild(child)
        child.view.frame = view.bounds
        child.view.autoresizingMask = [.flexibleWidth, .flexibleHeight]
        view.addSubview(child.view)
        child.didMove(toParent: self)
    }
}

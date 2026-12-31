package vn.lichviet.settings

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import platform.Foundation.NSBundle

@Composable
actual fun AutoUpdateCheck() = Unit

@Composable
internal actual fun UpdateSection() {
    val name = NSBundle.mainBundle.objectForInfoDictionaryKey("CFBundleShortVersionString") as? String ?: "?"
    Card(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
        Text("Phiên bản $name", fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(16.dp))
    }
}

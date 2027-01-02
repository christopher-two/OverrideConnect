/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.designsystem.icons

import androidx.compose.ui.graphics.vector.ImageVector
import com.composables.icons.materialicons.MaterialIcons
import com.composables.icons.materialicons.filled.Add
import com.composables.icons.materialicons.filled.Add_circle_outline
import com.composables.icons.materialicons.filled.Ads_click
import com.composables.icons.materialicons.filled.Arrow_back
import com.composables.icons.materialicons.filled.Arrow_downward
import com.composables.icons.materialicons.filled.Arrow_drop_down
import com.composables.icons.materialicons.filled.Arrow_drop_up
import com.composables.icons.materialicons.filled.Arrow_forward
import com.composables.icons.materialicons.filled.Arrow_upward
import com.composables.icons.materialicons.filled.Attach_money
import com.composables.icons.materialicons.filled.Auto_awesome
import com.composables.icons.materialicons.filled.Battery_full
import com.composables.icons.materialicons.filled.Bedtime
import com.composables.icons.materialicons.filled.Bluetooth
import com.composables.icons.materialicons.filled.Bolt
import com.composables.icons.materialicons.filled.Bug_report
import com.composables.icons.materialicons.filled.Build
import com.composables.icons.materialicons.filled.Call
import com.composables.icons.materialicons.filled.Check
import com.composables.icons.materialicons.filled.Chevron_right
import com.composables.icons.materialicons.filled.Close
import com.composables.icons.materialicons.filled.Closed_caption
import com.composables.icons.materialicons.filled.Code
import com.composables.icons.materialicons.filled.Colorize
import com.composables.icons.materialicons.filled.Contacts
import com.composables.icons.materialicons.filled.Content_paste
import com.composables.icons.materialicons.filled.Contrast
import com.composables.icons.materialicons.filled.Delete
import com.composables.icons.materialicons.filled.Description
import com.composables.icons.materialicons.filled.Desktop_windows
import com.composables.icons.materialicons.filled.Devices
import com.composables.icons.materialicons.filled.Draw
import com.composables.icons.materialicons.filled.Edit
import com.composables.icons.materialicons.filled.Edit_note
import com.composables.icons.materialicons.filled.Error_outline
import com.composables.icons.materialicons.filled.Extension
import com.composables.icons.materialicons.filled.Fast_forward
import com.composables.icons.materialicons.filled.Fast_rewind
import com.composables.icons.materialicons.filled.Folder
import com.composables.icons.materialicons.filled.Fullscreen
import com.composables.icons.materialicons.filled.Fullscreen_exit
import com.composables.icons.materialicons.filled.Gavel
import com.composables.icons.materialicons.filled.Headphones
import com.composables.icons.materialicons.filled.Home
import com.composables.icons.materialicons.filled.Info
import com.composables.icons.materialicons.filled.Key
import com.composables.icons.materialicons.filled.Keyboard
import com.composables.icons.materialicons.filled.Keyboard_alt
import com.composables.icons.materialicons.filled.Keyboard_arrow_down
import com.composables.icons.materialicons.filled.Keyboard_arrow_up
import com.composables.icons.materialicons.filled.Keyboard_hide
import com.composables.icons.materialicons.filled.Keyboard_return
import com.composables.icons.materialicons.filled.Lan
import com.composables.icons.materialicons.filled.Language
import com.composables.icons.materialicons.filled.Laptop
import com.composables.icons.materialicons.filled.Layers
import com.composables.icons.materialicons.filled.Lock
import com.composables.icons.materialicons.filled.Mic
import com.composables.icons.materialicons.filled.Monitor
import com.composables.icons.materialicons.filled.More_vert
import com.composables.icons.materialicons.filled.Mouse
import com.composables.icons.materialicons.filled.Movie
import com.composables.icons.materialicons.filled.Music_note
import com.composables.icons.materialicons.filled.Notifications
import com.composables.icons.materialicons.filled.Notifications_active
import com.composables.icons.materialicons.filled.Open_in_full
import com.composables.icons.materialicons.filled.Palette
import com.composables.icons.materialicons.filled.Pause
import com.composables.icons.materialicons.filled.Phone_android
import com.composables.icons.materialicons.filled.Phonelink
import com.composables.icons.materialicons.filled.Phonelink_off
import com.composables.icons.materialicons.filled.Phonelink_ring
import com.composables.icons.materialicons.filled.Play_arrow
import com.composables.icons.materialicons.filled.Radar
import com.composables.icons.materialicons.filled.Refresh
import com.composables.icons.materialicons.filled.Repeat
import com.composables.icons.materialicons.filled.Repeat_on
import com.composables.icons.materialicons.filled.Repeat_one
import com.composables.icons.materialicons.filled.Search
import com.composables.icons.materialicons.filled.Send
import com.composables.icons.materialicons.filled.Sensors
import com.composables.icons.materialicons.filled.Settings
import com.composables.icons.materialicons.filled.Settings_remote
import com.composables.icons.materialicons.filled.Share
import com.composables.icons.materialicons.filled.Shuffle
import com.composables.icons.materialicons.filled.Shuffle_on
import com.composables.icons.materialicons.filled.Signal_cellular_alt
import com.composables.icons.materialicons.filled.Skip_next
import com.composables.icons.materialicons.filled.Skip_previous
import com.composables.icons.materialicons.filled.Slideshow
import com.composables.icons.materialicons.filled.Sms
import com.composables.icons.materialicons.filled.Speaker
import com.composables.icons.materialicons.filled.Stop
import com.composables.icons.materialicons.filled.Tablet
import com.composables.icons.materialicons.filled.Terminal
import com.composables.icons.materialicons.filled.Touch_app
import com.composables.icons.materialicons.filled.Tune
import com.composables.icons.materialicons.filled.Tv
import com.composables.icons.materialicons.filled.Upload
import com.composables.icons.materialicons.filled.Volume_off
import com.composables.icons.materialicons.filled.Volume_up
import com.composables.icons.materialicons.filled.Warning
import com.composables.icons.materialicons.filled.Wifi
import com.composables.icons.materialicons.filled.Wifi_tethering

/**
 * Catálogo central de iconos de Override Connect.
 *
 * Todos los iconos de la interfaz proceden de la librería de iconos de Material
 * para Compose Multiplatform (`com.composables:icons-material-icons-*`), la misma
 * familia que usa Jukskani, para mantener un lenguaje visual consistente en toda la app.
 */
object AppIcons {
    val Add: ImageVector get() = MaterialIcons.Filled.Add
    val AddCircleOutline: ImageVector get() = MaterialIcons.Filled.Add_circle_outline
    val AdsClick: ImageVector get() = MaterialIcons.Filled.Ads_click
    val ArrowBack: ImageVector get() = MaterialIcons.Filled.Arrow_back
    val Bedtime: ImageVector get() = MaterialIcons.Filled.Bedtime
    val ClosedCaption: ImageVector get() = MaterialIcons.Filled.Closed_caption
    val Fullscreen: ImageVector get() = MaterialIcons.Filled.Fullscreen
    val FullscreenExit: ImageVector get() = MaterialIcons.Filled.Fullscreen_exit
    val Movie: ImageVector get() = MaterialIcons.Filled.Movie
    val ArrowDownward: ImageVector get() = MaterialIcons.Filled.Arrow_downward
    val ArrowDropDown: ImageVector get() = MaterialIcons.Filled.Arrow_drop_down
    val ArrowDropUp: ImageVector get() = MaterialIcons.Filled.Arrow_drop_up
    val ArrowForward: ImageVector get() = MaterialIcons.Filled.Arrow_forward
    val ArrowUpward: ImageVector get() = MaterialIcons.Filled.Arrow_upward
    val AttachMoney: ImageVector get() = MaterialIcons.Filled.Attach_money
    val AutoAwesome: ImageVector get() = MaterialIcons.Filled.Auto_awesome
    val BugReport: ImageVector get() = MaterialIcons.Filled.Bug_report
    val Build: ImageVector get() = MaterialIcons.Filled.Build
    val Check: ImageVector get() = MaterialIcons.Filled.Check
    val ChevronDown: ImageVector get() = MaterialIcons.Filled.Keyboard_arrow_down
    val ChevronUp: ImageVector get() = MaterialIcons.Filled.Keyboard_arrow_up
    val ChevronRight: ImageVector get() = MaterialIcons.Filled.Chevron_right
    val Close: ImageVector get() = MaterialIcons.Filled.Close
    val Code: ImageVector get() = MaterialIcons.Filled.Code
    val ContentPaste: ImageVector get() = MaterialIcons.Filled.Content_paste
    val Delete: ImageVector get() = MaterialIcons.Filled.Delete
    val DesktopWindows: ImageVector get() = MaterialIcons.Filled.Desktop_windows
    val Devices: ImageVector get() = MaterialIcons.Filled.Devices
    val Draw: ImageVector get() = MaterialIcons.Filled.Draw
    val Edit: ImageVector get() = MaterialIcons.Filled.Edit
    val EditNote: ImageVector get() = MaterialIcons.Filled.Edit_note
    val ErrorOutline: ImageVector get() = MaterialIcons.Filled.Error_outline
    val FastForward: ImageVector get() = MaterialIcons.Filled.Fast_forward
    val FastRewind: ImageVector get() = MaterialIcons.Filled.Fast_rewind
    val Gavel: ImageVector get() = MaterialIcons.Filled.Gavel
    val Headphones: ImageVector get() = MaterialIcons.Filled.Headphones
    val Home: ImageVector get() = MaterialIcons.Filled.Home
    val Info: ImageVector get() = MaterialIcons.Filled.Info
    val Key: ImageVector get() = MaterialIcons.Filled.Key
    val Keyboard: ImageVector get() = MaterialIcons.Filled.Keyboard
    val KeyboardHide: ImageVector get() = MaterialIcons.Filled.Keyboard_hide
    val KeyboardReturn: ImageVector get() = MaterialIcons.Filled.Keyboard_return
    val Language: ImageVector get() = MaterialIcons.Filled.Language
    val Laptop: ImageVector get() = MaterialIcons.Filled.Laptop
    val Lock: ImageVector get() = MaterialIcons.Filled.Lock
    val Monitor: ImageVector get() = MaterialIcons.Filled.Monitor
    val Mic: ImageVector get() = MaterialIcons.Filled.Mic
    val MoreVert: ImageVector get() = MaterialIcons.Filled.More_vert
    val Mouse: ImageVector get() = MaterialIcons.Filled.Mouse
    val MusicNote: ImageVector get() = MaterialIcons.Filled.Music_note
    val OpenInFull: ImageVector get() = MaterialIcons.Filled.Open_in_full
    val Pause: ImageVector get() = MaterialIcons.Filled.Pause
    val PhoneAndroid: ImageVector get() = MaterialIcons.Filled.Phone_android
    val Phonelink: ImageVector get() = MaterialIcons.Filled.Phonelink
    val PhonelinkOff: ImageVector get() = MaterialIcons.Filled.Phonelink_off
    val PlayArrow: ImageVector get() = MaterialIcons.Filled.Play_arrow
    val Refresh: ImageVector get() = MaterialIcons.Filled.Refresh
    val Repeat: ImageVector get() = MaterialIcons.Filled.Repeat
    val RepeatOn: ImageVector get() = MaterialIcons.Filled.Repeat_on
    val RepeatOne: ImageVector get() = MaterialIcons.Filled.Repeat_one
    val Send: ImageVector get() = MaterialIcons.Filled.Send
    val Sensors: ImageVector get() = MaterialIcons.Filled.Sensors
    val Settings: ImageVector get() = MaterialIcons.Filled.Settings
    val SettingsRemote: ImageVector get() = MaterialIcons.Filled.Settings_remote
    val Share: ImageVector get() = MaterialIcons.Filled.Share
    val Shuffle: ImageVector get() = MaterialIcons.Filled.Shuffle
    val ShuffleOn: ImageVector get() = MaterialIcons.Filled.Shuffle_on
    val SkipNext: ImageVector get() = MaterialIcons.Filled.Skip_next
    val SkipPrevious: ImageVector get() = MaterialIcons.Filled.Skip_previous
    val Slideshow: ImageVector get() = MaterialIcons.Filled.Slideshow
    val Speaker: ImageVector get() = MaterialIcons.Filled.Speaker
    val Sms: ImageVector get() = MaterialIcons.Filled.Sms
    val Stop: ImageVector get() = MaterialIcons.Filled.Stop
    val Upload: ImageVector get() = MaterialIcons.Filled.Upload
    val Tablet: ImageVector get() = MaterialIcons.Filled.Tablet
    val Terminal: ImageVector get() = MaterialIcons.Filled.Terminal
    val TouchApp: ImageVector get() = MaterialIcons.Filled.Touch_app
    val Tv: ImageVector get() = MaterialIcons.Filled.Tv
    val VolumeOff: ImageVector get() = MaterialIcons.Filled.Volume_off
    val VolumeUp: ImageVector get() = MaterialIcons.Filled.Volume_up
    val Warning: ImageVector get() = MaterialIcons.Filled.Warning
    val Wifi: ImageVector get() = MaterialIcons.Filled.Wifi
    val WifiTethering: ImageVector get() = MaterialIcons.Filled.Wifi_tethering
    val NotificationsActive: ImageVector get() = MaterialIcons.Filled.Notifications_active
    val Bolt: ImageVector get() = MaterialIcons.Filled.Bolt
    val BatteryFull: ImageVector get() = MaterialIcons.Filled.Battery_full
    val Call: ImageVector get() = MaterialIcons.Filled.Call
    val Contacts: ImageVector get() = MaterialIcons.Filled.Contacts
    val Extension: ImageVector get() = MaterialIcons.Filled.Extension
    val Folder: ImageVector get() = MaterialIcons.Filled.Folder
    val KeyboardAlt: ImageVector get() = MaterialIcons.Filled.Keyboard_alt
    val Lan: ImageVector get() = MaterialIcons.Filled.Lan
    val Notifications: ImageVector get() = MaterialIcons.Filled.Notifications
    val Radar: ImageVector get() = MaterialIcons.Filled.Radar
    val Search: ImageVector get() = MaterialIcons.Filled.Search
    val SignalCellularAlt: ImageVector get() = MaterialIcons.Filled.Signal_cellular_alt
    val PhonelinkRing: ImageVector get() = MaterialIcons.Filled.Phonelink_ring
    val Palette: ImageVector get() = MaterialIcons.Filled.Palette
    val Colorize: ImageVector get() = MaterialIcons.Filled.Colorize
    val Tune: ImageVector get() = MaterialIcons.Filled.Tune
    val Contrast: ImageVector get() = MaterialIcons.Filled.Contrast
    val Layers: ImageVector get() = MaterialIcons.Filled.Layers
    val Bluetooth: ImageVector get() = MaterialIcons.Filled.Bluetooth
    val Description: ImageVector get() = MaterialIcons.Filled.Description
}

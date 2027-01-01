> **This is a personal fork of [axel358/smartdock](https://github.com/axel358/smartdock).**
> It adds the following on top of the original:
>
> - **Snap Left/Right fixed:** in the dock app menu, Snap → Left/Right now snaps the window. Before, it moved the app's dock icon instead.
> - **Keyboard snapping without root:** the snap keyboard shortcuts now use Shizuku, so they work on devices that aren't rooted.
> - **Half-screen launch modes:** new Launch mode options (*Half screen (centre)*, *Half screen (left)* and *Half screen (right)*) open apps at half the screen width and full height.
> - **Swipe to snap:** swipe left or right on the dock to snap the active window to that half of the screen. This replaces the swipe-left-for-Back gesture while a window is open.
> - **Swipe up to maximise:** swipe up on the dock to maximise the active window (filling the space between the status bar and the dock, like Android's own maximise button). Swipe up again to send it back to the half it came from.
> - **Swipe on app icons:** swipe left, right or up on a dock icon to snap *that* app left, right or maximise it. It opens the app in that position if it isn't running yet. Swipe up again to toggle back to its half, and swipe down to close that app's window. The icon row no longer scrolls sideways.
> - **New apps open in the empty half (Duo-style):** with a half-screen launch mode, a new app opens in the half the current window isn't using. A centred window moves to the left to make room.
> - **App pairs:** long-press a dock icon → *Pair with…* → pick a second app. The pair appears in the dock as a combined icon, and tapping it opens both side by side. Long-press the pair to *Move* it or *Unpair* it. Swipe down on a pair to close both apps. Apps in a pair are hidden from the dock, and their open windows appear under the pair icon.
> - **Open a pair from Tasker:** turn on *Settings → Multitasking → Let Tasker open app pairs* (off by default) and copy the secret code. In Tasker, use *Send Intent* with Action `cu.axel.smartdock.OPEN_PAIR`, Extras `code:<secret code>`, `first:<package name>` and `second:<package name>`, Package `cu.axel.smartdock` and Target *Broadcast Receiver*. It only opens pairs already saved on the dock. The code isn't included in backups.
> - **Swap sides:** double-tap the empty part of the dock to swap the left and right windows, or move a single half window to the other side. Double-tap an app pair icon to swap that pair's sides. Double-tap an open app's icon to cycle it through left half, right half and maximised (a window already in that half moves to the other side).
> - **Work profile support:** work-profile windows show in the dock, and all snapping and swipe actions work on work-profile apps (e.g. Teams).
> - **Snapping full-screen apps:** swiping or keyboard snapping also works on full-screen apps, which become floating windows.
> - **Fixed signing key:** debug builds are signed with a key committed to this repo (`app/debug.keystore`), so new builds install over old ones.
>
> - **Vibration on gestures:** a short buzz confirms each swipe or double tap.
> - **Window sides survive restarts:** SmartDock remembers which half each window is in, even after it restarts.
> - **Dock and keyboard:** when an on-screen keyboard opens, the dock moves up to sit on top of it, so both stay visible. It can also hide instead (*Settings → Multitasking → When the keyboard opens*). Keyboard bars that Android doesn't report, such as Plektra with a physical keyboard, are handled by lifting the dock while you type in a text field (height adjustable in the same settings). While the dock is lifted, snapped windows shrink to sit above it and grow back when you stop typing. Apps that lose the text box when resized can be listed in *Apps not to resize while typing*: while typing in them, nothing resizes and the dock hides instead.
> - **Windows fit between the status bar and the dock:** snapped, maximised and full-height windows start just below the status bar and end precisely at the top of the dock. When the dock is hidden, they stretch to the bottom of the screen, and fit back above it when it reappears. Snapped windows re-fit if the dock's height changes.
> - **Keyboard shortcuts:** Alt+P now pins or unpins the dock, and the Alt+P "open settings" shortcut has been removed. Alt+W no longer does anything, so it's free for the Titan 2's number keys. A custom button or key combination to hide or show the dock can be set in *Settings → Keyboard shortcuts*. Alt+D (go to the desktop) is off by default and can be turned back on in *Settings → Keyboard shortcuts*.
> - **Enter opens the top app:** when searching in the app menu, pressing Enter opens the first matching app (apps whose names start with what you typed are listed first). If nothing matches, Enter searches the web as before. Backspace with the cursor at the start of the search box (or nothing typed), or Back, closes the menu.
> - **Apps that share a package open correctly:** for apps like Gemini, which lives inside the Google app, SmartDock opens and pins the exact entry you picked, and its windows show as Gemini on the dock.
> - **Dock hides under notifications:** pulling down the notification shade or quick settings hides the dock until you close them.
> - **Dock folders:** long-press an app → *Add to folder…* to group apps under one icon (a 2×2 preview of its apps, or an emoji you choose). Tap the folder to open a panel of its apps (listed alphabetically, as is the preview), where the usual swipes work too; long-press an app in the panel to remove it. Open apps still get their own dock icon so gestures work in one step. Rename, recolour or delete folders in *Settings → Multitasking → Dock folders*.
> - **» overflow:** icons that don't fit on the dock go behind a » button instead of disappearing off the edge.
> - **Complete backups:** *Settings → Advanced → Backup* now also saves app lists (hidden apps, apps not to resize, etc.) and the dock layout (pinned apps and their order, pairs, folders). Values containing spaces restore correctly. Older backup files still restore.
> - **Desktop widgets:** long-press an empty part of the desktop → *Add widget* to put widgets (e.g. Google Keep tasks) in a column on the right. Long-press a widget to make it taller/shorter, move it up/down or remove it. Column width is in *Settings → Multitasking → Desktop widgets*.
> - **Hide apps from the dock:** long-press a dock icon → *Hide from dock*, or manage the list in *Settings → Multitasking → Hidden apps*. Useful for background apps such as the Titan 2's subdisplay launcher.
>
> All of these can be turned on or off in **Settings → Multitasking**.
>
> Versions look like `1.15.0-astambl.58`: the original SmartDock version, then this fork's build number (counts up with every GitHub build). It's shown in *Settings → Help & about → Version*.
>
> Testing: after each new build, run through [TESTING.md](TESTING.md) on the phone.
>
> Builds: run **Actions → Build debug apk** and download the `apk-debug` artifact.

<div align="center">
  <h1>Smart Dock</h1>
  A user-friendly desktop mode launcher that offers a modern and customizable user interface
</div>

![Screenshot](fastlane/metadata/android/en-US/images/phoneScreenshots/1.png)

## Main features
- Very customizable, icons, colors, shapes, sounds
- Multi window support
- Keyboard shortcuts
- Support for both desktop and tablet layouts
- Compatible with Android 10 and above, no root required

## Install

[<img src="https://fdroid.gitlab.io/artwork/badge/get-it-on.png"
    alt="Get it on F-Droid"
    height="80">](https://f-droid.org/packages/cu.axel.smartdock)

You can grab the latest release from F-Droid

Note: The application should be installed as a system app in order to obtain the right permissions.
Alternatively you can use [Shizuku](https://shizuku.rikka.app).

## Usage

### Grant restricted permissions: 
On some devices Accessibility and Notification permissions might not be available. To solve this go to:  System Settings > Apps > Smartdock > 3 Dot menu (Top right corner) > Allow restricted permissions

### Secure settings
To grant secure settings permissions run the following command on an adb or root shell:
```
pm grant cu.axel.smartdock android.permission.WRITE_SECURE_SETTINGS
```

### Hide navigation bar
You might also want to hide the Android navigation bar.
[See hiding navigation bar](HideNav.md)

## Get help and ask questions 

Telegram support group: https://t.me/smartdock358

## Support the project

If you find this project useful or it has helped you in any way, consider showing your appreciation and supporting its ongoing development. 

Bitcoin Address:
```
bc1qzc0jnpzk4g838t56jshvt4j5a2a5dgfx5w9k5a
```

Thank you for your support!

## Contributors

[See contributors](Contributors.md)

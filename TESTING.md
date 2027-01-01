# Regression checklist (astambl fork)

Run through this on the phone after installing a new build. Each line is one quick check.
Mark anything that fails and note what you did just before.

Setup: Shizuku running and allowed, SmartDock accessibility on, Launch mode = Half screen (centre).

## 1. Snapping and maximising
- [ ] Swipe left / right on the empty part of the dock: the active window snaps to that half.
- [ ] Swipe up on the empty part of the dock: the window maximises (status bar stays normal, not black).
- [ ] Swipe up again: it goes back to the half it was in.
- [ ] Long-press a running app → Snap → Left / Right: same result as swiping.
- [ ] Keyboard: Meta+Left / Meta+Right snap the active window.
- [ ] A full-screen app (opened outside SmartDock) snaps correctly with a swipe, with no half-blank screen.

## 2. Icon gestures
- [ ] Swipe left / right / up on a running app's icon: that app snaps / maximises and comes to the front.
- [ ] Swipe left on a closed app's icon: it opens in the left half.
- [ ] Swipe down on an icon: that app's window closes (with a short drag).
- [ ] A normal tap still opens/switches; a long-press still opens the menu.
- [ ] Each recognised gesture gives a short vibration.

## 3. Opening apps
- [ ] With one window on the left, opening another app puts it on the right (and vice versa).
- [ ] With a centred window, opening another app moves the first to the left and the new one to the right.
- [ ] Open an app into a half, then within 2 seconds swipe it to the other side: it stays where you put it.
- [ ] Windows end exactly at the top of the dock and start below the status bar (title-bar buttons visible).

## 4. Swapping
- [ ] Double-tap the empty part of the dock: left and right windows swap.
- [ ] With only one half window, double-tap moves it to the other side.
- [ ] Double-tap an open app's icon repeatedly: left half, right half, maximised, left half again; the other window moves out of the way. Single taps still respond instantly.

## 5. Pairs
- [ ] Tap a pair icon: both apps open side by side.
- [ ] Double-tap a pair icon: the two apps swap sides.
- [ ] Swipe down on a pair icon: both apps close.
- [ ] Long-press a pair → Move left/right works; Unpair removes it.
- [ ] Apps in a pair have no separate icon; their open windows show under the pair.
- [ ] Settings → Multitasking → Let Tasker open app pairs on: a Tasker Send Intent with the right code opens the pair.
- [ ] The same Send Intent does nothing with a wrong code, or with the setting off.
- [ ] With the right code but a pair that isn't saved: a message says so and nothing opens.

## 6. Folders and »
- [ ] Long-press an app → Add to folder… → New folder: a folder icon appears with a 2×2 preview.
- [ ] Add a second app to the same folder; both app icons disappear from the dock.
- [ ] Tap the folder: panel shows the apps with names; tapping one opens it and closes the panel.
- [ ] Swipe left on an app inside the panel: it opens in the left half.
- [ ] Long-press an app in the panel: it's removed from the folder (toast shown).
- [ ] An app opened from a folder gets its own dock icon while running.
- [ ] Settings → Multitasking → Dock folders: rename, colour and emoji all update the dock icon.
- [ ] Long-press the folder → Move works; Delete folder puts its apps back on the dock.
- [ ] Open lots of apps: extra icons go behind » instead of off the edge; tapping » lists them.

## 7. Keyboard (Plektra)
- [ ] Tap into a text field in an app: the dock moves above Plektra's bar; snapped windows shrink above the dock.
- [ ] Leave the text field: dock drops back, windows grow back.
- [ ] Typing in an app listed under "Apps not to resize while typing": nothing resizes, the dock hides instead.
- [ ] App menu search: the dock does not move and windows don't resize.

## 8. Dock show / hide
- [ ] Custom hide/show button (and Alt+P) hide the dock; windows stretch to the bottom.
- [ ] Showing the dock again fits windows back above it.
- [ ] After hiding and showing the dock once, tapping into a text field still lifts the dock (keyboard checks still running).
- [ ] Pulling down notifications / quick settings hides the dock; closing them brings it back.
- [ ] Pressing volume up/down does not hide the dock.

## 9. App menu
- [ ] Type two or more letters and press Enter: the top match opens.
- [ ] Enter with no match: web search.
- [ ] Backspace with the cursor at the start (or nothing typed) closes the menu.

## 10. Apps and profiles
- [ ] Work-profile app (e.g. Teams): appears on the dock when open; swipes snap it.
- [ ] Gemini pinned: opens Gemini (not the Google app); its window groups under the pinned icon.
- [ ] Hidden apps (e.g. the subdisplay launcher) never appear on the dock.

## 11. Shortcuts
- [ ] Alt+W does nothing (free for number keys); Alt+D does nothing unless turned on.

## 11b. Desktop widgets
- [ ] Long-press empty desktop → Add widget → Keep Notes widget: permission asked once, Keep's setup opens, widget appears on the right.
- [ ] The Keep list scrolls and ticking a task works inside the widget.
- [ ] Long-press the widget: Taller / Shorter / Move up / Move down / Remove all work.
- [ ] Changing the column width in settings resizes the widgets.

## 12. General
- [ ] Back up preferences, change some settings / unpin an app / delete a folder, then restore: everything comes back, including hidden apps, pairs and folders.
- [ ] Rebooting the phone: SmartDock starts, pinned apps, pairs and folders are all still there.
- [ ] Updating to a new build keeps all settings (no uninstall needed).

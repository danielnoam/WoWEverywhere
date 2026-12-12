# WoWEverywhere 1.4.0

- **Bind the Odin's back paddles.** Handhelds like the AYN Odin report their back paddles as buttons C and Z. Edit Physical Controller now lists both, so you can give them a key. From upstream WoW Foreverywhere.
- **The game keeps running while you're in another app.** The app now holds a foreground service with a quiet "World of Warcraft is running" notification while the game is open, so Android doesn't freeze or close it while you read a login code. From upstream WoW Foreverywhere.
- **Paste into the game.** Copy text on your device, click a text box in the game, then open the in-game menu and tap Paste. Long text from the on-screen keyboard goes in the same way. From upstream WoW Foreverywhere.
- **Keyboard and controller fixes.** Keys no longer repeat forever, left Shift and a held Shift stay pressed, Shift+number keybinds work, keypads and MMO mouse buttons reach the game, mouse side buttons work as Button4 and Button5, L2 and R2 work on controllers that send them as buttons, and the on-screen keyboard types accented and non-US letters. From upstream WoW Foreverywhere.
- **The mouse pointer hides while you use a controller,** and comes back when you touch the screen or move the mouse. From upstream WoW Foreverywhere.
- **Pick the graphics driver.** Settings, App, Graphics driver lets you choose a built-in Turnip driver, the device's own driver or an adrenotools driver zip, for every profile. Automatic stays the default. From upstream WoW Foreverywhere.
- **See what's happening while the game starts.** The start screen shows component and client downloads with a progress bar, and cancelling a start stops its downloads. From upstream WoW Foreverywhere.
- **Fewer stuck starts.** A first-time setup that was cut short is replaced by itself, the app warns when the device has been on for 49 days or more (the game's clock stops at about 50), and an app moved to an SD card set up as internal storage gets a clear message instead of closing. From upstream WoW Foreverywhere.
- **WoW Forever: safer downloads and fewer login blocks.** Game downloads and version checks use HTTPS and downloaded configs are checked, each install gets its own Windows identity, the game's saved account list no longer logs into the wrong account, and you can type a game account name. From upstream WoW Foreverywhere.
- **WoW Forever: region, language and frame generation.** Updates follow your region, switching region moves the install, Settings shows the region the game really logs into, and Taiwan logs in through Korea. Settings, Battle.net has Game language. Frame generation no longer crashes at character select, the Screen Narrator prompt no longer stops automatic login, and Italian text falls back to English so the game starts. From upstream WoW Foreverywhere.
- **WoW Forever: Clear game data and new phones.** Game files can delete the world data so it downloads again. Adreno 722, 750 and 850 phones get their own graphics profile, and the game starts at 720p until you pick a resolution. From upstream WoW Foreverywhere.

## Install

Download **WoWEverywhere.apk** below, or update from inside the app. It installs over 1.3.1 and keeps your settings, saved logins, game files and addons.

If Android says the app "conflicts with an existing package", your current copy came from somewhere else, such as the upstream WoW Foreverywhere releases. Uninstall it first, then install this one. Your game files and addons stay on your storage.

New to the app? See the [README](https://github.com/danielnoam/WoWEverywhere#getting-started) for setup.

## 1.3.1

* Fixed the update and maintenance screens opening in a separate task, which showed the app twice in the Recent screen when the host's task affinity differs from the package name (for example Flutter's default `android:taskAffinity=""`). The screens now open in the host app's current task.

## 1.3.0

* Fixed the forced update and maintenance screens being bypassable: reopening the app from the launcher icon or a notification (for example when the launcher activity uses `launchMode="singleTask"`, the React Native default) no longer removes the screen. While a forced update or maintenance is active, the screen is shown again whenever an app screen comes to the foreground.
* `AppUpdateActivity` and `MaintenanceActivity` now use `launchMode="singleTop"`, so repeated launches reuse the open screen instead of stacking copies.

## 1.2.2

* Fixed excessive memory use when loading the maintenance image: it is now downsampled to the icon size, the download has timeouts and is cached, and failures no longer crash the app or clear the default icon.

## 1.2.1

* Fixed a crash in `AppUpdateActivity` and an empty screen in `MaintenanceActivity` when they were started without update data.

## 1.2.0

* Dependency upgrade.

## 1.1.1

* Dependency upgrade.

## 1.1.0

* Standardized the update alert response across platforms.

**Breaking Changes:**
* There are breaking changes in the sync method. Moving forward, the update response will be shared based on the respective Android and iOS platforms. Detailed changes to the properties are outlined below.

    * Replaced `androidBuildNumber` with `buildNumber`
    * Replaced `isAndroidUpdate` with `isUpdateEnabled`
    * Replaced `isAndroidForcedUpdate` with `isForcedUpdate`
    * Replaced `androidMinBuildVersion` with `minBuildVersion`
    * Replaced `androidUpdateLink` with `updateLink`

## 1.0.4

* Added manually update alert callback

## 1.0.3

* Downgraded dependency to compatible with kotlin 1.7.10

## 1.0.2

* Code Enhancement.

## 1.0.1

* Appsonair services for force update and maintenance for android mobile apps.

## 1.0.0

* Initial Release.

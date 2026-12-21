# Apps that use Google Play services

ATL has two ways to satisfy apps that depend on Google Play services (GMS):

1. **Built-in stub (default).** When no GMS implementation is installed, `gstub.jar`
   is presented as `com.google.android.gms`, `com.google.android.gsf` and
   `com.android.vending`, with Google's signature, a recent version code and the
   `com.google.android.gms.version` meta-data. This is enough for apps that only
   check that Play services is "available" (`GoogleApiAvailability`) and then
   work without it. `ghax.jar` overrides a few client library classes
   (advertising id, measurement), and Cloud Messaging (c2dm/FCM registration) is
   forwarded over D-Bus (see DBusIntentApi.md).

2. **microG GmsCore.** For apps that actually call Play services APIs (binding to
   GMS services, Dynamite modules, GServices, accounts, ...), install microG's
   GmsCore and it is loaded into the app's process on demand:

   ```sh
   mv com.google.android.gms-*.apk com.google.android.gms.apk   # the file name matters
   android-translation-layer --install-internal com.google.android.gms.apk
   ```

   This copies it to `_installed_apks_/com.google.android.gms.apk` in the data dir
   and, because it runs GmsCore once, extracts its native libraries to
   `com.google.android.gms.apk_/lib`. Its signature is replaced with Google's,
   so client libraries accept it.

## What works and what doesn't

Checked with `tools/gmsprobe` (an apk that runs the same checks the client
libraries do at startup):

| check | stub | microG |
|---|---|---|
| getPackageInfo / signature / version | yes | yes |
| gms.version meta-data | yes | yes |
| createPackageContext(gms, INCLUDE_CODE) | yes | yes |
| bindService to a GMS service | no (returns false) | yes |
| GServices / Chimera content providers | no (null) | yes |

Not supported: services that microG runs in a separate process or that need
system privileges, anything that needs the real Google Play Store (licensing,
in-app purchases), SafetyNet / Play Integrity, and Google Maps rendering
(only stubbed so apps don't crash).

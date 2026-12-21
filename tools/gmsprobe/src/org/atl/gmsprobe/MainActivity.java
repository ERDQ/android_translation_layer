package org.atl.gmsprobe;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.os.IBinder;
import android.util.Log;

/* Runs the checks that the Play services client libraries do at startup and logs each result. */
public class MainActivity extends Activity {
	static final String T = "GMSPROBE";
	static final String GMS = "com.google.android.gms";

	interface Check { String run() throws Throwable; }

	void check(String name, Check c) {
		try {
			Log.i(T, "OK   " + name + ": " + c.run());
		} catch (Throwable e) {
			Log.e(T, "FAIL " + name + ": " + e);
		}
	}

	@Override
	protected void onCreate(Bundle b) {
		super.onCreate(b);
		final PackageManager pm = getPackageManager();
		check("getPackageInfo(gms, SIGNATURES)", new Check() { public String run() throws Throwable {
			PackageInfo pi = pm.getPackageInfo(GMS, PackageManager.GET_SIGNATURES);
			return "versionCode=" + pi.versionCode + " versionName=" + pi.versionName
			    + " signatures=" + (pi.signatures == null ? "null" : pi.signatures.length + " first=" + (pi.signatures.length > 0 ? pi.signatures[0].toCharsString().substring(0, 16) : "-"));
		}});
		check("getApplicationInfo(gms, META_DATA)", new Check() { public String run() throws Throwable {
			ApplicationInfo ai = pm.getApplicationInfo(GMS, PackageManager.GET_META_DATA);
			return "enabled=" + ai.enabled + " flags=0x" + Integer.toHexString(ai.flags)
			    + " gms.version=" + (ai.metaData == null ? "null" : ai.metaData.get("com.google.android.gms.version"));
		}});
		check("getPackageInfo(vending)", new Check() { public String run() throws Throwable {
			return "versionCode=" + pm.getPackageInfo("com.android.vending", 0).versionCode;
		}});
		check("getPackageInfo(gsf)", new Check() { public String run() throws Throwable {
			return "packageName=" + pm.getPackageInfo("com.google.android.gsf", 0).packageName;
		}});
		check("getApplicationEnabledSetting(gms)", new Check() { public String run() throws Throwable {
			return "" + pm.getApplicationEnabledSetting(GMS);
		}});
		check("createPackageContext(gms, INCLUDE_CODE)", new Check() { public String run() throws Throwable {
			Context c = createPackageContext(GMS, Context.CONTEXT_INCLUDE_CODE | Context.CONTEXT_IGNORE_SECURITY);
			return "pkg=" + c.getPackageName() + " cl=" + (c.getClassLoader() != null)
			    + " nativeLibraryDir=" + c.getApplicationInfo().nativeLibraryDir;
		}});
		check("query gservices", new Check() { public String run() throws Throwable {
			Cursor cur = getContentResolver().query(Uri.parse("content://com.google.android.gsf.gservices"), null, null, new String[] {"android_id"}, null);
			if (cur == null) return "cursor=null";
			String r = "rows=" + cur.getCount();
			cur.close();
			return r;
		}});
		check("query chimera (dynamite)", new Check() { public String run() throws Throwable {
			Cursor cur = getContentResolver().query(Uri.parse("content://com.google.android.gms.chimera/api/com.google.android.gms.measurement.dynamite"), null, null, null, null);
			if (cur == null) return "cursor=null";
			String r = "rows=" + cur.getCount();
			cur.close();
			return r;
		}});
		check("bindService(gms BIND)", new Check() { public String run() throws Throwable {
			Intent i = new Intent("com.google.android.gms.common.service.START").setPackage(GMS);
			boolean ok = bindService(i, new ServiceConnection() {
				public void onServiceConnected(ComponentName n, IBinder s) { Log.i(T, "OK   onServiceConnected " + n); }
				public void onServiceDisconnected(ComponentName n) {}
			}, Context.BIND_AUTO_CREATE);
			return "bindService returned " + ok;
		}});
		Log.i(T, "DONE");
	}
}

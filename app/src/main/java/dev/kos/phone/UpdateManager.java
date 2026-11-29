package dev.kos.phone;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;

import androidx.core.content.FileProvider;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class UpdateManager {
    private static final String RELEASE_API =
            "https://api.github.com/repos/KaiDevious/kOS-PhoneOS/releases/latest";
    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private UpdateManager() { }

    public static void check(Activity activity) {
        if (activity.isFinishing()) return;
        new AlertDialog.Builder(activity)
                .setTitle("kOS updater")
                .setMessage("Checking GitHub Releases for an update for this exact app variant…")
                .setNegativeButton("Close", null)
                .show();
        EXECUTOR.execute(() -> {
            try {
                JSONObject release = getJson(RELEASE_API);
                String tag = release.optString("tag_name", "");
                String expectedAsset = BuildConfig.FLAVOR.equals("emulator")
                        ? "kos-phoneos-emulator.apk" : "kos-phoneos-physical.apk";
                JSONArray assets = release.optJSONArray("assets");
                JSONObject match = null;
                if (assets != null) {
                    for (int i = 0; i < assets.length(); i++) {
                        JSONObject asset = assets.optJSONObject(i);
                        if (asset != null && expectedAsset.equals(asset.optString("name"))) {
                            match = asset;
                            break;
                        }
                    }
                }
                if (match == null) throw new IllegalStateException(
                        "The latest release does not contain " + expectedAsset + ".");
                String latestVersion = tag.startsWith("v") ? tag.substring(1) : tag;
                String currentVersion = BuildConfig.VERSION_NAME
                        .replace("-emu-debug", "").replace("-physical-debug", "")
                        .replace("-emu", "").replace("-physical", "");
                if (compareVersions(latestVersion, currentVersion) <= 0) {
                    show(activity, "You're up to date",
                            "Installed version: " + BuildConfig.VERSION_NAME
                            + "\nLatest release: " + tag
                            + "\n\nNo newer update is available for this variant.");
                    return;
                }
                JSONObject selected = match;
                show(activity, "Update available · " + tag,
                        "This is the " + BuildConfig.FLAVOR + " update. The APK will be checked against your installed package ID before Android's installer opens.",
                        () -> downloadAndInstall(activity, selected.optString("browser_download_url", "")));
            } catch (Exception e) {
                show(activity, "Update check failed",
                        e.getMessage() == null ? "Could not check GitHub Releases." : e.getMessage());
            }
        });
    }

    private static JSONObject getJson(String address) throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL(address).openConnection();
        c.setConnectTimeout(12000);
        c.setReadTimeout(15000);
        c.setRequestProperty("Accept", "application/vnd.github+json");
        c.setRequestProperty("X-GitHub-Api-Version", "2022-11-28");
        try (InputStream in = c.getInputStream()) {
            byte[] bytes = readAll(in);
            return new JSONObject(new String(bytes, java.nio.charset.StandardCharsets.UTF_8));
        } finally {
            c.disconnect();
        }
    }

    private static byte[] readAll(InputStream in) throws Exception {
        java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        int n;
        while ((n = in.read(buffer)) != -1) out.write(buffer, 0, n);
        return out.toByteArray();
    }

    private static int compareVersions(String left, String right) {
        String[] a = left.split("[.+-]");
        String[] b = right.split("[.+-]");
        for (int i = 0; i < Math.max(a.length, b.length); i++) {
            int x = i < a.length ? number(a[i]) : 0;
            int y = i < b.length ? number(b[i]) : 0;
            if (x != y) return Integer.compare(x, y);
        }
        return 0;
    }

    private static int number(String value) {
        try { return Integer.parseInt(value); } catch (NumberFormatException ignored) { return 0; }
    }

    private static void downloadAndInstall(Activity activity, String address) {
        if (address.isEmpty()) {
            show(activity, "Update unavailable", "The release asset has no download URL.");
            return;
        }
        EXECUTOR.execute(() -> {
            File apk = new File(activity.getCacheDir(), "kos-update.apk");
            try {
                HttpURLConnection c = (HttpURLConnection) new URL(address).openConnection();
                c.setConnectTimeout(15000);
                c.setReadTimeout(30000);
                try (InputStream in = c.getInputStream(); FileOutputStream out = new FileOutputStream(apk)) {
                    byte[] buffer = new byte[16384];
                    int n;
                    while ((n = in.read(buffer)) != -1) out.write(buffer, 0, n);
                } finally {
                    c.disconnect();
                }

                PackageManager pm = activity.getPackageManager();
                PackageInfo archive = pm.getPackageArchiveInfo(apk.getAbsolutePath(), 0);
                if (archive == null || !activity.getPackageName().equals(archive.packageName)) {
                    throw new SecurityException("Wrong app variant. This APK package ID does not match the installed app. Installation was blocked.");
                }
                Uri uri = FileProvider.getUriForFile(activity,
                        activity.getPackageName() + ".updater.provider", apk);
                Intent install = new Intent(Intent.ACTION_INSTALL_PACKAGE);
                install.setData(uri);
                install.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                MAIN.post(() -> {
                    if (!activity.isFinishing()) activity.startActivity(install);
                });
            } catch (Exception e) {
                apk.delete();
                show(activity, "Update could not be installed",
                        e.getMessage() == null ? "Download or package verification failed." : e.getMessage());
            }
        });
    }

    private interface Confirm { void run(); }

    private static void show(Activity activity, String title, String message) {
        show(activity, title, message, null);
    }

    private static void show(Activity activity, String title, String message, Confirm confirm) {
        MAIN.post(() -> {
            if (activity.isFinishing()) return;
            AlertDialog.Builder dialog = new AlertDialog.Builder(activity)
                    .setTitle(title).setMessage(message).setNegativeButton("Close", null);
            if (confirm != null) dialog.setPositiveButton("Download update", (d, w) -> confirm.run());
            dialog.show();
        });
    }
}

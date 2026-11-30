package dev.kos.phone;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.MotionEvent;
import android.os.Build;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.animation.ValueAnimator;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.BlurMaskFilter;
import android.view.animation.LinearInterpolator;
import android.widget.LinearLayout;
import android.widget.FrameLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.text.Editable;
import android.text.TextWatcher;
import android.content.pm.ResolveInfo;

import java.text.DateFormat;
import java.text.Collator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.Date;

public class MainActivity extends Activity {
    private static final String[] THEMES = {"Dark", "Light", "Lamplight", "Liquid Glass"};
    private int themeIndex = 0;
    private String rainMode = "off";
    private final Handler uiHandler = new Handler(Looper.getMainLooper());
    private View overlay;
    private boolean introComplete = false;
    private boolean standbyVisible = false;
    private float touchStartY = 0f;
    private final Runnable standbyTimeout = () -> { if (introComplete && !standbyVisible) showStandby(); };
    private String page = "Home";
    private boolean wifiOn = true;
    private boolean bluetoothOn = true;
    private boolean doNotDisturb = false;
    private boolean syncOn = true;
    private int brightnessLevel = 72;
    private int volumeLevel = 48;
    private LinearLayout root;
    private FrameLayout stageRoot;
    private Palette p;

    private static class Palette {
        int bg, surface, surfaceAlt, text, muted, accent, accentText, stroke;
        Palette(int bg, int surface, int surfaceAlt, int text, int muted, int accent, int accentText, int stroke) {
            this.bg = bg; this.surface = surface; this.surfaceAlt = surfaceAlt;
            this.text = text; this.muted = muted; this.accent = accent;
            this.accentText = accentText; this.stroke = stroke;
        }
    }

    // Color values mirror the four official kOS website themes. Keep these semantic
    // tokens aligned with kaidevious.github.io/kOS rather than inventing phone-only palettes.
    private Palette palette() {
        switch (THEMES[themeIndex]) {
            case "Dark":
                return new Palette(Color.rgb(4, 5, 7), Color.rgb(9, 12, 17), Color.rgb(13, 17, 24),
                        Color.rgb(205, 214, 225), Color.rgb(118, 131, 154), Color.rgb(44, 98, 207),
                        Color.WHITE, Color.rgb(22, 28, 38));
            case "Lamplight":
                return new Palette(Color.rgb(21, 16, 10), Color.rgb(28, 21, 13), Color.rgb(36, 27, 16),
                        Color.rgb(242, 231, 212), Color.rgb(187, 168, 134), Color.rgb(217, 154, 78),
                        Color.rgb(21, 16, 10), Color.rgb(56, 41, 26));
            case "Liquid Glass":
                return new Palette(Color.rgb(25, 28, 34), Color.rgb(43, 47, 55), Color.rgb(57, 62, 72),
                        Color.rgb(244, 246, 250), Color.rgb(190, 197, 208), Color.rgb(173, 184, 202),
                        Color.rgb(25, 28, 34), Color.rgb(92, 101, 116));
            default: // Light — the site's intentional ash-gray, dark-surface light theme.
                return new Palette(Color.rgb(49, 51, 56), Color.rgb(43, 45, 49), Color.rgb(56, 58, 64),
                        Color.rgb(219, 222, 225), Color.rgb(181, 186, 193), Color.rgb(76, 125, 230),
                        Color.WHITE, Color.rgb(65, 67, 74));
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        android.content.SharedPreferences prefs = getSharedPreferences("kos-phoneos", MODE_PRIVATE);
        themeIndex = Math.max(0, Math.min(THEMES.length - 1, prefs.getInt("theme_index", 0)));
        rainMode = "off";
        render();
        playWebsiteIntro();
    }

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private GradientDrawable shape(int color, int stroke, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        if (stroke != 0) d.setStroke(dp(1), stroke);
        return d;
    }

    // Layered translucent surfaces and a fine highlight create a Liquid Glass feel
    // while remaining compatible with Android 8.0+ and emulator rendering.
    private GradientDrawable glassShape(int radius) {
        GradientDrawable d = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{Color.argb(38, 255, 255, 255), Color.argb(18, 255, 255, 255)});
        d.setCornerRadius(dp(radius));
        d.setStroke(dp(1), Color.argb(62, 255, 255, 255));
        return d;
    }

    private GradientDrawable accentShape(int radius) {
        int start = p.accent;
        int end = p.accent;
        switch (THEMES[themeIndex]) {
            case "Dark": end = Color.rgb(22, 48, 110); break;
            case "Light": end = Color.rgb(36, 68, 143); break;
            case "Lamplight": end = Color.rgb(138, 85, 27); break;
            case "Liquid Glass":
                start = Color.rgb(107, 114, 128);
                end = Color.rgb(58, 63, 71);
                break;
        }
        GradientDrawable d = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{start, end});
        d.setCornerRadius(dp(radius));
        return d;
    }

    private TextView label(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setGravity(Gravity.CENTER_VERTICAL);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }

    private LinearLayout column() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    private LinearLayout row() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.HORIZONTAL);
        l.setGravity(Gravity.CENTER_VERTICAL);
        return l;
    }

    private void pad(View v, int left, int top, int right, int bottom) {
        v.setPadding(dp(left), dp(top), dp(right), dp(bottom));
    }

    private LinearLayout.LayoutParams lp(int width, int height) {
        return new LinearLayout.LayoutParams(width < 0 ? width : dp(width), height < 0 ? height : dp(height));
    }

    private void gap(LinearLayout parent, int height) {
        View v = new View(this);
        parent.addView(v, lp(1, height));
    }

    private void card(LinearLayout parent, View child) {
        child.setBackground(shape(p.surface, p.stroke, "Liquid Glass".equals(THEMES[themeIndex]) ? 14 : 3));
        child.setElevation(dp(2));
        pad(child, 16, 15, 16, 15);
        LinearLayout.LayoutParams params = lp(-1, -2);
        params.bottomMargin = dp(11);
        parent.addView(child, params);
    }

    private LinearLayout metroTile(String title, String subtitle, String glyph, int color, Runnable action) {
        LinearLayout tile = column();
        tile.setGravity(Gravity.BOTTOM);
        tile.setBackground(shape(color, 0, 2));
        pad(tile, 14, 12, 14, 13);
        tile.addView(label(glyph, 27, Color.WHITE, false));
        tile.addView(new View(this), lp(1, 13));
        tile.addView(label(title, 17, Color.WHITE, true));
        if (subtitle != null && !subtitle.isEmpty()) tile.addView(label(subtitle, 11, Color.argb(220,255,255,255), false));
        tile.setOnClickListener(v -> action.run());
        return tile;
    }

    private void addTileRow(LinearLayout parent, View left, View right, int height) {
        LinearLayout tiles = row();
        LinearLayout.LayoutParams a = new LinearLayout.LayoutParams(0, dp(height), 1);
        a.rightMargin = dp(6);
        LinearLayout.LayoutParams b = new LinearLayout.LayoutParams(0, dp(height), 1);
        b.leftMargin = dp(6);
        tiles.addView(left, a);
        tiles.addView(right, b);
        LinearLayout.LayoutParams rowParams = lp(-1, height);
        rowParams.bottomMargin = dp(12);
        parent.addView(tiles, rowParams);
    }

    private class AmbientBackdropView extends View {
        private final Paint glow = new Paint(Paint.ANTI_ALIAS_FLAG);
        AmbientBackdropView() { super(MainActivity.this); setLayerType(View.LAYER_TYPE_SOFTWARE, null); }
        @Override protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            canvas.drawColor(p.bg);
            glow.setColor(Color.argb(65, Color.red(p.accent), Color.green(p.accent), Color.blue(p.accent)));
            glow.setMaskFilter(new BlurMaskFilter(dp(70), BlurMaskFilter.Blur.NORMAL));
            canvas.drawCircle(getWidth() * .82f, getHeight() * .18f, dp(95), glow);
            glow.setColor(Color.argb(35, 127, 189, 242));
            canvas.drawCircle(getWidth() * .12f, getHeight() * .62f, dp(115), glow);
            glow.setMaskFilter(null);
        }
    }

    private void render() {
        p = palette();
        Window w = getWindow();
        if (Build.VERSION.SDK_INT >= 30) w.setDecorFitsSystemWindows(true);
        w.setStatusBarColor(p.bg);
        w.setNavigationBarColor(p.bg);
        // All four official website themes use dark surfaces with light foregrounds.
        w.getDecorView().setSystemUiVisibility(0);

        root = column();
        root.setBackgroundColor(Color.TRANSPARENT);
        pad(root, 22, 12, 22, 12);

        LinearLayout top = row();
        LinearLayout brand = column();
        LogoRainView wordmark = new LogoRainView();
        brand.addView(wordmark, lp(170, 76));
        top.addView(brand, new LinearLayout.LayoutParams(0, -2, 1));
        TextView avatar = label("K", 18, p.accentText, true);
        avatar.setGravity(Gravity.CENTER);
        avatar.setBackground(shape(p.accent, 0, 30));
        top.addView(avatar, lp(44, 44));
        root.addView(top);
        gap(root, 18);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(false);
        LinearLayout content = column();
        if ("Home".equals(page)) buildHome(content);
        else if ("Devices".equals(page)) buildDevices(content);
        else if ("Apps".equals(page)) buildApps(content);
        else buildSettings(content);
        scroll.addView(content);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        LinearLayout nav = row();
        nav.setBackground(shape(p.surface, p.stroke, 10));
        nav.setElevation(dp(8));
        pad(nav, 7, 7, 7, 7);
        addNav(nav, "⌂", "Home");
        addNav(nav, "▦", "Apps");
        addNav(nav, "◈", "Devices");
        addNav(nav, "⚙", "Settings");
        LinearLayout.LayoutParams navParams = lp(-1, 58);
        navParams.topMargin = dp(8);
        root.addView(nav, navParams);
        stageRoot = new FrameLayout(this);
        stageRoot.addView(new AmbientBackdropView(), new FrameLayout.LayoutParams(-1, -1));
        stageRoot.addView(root, new FrameLayout.LayoutParams(-1, -1));
        setContentView(stageRoot);
        stageRoot.setOnTouchListener((v, event) -> {
            if (standbyVisible && event.getAction() == MotionEvent.ACTION_UP) {
                float dy = event.getY() - touchStartY;
                if (Math.abs(dy) > dp(28)) revealLauncher();
                return true;
            }
            if (event.getAction() == MotionEvent.ACTION_DOWN) touchStartY = event.getY();
            return false;
        });
        if (introComplete && standbyVisible) { standbyVisible = false; showStandby(); }
        else if (introComplete) resetStandbyTimer();
    }

    private void playWebsiteIntro() {
        LinearLayout boot = column();
        boot.setBackgroundColor(Color.rgb(0, 0, 0));
        pad(boot, 22, 26, 22, 22);
        TextView log = label("", 12, Color.rgb(201, 212, 224), false);
        log.setTypeface(Typeface.MONOSPACE);
        log.setGravity(Gravity.TOP);
        boot.addView(log, new LinearLayout.LayoutParams(-1, 0, 1));
        View track = new View(this);
        track.setBackground(shape(Color.rgb(22, 28, 38), 0, 3));
        boot.addView(track, lp(-1, 3));
        TextView hint = label("tap to skip", 11, Color.rgb(92, 104, 120), false);
        boot.addView(hint);
        FrameLayout frame = new FrameLayout(this);
        frame.addView(boot, new FrameLayout.LayoutParams(-1, -1));
        overlay = frame;
        stageRoot.addView(frame, new FrameLayout.LayoutParams(-1, -1));
        String[] lines = {
            "kOS 1.0 LTS (Kali rolling) — tty1",
            "",
            "[    0.000000] Linux version 6.x-kos (builder@kos) #1 SMP PREEMPT_DYNAMIC",
            "[    0.004211] Command line: BOOT_IMAGE=/vmlinuz root=UUID=kOS ro quiet splash",
            "[    0.118900] Memory: 8129M available",
            "[    0.240133] Detected CPU: Intel(R) Core(TM) — 6 cores",
            "[  OK  ] Started Load Kernel Modules",
            "[  OK  ] Mounted /boot",
            "[  OK  ] Mounted /home",
            "[  OK  ] Reached target Local File Systems",
            "[  OK  ] Started udev Kernel Device Manager",
            "[  OK  ] Started Network Manager",
            "         bringing up eth0 ........ done",
            "[  OK  ] Reached target Network",
            "[  OK  ] Started D-Bus System Message Bus",
            "[  OK  ] Started PulseAudio sound server (no beeps)",
            "[  OK  ] Started Bluetooth service",
            "[  OK  ] Started Wine (Windows app layer)",
            "[  OK  ] Started Apple file support (HEIC, HFS+)",
            "[  OK  ] Started Login Service",
            "[  OK  ] Started kOS notifier",
            "         checking for broadcasts ...... ok",
            "[  OK  ] Started Permit User Sessions",
            "[ WAIT ] Waiting for Plymouth splash to finish ...",
            "[  OK  ] Stopped Plymouth boot screen",
            "[  OK  ] Started SDDM display manager",
            "[  OK  ] Reached target Graphical Interface",
            "",
            "Starting KDE Plasma desktop ...",
            "         loading theme ......... done",
            "         mounting /home/you ... done",
            "         fetching message of the day ...",
            "",
            "welcome to kOS."
        };
        final int[] index = {0};
        final Runnable[] step = new Runnable[1];
        step[0] = () -> {
            if (overlay == null || introComplete) return;
            if (index[0] < lines.length) {
                log.append((index[0] == 0 ? "" : "\\n") + lines[index[0]]);
                index[0]++;
                uiHandler.postDelayed(step[0], index[0] < 6 ? 65 : (index[0] == 24 ? 850 : 125));
            } else finishWebsiteIntro();
        };
        frame.setOnClickListener(v -> finishWebsiteIntro());
        uiHandler.postDelayed(step[0], 180);
    }

    private void finishWebsiteIntro() {
        if (introComplete) return;
        introComplete = true;
        if (overlay != null && overlay.getParent() instanceof FrameLayout)
            ((FrameLayout) overlay.getParent()).removeView(overlay);
        overlay = null;
        showStandby();
    }

    private void showStandby() {
        if (!introComplete || standbyVisible) return;
        standbyVisible = true;
        uiHandler.removeCallbacks(standbyTimeout);
        FrameLayout stage = stageRoot;
        LinearLayout splash = column();
        splash.setGravity(Gravity.CENTER);
        splash.setBackgroundColor(p.bg);
        TextView logo = label("kOS", 76, p.text, true);
        logo.setGravity(Gravity.CENTER);
        logo.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        logo.setShadowLayer(dp(22), 0, 0, p.accent);
        splash.addView(logo);
        TextView prompt = label("SCROLL UP OR DOWN TO START", 11, p.muted, true);
        prompt.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams pp = lp(-1, 42);
        pp.topMargin = dp(22);
        splash.addView(prompt, pp);
        overlay = splash;
        stage.addView(splash, new FrameLayout.LayoutParams(-1, -1));
        splash.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_DOWN) { touchStartY = event.getY(); return true; }
            if (event.getAction() == MotionEvent.ACTION_UP) {
                if (Math.abs(event.getY() - touchStartY) > dp(28)) revealLauncher();
                return true;
            }
            return true;
        });
    }

    private void revealLauncher() {
        if (!standbyVisible) return;
        standbyVisible = false;
        if (overlay != null && overlay.getParent() instanceof FrameLayout)
            ((FrameLayout) overlay.getParent()).removeView(overlay);
        overlay = null;
        resetStandbyTimer();
    }

    private void resetStandbyTimer() {
        if (!introComplete || standbyVisible) return;
        uiHandler.removeCallbacks(standbyTimeout);
        uiHandler.postDelayed(standbyTimeout, 3 * 60 * 1000L);
    }

    @Override public void onUserInteraction() {
        super.onUserInteraction();
        resetStandbyTimer();
    }

    @Override protected void onPause() {
        super.onPause();
        uiHandler.removeCallbacks(standbyTimeout);
    }

    @Override protected void onResume() {
        super.onResume();
        resetStandbyTimer();
    }

    private void buildHome(LinearLayout content) {
        content.addView(label("KOS PHONEOS  /  PREVIEW", 11, p.accent, true));
        TextView heading = label("Good " + timeOfDay() + ".", 34, p.text, true);
        heading.setTypeface(Typeface.create("sans-serif-light", Typeface.NORMAL));
        content.addView(heading);
        content.addView(label(DateFormat.getDateInstance(DateFormat.FULL).format(new Date()), 13, p.muted, false));
        gap(content, 12);
        addPinnedApps(content);
        gap(content, 18);
        TextView section = label("Start", 21, p.text, true);
        section.setTypeface(Typeface.create("sans-serif-light", Typeface.NORMAL));
        content.addView(section);
        gap(content, 10);
        addTileRow(content,
                metroTile("Devices", "Connect your gear", "◈", Color.rgb(0, 120, 215), () -> { page = "Devices"; render(); }),
                metroTile("Quick settings", "Your controls", "⚙", Color.rgb(105, 85, 160), () -> { page = "Settings"; render(); }), 142);
        addTileRow(content,
                metroTile("Wi-Fi", wifiOn ? "Connected preview" : "Turned off", "◉", wifiOn ? Color.rgb(0, 153, 188) : Color.rgb(75, 85, 95), () -> { wifiOn = !wifiOn; render(); }),
                metroTile("Bluetooth", bluetoothOn ? "On" : "Off", "ᛒ", Color.rgb(0, 99, 177), () -> { bluetoothOn = !bluetoothOn; render(); }), 112);
        addTileRow(content,
                metroTile("Focus", doNotDisturb ? "Enabled" : "Quiet your space", "☾", Color.rgb(125, 75, 135), () -> { doNotDisturb = !doNotDisturb; render(); }),
                metroTile("Unlock", "Explore setup", "⌑", Color.rgb(155, 95, 35), () -> showUnlockFlow()), 112);
        gap(content, 10);
        TextView personalize = label("Make it yours", 21, p.text, true);
        personalize.setTypeface(Typeface.create("sans-serif-light", Typeface.NORMAL));
        content.addView(personalize);
        gap(content, 8);
        LinearLayout appearance = column();
        appearance.addView(label("COLOR & SHADES", 10, p.accent, true));
        gap(appearance, 5);
        appearance.addView(label("Current palette: " + THEMES[themeIndex], 16, p.text, true));
        gap(appearance, 8);
        appearance.addView(smallButton("Change colors", () -> { themeIndex = (themeIndex + 1) % THEMES.length; render(); }));
        card(content, appearance);
        LinearLayout sliders = column();
        sliders.addView(label("Display & sound", 16, p.text, true));
        gap(sliders, 8);
        addPreviewSlider(sliders, "Brightness", brightnessLevel, value -> brightnessLevel = value);
        addPreviewSlider(sliders, "Volume", volumeLevel, value -> volumeLevel = value);
        sliders.addView(label("Preview only — these do not change Android system settings.", 11, p.muted, false));
        card(content, sliders);
        content.addView(label("Metro-inspired layout · Theme choices change shades and accent colors, not the layout.", 11, p.muted, false));
    }


    private void buildApps(LinearLayout content) {
        content.addView(label("YOUR PHONE", 11, p.accent, true));
        content.addView(label("All apps", 30, p.text, true));
        content.addView(label("Search, launch, or long-press an app to pin it to Home.", 13, p.muted, false));
        gap(content, 14);
        EditText search = new EditText(this);
        search.setSingleLine(true);
        search.setTextSize(15);
        search.setTextColor(p.text);
        search.setHintTextColor(p.muted);
        search.setHint("⌕   Search installed apps");
        search.setPadding(dp(16), 0, dp(16), 0);
        search.setBackground(shape(p.surfaceAlt, p.stroke, 14));
        content.addView(search, lp(-1, 52));
        gap(content, 14);
        LinearLayout results = column();
        content.addView(results);
        List<ResolveInfo> apps = new ArrayList<>();
        android.content.Intent query = new android.content.Intent(android.content.Intent.ACTION_MAIN, null);
        query.addCategory(android.content.Intent.CATEGORY_LAUNCHER);
        apps.addAll(getPackageManager().queryIntentActivities(query, 0));
        Collections.sort(apps, (a, b) -> Collator.getInstance().compare(
                String.valueOf(a.loadLabel(getPackageManager())), String.valueOf(b.loadLabel(getPackageManager()))));
        Runnable[] update = new Runnable[1];
        update[0] = () -> {
            results.removeAllViews();
            String term = search.getText().toString().trim().toLowerCase(java.util.Locale.ROOT);
            List<ResolveInfo> filtered = new ArrayList<>();
            for (ResolveInfo info : apps) {
                String title = String.valueOf(info.loadLabel(getPackageManager()));
                if (title.toLowerCase(java.util.Locale.ROOT).contains(term)) filtered.add(info);
            }
            if (filtered.isEmpty()) {
                TextView empty = label("No apps match that search.", 14, p.muted, false);
                pad(empty, 8, 18, 8, 18);
                results.addView(empty);
                return;
            }
            LinearLayout gridRow = null;
            int count = 0;
            for (ResolveInfo info : filtered) {
                if (count % 3 == 0) {
                    gridRow = row();
                    LinearLayout.LayoutParams rowParams = lp(-1, 112);
                    rowParams.bottomMargin = dp(7);
                    results.addView(gridRow, rowParams);
                }
                final String packageName = info.activityInfo.packageName;
                final String title = String.valueOf(info.loadLabel(getPackageManager()));
                LinearLayout cell = column();
                cell.setGravity(Gravity.CENTER);
                cell.setBackground(shape(p.surface, p.stroke, 12));
                android.widget.ImageView icon = new android.widget.ImageView(this);
                try { icon.setImageDrawable(info.loadIcon(getPackageManager())); } catch (Exception ignored) { }
                cell.addView(icon, lp(42, 42));
                TextView name = label(title, 11, p.text, true);
                name.setGravity(Gravity.CENTER);
                name.setMaxLines(2);
                name.setEllipsize(android.text.TextUtils.TruncateAt.END);
                cell.addView(name, lp(-1, 34));
                cell.setOnClickListener(v -> {
                    android.content.Intent launch = getPackageManager().getLaunchIntentForPackage(packageName);
                    if (launch != null) {
                        try { startActivity(launch); } catch (Exception e) { showMessage("Android could not open " + title + "."); }
                    } else showMessage(title + " does not expose a launchable activity.");
                });
                cell.setOnLongClickListener(v -> {
                    android.content.SharedPreferences prefs = getSharedPreferences("kos-phoneos", MODE_PRIVATE);
                    Set<String> pins = new java.util.HashSet<>(prefs.getStringSet("pinned_apps", new java.util.HashSet<>()));
                    if (pins.contains(packageName)) { pins.remove(packageName); showMessage(title + " unpinned from Home."); }
                    else { pins.add(packageName); showMessage(title + " pinned to Home."); }
                    prefs.edit().putStringSet("pinned_apps", pins).apply();
                    return true;
                });
                LinearLayout.LayoutParams cellParams = new LinearLayout.LayoutParams(0, -1, 1);
                cellParams.leftMargin = dp(3);
                cellParams.rightMargin = dp(3);
                gridRow.addView(cell, cellParams);
                count++;
            }
        };
        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { update[0].run(); }
            @Override public void afterTextChanged(Editable s) { }
        });
        update[0].run();
    }

    private void addPinnedApps(LinearLayout parent) {
        Set<String> pins = getSharedPreferences("kos-phoneos", MODE_PRIVATE).getStringSet("pinned_apps", new java.util.HashSet<>());
        if (pins.isEmpty()) {
            parent.addView(label("No pinned apps yet. Open All apps and long-press an app to pin it here.", 12, p.muted, false));
            return;
        }
        LinearLayout strip = row();
        int count = 0;
        for (String packageName : pins) {
            if (count >= 4) break;
            try {
                String title = String.valueOf(getPackageManager().getApplicationLabel(getPackageManager().getApplicationInfo(packageName, 0)));
                LinearLayout item = column();
                item.setGravity(Gravity.CENTER);
                android.widget.ImageView icon = new android.widget.ImageView(this);
                icon.setImageDrawable(getPackageManager().getApplicationIcon(packageName));
                item.addView(icon, lp(38, 38));
                TextView name = label(title, 10, p.text, true);
                name.setGravity(Gravity.CENTER);
                name.setMaxLines(1);
                name.setEllipsize(android.text.TextUtils.TruncateAt.END);
                item.addView(name, lp(-1, 24));
                item.setOnClickListener(v -> {
                    android.content.Intent launch = getPackageManager().getLaunchIntentForPackage(packageName);
                    if (launch != null) startActivity(launch);
                });
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, dp(76), 1);
                params.rightMargin = dp(5);
                strip.addView(item, params);
                count++;
            } catch (Exception ignored) { }
        }
        parent.addView(strip);
    }

    private String timeOfDay() {
        int hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY);
        if (hour < 12) return "morning";
        if (hour < 18) return "afternoon";
        return "evening";
    }

    private void cardless(LinearLayout parent, View child) {
        LinearLayout.LayoutParams params = lp(-1, -2);
        parent.addView(child, params);
    }

    private void sectionTitle(LinearLayout parent, String title, String subtitle) {
        TextView t = label(title, 18, p.text, true);
        parent.addView(t);
        TextView s = label(subtitle, 12, p.muted, false);
        parent.addView(s);
        gap(parent, 10);
    }

    private void control(LinearLayout parent, String glyph, String name, boolean active, Runnable action) {
        LinearLayout item = column();
        item.setGravity(Gravity.CENTER);
        item.setBackground(shape(active ? p.accent : p.surface, active ? 0 : p.stroke, 18));
        pad(item, 5, 11, 5, 10);
        TextView icon = label(glyph, 20, active ? p.accentText : p.text, true);
        icon.setGravity(Gravity.CENTER);
        TextView text = label(name, 11, active ? p.accentText : p.muted, true);
        text.setGravity(Gravity.CENTER);
        item.addView(icon);
        gap(item, 4);
        item.addView(text);
        item.setOnClickListener(v -> action.run());
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, dp(78), 1);
        params.rightMargin = dp(7);
        parent.addView(item, params);
    }

    private interface LevelChanged { void onChanged(int value); }

    private void addPreviewSlider(LinearLayout parent, String title, int initial, LevelChanged changed) {
        TextView caption = label(title + "  ·  " + initial + "%", 13, p.text, true);
        parent.addView(caption);
        SeekBar seek = new SeekBar(this);
        seek.setMax(100);
        seek.setProgress(initial);
        seek.setProgressTintList(android.content.res.ColorStateList.valueOf(p.accent));
        seek.setThumbTintList(android.content.res.ColorStateList.valueOf(p.accent));
        seek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar bar, int value, boolean fromUser) {
                caption.setText(title + "  ·  " + value + "%");
                if (fromUser) changed.onChanged(value);
            }
            @Override public void onStartTrackingTouch(SeekBar bar) { }
            @Override public void onStopTrackingTouch(SeekBar bar) { }
        });
        parent.addView(seek, lp(-1, 34));
    }

    private Button smallButton(String title, Runnable action) {
        Button b = new Button(this);
        b.setText(title);
        b.setTextSize(11);
        b.setAllCaps(false);
        b.setTextColor(p.accentText);
        b.setBackground(accentShape(16));
        b.setPadding(dp(10), 0, dp(10), 0);
        b.setMinHeight(dp(40));
        b.setMinimumHeight(dp(40));
        b.setOnClickListener(v -> action.run());
        return b;
    }

    // kOS website wordmark treatment: Sora-like bold lettering, brand gradient,
    // cursor-light bloom, and animated rain falling from the letters.
    private class LogoRainView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final java.util.ArrayList<float[]> drops = new java.util.ArrayList<>();
        private long last = 0;
        LogoRainView() { super(MainActivity.this); setLayerType(View.LAYER_TYPE_SOFTWARE, null); }
        @Override protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float scale = getResources().getDisplayMetrics().scaledDensity;
            paint.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
            paint.setTextSize(42 * scale);
            paint.setStyle(Paint.Style.FILL);
            paint.setTextAlign(Paint.Align.LEFT);
            String word = "kOS";
            float x = dp(2), baseline = dp(49);
            int top = Color.rgb(127, 189, 242);
            int bottom = p.accent;
            paint.setShadowLayer(dp(15), 0, 0, Color.argb(115, Color.red(p.accent), Color.green(p.accent), Color.blue(p.accent)));
            paint.setShader(new android.graphics.LinearGradient(x, dp(8), x + dp(112), baseline,
                    new int[]{top, p.accent, bottom}, null, android.graphics.Shader.TileMode.CLAMP));
            canvas.drawText(word, x, baseline, paint);
            paint.clearShadowLayer();
            paint.setShader(null);
            return;
        }
    }

    // Optional full-screen rain layer. It is non-interactive and pauses when hidden.
    private class RainOverlayView extends View {
        private final Paint rainPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final java.util.ArrayList<float[]> drops = new java.util.ArrayList<>();
        RainOverlayView() { super(MainActivity.this); setLayerType(View.LAYER_TYPE_SOFTWARE, null); setClickable(false); }
        @Override protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            if (!"full".equals(rainMode)) return;
            int w = getWidth(), h = getHeight();
            for (int i=0; i<Math.max(2, w/18); i++) if (Math.random()<.10) drops.add(new float[]{(float)Math.random()*w, -dp(10), dp((float)(5+Math.random()*13)), (float)(.25+Math.random()*.35)});
            for (int i=drops.size()-1; i>=0; i--) {
                float[] d=drops.get(i); d[1]+=d[2];
                rainPaint.setColor(Color.argb((int)(d[3]*150), 127, 189, 242));
                rainPaint.setStrokeWidth(dp(1));
                canvas.drawLine(d[0], d[1]-d[2]*2, d[0], d[1], rainPaint);
                if(d[1]>h) drops.remove(i);
            }
            postInvalidateDelayed(32);
        }
    }

    private void buildDevices(LinearLayout content) {
        content.addView(label("KOS CONNECT", 11, p.muted, true));
        content.addView(label("Your devices", 28, p.text, true));
        content.addView(label("Keep your kOS devices in sync, on your terms.", 13, p.muted, false));
        gap(content, 20);

        LinearLayout card = column();
        card.addView(label("＋   Pair a device", 18, p.text, true));
        gap(card, 7);
        card.addView(label("Device discovery and secure pairing are not connected in this preview yet.", 13, p.muted, false));
        gap(card, 12);
        card.addView(smallButton("Pairing preview", () -> showMessage("kOS Connect pairing is planned; no device connection is made in this preview.")));
        card(content, card);

        LinearLayout status = column();
        status.addView(label("This phone", 15, p.text, true));
        status.addView(label("kOS PhoneOS Preview · Android emulator", 12, p.muted, false));
        status.addView(label("Status: Local preview only", 12, p.muted, false));
        card(content, status);

        LinearLayout privacy = column();
        privacy.addView(label("Your data stays yours", 15, p.text, true));
        gap(privacy, 5);
        privacy.addView(label("This prototype does not sign in, upload data, or connect to a cloud service. Pairing and sync are not implemented.", 13, p.muted, false));
        card(content, privacy);
    }

    private void buildSettings(LinearLayout content) {
        content.addView(label("PERSONALIZE", 11, p.muted, true));
        content.addView(label("Settings", 28, p.text, true));
        content.addView(label("Shape your kOS experience.", 13, p.muted, false));
        gap(content, 20);

        LinearLayout theme = column();
        theme.addView(label("Appearance", 16, p.text, true));
        gap(theme, 5);
        theme.addView(label("Current theme: " + THEMES[themeIndex], 13, p.muted, false));
        gap(theme, 10);
        LinearLayout themes = row();
        for (String name : THEMES) {
            Button b = new Button(this);
            b.setText(name);
            b.setTextSize(10);
            b.setAllCaps(false);
            b.setTextColor(name.equals(THEMES[themeIndex]) ? p.accentText : p.text);
            b.setBackground(shape(name.equals(THEMES[themeIndex]) ? p.accent : p.surfaceAlt, p.stroke, 8));
            b.setPadding(dp(4), 0, dp(4), 0);
            b.setMinHeight(dp(42));
            b.setOnClickListener(v -> { for (int i = 0; i < THEMES.length; i++) if (THEMES[i].equals(name)) themeIndex = i; getSharedPreferences("kos-phoneos", MODE_PRIVATE).edit().putInt("theme_index", themeIndex).apply(); render(); });
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, dp(42), 1);
            params.rightMargin = dp(4);
            themes.addView(b, params);
        }
        theme.addView(themes);
        card(content, theme);

        LinearLayout privacy = column();
        privacy.addView(label("Privacy & security", 16, p.text, true));
        gap(privacy, 5);
        privacy.addView(label("No account, analytics, location, contacts, or cloud sync is used by this prototype.", 13, p.muted, false));
        card(content, privacy);

        LinearLayout about = column();
        about.addView(label("About kOS PhoneOS", 16, p.text, true));
        gap(about, 5);
        about.addView(label("Version " + BuildConfig.VERSION_NAME + "\\nPackage: " + getPackageName(), 13, p.muted, false));
        card(content, about);

        LinearLayout updater = column();
        updater.addView(label("App updates", 16, p.text, true));
        gap(updater, 5);
        updater.addView(label("Checks GitHub Releases and only accepts an APK whose package ID exactly matches this installed variant.", 13, p.muted, false));
        gap(updater, 10);
        updater.addView(smallButton("Check for updates", () -> UpdateManager.check(this)));
        card(content, updater);
    }

    private void addNav(LinearLayout nav, String glyph, String destination) {
        boolean selected = page.equals(destination);
        LinearLayout item = column();
        item.setGravity(Gravity.CENTER);
        if (selected) item.setBackground(shape(p.surfaceAlt, p.stroke, 8));
        TextView icon = label(glyph, 18, selected ? p.accent : p.muted, true);
        icon.setGravity(Gravity.CENTER);
        TextView title = label(destination, 10, selected ? p.text : p.muted, selected);
        title.setGravity(Gravity.CENTER);
        item.addView(icon);
        item.addView(title);
        item.setOnClickListener(v -> { page = destination; render(); });
        nav.addView(item, new LinearLayout.LayoutParams(0, -1, 1));
    }


    private void showUnlockFlow() {
        if ("emulator".equals(BuildConfig.FLAVOR)) {
            showEmulatorRootDemo();
        } else {
            showPhysicalDeviceSetup();
        }
    }

    private void showEmulatorRootDemo() {
        LinearLayout panel = column();
        panel.setGravity(Gravity.CENTER);
        TextView title = label("kOS Unlock · Emulator", 18, p.text, true);
        title.setGravity(Gravity.CENTER);
        panel.addView(title);
        gap(panel, 16);
        RootRingView ring = new RootRingView();
        panel.addView(ring, lp(190, 190));
        gap(panel, 12);
        TextView status = label("Tap Start to play the rooting animation.", 13, p.muted, false);
        status.setGravity(Gravity.CENTER);
        panel.addView(status);
        android.app.AlertDialog dialog = new android.app.AlertDialog.Builder(this)
                .setView(panel)
                .setPositiveButton("Start", null)
                .setNegativeButton("Close", null)
                .create();
        dialog.setOnShowListener(ignored -> dialog.getButton(android.app.AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            status.setText("Rooting your Pixel 9...");
            ring.start();
        }));
        dialog.show();
    }

    private class RootRingView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private float angle = 0f;
        private ValueAnimator animator;
        RootRingView() { super(MainActivity.this); }
        void start() {
            if (animator != null) animator.cancel();
            animator = ValueAnimator.ofFloat(0f, 360f);
            animator.setDuration(2200);
            animator.setRepeatCount(ValueAnimator.INFINITE);
            animator.setInterpolator(new LinearInterpolator());
            animator.addUpdateListener(a -> { angle = (float) a.getAnimatedValue(); invalidate(); });
            animator.start();
        }
        @Override protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float cx=getWidth()/2f, cy=getHeight()/2f, radius=Math.min(cx,cy)*0.68f;
            paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(dp(9));
            paint.setColor(Color.argb(45, Color.red(p.accent), Color.green(p.accent), Color.blue(p.accent))); canvas.drawCircle(cx,cy,radius,paint);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setColor(p.accent);
            canvas.drawArc(cx-radius,cy-radius,cx+radius,cy+radius,angle,275,false,paint);
            paint.setStyle(Paint.Style.FILL); paint.setColor(p.text);
            paint.setTextAlign(Paint.Align.CENTER); paint.setTextSize(dp(13));
            canvas.drawText("kOS",cx,cy+dp(5),paint);
        }
    }

    private void showPhysicalDeviceSetup() {
        LinearLayout form = column();
        form.setPadding(dp(8),dp(8),dp(8),dp(4));
        form.addView(label("Select your Pixel model", 14, p.text, true));
        Spinner models = new Spinner(this);
        String[] choices = {"Pixel 9 Pro", "Pixel 9 Pro XL", "Pixel 10 Pro", "Pixel 10 Pro XL"};
        models.setAdapter(new ArrayAdapter<String>(this, android.R.layout.simple_spinner_dropdown_item, choices));
        form.addView(models);
        gap(form, 12);
        form.addView(label("Android build number", 14, p.text, true));
        EditText build = new EditText(this);
        build.setSingleLine(true);
        build.setHint("e.g. BP1A.250505.005");
        form.addView(build);
        new android.app.AlertDialog.Builder(this)
                .setTitle("Physical Pixel setup")
                .setView(form)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Continue", (dialog, which) -> {
                    String buildNumber = build.getText().toString().trim();
                    if (buildNumber.isEmpty()) {
                        showMessage("Enter the Android build number before continuing.");
                        return;
                    }
                    confirmPhysicalStep(0, choices[models.getSelectedItemPosition()], buildNumber);
                }).show();
    }

    private void confirmPhysicalStep(int step, String model, String buildNumber) {
        String[] titles = {
            "Confirmation 1 of 3 · Device",
            "Confirmation 2 of 3 · Bootloader",
            "Confirmation 3 of 3 · Data and risk"
        };
        String[] messages = {
            "You selected " + model + " with build " + buildNumber + ". Confirm this is the exact device and build.",
            "Bootloader unlocking may require OEM unlocking to be enabled and can erase all user data. Confirm you understand.",
            "Rooting can reduce device security, trip integrity checks, and make the phone unbootable if the wrong image is used. Back up your data and use only files matching this exact build. Continue to the guided manual steps?"
        };
        new android.app.AlertDialog.Builder(this)
            .setTitle(titles[step]).setMessage(messages[step])
            .setNegativeButton("Cancel", (d,w) -> showMessage("Unlock setup cancelled. No device changes were made."))
            .setPositiveButton(step == 2 ? "Continue" : "Confirm", (d,w) -> {
                if (step < 2) confirmPhysicalStep(step+1, model, buildNumber);
                else showMessage("Device: " + model + "\\nBuild: " + buildNumber +
                    "\\n\\nNo rooting has been performed. This app cannot unlock or flash a phone by itself. The next step is to obtain the exact factory image for this build, verify it, then use Google's documented fastboot workflow from a computer. Never flash an image from a different build.");
            }).show();
    }

    private void showMessage(String message) {
        new android.app.AlertDialog.Builder(this)
                .setTitle("kOS PhoneOS Preview")
                .setMessage(message)
                .setPositiveButton("Got it", (dialog, which) -> dialog.dismiss())
                .show();
    }
}

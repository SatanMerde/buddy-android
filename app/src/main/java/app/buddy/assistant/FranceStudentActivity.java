package app.buddy.assistant;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.view.ViewGroup;
import android.webkit.CookieManager;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

/**
 * Signs in to France Student: its own site in a web view, then the session cookie is read from it. A sign-in the web
 * view can't do (some providers refuse embedded browsers) has the "Paste session key" button.
 */
public final class FranceStudentActivity extends Activity {
    private static final String[] COOKIES = {"__Secure-next-auth.session-token", "next-auth.session-token"};
    private final Handler main = new Handler(Looper.getMainLooper());
    private WebView web;
    private boolean saving;
    private String refused = "";
    /** Times the account portal was left for the AI site by itself (a limit, so it can't loop). */
    private int returns;

    private final Runnable watch = new Runnable() {
        @Override
        public void run() {
     String key = session();
     if (!key.isEmpty() && !key.equals(refused) && !saving) save(key);
            main.postDelayed(this, 1500);
        }
    };

    @Override
    protected void onCreate(Bundle state) {
 super.onCreate(state);
        setTitle(FranceStudent.NAME);
 LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setFitsSystemWindows(true);
        TextView hint = new TextView(this);
        hint.setText(R.string.fs_signin_hint);
        int pad = Math.round(12 * getResources().getDisplayMetrics().density);
 hint.setPadding(pad, pad, pad, pad);
        root.addView(hint);
        Button paste = new Button(this);
        paste.setText(R.string.fs_paste_key);
        paste.setOnClickListener(v -> paste());
        root.addView(paste);
        Button back = new Button(this);
        back.setText(R.string.fs_back_to_ai);
        back.setOnClickListener(v -> web.loadUrl(FranceStudent.SITE + "/login"));
        root.addView(back);
        web = new WebView(this);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
 s.setAllowFileAccess(false);
        s.setAllowContentAccess(false);
        web.setWebViewClient(new WebViewClient() {
            @Override
     public void onPageFinished(WebView view, String url) {
         backFromPortal(view, url);
     }
        });
        CookieManager.getInstance().setAcceptThirdPartyCookies(web, true);
        root.addView(web, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
 setContentView(root);
        web.loadUrl(FranceStudent.SITE + "/login");
    }

    @Override
    protected void onResume() {
        super.onResume();
        main.postDelayed(watch, 1500);
    }

    @Override
    protected void onPause() {
        super.onPause();
 main.removeCallbacks(watch);
    }

    @Override
    protected void onDestroy() {
        web.destroy();
 super.onDestroy();
    }

    /**
     * The AI site signs in with the France Student account (my.francestudent.org). That portal can keep the user in
     * their client area once signed in instead of sending them back: then the AI site's sign-in is opened again.
     */
    private void backFromPortal(WebView view, String url) {
        Uri u = Uri.parse(url);
        if (!"my.francestudent.org".equals(u.getHost()) || returns >= 2 || String.valueOf(u.getPath()).contains("/oauth/")) return;
 view.evaluateJavascript("!!document.querySelector('a[href*=\"logout.php\"]')", signedIn -> {
     if ("true".equals(signedIn) && returns < 2) {
  returns++;
  view.loadUrl(FranceStudent.SITE + "/login");
            }
        });
    }

    /** The session cookie's value ("" when not signed in). A long one comes in pieces: name.0, name.1… */
    private String session() {
        String all = CookieManager.getInstance().getCookie(FranceStudent.SITE);
        if (all == null) return "";
        java.util.Map<String, String> jar = new java.util.HashMap<>();
 for (String c : all.split(";")) {
     int eq = c.indexOf('=');
     if (eq > 0) jar.put(c.substring(0, eq).trim(), c.substring(eq + 1).trim());
        }
        for (String name : COOKIES) {
     if (jar.containsKey(name)) return jar.get(name);
     StringBuilder b = new StringBuilder();
     for (int i = 0; jar.containsKey(name + "." + i); i++) b.append(jar.get(name + "." + i));
            if (b.length() > 0) return b.toString();
 }
        return "";
    }

    private void paste() {
 EditText in = new EditText(this);
 in.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        in.setHint("next-auth.session-token");
        new AlertDialog.Builder(this).setTitle(R.string.fs_paste_key).setView(in)
         .setPositiveButton(android.R.string.ok, (d, w) -> {
      String key = in.getText().toString().trim()
       .replaceFirst("^(__Secure-)?next-auth\\.session-token=", "").replaceAll("[\"';\\s]", "");
      if (!key.isEmpty() && !saving) save(key);
         })
         .setNegativeButton(android.R.string.cancel, null).show();
    }

    private void save(String key) {
        saving = true;
        Toast.makeText(this, R.string.fs_loading_models, Toast.LENGTH_SHORT).show();
        new Thread(() -> {
     try {
         Providers.P p = FranceStudent.save(getApplicationContext(), key);
  main.post(() -> {
      Connections.saved(getApplicationContext(), p, false);
      if (isFinishing() || isDestroyed()) return;
      startActivity(new Intent(this, ConnectionActivity.class).putExtra("id", p.id));
      finish();
         });
            } catch (Exception e) {
         main.post(() -> {
      saving = false;
      refused = key; // not asked again until the site gives another one
      Toast.makeText(this, String.valueOf(e.getMessage()), Toast.LENGTH_LONG).show();
  });
     }
 }, "francestudent-signin").start();
    }
}

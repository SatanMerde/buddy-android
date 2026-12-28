package app.buddy.assistant;

import android.content.Context;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * France Student AI as a model source for Claude Code. The session key stays in Buddy's encrypted storage (Secrets).
 * In Buddy's Linux, buddy-run starts Claude Code through FS-CLI (assets/linux/fs-cli), whose requests to France Student
 * go through Relay (/llm/francestudent/fs/…), which adds the key. FS-CLI is an unofficial community client.
 */
final class FranceStudent {
    static final String ID = "francestudent";
    static final String NAME = "France Student AI";
    static final String API = "https://api.francestudent.org";
    static final String SITE = "https://ia.francestudent.org";

    private FranceStudent() {
    }

    static boolean is(String id) {
        return ID.equals(id);
    }

    /** The only upstream paths the relay sends on with the user's session. */
    static boolean allowed(String rest) {
 return rest.matches("/(chats|filesv2|projects)([/?].*)?") && !rest.contains("..");
    }

    /** The models of this account, under the names FS-CLI's gateway knows them by (see its models.js, ccModelId). */
    static JSONArray models(String key) throws Exception {
        HttpURLConnection con = (HttpURLConnection) new URL(API + "/chats/agents").openConnection();
        try {
     con.setConnectTimeout(15_000);
     con.setReadTimeout(30_000);
     con.setInstanceFollowRedirects(false);
     con.setRequestProperty("Authorization", "Bearer " + key);
     con.setRequestProperty("User-Agent", "buddy-francestudent (unofficial community client)");
            int code = con.getResponseCode();
     if (code != 200) throw new Exception("France Student: HTTP " + code);
     try (InputStream in = con.getInputStream()) {
         return parse(Connections.read(in));
     }
        } finally {
            con.disconnect();
        }
    }

    /** GET /chats/agents (an array, or {data} or {agents}) → [{id, name, window, image}], Claude's first. */
    static JSONArray parse(String body) throws Exception {
 String t = body.trim();
        JSONArray all;
 if (t.startsWith("[")) {
            all = new JSONArray(t);
        } else {
     JSONObject o = new JSONObject(t);
     all = o.optJSONArray("data") != null ? o.optJSONArray("data") : o.optJSONArray("agents");
        }
 List<JSONObject> claude = new ArrayList<>(), others = new ArrayList<>();
        for (int i = 0; all != null && i < all.length(); i++) {
     JSONObject a = all.optJSONObject(i);
     if (a == null || !a.optBoolean("isActive", true)) continue;
     String model = a.optString("model"), name = a.optString("name", model);
     if (model.isEmpty()) continue;
     String low = model.toLowerCase(Locale.ROOT);
     String provider = a.optString("modelProvider").toLowerCase(Locale.ROOT);
     // text only through FS-CLI: it can't act, so it can't be an agent's model
            if (provider.equals("google") || low.startsWith("gemini")) continue;
     boolean isClaude = low.startsWith("claude") || low.startsWith("anthropic");
     String ns = a.optString("namespace", "");
            String id = isClaude ? model : "claude-fs/" + (ns.isEmpty() ? "" : ns + "/") + model;
            long window = a.optLong("contextWindow", 0);
     (isClaude ? claude : others).add(new JSONObject().put("id", id).put("name", name)
      .put("window", window > 0 ? window : 200000).put("image", true));
 }
        JSONArray out = new JSONArray();
        for (JSONObject m : claude) out.put(m);
        for (JSONObject m : others) out.put(m);
        if (out.length() == 0) throw new Exception("France Student: no usable model on this account");
        return out;
    }

    /** Saves (or renews) the source with this session key, once it listed the account's models. Off the main thread. */
    static Providers.P save(Context c, String key) throws Exception {
        JSONArray models = models(key);
        Providers.P p = Providers.find(ID);
        if (p == null) p = new Providers.P(ID);
        p.name = NAME;
        p.anthropic = API;
        p.openai = "";
 p.models = models;
 p.off = false;
        if (p.model.isEmpty() || p.modelInfo(p.model) == null) {
     p.model = models.getJSONObject(0).getString("id");
            for (int i = 0; i < models.length(); i++) {
         String id = models.getJSONObject(i).getString("id");
         if (id.contains("sonnet")) {
      p.model = id;
      break;
         }
            }
        }
 Providers.save(c, p, key);
 return p;
    }
}

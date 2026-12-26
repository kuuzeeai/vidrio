package com.kuuzeeai.vidrio.prueba;

import android.app.Activity;
import android.net.Uri;
import android.os.Bundle;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import org.mozilla.geckoview.GeckoResult;
import org.mozilla.geckoview.GeckoRuntime;
import org.mozilla.geckoview.GeckoSession;
import org.mozilla.geckoview.GeckoView;
import org.mozilla.geckoview.WebExtension;
import org.mozilla.geckoview.WebExtensionController;

public class MainActivity extends Activity {
    private static final String UBO =
        "https://addons.mozilla.org/firefox/downloads/latest/ublock-origin/latest.xpi";
    private static GeckoRuntime runtime;
    private final GeckoSession session = new GeckoSession();

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        if (runtime == null) runtime = GeckoRuntime.create(getApplicationContext());

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setFitsSystemWindows(true);

        EditText bar = new EditText(this);
        bar.setSingleLine(true);
        bar.setHint("Buscar o escribir dirección");
        bar.setImeOptions(EditorInfo.IME_ACTION_GO);
        bar.setOnEditorActionListener((v, action, event) -> {
            String text = bar.getText().toString().trim();
            if (text.isEmpty()) return true;
            if (!text.contains(".") || text.contains(" ")) {
                text = "https://duckduckgo.com/?q=" + Uri.encode(text);
            } else if (!text.contains("://")) {
                text = "https://" + text;
            }
            session.loadUri(text);
            return true;
        });
        root.addView(bar);

        GeckoView view = new GeckoView(this);
        root.addView(view, new LinearLayout.LayoutParams(-1, 0, 1));
        setContentView(root);

        session.open(runtime);
        view.setSession(session);
        installBlocker();
        session.loadUri("https://duckduckgo.com");
    }

    private void installBlocker() {
        WebExtensionController controller = runtime.getWebExtensionController();
        controller.setPromptDelegate(new WebExtensionController.PromptDelegate() {
            @Override
            public GeckoResult<WebExtension.PermissionPromptResponse> onInstallPromptRequest(
                    WebExtension extension, String[] permissions, String[] origins, String[] data) {
                return GeckoResult.fromValue(new WebExtension.PermissionPromptResponse(true, true, false));
            }
        });
        controller.list().accept(list -> {
            if (list != null) {
                for (WebExtension e : list) if ("uBlock0@raymondhill.net".equals(e.id)) return;
            }
            controller.install(UBO).accept(
                e -> Toast.makeText(this, "uBlock instalado", Toast.LENGTH_LONG).show(),
                error -> Toast.makeText(this, "uBlock falló: " + error, Toast.LENGTH_LONG).show());
        });
    }

    @Override
    public void onBackPressed() {
        session.goBack();
    }

    @Override
    protected void onDestroy() {
        session.close();
        super.onDestroy();
    }
}

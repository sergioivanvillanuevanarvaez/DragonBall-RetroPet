package com.cesba.retropet;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.widget.EditText;
import android.widget.LinearLayout;
import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {
    private EditText user, pass;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (Auth.current(this) != null) { goMain(); return; }
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = UI.dp(this, 20);
        root.setPadding(pad, pad, pad, pad);
        root.addView(new TitleView(this), new LinearLayout.LayoutParams(UI.MATCH, UI.dp(this, 300)));
        LinearLayout card = UI.card(this);
        card.addView(UI.tv(this, "Inicia sesión para guardar tu avance", 13, UI.WHITE, true));
        user = field("Usuario", false);
        pass = field("Contraseña", true);
        card.addView(user);
        card.addView(pass);
        card.addView(UI.row(this,
                UI.btn(this, "⚡ Entrar", UI.OR, v -> {
                    String e = Auth.login(this, user.getText().toString(), pass.getText().toString());
                    if (e != null) { UI.toast(this, e); Sfx.err(); } else goMain();
                }),
                UI.btn(this, "✨ Crear cuenta", UI.BLUE, v -> {
                    String e = Auth.register(this, user.getText().toString(), pass.getText().toString());
                    if (e != null) { UI.toast(this, e); Sfx.err(); } else goMain();
                })));
        root.addView(card);
        root.addView(UI.tv(this, "Programación Móvil I · CESBA", 11, UI.GRAY, false));
        setContentView(UI.screen(this, root));
    }

    private EditText field(String hint, boolean pw) {
        EditText e = new EditText(this);
        e.setHint(hint);
        e.setTextColor(UI.WHITE);
        e.setHintTextColor(UI.GRAY);
        e.setSingleLine(true);
        e.setInputType(InputType.TYPE_CLASS_TEXT | (pw ? InputType.TYPE_TEXT_VARIATION_PASSWORD : 0));
        return e;
    }

    private void goMain() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}

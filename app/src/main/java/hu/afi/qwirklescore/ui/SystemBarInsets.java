package hu.afi.qwirklescore.ui;

import android.view.View;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

/**
 * Az Android 15+ (targetSdk 35+) a tartalmat a rendszersávok alá is kirajzolja,
 * ezért a nézetet a sávok, a kijelzőkivágás és a billentyűzet méretével beljebb húzzuk.
 */
public final class SystemBarInsets {
    private SystemBarInsets() {}

    public static void apply(View view) {
        final int left = view.getPaddingLeft(), top = view.getPaddingTop(), right = view.getPaddingRight(), bottom = view.getPaddingBottom();
        ViewCompat.setOnApplyWindowInsetsListener(view, (v, windowInsets) -> {
            Insets insets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.displayCutout()
                    | WindowInsetsCompat.Type.ime());
            v.setPadding(left + insets.left, top + insets.top, right + insets.right, bottom + insets.bottom);
            return WindowInsetsCompat.CONSUMED;
        });
        ViewCompat.requestApplyInsets(view);
    }
}

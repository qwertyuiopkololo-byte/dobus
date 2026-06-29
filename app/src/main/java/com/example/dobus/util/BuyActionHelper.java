package com.example.dobus.util;

import android.app.Activity;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

import com.example.dobus.R;
import com.example.dobus.data.CartManager;
import com.example.dobus.data.SessionManager;
import com.example.dobus.model.Product;

public final class BuyActionHelper {

    private BuyActionHelper() {}

    public static void handleBuy(Activity activity, SessionManager sessionManager,
                                 CartManager cartManager, Product product,
                                 Runnable onCartUpdated) {
        if (sessionManager.isLoggedIn()) {
            cartManager.addProduct(product);
            if (onCartUpdated != null) onCartUpdated.run();
            Toast.makeText(activity, R.string.added_to_cart, Toast.LENGTH_SHORT).show();
        } else {
            showGuestOrderDialog(activity, product);
        }
    }

    private static void showGuestOrderDialog(Activity activity, Product product) {
        android.view.View dialogView = LayoutInflater.from(activity).inflate(R.layout.dialog_guest_order, null);
        TextView title = dialogView.findViewById(R.id.guestProductName);
        EditText name = dialogView.findViewById(R.id.guestName);
        EditText phone = dialogView.findViewById(R.id.guestPhone);
        EditText email = dialogView.findViewById(R.id.guestEmail);
        EditText comment = dialogView.findViewById(R.id.guestComment);
        EditText captcha = dialogView.findViewById(R.id.guestCaptcha);
        CheckBox agreement = dialogView.findViewById(R.id.guestAgreement);

        title.setText(product.getName());

        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setView(dialogView)
                .setPositiveButton(R.string.send, null)
                .setNegativeButton(android.R.string.cancel, null)
                .create();

        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            if (TextUtils.isEmpty(name.getText()) || TextUtils.isEmpty(phone.getText())) {
                Toast.makeText(activity, R.string.name_phone_required, Toast.LENGTH_SHORT).show();
                return;
            }
            if (!"5402".equals(captcha.getText().toString().trim())) {
                Toast.makeText(activity, R.string.invalid_captcha, Toast.LENGTH_SHORT).show();
                return;
            }
            if (!agreement.isChecked()) {
                Toast.makeText(activity, R.string.agreement_required, Toast.LENGTH_SHORT).show();
                return;
            }
            Toast.makeText(activity, R.string.order_sent, Toast.LENGTH_LONG).show();
            dialog.dismiss();
        }));
        dialog.show();
    }
}

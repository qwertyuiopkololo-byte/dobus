package com.example.dobus;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.dobus.adapter.CartAdapter;
import com.example.dobus.data.CartManager;
import com.example.dobus.data.SessionManager;
import com.example.dobus.model.UserAccount;
import com.example.dobus.util.PriceFormatter;

public class CheckoutActivity extends AppCompatActivity implements CartAdapter.CartListener {
    private CartManager cartManager;
    private SessionManager sessionManager;
    private CartAdapter cartAdapter;
    private TextView sumText;
    private TextView totalText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_checkout);

        cartManager = new CartManager(this);
        sessionManager = new SessionManager(this);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.checkout_title);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        sumText = findViewById(R.id.checkoutSum);
        totalText = findViewById(R.id.checkoutTotal);

        RecyclerView cartList = findViewById(R.id.checkoutCartList);
        cartList.setLayoutManager(new LinearLayoutManager(this));
        cartAdapter = new CartAdapter(this);
        cartList.setAdapter(cartAdapter);

        EditText fullName = findViewById(R.id.checkoutFullName);
        EditText phone = findViewById(R.id.checkoutPhone);
        EditText coupon = findViewById(R.id.checkoutCoupon);
        EditText comment = findViewById(R.id.checkoutComment);
        CheckBox agreement = findViewById(R.id.checkoutAgreement);
        Button updateButton = findViewById(R.id.checkoutUpdate);
        Button confirmButton = findViewById(R.id.checkoutConfirm);

        UserAccount user = sessionManager.getCurrentUser();
        if (user != null) {
            fullName.setText(user.getFullName());
            phone.setText(user.getPhone());
        }

        updateButton.setOnClickListener(v -> refreshCart());

        confirmButton.setOnClickListener(v -> {
            if (cartManager.getItems().isEmpty()) {
                Toast.makeText(this, R.string.cart_empty, Toast.LENGTH_SHORT).show();
                return;
            }
            if (TextUtils.isEmpty(phone.getText().toString().trim())) {
                Toast.makeText(this, R.string.phone_required, Toast.LENGTH_SHORT).show();
                return;
            }
            if (!agreement.isChecked()) {
                Toast.makeText(this, R.string.agreement_required, Toast.LENGTH_SHORT).show();
                return;
            }
            cartManager.clear();
            Toast.makeText(this, R.string.order_confirmed, Toast.LENGTH_LONG).show();
            finish();
        });

        refreshCart();
    }

    private void refreshCart() {
        cartAdapter.setItems(cartManager.getItems());
        double total = cartManager.getTotal();
        sumText.setText(PriceFormatter.format(total));
        totalText.setText(PriceFormatter.format(total));
    }

    @Override
    public void onQuantityChanged(String productId, int quantity) {
        cartManager.updateQuantity(productId, quantity);
        refreshCart();
    }

    @Override
    public void onRemove(String productId) {
        cartManager.removeProduct(productId);
        refreshCart();
    }
}

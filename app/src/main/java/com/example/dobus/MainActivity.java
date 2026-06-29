package com.example.dobus;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.dobus.adapter.CartAdapter;
import com.example.dobus.adapter.ProductAdapter;
import com.example.dobus.adapter.SimpleListAdapter;
import com.example.dobus.data.CartManager;
import com.example.dobus.data.ProductRepository;
import com.example.dobus.data.SessionManager;
import com.example.dobus.model.Product;
import com.example.dobus.util.BuyActionHelper;
import com.example.dobus.util.Cities;
import com.example.dobus.util.PriceFormatter;

public class MainActivity extends AppCompatActivity implements ProductAdapter.OnProductActionListener, CartAdapter.CartListener {

    private DrawerLayout drawerLayout;
    private SessionManager sessionManager;
    private CartManager cartManager;
    private ProductRepository productRepository;
    private TextView drawerCity;
    private TextView cartBadge;
    private TextView cartEmptyText;
    private TextView cartTotalText;
    private RecyclerView cartRecycler;
    private Button checkoutButton;
    private CartAdapter cartAdapter;
    private View cartContent;
    private View menuPanel;
    private View categoriesPanel;
    private ProductAdapter newAdapter;
    private ProductAdapter saleAdapter;
    private ProductAdapter topAdapter;
    private ProductAdapter viewedAdapter;
    private ProductAdapter popularAdapter;

    private final ActivityResultLauncher<Intent> cityPickerLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK) {
                    updateCityLabel();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        sessionManager = new SessionManager(this);
        cartManager = new CartManager(this);
        productRepository = new ProductRepository();

        drawerLayout = findViewById(R.id.drawerLayout);
        drawerCity = findViewById(R.id.drawerCity);
        cartBadge = findViewById(R.id.cartBadge);
        cartEmptyText = findViewById(R.id.cartEmptyText);
        cartTotalText = findViewById(R.id.cartTotalText);
        cartRecycler = findViewById(R.id.cartRecycler);
        checkoutButton = findViewById(R.id.cartCheckoutButton);
        cartContent = findViewById(R.id.cartContent);
        menuPanel = findViewById(R.id.menuPanel);
        categoriesPanel = findViewById(R.id.categoriesPanel);

        setupToolbar();
        setupDrawer();
        setupProductSections();
        setupCartPanel();
        setupFilters();

        findViewById(R.id.menuButton).setOnClickListener(v -> {
            showDrawerMenu();
            drawerLayout.openDrawer(GravityCompat.END);
        });
        drawerLayout.addDrawerListener(new DrawerLayout.SimpleDrawerListener() {
            @Override
            public void onDrawerClosed(View drawerView) {
                showDrawerMenu();
            }
        });
        findViewById(R.id.cartFab).setOnClickListener(v -> toggleCartPanel());

        if (!sessionManager.isCitySet()) {
            showCityConfirmDialog();
        } else {
            updateCityLabel();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshProducts();
        refreshCartUi();
        updateCityLabel();
    }

    private void setupToolbar() {
        TextView title = findViewById(R.id.appTitle);
        title.setText(R.string.app_name_upper);
    }

    private void setupDrawer() {
        drawerCity.setOnClickListener(v -> openCityPicker());

        findViewById(R.id.menuCategories).setOnClickListener(v -> showDrawerCategories());
        findViewById(R.id.categoriesBack).setOnClickListener(v -> showDrawerMenu());
        findViewById(R.id.menuDelivery).setOnClickListener(v -> {
            drawerLayout.closeDrawer(GravityCompat.END);
            openTextPage(getString(R.string.menu_delivery), R.string.delivery_content_html, TextContentActivity.STYLE_DEFAULT);
        });
        findViewById(R.id.menuPromotions).setOnClickListener(v -> {
            drawerLayout.closeDrawer(GravityCompat.END);
            startActivity(new Intent(this, PromotionsActivity.class));
        });
        findViewById(R.id.menuPartners).setOnClickListener(v -> {
            drawerLayout.closeDrawer(GravityCompat.END);
            openTextPage(getString(R.string.menu_partners), R.string.partners_content_html, TextContentActivity.STYLE_PARTNERS);
        });
        findViewById(R.id.menuCto).setOnClickListener(v -> {
            drawerLayout.closeDrawer(GravityCompat.END);
            Intent intent = new Intent(this, TextContentActivity.class);
            intent.putExtra(TextContentActivity.EXTRA_TITLE, getString(R.string.menu_cto));
            intent.putExtra(TextContentActivity.EXTRA_CONTENT_RES, R.string.cto_content_html);
            intent.putExtra(TextContentActivity.EXTRA_STYLE, TextContentActivity.STYLE_CTO);
            intent.putExtra(TextContentActivity.EXTRA_URL, "https://forms.yandex.ru/cloud/62cc345b7a3fde35782a3e93/");
            intent.putExtra(TextContentActivity.EXTRA_URL_LABEL, getString(R.string.fill_form));
            startActivity(intent);
        });
        findViewById(R.id.menuAbout).setOnClickListener(v -> {
            drawerLayout.closeDrawer(GravityCompat.END);
            openTextPage(getString(R.string.menu_about), R.string.about_content_html, TextContentActivity.STYLE_ABOUT);
        });
        findViewById(R.id.menuContacts).setOnClickListener(v -> {
            drawerLayout.closeDrawer(GravityCompat.END);
            openTextPage(getString(R.string.menu_contacts), R.string.contacts_content_html, TextContentActivity.STYLE_DEFAULT);
        });
        findViewById(R.id.menuAccount).setOnClickListener(v -> {
            drawerLayout.closeDrawer(GravityCompat.END);
            showDrawerMenu();
            if (sessionManager.isLoggedIn()) {
                showAccountDialog();
            } else {
                startActivity(new Intent(this, LoginActivity.class));
            }
        });

        RecyclerView drawerCategories = findViewById(R.id.drawerCategoriesList);
        drawerCategories.setLayoutManager(new LinearLayoutManager(this));
        SimpleListAdapter categoriesAdapter = new SimpleListAdapter(category ->
                Toast.makeText(this, category, Toast.LENGTH_SHORT).show());
        categoriesAdapter.setItems(productRepository.getCategoryNames());
        drawerCategories.setAdapter(categoriesAdapter);
    }

    private void showDrawerCategories() {
        menuPanel.setVisibility(View.GONE);
        categoriesPanel.setVisibility(View.VISIBLE);
    }

    private void showDrawerMenu() {
        categoriesPanel.setVisibility(View.GONE);
        menuPanel.setVisibility(View.VISIBLE);
    }

    private void setupFilters() {
        RadioGroup sortGroup = findViewById(R.id.sortGroup);
        String currentSort = sessionManager.getSortOrder();
        if (SessionManager.SORT_PRICE_DESC.equals(currentSort)) {
            ((RadioButton) findViewById(R.id.sortPriceDesc)).setChecked(true);
        } else if (SessionManager.SORT_NAME_ASC.equals(currentSort)) {
            ((RadioButton) findViewById(R.id.sortNameAsc)).setChecked(true);
        } else if (SessionManager.SORT_NAME_DESC.equals(currentSort)) {
            ((RadioButton) findViewById(R.id.sortNameDesc)).setChecked(true);
        } else {
            ((RadioButton) findViewById(R.id.sortPriceAsc)).setChecked(true);
        }

        sortGroup.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.sortPriceAsc) {
                sessionManager.setSortOrder(SessionManager.SORT_PRICE_ASC);
            } else if (checkedId == R.id.sortPriceDesc) {
                sessionManager.setSortOrder(SessionManager.SORT_PRICE_DESC);
            } else if (checkedId == R.id.sortNameAsc) {
                sessionManager.setSortOrder(SessionManager.SORT_NAME_ASC);
            } else if (checkedId == R.id.sortNameDesc) {
                sessionManager.setSortOrder(SessionManager.SORT_NAME_DESC);
            }
            refreshProducts();
        });
    }

    private void setupProductSections() {
        newAdapter = setupHorizontalList(R.id.newProductsList);
        saleAdapter = setupHorizontalList(R.id.saleProductsList);
        topAdapter = setupHorizontalList(R.id.topProductsList);
        viewedAdapter = setupHorizontalList(R.id.viewedProductsList);
        popularAdapter = setupHorizontalList(R.id.popularProductsList);
        refreshProducts();
    }

    private ProductAdapter setupHorizontalList(int recyclerId) {
        RecyclerView recyclerView = findViewById(recyclerId);
        recyclerView.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        ProductAdapter adapter = new ProductAdapter(this);
        recyclerView.setAdapter(adapter);
        return adapter;
    }

    private void refreshProducts() {
        String sort = sessionManager.getSortOrder();
        newAdapter.setProducts(productRepository.getBySection(Product.SECTION_NEW));
        saleAdapter.setProducts(productRepository.getBySection(Product.SECTION_SALE));
        topAdapter.setProducts(productRepository.getBySection(Product.SECTION_TOP));
        viewedAdapter.setProducts(productRepository.getBySection(Product.SECTION_VIEWED));
        popularAdapter.setProducts(productRepository.getBySection(Product.SECTION_POPULAR));
    }

    private void setupCartPanel() {
        cartRecycler.setLayoutManager(new LinearLayoutManager(this));
        cartAdapter = new CartAdapter(this);
        cartRecycler.setAdapter(cartAdapter);
        checkoutButton.setOnClickListener(v -> {
            if (cartManager.getItems().isEmpty()) {
                Toast.makeText(this, R.string.cart_empty, Toast.LENGTH_SHORT).show();
                return;
            }
            if (!sessionManager.isLoggedIn()) {
                Toast.makeText(this, R.string.login_required, Toast.LENGTH_SHORT).show();
                startActivity(new Intent(this, LoginActivity.class));
                return;
            }
            startActivity(new Intent(this, CheckoutActivity.class));
        });
        findViewById(R.id.cartCloseButton).setOnClickListener(v -> hideCartPanel());
        refreshCartUi();
    }

    private void toggleCartPanel() {
        View cartPanel = findViewById(R.id.cartPanel);
        if (cartPanel.getVisibility() == View.VISIBLE) {
            hideCartPanel();
        } else {
            cartPanel.setVisibility(View.VISIBLE);
            refreshCartUi();
        }
    }

    private void hideCartPanel() {
        findViewById(R.id.cartPanel).setVisibility(View.GONE);
    }

    private void refreshCartUi() {
        int count = cartManager.getItemCount();
        if (count > 0) {
            cartBadge.setVisibility(View.VISIBLE);
            cartBadge.setText(String.valueOf(count));
        } else {
            cartBadge.setVisibility(View.GONE);
        }

        if (cartManager.getItems().isEmpty()) {
            cartEmptyText.setVisibility(View.VISIBLE);
            cartContent.setVisibility(View.GONE);
        } else {
            cartEmptyText.setVisibility(View.GONE);
            cartContent.setVisibility(View.VISIBLE);
            cartAdapter.setItems(cartManager.getItems());
            cartTotalText.setText(getString(R.string.cart_total, PriceFormatter.format(cartManager.getTotal())));
        }
    }

    @Override
    public void onBuyClick(Product product) {
        BuyActionHelper.handleBuy(this, sessionManager, cartManager, product, this::refreshCartUi);
    }

    private void showCityConfirmDialog() {
        new AlertDialog.Builder(this)
                .setMessage(R.string.city_confirm_message)
                .setPositiveButton(R.string.yes, (d, w) -> {
                    sessionManager.setCity(Cities.DEFAULT_CITY);
                    updateCityLabel();
                })
                .setNegativeButton(R.string.no, (d, w) -> openCityPicker())
                .setCancelable(false)
                .show();
    }

    private void openCityPicker() {
        cityPickerLauncher.launch(new Intent(this, CitySelectActivity.class));
    }

    private void updateCityLabel() {
        drawerCity.setText(sessionManager.getCity());
    }

    private void openTextPage(String title, int contentRes, String style) {
        Intent intent = new Intent(this, TextContentActivity.class);
        intent.putExtra(TextContentActivity.EXTRA_TITLE, title);
        intent.putExtra(TextContentActivity.EXTRA_CONTENT_RES, contentRes);
        intent.putExtra(TextContentActivity.EXTRA_STYLE, style);
        startActivity(intent);
    }

    private void showAccountDialog() {
        String email = sessionManager.getCurrentEmail();
        new AlertDialog.Builder(this)
                .setTitle(R.string.personal_account)
                .setMessage(getString(R.string.logged_in_as, email))
                .setPositiveButton(R.string.logout, (d, w) -> {
                    sessionManager.logout();
                    Toast.makeText(this, R.string.logout_success, Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    @Override
    public void onQuantityChanged(String productId, int quantity) {
        cartManager.updateQuantity(productId, quantity);
        refreshCartUi();
    }

    @Override
    public void onRemove(String productId) {
        cartManager.removeProduct(productId);
        refreshCartUi();
    }

    @Override
    public void onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.END)) {
            drawerLayout.closeDrawer(GravityCompat.END);
        } else if (findViewById(R.id.cartPanel).getVisibility() == View.VISIBLE) {
            hideCartPanel();
        } else {
            super.onBackPressed();
        }
    }
}

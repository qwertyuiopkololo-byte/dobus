package com.example.dobus;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Spinner;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.dobus.adapter.PromotionGridAdapter;
import com.example.dobus.data.CartManager;
import com.example.dobus.data.ProductRepository;
import com.example.dobus.data.SessionManager;
import com.example.dobus.model.Product;
import com.example.dobus.util.BuyActionHelper;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class PromotionsActivity extends AppCompatActivity implements PromotionGridAdapter.OnPromotionActionListener {

    private ProductRepository productRepository;
    private SessionManager sessionManager;
    private CartManager cartManager;
    private PromotionGridAdapter adapter;
    private List<Product> saleProducts = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_promotions);

        productRepository = new ProductRepository();
        sessionManager = new SessionManager(this);
        cartManager = new CartManager(this);
        saleProducts = new ArrayList<>(productRepository.getBySection(Product.SECTION_SALE));

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("");
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        RecyclerView grid = findViewById(R.id.promotionsGrid);
        grid.setLayoutManager(new GridLayoutManager(this, 2));
        adapter = new PromotionGridAdapter(this);
        grid.setAdapter(adapter);

        Spinner sortSpinner = findViewById(R.id.promoSortSpinner);
        String[] sortOptions = {
                getString(R.string.sort_name_desc),
                getString(R.string.sort_name_asc),
                getString(R.string.sort_price_asc),
                getString(R.string.sort_price_desc)
        };
        sortSpinner.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, sortOptions));
        sortSpinner.setSelection(0);
        sortSpinner.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, android.view.View view, int position, long id) {
                applySort(position);
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) { }
        });

        applySort(0);
    }

    private void applySort(int position) {
        List<Product> sorted = new ArrayList<>(saleProducts);
        Comparator<Product> comparator;
        switch (position) {
            case 1:
                comparator = (a, b) -> a.getName().compareToIgnoreCase(b.getName());
                break;
            case 2:
                comparator = (a, b) -> Double.compare(a.getPrice(), b.getPrice());
                break;
            case 3:
                comparator = (a, b) -> Double.compare(b.getPrice(), a.getPrice());
                break;
            default:
                comparator = (a, b) -> b.getName().compareToIgnoreCase(a.getName());
                break;
        }
        Collections.sort(sorted, comparator);
        adapter.setProducts(sorted);
    }

    @Override
    public void onBuyClick(Product product) {
        BuyActionHelper.handleBuy(this, sessionManager, cartManager, product, null);
    }
}

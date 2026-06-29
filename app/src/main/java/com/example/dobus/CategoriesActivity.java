package com.example.dobus;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.dobus.adapter.SimpleListAdapter;
import com.example.dobus.data.ProductRepository;

public class CategoriesActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_categories);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.menu_categories);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        TextView placeholder = findViewById(R.id.placeholderText);
        placeholder.setText(R.string.categories_placeholder);

        RecyclerView recyclerView = findViewById(R.id.categoriesList);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        SimpleListAdapter adapter = new SimpleListAdapter(item -> { });
        adapter.setItems(new ProductRepository().getCategoryNames());
        recyclerView.setAdapter(adapter);
    }
}

package com.example.dobus;

import android.os.Bundle;
import android.widget.SearchView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.dobus.adapter.SimpleListAdapter;
import com.example.dobus.data.SessionManager;
import com.example.dobus.util.Cities;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class CitySelectActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_city_select);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.select_city);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        SessionManager sessionManager = new SessionManager(this);
        RecyclerView recyclerView = findViewById(R.id.cityList);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        List<String> allCities = new ArrayList<>(Arrays.asList(Cities.ALL));
        SimpleListAdapter adapter = new SimpleListAdapter(city -> {
            sessionManager.setCity(city);
            setResult(RESULT_OK);
            finish();
        });
        adapter.setItems(allCities);
        recyclerView.setAdapter(adapter);

        SearchView searchView = findViewById(R.id.citySearch);
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) { return false; }

            @Override
            public boolean onQueryTextChange(String newText) {
                List<String> filtered = new ArrayList<>();
                for (String city : allCities) {
                    if (city.toLowerCase().contains(newText.toLowerCase())) {
                        filtered.add(city);
                    }
                }
                adapter.setItems(filtered);
                return true;
            }
        });
    }
}

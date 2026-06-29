package com.example.dobus;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.text.HtmlCompat;

public class TextContentActivity extends AppCompatActivity {
    public static final String EXTRA_TITLE = "title";
    public static final String EXTRA_CONTENT_RES = "content_res";
    public static final String EXTRA_URL = "url";
    public static final String EXTRA_URL_LABEL = "url_label";
    public static final String EXTRA_STYLE = "style";

    public static final String STYLE_DEFAULT = "default";
    public static final String STYLE_CTO = "cto";
    public static final String STYLE_PARTNERS = "partners";
    public static final String STYLE_ABOUT = "about";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_text_content);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("");
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        String title = getIntent().getStringExtra(EXTRA_TITLE);
        TextView pageTitle = findViewById(R.id.pageTitle);
        pageTitle.setText(title);

        TextView content = findViewById(R.id.contentText);
        int contentRes = getIntent().getIntExtra(EXTRA_CONTENT_RES, 0);
        if (contentRes != 0) {
            content.setText(HtmlCompat.fromHtml(getString(contentRes), HtmlCompat.FROM_HTML_MODE_LEGACY));
        }

        String style = getIntent().getStringExtra(EXTRA_STYLE);
        if (style == null) style = STYLE_DEFAULT;

        ImageView heroImage = findViewById(R.id.pageHeroImage);
        View ctoCallout = findViewById(R.id.ctoCalloutBox);

        if (STYLE_PARTNERS.equals(style)) {
            heroImage.setVisibility(View.VISIBLE);
            heroImage.setImageResource(R.drawable.hero_partners);
        } else if (STYLE_ABOUT.equals(style)) {
            heroImage.setVisibility(View.VISIBLE);
            heroImage.setImageResource(R.drawable.hero_about);
        }

        if (STYLE_CTO.equals(style)) {
            ctoCallout.setVisibility(View.VISIBLE);
            TextView calloutText = ctoCallout.findViewById(R.id.ctoCalloutText);
            calloutText.setText(HtmlCompat.fromHtml(getString(R.string.cto_callout), HtmlCompat.FROM_HTML_MODE_LEGACY));

            TextView link = ctoCallout.findViewById(R.id.contentLink);
            String url = getIntent().getStringExtra(EXTRA_URL);
            if (url != null && !url.isEmpty()) {
                link.setVisibility(View.VISIBLE);
                String label = getIntent().getStringExtra(EXTRA_URL_LABEL);
                link.setText(label != null ? label : url);
                link.setOnClickListener(v ->
                        startActivity(new Intent(Intent.ACTION_VIEW, android.net.Uri.parse(url))));
            }
        }
    }
}

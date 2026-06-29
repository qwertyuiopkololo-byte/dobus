package com.example.dobus.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.dobus.R;
import com.example.dobus.model.Product;
import com.example.dobus.util.PriceFormatter;

import java.util.ArrayList;
import java.util.List;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ViewHolder> {

    public interface OnProductActionListener {
        void onBuyClick(Product product);
    }

    private final List<Product> products = new ArrayList<>();
    private final OnProductActionListener listener;

    public ProductAdapter(OnProductActionListener listener) {
        this.listener = listener;
    }

    public void setProducts(List<Product> items) {
        products.clear();
        products.addAll(items);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_product, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Product product = products.get(position);
        holder.name.setText(product.getName());
        holder.price.setText(PriceFormatter.format(product.getPrice()));

        if (product.hasDiscount()) {
            holder.oldPrice.setVisibility(View.VISIBLE);
            holder.discount.setVisibility(View.VISIBLE);
            holder.oldPrice.setText(PriceFormatter.format(product.getOldPrice()));
            holder.oldPrice.setPaintFlags(holder.oldPrice.getPaintFlags() | android.graphics.Paint.STRIKE_THRU_TEXT_FLAG);
            holder.discount.setText("-" + product.getDiscountPercent() + "%");
        } else {
            holder.oldPrice.setVisibility(View.GONE);
            holder.discount.setVisibility(View.GONE);
        }

        if (product.isOnOrder()) {
            holder.actionButton.setText(R.string.on_order);
        } else {
            holder.actionButton.setText(R.string.buy);
        }

        holder.actionButton.setOnClickListener(v -> listener.onBuyClick(product));
    }

    @Override
    public int getItemCount() {
        return products.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView name, price, oldPrice, discount;
        Button actionButton;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.productName);
            price = itemView.findViewById(R.id.productPrice);
            oldPrice = itemView.findViewById(R.id.productOldPrice);
            discount = itemView.findViewById(R.id.productDiscount);
            actionButton = itemView.findViewById(R.id.productAction);
        }
    }
}

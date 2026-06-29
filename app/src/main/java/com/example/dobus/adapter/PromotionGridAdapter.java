package com.example.dobus.adapter;

import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.dobus.R;
import com.example.dobus.model.Product;
import com.example.dobus.util.PriceFormatter;

import java.util.ArrayList;
import java.util.List;

public class PromotionGridAdapter extends RecyclerView.Adapter<PromotionGridAdapter.ViewHolder> {

    public interface OnPromotionActionListener {
        void onBuyClick(Product product);
    }

    private final List<Product> products = new ArrayList<>();
    private final OnPromotionActionListener listener;

    public PromotionGridAdapter(OnPromotionActionListener listener) {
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
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_promotion_grid, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Product product = products.get(position);
        holder.name.setText(product.getName());
        holder.price.setText(PriceFormatter.format(product.getPrice()));
        holder.discount.setText("-" + product.getDiscountPercent() + "%");

        if (product.hasDiscount()) {
            holder.oldPrice.setVisibility(View.VISIBLE);
            holder.oldPrice.setText(PriceFormatter.format(product.getOldPrice()));
            holder.oldPrice.setPaintFlags(holder.oldPrice.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
        } else {
            holder.oldPrice.setVisibility(View.GONE);
        }

        holder.badge.setVisibility(product.hasDiscount() ? View.VISIBLE : View.GONE);

        if (product.isOnOrder()) {
            holder.action.setText(R.string.choose);
            holder.quantityRow.setVisibility(View.GONE);
        } else {
            holder.action.setText(R.string.buy);
            holder.quantityRow.setVisibility(View.VISIBLE);
        }

        holder.action.setOnClickListener(v -> listener.onBuyClick(product));
    }

    @Override
    public int getItemCount() {
        return products.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView discount, badge, price, oldPrice, name;
        Button action;
        LinearLayout quantityRow;
        ImageView image;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            discount = itemView.findViewById(R.id.promoDiscount);
            badge = itemView.findViewById(R.id.promoBadge);
            price = itemView.findViewById(R.id.promoPrice);
            oldPrice = itemView.findViewById(R.id.promoOldPrice);
            name = itemView.findViewById(R.id.promoName);
            action = itemView.findViewById(R.id.promoAction);
            quantityRow = itemView.findViewById(R.id.promoQuantityRow);
            image = itemView.findViewById(R.id.promoImage);
        }
    }
}

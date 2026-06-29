package com.example.dobus.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.dobus.R;
import com.example.dobus.model.CartItem;
import com.example.dobus.util.PriceFormatter;

import java.util.ArrayList;
import java.util.List;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.ViewHolder> {

    public interface CartListener {
        void onQuantityChanged(String productId, int quantity);
        void onRemove(String productId);
    }

    private final List<CartItem> items = new ArrayList<>();
    private final CartListener listener;

    public CartAdapter(CartListener listener) {
        this.listener = listener;
    }

    public void setItems(List<CartItem> cartItems) {
        items.clear();
        items.addAll(cartItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_cart, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CartItem item = items.get(position);
        holder.name.setText(item.getProduct().getName());
        holder.model.setText(item.getProduct().getModel());
        holder.price.setText(PriceFormatter.format(item.getProduct().getPrice()));
        holder.total.setText(PriceFormatter.format(item.getTotal()));
        holder.quantity.setText(String.valueOf(item.getQuantity()));

        holder.minus.setOnClickListener(v ->
                listener.onQuantityChanged(item.getProduct().getId(), item.getQuantity() - 1));
        holder.plus.setOnClickListener(v ->
                listener.onQuantityChanged(item.getProduct().getId(), item.getQuantity() + 1));
        holder.remove.setOnClickListener(v -> listener.onRemove(item.getProduct().getId()));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView name, model, price, total, quantity;
        ImageButton minus, plus, remove;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.cartItemName);
            model = itemView.findViewById(R.id.cartItemModel);
            price = itemView.findViewById(R.id.cartItemPrice);
            total = itemView.findViewById(R.id.cartItemTotal);
            quantity = itemView.findViewById(R.id.cartItemQuantity);
            minus = itemView.findViewById(R.id.cartMinus);
            plus = itemView.findViewById(R.id.cartPlus);
            remove = itemView.findViewById(R.id.cartRemove);
        }
    }
}

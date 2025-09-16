package com.example.driver;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class CustomerOrdersAdapter  extends RecyclerView.Adapter<CustomerOrdersAdapter.ViewHolder> {

    Context context;
    private final List<DeliveryData> orders;

    public CustomerOrdersAdapter(Context context, List<DeliveryData> orders) {
        this.context = context;
        this.orders = orders;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_order, parent, false);
        return new CustomerOrdersAdapter.ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        DeliveryData order = orders.get(position);

        // set items values
        String[] deliveryTypes = context.getResources().getStringArray(R.array.delivery_type);
        String[] deliveryTypeImages = context.getResources().getStringArray(R.array.delivery_type_images_names);
        String orderDeliveryType = order.getDeliveryType();

        for (int i = 0; i < deliveryTypes.length; i++) {
            if (orderDeliveryType.equals(deliveryTypes[i])) {
                // Get the corresponding image name from the array
                String imageName = deliveryTypeImages[i];

                // Retrieve the image resource ID using the image name (ensure images are in the drawable folder)
                int imageResId = context.getResources().getIdentifier(imageName, "drawable", context.getPackageName());

                // Set the image to the ImageView
                holder.deliveryTypeIV.setImageResource(imageResId);
                break;
            }
        }
        holder.orderContentTV.setText(order.getOrderContents());
        holder.orderWeightTV.setText(order.getOrderWeight());
        holder.orderAgeTV.setText(order.getOrderAge());

        //        holder.cancelOrderIV.setOnClickListener(v -> {
//            if (finishOrderListener != null) {
//                finishOrderListener.onOrderFinished(position);
//            }
//        });

        // Set item click listener to open CustomerOrderDetailsActivity with order details
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), CustomerOrderDetailsActivity.class);
            // Pass order details using extras
            intent.putExtra("orderId", order.getOrderId());
            intent.putExtra("customerId", order.getCustomerId());
            intent.putExtra("driverId", order.getDriverId());
            //intent.putExtra("customerIban", order.getCustomerIban());
            intent.putExtra("deliveryType", order.getDeliveryType());
            intent.putExtra("status", order.getStatus());
            intent.putExtra("orderContents", order.getOrderContents());
            intent.putExtra("orderWeight", order.getOrderWeight());
            intent.putExtra("fromLocationA", order.getFromLocationA());
            intent.putExtra("toLocation2A", order.getToLocation2A());
            intent.putExtra("toLocation3A", order.getToLocation3A());
            intent.putExtra("toLocation4A", order.getToLocation4A());
            intent.putExtra("toLocationB", order.getToLocationB());
            intent.putExtra("customerFullName", order.getCustomerFullName());
            intent.putExtra("customerPhoneNumber", order.getCustomerPhoneNumber());
            intent.putExtra("driverFullName", order.getDriverFullName());
            intent.putExtra("driverPhoneNumber", order.getDriverPhoneNumber());
            intent.putExtra("cost", order.getCost());
            intent.putExtra("paymentMethod", order.getPaymentMethod());
            intent.putExtra("dateCreated", order.getDateCreated());
            intent.putExtra("dateAccepted", order.getDateAccepted());
            intent.putExtra("deliveryDescription", order.getDeliveryDescription());
            intent.putExtra("fromCoordinates", order.getFromCoordinates());
            intent.putExtra("toCoordinates", order.getToCoordinates());
            //        if (finishOrderListener != null) {
//            holder.cancelOrderIV.setVisibility(View.VISIBLE);
//            holder.cancelOrderIV.setOnClickListener(v -> finishOrderListener.onOrderFinished(position));
//        } else {
//            holder.cancelOrderIV.setVisibility(View.GONE); // Hide for finished orders
//        }

            v.getContext().startActivity(intent);
        });
    }



    @Override
    public int getItemCount() {
        return orders.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView deliveryTypeIV;
        TextView orderContentTV;
        TextView orderWeightTV;
        TextView orderAgeTV;
        //ImageView cancelOrderIV; // Cancel button for current order

        ViewHolder(View itemView) {
            super(itemView);
            deliveryTypeIV = itemView.findViewById(R.id.ic_order);
            orderContentTV = itemView.findViewById(R.id.tv_order_content);
            orderWeightTV = itemView.findViewById(R.id.tv_delivery_weight);
            orderAgeTV = itemView.findViewById(R.id.tv_order_age);
            //cancelOrderIV = itemView.findViewById(R.id.image_view_cancel_order); // Add this button in the item layout
        }
    }
}


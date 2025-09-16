package com.example.driver;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;


public class DriverDeliveriesAdapter extends RecyclerView.Adapter<DriverDeliveriesAdapter.ViewHolder> {

    Context context;
    private final List<DeliveryData> activeDeliveries;
    final OnDeliveryChangeListener finishDeliveryListener;
    public static final int REQUEST_CODE_FINISH = 1;

    public interface OnDeliveryChangeListener {
        void onDeliveryFinished(int position);
    }

    public DriverDeliveriesAdapter(Context context, List<DeliveryData> activeDeliveries, OnDeliveryChangeListener listener) {
        this.context = context;
        this.activeDeliveries = activeDeliveries;
        this.finishDeliveryListener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_delivery, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        DeliveryData activeDelivery = activeDeliveries.get(position);


        String[] deliveryTypes = context.getResources().getStringArray(R.array.delivery_type);
        String[] deliveryTypeImages = context.getResources().getStringArray(R.array.delivery_type_images_names);
        String orderDeliveryType = activeDelivery.getDeliveryType();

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
        holder.deliveryContentTV.setText(activeDelivery.getOrderContents());
        holder.deliveryWeightTV.setText(activeDelivery.getOrderWeight());
        holder.deliveryAgeTV.setText(activeDelivery.getAcceptedAge());

//        holder.buttonFinish.setOnClickListener(v -> {
//            if (finishDeliveryListener != null) {
//                finishDeliveryListener.onDeliveryFinished(position);
//            }
//        });

        // Set item click listener to open DeliveryDetailsActivity
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), DeliveryDetailsActivity.class);
            intent.putExtra("orderId", activeDelivery.getOrderId());
            intent.putExtra("dateCreated", activeDelivery.getDateCreated());
            intent.putExtra("dateAccepted", activeDelivery.getDateAccepted());
            intent.putExtra("customerFullName", activeDelivery.getCustomerFullName());
            intent.putExtra("customerId", activeDelivery.getCustomerId());
            //intent.putExtra("customerIban", activeDelivery.getCustomerIban());
            intent.putExtra("customerPhoneNumber", activeDelivery.getCustomerPhoneNumber());
            intent.putExtra("deliveryDescription", activeDelivery.getDeliveryDescription());
            intent.putExtra("deliveryType", activeDelivery.getDeliveryType());
            intent.putExtra("fromLocationA", activeDelivery.getFromLocationA());
            intent.putExtra("toLocation2A", activeDelivery.getToLocation2A());
            intent.putExtra("toLocation3A", activeDelivery.getToLocation3A());
            intent.putExtra("toLocation4A", activeDelivery.getToLocation4A());
            intent.putExtra("toLocationB", activeDelivery.getToLocationB());
            intent.putExtra("orderContents", activeDelivery.getOrderContents());
            intent.putExtra("orderWeight", activeDelivery.getOrderWeight());
            intent.putExtra("paymentMethod", activeDelivery.getPaymentMethod());
            intent.putExtra("status", activeDelivery.getStatus());
            intent.putExtra("cost", activeDelivery.getCost());
            intent.putExtra("directionsURL", activeDelivery.getDirectionsURL());
            intent.putExtra("fromCoordinates", activeDelivery.getFromCoordinates());
            intent.putExtra("toCoordinates", activeDelivery.getToCoordinates());
            ((Activity) v.getContext()).startActivityForResult(intent, REQUEST_CODE_FINISH); // starts a new activity, passing the intent and request code for identification
        });

//        if (finishDeliveryListener != null) {
//            holder.buttonFinish.setVisibility(View.VISIBLE);
//            holder.buttonFinish.setOnClickListener(v -> finishDeliveryListener.onDeliveryFinished(position));
//        } else {
//            holder.buttonFinish.setVisibility(View.GONE);
//        }
    }

    @Override
    public int getItemCount() {
        return activeDeliveries.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView deliveryTypeIV;
        TextView deliveryContentTV;
        TextView deliveryWeightTV;
        TextView deliveryAgeTV;
        //Button buttonFinish;

        ViewHolder(View itemView) {
            super(itemView);
            deliveryTypeIV = itemView.findViewById(R.id.ic_delivery_type);
            deliveryContentTV = itemView.findViewById(R.id.tv_delivery_contents);
            deliveryWeightTV = itemView.findViewById(R.id.tv_delivery_weight);
            deliveryAgeTV = itemView.findViewById(R.id.tv_delivery_age);
            //buttonFinish = itemView.findViewById(R.id.button_finish);
        }
    }
}


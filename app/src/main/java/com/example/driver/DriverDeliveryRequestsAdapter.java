package com.example.driver;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.List;


public class DriverDeliveryRequestsAdapter extends RecyclerView.Adapter<DriverDeliveryRequestsAdapter.ViewHolder> {

    Context context;
    private final List<DeliveryData> requests;
    //private final OnRequestChangeListener finishRequestListener;
    public static final int REQUEST_CODE_FINISH = 1;
    String driverFullName;

    public interface OnRequestChangeListener {
        void onRequestFinished(int position);
    }

    public DriverDeliveryRequestsAdapter(Context context, List<DeliveryData> requests, String driverFullName) {
        this.context = context;
        this.requests = requests;
        this.driverFullName = driverFullName;
        //this.finishRequestListener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_request, parent, false);
        return new DriverDeliveryRequestsAdapter.ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        DeliveryData request = requests.get(position);


        String[] deliveryTypes = context.getResources().getStringArray(R.array.delivery_type);
        String[] deliveryTypeImages = context.getResources().getStringArray(R.array.delivery_type_images_names);
        String orderDeliveryType = request.getDeliveryType();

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
        holder.requestContentTV.setText(request.getOrderContents());
        holder.requestWeightTV.setText(request.getOrderWeight());
        holder.requestAgeTV.setText(request.getOrderAge());

        boolean isSpecialRequest = request.getAssignedDriver().equals(driverFullName);
        if(isSpecialRequest){
            int specialRequestColor = holder.itemView.getContext().getResources().getColor(R.color.special_request, null);
            holder.requestItem.setBackgroundColor(specialRequestColor);
        } else {
            int transparentColor = holder.itemView.getContext().getResources().getColor(android.R.color.transparent, null);
            holder.requestItem.setBackgroundColor(transparentColor);
        }

//        holder.buttonFinish.setOnClickListener(v -> {
//            if (finishDeliveryListener != null) {
//                finishDeliveryListener.onDeliveryFinished(position);
//            }
//        });

        // Set item click listener to open DeliveryDetailsActivity
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), DeliveryDetailsActivity.class);
            intent.putExtra("orderId", request.getOrderId());
            intent.putExtra("dateCreated", request.getDateCreated());
            intent.putExtra("customerFullName", request.getCustomerFullName());
            intent.putExtra("customerId", request.getCustomerId());
            //intent.putExtra("customerIban", request.getCustomerIban());
            intent.putExtra("customerPhoneNumber", request.getCustomerPhoneNumber());
            intent.putExtra("isSpecialRequest", isSpecialRequest);
            intent.putExtra("deliveryDescription", request.getDeliveryDescription());
            intent.putExtra("assignedDriver", request.getAssignedDriver());
            intent.putExtra("deliveryType", request.getDeliveryType());
            intent.putExtra("fromLocationA", request.getFromLocationA());
            intent.putExtra("toLocation2A", request.getToLocation2A());
            intent.putExtra("toLocation3A", request.getToLocation3A());
            intent.putExtra("toLocation4A", request.getToLocation4A());
            intent.putExtra("toLocationB", request.getToLocationB());
            intent.putExtra("orderContents", request.getOrderContents());
            intent.putExtra("orderWeight", request.getOrderWeight());
            intent.putExtra("paymentMethod", request.getPaymentMethod());
            intent.putExtra("status", request.getStatus());
            intent.putExtra("directionsURL", request.getDirectionsURL());
            intent.putExtra("fromCoordinates", request.getFromCoordinates());
            intent.putExtra("toCoordinates", request.getToCoordinates());
            ((Activity) v.getContext()).startActivityForResult(intent, REQUEST_CODE_FINISH);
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
        return requests.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        LinearLayout requestItem;
        ImageView deliveryTypeIV;
        TextView requestContentTV;
        TextView requestWeightTV;
        TextView requestAgeTV;
        //Button buttonFinish;

        ViewHolder(View itemView) {
            super(itemView);
            requestItem = itemView.findViewById(R.id.ll_request_item);
            deliveryTypeIV = itemView.findViewById(R.id.ic_delivery_type);
            requestContentTV = itemView.findViewById(R.id.tv_request_contents);
            requestWeightTV = itemView.findViewById(R.id.tv_request_weight);
            requestAgeTV = itemView.findViewById(R.id.tv_request_age);
            //buttonFinish = itemView.findViewById(R.id.button_finish);
        }
    }
}

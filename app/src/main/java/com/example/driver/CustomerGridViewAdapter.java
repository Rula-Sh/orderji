package com.example.driver;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import java.util.List;

public class CustomerGridViewAdapter extends BaseAdapter {

    private final Context context;
    private List<Driver> drivers;
    // LayoutInflater -> is a system service that converts XML layout resources into actual View objects in memory.

    public CustomerGridViewAdapter(Context context, List<Driver> drivers) {
        this.context = context;
        this.drivers = drivers;
    }

    public void updateData(List<Driver> newDrivers) {
        this.drivers = newDrivers;
        notifyDataSetChanged();
    }

    @Override
    public int getCount() {
        return drivers.size();
    }

    @Override
    public Object getItem(int position) {
        return drivers.get(position);
    }

    @Override
    public long getItemId(int position) {
        return 0;
    }

    @SuppressLint("InflateParams")
    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
            convertView = inflater.inflate(R.layout.customer_driver_mini_profile_item, null);
        }

        Driver driver = drivers.get(position);
        PersonalInfo personalInfo = driver.getPersonalInfo();

        ImageView driverPfp = convertView.findViewById(R.id.img_driver_mini_profile);
        TextView driverNameTV = convertView.findViewById(R.id.tv_driver_name);
        TextView driverPhoneNumTV = convertView.findViewById(R.id.tv_driver_phone_num);

        Glide.with(context)
                .load(personalInfo.getProfilePictureURLFile())
                .placeholder(R.drawable.def_no_image)
                .error(R.drawable.info_icon)
                .into(driverPfp);

        String driverFullName= personalInfo.getFirstName() + " " + personalInfo.getLastName();
        driverNameTV.setText(driverFullName);
        driverPhoneNumTV.setText(personalInfo.getPhoneNumber());

        Button select = convertView.findViewById(R.id.btn_select_driver);
        Button view = convertView.findViewById(R.id.btn_view_driver_profile);

        // select for an order
        select.setOnClickListener(v -> {
            Intent intent = new Intent(context, CustomerCreateOrder.class);
            intent.putExtra("driverPosition", position); // Pass the driver position to the next activity
            Log.d("selected Pos: ", String.valueOf(position));
            context.startActivity(intent);
        });

        // view driver profile
        view.setOnClickListener(v -> {
            Intent intent = new Intent(context, CustomerViewDriverProfile.class);
            intent.putExtra("driver", driver); // Pass the driver object to the next activity
            context.startActivity(intent);
        });

        return convertView;
    }
}

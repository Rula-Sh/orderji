package com.example.driver;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;

import java.util.List;

public class CustomSpinnerAdapter extends ArrayAdapter<ListItem> {


    private final String[] iconsNames;
    String hint;
    ////code private OnItemSelectedListener onItemSelectedListener;


//    //code public interface OnItemSelectedListener {
//        void onItemSelected(String selectedItems, int pos);
//    }

//    //code public void setOnItemSelectedListener(OnItemSelectedListener onItemSelectedListener) {
//        this.onItemSelectedListener = onItemSelectedListener;
//    }

    public CustomSpinnerAdapter(Context context, List<ListItem> items, String[] iconsNames, String hint) {
        super(context, 0, items);
        //this.items = items;
        this.iconsNames = iconsNames != null ? iconsNames : new String[0];
        this.hint = hint;

        //this code is added because i couldn't fix the problem of not selecting the first item in the spinner
        //items.add(0,new ListItem(hint,0));
    }

    @SuppressLint("SetTextI18n")
    @NonNull
    @Override
    public View getView(int position, View convertView, @NonNull ViewGroup parent) {
        // This is the view that is shown when the spinner is closed
        View view = convertView != null
                ? convertView
                : LayoutInflater.from(getContext()).inflate(R.layout.custom_non_select_dropdown, parent, false);

        ImageView icon = view.findViewById(R.id.itemIcon);
        TextView textView = view.findViewById(R.id.spin_txt);
        CheckBox checkBox = view.findViewById(R.id.spinnerCheckbox);

        // check if the CheckBox is not null
        if (checkBox != null) {
            checkBox.setVisibility(View.GONE);
        }
        icon.setVisibility(View.GONE);

        // set the default icon to none so that the first item does not have an icon
        //icon.setVisibility(View.GONE);


        // set Spinners texts if not selected
        ListItem item = getItem(position);
        if (position==0) {
            // this code is additional but for better context view
                textView.setText(hint);
        } else {
            if (item != null) {
                textView.setText(item.getName());
            }
        }
        return view;
    }

    @Override
    public View getDropDownView(int position, View convertView, @NonNull ViewGroup parent) {
        return createDropDownView(position, convertView, parent);
    }

    private View createDropDownView(int position, View convertView, ViewGroup parent) {
        View view = convertView != null
                ? convertView
                : LayoutInflater.from(getContext()).inflate(R.layout.custom_spinner_dropdown_item, parent, false);


        ImageView icon = view.findViewById(R.id.itemIcon);
        TextView itemName = view.findViewById(R.id.spin_txt);
        CheckBox checkBox = view.findViewById(R.id.spinnerCheckbox);
        // check if the CheckBox is not null
        if (checkBox != null) {
            checkBox.setVisibility(View.GONE);
        }

        ListItem item = getItem(position);
        String itemNameText = item != null ? item.getName() : "";
        itemName.setText(itemNameText);

        // hide icon for the first item Select __ __ and only show icons for other items
//        if (position == 0) {
            // hide the icon for the select __ __ item
            //icon.setVisibility(View.GONE);
//        } else {
            // Assign icons for other items
            if (position < iconsNames.length) {
                int iconResId = getContext().getResources().getIdentifier(iconsNames[position], "drawable", getContext().getPackageName());
                //i subtracted 1 to the position so that the icons align with their title after adding the item select__ __
                if (iconResId != 0) {
                    icon.setImageResource(iconResId);
                    icon.setVisibility(View.VISIBLE);
                }
//                else {
//                    icon.setImageResource(R.drawable.def_car_icon);
//                    icon.setVisibility(View.VISIBLE);
//                }
            } else {
                icon.setVisibility(View.GONE);
            }
//        }
        return view;
    }
}



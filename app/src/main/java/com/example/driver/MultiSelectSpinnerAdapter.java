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

import java.util.ArrayList;
import java.util.List;

public class MultiSelectSpinnerAdapter extends ArrayAdapter<ListItem> {

    private final List<ListItem> items;
    private final List<ListItem> selectedItems;
    private final boolean[] checkedItems;
    private final String[] vehicleTypeImageNames;
    private OnItemSelectedListener onItemSelectedListener;
    private Boolean wantImages;
    String hint;

    public interface OnItemSelectedListener {
        void onItemSelected(List<ListItem> selectedItems, int pos);
    }

    public MultiSelectSpinnerAdapter(Context context, List<ListItem> items, List<ListItem> selectedItems, String[] vehicleTypeImageNames, Boolean wantImages, String hint) {
        super(context, 0, items);
        this.items = items;
        this.selectedItems = selectedItems;
        this.checkedItems = new boolean[items.size()];
        this.vehicleTypeImageNames = vehicleTypeImageNames != null ? vehicleTypeImageNames : new String[0];
        this.wantImages = wantImages;
        this.hint = hint;


        for (int i = 0; i < items.size(); i++) {
            checkedItems[i] = selectedItems.contains(items.get(i));
        }
    }

    public void setOnItemSelectedListener(OnItemSelectedListener listener) {
        this.onItemSelectedListener = listener;
    }

    @SuppressLint("SetTextI18n")
    @Override
    public View getView(int position, View convertView, @NonNull ViewGroup parent) {
        // This is the view that is shown when the spinner is closed
        View view = convertView != null
                ? convertView
                : LayoutInflater.from(getContext()).inflate(R.layout.custom_non_select_dropdown, parent, false);

        // initialize item elements
        ImageView icon = view.findViewById(R.id.itemIcon);
        icon.setVisibility(View.GONE);
        TextView textView = view.findViewById(R.id.spin_txt);

//        if (wantImages) {
//            // set the default icon
//            icon.setImageResource(R.drawable.def_car_icon);
//        }

        // update the text view with selected items list
        if (selectedItems.isEmpty()) {
                textView.setText(hint);
        } else {
            ArrayList<String> names = new ArrayList<>();
            for (ListItem selectedItem : getSelectedItems()) {
                names.add(selectedItem.getName());
            }
            textView.setText(names.toString().replace("[", "").replace("]", ""));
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

        if (wantImages) {
            // Set icon based on the vehicle type
            if (position < vehicleTypeImageNames.length) {
                int iconResId = getContext().getResources().getIdentifier(vehicleTypeImageNames[position], "drawable", getContext().getPackageName());
                if (iconResId != 0) {
                    icon.setImageResource(iconResId);
                }
//                else {
//                    icon.setImageResource(R.drawable.def_car_icon);
//                }
//            } else {
//                icon.setImageResource(R.drawable.def_car_icon);
            }
        }

        itemName.setText(items.get(position).getName());

        checkBox.setOnCheckedChangeListener((compoundButton, isChecked) -> {
            checkedItems[position] = isChecked;
            if (isChecked) {
                if (!selectedItems.contains(items.get(position))) {
                    selectedItems.add(items.get(position));
                }
            } else {
                selectedItems.remove(items.get(position));
            }
            // notifies the attached observers that the underlying data has been changed and any View reflecting the data set should refresh itself.
            notifyDataSetChanged();
            if (onItemSelectedListener != null) {
                onItemSelectedListener.onItemSelected(selectedItems, position);
            }
        });

        //checkBox.setChecked(checkedItems[position]);

        return view;
    }

    private List<ListItem> getSelectedItems() {
        return selectedItems;
    }
}


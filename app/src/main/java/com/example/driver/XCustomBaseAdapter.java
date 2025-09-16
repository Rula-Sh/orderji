package com.example.driver;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

public class XCustomBaseAdapter extends BaseAdapter {

    Context context;
    String[] textList;
    int[] iconsList;
    LayoutInflater inflater;

    public XCustomBaseAdapter(Context context, String[] textList, int[] iconsList){
        this.context =context;
        this.textList=textList;
        this.iconsList=iconsList;
        inflater= LayoutInflater.from(context);
    }

    @Override
    public int getCount() {
        return textList.length;
    }

    @Override
    public Object getItem(int i) {
        return null;
    }

    @Override
    public long getItemId(int i) {
        return 0;
    }

    @Override
    public View getView(int position, View view, ViewGroup viewGroup) {
        view = inflater.inflate(R.layout.xactivity_custom_list_view,null);
        TextView textView= view.findViewById(R.id.list_view_title);
        ImageView icons= view.findViewById(R.id.list_view_icon);
        textView.setText(textList[position]);
        icons.setImageResource(iconsList[position]);
        return view;
    }
}

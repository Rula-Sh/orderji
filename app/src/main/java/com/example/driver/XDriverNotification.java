package com.example.driver;


public class XDriverNotification {
    private int iconResId; // Drawable resource ID for the icon
    private String title;
    private String description;

    public XDriverNotification(int iconResId, String title, String description) {
        this.iconResId = iconResId;

        this.title = title;
        this.description = description;
    }

    public int getIconResId() {
        return iconResId;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }
}

/*
public class DriverRequestsFragment extends Fragment {

    private RecyclerView recyclerView;
    private DriverDeliveryRequestsAdapter notificationAdapter;
    private List<XDriverNotification> notifications;
    private TextView textNoNotifications;
    private Button buttonAddNotification;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_notifications, container, false);

        recyclerView = view.findViewById(R.id.recycler_view_notifications);
        textNoNotifications = view.findViewById(R.id.text_no_notifications);  // Initialize properly
        buttonAddNotification = view.findViewById(R.id.button_create_notification);  // Initialize button

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        // Initialize the list
        notifications = new ArrayList<>();

        // Set the adapter with the correct list type
        notificationAdapter = new DriverDeliveryRequestsAdapter(notifications, this::onNotificationDeleted);
        recyclerView.setAdapter(notificationAdapter);

        // Initially, set textNoNotifications visibility based on the list content
        updateNoNotificationsText();

        // Button to add a notification
        buttonAddNotification.setOnClickListener(v -> createNotification());

        return view;
    }

    private void createNotification() {
        // Create a new notification
        XDriverNotification newNotification = new XDriverNotification(R.drawable.alerts_icon, "New Title", "New Description");
        notifications.add(newNotification);

        // Notify adapter about the new item added
        notificationAdapter.notifyItemInserted(notifications.size() - 1);

        // Hide the "No Notifications" text
        updateNoNotificationsText();
    }

    private void updateNoNotificationsText() {
        if (notifications.isEmpty()) {
            textNoNotifications.setVisibility(View.VISIBLE);
        } else {
            textNoNotifications.setVisibility(View.GONE);
        }
    }

    // Method to delete a notification
    public void onNotificationDeleted(int position) {
        updateNoNotificationsText();
    }

    // Adapter class remains the same, just ensure you call deleteNotification when deleting an item.
}


public class DriverDeliveryRequestsAdapter extends RecyclerView.Adapter<DriverDeliveryRequestsAdapter.ViewHolder> {

    private List<XDriverNotification> notifications;  // Updated with new class name
    private OnNotificationChangeListener listener;

    // Interface for handling notification changes
    public interface OnNotificationChangeListener {
        void onNotificationDeleted(int position);
    }

    public DriverDeliveryRequestsAdapter(List<XDriverNotification> notifications, OnNotificationChangeListener listener) {
        this.notifications = notifications;
        this.listener = listener;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_notification, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        XDriverNotification notification = notifications.get(position);  // Updated with new class name

        holder.imageViewIcon.setImageResource(notification.getIconResId());
        holder.textViewTitle.setText(notification.getTitle());
        holder.textViewDescription.setText(notification.getDescription());

        holder.imageViewMenu.setOnClickListener(v -> {
            PopupMenu popupMenu = new PopupMenu(holder.itemView.getContext(), v);
            popupMenu.inflate(R.menu.notification_menu);
            popupMenu.setOnMenuItemClickListener(item -> {
                int id= item.getItemId();
                if(id == R.id.action_delete){
                    notifications.remove(position);
                    notifyItemRemoved(position);
                    listener.onNotificationDeleted(position);  // Notify the fragment
                    return true;
                } else if (id == R.id.action_mark_as_read){
                    // Toggle read/unread status
                    return true;
                } else{
                    return false;
                }
            });
            popupMenu.show();
        });
    }

    @Override
    public int getItemCount() {
        return notifications.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imageViewIcon;
        TextView textViewTitle;
        TextView textViewDescription;
        ImageView imageViewMenu;

        ViewHolder(View itemView) {
            super(itemView);
            imageViewIcon = itemView.findViewById(R.id.image_view_icon);
            textViewTitle = itemView.findViewById(R.id.text_view_title);
            textViewDescription = itemView.findViewById(R.id.text_view_description);
            imageViewMenu = itemView.findViewById(R.id.image_view_menu);
        }
    }
}
 */
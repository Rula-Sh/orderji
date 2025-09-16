package com.example.driver;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.widget.EditText;
import android.widget.RadioGroup;

import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.widget.ViewPager2;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

//"util" is an abbreviation of utilities. The java.util package contains classes which although they
// aren't a "must" for working with java (like the java.lang package, they provide functionality for common use cases which are often encountered.
public class InputValidationUtils {

    public static void validateEmail(EditText editText, boolean b) {
        if (!b) {
            if (TextUtils.isEmpty(editText.getText().toString())) {
                editText.setError("This field is required");
            } else {
                if (!isEmailValid(editText)) {
                    editText.setError("Email is invalid");
                    editText.setHint("example@gmail.com");
                    //Toast.makeText(editText.getContext(), "Input email as: taqmasha@driver.com", Toast.LENGTH_LONG).show();
                } //else {//validate Email by sending verification code}
            }
        }
    }

    public static void validatePhoneNumber(EditText editText, boolean b) {
        if (!b) {
            // check if the EditText is empty
            if (TextUtils.isEmpty(editText.getText().toString())) {
                editText.setError("This field is required");
            } else {
                if (editText.getText().toString().length() != 10) {
                    editText.setError("Phone number must be 10 digits");
                }
            }
        }
    }

    public static void validateLocationOnT(EditText editText, MotionEvent event, Context context, Activity activity) {

        if (event.getAction() == MotionEvent.ACTION_UP) {
            if (editText.getCompoundDrawables()[2] != null &&
                    event.getRawX() >= (editText.getRight() - editText.getCompoundDrawables()[2].getBounds().width())) {
                if (editText.getError() == null) {
                    // Show the dialog if there's no error
                    showStepsDialog(context, activity);
                }
                editText.setError(null);
            }
        }

    }

    public static void validateLocation(EditText editText, boolean b) {
        if (!b) {
            String url = editText.getText().toString();
            if (!url.isEmpty()) {
                if (!isValidGoogleMapsUrl(url)) {
                    editText.setError("Invalid URL. Please enter a valid Google Maps link.");
                }
            } else {
                editText.setError("This field is required");
            }
        }
    }

    public static void validateIban(EditText editText, boolean b) {
        if (!b) {
            if (TextUtils.isEmpty(editText.getText().toString())) {
                editText.setError("This field is required");
            } else {
                isIbanValid(editText);
            }
        }
    }

    public static void validateVehicleRegNum(EditText editText, boolean b) {
        if (!b) {
            if (TextUtils.isEmpty(editText.getText().toString())) {
                editText.setError("This field is required");
            } else {
                if (editText.length() >= 4) {
                    if (editText.getText().toString().charAt(2) != '.') {
                        editText.setError("Registration number must have a dot after the first 2 digits");
                        editText.setHint("00.0000");
                        //Toast.makeText(editText.getContext(), "Input registration number as: 00.0000", Toast.LENGTH_LONG).show();
                    }
                } else {
                    editText.setError("Registration number must be at least 3 digits with a dot after the first 2 digits");
                    editText.setHint("00.0000");
                    //Toast.makeText(editText.getContext(), "Input registration number as: 00.0000", Toast.LENGTH_LONG).show();

                }
            }
        }
    }

    public static boolean isEmailValid(EditText editText) {
        String email = editText.getText().toString();
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            editText.setError("Invalid Email Address");
            return false;
        } else return true;
    }

    public static void showStepsDialog(Context context, Activity activity) {
        // Create the dialog
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        View dialogView = LayoutInflater.from(context).inflate(R.layout.location_steps_dialog, null);
        builder.setView(dialogView);

        // Set up the ViewPager2
        ViewPager2 viewPager = dialogView.findViewById(R.id.viewPager);

        // Define the steps for different categories
        List<LocationStepsFragment> appSteps = new ArrayList<>();
        appSteps.add(LocationStepsFragment.newInstance(R.drawable.phone_step_1, 0, "Open google maps app"));
        appSteps.add(LocationStepsFragment.newInstance(R.drawable.phone_step_2, 0, "Find your location then click share "));
        appSteps.add(LocationStepsFragment.newInstance(R.drawable.phone_step_3, 0, "Copy link"));

//        List<LocationStepsFragment> browserSteps = new ArrayList<>();
//        browserSteps.add(LocationStepsFragment.newInstance(R.drawable.a_4, 0, "Search for Google maps on google"));
//        browserSteps.add(LocationStepsFragment.newInstance(R.drawable.a_5, 0, "Find your location"));
//        browserSteps.add(LocationStepsFragment.newInstance(R.drawable.a_6, 0, "Click share then copy link"));

        List<LocationStepsFragment> pcSteps = new ArrayList<>();
        pcSteps.add(LocationStepsFragment.newInstance(R.drawable.pc_step_1, 0, "search for google maps on google using PC"));
        pcSteps.add(LocationStepsFragment.newInstance(R.drawable.pc_step_2, 0, "Find your location then click share"));
        pcSteps.add(LocationStepsFragment.newInstance(R.drawable.pc_step_3, 0, "Copy link"));

        FragmentActivity fragmentActivity = (FragmentActivity) activity;

        // Set up the initial adapter with app steps
        LocationStepsAdapter adapter = new LocationStepsAdapter(fragmentActivity);
        adapter.updateSteps(appSteps);
        viewPager.setAdapter(adapter);

        // Handle radio button selection
        RadioGroup radioGroup = dialogView.findViewById(R.id.radioGroup);
        radioGroup.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.radioPhone) {
                adapter.updateSteps(appSteps);
//            } else if (checkedId == R.id.radioBrowser) {
//                adapter.updateSteps(browserSteps);
            } else if (checkedId == R.id.radioPC) {
                adapter.updateSteps(pcSteps);
            }
            viewPager.setCurrentItem(0, false); // Reset to the first step
        });

        builder.setPositiveButton("OK", (dialog, which) -> {
        });

        builder.setNeutralButton("Open Google Maps", (dialog, which) -> {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=Jordan"));
            context.startActivity(intent);
            dialog.dismiss(); // Dismiss the dialog after opening Google Maps
        });

        AlertDialog dialog = builder.create();

        // Show the dialog
        dialog.show();
    }

    public static boolean isValidGoogleMapsUrl(String url) {
        if (TextUtils.isEmpty(url)) {
            return false;
        }
        // link must begin with https://www.google.com/maps/... or https://goo.gl/maps/... or https://maps.app.goo.gl/...

        // Updated regex for validating Google Maps URLs
        String regex = "^(https://)?(www\\.)?(google\\.com/maps|goo\\.gl/maps|maps\\.app\\.goo\\.gl)(/.*)?$";
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(url);

        return matcher.matches();
    }


    public static boolean isIbanValid(EditText ibanEditText) {

        String iban = ibanEditText.getText().toString();

        int IBAN_MIN_SIZE = 15; // Minimum length for IBAN
        int IBAN_MAX_SIZE = 34; // Maximum length for IBAN
        long IBAN_MAX = 999999999L; // Maximum number before modulus operation
        long IBAN_MODULUS = 97L; // Modulus for IBAN checksum

        // Remove leading and trailing spaces
        String trimmed = iban.trim();

        // Check if the length is within the valid range
        if (trimmed.length() < IBAN_MIN_SIZE || trimmed.length() > IBAN_MAX_SIZE) {
            ibanEditText.setError("Invalid IBAN length.");
            return false;
        }

        // Reformat the IBAN by moving the first four characters to the end
        String reformat = trimmed.substring(4) + trimmed.substring(0, 4);
        long total = 0;

        // Convert characters to numeric values and compute checksum
        for (int i = 0; i < reformat.length(); i++) {
            int charValue = Character.getNumericValue(reformat.charAt(i));

            // Check if character value is valid (0-9 and A-Z)
            if (charValue < 0 || charValue > 35) {
                ibanEditText.setError("Invalid IBAN characters.");
                return false;
            }

            total = (charValue > 9 ? total * 100 : total * 10) + charValue;

            // Reduce the total to avoid overflow
            if (total > IBAN_MAX) {
                total = (total % IBAN_MODULUS);
            }
        }

        // Validate the final checksum
        if ((total % IBAN_MODULUS) != 1) {
            ibanEditText.setError("Invalid IBAN.");
            return false;
        }

        // Clear any previous error if validation passes
        ibanEditText.setError(null);
        return true;
        //OR
        /*//look like it works but not fully
        String IBAN_REGEX = "[a-zA-Z]{2}[\\s*]{0,}[0-9]{2}[\\s*]{0,}[a-zA-Z]{1,}[\\s*]{0,}[0-9\\s]{22,}";

        Pattern pattern = Pattern.compile(IBAN_REGEX);

        Matcher matcher = pattern.matcher(ibanEditText.getText().toString());

        Boolean result = matcher.matches();

        if (!result) {
            ibanEditText.setError("Invalid IBAN.");
            return false;
        }
        return true;

//        if (IBAN_REGEX.matches(ibanEditText.getText().toString())) {
//            return true;
//        }
//        return false;*/

    }

    // for SignUpFragment_.java.....i realized that this code causes to move to the next fragment while there is an error on the EditText... Need to solve the problem or delete
    //NOTE... i did not include ApplyingDriverSignUpFragment2.java yet

/*    // check if the EditText is empty
    public static boolean validateEditTextFieldsIfItIsNotEmpty(@NonNull EditText... fields) {
        Log.i("TAG", "checking if data is not empty");
        boolean isValid = true;

        for (EditText field : fields) {
            field.clearFocus();
            if (field.getText().toString().trim().isEmpty()) {
                field.setError("Please fill in the field");
                isValid = false;
            }
        }
        return isValid;
    }

    public static boolean validateFieldsWithAdditionalChecks(boolean condition, EditText... fields) {
        if (condition) {
            return validateEditTextFieldsIfItIsNotEmpty(fields);
        }
        return false;
    }

    public static String[] getInputDataFromEditTexts(EditText... fields) {
        String[] data = new String[fields.length];
        for (int i = 0; i < fields.length; i++) {
            data[i] = fields[i].getText().toString();
        }
        return data;
    }

    public static String[] getInputDataFromCondition(boolean condition, EditText[] dataFromEditTexts, String... additionalData) {
        if (condition) {
            return getInputDataFromEditTexts(dataFromEditTexts);
        } else {
            return additionalData;
        }
    }*/
}

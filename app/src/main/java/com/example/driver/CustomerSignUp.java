package com.example.driver;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class CustomerSignUp extends AppCompatActivity {

    EditText customerFirstNameET, customerLastNameET, customerPhoneNumET, customerEmailET, customerPassET, customerConfirmPassET, customerIbanET;
    Button customerCreateAccountBtn;
    TextView applyAsDriverTV;
    Boolean isCustomerFirstNameValid, isCustomerLastNameValid, isCustomerPhoneNumValid, isCustomerPasswordValid;
    ProgressBar createAccountPB;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_customer_sign_up);

        customerFirstNameET = findViewById(R.id.et_customer_first_name);
        customerLastNameET = findViewById(R.id.et_customer_last_name);
        customerPhoneNumET = findViewById(R.id.et_customer_phone_num);
        customerEmailET = findViewById(R.id.et_customer_email);
        customerPassET = findViewById(R.id.et_customer_password);
        customerConfirmPassET = findViewById(R.id.et_customer_confirm_password);
        customerIbanET = findViewById(R.id.et_customer_iban);
        customerCreateAccountBtn = findViewById(R.id.btn_create_customer_account);
        applyAsDriverTV = findViewById(R.id.tv_create_driver_application);
        createAccountPB = findViewById(R.id.progress_bar_create_account);

        String regexName = "^[a-zA-Zء-ي']{1,10}( ?[a-zA-Zء-ي']{3,10})?$"; // contains all arabic-english letter first length 1-10 letters and the second is 3-10 (including space)
        Pattern namePattern = Pattern.compile(regexName); // this code compiles the string in to a Pattern object
        // Pattern represents a compiled version of the regex pattern.

        customerFirstNameET.setOnFocusChangeListener((v, b) -> {
            if (!b) {
                String firstNameInputText = customerFirstNameET.getText().toString();
                if (!firstNameInputText.isEmpty()) {
                    Matcher matcher = namePattern.matcher(firstNameInputText);
                    // Matcher performs matching operations on the provided string against the compiled Pattern
                    if (matcher.matches()) {
                        isCustomerFirstNameValid = true;
                    } else {
                        isCustomerFirstNameValid = false;
                        customerFirstNameET.setError("Invalid input.");
                    }
                } else {
                    isCustomerFirstNameValid = false;
                    customerFirstNameET.setError("This field is required");
                }
            }
        });

        customerLastNameET.setOnFocusChangeListener((v, b) -> {
            if (!b) {
                if (!customerLastNameET.getText().toString().isEmpty()) {
                    Matcher matcher = namePattern.matcher(customerLastNameET.getText().toString());
                    if (matcher.matches()) {
                        isCustomerLastNameValid = true;
                    } else {
                        isCustomerLastNameValid = false;
                        customerLastNameET.setError("Invalid input.");
                    }
                } else {
                    isCustomerLastNameValid = false;
                    customerLastNameET.setError("This field is required");
                }
            }
        });

        customerPhoneNumET.setOnFocusChangeListener((v, b) -> {
            if (!b) {
                // check if the EditText is empty
                if (TextUtils.isEmpty(customerPhoneNumET.getText().toString())) {
                    isCustomerPhoneNumValid = false;
                    customerPhoneNumET.setError("This field is required");
                } else {
                    if (customerPhoneNumET.getText().toString().length() != 10) {
                        isCustomerPhoneNumValid = false;
                        customerPhoneNumET.setError("Phone number must be 10 digits");
                    } else {
                        isCustomerPhoneNumValid = true;
                    }
                }
            }
        });

        customerEmailET.setOnFocusChangeListener((v, b) -> {
            if (!b) {
                // check if the EditText is empty
                if (TextUtils.isEmpty(customerEmailET.getText().toString())) {
                    customerEmailET.setError("This field is required");
                } else {
                    if (!InputValidationUtils.isEmailValid(customerEmailET)) {
                        customerEmailET.setError("Invalid email");
                        customerEmailET.setHint("example@gmail.com");
                        //Toast.makeText(getContext(), "Input email as: taqmasha@driver.com", Toast.LENGTH_LONG).show();
                    }
                    // else {validate Email by sending verification code}

                }
            }
        });

        // with this regex it accepts a string when its only contains at least 1 uppercase letter, 1 lowercase letter, 1 digit, 1 special character, 8 characters long
        String regexPass = "^(?=.*[A-Z])(?=.*[a-z])(?=.*\\d)(?=.*[!@#$%^&*()_+{}\\\\:;<>,.?~/|-]).{8,}$"; // was "^(?=.*[A-Z])(?=.*[a-z])(?=.*\d)(?=.*[!@#$%^&*()_+{}\\[\\]:;<>,.?~\\\\\\/|/-]).{8,}$"
        Pattern patternPass = Pattern.compile(regexPass);

        customerPassET.setOnFocusChangeListener((v, b) -> {
            if (!b) {
                String passwordInputText = customerPassET.getText().toString();
                if (!passwordInputText.isEmpty()) {
                    Matcher matcher = patternPass.matcher(passwordInputText);
                    if (!matcher.matches()) {
                        customerPassET.setError("Password must contain at least 8 characters including 1 special character and 1 number");
                    }
                } else {
                    customerPassET.setError("This field is required");
                }
            }
        });

        customerConfirmPassET.setOnFocusChangeListener((view, b) -> {
            if (!b) {

                String confirmPasswordInputText = customerConfirmPassET.getText().toString();
                if (!confirmPasswordInputText.isEmpty()) {
                    if (confirmPasswordInputText.equals(customerPassET.getText().toString())) {
                        isCustomerPasswordValid = true;
                    } else {
                        isCustomerPasswordValid = false;
                        customerPassET.setError("Passwords are not the same");
                        customerConfirmPassET.setError("Passwords are not the same");
                    }
                } else {
                    isCustomerPasswordValid = false;
                    customerConfirmPassET.setError("This field is required");
                }
            }
        });

        customerIbanET.setOnFocusChangeListener((v, b) -> {
            if (!b) {
                // check if the EditText is empty
                if (TextUtils.isEmpty(customerIbanET.getText().toString())) {
                    customerIbanET.setError("This field is required");
                }
            }
        });

        applyAsDriverTV.setOnClickListener(view -> startActivity(new Intent(CustomerSignUp.this, ApplyingDriverSignUp.class)));

        customerCreateAccountBtn.setOnClickListener(view -> {
            if (validateInputs()) {
                HashMap<String, String> customerInputData = getInputData();
                //submit to Firebase
                createAccountPB.setVisibility(View.VISIBLE);
                customerCreateAccountBtn.setVisibility(View.GONE);
                createCustomerAccountOnFireBase(customerInputData);
                Log.i("CustomerSignUp", String.valueOf(customerInputData));
            } else {
                Log.i("TAG", "Failed to Sign Up");
            }
        });
    }

    public boolean validateInputs() {
        Log.i("TAG", "validating fields");
//        return true;
        //if the customer provided the iban or not
        if (!customerIbanET.getText().toString().isEmpty()) {
            return validateEditTextFieldsIfItIsNotEmpty(customerFirstNameET, customerLastNameET, customerPhoneNumET, customerEmailET, customerPassET, customerConfirmPassET, customerIbanET) && InputValidationUtils.isEmailValid(customerEmailET) && InputValidationUtils.isIbanValid(customerIbanET);
        } else {
            return validateEditTextFieldsIfItIsNotEmpty(customerFirstNameET, customerLastNameET, customerPhoneNumET, customerEmailET, customerPassET, customerConfirmPassET) && InputValidationUtils.isEmailValid(customerEmailET);
        }
    }

    // getting data input to save in the database
    public HashMap<String, String> getInputData() {
        Log.i("TAG", "getting data");

        HashMap<String, String> data = new HashMap<>();
        //HashMap is a way to store key-value pairs, enabling efficient retrieval, insertion, and deletion of values based on unique keys.
        data.put("firstName", customerFirstNameET.getText().toString());
        data.put("lastName", customerLastNameET.getText().toString());
        data.put("phoneNumber", customerPhoneNumET.getText().toString());
        data.put("email", customerEmailET.getText().toString());
        data.put("password", customerPassET.getText().toString());
        if (!customerIbanET.getText().toString().isEmpty()) {
            data.put("iban", customerIbanET.getText().toString());
        }

        return data;
    }

    // check if the EditText is empty
    boolean validateEditTextFieldsIfItIsNotEmpty(@NonNull EditText... fields) {
        // the parameter EditText.. fields is a varargs parameter (variable-length argument)... which when used the method accepts 0 or more objects as arguments
        Log.i("TAG", "checking if data is not empty");
        boolean isValid = true;

        for (EditText field : fields) { // this is an enhanced for loop or for-each loop, it is used to iterate over elements of a collection (e.g., arrays, lists, sets) or any object that implements the Iterable interface
            field.clearFocus();
            if (field.getText().toString().trim().isEmpty()) {
                field.setError("This field is required");
                isValid = false;
            }
        }
        return isValid;
    }

    public void createCustomerAccountOnFireBase(HashMap<String, String> personalInfo) {
        FirebaseAuth auth = FirebaseAuth.getInstance();
        String email = personalInfo.get("email");
        String password = personalInfo.get("password");

        // Create the user in Firebase Authentication
        assert email != null;
        assert password != null;
        auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        // User account created successfully
                        FirebaseUser user = auth.getCurrentUser();
                        assert user != null;
                        String customerId = user.getUid(); // Get the user ID
                        Log.d("CustomerId", "Created User ID: " + customerId);

                        FirebaseDatabase database = FirebaseDatabase.getInstance("https://driver1-da2e7-default-rtdb.asia-southeast1.firebasedatabase.app");
                        DatabaseReference createCustomerRef = database.getReference("Customers");

                        Map<String, Object> createCustomerMap = new HashMap<>();
                        createCustomerMap.put("personalInfo", personalInfo);
                        createCustomerMap.put("userType", "customer");

                        // save customer data to Firebase
                        createCustomerRef.child(customerId).setValue(createCustomerMap)
                                .addOnSuccessListener(aVoid -> {
                                    Log.d("Firebase", "Customer account created and data saved successfully");
                                    createAccountPB.setVisibility(View.GONE);
                                    customerCreateAccountBtn.setVisibility(View.VISIBLE);
                                    Toast.makeText(this, "Account created!! now you can sign in", Toast.LENGTH_SHORT).show();
                                    startActivity(new Intent(CustomerSignUp.this, SignIn.class));
                                })
                                .addOnFailureListener(e -> Log.e("Firebase", "Error saving customer account data", e));
                    } else {
                        Log.e("Firebase", "Error creating user account", task.getException());
                    }
                });
    }
}


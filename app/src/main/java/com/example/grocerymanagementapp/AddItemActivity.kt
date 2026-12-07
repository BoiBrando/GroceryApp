package com.example.grocerymanagementapp

import android.annotation.SuppressLint
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class AddItemActivity : AppCompatActivity() {

    private lateinit var etItemName: EditText
    private lateinit var etQuantity: EditText
    private lateinit var etExpiration: EditText
    private lateinit var etType: EditText
    private lateinit var continueBtn: Button
    private lateinit var menuButton: Button
    private lateinit var personalDatabase: PersonalDatabase
    private lateinit var auth : FirebaseAuth

    @SuppressLint("MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_add_item)

        etItemName = findViewById(R.id.etItemName)
        etQuantity = findViewById(R.id.etQuantity)
        etExpiration = findViewById(R.id.etExpiration)
        etType = findViewById(R.id.etType)
        continueBtn = findViewById(R.id.continueBtn)
        menuButton = findViewById(R.id.returnButtonAddItem)
        personalDatabase = PersonalDatabase.getDatabase(this)
        auth = FirebaseAuth.getInstance()
        val uid = auth.currentUser!!.uid
        var uniqueID = 1001

        continueBtn.setOnClickListener {
            val inputName = etItemName.getText().toString()
            val inputQuan = etQuantity.getText().toString()
            val inputExpi = etExpiration.getText().toString()
            val inputType = etType.getText().toString()

            var inputNumb = inputQuan.toDoubleOrNull()
            if(inputNumb == null)
                inputNumb = 0.0

            if(inputName == "" || inputExpi == "" || inputType == "") {
                Toast.makeText(this, "One or more attributes were not inputted.", Toast.LENGTH_LONG).show()
            }
            else if(inputNumb == 0.0) {
                Toast.makeText(this, "Quantity must be a real number and not zero.", Toast.LENGTH_LONG).show()
            }
            else {
                lifecycleScope.launch(Dispatchers.IO) {
                    if(personalDatabase.dao.checkIfItemExists(inputName, uid)) {
                        personalDatabase.dao.incrementQuantityBy(inputNumb, inputName, uid)
                    }
                    else {
                        personalDatabase.dao.insert(GroceryItem(uniqueID++, 1001, inputName, inputNumb, inputExpi, inputType, uid))
                    }
                }
                Toast.makeText(this, "Item added!", Toast.LENGTH_LONG).show()
                finish()
            }

        }

        menuButton.setOnClickListener {
            finish()
        }


    }
}
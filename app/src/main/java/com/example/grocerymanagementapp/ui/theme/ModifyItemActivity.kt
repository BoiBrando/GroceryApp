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

class ModifyItemActivity : AppCompatActivity() {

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

        setContentView(R.layout.activity_modify_item)

        etItemName = findViewById(R.id.etItemName)
        etQuantity = findViewById(R.id.etQuantity)
        etExpiration = findViewById(R.id.etExpiration)
        etType = findViewById(R.id.etType)
        continueBtn = findViewById(R.id.continueBtn)
        menuButton = findViewById(R.id.returnButtonAddItem)
        personalDatabase = PersonalDatabase.getDatabase(this)
        auth = FirebaseAuth.getInstance()
        val uid = auth.currentUser!!.uid

        val name = intent.getStringExtra("NAME").toString()
        lifecycleScope.launch(Dispatchers.IO) {
            val item = personalDatabase.dao.getItem(name, uid)

            etItemName.setText(name)
            etQuantity.setText(item.quantity.toString())
            etExpiration.setText(item.expirationDate)
            etType.setText(item.foodType)

            Log.d("name: ", name)
            Log.d("quantity: ", item.quantity.toString())
            Log.d("expirtaiton: ", item.expirationDate)
            Log.d("type: ", item.foodType)
        }




        continueBtn.setOnClickListener {

            val inputName = etItemName.getText().toString()
            val inputQuan = etQuantity.getText().toString()
            val inputExpi = etExpiration.getText().toString()
            val inputType = etType.getText().toString()

            Log.d("inputName: ", inputName)
            Log.d("inputQuan: ", inputQuan)
            Log.d("inputExpi: ", inputExpi)
            Log.d("inputType: ", inputType)
            Log.d("name: ", name)

            var inputNumb = inputQuan.toDoubleOrNull()
            Log.d("is null", inputNumb.toString())
            if(inputNumb == null)
                inputNumb = 0.0

            if(inputExpi == "" || inputType == "" || name == "") {
                Toast.makeText(this, "One or more attributes were not inputted.", Toast.LENGTH_LONG).show()
            }
            else if(inputNumb == 0.0) {
                Toast.makeText(this, "Quantity must be a real number and not zero.", Toast.LENGTH_LONG).show()
            }
            else {
                lifecycleScope.launch(Dispatchers.IO) {
                    personalDatabase.dao.modifyItem(inputNumb, inputExpi, name, uid)
                }
                Toast.makeText(this, "Item modified!", Toast.LENGTH_LONG).show()
                finish()
            }

        }

        menuButton.setOnClickListener {
            finish()
        }


    }
}
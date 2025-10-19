package com.example.lab2peregudov

import android.content.Intent
import android.graphics.BitmapFactory
import android.os.Bundle
import android.provider.MediaStore
import android.widget.Button
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {
    
    private lateinit var imageView: ImageView
    private lateinit var btnTakeSelfie: Button
    private lateinit var btnSendSelfie: Button
    private var currentPhotoFile: File? = null
    
    private val takePictureLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            currentPhotoFile?.let { file ->
                if (file.exists()) {
                    val bitmap = BitmapFactory.decodeFile(file.absolutePath)
                    imageView.setImageBitmap(bitmap)
                    Toast.makeText(this, "Селфі зроблено!", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        
        imageView = findViewById(R.id.imageView)
        btnTakeSelfie = findViewById(R.id.btnTakeSelfie)
        btnSendSelfie = findViewById(R.id.btnSendSelfie)
        
        btnTakeSelfie.setOnClickListener { takeSelfie() }
        btnSendSelfie.setOnClickListener { sendSelfie() }
    }
    
    private fun takeSelfie() {
        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        currentPhotoFile = File(externalCacheDir, "SELFIE_$timeStamp.jpg")
        val photoUri = FileProvider.getUriForFile(
            this,
            "${applicationContext.packageName}.fileprovider",
            currentPhotoFile!!
        )
        intent.putExtra(MediaStore.EXTRA_OUTPUT, photoUri)
        takePictureLauncher.launch(intent)
    }
    
    private fun sendSelfie() {
        if (currentPhotoFile == null || !currentPhotoFile!!.exists()) {
            Toast.makeText(this, "Спочатку зробіть селфі!", Toast.LENGTH_SHORT).show()
            return
        }
        
        val imageUri = FileProvider.getUriForFile(
            this,
            "${applicationContext.packageName}.fileprovider",
            currentPhotoFile!!
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "message/rfc822"
            putExtra(Intent.EXTRA_EMAIL, arrayOf("mempopepechill@gmail.com"))
            putExtra(Intent.EXTRA_SUBJECT, "ANDROID Перегудов Егор ai-223")
            putExtra(Intent.EXTRA_STREAM, imageUri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        startActivity(Intent.createChooser(intent, "Виберіть додаток електронної пошти"))
    }
}

package com.huseynelekber.huseynartbook;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteStatement;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.ImageDecoder;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.Toast;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.snackbar.Snackbar;
import com.huseynelekber.huseynartbook.databinding.ActivityArtBinding;
import com.huseynelekber.huseynartbook.databinding.ActivityMainBinding;

import java.io.ByteArrayOutputStream;

public class ArtActivity extends AppCompatActivity {
    private ActivityArtBinding binding;

    ActivityResultLauncher<Intent> activityResultLauncher;
    ActivityResultLauncher<String> permissionLauncher;
    Bitmap selectedImage;
    SQLiteDatabase database;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityArtBinding.inflate(getLayoutInflater());
        View view = binding.getRoot();
        setContentView(view);
        registerLauncher();
        database = this.openOrCreateDatabase("Arts" , MODE_PRIVATE , null);

        Intent intent = getIntent();
        String info = intent.getStringExtra("info");
        if (info.equals("new")){
            binding.artistname.setText("");
            binding.artname.setText("");
            binding.year.setText("");
            binding.save.setVisibility(View.VISIBLE);

            Bitmap selectedImage = BitmapFactory.decodeResource(getApplicationContext().getResources(), R.drawable.addimages);
            binding.imageView.setImageBitmap(selectedImage);
        }else {
            binding.save.setVisibility(View.INVISIBLE);
            int artId = intent.getIntExtra("artId" , 0);

            try{
                Cursor cursor = database.rawQuery("SELECT * FROM  arts  WHERE id = ?" , new String[]{String.valueOf(artId)});
                int artistnameIx = cursor.getColumnIndex("artistname");
                int artnameIx = cursor.getColumnIndex("artname");
                int yearIx = cursor.getColumnIndex("year");
                int imageIx = cursor.getColumnIndex("image");

                while (cursor.moveToNext()){
                    binding.artistname.setText(cursor.getString(artistnameIx));
                    binding.artname.setText(cursor.getString(artnameIx));
                    binding.year.setText(cursor.getString(yearIx));

                    byte[] bytes = cursor.getBlob(imageIx);
                    Bitmap selectedImage = BitmapFactory.decodeByteArray(bytes , 0 , bytes.length);
                    binding.imageView.setImageBitmap(selectedImage);

                }
                cursor.close();
            }catch (Exception e){
                e.printStackTrace();
            }
        }


    }

    public void save(View view){

        String artistname = binding.artistname.getText().toString();
        String artname = binding.artname.getText().toString();
        String year = binding.year.getText().toString();

        Bitmap smallimage = makeSmallerImage( selectedImage , 300);

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        smallimage.compress(Bitmap.CompressFormat.JPEG , 50 , outputStream);
         byte[] byteArray = outputStream.toByteArray();

         try {

             database = this.openOrCreateDatabase("Arts" , MODE_PRIVATE , null);

             database.execSQL("CREATE TABLE IF NOT EXISTS arts (id INTEGER PRIMARY KEY, artistname VARCHAR , artname VARCHAR , year VARCHAR , image BLOB)");
            String sqlString = "INSERT INTO arts (artistname , artname , year , image) VALUES (? , ? , ? , ?)";
             SQLiteStatement sqLiteStatement = database.compileStatement(sqlString);
             sqLiteStatement.bindString(1 , artistname);
             sqLiteStatement.bindString(2 , artname);
             sqLiteStatement.bindString(3 , year);
             sqLiteStatement.bindBlob(4 , byteArray);
             sqLiteStatement.execute();



         }catch (Exception e){
             e.printStackTrace();
         }

         Intent intent = new Intent(ArtActivity.this , MainActivity.class);
         intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
         startActivity(intent);


    }
    public Bitmap makeSmallerImage (Bitmap image , int maximumSize){
        int width = image.getWidth();
        int heigth = image.getHeight();
        float bitmapRatio = (float) width / (float) heigth;
        if (bitmapRatio > 1){
            width = maximumSize;
            heigth = (int)(width / bitmapRatio);
        }else {
            heigth = maximumSize;
            width = (int)(heigth * bitmapRatio);
        }
        return Bitmap.createScaledBitmap(image, width , heigth  , true  );
    }
    public void selectImage(View view){
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU){
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_IMAGES) != PackageManager.PERMISSION_GRANTED ) {
                if (ActivityCompat.shouldShowRequestPermissionRationale(this, Manifest.permission.READ_MEDIA_IMAGES)){

                    Snackbar.make(view, "Permission needed for gallery! ", Snackbar.LENGTH_INDEFINITE).setAction("Give permission", new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            //permission
                            permissionLauncher.launch(Manifest.permission.READ_MEDIA_IMAGES);

                        }
                    }).show();

                }else{
                    // permission
                    permissionLauncher.launch(Manifest.permission.READ_MEDIA_IMAGES);
                }
            }else{
                // gallery
                Intent intentTogallery = new Intent(Intent.ACTION_PICK , MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
                activityResultLauncher.launch(intentTogallery);
            }

        }else {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED ) {
                if (ActivityCompat.shouldShowRequestPermissionRationale(this, Manifest.permission.READ_EXTERNAL_STORAGE)){

                    Snackbar.make(view, "Permission needed for gallery! ", Snackbar.LENGTH_INDEFINITE).setAction("Give permission", new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            //permission
                            permissionLauncher.launch(Manifest.permission.READ_EXTERNAL_STORAGE);

                        }
                    }).show();

                }else{
                    // permission
                    permissionLauncher.launch(Manifest.permission.READ_EXTERNAL_STORAGE);
                }
            }else{
                // gallery
                Intent intentTogallery = new Intent(Intent.ACTION_PICK , MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
                activityResultLauncher.launch(intentTogallery);
            }
        }


    }

    private void registerLauncher (){
        activityResultLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), new ActivityResultCallback<ActivityResult>() {
            @Override
            public void onActivityResult(ActivityResult result) {
                if (result.getResultCode() == RESULT_OK){
                   Intent intentFromResult = result.getData();
                   if (intentFromResult != null ){
                       Uri imageData = intentFromResult.getData();

                       try {
                           if (Build.VERSION.SDK_INT >= 28){
                               ImageDecoder.Source source = ImageDecoder.createSource(getContentResolver() , imageData);
                               selectedImage = ImageDecoder.decodeBitmap(source);
                               binding.imageView.setImageBitmap(selectedImage);

                           }else{
                               selectedImage = MediaStore.Images.Media.getBitmap(getContentResolver(), imageData);
                               binding.imageView.setImageBitmap(selectedImage);
                           }

                       }catch (Exception e){
                           e.printStackTrace();
                       }
                   }

                }

            }
        });
        permissionLauncher = registerForActivityResult(new ActivityResultContracts.RequestPermission(), new ActivityResultCallback<Boolean>() {
            @Override
            public void onActivityResult(Boolean result) {
                if(result){
                    Intent intentTogallery = new Intent(Intent.ACTION_PICK , MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
                    activityResultLauncher.launch(intentTogallery);
                }else {
                    Toast.makeText(ArtActivity.this , "Permission needed!", Toast.LENGTH_LONG).show();
                }

            }
        });

    }
}
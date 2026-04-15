package edu.ub.projecte_2ampi.presentation.ui;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;

import edu.ub.projecte_2ampi.R;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        initGIF();
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                Intent intent = new Intent(SplashActivity.this, LoginActivity.class);
                startActivity(intent);
                finish();
            }
        }, 5000);
    }


    /**
     * Initializes the GIF
     */
    private void initGIF(){
        ImageView gifImageView = findViewById(R.id.splash_logo);

        Glide.with(this)
                .asGif()
                .load(R.drawable.logo)  //Arxiu gif GIF a res/drawable
                .diskCacheStrategy(DiskCacheStrategy.RESOURCE)
                .override(500, 500)

                .into(gifImageView);
    }
}

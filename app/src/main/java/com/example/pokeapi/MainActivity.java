package com.example.pokeapi;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class MainActivity extends AppCompatActivity {

    EditText pkm_text;
    ImageView pkm_iv;
    MediaPlayer mediaPlayer;
    Button button;
    int previousPokemon = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        pkm_text = findViewById(R.id.editTextNumber);
        pkm_iv = findViewById(R.id.imageView);
        button = findViewById(R.id.button);

        button.setOnClickListener(v -> {
            // Makes sure the player called a number within bounds.
            int id = -1;
            try { id = Integer.parseInt(pkm_text.getText().toString()); }
            catch (Exception ex) {
                Toast.makeText(this, "Please enter a number.", Toast.LENGTH_SHORT).show();
                return;
            }
            if (id < 1 || id > 1025) {
                Toast.makeText(this,
                        "Please enter a valid Pokemon ID. (1-1025)", Toast.LENGTH_SHORT).show();
                return;
            }

            doWebApiCall(id);

        });



    }

    void doWebApiCall(int id)
    {
        new Thread(() -> {
            try {
                URL url = new URL("https://pokeapi.co/api/v2/pokemon/" + id);
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("GET");
                connection.setConnectTimeout(5000);
                connection.setReadTimeout(5000);
                connection.connect();

                InputStream stream = connection.getInputStream();
                BufferedReader br = new BufferedReader(new InputStreamReader(stream));

                String line = "";
                String data = "";

                while (line != null) {
                    line = br.readLine();
                    data += line;
                }

                // Access the Pokemon's API and Log their name for debugging purposes
                JSONObject pkm_jo = new JSONObject(data);
                Log.i("Pokemon API", pkm_jo.getString("name"));

                // Set the sprite
                String spr_str = pkm_jo.getJSONObject("sprites").getJSONObject("other").getJSONObject("official-artwork").getString("front_default");
                Bitmap pkm_bmp = BitmapFactory.decodeStream((new URL(spr_str)).openStream());
                runOnUiThread(() -> {
                    pkm_iv.setImageBitmap(Bitmap.createScaledBitmap(pkm_bmp, 1000, 1000, false));
                });

                // Set the cry and play
                String cry_str = pkm_jo.getJSONObject("cries").getString("latest");
                mediaPlayer = new MediaPlayer();
                mediaPlayer.setDataSource(cry_str);
                mediaPlayer.prepare();
                mediaPlayer.start();


            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }).start();
    }
}
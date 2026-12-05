package com.salapo.reducteur;

import android.app.Activity;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {

    private static final int CODE_CHOIX_AUDIO = 1;
    private TextView texteFichier;
    private Uri fichierChoisi;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        int marge = (int) (24 * getResources().getDisplayMetrics().density);

        LinearLayout ecran = new LinearLayout(this);
        ecran.setOrientation(LinearLayout.VERTICAL);
        ecran.setGravity(Gravity.CENTER);
        ecran.setPadding(marge, marge, marge, marge);

        TextView titre = new TextView(this);
        titre.setText("Réducteur de bruit");
        titre.setTextSize(26);
        titre.setGravity(Gravity.CENTER);

        Button boutonChoisir = new Button(this);
        boutonChoisir.setText("Choisir un fichier audio");

        texteFichier = new TextView(this);
        texteFichier.setText("Aucun fichier choisi");
        texteFichier.setGravity(Gravity.CENTER);

        Button boutonBruit = new Button(this);
        boutonBruit.setText("Réduire le bruit");

        Button boutonSeparer = new Button(this);
        boutonSeparer.setText("Séparer voix et musique");

        ecran.addView(titre);
        ecran.addView(boutonChoisir);
        ecran.addView(texteFichier);
        ecran.addView(boutonBruit);
        ecran.addView(boutonSeparer);
        setContentView(ecran);

        boutonChoisir.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                intent.addCategory(Intent.CATEGORY_OPENABLE);
                intent.setType("audio/*");
                startActivityForResult(intent, CODE_CHOIX_AUDIO);
            }
        });

        View.OnClickListener bientot = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (fichierChoisi == null) {
                    Toast.makeText(MainActivity.this,
                            "Choisis d'abord un fichier audio", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(MainActivity.this,
                            "Bientôt disponible", Toast.LENGTH_SHORT).show();
                }
            }
        };
        boutonBruit.setOnClickListener(bientot);
        boutonSeparer.setOnClickListener(bientot);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == CODE_CHOIX_AUDIO && resultCode == RESULT_OK && data != null) {
            fichierChoisi = data.getData();
            texteFichier.setText("Fichier : " + nomDuFichier(fichierChoisi));
        }
    }

    private String nomDuFichier(Uri uri) {
        String nom = "inconnu";
        Cursor curseur = getContentResolver().query(uri, null, null, null, null);
        if (curseur != null) {
            try {
                int colonne = curseur.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (colonne >= 0 && curseur.moveToFirst()) {
                    nom = curseur.getString(colonne);
                }
            } finally {
                curseur.close();
            }
        }
        return nom;
    }
}

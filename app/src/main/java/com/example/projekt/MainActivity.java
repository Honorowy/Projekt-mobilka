package com.example.projekt;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    LinearLayout kontener;
    TextView tekstStatusu;

    ImageView[][] pola = new ImageView[8][8];
    int[][] stanPlanszy = new int[8][8];

    int wybranyWiersz = -1;
    int wybranaKolumna = -1;
    int wybranyObrazek = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        kontener = findViewById(R.id.kontener);
        tekstStatusu = findViewById(R.id.tekstStatusu);

        int rozmiarPola = 130;

        for (int i = 0; i < 8; i++) {
            LinearLayout wiersz = new LinearLayout(this);
            for (int j = 0; j < 8; j++) {
                ImageView pole = new ImageView(this);
                if ((i + j) % 2 == 0) pole.setBackgroundColor(Color.parseColor("#EEEED2"));
                else pole.setBackgroundColor(Color.parseColor("#769656"));

                int w = i;
                int k = j;
                pole.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        obslugaKlikniecia(w, k);
                    }
                });

                pola[i][j] = pole;
                wiersz.addView(pole, rozmiarPola, rozmiarPola);
            }
            kontener.addView(wiersz);
        }
        ustawFigury();
    }

    boolean czyBiala(int id) {
        return id == R.drawable.pawn_bialy || id == R.drawable.rook_bialy ||
                id == R.drawable.knight_bialy || id == R.drawable.bishop_czarny ||
                id == R.drawable.queen_bialy || id == R.drawable.king_bialy;
    }

    boolean czySciezkaWolna(int w1, int k1, int w2, int k2) {
        int ruchW = Integer.compare(w2, w1);
        int ruchK = Integer.compare(k2, k1);

        int w = w1 + ruchW;
        int k = k1 + ruchK;

        while (w != w2 || k != k2) {
            if (stanPlanszy[w][k] != 0) return false;
            w += ruchW;
            k += ruchK;
        }
        return true;
    }

    void obslugaKlikniecia(int w, int k) {
        if (wybranyWiersz == -1) {
            if (stanPlanszy[w][k] != 0) {
                wybranyWiersz = w;
                wybranaKolumna = k;
                wybranyObrazek = stanPlanszy[w][k];
                pola[w][k].setBackgroundColor(Color.YELLOW);
            }
        } else {
            if (czyRuchJestPoprawny(wybranyWiersz, wybranaKolumna, w, k)) {

                pola[wybranyWiersz][wybranaKolumna].setImageResource(0);
                stanPlanszy[wybranyWiersz][wybranaKolumna] = 0;
                przywrocKolorPola(wybranyWiersz, wybranaKolumna);

                pola[w][k].setImageResource(wybranyObrazek);
                stanPlanszy[w][k] = wybranyObrazek;

                wybranyWiersz = -1;
                tekstStatusu.setText("Ruch na: [" + w + "," + k + "]");
            } else {
                Toast.makeText(this, "Niepoprawny ruch!", Toast.LENGTH_SHORT).show();
                przywrocKolorPola(wybranyWiersz, wybranaKolumna);
                wybranyWiersz = -1;
            }
        }
    }

    boolean czyRuchJestPoprawny(int w1, int k1, int w2, int k2) {
        if (w1 == w2 && k1 == k2) return false;

        int figura = stanPlanszy[w1][k1];
        int cel = stanPlanszy[w2][k2];

        //brak bicia swoich figur
        if (cel != 0) {
            if (czyBiala(figura) == czyBiala(cel)) return false;
        }

        int dw = Math.abs(w2 - w1);
        int dk = Math.abs(k2 - k1);

        //pionek
        if (figura == R.drawable.pawn_bialy) {
            //ruch
            if (k1 == k2 && cel == 0) {
                if (w2 == w1 - 1) return true;
                if (w1 == 6 && w2 == w1 - 2 && stanPlanszy[w1 - 1][k1] == 0) return true;
            }
            //bicie
            if (dw == 1 && dk == 1 && w2 == w1 - 1 && cel != 0) return true;
        }

        if (figura == R.drawable.pawn_czarny) {
            if (k1 == k2 && cel == 0) {
                if (w2 == w1 + 1) return true;
                if (w1 == 1 && w2 == w1 + 2 && stanPlanszy[w1 + 1][k1] == 0) return true;
            }
            if (dw == 1 && dk == 1 && w2 == w1 + 1 && cel != 0) return true;
        }

        //wieza
        if (figura == R.drawable.rook_bialy || figura == R.drawable.rook_czarny) {
            if (w1 == w2 || k1 == k2) return czySciezkaWolna(w1, k1, w2, k2);
        }

        //kon
        if (figura == R.drawable.knight_bialy || figura == R.drawable.knight_czarny) {
            if ((dw == 2 && dk == 1) || (dw == 1 && dk == 2)) return true;
        }

        //goniec
        if (figura == R.drawable.bishop_czarny || figura == R.drawable.bishop_bialy) {
            if (dw == dk) return czySciezkaWolna(w1, k1, w2, k2);
        }

        //krolowa
        if (figura == R.drawable.queen_bialy || figura == R.drawable.queen_czarny) {
            if (w1 == w2 || k1 == k2 || dw == dk) return czySciezkaWolna(w1, k1, w2, k2);
        }

        //krol
        if (figura == R.drawable.king_bialy || figura == R.drawable.king_czarny) {
            if (dw <= 1 && dk <= 1) return true;
        }

        return false;
    }

    void przywrocKolorPola(int w, int k) {
        if ((w + k) % 2 == 0) pola[w][k].setBackgroundColor(Color.parseColor("#EEEED2"));
        else pola[w][k].setBackgroundColor(Color.parseColor("#769656"));
    }

    void postawFigure(int w, int k, int id) {
        pola[w][k].setImageResource(id);
        stanPlanszy[w][k] = id;
    }

    void ustawFigury() {
        //czarne
        postawFigure(0, 0, R.drawable.rook_czarny); postawFigure(0, 1, R.drawable.knight_czarny);
        postawFigure(0, 2, R.drawable.bishop_czarny); postawFigure(0, 3, R.drawable.queen_czarny);
        postawFigure(0, 4, R.drawable.king_czarny); postawFigure(0, 5, R.drawable.bishop_czarny);
        postawFigure(0, 6, R.drawable.knight_czarny); postawFigure(0, 7, R.drawable.rook_czarny);
        for (int i = 0; i < 8; i++) postawFigure(1, i, R.drawable.pawn_czarny);

        //biale
        postawFigure(7, 0, R.drawable.rook_bialy); postawFigure(7, 1, R.drawable.knight_bialy);
        postawFigure(7, 2, R.drawable.bishop_bialy); postawFigure(7, 3, R.drawable.queen_bialy);
        postawFigure(7, 4, R.drawable.king_bialy); postawFigure(7, 5, R.drawable.bishop_bialy);
        postawFigure(7, 6, R.drawable.knight_bialy); postawFigure(7, 7, R.drawable.rook_bialy);
        for (int i = 0; i < 8; i++) postawFigure(6, i, R.drawable.pawn_bialy);
    }
}
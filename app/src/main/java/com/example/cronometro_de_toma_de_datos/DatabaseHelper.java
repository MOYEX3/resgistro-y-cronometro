package com.example.cronometro_de_toma_de_datos;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "registro_personas.db";
    private static final int DATABASE_VERSION = 1;

    private static final String TABLE_REGISTROS = "registros";
    private static final String COLUMN_ID = "id";
    private static final String COLUMN_NOMBRE = "nombre";
    private static final String COLUMN_APELLIDO = "apellido";
    private static final String COLUMN_SEXO = "sexo";
    private static final String COLUMN_NACIONALIDAD = "nacionalidad";
    private static final String COLUMN_TIPO_BIOMETRICO = "tipo_biometrico";
    private static final String COLUMN_TIEMPO_SEGUNDOS = "tiempo_segundos";
    private static final String COLUMN_FECHA_REGISTRO = "fecha_registro";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + TABLE_REGISTROS + " (" +
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_NOMBRE + " TEXT NOT NULL, " +
                COLUMN_APELLIDO + " TEXT NOT NULL, " +
                COLUMN_SEXO + " TEXT NOT NULL, " +
                COLUMN_NACIONALIDAD + " TEXT NOT NULL, " +
                COLUMN_TIPO_BIOMETRICO + " TEXT NOT NULL, " +
                COLUMN_TIEMPO_SEGUNDOS + " REAL, " +
                COLUMN_FECHA_REGISTRO + " DATETIME DEFAULT CURRENT_TIMESTAMP" +
                ")";
        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_REGISTROS);
        onCreate(db);
    }

    public long insertarRegistro(String nombre, String apellido, String sexo,
                                String nacionalidad, String tipoBiometrico, Double tiempoSegundos) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(COLUMN_NOMBRE, nombre);
        values.put(COLUMN_APELLIDO, apellido);
        values.put(COLUMN_SEXO, sexo);
        values.put(COLUMN_NACIONALIDAD, nacionalidad);
        values.put(COLUMN_TIPO_BIOMETRICO, tipoBiometrico);
        if (tiempoSegundos != null) {
            values.put(COLUMN_TIEMPO_SEGUNDOS, tiempoSegundos);
        }

        long result = db.insert(TABLE_REGISTROS, null, values);
        db.close();
        return result;
    }

    public Cursor obtenerTodosLosRegistros() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_REGISTROS + " ORDER BY " + COLUMN_FECHA_REGISTRO + " DESC", null);
    }

    public List<Registro> obtenerListaRegistros() {
        List<Registro> registros = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_REGISTROS + " ORDER BY " + COLUMN_FECHA_REGISTRO + " DESC", null);

        if (cursor.moveToFirst()) {
            do {
                Registro registro = new Registro();
                registro.setId(cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_ID)));
                registro.setNombre(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOMBRE)));
                registro.setApellido(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_APELLIDO)));
                registro.setSexo(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_SEXO)));
                registro.setNacionalidad(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NACIONALIDAD)));
                registro.setTipoBiometrico(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TIPO_BIOMETRICO)));

                int tiempoIndex = cursor.getColumnIndexOrThrow(COLUMN_TIEMPO_SEGUNDOS);
                if (!cursor.isNull(tiempoIndex)) {
                    registro.setTiempoSegundos(cursor.getDouble(tiempoIndex));
                }

                registro.setFechaRegistro(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_FECHA_REGISTRO)));
                registros.add(registro);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return registros;
    }

    public int contarTotalRegistros() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_REGISTROS, null);
        cursor.moveToFirst();
        int count = cursor.getInt(0);
        cursor.close();
        db.close();
        return count;
    }

    public int contarRegistrosConTiempo() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_REGISTROS + " WHERE " + COLUMN_TIEMPO_SEGUNDOS + " IS NOT NULL", null);
        cursor.moveToFirst();
        int count = cursor.getInt(0);
        cursor.close();
        db.close();
        return count;
    }

    public int contarRegistrosSinTiempo() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_REGISTROS + " WHERE " + COLUMN_TIEMPO_SEGUNDOS + " IS NULL", null);
        cursor.moveToFirst();
        int count = cursor.getInt(0);
        cursor.close();
        db.close();
        return count;
    }

    public void eliminarTodosLosRegistros() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.execSQL("DELETE FROM " + TABLE_REGISTROS);
        db.close();
    }
}

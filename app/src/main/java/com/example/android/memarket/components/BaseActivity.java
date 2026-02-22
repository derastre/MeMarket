package com.example.android.memarket.components;

import android.app.ProgressDialog;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Paint;
import androidx.annotation.VisibleForTesting;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.load.engine.bitmap_recycle.BitmapPool;
import com.bumptech.glide.load.resource.bitmap.BitmapTransformation;

import java.io.EOFException;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

/**
 * Created by Arturo Deras on 23/9/2017.
 * BaseActivity
 * Includes progress dialog
 */

public class BaseActivity extends AppCompatActivity {

    @VisibleForTesting
    public ProgressDialog mProgressDialog;

    public void showProgressDialog(String message) {
        if (mProgressDialog == null) {
            mProgressDialog = new ProgressDialog(this);
            mProgressDialog.setMessage(message);
            mProgressDialog.setIndeterminate(true);
        }

        mProgressDialog.show();
    }

    public void hideProgressDialog() {
        if (mProgressDialog != null && mProgressDialog.isShowing()) {
            mProgressDialog.dismiss();
        }
    }

    @Override
    public void onStop() {
        super.onStop();
        hideProgressDialog();
    }

    public static String getDate(long milliSeconds, String dateFormat) {
        // Create a DateFormatter object for displaying date in specified format.
        SimpleDateFormat formatter = new SimpleDateFormat(dateFormat, Locale.getDefault());

        // Create a calendar object that will convert the date and time value in milliseconds to date.
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(milliSeconds);
        return formatter.format(calendar.getTime());
    }

    public static ArrayList readObjectsFromFile(String filename, Context context) throws IOException, ClassNotFoundException {
        ArrayList objects = new ArrayList();
        FileInputStream is = null;
        try {
            is = context.openFileInput(filename);
            ObjectInputStream ois = new ObjectInputStream(is);
            while (true) {
                try {
                    Object object = ois.readObject();
                    objects.add(object);
                } catch (EOFException ex) {
                    break;
                }
            }
        } finally {
            if (is != null) {
                is.close();
            }
        }
        return objects;
    }

    public static void writeObjectsToFile(String filename, ArrayList objects, Context context) throws IOException {
        FileOutputStream os = null;

        try {
            os = context.openFileOutput(filename, Context.MODE_PRIVATE);
            ObjectOutputStream oos = new ObjectOutputStream(os);
            for (Object object : objects) {
                oos.writeObject(object);
            }
            oos.flush();
        } finally {
            if (os != null) {
                os.close();
            }
        }
    }

    public static void emptyObjectFile(String filename, Context context) throws IOException {
        FileOutputStream os = null;
        try {
            os = context.openFileOutput(filename, Context.MODE_PRIVATE);
        } finally {
            if (os != null) {
                os.close();
            }
        }
    }

    public static void deleteObjectFile(String filename) {
        File f = new File(filename);
        if (f.delete()) {
            System.out.println(filename + " deleted sucessfully...");
        } else {
            System.out.println(filename + " deletion failed!");
        }
    }
}

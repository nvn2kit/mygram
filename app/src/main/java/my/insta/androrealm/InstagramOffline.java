package my.insta.androrealm;

import android.app.Application;

import com.google.firebase.database.FirebaseDatabase;

public class InstagramOffline extends Application {

    @Override
    public void onCreate() {
        super.onCreate();

        FirebaseDatabase.getInstance("https://mygram-b78c3-default-rtdb.asia-southeast1.firebasedatabase.app/").setPersistenceEnabled(true);
    }
}

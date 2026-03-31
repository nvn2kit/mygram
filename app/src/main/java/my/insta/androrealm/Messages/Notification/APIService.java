package my.insta.androrealm.Messages.Notification;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Headers;
import retrofit2.http.POST;

public interface APIService {

    @Headers(
            {
                    "Content-Type:application/json",
                    "Authorization:key=AAAApD6mESE:APA91bHxbC86MYg5OdOPT2yvjff4POwcGWy2qaFSsDnYkSFSeMlAs_RJ9djIck7nGRHbHf-Oq3ZXwKl535LCuk9AJGqUiYvgXKpo5gkbUuhRxIKGXX3tSNbUu1bc1_Cu08YyKyqLFUg_"
            }
    )

    @POST("fcm/send")
    Call<MyResponse> sendNotification(@Body NotificationSender body);


}

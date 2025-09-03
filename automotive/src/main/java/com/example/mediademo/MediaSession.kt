package com.example.mediademo

import android.content.Intent
import android.support.v4.media.session.MediaSessionCompat
import androidx.annotation.OptIn
import androidx.car.app.CarAppService
import androidx.car.app.CarContext
import androidx.car.app.Screen
import androidx.car.app.Session
import androidx.car.app.annotations.ExperimentalCarApi
import androidx.car.app.media.MediaPlaybackManager
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner

class MediaSession @OptIn(ExperimentalCarApi::class) constructor
    (service: CarAppService) : Session() {

    @OptIn(ExperimentalCarApi::class)
    override fun onCreateScreen(intent: Intent): Screen {
        println("vikas 2")
        return CarInfoScreen(carContext)
    }

    init {




        lifecycle.addObserver(
            LifecycleEventObserver { _, event ->
                if (event == Lifecycle.Event.ON_CREATE) {
                    val mSession = MediaSessionCompat(service, "YourTag")
                    mSession.isActive = true
                    val token = mSession.sessionToken

                    (carContext.getCarService(CarContext.MEDIA_PLAYBACK_SERVICE) as MediaPlaybackManager)
                        .registerMediaPlaybackToken(token)
                }
            }
        )


        // Attach a lifecycle observer to this Session's lifecycle
        lifecycle.addObserver(object : DefaultLifecycleObserver {
            override fun onCreate(owner: LifecycleOwner) {
                println("vikas: Session onCreate")
            }

            override fun onStart(owner: LifecycleOwner) {
                println("vikas: Session onStart")
            }

            override fun onResume(owner: LifecycleOwner) {
                println("vikas: Session onResume")
            }

            override fun onPause(owner: LifecycleOwner) {
                println("vikas: Session onPause")
            }

            override fun onStop(owner: LifecycleOwner) {
                println("vikas: Session onStop")
            }

            override fun onDestroy(owner: LifecycleOwner) {
                println("vikas: Session onDestroy")
            }
        })
    }


}
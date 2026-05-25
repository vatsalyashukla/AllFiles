package com.epam.campus;

import com.epam.campus.application.AudioPlayer;
import com.epam.campus.application.AudioPlayerImplementation;
import com.epam.campus.application.Exceptions.NoAudioFileFoundException;
import com.epam.campus.application.Exceptions.NoVideoFileFoundException;
import com.epam.campus.application.VideoPlayer;
import com.epam.campus.application.VideoPlayerImplementation;

/**
 * This class has main method and is the entry point of the application
 * it demonstrates the working of the whole application
 */
public class EntryPoint {
    public static void main(String[] args) {
        System.out.println("Player Started");

        System.out.println();

        System.out.println("Instantiating AudioPlayerClass");




        try {
            AudioPlayer p = new AudioPlayerImplementation("Blue");
            p.playAudio();
            p.pauseAudio();
        } catch (NoAudioFileFoundException e) {
            System.err.println(e.getMessage());
        }

        System.out.println();

        System.out.println("Instantiating VideoPlayerClass");


        try {
           VideoPlayer p = new VideoPlayerImplementation("Now you see me");
           p.playVideo();
           p.pauseVideo();
        } catch (NoVideoFileFoundException e) {
            System.err.println(e.getMessage());
        }
    }
}

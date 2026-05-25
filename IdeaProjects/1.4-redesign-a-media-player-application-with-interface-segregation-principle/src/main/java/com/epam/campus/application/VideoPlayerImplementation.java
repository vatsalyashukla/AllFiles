package com.epam.campus.application;

import com.epam.campus.application.Exceptions.NoVideoFileFoundException;

public class VideoPlayerImplementation implements VideoPlayer {
    private String videoFile;


    public VideoPlayerImplementation(String videoFile)throws NoVideoFileFoundException {
        setVideoFile(videoFile);
    }


    public String getVideoFile() {
        return videoFile;
    }


    public void setVideoFile(String videoFile)throws NoVideoFileFoundException {
        if (videoFile == null || videoFile.trim().isEmpty())
            throw new NoVideoFileFoundException("Video file is null or empty");
        this.videoFile = videoFile;
    }


    @Override
    public void playVideo() {

        System.out.println("Playing video " + getVideoFile());
    }

    @Override
    public void pauseVideo() {

        System.out.println("Pausing video " + getVideoFile());
    }
}

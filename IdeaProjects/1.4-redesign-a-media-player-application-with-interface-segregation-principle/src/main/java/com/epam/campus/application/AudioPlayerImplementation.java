package com.epam.campus.application;

import com.epam.campus.application.Exceptions.NoAudioFileFoundException;

public class AudioPlayerImplementation implements AudioPlayer {
    private String audioFile;

    public AudioPlayerImplementation(String audioFile)throws NoAudioFileFoundException {
        setAudioFile(audioFile);
    }

    public String getAudioFile() {
        return audioFile;
    }

    public void setAudioFile(String audioFile) throws NoAudioFileFoundException {
        if (audioFile==null||audioFile.trim().isEmpty())
            throw new NoAudioFileFoundException("Audio file cannot be null or empty");
        this.audioFile = audioFile;
    }

    @Override
    public void playAudio() {
        System.out.println("Playing audio " + audioFile);
    }
    @Override
    public void pauseAudio() {
        System.out.println("Pausing audio " + audioFile);
    }
}

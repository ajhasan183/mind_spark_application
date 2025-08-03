package com.example.mindspark.Classes;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;

import java.util.ArrayList;
import java.util.List;

public class Riddle implements Parcelable {
    private String riddleId;
    private String videoUrl;
    private String title;
    private String question;
    private List<String> options;
    private String answer;
    private String difficulty;
    private String badge;
    private String explanation;

    public Riddle() {}

    public Riddle(String riddleId, String videoUrl, String title, String question,
                  List<String> options, String answer,
                  String difficulty, String badge, String explanation) {
        this.riddleId = riddleId;
        this.videoUrl = videoUrl;
        this.title = title;
        this.question = question;
        this.options = options;
        this.answer = answer;
        this.difficulty = difficulty;
        this.badge = badge;
        this.explanation = explanation;
    }

    protected Riddle(Parcel in) {
        riddleId = in.readString();
        videoUrl = in.readString();
        title = in.readString();
        question = in.readString();
        options = new ArrayList<>();
        in.readStringList(options);
        answer = in.readString();
        difficulty = in.readString();
        badge = in.readString();
        explanation = in.readString();
    }

    public String getRiddleId() {
        return riddleId;
    }

    public void setRiddleId(String riddleId) {
        this.riddleId = riddleId;
    }

    public String getVideoUrl() {
        return videoUrl;
    }

    public void setVideoUrl(String videoUrl) {
        this.videoUrl = videoUrl;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getQuestion() {
        return question;
    }

    public void setQuestion(String question) {
        this.question = question;
    }

    public List<String> getOptions() {
        return options;
    }

    public void setOptions(List<String> options) {
        this.options = options;
    }

    public String getAnswer() {
        return answer;
    }

    public void setAnswer(String answer) {
        this.answer = answer;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
    }

    public String getBadge() {
        return badge;
    }

    public void setBadge(String badge) {
        this.badge = badge;
    }

    public String getExplanation() {
        return explanation;
    }

    public void setExplanation(String explanation) {
        this.explanation = explanation;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeString(riddleId);
        dest.writeString(videoUrl);
        dest.writeString(title);
        dest.writeString(question);
        dest.writeStringList(options);
        dest.writeString(answer);
        dest.writeString(difficulty);
        dest.writeString(badge);
        dest.writeString(explanation);
    }

    public static final Creator<Riddle> CREATOR = new Creator<Riddle>() {
        @Override
        public Riddle createFromParcel(Parcel in) {
            return new Riddle(in);
        }

        @Override
        public Riddle[] newArray(int size) {
            return new Riddle[size];
        }
    };
}

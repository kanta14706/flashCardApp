package com.example.flashcardapp4;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class Question {
    private final StringProperty questionID;
    private final StringProperty topic;
    private final StringProperty question;
    private final StringProperty answer;

    // Constructor method
    public Question() {
        questionID = new SimpleStringProperty(this, "questionID");
        topic = new SimpleStringProperty(this, "topic");
        question = new SimpleStringProperty(this, "question");
        answer = new SimpleStringProperty(this, "answer");
    }
    //    Getter and setter methods
    public StringProperty questionIDProperty() { return questionID; }
    public String getQuestionID() { return questionID.get(); }
    public void setQuestionID(String newQuestionID) { questionID.set(newQuestionID); }
    public StringProperty topicProperty() { return topic; }
    public String getTopic() { return topic.get(); }
    public void setTopic(String newTopic) { topic.set(newTopic); }
    public StringProperty questionProperty() { return question; }
    public String getQuestion() { return question.get(); }
    public void setQuestion(String newQuestion) { question.set(newQuestion); }

    public StringProperty answerProperty() { return answer; }
    public String getAnswer() { return answer.get(); }
    public void setAnswer(String newAnswer) { answer.set(newAnswer); }
}
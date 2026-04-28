package org.example;

import java.io.FileWriter;
import java.io.IOException;

public class Main {
    public static void main(String[] args) {
        String inputFilePath = "C:\\Users\\Shahin Shahnavaz\\IdeaProjects\\Dastgarmi\\src\\main\\resources\\data.json";
        Hotel hotel = Hotel.logState(inputFilePath);

        if (hotel != null) {
            String outputFilePath = "state.json";
            try (FileWriter fileWriter = new FileWriter(outputFilePath)) {
                fileWriter.write(hotel.logState());
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}

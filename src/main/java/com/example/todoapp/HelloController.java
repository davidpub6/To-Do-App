package com.example.todoapp;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.MouseButton;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class HelloController {
    @FXML
    private TextField taskIn;

    @FXML
    private ListView<Task> taskList;

    private ObservableList<Task> tasks;
    private final String FILE_PATH = "tasks.json";
    //C:\Users\5P_2\Documents\JSON\
    @FXML
    public void initialize() {
        tasks = FXCollections.observableArrayList();
        taskList.setItems(tasks);

        loadTasks();

        taskList.setCellFactory(lv -> {
            ListCell<Task> cell = new ListCell<>() {
                protected void updateItem(Task task, boolean empty) {
                    super.updateItem(task, empty);
                    if (empty || task == null) {
                        setText(null);
                        setContextMenu(null);
                        setStyle("");
                    } else {
                        setText(task.getDesc());
                        if (task.isDone()) {
                            setStyle("-fx-strikethrough: true;" +
                                    "-fx-text-fill: gray;");
                        } else {
                            setStyle("-fx-strikethrough: false;" +
                                    "-fx-text-fill: black;");
                        }

                        ContextMenu menu = new ContextMenu();
                        MenuItem editItem = new MenuItem("Edit");
                        editItem.setOnAction(e -> editTask(task));

                        MenuItem deleteItem = new MenuItem("Delete");
                        deleteItem.setOnAction(e -> {
                            tasks.remove(task);
                            saveTasks();
                        });

                        menu.getItems().addAll(editItem, deleteItem);
                        setContextMenu(menu);
                    }
                }
            };

            cell.setOnMouseClicked(e -> {
                if (!cell.isEmpty() && e.getButton() == MouseButton.PRIMARY) {
                    Task task = cell.getItem();
                    task.toggleDone();
                    taskList.refresh();
                    saveTasks();
                }
            });
            return cell;
        });
    }


    @FXML
    protected void onAddButtonClick() {
        String task = taskIn.getText().trim();
        if(!task.isEmpty()){
            tasks.add(new Task(task));
            taskIn.clear();
            saveTasks();
        }
    }

    private void editTask (Task task){
        TextInputDialog dialog = new TextInputDialog(task.getDesc());
        dialog.setTitle("Edit task");
        dialog.setHeaderText("Update the task desc.");
        dialog.setContentText("Task:");

        dialog.showAndWait().ifPresent(newText -> {
            if(!newText.trim().isEmpty()){
                task.setDesc(newText.trim());
                taskList.refresh();
                saveTasks();
            }
        });
    }

    //--------------------JSON-------------------

    private void saveTasks(){
        try{
            File file = new File(FILE_PATH);
            try(FileWriter writer = new FileWriter(file)) {
                Gson gson = new Gson();
                gson.toJson(new ArrayList<>(tasks), writer);
            }
            System.out.println("Saved: "+ tasks.size() + " tasks to "+ file.getAbsolutePath());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void loadTasks() {
        File file = new File(FILE_PATH);
        if(!file.exists()) {
            System.out.println("No saved tasks yet.");
            return;
        }
        try(FileReader reader = new FileReader(file)){
            Gson gson = new Gson();
            Type listType = new TypeToken<List<Task>>(){}.getType();
            List<Task> loaded = gson.fromJson(reader, listType);
            if (loaded != null){
                tasks.addAll(loaded);
            }
        }catch (Exception e) {
            e.printStackTrace();
        }
    }
}

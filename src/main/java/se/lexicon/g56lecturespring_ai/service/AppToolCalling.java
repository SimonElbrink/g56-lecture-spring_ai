package se.lexicon.g56lecturespring_ai.service;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class AppToolCalling {


    List<String> storageSimulation = new ArrayList<>();

    public AppToolCalling() {
        storageSimulation.addAll(List.of("Simon","Elnaz", "Mehrdad", "John", "Marcus"));
        IO.println(storageSimulation);
    }

    @Tool(description = "Fetching all names from the application")
    public List<String> fetchAllNames() {
        System.out.println("Fetching names...");
        return storageSimulation.stream().toList();
    }

    @Tool(description = "Adding a new name to the application")
    public String addNewName(String name) {
        System.out.println("Adding a new name...");
        storageSimulation.add(name);
        return "Operation successful. New name added: " + name;
    }

    @Tool(description = "Finding names that contains a specific keyword")
    public String findByName(String name) {
        System.out.println("Finding names by keyword: " + name);
        List<String> foundNames = storageSimulation.stream()
                .filter(n -> n.toLowerCase().contains(name.toLowerCase()))
                .collect(Collectors.toList());

        if (foundNames.isEmpty()) {
            return "No names found containing: " + name;
        } else {
            return "Found names: " + String.join(", ", foundNames);
        }
    }

}

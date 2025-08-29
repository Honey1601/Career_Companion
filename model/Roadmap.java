package model;

import java.util.*;

public class Roadmap {
    private final String role;
    private final List<String> steps;

    public Roadmap(String role, List<String> steps) {
        this.role = role;
        this.steps = new ArrayList<>(steps);
    }

    public String getRole() {
        return role;
    }

    public List<String> getSteps() {
        return Collections.unmodifiableList(steps);
    }

    public static Map<String, Roadmap> getAllRoadmaps() {
        Map<String, List<String>> roadmapData = new HashMap<>();

        roadmapData.put("Backend Developer", Arrays.asList(
            "Learn Java or Python basics",
            "Understand SQL & relational databases",
            "Build REST APIs (CRUD, auth)",
            "Learn unit testing and Postman",
            "Deploy a small service (Heroku/Render)",
            "Build 2 portfolio backend projects"
        ));

        roadmapData.put("Data Scientist", Arrays.asList(
            "Python (numpy, pandas)",
            "Statistics & probability basics",
            "Machine learning basics (scikit-learn)",
            "SQL for data querying",
            "Build 3 data projects (analysis + model)",
            "Make a portfolio with notebooks"
        ));

        roadmapData.put("Frontend Developer", Arrays.asList(
            "HTML, CSS fundamentals",
            "JavaScript basics and ES6",
            "Learn a framework (React/Vue)",
            "Build interactive UI projects",
            "State management + routing",
            "Deploy on Netlify/Vercel"
        ));

        Map<String, Roadmap> roadmaps = new HashMap<>();
        roadmapData.forEach((role, steps) -> roadmaps.put(role, new Roadmap(role, steps)));
        return roadmaps;
    }
}

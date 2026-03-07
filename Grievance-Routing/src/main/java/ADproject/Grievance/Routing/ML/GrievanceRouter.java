package ADproject.Grievance.Routing.ML;

import ADproject.Grievance.Routing.Entity.Department;
import ADproject.Grievance.Routing.Repository.DepartmentRepository;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStreamReader;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Component
public class GrievanceRouter {

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private ResourceLoader resourceLoader;

    @Value("${ml.model.csv.path}")
    private String csvPath;

    private Map<String, List<String>> departmentKeywords = new HashMap<>();
    private static final double CONFIDENCE_THRESHOLD = 0.6;

    /**
     * Initialize the router by loading keywords from CSV and departments
     */
    public void initialize() {
        log.info("Initializing Grievance Router...");
        loadDepartmentKeywords();
        extractKeywordsFromDepartments();
    }

    /**
     * Route a grievance to the appropriate department based on content
     *
     * @param grievanceTitle       Title of the grievance
     * @param grievanceDescription Description of the grievance
     * @return RoutingResult containing department and confidence score
     */
    public RoutingResult routeGrievance(String grievanceTitle, String grievanceDescription) {
        log.debug("Routing grievance with title: {}", grievanceTitle);

        String combinedText = (grievanceTitle + " " + grievanceDescription).toLowerCase();
        Map<Long, Double> scoreMap = new HashMap<>();

        // Score each department based on keyword matching
        List<Department> activeDepartments = departmentRepository.findByActiveTrue();

        for (Department dept : activeDepartments) {
            double score = calculateDepartmentScore(combinedText, dept);
            if (score > 0) {
                scoreMap.put(dept.getId(), score);
            }
        }

        // Find the department with the highest score
        if (scoreMap.isEmpty()) {
            log.warn("No high-confidence routing found, assigning to General Administration");
            Department generalDept = departmentRepository.findByName("General Administration")
                    .orElseGet(() -> activeDepartments.get(0));
            return new RoutingResult(generalDept, 0.0, "No matching keywords found");
        }

        Long bestDeptId = scoreMap.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(null);

        Double confidence = scoreMap.get(bestDeptId);
        Department department = departmentRepository.findById(bestDeptId).orElse(null);

        String routingReason = confidence >= CONFIDENCE_THRESHOLD ?
                "Routed based on keyword matching" :
                "Low confidence routing - manual review recommended";

        log.info("Grievance routed to department: {} with confidence: {}",
                department.getName(), confidence);

        return new RoutingResult(department, confidence, routingReason);
    }

    /**
     * Calculate the score for a grievance against a specific department
     */
    private double calculateDepartmentScore(String grievanceText, Department department) {
        double score = 0.0;
        int keywordMatches = 0;

        String keywords = department.getKeywords();
        if (keywords == null || keywords.isEmpty()) {
            return 0.0;
        }

        String[] keywordArray = keywords.split(",");
        for (String keyword : keywordArray) {
            keyword = keyword.trim().toLowerCase();
            if (!keyword.isEmpty() && grievanceText.contains(keyword)) {
                keywordMatches++;
            }
        }

        if (keywordMatches > 0) {
            score = Math.min(1.0, (double) keywordMatches / keywordArray.length);
        }

        return score;
    }

    /**
     * Load department keywords from CSV file
     */
    private void loadDepartmentKeywords() {
        try {
            Resource resource = resourceLoader.getResource(csvPath);
            if (!resource.exists()) {
                log.warn("CSV file not found at: {}", csvPath);
                return;
            }

            try (InputStreamReader reader = new InputStreamReader(resource.getInputStream());
                 CSVParser csvParser = new CSVParser(reader, CSVFormat.DEFAULT.withFirstRecordAsHeader())) {

                for (CSVRecord record : csvParser) {
                    String grievanceText = record.get("grievance_text").toLowerCase();
                    String departmentName = record.get("department_name");

                    departmentKeywords.computeIfAbsent(departmentName, k -> new ArrayList<>())
                            .addAll(extractKeywords(grievanceText));
                }

                log.info("Loaded {} department keyword mappings from CSV", departmentKeywords.size());

            } catch (IOException e) {
                log.error("Error reading CSV file", e);
            }
        } catch (Exception e) {
            log.error("Error loading CSV resource", e);
        }
    }

    /**
     * Extract keywords from CSV and update department keywords
     */
    private void extractKeywordsFromDepartments() {
        List<Department> departments = departmentRepository.findAll();
        for (Department dept : departments) {
            if (dept.getKeywords() != null && !dept.getKeywords().isEmpty()) {
                String[] keywords = dept.getKeywords().split(",");
                departmentKeywords.put(dept.getName(),
                        Arrays.stream(keywords)
                                .map(String::trim)
                                .collect(Collectors.toList()));
            }
        }
    }

    /**
     * Extract important keywords from text (simple approach)
     */
    private List<String> extractKeywords(String text) {
        String[] commonStopWords = {"the", "a", "an", "and", "or", "but", "in", "on", "at", "to", "for"};
        Set<String> stopWords = new HashSet<>(Arrays.asList(commonStopWords));

        return Arrays.stream(text.split("\\s+"))
                .filter(word -> word.length() > 3 && !stopWords.contains(word))
                .limit(10)
                .collect(Collectors.toList());
    }

    /**
     * Result class for routing
     */
    public static class RoutingResult {
        public final Department department;
        public final Double confidence;
        public final String reason;

        public RoutingResult(Department department, Double confidence, String reason) {
            this.department = department;
            this.confidence = confidence;
            this.reason = reason;
        }
    }
}


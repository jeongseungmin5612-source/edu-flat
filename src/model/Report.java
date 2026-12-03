package model;

import java.util.LinkedHashMap;
import java.util.Map;

public class Report {
    private String vulnerableSubject;
    private String vulnerableType;
    private String recommendation = "";
    private int unresolved; // 아직 해결하지 못한 오답 수
    private Map<String, Integer> unitCounts = new LinkedHashMap<>(); // 단원별 미해결 오답 수 (많은 순)

    public Report() {}

    public String getVulnerableSubject() { return vulnerableSubject; }
    public void setVulnerableSubject(String vulnerableSubject) { this.vulnerableSubject = vulnerableSubject; }

    public String getVulnerableType() { return vulnerableType; }
    public void setVulnerableType(String vulnerableType) { this.vulnerableType = vulnerableType; }

    public String getRecommendation() { return recommendation; }
    public void setRecommendation(String recommendation) { this.recommendation = recommendation; }

    public int getUnresolved() { return unresolved; }
    public void setUnresolved(int unresolved) { this.unresolved = unresolved; }

    public Map<String, Integer> getUnitCounts() { return unitCounts; }
    public void setUnitCounts(Map<String, Integer> unitCounts) { this.unitCounts = unitCounts; }
}
package model;

public class Report {
    private String vulnerableSubject;
    private String vulnerableType;

    public Report() {}

    public String getVulnerableSubject() { return vulnerableSubject; }
    public void setVulnerableSubject(String vulnerableSubject) { this.vulnerableSubject = vulnerableSubject; }

    public String getVulnerableType() { return vulnerableType; }
    public void setVulnerableType(String vulnerableType) { this.vulnerableType = vulnerableType; }
}

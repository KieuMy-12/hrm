package model;

public class Permission {
    private int permId;
    private String urlPattern;
    private String httpMethod;
    private String description;

    public Permission() {}

    // getters/setters
    public int getPermId() { return permId; }
    public void setPermId(int permId) { this.permId = permId; }
    public String getUrlPattern() { return urlPattern; }
    public void setUrlPattern(String urlPattern) { this.urlPattern = urlPattern; }
    public String getHttpMethod() { return httpMethod; }
    public void setHttpMethod(String httpMethod) { this.httpMethod = httpMethod; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
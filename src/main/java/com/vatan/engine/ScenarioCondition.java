package com.vatan.engine;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ScenarioCondition {
    private String route;
    private List<String> anyRoutes = new ArrayList<>();
    private List<String> requiredFlags = new ArrayList<>();
    private List<String> forbiddenFlags = new ArrayList<>();
    private Map<String, Integer> minStats = new HashMap<>();
    private Map<String, Integer> maxStats = new HashMap<>();

    public ScenarioCondition() {
    }

    public boolean matches(ScenarioState state) {
        if (state == null) {
            return false;
        }
        String currentRoute = state.getRoute() == null ? "" : state.getRoute();
        if (route != null && !route.isBlank() && !route.equalsIgnoreCase(currentRoute)) {
            return false;
        }
        if (anyRoutes != null && !anyRoutes.isEmpty()) {
            boolean matched = false;
            for (String r : anyRoutes) {
                if (r != null && r.equalsIgnoreCase(currentRoute)) {
                    matched = true;
                    break;
                }
            }
            if (!matched) {
                return false;
            }
        }
        if (requiredFlags != null) {
            for (String flag : requiredFlags) {
                if (!state.hasFlag(flag)) {
                    return false;
                }
            }
        }
        if (forbiddenFlags != null) {
            for (String flag : forbiddenFlags) {
                if (state.hasFlag(flag)) {
                    return false;
                }
            }
        }
        if (minStats != null) {
            for (Map.Entry<String, Integer> e : minStats.entrySet()) {
                if (state.getStat(e.getKey()) < e.getValue()) {
                    return false;
                }
            }
        }
        if (maxStats != null) {
            for (Map.Entry<String, Integer> e : maxStats.entrySet()) {
                if (state.getStat(e.getKey()) > e.getValue()) {
                    return false;
                }
            }
        }
        return true;
    }

    public String getRoute() { return route; }
    public void setRoute(String route) { this.route = route; }
    public List<String> getAnyRoutes() { return anyRoutes; }
    public void setAnyRoutes(List<String> anyRoutes) { this.anyRoutes = anyRoutes == null ? new ArrayList<>() : anyRoutes; }
    public List<String> getRequiredFlags() { return requiredFlags; }
    public void setRequiredFlags(List<String> requiredFlags) { this.requiredFlags = requiredFlags == null ? new ArrayList<>() : requiredFlags; }
    public List<String> getForbiddenFlags() { return forbiddenFlags; }
    public void setForbiddenFlags(List<String> forbiddenFlags) { this.forbiddenFlags = forbiddenFlags == null ? new ArrayList<>() : forbiddenFlags; }
    public Map<String, Integer> getMinStats() { return minStats; }
    public void setMinStats(Map<String, Integer> minStats) { this.minStats = minStats == null ? new HashMap<>() : minStats; }
    public Map<String, Integer> getMaxStats() { return maxStats; }
    public void setMaxStats(Map<String, Integer> maxStats) { this.maxStats = maxStats == null ? new HashMap<>() : maxStats; }
}

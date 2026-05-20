package com.flowplugin.model;

/**
 * Represents a line (connection) between two nodes in a flow diagram.
 */
public class FlowLine {
    private String from;
    private String to;
    private String condition;
    private String desc;
    private double angle;

    public FlowLine() {
    }

    public FlowLine(String from, String to, String condition, String desc) {
        this.from = from;
        this.to = to;
        this.condition = condition;
        this.desc = desc;
    }

    public String getFrom() {
        return from;
    }

    public void setFrom(String from) {
        this.from = from;
    }

    public String getTo() {
        return to;
    }

    public void setTo(String to) {
        this.to = to;
    }

    public String getCondition() {
        return condition;
    }

    public void setCondition(String condition) {
        this.condition = condition;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }

    public double getAngle() {
        return angle;
    }

    public void setAngle(double angle) {
        this.angle = angle;
    }

    @Override
    public String toString() {
        return "FlowLine{" +
                "from='" + from + '\'' +
                ", to='" + to + '\'' +
                ", condition='" + condition + '\'' +
                ", desc='" + desc + '\'' +
                '}';
    }
}